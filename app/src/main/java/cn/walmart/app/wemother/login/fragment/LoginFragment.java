package cn.walmart.app.wemother.login.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.event.LoginSuccessEvent;
import cn.walmart.app.wemmodel.event.UserEvent;
import cn.walmart.app.wemother.launcher.LauncherFragment;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.bean.DeviceInfo;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.DeviceUtil;
import cn.walmart.app.wemutil.NetworkUtils;
import cn.walmart.app.wemutil.RSAEncryption;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.widget.dialog.PrivacyPolicyDialog;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @description : 登录
 */
public class LoginFragment extends LoginBaseFragment implements View.OnClickListener {

    @BindView(R.id.privacy_statement)
    TextView privacy_statement;

    @BindView(R.id.phone_number)
    EditText phone_number;

    @BindView(R.id.bt_login)
    Button bt_login;

    @BindView(R.id.phone_code)
    EditText phone_code;

    @BindView(R.id.invitation_code)
    EditText invitation_code;

    @BindView(R.id.count_down_text)
    CountDownTimerButton countDownTimerButton;

    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;

    @BindView(R.id.tv_phone_error)
    TextView tv_phone_error;

    @BindView(R.id.tv_code_error)
    TextView tv_code_error;

    @BindView(R.id.tv_invitation_error)
    TextView tv_invitation_error;

    private WXLoginItem WXItem;
    private String shareCode;
    private String sourceType;
    private String sourceParameter;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.login_phone;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        findViewById(R.id.bt_login).setOnClickListener(this);
        findViewById(R.id.count_down_text).setOnClickListener(this);
        WXItem = findViewById(R.id.wx_login_ly);
        WXItem.setFragment(this);

        //一串带超链接的文本内容
        if (!TextUtils.isEmpty(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "login_protocol_release.txt"))) {
            privacy_statement.setText(PrivacyAgreementText.getClickableHtml(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "login_protocol_release.txt"), getContext()));
        }

        //这一句很重要，否则ClickableSpan内的onClick方法将无法触发！！
        privacy_statement.setMovementMethod(LinkMovementMethod.getInstance());
        privacy_statement.setHighlightColor(getContext().getResources().getColor(R.color.transparent));
        privacy_statement.setLinkTextColor(getContext().getResources().getColor(R.color.color_0787f3));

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
        shareCode = CacheUtil.getObject(App.getInstance(), "shareCode");
        sourceType = CacheUtil.loadPrefsString(App.getInstance(), "sourceType", "");
        sourceParameter = CacheUtil.loadPrefsString(App.getInstance(), "sourceParameter", "");
//        invitation_code.setText(shareCode);
        EventBus.getDefault().register(this);
        getEncryption();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    public boolean getCbChoice() {
        return cb_item_choice.isChecked();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.bt_login:
                if (!cb_item_choice.isChecked()) {
                    showToast("请阅读并勾选用户协议");
                    return;
                }
                if (!StringUtil.isMoile(phone_number.getText().toString())) {
                    showToast("请确认手机号是否输入正确");
                    return;
                }
                Login();
                break;
            case R.id.count_down_text:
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
            default:
                throw new IllegalStateException("Unexpected value: " + v.getId());
        }

    }

    public void countDown() {
        countDownTimerButton.setStartTimerFlag(true);
        countDownTimerButton.setClickBeffor("获取验证码");
        countDownTimerButton.setClickAfter("s");
        countDownTimerButton.setTextColor("#2C68FF");
        countDownTimerButton.startTimer();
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

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onLoginSuccess(LoginSuccessEvent loginSuccessEvent) {
        AccountHelper.getInstance().login(LoginFragment.this, loginSuccessEvent.getToken());

        onLogin();

    }

    protected void onLogin() {
        //销毁登录相关页面
        finishAllActivities(Activity.RESULT_OK);
        EventBus.getDefault().post(new UserEvent(this, UserEvent.TYPE_LOGIN));

    }

    String version;
    String publicKey;

    private void getEncryption() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getEncryption()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    if (result != null && result.getData() != null) {
                        version = result.getData().getVersion();
                        publicKey = result.getData().getPublicKey();
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    public void getSmsCode() {
        countDown();
        Map<String, Object> options = new HashMap<>();
        options.put("mobile", RSAEncryption.getRSAEncryption(version, publicKey, phone_number.getText().toString()));
        options.put("scene", 6);

        RetrofitClient.getInstance()
                .getNewApiService()
                .sendCaptchas2(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(MmsCode -> {

                    hideLoading();

                    if (MmsCode.isSuccessful()) {
                        //start(LoginCodeFragment.newInstance(phone_number.getText().toString()));
                    } else {
                        showToast(MmsCode.getErrorMessage());
                    }

                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });

    }

    @SuppressLint("CheckResult")
    public void Login() {
        showLoading();
        //String mobile = phone_number.getText().toString();
        String mobile = RSAEncryption.getRSAEncryption(version, publicKey, phone_number.getText().toString());
        String phoneCode = phone_code.getText().toString();
        Map<String, Object> options = new HashMap<>();
        options.put("mobile", mobile);
        options.put("captchas", phoneCode);
        options.put("shareCode", StringUtil.isEmpty(shareCode) ? "" : shareCode);
        options.put("deviceInfo", getDeviceInfo());
        RetrofitClient.getInstance()
                .getNewApiService()
                //.codeLogin(mobile, phoneCode, 3)
                .updateLogin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(loginResult -> {
                    hideLoading();
                    if (loginResult != null && loginResult.getSuccess()) {//成功
                        CacheUtil.removePrefs(App.getInstance(), "shareCode");
                        CacheUtil.removePrefs(App.getInstance(), "sourceType");
                        CacheUtil.removePrefs(App.getInstance(), "sourceParameter");
                        //登陆成功 取得token
                        String token = loginResult.getData().getUt();
                        EventBus.getDefault().post(new LoginSuccessEvent(token, this));
//                        showToast("登陆成功");
                    } else if (loginResult.getCode().equals("010019")) {
                        showToast("验证码输入错误，请重新输入");
                        tv_code_error.setVisibility(View.VISIBLE);
                    } else {
                        showToast(loginResult.getMessage());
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

    private String getDeviceInfo() {
        String ip = NetworkUtils.getWiFiIPAddress(getContext());
        if (StringUtil.isEmpty(ip)) {
            ip = NetworkUtils.getLocalIPAddress();
        }
        return new Gson().toJson(
                new DeviceInfo(ip, DeviceUtil.getModel(), "", DeviceUtil.getAndroidOsVersion(), "Android",
                        TimeZone.getDefault().getID(), sourceType, sourceParameter,
                        DeviceUtil.getModel(), DeviceUtil.getBrand(),
                        ShareInfo.getInstance().getProvinceName() +
                                ShareInfo.getInstance().getCityName() +
                                ShareInfo.getInstance().getAreaName() +
                                ShareInfo.getInstance().getAddress()
                )
        );
    }

}
