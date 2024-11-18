package com.yijiago.ecstore.login.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.dx.mobile.captcha.DXCaptchaEvent;
import com.dx.mobile.captcha.DXCaptchaListener;
import com.gyf.immersionbar.ImmersionBar;
import com.tencent.mm.opensdk.utils.Log;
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
 * @description : 修改密码 - 获取验证码
 */
public class ForgotPasswordFragment extends LoginBaseFragment implements View.OnClickListener {

    public static final String AROUTE = "aroute";

    @BindView(R.id.iv_goback)
    ImageView goBack;
    @BindView(R.id.phone_number)
    EditText phone_number;
    @BindView(R.id.phone_code)
    EditText phone_code;
    @BindView(R.id.bt_reset_password)
    Button bt_reset_password;
    @BindView(R.id.count_down_text)
    CountDownTimerButton countDownTimerButton;

    private int aroute = 0;

    @Override
    protected int getLayoutId() {
        return R.layout.forgot_password;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);


        aroute = getArguments().getInt(AROUTE);

        /*TextView tv_title = findViewById(R.id.login);
        TextView tv_tips = findViewById(R.id.login_tips);

        if (aroute == 1) {
            tv_title.setText("找回密码");
            tv_tips.setText("找回密码");
        }*/

        findViewById(R.id.iv_goback).setOnClickListener(this);
        findViewById(R.id.count_down_text).setOnClickListener(this);
        findViewById(R.id.bt_reset_password).setOnClickListener(this);

        // 输入的内容变化的监听
        phone_number.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                bt_reset_password.setEnabled(s.length() == 11 && !StringUtil.isEmpty(phone_code.getText()) && phone_code.getText().toString().length() == 6);
            }
        });
        phone_code.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                bt_reset_password.setEnabled(s.length() == 6 && !StringUtil.isEmpty(phone_number.getText()) && phone_number.getText().toString().length() == 11);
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
                back(Activity.RESULT_OK);
                break;
            case R.id.count_down_text:
                Log.v("dsaaaaa","1223");
                // 获取短信验证码 - 顶像无感验证弹窗
                String nPhone = phone_number.getText().toString().trim();
                if (!StringUtil.isMoile(nPhone)) {
                    showToast("请确认手机号输入是否正确");
                    return;
                }
                showDialog();
                break;
            case R.id.bt_reset_password:
                setPassword();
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
                .checkCaptchasForm(phone_number.getText().toString(), phone_code.getText().toString(), 3, 3)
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
                        intent.putExtra(ForgotSetPasswordFragment.FORGOT_CAPTCHAS, phone_code.getText().toString());
                        intent.putExtra(ForgotSetPasswordFragment.FORGOT_MOBILE, phone_number.getText().toString());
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

    public void showDialog() {
        CaptchaDialog mCaptDialog = new CaptchaDialog(getContext());
        mCaptDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
            }
        });
        mCaptDialog.setListener(new DXCaptchaListener() {
            @Override
            public void handleEvent(WebView webView, String event, Map map) {
                switch (event) {
                    case "success":
                        mCaptDialog.dismiss();
                        getDxTokenVerification(map.get("token") + "");
                        break;
                }
            }
        });

        if (!mCaptDialog.isShowing()) {
            mCaptDialog.show();
        }
    }

    // 顶像token验证
    @SuppressLint("CheckResult")
    public void getDxTokenVerification(String token) {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("mobile", phone_number.getText().toString());
        options.put("token", token);
        RetrofitClient.getInstance()
                .getNewApiService()
                .dxCheckToken(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(DXVerificationResultsBean -> {
                    hideLoading();
                    if (DXVerificationResultsBean != null && "0".equals(DXVerificationResultsBean.getData().getResult())) {
                        ToastUtil.alertCenter(getContext(), "图形验证成功");
                        getSmsCode();
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

    /**
     * 获取短信验证码
     */
    @SuppressLint("CheckResult")
    public void getSmsCode() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("mobile", phone_number.getText().toString());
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
                    // 跳转 - 输入验证码
                    /*Intent intent = LoginBaseActivity.getIntentWithFragment(getActivity(), ForgotPasswordCodeFragment.class);
                    intent.putExtra(ForgotPasswordCodeFragment.MOBILE, phone_number.getText().toString());
                    getActivity().startActivity(intent);

                    //销毁当前页面
                    back(Activity.RESULT_OK);*/

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

}
