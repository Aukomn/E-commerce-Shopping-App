package com.yijiago.ecstore.order.myorder;

import android.annotation.SuppressLint;

import androidx.lifecycle.MutableLiveData;

import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.base.BaseViewModel;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.order.myorder.bean.OrderListEntity;
import com.yijiago.ecstore.order.myorder.bean.OrderReq;
import com.yijiago.ecstore.utils.DialogUtil;

import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

@SuppressLint("CheckResult")
public class OrderViewModel extends BaseViewModel {
    public MutableLiveData<List<OrderListEntity>> orderList = new MutableLiveData<>();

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
                        }
                    }
                }, throwable -> {
                    hideLoading();

                });
    }
}
