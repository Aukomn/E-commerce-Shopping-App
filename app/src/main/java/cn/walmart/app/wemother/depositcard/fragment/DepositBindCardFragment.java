package cn.walmart.app.wemother.depositcard.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import com.gyf.immersionbar.ImmersionBar;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.event.DepositBindSuccessEvent;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.bean.MemberInfoBean;
import cn.walmart.app.wemutil.SizeUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemwidget.SeaEditText;
import cn.walmart.app.wemwidget.drawable.CornerBorderDrawable;

import org.greenrobot.eventbus.EventBus;

import androidx.annotation.Nullable;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class DepositBindCardFragment extends BaseFragment {

    ///卡号输入
    SeaEditText mNumberEditText;

    ///密码输入
    SeaEditText mPasswordEditText;

    @Override
    protected int getLayoutId() {
        return R.layout.bind_deposit_card_content;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        mNumberEditText = findViewById(R.id.number_text);

        mPasswordEditText = findViewById(R.id.password_text);

        CornerBorderDrawable corner = new CornerBorderDrawable();

        corner.setBackgroundColor(getContext().getResources().getColor(R.color.color_f0f0f0));

        corner.setCornerRadius(SizeUtil.pxFormDip(5, getContext()));

        corner.attachView(findViewById(R.id.password_input_view), true);

        corner.attachView(findViewById(R.id.number_input_view), true);

        View confirm = findViewById(R.id.add_card_bottom);

        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (TextUtils.isEmpty(mNumberEditText.getText().toString())) {

                    ToastUtil.alert(getContext(), "请输入储值卡卡号");

                    return;
                }

                if (TextUtils.isEmpty(mPasswordEditText.getText().toString())) {

                    ToastUtil.alert(getContext(), "请输入储值卡密码");

                    return;
                }

                String cid = "";
                final MemberInfoBean memberInfoBean = AccountHelper.getInstance().getMemberInfo();
                if(memberInfoBean != null && memberInfoBean.getData() != null){
                    cid = memberInfoBean.getData().getCid();
                }

                RetrofitClient.getInstance()
                        .getNewApiService()
                        .mzkBind(cid, mNumberEditText.getText().toString(), mPasswordEditText.getText().toString())
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(result -> {
                            hideLoading();
                            if (result.getCode() == 0) {
                                ToastUtil.alert(getContext(), "绑定成功");
                                //通知刷新
                                EventBus.getDefault().post(new DepositBindSuccessEvent(this,1));
                                pop();
                            } else {
                                ToastUtil.alert(getContext(), "绑定失败:" + result.getMessage());
                            }

                        }, throwable -> {
                            hideLoading();
                            ToastUtil.alert(getContext(), "绑定失败");
                        });

            }
        });

        /*CornerBorderDrawable cornerConfirm = new CornerBorderDrawable();

        cornerConfirm.setBackgroundColor(getContext().getResources().getColor(R.color.card_red_color));

        cornerConfirm.setCornerRadius(SizeUtil.pxFormDip(5, getContext()));

        cornerConfirm.attachView(confirm);*/

    }
}
