package com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.login.fragment.LoginBaseActivity;
import com.yijiago.ecstore.utils.CacheUtil;

import butterknife.OnClick;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/24 21:31
 * @description : 支付密码 - 支付设置
 */
public class PaymentSettingsFragment extends BaseFragment implements View.OnClickListener {

    @Override
    protected int getLayoutId() {
        return R.layout.payment_settings;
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
    }

    @OnClick({R.id.iv_goback, R.id.ly_change_payment_password, R.id.ly_forget_payment_password})
    public void onClick(View v) {
        Intent intent = LoginBaseActivity.getIntentWithFragment(getActivity(), SettingPayPasswordCodeFragment.class);
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.ly_change_payment_password:
                CacheUtil.saveObject(getContext(), SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE, SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE_CHANGE);
                getActivity().startActivity(intent);
                break;
            case R.id.ly_forget_payment_password:
                CacheUtil.saveObject(getContext(), SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE, SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE_FORGET);
                getActivity().startActivity(intent);
                break;
        }
    }

}
