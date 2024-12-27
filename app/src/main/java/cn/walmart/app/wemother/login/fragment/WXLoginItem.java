package cn.walmart.app.wemother.login.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.AttributeSet;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import com.tencent.mm.opensdk.modelmsg.SendAuth;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.HashMap;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.event.AuthEvent;
import cn.walmart.app.wemmodel.event.LoginSuccessEvent;
import cn.walmart.app.wemother.login.bean.WXAccessTokenBean;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class WXLoginItem extends LinearLayout implements View.OnClickListener {

    Button wx_login;
    BaseFragment mFragment;
    boolean isChecked;
    boolean isOneLogin;
    //是否正在授权
    private boolean mAuthing;

    public WXLoginItem(Context context) {
        super(context);
    }

    public void setFragment(BaseFragment fragment) {
        mFragment = fragment;
    }

    public void setChecked(boolean isChecked) {
        this.isChecked = isChecked;
    }

    public void setOneLogin(boolean isOneLogin) {
        this.isOneLogin = isOneLogin;
    }

    public WXLoginItem(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public WXLoginItem(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        findViewById(R.id.wx_login).setOnClickListener(this);

//        EventBus.getDefault().register(this);
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        switch (id) {
            case R.id.wx_login:
                if (mFragment instanceof LoginFragment) {
                    if (!((LoginFragment) mFragment).getCbChoice()) {
                        mFragment.showToast("请阅读并勾选用户协议");
                        return;
                    }
                }
                if (isOneLogin) {
                    if (!isChecked) {
                        mFragment.showToast("请阅读并勾选用户协议");
                        return;
                    }
                }
                weixinLogin();
                break;
        }
    }

    private void weixinLogin() {
        IWXAPI api = WXAPIFactory.createWXAPI(mFragment.getContext(), Constant.sdk.tencent.WE_CHAT_APP_ID);
        SendAuth.Req req = new SendAuth.Req();
        req.scope = "snsapi_userinfo";
        req.state = mFragment.getString(R.string.app_name) + "微信登录";
        mAuthing = api.sendReq(req);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onAuthEvent(AuthEvent event) {
        switch (event.getType()) {
            case AuthEvent.TYPE_WEIXIN: {
                if (mAuthing) {
                    mAuthing = false;
                    //拿到微信返回的Code
                    getToken(event.getCode());
                    //getWhetherBindPhone(event.getCode());
                }
            }
            break;
        }
    }

    @SuppressLint("CheckResult")
    public void getToken(String code) {
        String url = "https://api.weixin.qq.com/sns/oauth2/access_token?appid="
                + Constant.sdk.tencent.WE_CHAT_APP_ID
                + "&secret=" + Constant.sdk.tencent.WE_CHAT_APPSECRET
                + "&code=" + code + "&grant_type=authorization_code";
        RetrofitClient.getInstance()
                .getNewApiService()
                .getWXToken(url)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(wXAccessTokenBean -> {
                    LoginWX(wXAccessTokenBean);
                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    mFragment.showToast(throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void LoginWX(WXAccessTokenBean wxAccessTokenBean) {
        Map<String, Object> options = new HashMap<>();
        options.put("openId",wxAccessTokenBean.getOpenid());
        options.put("token",wxAccessTokenBean.getAccess_token());
        options.put("deviceInfo","{\"OS\":\"Android 12\",\"brand\":\"huawei\",\"model\":\"FIN-AL60\",\"loginAddress\":\"辽宁省大连金州区\"}" );
        RetrofitClient.getInstance()
                .getNewApiService()
                .appLoginWXNew(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    if (result != null && result.getData().getNeedBind()) {
                        Intent intent = LoginBaseActivity.getIntentWithFragment(mFragment.getActivity(), BindPhoneFragment.class);
                        intent.putExtra(BindPhoneFragment.USER_UNION_LOGIN_ID, result.getData().getUnionLoginId());
                        mFragment.getActivity().startActivity(intent);
                    } else {
                        String token = result.getData().getUt();
                        EventBus.getDefault().post(new LoginSuccessEvent(token, mFragment));
                    }

                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    mFragment.showToast(throwable.getMessage());
                });
    }
}
