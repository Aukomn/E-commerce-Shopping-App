package cn.walmart.app.push;

import android.annotation.SuppressLint;
import android.util.Log;

import com.igexin.sdk.PushManager;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.base.App;
import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.login.AccountHelper;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

/**
 * @author j0d0pdy
 */
@SuppressLint({"CheckResult", "LogNotTimber"})
public class PushViewModel extends BaseViewModel {
    public void bindUser(BaseFragment context) {
        if (!AccountHelper.getInstance().isLogin()) {
            return;
        }

        final String cid = PushManager.getInstance().getClientid(App.getInstance());
        if (cid == null) {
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
                            } else {
                                Log.d("PushViewModel", "PUSH MSG ====> bind cid failed:" + response.getCode());
                            }
                        },
                        throwable -> Log.e("PushViewModel", "PUSH MSG ====> bind cid exception", throwable)
                );
    }
}
