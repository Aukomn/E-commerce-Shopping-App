package cn.walmart.app.login.fragment;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.event.LoginSuccessEvent;
import cn.walmart.app.event.UserEvent;
import cn.walmart.app.login.AccountHelper;
//import cn.walmart.app.utils.PushUtils;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import butterknife.BindView;
//import cn.jpush.android.api.JPushInterface;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class OneKeyLoginFragment extends LoginBaseFragment implements View.OnClickListener {

    @BindView(R.id.iv_goback)
    ImageView goBack;
    @BindView(R.id.privacy_statement)
    TextView privacy_statement;
    @BindView(R.id.one_key_login)
    Button one_key_login;
    @BindView(R.id.other_phone_login)
    Button other_phone_login;
    //是否正在授权
    private boolean mAuthing;
    private WXLoginItem WXItem;

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        findViewById(R.id.iv_goback).setOnClickListener(this);
        findViewById(R.id.one_key_login).setOnClickListener(this);
        findViewById(R.id.other_phone_login).setOnClickListener(this);
        WXItem = findViewById(R.id.wx_login_ly);
        WXItem.setFragment(this);

        //一串带超链接的文本内容
        privacy_statement.setText(PrivacyAgreementText.getClickableHtml(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "login_protocol.txt"), getContext()));
        //这一句很重要，否则ClickableSpan内的onClick方法将无法触发！！
        privacy_statement.setMovementMethod(LinkMovementMethod.getInstance());


        EventBus.getDefault().register(this);

    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
    }

    @Override
    public void onDestroy() {
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {

            case R.id.iv_goback:
                //getActivity().onBackPressed();
                //getActivity().finish();
                back(Activity.RESULT_OK);
                break;
            case R.id.one_key_login:
                //showDialog();
                //getWhetherBindCard();
                break;
            case R.id.other_phone_login:
                //start(new LoginPasswordFragment());
                Intent intent = LoginBaseActivity.getIntentWithFragment(getActivity(), LoginFragment.class);
                getActivity().startActivity(intent);
                break;
        }

    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onLoginSuccess(LoginSuccessEvent loginSuccessEvent) {
        AccountHelper.getInstance().login(OneKeyLoginFragment.this, loginSuccessEvent.getToken());
        //CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.id", loginSuccessEvent.getUserId());

        onLogin();

    }

    protected void onLogin() {
        bundleAlias();

    }


    public void bundleAlias() {
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .bundleAlias(JPushInterface.getRegistrationID(this.getActivity()), 1)
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(MmsCode -> {
//                    if (MmsCode.isSuccessful()) {
//                        JPushInterface.setAlias(this.getActivity(), 1, MmsCode.getData());
//                        setJiguang(getContext());
//                        EventBus.getDefault().post(new UserEvent(this, UserEvent.TYPE_LOGIN));
//                        finishAllActivities(Activity.RESULT_OK);
//                    }
//                }, throwable -> {
//                    EventBus.getDefault().post(new UserEvent(this, UserEvent.TYPE_LOGIN));
//                    finishAllActivities(Activity.RESULT_OK);
//                });

    }

    public void setJiguang(Context context) {
        // 保存极光推送
        saveRejId(context);
        // 设置推送声音和震动
//        PushUtils.setNoticeAndZD(context);
    }

    private void saveRejId(final Context context) {
        /*String registrationID = JPushInterface.getRegistrationID(context);
        SaveRegistrationIdTask task = new SaveRegistrationIdTask() {
            @Override
            public void onSuccess(HttpJsonAsyncTask task, JSONObject object) {
            }
        };
        task.setRegistrationID(registrationID);
        task.start();*/
    }


    @Override
    protected int getLayoutId() {
        return R.layout.one_key_login_phone;
    }


}
