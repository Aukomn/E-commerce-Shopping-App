package com.yijiago.ecstore.login.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.method.LinkMovementMethod;
import android.util.Log;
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
import com.yijiago.ecstore.event.LoginSuccessEvent;
import com.yijiago.ecstore.login.bean.LoginResult;
import com.yijiago.ecstore.popup.BindEntityCardsPopup;
import com.yijiago.ecstore.utils.StringUtil;

import org.greenrobot.eventbus.EventBus;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class LoginCodeFragment extends LoginBaseFragment implements View.OnClickListener {

    public static final String MOBILE = "mobile";
    //手机号
    private String mobile;

    @BindView(R.id.iv_goback)
    ImageView goBack;

    @BindView(R.id.phone_code)
    VerificationCodeView phone_code;

    @BindView(R.id.login_button)
    Button login_button;

    /*@BindView(R.id.privacy_statement)
    TextView privacy_statement;*/

    @BindView(R.id.text_tips)
    TextView text_tips;

    @BindView(R.id.count_down_text)
    CountDownTimerButton countDownTimerButton;

    @BindView(R.id.password_login)
    TextView password_login;

    private WXLoginItem WXItem;

    private String phoneCode;

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        mobile = getArguments().getString(MOBILE);

        findViewById(R.id.iv_goback).setOnClickListener(this);
        findViewById(R.id.login_button).setOnClickListener(this);
        findViewById(R.id.count_down_text).setOnClickListener(this);
        findViewById(R.id.password_login).setOnClickListener(this);

        WXItem = findViewById(R.id.wx_login_ly);
        WXItem.setFragment(this);

        text_tips.setText("验证码已发送至" + mobile);

        //一串带超链接的文本内容
        /*privacy_statement.setText(PrivacyAgreementText.getClickableHtml(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "login_protocol.txt"), getContext()));
        //这一句很重要，否则ClickableSpan内的onClick方法将无法触发！！
        privacy_statement.setMovementMethod(LinkMovementMethod.getInstance());
        privacy_statement.setHighlightColor(getContext().getResources().getColor(R.color.transparent));
        privacy_statement.setLinkTextColor(getContext().getResources().getColor(R.color.blue));*/

        countDownTimerButton.setStartTimerFlag(true);
        countDownTimerButton.setClickBeffor("获取验证码");
        countDownTimerButton.setClickAfter("s后重新发送");
        countDownTimerButton.setTextColor("#2C68FF");
        countDownTimerButton.startTimer();


        phone_code.setOnCodeFinishListener(new VerificationCodeView.OnCodeFinishListener() {

            @Override
            public void onTextChange(View view, String content) {
                // 输入的内容变化的监听
                login_button.setEnabled(!StringUtil.isEmpty(content) && content.length() == 6);
            }

            @Override
            public void onComplete(View view, String content) {
                phoneCode = content;
                if(!StringUtil.isEmpty(content) && content.length() == 6){
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        Login();
                    }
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
            case R.id.login_button:
                Login();
                break;
            case R.id.count_down_text:
                getSmsCode();
                break;
            case R.id.password_login:
                Intent intent = LoginBaseActivity.getIntentWithFragment(getActivity(), LoginPasswordFragment.class);
                getActivity().startActivity(intent);
                break;
        }

    }


    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.M)
    public void Login() {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .codeLogin(mobile, phoneCode, 3)
                //.map(new ResultTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(loginResult -> {
                    hideLoading();
                    if (loginResult.isSuccessful()) {//成功
                        //登陆成功 取得token
                        String token = loginResult.getUt();
                        EventBus.getDefault().post(new LoginSuccessEvent(token, this));
//                        showToast("登陆成功");
                    } else if (loginResult.getCode().equals("010019")) {
                        showToast("验证码输入错误，请重新输入");
                    } else {
                        showToast(loginResult.getErrorMessage());
                    }
                    //不做绑实体卡操作了
                    /*if ("90001".equals(loginResult.getCode())) {
                        BindCard(loginResult.getTrace());
                    }*/

                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });

    }

    public void BindCard(String cid) {
        BindEntityCardsPopup couponsUsePopup = new BindEntityCardsPopup(getContext(), this, cid);
        couponsUsePopup.setOnBindListener(new BindEntityCardsPopup.OnBindListener() {
            @Override
            public void onBindSuccess(LoginResult loginResult) {
                String token = loginResult.getUt();
                EventBus.getDefault().post(new LoginSuccessEvent(token));
            }
        });
        couponsUsePopup.showPopupWindow();

    }

    //android10.0 DeviceId获取不到,暂时用ANDROID_ID
    @RequiresApi(api = Build.VERSION_CODES.M)
    public static String getDeviceId(Context context) {
        String id = "";
        //TelephonyManager mTelephony = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        //if (context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED) {
            /*if (mTelephony != null && mTelephony.getDeviceId() != null) {
                id = mTelephony.getDeviceId();
            } else {*/
        //android.provider.Settings;
        id = Settings.Secure.getString(context.getApplicationContext().getContentResolver(), Settings.Secure.ANDROID_ID);
        //}
        /*}else{
            //没有获取设备ID权限
        }*/
        return id;
    }


    public void getSmsCode() {
        Map<String, Object> options = new HashMap<>();
        options.put("mobile", mobile);
        options.put("captchasType", 3);
        options.put("type", 1);
        RetrofitClient.getInstance()
                .getNewApiService()
                .sendCaptchas(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(MmsCode -> {
                    hideLoading();

                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());

                    showToast(throwable.getMessage());
                });

    }


    @Override
    protected int getLayoutId() {
        return R.layout.login_phone_code;
    }


}
