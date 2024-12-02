package cn.walmart.app.login.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.geetest.onelogin.OneLoginHelper;
import com.gyf.immersionbar.ImmersionBar;
import cn.walmart.app.utils.VerificationCodeView;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.event.UserEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.bean.LoginResult;
import cn.walmart.app.utils.CacheUtil;
//import cn.walmart.app.utils.PushUtils;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;

import org.greenrobot.eventbus.EventBus;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import retrofit2.http.Field;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/28 2:14
 * @description : 绑定手机号码 - 同意协议并登录
 */
public class BindPhoneCodeFragment extends LoginBaseFragment implements View.OnClickListener {

    public static final String MOBILE = "mobile";
    public static final String USER_UNION_LOGIN_ID = "unionLoginId";

    @BindView(R.id.iv_goback)
    ImageView goBack;
    @BindView(R.id.phone_code)
    VerificationCodeView phone_code;
    @BindView(R.id.bind_button)
    Button bind_button;
    @BindView(R.id.privacy_statement)
    TextView privacy_statement;
    @BindView(R.id.count_down_text)
    CountDownTimerButton countDownTimerButton;

    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;

    //手机号
    private String mobile;
    //
    private String unionLoginId;
    // 验证码
    private String phoneCode;

    @Override
    protected int getLayoutId() {
        return R.layout.bind_phone_code;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        mobile = getArguments().getString(MOBILE);
        unionLoginId = getArguments().getString(USER_UNION_LOGIN_ID);

        findViewById(R.id.iv_goback).setOnClickListener(this);
        findViewById(R.id.bind_button).setOnClickListener(this);
        findViewById(R.id.count_down_text).setOnClickListener(this);

        //一串带超链接的文本内容
        privacy_statement.setText(PrivacyAgreementText.getClickableHtml(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "login_protocol.txt"), getContext()));
        //这一句很重要，否则ClickableSpan内的onClick方法将无法触发！！
        privacy_statement.setMovementMethod(LinkMovementMethod.getInstance());

        countDownTimerButton.setStartTimerFlag(true);
        countDownTimerButton.startTimer();

        phone_code.setOnCodeFinishListener(new VerificationCodeView.OnCodeFinishListener() {
            @Override
            public void onTextChange(View view, String content) {
                // 输入的内容变化的监听
                bind_button.setEnabled(!StringUtil.isEmpty(content) && content.length() == 6);
            }

            @Override
            public void onComplete(View view, String content) {
                phoneCode = content;
            }
        });
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .init();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                back(Activity.RESULT_OK);
                break;
            case R.id.bind_button:
                // 同意协议并登录
                if(!cb_item_choice.isChecked()){
                    showToast("请阅读并勾选用户协议");
                    return;
                }
                verifySms();
                break;
            case R.id.count_down_text:
                // 获取验证码
                getSmsCode();
                break;
        }
    }

    /**
     * 微信和手机号绑定
     */
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.M)
    public void verifySms() {
        showLoading();

        Map<String, Object> option = new HashMap<>();
        option.put("unionLoginId", unionLoginId);
        option.put("mobile", mobile);
        option.put("captchas", phoneCode);
        option.put("platformId", "0");

        //AppUtil.hideSoftInputMethod(getContext(), phone_code);
        RetrofitClient.getInstance()
                .getNewApiService()
                .bindUnionMobile(unionLoginId, mobile, phoneCode, "0")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    hideLoading();

                    if (result != null && result.isSuccessful()) {

                        showToast("绑定成功");
                        //绑定成功，去登录
                        String token = result.getUt();
//                        EventBus.getDefault().post(new LoginSuccessEvent(token,this));
                        //这个页面在直接一键登录界面点击微信的的时候，LoginFragment还没创建，接收不到通知，手动处理成功操作

                        AccountHelper.getInstance().login(BindPhoneCodeFragment.this, token);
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
        //销毁登录相关页面
        finishAllActivities(Activity.RESULT_OK);
        //将一键登录页面隐藏
        OneLoginHelper.with().dismissAuthActivity();
    }

    public void setJiguang(Context context) {
        // 保存极光推送
        // 设置推送声音和震动
//        PushUtils.setNoticeAndZD(context);
    }

    /**
     * 获取验证码
     */
    @SuppressLint("CheckResult")
    public void getSmsCode() {
        Map<String, Object> options = new HashMap<>();
        options.put("mobile", mobile);
        options.put("captchasType", 5);
        options.put("type", 6);
        options.put("platformId", 3);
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

}
