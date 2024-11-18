package com.yijiago.ecstore.utils;


import android.content.Context;
import android.os.Build;
import android.provider.Settings;

import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.platform.membercode.fragment.AuthenticationFragment;
import com.yijiago.ecstore.platform.membercode.fragment.MemberCodeFragment;

import java.util.HashMap;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 进入会员码页面前，需要查询有没有实名制
 */
public class ToMemberCodeUtil {

    private BaseFragment mFragment;

    public ToMemberCodeUtil(BaseFragment fragment) {
        mFragment = fragment;
    }

    public void needRealNameAuth() {
        DialogUtil.showLoadingDialog(mFragment.getContext());
        RetrofitClient.getInstance()
                .getNewApiService()
                .needRealNameAuth()
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result != null && result.getData()) {
                        needThirdRealNameAuth();
                    } else {
                        DialogUtil.dismissLoadingDialog();
                        mFragment.start(new MemberCodeFragment());
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    mFragment.start(new MemberCodeFragment());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void needThirdRealNameAuth() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .needThirdRealNameAuth()
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if ("0".equals(result.getCode())) {
                        buildClientDataAndSign(result.getData().getIdCardNoId());
                    } else if ("61100377".equals(result.getCode())) {
                        DialogUtil.dismissLoadingDialog();
                        toPinanOpen();
                    } else if ("500".equals(result.getCode())) {
                        DialogUtil.dismissLoadingDialog();
                        mFragment.start(new AuthenticationFragment());
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    mFragment.start(new MemberCodeFragment());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void toPinanOpen(){
        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
            String token = AccountHelper.getInstance().getToken();
            mFragment.start(H5WebFragment.getInstance(Constant.isOnline() ? "https://www.yijiago.com/yjsk_wisdom/oneCodePayment/open-wallet.html?isNeedUT=1"
                    + "&ut=" + token :
                    "http://mb2c.lsyj.branch.oudianyun.com/yjsk_wisdom/oneCodePayment/open-wallet.html?isNeedUT=1"
                            + "&ut=" + token));
        });
    }

    String openUrl;

    private void buildClientDataAndSign(String idCardNoId) {
        String androidId = getAndroidId(mFragment.getContext());
        String getDeviceName = getDeviceName();
        Map<String, String> option = new HashMap<>();
        option.put("idCardNoId", idCardNoId);
        option.put("deviceID", androidId);
        option.put("deviceName", getDeviceName);
        RetrofitClient.getInstance()
                .getNewApiService()
                .buildClientDataAndSign(option)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    openUrl = result.getMessage();
                    mFragment.start(MemberCodeFragment.newInstance(openUrl));
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    mFragment.start(new MemberCodeFragment());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private String getAndroidId(Context context) {
        String androidId = Settings.System.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        return androidId;
    }

    public static String getDeviceName() {
        return Build.DEVICE;
    }

}
