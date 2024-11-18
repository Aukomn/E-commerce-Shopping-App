package com.yijiago.ecstore.login.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.Selection;
import android.text.Spannable;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.LinkMovementMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.event.LoginSuccessEvent;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.MD5Utils;

import org.greenrobot.eventbus.EventBus;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class LoginPasswordFragment extends LoginBaseFragment implements View.OnClickListener {

    @BindView(R.id.phone_number)
    EditText phone_number;

    @BindView(R.id.login_password)
    EditText login_password;

    @BindView(R.id.login_button)
    Button login_button;

    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;

    @BindView(R.id.privacy_statement)
    TextView privacy_statement;

    @BindView(R.id.iv_login_psw_eye)
    ImageView pswEye;

    @BindView(R.id.forget_password)
    TextView forget_password;

    private boolean mIsPswShow = false;

    private WXLoginItem WXItem;

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        findViewById(R.id.login_button).setOnClickListener(this);
        findViewById(R.id.iv_login_psw_eye).setOnClickListener(this);
        findViewById(R.id.forget_password).setOnClickListener(this);

        WXItem = findViewById(R.id.wx_login_ly);
        WXItem.setFragment(this);

        //一串带超链接的文本内容
        privacy_statement.setText(PrivacyAgreementText.getClickableHtml(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "login_protocol.txt"), getContext()));
        //这一句很重要，否则ClickableSpan内的onClick方法将无法触发！！
        privacy_statement.setMovementMethod(LinkMovementMethod.getInstance());
        privacy_statement.setHighlightColor(getContext().getResources().getColor(R.color.transparent));
        privacy_statement.setLinkTextColor(getContext().getResources().getColor(R.color.blue));

        phone_number.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // 输入的内容变化的监听
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                login_button.setEnabled(s.length() == 11 && login_password.getText().length() >= 6);
            }
        });

        login_password.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // 输入的内容变化的监听
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length()>0){
                    pswEye.setVisibility(View.VISIBLE);
                }else {
                    pswEye.setVisibility(View.GONE);
                }
                login_button.setEnabled(phone_number.getText().length() == 11 && s.length() >= 6);
            }
        });

    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    public boolean getCbChoice(){
        return cb_item_choice.isChecked();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onClick(View v) {
        switch (v.getId()) {

            case R.id.login_button:
                if(!cb_item_choice.isChecked()){
                    showToast("请阅读并勾选用户协议");
                    return;
                }
                Login();
                break;
            case R.id.iv_login_psw_eye:
                pawEye();
                break;
            case R.id.forget_password:
                Intent forgotPasswordIntent = LoginBaseActivity.getIntentWithFragment(getActivity(), ForgotPasswordFragment.class);
                forgotPasswordIntent.putExtra(ForgotPasswordFragment.AROUTE, 1);
                getActivity().startActivity(forgotPasswordIntent);
                break;
        }

    }


    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.M)
    public void Login() {
        AppUtil.hideSoftInputMethod(getContext(), login_password);

        RetrofitClient.getInstance()
                .getNewApiService()
                .loginForPassword(phone_number.getText().toString(), MD5Utils.getMd5Decode(login_password.getText().toString()))
                //.map(new ResultTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(loginResult -> {
                    hideLoading();
                    //登陆成功 取得ut
                    if (loginResult.isSuccessful()) {//成功
                        //登陆成功 取得token
//                        showToast("登录成功");
                        String token = loginResult.getUt();
                        EventBus.getDefault().post(new LoginSuccessEvent(token, this));
                    } else {
                        showToast(loginResult.getMessage());
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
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


    public void pawEye() {
        mIsPswShow = !mIsPswShow;
        if (mIsPswShow) {
            login_password.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            pswEye.setBackgroundResource(R.mipmap.eye_opening);
        } else {
            login_password.setTransformationMethod(PasswordTransformationMethod.getInstance());
            pswEye.setBackgroundResource(R.mipmap.close_eyes);
        }
        CharSequence charSequence = login_password.getText();
        if (charSequence instanceof Spannable) {
            Spannable spanText = (Spannable) charSequence;
            Selection.setSelection(spanText, charSequence.length());
        }
    }


    @Override
    protected int getLayoutId() {
        return R.layout.login_phone_password;
    }


}
