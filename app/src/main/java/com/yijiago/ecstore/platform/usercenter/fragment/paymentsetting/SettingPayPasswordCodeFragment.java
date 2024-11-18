package com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting;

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
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.fragment.CountDownTimerButton;
import com.yijiago.ecstore.login.fragment.LoginBaseActivity;
import com.yijiago.ecstore.login.fragment.LoginBaseFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.scan.CameraHandler;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author :
 * @version : 1.0
 * @date : 2021/8/4 22:00
 * @description : 设置支付密码
 */
public class SettingPayPasswordCodeFragment extends LoginBaseFragment implements View.OnClickListener {

    public static final String MOBILE = "mobile";

    @BindView(R.id.iv_goback)
    ImageView goBack;
    @BindView(R.id.phone_code)
    VerificationCodeView phone_code;
    @BindView(R.id.setting)
    Button setting;
    @BindView(R.id.count_down_text)
    CountDownTimerButton countDownTimerButton;
    @BindView(R.id.title)
    TextView title;
    @BindView(R.id.text_tips)
    TextView text_tips;

    int setType;

    //手机号
    private String mobile = "";
    private String phoneCode;

    @Override
    protected int getLayoutId() {
        return R.layout.payment_settings_code;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        if (AccountHelper.getInstance().getUserInfo() != null
                && AccountHelper.getInstance().getUserInfo().getData() != null
                && AccountHelper.getInstance().getUserInfo().getData().getUserInfo() != null
                && AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getMobile() != null) {
            mobile = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getMobile();
        }

        setType = CacheUtil.getObject(getContext(),SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE);
        if (setType == SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE_CHANGE) {
            title.setText("设置支付密码");
        } else if (setType == SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE_FORGET) {
            title.setText("忘记支付密码");
        }
        CacheUtil.saveObject(getContext(), SettingPaymentPasswordFragment.VERIFY_SMS_TOKEN, "");

        findViewById(R.id.iv_goback).setOnClickListener(this);
        findViewById(R.id.setting).setOnClickListener(this);
        findViewById(R.id.count_down_text).setOnClickListener(this);


        phone_code.setOnCodeFinishListener(new VerificationCodeView.OnCodeFinishListener() {

            @Override
            public void onTextChange(View view, String content) {
                // 输入的内容变化的监听
                setting.setEnabled(!StringUtil.isEmpty(content) && content.length() == 6);
            }

            @Override
            public void onComplete(View view, String content) {
                phoneCode = content;
            }
        });

        if (!TextUtils.isEmpty(mobile) && mobile.length() == 11) {
            text_tips.setText("验证码已通过短信发送至" + "+86 " + mobile.substring(0, 3) + "****" + mobile.substring(7, 11));
        } else {
            text_tips.setText("验证码已通过短信发送至" + mobile);
        }

        getSmsCode();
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
                checkCaptchas();
                break;
            case R.id.count_down_text:
                getSmsCode();
                break;
        }
    }

    @SuppressLint("CheckResult")
    public void getSmsCode() {
        Map<String, Object> options = new HashMap<>();
        options.put("mobile", mobile);
        options.put("platformId", 3);
        options.put("type", 10);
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
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    public void checkCaptchas() {
        Map<String, Object> options = new HashMap<>();
        options.put("mobile", mobile);
        options.put("platformId", 3);
        options.put("captchas", phoneCode);
        options.put("type", 10);
        RetrofitClient.getInstance()
                .getNewApiService()
                .checkCaptchas(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    Intent intent = LoginBaseActivity.getIntentWithFragment(getActivity(), SettingPaymentPasswordFragment.class);
                    CacheUtil.saveObject(getContext(), SettingPaymentPasswordFragment.VERIFY_SMS_TOKEN, result.getVerificationSign());
                    CacheUtil.saveObject(getContext(), SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE, setType);
                    getActivity().startActivity(intent);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

}
