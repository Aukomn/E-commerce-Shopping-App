package com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.dx.mobile.captcha.DXCaptchaEvent;
import com.dx.mobile.captcha.DXCaptchaListener;
import com.geetest.onelogin.OneLoginHelper;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.event.LoginSuccessEvent;
import com.yijiago.ecstore.event.UserEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.fragment.CaptchaDialog;
import com.yijiago.ecstore.login.fragment.LoginBaseActivity;
import com.yijiago.ecstore.login.fragment.LoginBaseFragment;
import com.yijiago.ecstore.login.fragment.LoginCodeFragment;
import com.yijiago.ecstore.login.fragment.LoginPasswordFragment;
import com.yijiago.ecstore.login.fragment.PrivacyAgreementText;
import com.yijiago.ecstore.login.fragment.WXLoginItem;
import com.yijiago.ecstore.platform.shopdetails.fragment.PlatformShopSearchResultFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.PushUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

public class SettingPayPasswordFragment extends LoginBaseFragment implements View.OnClickListener {

    public static final String EXTRA_KEY_SET_TYPE = "setType";
    public static final int EXTRA_KEY_SET_TYPE_CHANGE = 1;
    public static final int EXTRA_KEY_SET_TYPE_FORGET = 2;
    int setType;

    @BindView(R.id.iv_goback)
    ImageView goBack;

    @BindView(R.id.phone_number)
    EditText phone_number;

    @BindView(R.id.get_code_button)
    Button get_code_button;

    @BindView(R.id.title)
    TextView title;

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        setType = CacheUtil.getObject(getContext(),SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE);
        if(setType == EXTRA_KEY_SET_TYPE_CHANGE){
            title.setText("设置支付密码");
        }else if(setType == EXTRA_KEY_SET_TYPE_FORGET){
            title.setText("忘记支付密码");
        }

        findViewById(R.id.iv_goback).setOnClickListener(this);
        findViewById(R.id.get_code_button).setOnClickListener(this);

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
                get_code_button.setEnabled(!StringUtil.isEmpty(s));
            }
        });

    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){

            case R.id.iv_goback:
                back(Activity.RESULT_OK);
                break;
            case R.id.get_code_button:
                //顶像
                //showDialog();
                getSmsCode();
                break;
        }

    }

    public void getSmsCode() {
        Map<String, Object> options = new HashMap<>();
        options.put("mobile",phone_number.getText().toString());
        options.put("platformId",3);
        options.put("type",10);
        RetrofitClient.getInstance()
                .getNewApiService()
                .sendCaptchas(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(MmsCode -> {
                    hideLoading();
                    //start(LoginCodeFragment.newInstance(phone_number.getText().toString()));
                    Intent intent = LoginBaseActivity.getIntentWithFragment(getActivity(), SettingPayPasswordCodeFragment.class);
                    intent.putExtra(SettingPayPasswordCodeFragment.MOBILE, phone_number.getText().toString());
                    CacheUtil.saveObject(getContext(),EXTRA_KEY_SET_TYPE,setType);
                    getActivity().startActivity(intent);

                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());

                    showToast(throwable.getMessage());
                });

    }

    public void showDialog() {
        final CaptchaDialog mCaptDialog = new CaptchaDialog(getContext());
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
                        getDxTokenVerification(map.get("token")+"");
                        break;
                }
            }
        });

        if (!mCaptDialog.isShowing()) {
            mCaptDialog.show();
        }
    }

    //顶像token验证
    public void getDxTokenVerification(String token) {

        Map<String, Object> options = new HashMap<>();
        options.put("mobile",phone_number.getText().toString());
        options.put("token",token);
        RetrofitClient.getInstance()
                .getNewApiService()
                .dxCheckToken(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(DXVerificationResultsBean -> {
                    hideLoading();
                    if(DXVerificationResultsBean != null && "0".equals(DXVerificationResultsBean.getData().getResult())){
                        showToast("图形验证成功");
                        getSmsCode();
                    }

                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());

                    showToast(throwable.getMessage());
                });
    }


    @Override
    protected int getLayoutId() {
        return R.layout.setting_pay_password;
    }


}
