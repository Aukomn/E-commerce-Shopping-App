package cn.walmart.app.wemusercenter.usercenter.fragment;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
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
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.fragment.ForgotPasswordCodeFragment;
import cn.walmart.app.wemother.login.fragment.LoginBaseActivity;
import cn.walmart.app.wemusercenter.usercenter.fragment.authority.PermissionListFragment;
import cn.walmart.app.wemusercenter.usercenter.fragment.paymentsetting.PaymentSettingsFragment;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.StringUtil;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/24 0:53
 * @description : 设置 - 安全中心
 */
public class SecurityCenterFragment extends BaseFragment implements View.OnClickListener {

    private static final String EXTRA_IS_PERFECT = "isPerfect";
    int isPerfect;

    public static SecurityCenterFragment newInstance(int isPerfect) {
        SecurityCenterFragment fragment = new SecurityCenterFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_IS_PERFECT, isPerfect);
        fragment.setArguments(bundle);
        return fragment;
    }

    @BindView(R.id.phone_num)
    TextView phoneNum;
    @BindView(R.id.tv_pay_password_is_set)
    TextView tv_pay_password_is_set;
    @BindView(R.id.tv_user_is_set)
    TextView tv_user_is_set;

    @Override
    protected int getLayoutId() {
        return R.layout.security_center_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();

    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        isPerfect = getArguments().getInt(EXTRA_IS_PERFECT);

        // 设置手机号
        String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        if (!StringUtil.isEmpty(mobile)) {
            String phoneNumber = mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            phoneNum.setText(phoneNumber);
        }
        if(isPerfect == 1){
            tv_user_is_set.setText("已完善");
        }

        // 查询支付密码有没有设置
        savePrescriptionInfo();
    }

    /**
     * 请求接口 - 查询支付密码有没有设置
     */
    @SuppressLint("CheckResult")
    private void savePrescriptionInfo() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .payInfo()
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.getHasPayPassword()) {
                        tv_pay_password_is_set.setText("已设置");
                    } else {
                        tv_pay_password_is_set.setText("未设置");
                    }
                }, throwable -> {
                });
    }

    @OnClick({R.id.iv_goback, R.id.ly_binding_phone, R.id.ly_login_password,
            R.id.ly_pay_password, R.id.ly_cancellation_account, R.id.ly_user_set, R.id.ly_permission_management})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.ly_binding_phone:
                break;
            case R.id.ly_login_password:
                // 登录密码
                //这里和登录忘记密码公用一个ForgotPasswordFragment，后续更改一下，因为从这里进，默认了手机号，不用再填手机号了
                Intent forgotPasswordIntent = LoginBaseActivity.getIntentWithFragment(getActivity(), ForgotPasswordCodeFragment.class);
                String mobeil = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getMobile();
                forgotPasswordIntent.putExtra(ForgotPasswordCodeFragment.MOBILE, mobeil);
                getActivity().startActivity(forgotPasswordIntent);
                break;
            case R.id.ly_pay_password:
                // 支付密码
                start(new PaymentSettingsFragment());
                break;
            case R.id.ly_cancellation_account:
                // 注销账户
                start(new CancellationAccountFragment());
                break;
            case R.id.ly_user_set:
                // 用户信息
                start(new SettingUserInfoFragment());
                break;
            case R.id.ly_permission_management:
                // 权限管理
                start(new PermissionListFragment());
                break;
        }
    }

}
