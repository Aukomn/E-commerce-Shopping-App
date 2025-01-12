package cn.walmart.app.wemhome;

import android.annotation.SuppressLint;

import androidx.lifecycle.MutableLiveData;

import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.messagecenter.model.entity.MsgDate;
import cn.walmart.app.wemother.messagecenter.model.entity.OrderSectionEntity;
import cn.walmart.app.wemother.messagecenter.model.entity.OrderVO;
import cn.walmart.app.wemother.messagecenter.model.entity.UnreadMsg;
import cn.walmart.app.wemutil.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * @author j0d0pdy
 */
@SuppressLint("CheckResult")
public class MsgCentreViewModel extends BaseViewModel {
    public final MutableLiveData<List<UnreadMsg>> unreadMsgListLiveData = new MutableLiveData<>();
    public final MutableLiveData<OrderVO> msgPageLiveData = new MutableLiveData<>();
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
                    if(listBaseReq.getCode().equals("770012")){
                        AccountHelper.getInstance().emptyLoginData();
                    }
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
                .getMsgPage(pageNo, 10, messageType, true)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(msgPageBaseReq -> {
                    OrderVO vo = new OrderVO();
                    vo.targetPageNo = pageNo;

                    if (msgPageBaseReq.isSuccess()) {
                        vo.succeed = true;
                        vo.pageNo = msgPageBaseReq.getData().pageNo;
                        vo.totalCount = msgPageBaseReq.getData().totalCount;
                        vo.pageSize = msgPageBaseReq.getData().pageSize;
                        vo.totalPage = msgPageBaseReq.getData().totalPage;

                        List<OrderSectionEntity> orderSectionEntities = new ArrayList<>();
                        for (MsgDate msgDate : msgPageBaseReq.getData().data) {
                            for (int i = 0; i < msgDate.items.size(); i++) {
                                if (i == 0) {
                                    orderSectionEntities.add(new OrderSectionEntity(true, msgDate.date));
                                }
                                orderSectionEntities.add(new OrderSectionEntity(msgDate.items.get(i)));
                            }
                        }
                        vo.data = orderSectionEntities;

                        msgPageLiveData.setValue(vo);
                    } else {
                        vo.succeed = false;
                        msgPageLiveData.setValue(null);
                    }

                }, throwable -> {
                    OrderVO vo = new OrderVO();
                    vo.targetPageNo = pageNo;
                    vo.succeed = false;
                    msgPageLiveData.setValue(vo);
                });
    }

    public void clearUnread(BaseFragment context) {
        showLoading(context.getContext());
        RetrofitClient.getInstance()
                .getNewApiService()
                .clearAllMsg()
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(objectBaseReq -> {
                    hideLoading();
                    if (objectBaseReq.isSuccess()) {
                        clearLiveData.setValue(true);
                    } else {
                        clearLiveData.setValue(null);
                    }
                }, throwable -> {
                    hideLoading();
                    clearLiveData.setValue(null);
                });
    }
}
