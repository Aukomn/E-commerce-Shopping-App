package cn.walmart.app.order.myorder;

import android.annotation.SuppressLint;

import androidx.lifecycle.MutableLiveData;

import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.order.myorder.bean.OrderListBean;
import cn.walmart.app.order.myorder.bean.OrderListEntity;
import cn.walmart.app.order.myorder.bean.OrderReq;
import cn.walmart.app.utils.DialogUtil;

import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

@SuppressLint("CheckResult")
public class OrderViewModel extends BaseViewModel {
    public MutableLiveData<List<OrderListEntity>> orderList = new MutableLiveData<>();
    public final MutableLiveData<Boolean> firstPageSuccess = new MutableLiveData<>();

    public void getOrderList(BaseFragment context, OrderReq data, boolean loading) {
        if (loading) {
            showLoading(context.requireContext());
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getOrderList(data.getParams())
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    if (result!=null&&result.isSuccess()) {
                        if (result.getData() != null) {
                            orderList.setValue(result.getData());
//                            onDataRefreshListener.upDataRefresh();
                        }
                    }else {
                        if(data.getCurrentPage()==1){
                            firstPageSuccess.setValue(false);
                        }

                    }
                }, throwable -> {
                    if(data.getCurrentPage()==1){
                        firstPageSuccess.setValue(false);
                    }
                    hideLoading();

                });
    }
    private OnDataRefreshListener onDataRefreshListener;

    public void setDataRefreshListener(OnDataRefreshListener onActionListener){
        this.onDataRefreshListener = onActionListener;
    }
    public interface OnDataRefreshListener {
        void  upDataRefresh();
    }
}
