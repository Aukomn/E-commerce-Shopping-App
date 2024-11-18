package com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.utils.VerificationCodeView;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.login.fragment.LoginBaseFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.MD5Utils;
import com.yijiago.ecstore.utils.StringUtil;

import java.util.HashMap;
import java.util.Map;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/24 11:05
 * @description : 设置支付密码
 */
public class SettingPaymentPasswordFragment extends LoginBaseFragment implements View.OnClickListener {

    public static final String VERIFY_SMS_TOKEN = "verifySmsToken";

    @BindView(R.id.iv_goback)
    ImageView goBack;
    @BindView(R.id.password)
    VerificationCodeView password;
    @BindView(R.id.setting)
    Button setting;
    @BindView(R.id.title)
    TextView title;
    @BindView(R.id.tv_tip)
    TextView tv_tip;
    @BindView(R.id.tv_password_tip)
    TextView tvPasswordTip;

    //验证码正确返回的verifySmsToken
    private String verifySmsToken;
    int setType;

    private String passwordStr;
    private String repeatPasswordStr;

    @Override
    protected int getLayoutId() {
        return R.layout.settings_payment_password;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        setting.setEnabled(false);
        verifySmsToken = CacheUtil.getObject(getContext(),VERIFY_SMS_TOKEN);
        setType = CacheUtil.getObject(getContext(),SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE);
        if (setType == SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE_CHANGE) {
            title.setText("设置支付密码");
            tv_tip.setText("设置支付密码");
        } else if (setType == SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE_FORGET) {
            title.setText("忘记支付密码");
            tv_tip.setText("修改支付密码");
        }

        findViewById(R.id.iv_goback).setOnClickListener(this);
        findViewById(R.id.setting).setOnClickListener(this);

        password.setOnCodeFinishListener(new VerificationCodeView.OnCodeFinishListener() {

            @Override
            public void onTextChange(View view, String content) {
                // 输入的内容变化的监听
            }

            @Override
            public void onComplete(View view, String content) {
                if (TextUtils.isEmpty(passwordStr)) {
                    passwordStr = content;
                    tvPasswordTip.setText("请再次输入支付密码");
                    password.setEmpty();
                } else {
                    repeatPasswordStr = content;
                    setting.setEnabled(true);
                }
            }
        });
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                back(Activity.RESULT_OK);
                break;
            case R.id.setting:
                // 设置密码
                setPassword();
                break;
        }
    }

    /**
     * 设置支付密码
     */
    @SuppressLint("CheckResult")
    public void setPassword() {
        final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        Map<String, Object> options = new HashMap<>();
        options.put("password1", passwordStr);
        options.put("password2", repeatPasswordStr);
        options.put("verificationSign", verifySmsToken);
        options.put("userId", userId);
        options.put("platformId", 3);
        RetrofitClient.getInstance()
                .getNewApiService()
                .modifyPayPassword(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.getSuccess()) {
                        showToast("设置成功");
                        finishAllActivities(Activity.RESULT_OK);
                    } else {
                        if (!TextUtils.isEmpty(result.getMessage())) {
                            showToast(result.getMessage());
                        }
                        resetPasswordView();
                    }
                }, throwable -> {
                    resetPasswordView();
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                    showToast(throwable.getMessage());
                });
    }

    private void resetPasswordView() {
        password.setEmpty();
        passwordStr = null;
        repeatPasswordStr = null;
        tvPasswordTip.setText("请输入6位数字支付密码");
        setting.setEnabled(false);
    }

}
