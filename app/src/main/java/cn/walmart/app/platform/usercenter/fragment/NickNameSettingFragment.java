package cn.walmart.app.platform.usercenter.fragment;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.fragment.ForgotPasswordCodeFragment;
import cn.walmart.app.login.fragment.LoginBaseActivity;
import cn.walmart.app.platform.usercenter.fragment.paymentsetting.PaymentSettingsFragment;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.SeaEditText;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * @description : 设置 - 昵称修改
 */
public class NickNameSettingFragment extends BaseFragment implements View.OnClickListener {

    private final static String NICK_NAME = "name";
    private String nickName;

    public static NickNameSettingFragment newInstance(String name) {
        NickNameSettingFragment fragment = new NickNameSettingFragment();
        Bundle bundle = new Bundle();
        bundle.putString(NICK_NAME, name);
        fragment.setArguments(bundle);
        return fragment;
    }

    @BindView(R.id.et_keyword)
    SeaEditText et_keyword;
    @BindView(R.id.tv_num)
    TextView tv_num;

    @Override
    protected int getLayoutId() {
        return R.layout.nick_name_setting;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f7f7)
                .init();

    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        nickName = getArguments().getString(NICK_NAME);
        et_keyword.setText(nickName);
        tv_num.setText(nickName.length()+"/16");

        et_keyword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                tv_num.setText(s.length()+"/16");
            }
        });

    }

    @SuppressLint("CheckResult")
    private void saveUserInfo() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .updateNikeName(et_keyword.getText().toString())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    showToast("设置成功");
                    pop();
                }, throwable -> {
                });
    }

    @OnClick({R.id.iv_goback, R.id.tv_save})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_save:
                if(et_keyword.getText() != null){
                    if(et_keyword.getText().length() >16 || et_keyword.getText().length() < 2){
                        showToast("昵称要在2-16个字符内");
                        return;
                    }
                    saveUserInfo();
                }
                break;
        }
    }

}
