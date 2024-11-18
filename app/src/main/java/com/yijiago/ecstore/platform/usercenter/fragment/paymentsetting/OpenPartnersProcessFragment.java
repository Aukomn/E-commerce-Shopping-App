package com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.popup.RefundPopup;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @description : 申请合伙人审核界面
 */
public class OpenPartnersProcessFragment extends BaseFragment {
    String partnersStatus = "0";
    String partnerId;

    public static OpenPartnersProcessFragment getInstance(String status, String partnerId) {
        OpenPartnersProcessFragment openPartnersProcessFragment = new OpenPartnersProcessFragment();
        Bundle bundle = new Bundle();
        bundle.putString("status", status);
        bundle.putString("id", partnerId);
        openPartnersProcessFragment.setArguments(bundle);
        return openPartnersProcessFragment;
    }

    @BindView(R.id.tv_tip_1)
    TextView tv_tip_1;

    @BindView(R.id.tv_tip_2)
    TextView tv_tip_2;

    @BindView(R.id.withdrawal_button)
    Button withdrawal_button;

    @BindView(R.id.ll_refund_button)
    LinearLayout ll_refund_button;

    @Override
    protected int getLayoutId() {
        return R.layout.open_partners_process_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_4589f5)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        partnersStatus = getArguments().getString("status");
        partnerId = getArguments().getString("id");
        if("0".equals(partnersStatus)){
            withdrawal_button.setVisibility(View.GONE);
            ll_refund_button.setVisibility(View.VISIBLE);
        } else if ("2".equals(partnersStatus)){
            tv_tip_1.setText("申请失败！");
            tv_tip_2.setText("您当前的资质暂不符合成为合伙人");
            withdrawal_button.setText("重新申请合伙人");
            withdrawal_button.setVisibility(View.VISIBLE);
            ll_refund_button.setVisibility(View.GONE);
        }
    }

    @OnClick({R.id.iv_goback, R.id.withdrawal_button, R.id.refund_button, R.id.return_button})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
            case R.id.return_button:
                pop();
                break;
            case R.id.withdrawal_button:
                startWithPop(new OpenPartnersFragment());
                break;
            case R.id.refund_button:
                new RefundPopup(getContext(), this)
                        .setContent("请确认是否申请退还保证金， 退款成功后您将失去 城市合伙人资格， 不再享受城市合伙人 双重分佣权益！")
                        .setLeftText("取消")
                        .setRightText("确认")
                        .withRightClick(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                partnerApplyRefund();
                            }
                        })
                        .showPopupWindow();
                break;
        }
    }

    private void partnerApplyRefund() {
        Map<String, Object> options = new HashMap<>();
        options.put("id", partnerId);

        RetrofitClient.getInstance().getNewApiService()
                .partnerApplyRefund(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if("0".equals(result.getCode())){
                        if(result.getData() != null && result.getData().getStatusStr() != null){
                            showToast(result.getData().getStatusStr());
                        }
                        new RefundPopup(getContext(), this).setImg(R.mipmap.refund_successful_icon)
                                .setTitle("退还成功")
                                .setContent("您的保证金已原路退回， 请注意查收！")
                                .setRightText("我知道了")
                                .withRightClick(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        pop();
                                    }
                                })
                                .showPopupWindow();
                    } else {
                        new RefundPopup(getContext(), this).setImg(R.mipmap.refund_failed_icon)
                                .setTitle("退还失败")
                                .setTitleColor("#FF2942")
                                .setContentPhone(result.getMessage())
                                .setRightText("我知道了")
                                .withRightClick(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        pop();
                                    }
                                })
                                .showPopupWindow();
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

}
