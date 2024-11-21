package cn.walmart.app.login.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.geetest.onelogin.OneLoginHelper;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.R;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.event.UserEvent;
import cn.walmart.app.launcher.LauncherFragment;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.bean.EncryptionBean;
import cn.walmart.app.utils.PushUtils;
import cn.walmart.app.utils.RSAEncryption;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.dialog.PrivacyPolicyDialog;

import org.greenrobot.eventbus.EventBus;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Cipher;

import butterknife.BindView;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/28 2:14
 * @description : 绑定手机号码 - 获取短信验证码
 */
public class BindPhoneFragment extends LoginBaseFragment implements View.OnClickListener {

    public static final String USER_UNION_LOGIN_ID = "unionLoginId";
    private String unionLoginId;

    @BindView(R.id.iv_goback)
    ImageView goBack;

    @BindView(R.id.phone_number)
    EditText phone_number;

    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;
    @BindView(R.id.phone_code)
    EditText phone_code;
    @BindView(R.id.privacy_statement)
    TextView privacy_statement;
    @BindView(R.id.count_down_text)
    CountDownTimerButton countDownTimerButton;

    @BindView(R.id.bt_login)
    Button bt_login;
    @BindView(R.id.tv_phone_error)
    TextView tv_phone_error;

    @BindView(R.id.tv_code_error)
    TextView tv_code_error;

    @BindView(R.id.tv_invitation_error)
    TextView tv_invitation_error;

    @Override
    protected int getLayoutId() {
        return R.layout.bind_phone;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        findViewById(R.id.bt_login).setOnClickListener(this);
        unionLoginId = getArguments().getString(USER_UNION_LOGIN_ID);

        findViewById(R.id.iv_goback).setOnClickListener(this);
        findViewById(R.id.count_down_text).setOnClickListener(this);

        //一串带超链接的文本内容
        privacy_statement.setText(PrivacyAgreementText.getClickableHtml(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "login_protocol_release.txt"), getContext()));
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
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                bt_login.setEnabled(s.length() == 11 && phone_code.getText().length() >= 6);
            }
        });
        phone_code.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // 输入的内容变化的监听
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                bt_login.setEnabled(s.length() == 6 && phone_number.getText().length() >= 11);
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

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                back(Activity.RESULT_OK);
                break;
            case R.id.count_down_text:
                // 获取短信验证码
                if (!StringUtil.isMoile(phone_number.getText().toString())) {
                    tv_phone_error.setVisibility(View.VISIBLE);
                    return;
                } else {
                    tv_phone_error.setVisibility(View.INVISIBLE);
                }
                if (!cb_item_choice.isChecked()) {
                    privacyAgreementDialog();
                    return;
                }
                getSmsCode();
                break;
            case R.id.bt_login:
                // 同意协议并登录
                if (!cb_item_choice.isChecked()) {
                    showToast("请阅读并勾选用户协议");
                    return;
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    verifySms();
                }
                break;
        }
    }

    private void privacyAgreementDialog() {
        PrivacyPolicyDialog dialog = new PrivacyPolicyDialog(_mActivity, R.layout.not_agree_description_dialog);
        dialog.setTitle("温馨提示");
        dialog.setPositive("同意");
        dialog.setNegtive("拒绝");
        dialog.setMessage(PrivacyAgreementText.getClickableHtml(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "protocol.txt"), getContext(), this, new LauncherFragment.LaunchOnClickListener() {

            @Override
            public void launchOnClick() {
                dialog.dismiss();
            }
        }));
        dialog.setOnClickBottomListener(new PrivacyPolicyDialog.OnClickBottomListener() {
            @Override
            public void onPositiveClick() {
                getSmsCode();
                cb_item_choice.setChecked(true);
                dialog.dismiss();
            }

            @Override
            public void onNegtiveClick() {
                dialog.dismiss();
            }

            @Override
            public void onCounterClick() {

            }
        });
        dialog.show();
    }


    private Observable<EncryptionBean> getEncryption() {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getEncryption()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }


    /**
     * 微信和手机号绑定
     */
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.M)
    public void verifySms() {
        showLoading();
        getEncryption()
                .flatMap(it -> {
                    Map<String, Object> options = new HashMap<>();
                    options.put("captchas", phone_code.getText().toString());
                    options.put("mobile", RSAEncryption.getRSAEncryption(
                            it.getData().getVersion(),
                            it.getData().getPublicKey(),
                            phone_number.getText().toString()
                    ));
                    options.put("unionLoginId", unionLoginId);
                    options.put("deviceInfo", "{\"OS\":\"Android 12\",\"brand\":\"huawei\",\"model\":\"FIN-AL60\",\"loginAddress\":\"辽宁省大连金州区\"}");
                    return RetrofitClient.getInstance()
                            .getNewApiService()
                            .bindUnionMobileNew(options)
                            .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread());
                }).subscribe(result -> {
                    hideLoading();
                    if (result != null && result.isSuccessful()) {
                        showToast("绑定成功");
                        String token = result.getUt();
                        AccountHelper.getInstance().login(BindPhoneFragment.this, token);
                        setJiguang(getContext());
                        onLogin();
                    } else {
                        if (!TextUtils.isEmpty(result.getMessage())) {
                            showToast(result.getMessage());
                        } else {
                            showToast("绑定失败");
                        }
                    }

                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    protected void onLogin() {
        EventBus.getDefault().post(new UserEvent(this, UserEvent.TYPE_LOGIN));
        finishAllActivities(Activity.RESULT_OK);
        OneLoginHelper.with().dismissAuthActivity();
    }

    public void setJiguang(Context context) {
        // 保存极光推送
        // 设置推送声音和震动
        PushUtils.setNoticeAndZD(context);
    }

    /**
     * 获取短信验证码
     */
    @SuppressLint("CheckResult")
    public void getSmsCode() {
        showLoading();
        getEncryption()
                .flatMap(it -> {
                    Map<String, Object> options = new HashMap<>();
                    options.put("mobile", RSAEncryption.getRSAEncryption(
                            it.getData().getVersion(),
                            it.getData().getPublicKey(),
                            phone_number.getText().toString()
                    ));
                    options.put("scene", 9);
                    return RetrofitClient.getInstance()
                            .getNewApiService()
                            .sendCaptchasNew(options)
                            .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread());
                })
                .subscribe(
                        MmsCode -> {

                            hideLoading();
                            countDownTimerButton.setStartTimerFlag(true);
                            countDownTimerButton.startTimer();
                            countDownTimerButton.setTextColor(Color.parseColor("#111314"));
                        }, throwable -> {
                            hideLoading();
                            Timber.e(throwable, throwable.getMessage());
                            showToast(throwable.getMessage());
                        }
                );


    }

}
