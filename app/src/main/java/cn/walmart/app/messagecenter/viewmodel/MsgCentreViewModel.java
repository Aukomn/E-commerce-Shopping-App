package cn.walmart.app.messagecenter.viewmodel;

import android.annotation.SuppressLint;

import androidx.lifecycle.MutableLiveData;

import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.List;
import java.util.concurrent.TimeUnit;

import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.messagecenter.model.entity.MsgPage;
import cn.walmart.app.messagecenter.model.entity.UnreadMsg;
import cn.walmart.app.utils.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * @author j0d0pdy
 */
@SuppressLint("CheckResult")
public class MsgCentreViewModel extends BaseViewModel {
    public final MutableLiveData<List<UnreadMsg>> unreadMsgListLiveData = new MutableLiveData<>();
    public final MutableLiveData<MsgPage> msgPageLiveData = new MutableLiveData<>();
    public final MutableLiveData<Object> clearLiveData = new MutableLiveData<>();

    public void getUnreadMsgList(BaseFragment context) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getUnreadMsgList(0, 1)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(listBaseReq -> {
                    if (listBaseReq.isSuccess()) {
                        unreadMsgListLiveData.setValue(listBaseReq.getData());

                    } else {
                        ToastUtil.alertCenter(context.requireContext(), listBaseReq.getMessage());
                        unreadMsgListLiveData.setValue(null);
                    }

                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    unreadMsgListLiveData.setValue(null);
                });
    }

    public void getMsgPage(BaseFragment context, int pageNo, int messageType) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMsgPage(pageNo, 10, messageType, false)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(msgPageBaseReq -> {
                    if (msgPageBaseReq.isSuccess()) {
                        msgPageLiveData.setValue(msgPageBaseReq.getData());
                    } else {
                        msgPageLiveData.setValue(null);
                    }

                }, throwable -> {
                    msgPageLiveData.setValue(null);
                });
    }

    public void clearUnread(BaseFragment context) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .clearAllMsg()
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(objectBaseReq -> {
                    if (objectBaseReq.isSuccess()) {
                        clearLiveData.setValue(true);
                    } else {
                        clearLiveData.setValue(null);
                    }
                }, throwable -> {
                    clearLiveData.setValue(null);
                });
    }
}
