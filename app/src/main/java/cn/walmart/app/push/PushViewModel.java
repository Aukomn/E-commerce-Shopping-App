package cn.walmart.app.push;

import android.annotation.SuppressLint;

import com.igexin.sdk.PushManager;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.base.App;
import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

/**
 * @author j0d0pdy
 */
@SuppressLint("CheckResult")
public class PushViewModel extends BaseViewModel {
    public void bindUser(BaseFragment context) {
        Disposable subscribe = RetrofitClient.getInstance()
                .getNewApiService()
                .bindPushId(PushManager.getInstance().getClientid(App.getInstance()))
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(stringBaseReq -> {

                });
    }
}
