package cn.walmart.app.wemother.login;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;
import com.tencent.mm.opensdk.modelmsg.SendAuth;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.ActivityEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.activity.HyperBaseActivity;
import cn.walmart.app.base.launcher.ProtocolDetailActivity;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.databinding.ActivityLoginBinding;
import cn.walmart.app.wemmodel.EntryTerm;
import cn.walmart.app.wemmodel.ResultCode;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.SignEntry;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.AuthEvent;
import cn.walmart.app.wemmodel.event.LoginSuccessEvent;
import cn.walmart.app.wemmodel.event.MoneyCardEvent;
import cn.walmart.app.wemmodel.event.UserEvent;
import cn.walmart.app.wemother.login.bean.DeviceInfo;
import cn.walmart.app.wemother.login.bean.EncryptionBean;
import cn.walmart.app.wemother.login.bean.LoginResult;
import cn.walmart.app.wemother.login.bean.LoginUTBean;
import cn.walmart.app.wemother.login.bean.SignEntryResponse;
import cn.walmart.app.wemother.login.bean.UserInfoBean;
import cn.walmart.app.wemother.login.bean.WXAccessTokenBean;
import cn.walmart.app.wemother.login.bean.WXLoginResultBean;
import cn.walmart.app.wemother.login.dialog.LoginFailureDialog;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.ClipboardManagerUtil;
import cn.walmart.app.wemutil.DeviceUtil;
import cn.walmart.app.wemutil.KeyboardUtils;
import cn.walmart.app.wemutil.NetworkUtils;
import cn.walmart.app.wemutil.RSAEncryption;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.wemwidget.listener.OnSimpleTextWatcher;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class LoginActivity extends HyperBaseActivity {
    private ActivityLoginBinding binding;

    private Disposable smsCodeDisposable;

    private boolean authing;
    private String unionLoginId;
    private String open_id;

    private String shareCode;
    private String sourceType;
    private String sourceParameter;
    boolean isFirst = true;
    Path path;
    ParamExt paramExt;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ImmersionBar.with(this)
                .statusBarColor("#0787F3")
                .fitsSystemWindows(true)
                .init();
        binding = ActivityLoginBinding.inflate(LayoutInflater.from(this));
        setContentView(binding.getRoot());
        initView();
        initListener();
        EventBus.getDefault().register(this);
        upStarEventPoint();
    }

    /**
     * 进入页面上报
     */
    private void upStarEventPoint() {

        Path path = new Path();
        path.pageUrl = getClass().getName(); // 页面路径
        path.path = BuriedPointConstantPath.app_launch; // 页面主路径
        path.pageName = "登录注册页"; // 页面名称
        path.pageId = ""; // 页面ID
        path.referPageUrl = ""; // 前向页面路径
        path.referPath = ""; // 前向页面主路径
        path.referPageName = ""; // 前向页面名称
        path.referPageId = ""; // 前向页面ID
        Log.d("===进入上报传参==", "==" + new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageViewPoint(isFirst, path, null);

    }

    @Override
    public void onStop() {
        super.onStop();
        upEndEventPoint();
    }

    /**
     * 页面离开上报
     */
    private void upEndEventPoint() {
        isFirst = false;
        Path path = new Path();
        path.pageUrl = getClass().getName(); // 页面路径
        path.path = BuriedPointConstantPath.app_launch; // 页面主路径
        path.pageName = "登录注册页"; // 页面名称
        path.pageId = ""; // 页面ID
        path.referPageUrl = ""; // 前向页面路径
        path.referPath = ""; // 前向页面主路径
        path.referPageName = ""; // 前向页面名称
        path.referPageId = ""; // 前向页面ID
        Log.d("===离开上报传参==", "==" + new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageLeavePoint(path, null);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (smsCodeDisposable != null && !smsCodeDisposable.isDisposed()) {
            smsCodeDisposable.dispose();
        }
        EventBus.getDefault().unregister(this);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initListener() {
        binding.getRoot().setOnTouchListener(new View.OnTouchListener() {
            private boolean newRound = true;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    if (newRound) {
                        newRound = false;
                        KeyboardUtils.hideSoftInput(LoginActivity.this);
                    }
                }
                if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    KeyboardUtils.hideSoftInput(LoginActivity.this);
                    newRound = true;
                }
                return false;
            }
        });

        binding.ivLoginBack.setOnClickListener(v -> finish());
        binding.btnLogin.setOnClickListener(this::login);
        binding.ivLoginWechat.setOnClickListener(this::wechatClick);
        binding.tvLoginWechat.setOnClickListener(this::wechatClick);
        binding.editPhoneNumber.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                binding.editPhoneNumber.getPaint().setFakeBoldText(s.length() > 0);
                binding.btnLogin.setEnabled(s.length() == 11 && Objects.requireNonNull(binding.editPhoneSmsCode.getText()).length() == 6 && binding.boxPrivacy.isChecked() && binding.boxSdk.isChecked());
                if (s.length() == 11) {
                    if (smsCodeDisposable == null || smsCodeDisposable.isDisposed()) {
                        binding.tvLoginSmsCode.setOnClickListener(LoginActivity.this::fetchSmsCode);
                        binding.tvLoginSmsCode.setTextColor(Color.parseColor("#0787F3"));
                    }
                    binding.tvMobileError.setVisibility(StringUtil.isMoile(s.toString()) ? View.GONE : View.VISIBLE);
                } else {
                    if (smsCodeDisposable == null || smsCodeDisposable.isDisposed()) {
                        binding.tvLoginSmsCode.setOnClickListener(null);
                        binding.tvLoginSmsCode.setTextColor(Color.parseColor("#888E91"));
                    }
                    binding.tvMobileError.setVisibility(View.GONE);
                }
                if (s.length() > 0 && s.charAt(0) != '1') {
                    binding.tvMobileError.setVisibility(View.VISIBLE);
                }
            }
        });
        binding.editPhoneSmsCode.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                binding.editPhoneSmsCode.getPaint().setFakeBoldText(s.length() > 0);
                binding.btnLogin.setEnabled(s.length() == 6 && Objects.requireNonNull(binding.editPhoneNumber.getText()).length() == 11 && binding.boxPrivacy.isChecked() && binding.boxSdk.isChecked());
                if (binding.tvSmsCodeError.getVisibility() == View.VISIBLE) {
                    binding.tvSmsCodeError.setVisibility(View.GONE);
                }
            }
        });
        binding.editPhoneInviteCode.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                binding.editPhoneInviteCodeError.setVisibility(View.GONE);
                binding.editPhoneInviteCode.getPaint().setFakeBoldText(s.length() > 0);
            }
        });
        binding.boxPrivacy.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                binding.btnLogin.setEnabled(binding.editPhoneSmsCode.length() == 6 && Objects.requireNonNull(binding.editPhoneNumber.getText()).length() == 11 && binding.boxPrivacy.isChecked() && binding.boxSdk.isChecked());
            }
        });
        binding.boxSdk.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                binding.btnLogin.setEnabled(binding.editPhoneSmsCode.length() == 6 && Objects.requireNonNull(binding.editPhoneNumber.getText()).length() == 11 && binding.boxPrivacy.isChecked() && binding.boxSdk.isChecked());
            }
        });
    }

    private void initView() {
        initPrivacyText();
        initSDKText();
        shareCode = CacheUtil.loadPrefsString(App.getInstance(), "shareCode", "");
        sourceType = CacheUtil.loadPrefsString(App.getInstance(), "sourceType", "");
        sourceParameter = CacheUtil.loadPrefsString(App.getInstance(), "sourceParameter", "");
    }

    private Observable<List<EntryTerm>> fetchProtocol(int protocolId) {
        return RetrofitClient.getInstance().getNewApiService()
                .getEntryTermsList(1, 1, new int[]{protocolId})
                .map(new ResultCodeTransformFunction<>())
                .timeout(5, TimeUnit.SECONDS)
                .compose(this.bindUntilEvent(ActivityEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    private void switchBindPhoneModel() {
        binding.groupRegister.setVisibility(View.VISIBLE);
        binding.groupWechatLogin.setVisibility(View.GONE);
        binding.editPhoneNumber.setText("");
        binding.editPhoneSmsCode.setText("");
        binding.editPhoneInviteCode.setText("");
    }

    private void wechatClick(View view) {
        if (!(binding.boxPrivacy.isChecked() && binding.boxSdk.isChecked())) {
            showTipsDialog(1);
            return;
        }
        IWXAPI api = WXAPIFactory.createWXAPI(this, Constant.sdk.tencent.WE_CHAT_APP_ID);
        if (!api.isWXAppInstalled()) {
            showToast("请先安装微信客户端");
            return;
        }
        SendAuth.Req req = new SendAuth.Req();
        req.scope = "snsapi_userinfo";
        req.state = getString(R.string.app_name) + "微信登录";
        authing = api.sendReq(req);
    }

    private void login(View view) {
        if (!(binding.boxPrivacy.isChecked() && binding.boxSdk.isChecked())) {
            showTipsDialog(0);
            return;
        }
        String phone = Objects.requireNonNull(binding.editPhoneNumber.getText()).toString();
        if (!StringUtil.isMoile(phone)) {
            showToast("请输入正确手机号");
            return;
        }
        showLoading();
        Disposable subscribe = (binding.groupRegister.getVisibility() == View.VISIBLE ? bindPhone() : gotoLogin())
                .flatMap(it -> {
                    final String json = CacheUtil.loadPrefsString(getApplicationContext(), "entry_protocol", null);
                    final List<SignEntry> entries = new Gson().fromJson(json, new TypeToken<List<SignEntry>>() {
                    }.getType());
                    if (entries != null && it != null && it.getSuccess()) {
                        return signEntry(entries).flatMap(result -> Observable.just(it));
                    }
                    if (it != null) {
                        return Observable.just(it);
                    } else {
                        getParamExt().setStatus("fail");
                        String errorMsg = "";
                        if (it.getCode().equals("10019")) {
                            errorMsg = "验证码有误";
                        } else if (it.getCode().equals("010205")) {
                            errorMsg = "验证码已过期，请重新获取";
                        } else if (it.getCode().equals("010736")) {
                            errorMsg = "邀请码有误";
                        }
                        getParamExt().setError(errorMsg);
                        addResult();
                        return Observable.error(new RuntimeException("未知错误"));
                    }
                })
                .subscribe(result -> {
                            if (result != null && result.getSuccess()) {
                                if (binding.groupRegister.getVisibility() == View.VISIBLE) {
                                    showToast("绑定成功");
                                }


                                if (!StringUtil.isEmpty((binding.editPhoneInviteCode.getText()).toString()) && !StringUtil.isEmpty(result.getData().getMessage())) {
                                    binding.editPhoneInviteCodeError.setVisibility(View.VISIBLE);
                                    return;
                                } else {
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            ToastUtil.alertCenter(LoginActivity.this, "登录成功");
                                        }
                                    });
                                }


                                if (result.getData().getIsNew()) {
                                    EventBus.getDefault().post(new MoneyCardEvent());
                                }
                                ShareInfo.getInstance().setNew(result.getData().getIsNew());
                                CacheUtil.removePrefs(App.getInstance(), "shareCode");
                                CacheUtil.removePrefs(App.getInstance(), "sourceType");
                                CacheUtil.removePrefs(App.getInstance(), "sourceParameter");
                                ClipboardManagerUtil.clearFirstClipboard(this);
                                UserInfoBean userInfoBean = getUserInfoBean(phone);
                                AccountHelper.getInstance().setUserInfo(userInfoBean);
                                String isnew = result.getData().isNew() ? "yes" : "no";
                                upLoginEventPoint("success", isnew, null, null);
                                EventBus.getDefault().post(new LoginSuccessEvent(result.getData().getUt(), null));
                                getParamExt().setStatus("success");
                                addResult();
                            } else {
                                assert result != null;
                                if (result.getData() != null) {
                                    String isnew = result.getData().isNew() ? "yes" : "no";
                                    upLoginEventPoint("fail", isnew, null, result.getMessage());
                                }
                                if (result.getCode().equals("010019")) {
                                    binding.tvSmsCodeError.setVisibility(View.VISIBLE);
                                } else if (result.getCode().equals("010736")) {
                                    binding.editPhoneInviteCodeError.setVisibility(View.VISIBLE);
                                } else {
                                    LoginFailureDialog loginFailureDialog = new LoginFailureDialog(LoginActivity.this, result.getMessage());
                                    loginFailureDialog.setCanceledOnTouchOutside(false);
                                    loginFailureDialog.setCancelable(false);
                                    loginFailureDialog.show();
                                }
                                getParamExt().setStatus("fail");
                                addResult();
                            }
                            hideLoading();
                        }, throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                            upLoginEventPoint("fail", null, null, throwable.getMessage());
                            hideLoading();
                            getParamExt().setStatus("fail");
                            addResult();
                        }
                );
    }

    /**
     * 登录上报
     */
    private void upLoginEventPoint(String status, String is_first_time, String invite_user, String error) {
//        org.json.JSONObject jsonObject=new org.json.JSONObject();
//        try {
//            jsonObject.put("status",status+"");//成功：success，失败：fail
//            jsonObject.put("is_first_time",is_first_time);//是否首次登录（新注册用户）：yes/no，账号注销后再次登录也算首次。
//            if(!TextUtils.isEmpty(unionLoginId)){
//                jsonObject.put("union_id",unionLoginId);//微信用户id，微信授权登录时上报
//                jsonObject.put("open_id",open_id);//微信open_id，微信授权登录时上报
//                jsonObject.put("type","wechat");//"账号登录：wechat 微信登录：account"
//
//            }else {
//                jsonObject.put("type","account");//"账号登录：wechat 微信登录：account"
//
//            }
//
//            jsonObject.put("invite_code",Objects.requireNonNull(binding.editPhoneInviteCode.getText()).toString());//用户注册或登录时填写成功的邀请码
//            jsonObject.put("invite_user",invite_user);//通过活动裂变带来的新注册用户，上报邀请人的user_id
//            jsonObject.put("error",error);//登录失败原因：待开发侧补充失败类型枚举
//
//        } catch (JSONException e) {
//            throw new RuntimeException(e);
//        }
        ParamExt paramExt = new ParamExt();
        paramExt.setStatus(status);
        paramExt.setIs_first_time(is_first_time);
        paramExt.setInvite_code(Objects.requireNonNull(binding.editPhoneInviteCode.getText()).toString());
        if (!TextUtils.isEmpty(unionLoginId)) {
            paramExt.setUnion_id(unionLoginId);
            paramExt.setOpen_id(open_id);
            paramExt.setType("微信登录：wechat");
        } else {
            paramExt.setType("账号登录：account");
        }

        Log.d("===进入上报传参==", new Gson().toJson(paramExt) + "==" + new Gson().toJson(getPath()));
        BuriedPointUtil.getInstance().addPageViewPoint(true, getPath(), paramExt);


    }

    @NonNull
    private static UserInfoBean getUserInfoBean(String phone) {
        UserInfoBean userInfoBean = new UserInfoBean();
        UserInfoBean.UserInfo userInfo = new UserInfoBean.UserInfo();
        String phoneNumber = phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
        userInfo.setMobile(phoneNumber);
        UserInfoBean.Data data = new UserInfoBean.Data();
        data.setUserInfo(userInfo);
        userInfoBean.setData(data);
        return userInfoBean;
    }

    private void fetchSmsCode(View view) {
        if (!StringUtil.isMoile(Objects.requireNonNull(binding.editPhoneNumber.getText()).toString())) {
            showToast("请输入正确手机号");
            return;
        }
        if (!(binding.boxPrivacy.isChecked() && binding.boxSdk.isChecked())) {
            showTipsDialog(2);
            return;
        }
        showLoading();
        Disposable subscribe = getSmsCode(binding.groupRegister.getVisibility() == View.VISIBLE ? 9 : 6)
                .subscribe(
                        result -> {
                            if (!result.getSuccess()) {
                                showToast(result.getErrorMessage());
                            } else {
                                binding.tvLoginSmsCode.setTextColor(Color.parseColor("#111314"));
                                binding.tvLoginSmsCode.setOnClickListener(null);
                                smsCodeDisposable = createSmsCodeDisposable().subscribe(
                                        timeLeft -> {
                                            binding.tvLoginSmsCode.setText(String.format(Locale.getDefault(), "%d S", timeLeft));
                                        },
                                        t -> {
                                        },
                                        () -> {
                                            binding.tvLoginSmsCode.setText("重新获取");
                                            if (binding.editPhoneNumber.getText().toString().length() == 11) {
                                                binding.tvLoginSmsCode.setTextColor(Color.parseColor("#0787F3"));
                                                binding.tvLoginSmsCode.setOnClickListener(this::fetchSmsCode);
                                            } else {
                                                binding.tvLoginSmsCode.setOnClickListener(null);
                                                binding.tvLoginSmsCode.setTextColor(Color.parseColor("#888E91"));
                                            }
                                        }
                                );
                            }
                            hideLoading();
                        }, throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                            hideLoading();
                        }
                );
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onLoginSuccess(LoginSuccessEvent event) {
        AccountHelper.getInstance().login(null, event.getToken());
        EventBus.getDefault().post(new UserEvent(this, UserEvent.TYPE_LOGIN));
        setResult(Activity.RESULT_OK);
        finish();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onAuthEvent(AuthEvent event) {
        if (authing) {
            authing = false;
            if (TextUtils.isEmpty(event.getCode())) {
                showToast("第三方授权登录失败");
                return;
            }
            showLoading();
            Disposable subscribe = wxLogin(event.getCode())
                    .subscribe(
                            result -> {
                                if (result != null) {
                                    if (result.getData().getNeedBind()) {
                                        unionLoginId = result.getData().getUnionLoginId();
                                        switchBindPhoneModel();
                                    } else {
                                        EventBus.getDefault().post(new LoginSuccessEvent(result.getData().getUt(), null));
                                    }
                                } else {
                                    showToast("登录失败,数据对象为空");
                                }
                                hideLoading();
                            }, throwable -> {
                                Timber.e(throwable);
                                showToast(throwable.getMessage());
                                hideLoading();
                            }
                    );
        }
    }

    private Observable<Long> createSmsCodeDisposable() {
        return Observable.interval(0, 1, TimeUnit.SECONDS)
                .take(60)
                .map(aLong -> 60 - aLong)
                .observeOn(AndroidSchedulers.mainThread());
    }

    private void initPrivacyText() {
        textSpannable(
                binding.tvLoginPrivacy,
                "我已认真阅读并同意沃尔玛《隐私政策》和《用户服务协议》并授权沃尔玛使用该账号信息",
                new String[]{"《隐私政策》", "《用户服务协议》"},
                new View.OnClickListener[]{
                        view -> {
                            bumpProtocolPage(1001);
                        },
                        view -> {
                            bumpProtocolPage(1002);
                        }
                }
        );
    }

    private void initSDKText() {
        textSpannable(
                binding.tvLoginSdk,
                "我已认真阅读并同意沃尔玛《SDK获取个人信息条款》和《与第三方共享信息条款》",
                new String[]{"《SDK获取个人信息条款》", "《与第三方共享信息条款》"},
                new View.OnClickListener[]{
                        view -> {
                            bumpProtocolPage(1003);
                        },
                        view -> {
                            bumpProtocolPage(1004);
                        }
                }
        );
    }

    public Observable<LoginUTBean> gotoLogin() {
        return getEncryption()
                .flatMap(it -> {
                    String mobile = RSAEncryption.getRSAEncryption(
                            it.getData().getVersion(),
                            it.getData().getPublicKey(),
                            Objects.requireNonNull(binding.editPhoneNumber.getText()).toString()
                    );
                    String phoneCode = Objects.requireNonNull(binding.editPhoneSmsCode.getText()).toString();
                    Map<String, Object> options = getStringObjectMap(mobile, phoneCode);
                    return RetrofitClient.getInstance()
                            .getNewApiService()
                            .updateLogin(options)
                            .compose(this.bindUntilEvent(ActivityEvent.DESTROY))
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread());
                });
    }

    @NonNull
    private Map<String, Object> getStringObjectMap(String mobile, String phoneCode) {
        Map<String, Object> options = new HashMap<>();
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null) {
            positioner = "";
        }
        options.put("positioner", positioner);
        options.put("mobile", mobile);
        options.put("shareCode", shareCode);
        options.put("captchas", phoneCode);
        options.put("bpId", Objects.requireNonNull(binding.editPhoneInviteCode.getText()).toString());
        options.put("deviceInfo", getDeviceInfo());
        return options;
    }

    public Observable<LoginResult> getSmsCode(int scene) {
        return getEncryption()
                .flatMap(it -> {
                    Map<String, Object> options = new HashMap<>();
                    options.put("mobile", RSAEncryption.getRSAEncryption(
                            it.getData().getVersion(),
                            it.getData().getPublicKey(),
                            Objects.requireNonNull(binding.editPhoneNumber.getText()).toString()
                    ));
                    options.put("scene", scene);
                    return RetrofitClient.getInstance()
                            .getNewApiService()
                            .sendCaptchasNew(options)
                            .compose(this.bindUntilEvent(ActivityEvent.DESTROY))
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread());
                });


    }

    public Observable<SignEntryResponse> signEntry(List<SignEntry> signEntries) {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .signEntryTerms(signEntries)
                .compose(this.bindUntilEvent(ActivityEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    private Observable<EncryptionBean> getEncryption() {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getEncryption()
                .compose(this.bindUntilEvent(ActivityEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Observable<WXAccessTokenBean> getToken(String code) {
        String url = "https://api.weixin.qq.com/sns/oauth2/access_token?appid="
                + Constant.sdk.tencent.WE_CHAT_APP_ID
                + "&secret=" + Constant.sdk.tencent.WE_CHAT_APPSECRET
                + "&code=" + code + "&grant_type=authorization_code";
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getWXToken(url)
                .compose(this.bindUntilEvent(ActivityEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    private Observable<ResultCode<WXLoginResultBean>> wxLogin(String code) {
        return getToken(code)
                .flatMap(it -> {
                    Map<String, Object> options = new HashMap<>();
                    open_id = it.getOpenid();
                    options.put("openId", it.getOpenid());
                    options.put("token", it.getAccess_token());
                    options.put("deviceInfo", getDeviceInfo());
                    return RetrofitClient.getInstance()
                            .getNewApiService()
                            .appLoginWXNew(options)
                            .compose(this.bindUntilEvent(ActivityEvent.DESTROY))
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread());
                });
    }

    private Observable<LoginUTBean> bindPhone() {
        return getEncryption()
                .flatMap(it -> {
                    Map<String, Object> options = new HashMap<>();
                    String positioner = ShareInfo.getInstance().getPositioner();
                    if (positioner == null) {
                        positioner = "";
                    }
                    options.put("positioner", positioner);
                    options.put("shareCode", shareCode);
                    options.put("captchas", Objects.requireNonNull(binding.editPhoneSmsCode.getText()).toString());
                    options.put("mobile", RSAEncryption.getRSAEncryption(
                            it.getData().getVersion(),
                            it.getData().getPublicKey(),
                            Objects.requireNonNull(binding.editPhoneNumber.getText()).toString()
                    ));
                    options.put("unionLoginId", unionLoginId);
                    options.put("bpId", Objects.requireNonNull(binding.editPhoneInviteCode.getText()).toString());
                    options.put("deviceInfo", getDeviceInfo());
                    return RetrofitClient.getInstance()
                            .getNewApiService()
                            .bindUnionMobileNew(options)
                            .compose(this.bindUntilEvent(ActivityEvent.DESTROY))
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread());
                });
    }

    private String getDeviceInfo() {

        String ip = NetworkUtils.getWiFiIPAddress(this);
        if (StringUtil.isEmpty(ip)) {
            ip = NetworkUtils.getLocalIPAddress();
        }
        ShareInfo shareInfo = ShareInfo.getInstance();
        if (shareInfo == null) {
            return new Gson().toJson(
                    new DeviceInfo(ip, DeviceUtil.getModel(), "", DeviceUtil.getAndroidOsVersion(), "Android",
                            TimeZone.getDefault().getID(), sourceType, sourceParameter,
                            DeviceUtil.getModel(), DeviceUtil.getBrand(),
                            ""
                    )
            );
        } else {

            return new Gson().toJson(
                    new DeviceInfo(ip, DeviceUtil.getModel(), "", DeviceUtil.getAndroidOsVersion(), "Android",
                            TimeZone.getDefault().getID(), sourceType, sourceParameter,
                            DeviceUtil.getModel(), DeviceUtil.getBrand(),
                            (StringUtil.isEmpty(shareInfo.getProvinceName()) ? "" : shareInfo.getProvinceName()) +
                                    (StringUtil.isEmpty(shareInfo.getCityName()) ? "" : shareInfo.getCityName()) +
                                    (StringUtil.isEmpty(shareInfo.getAreaName()) ? "" : shareInfo.getAreaName()) +
                                    (StringUtil.isEmpty(shareInfo.getAddress()) ? "" : shareInfo.getAddress())
                    )
            );
        }
    }

    private void showTipsDialog(int source) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_layout);
        Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        dialog.getWindow().setAttributes(params);
        Button cancelButton = dialog.findViewById(R.id.btn_cancel);
        Button confirmButton = dialog.findViewById(R.id.btn_ok);
        TextView textView = dialog.findViewById(R.id.message);
        textSpannable(
                textView,
                "请阅读并同意沃尔玛《隐私政策》、《用户服务协议》、《SDK获取个人信息条款》、《与第三方共享信息条款》并授权沃尔玛使用该账号信息",
                new String[]{"《隐私政策》", "《用户服务协议》", "《SDK获取个人信息条款》", "《与第三方共享信息条款》"},
                new View.OnClickListener[]{
                        view -> bumpProtocolPage(1001),
                        view -> bumpProtocolPage(1002),
                        view -> bumpProtocolPage(1003),
                        view -> bumpProtocolPage(1004)
                }
        );
        cancelButton.setOnClickListener(v -> dialog.dismiss());
        confirmButton.setOnClickListener(v -> {
            binding.boxSdk.setChecked(true);
            binding.boxPrivacy.setChecked(true);
            if (source == 0) {
                login(null);
            } else if (source == 1) {
                wechatClick(null);
            } else {
                fetchSmsCode(null);
            }
            dialog.dismiss();
        });
        dialog.show();
    }

    private void bumpProtocolPage(int protocolId) {
        Disposable subscribe = fetchProtocol(protocolId)
                .subscribe(
                        result -> {
                            if (result == null || result.isEmpty()) {
                                showToast("获取协议内容失败");
                                return;
                            }
                            Intent intent = new Intent(this, ProtocolDetailActivity.class);
                            intent.putExtra("protocolId", protocolId);
                            intent.putExtra("detail", result.get(0));
                            startActivity(intent);
                        }, throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                        }
                );
    }

    private void textSpannable(TextView textView, String content, String[] links, View.OnClickListener[] listener) {
        SpannableString spannableString = new SpannableString(content);
        for (int i = 0; i < links.length; i++) {
            String link = links[i];
            int start = content.indexOf(link);
            int end = start + link.length();
            int finalI = i;
            spannableString.setSpan(new ClickableSpan() {
                @Override
                public void onClick(@NonNull View widget) {
                    if (listener != null && listener[finalI] != null) {
                        listener[finalI].onClick(widget);
                    }
                }

                @Override
                public void updateDrawState(@NonNull TextPaint textPaint) {
                    super.updateDrawState(textPaint);
                    textPaint.setColor(Color.parseColor("#0787F3"));
                    textPaint.setUnderlineText(false);
                }
            }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        textView.setText(spannableString);
        textView.setMovementMethod(LinkMovementMethod.getInstance());
        textView.setHighlightColor(Color.TRANSPARENT);
    }

    private Path getPath() {
        if (path == null) {
            path = new Path();
            path.pageUrl = getClass().getName(); // 页面路径
            path.path = BuriedPointConstantPath.app_launch; // 页面主路径
            path.pageName = "登录注册页"; // 页面名称
            path.pageId = ""; // 页面ID
            path.referPageUrl = ""; // 前向页面路径
            path.referPath = ""; // 前向页面主路径
            path.referPageName = ""; // 前向页面名称
            path.referPageId = ""; // 前向页面ID
        }

        return path;
    }


    private void addResult() {
        BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.return_status, "return_login_status", getParamExt(), getPath());

    }

    private ParamExt getParamExt() {
        if (paramExt == null) {
            paramExt = new ParamExt();
        }
        return paramExt;
    }


}
