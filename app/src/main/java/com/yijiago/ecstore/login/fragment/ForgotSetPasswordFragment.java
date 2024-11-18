package com.yijiago.ecstore.login.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.Selection;
import android.text.Spannable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultTransformFunction;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.MD5Utils;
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
 * @description : 修改密码 - 设置新密码
 */
public class ForgotSetPasswordFragment extends LoginBaseFragment implements View.OnClickListener {

    public static final String FORGOT_TOKEN = "forgot_token";
    public static final String PHONE_ACCOUNT = "phone";
    public static final String FORGOT_CAPTCHAS = "captchas";
    public static final String FORGOT_MOBILE = "mobile";

    @BindView(R.id.iv_goback)
    ImageView goBack;
    @BindView(R.id.login_password)
    EditText login_password;
    @BindView(R.id.login_password_again)
    EditText login_password_again;
    @BindView(R.id.set_password_button)
    Button set_password_button;
    @BindView(R.id.iv_register_psw_eye)
    ImageView pswEye;
    @BindView(R.id.iv_register_psw_eye_again)
    ImageView pswEye_again;

    // 验证码正确返回的verifySmsToken
    private String forgot_token;
    // 手机号
    private String phone;
    // 验证码（忘记密码的时候，参数传这个）
    private String captchas;
    private String mobile;

    private boolean mIsPswShow = false;
    private boolean mIsPswShowAgain = false;

    @Override
    protected int getLayoutId() {
        return R.layout.forgot_set_password;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        findViewById(R.id.iv_goback).setOnClickListener(this);
        findViewById(R.id.set_password_button).setOnClickListener(this);
        findViewById(R.id.iv_register_psw_eye).setOnClickListener(this);
        findViewById(R.id.iv_register_psw_eye_again).setOnClickListener(this);

        forgot_token = getArguments().getString(FORGOT_TOKEN);
        phone = getArguments().getString(PHONE_ACCOUNT);
        captchas = getArguments().getString(FORGOT_CAPTCHAS);
        mobile = getArguments().getString(FORGOT_MOBILE);

        login_password.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                set_password_button.setEnabled(!StringUtil.isEmpty(s) && !StringUtil.isEmpty(login_password_again.getText()));
            }
        });

        login_password_again.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                set_password_button.setEnabled(!StringUtil.isEmpty(s) && !StringUtil.isEmpty(login_password.getText()));
            }
        });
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
                //pop();
                //getActivity().onBackPressed();
                back(Activity.RESULT_OK);
                break;
            case R.id.iv_register_psw_eye:
                // 密码可见
                pawEye();
                break;
            case R.id.iv_register_psw_eye_again:
                // 密码可见
                pawEyeAgain();
                break;
            case R.id.set_password_button:
                // 设置 - 修改密码
                setPassword();
                break;
        }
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

    public void pawEyeAgain() {
        mIsPswShowAgain = !mIsPswShowAgain;
        if (mIsPswShowAgain) {
            login_password_again.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            pswEye_again.setBackgroundResource(R.mipmap.eye_opening);
        } else {
            login_password_again.setTransformationMethod(PasswordTransformationMethod.getInstance());
            pswEye_again.setBackgroundResource(R.mipmap.close_eyes);
        }
        CharSequence charSequence = login_password_again.getText();
        if (charSequence instanceof Spannable) {
            Spannable spanText = (Spannable) charSequence;
            Selection.setSelection(spanText, charSequence.length());
        }
    }

    /**
     * 设置 - 修改密码
     */
    @SuppressLint("CheckResult")
    public void setPassword() {
        AppUtil.hideSoftInputMethod(getContext(), login_password_again);
        if (!login_password.getText().toString().equals(login_password_again.getText().toString())) {
            ToastUtil.alertCenter(getContext(), "两次输入密码不一致");
            return;
        }
        if (login_password.getText().toString().length() < 6) {
            ToastUtil.alertCenter(getContext(), "密码长度最少6位");
            return;
        }
        if (!StringUtil.isPasswordForm(login_password.getText().toString())) {
            ToastUtil.alertCenter(getContext(), "密码需要是数字和字母组合");
            return;
        }
        if (AccountHelper.getInstance().isLogin()) {
            // 已登录 - 修改密码
            modifyPassword();
        } else {
            // 未登录 - 忘记密码
            forgotPassword();
        }
    }

    /**
     * 已登录 - 修改密码
     */
    @SuppressLint("CheckResult")
    public void modifyPassword() {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .modifyPasswordForm(
                        MD5Utils.getMd5Decode(login_password.getText().toString()),
                        MD5Utils.getMd5Decode(login_password.getText().toString()),
                        mobile,
                        "0",
                        forgot_token
                )
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if ("0".equals(result.getCode())) {
                        cleanUt();
                        ToastUtil.alertCenter(getContext(), "设置成功");
                        finishAllActivities(Activity.RESULT_OK);
                    } else {
                        if (!TextUtils.isEmpty(result.getErrorMessage())) {
                            ToastUtil.alertCenter(getContext(), result.getErrorMessage());
                        }
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

    public void cleanUt() {
        final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        RetrofitClient.getInstance().getNewApiService()
                .cleanUt(userId)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 未登录 - 修改密码
     */
    @SuppressLint("CheckResult")
    public void forgotPassword() {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .forgotPasswordForm(
                        MD5Utils.getMd5Decode(login_password.getText().toString()),
                        MD5Utils.getMd5Decode(login_password_again.getText().toString()),
                        mobile,
                        "3",
                        forgot_token
                )
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if ("0".equals(result.getCode())) {
                        ToastUtil.alertCenter(getContext(), "新密码设置成功");
                        //销毁当前页面
                        back(Activity.RESULT_OK);
                    } else {
                        if (!TextUtils.isEmpty(result.getErrorMessage())) {
                            ToastUtil.alertCenter(getContext(), result.getErrorMessage());
                        }
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

}
