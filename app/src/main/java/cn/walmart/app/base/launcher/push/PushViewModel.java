package cn.walmart.app.base.launcher.push;

import android.annotation.SuppressLint;
import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.igexin.sdk.PushManager;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.base.App;
import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.bean.UserInfoBean;
import cn.walmart.app.wemutil.CacheUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

/**
 * @author j0d0pdy
 */
@SuppressLint({"CheckResult", "LogNotTimber"})
public class PushViewModel extends BaseViewModel {
    public MutableLiveData<String> bindLiveData = new MutableLiveData<>();

    public void bindUser(BaseFragment context) {
        if (!AccountHelper.getInstance().isLogin()) {
            Log.d("PushViewModel", "PUSH MSG ====>not login, exit bind");
            return;
        }

        UserInfoBean userInfo = AccountHelper.getInstance().getUserInfo();
        if (userInfo == null) {
            Log.d("PushViewModel", "PUSH MSG ====>userInfo is null, exit bind");
            return;
        }

        UserInfoBean.Data userInfoData = userInfo.getData();
        if (userInfoData == null) {
            Log.d("PushViewModel", "PUSH MSG ====>userInfoData is null, exit bind");
            return;
        }

        UserInfoBean.UserInfo userInfoDataUserInfo = userInfoData.getUserInfo();
        if (userInfoDataUserInfo == null) {
            Log.d("PushViewModel", "PUSH MSG ====>userInfoDataUserInfo is null, exit bind");
            return;
        }

        final String userId = userInfoDataUserInfo.getUserId();
        if (userId == null) {
            Log.d("PushViewModel", "PUSH MSG ====>userId is null, exit bind");
            return;
        }


        final String cid = PushManager.getInstance().getClientid(App.getInstance());
        if (cid == null) {
            Log.d("PushViewModel", "PUSH MSG ====>cid is null, exit bind");
            return;
        }

        final String bindSpKey = "push_bind_" + userId + "_" + cid;

        boolean hasBind = CacheUtil
                .loadPrefsBoolean(context.requireContext(), bindSpKey, false);
        if (hasBind) {
            Log.d("PushViewModel", "PUSH MSG ====> bindSpKey already bind, exit bind");
            return;
        }

        Disposable subscribe = RetrofitClient.getInstance()
                .getNewApiService()
                .bindPushId(cid)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(
                        response -> {
                            if (response.isSuccess()) {
                                Log.d("PushViewModel", "PUSH MSG ====> bind cid succeed:" + response.getData());
                                CacheUtil.savePrefs(App.getInstance(), bindSpKey, true);
                                bindLiveData.setValue(response.getData());
                            } else {
                                Log.d("PushViewModel", "PUSH MSG ====> bind cid failed:" + response.getCode());
                                bindLiveData.setValue(null);
                            }
                        },
                        throwable -> {
                            Log.e("PushViewModel", "PUSH MSG ====> bind cid exception", throwable);
                            bindLiveData.setValue(null);
                        }
                );
    }
}
