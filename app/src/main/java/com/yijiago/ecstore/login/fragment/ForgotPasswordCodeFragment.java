package com.yijiago.ecstore.login.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.utils.VerificationCodeView;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/16 17:05
 * @description : 修改密码 - 输入验证码
 */
public class ForgotPasswordCodeFragment extends LoginBaseFragment implements View.OnClickListener {

    public static final String MOBILE = "mobile";

    @BindView(R.id.iv_goback)
    ImageView goBack;
    @BindView(R.id.phone_code)
    VerificationCodeView phone_code;
    @BindView(R.id.set_button)
    Button set_button;
    @BindView(R.id.text_tips)
    TextView text_tips;
    @BindView(R.id.count_down_text)
    CountDownTimerButton countDownTimerButton;

    // 手机号
    private String mobile;
    // 输入的验证码
    private String phoneCode;

    @Override
    protected int getLayoutId() {
        return R.layout.forgot_password_code;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        mobile = getArguments().getString(MOBILE);

        findViewById(R.id.iv_goback).setOnClickListener(this);
        findViewById(R.id.set_button).setOnClickListener(this);
        findViewById(R.id.count_down_text).setOnClickListener(this);

        if (!TextUtils.isEmpty(mobile) && mobile.length() == 11) {
            text_tips.setText("验证码已通过短信发送至" + "+86 " + mobile.substring(0, 3) + "****" + mobile.substring(7, 11));
        } else {
            text_tips.setText("验证码已通过短信发送至" + mobile);
        }

        phone_code.setOnCodeFinishListener(new VerificationCodeView.OnCodeFinishListener() {

            @Override
            public void onTextChange(View view, String content) {
                // 输入的内容变化的监听
                set_button.setEnabled(!StringUtil.isEmpty(content) && content.length() == 6);
            }

            @Override
            public void onComplete(View view, String content) {
                phoneCode = content;
            }
        });
        getSmsCode();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                back(Activity.RESULT_OK);
                break;
            case R.id.set_button:
                // 设置 - 修改密码
                setPassword();
                break;
            case R.id.count_down_text:
                // 重新获取
                getSmsCode();
                break;
        }
    }

    /**
     * 设置 - 修改密码
     */
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.M)
    public void setPassword() {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .checkCaptchasForm(mobile, phoneCode, 3, 3)
                //.map(new ResultTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if ("0".equals(result.getCode())) {
                        // 跳转 - 设置新密码
                        Intent intent = LoginBaseActivity.getIntentWithFragment(getActivity(), ForgotSetPasswordFragment.class);
                        intent.putExtra(ForgotSetPasswordFragment.FORGOT_TOKEN, result.getVerificationSign());
                        intent.putExtra(ForgotSetPasswordFragment.FORGOT_CAPTCHAS, phoneCode);
                        intent.putExtra(ForgotSetPasswordFragment.FORGOT_MOBILE, mobile);
                        getActivity().startActivity(intent);
                        // 销毁当前页面
                        back(Activity.RESULT_OK);
                    } else {
                        ToastUtil.alertCenter(getContext(), "验证码输入错误，请重新输入");
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

    /**
     * 重新获取
     */
    @SuppressLint("CheckResult")
    public void getSmsCode() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("mobile", mobile);
        options.put("captchasType", 5);
        options.put("type", 3);
        options.put("platformId", 3);
        RetrofitClient.getInstance()
                .getNewApiService()
                .sendCaptchas(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(MmsCode -> {
                    hideLoading();
                    countDownTimerButton.setStartTimerFlag(true);
                    countDownTimerButton.startTimer();
                    ToastUtil.alertCenter(getContext(), "验证码已重新发送");
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

}
