package com.yijiago.ecstore.platform.membercode.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.BuildConfig;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.fragment.PrivacyAgreementText;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.H5WebFragment;
import com.yijiago.ecstore.utils.StringUtil;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @description : 实名认证
 */
public class AuthenticationFragment extends BaseFragment {

    @BindView(R.id.user_protocol)
    TextView user_protocol;

    @BindView(R.id.et_name)
    EditText et_name;

    @BindView(R.id.et_card)
    EditText et_card;

    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;

    @Override
    protected int getLayoutId() {
        return R.layout.authentication_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        //一串带超链接的文本内容
        if (!TextUtils.isEmpty(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "authentication_protocol.txt"))) {
            user_protocol.setText(PrivacyAgreementText.getClickableHtml(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "authentication_protocol.txt"), getContext()));
        }

        //这一句很重要，否则ClickableSpan内的onClick方法将无法触发！！
        user_protocol.setMovementMethod(LinkMovementMethod.getInstance());
        user_protocol.setHighlightColor(getContext().getResources().getColor(R.color.transparent));
        user_protocol.setLinkTextColor(getContext().getResources().getColor(R.color.color_ff2942));

    }

    @OnClick({R.id.iv_goback, R.id.bt_next})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.bt_next:
                if(StringUtil.isEmpty(et_name.getText())){
                    showToast("请输入姓名");
                    return;
                }
                if(StringUtil.isEmpty(et_card.getText())){
                    showToast("请输入身份证号码");
                    return;
                }
                if(!cb_item_choice.isChecked()){
                    showToast("请先勾选授权协议");
                    return;
                }
                needThirdRealNameAuth();
                break;
        }
    }

    @SuppressLint("WrongConstant")
    private void needThirdRealNameAuth() {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .thirdRealNameAuth(et_name.getText().toString(),et_card.getText().toString())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    if(result.getSuccess()){
                        showToast("实名认证成功");
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                toPinanOpen();
                            }
                        }, 800);
                    } else {
                        showToast(result.getMessage());
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void toPinanOpen(){
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            String token = AccountHelper.getInstance().getToken();
            startWithPop(H5WebFragment.getInstance(Constant.isOnline() ? "https://www.yijiago.com/yjsk_wisdom/oneCodePayment/open-wallet.html?isNeedUT=1"
                    + "&ut=" + token :
                    "http://mb2c.lsyj.branch.oudianyun.com/yjsk_wisdom/oneCodePayment/open-wallet.html?isNeedUT=1"
                            + "&ut=" + token));
        });
    }

}
