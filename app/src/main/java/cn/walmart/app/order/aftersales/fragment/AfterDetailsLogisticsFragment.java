package cn.walmart.app.order.aftersales.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps.AMap;
import com.amap.api.maps.MapView;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.HashMap;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.order.aftersales.bean.LogisticInfoBean;
import cn.walmart.app.order.aftersales.bean.OrderlogisticsBean;
import cn.walmart.app.order.o2ohome.adapter.AfterDetailsLogisticsAdapter;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.ResponseBody;
//head_afterdetailslogistics
public class AfterDetailsLogisticsFragment extends BaseFragment {
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview;
    public static final String EXTRA_ORDER_CODE = "orderCode";
    AfterDetailsLogisticsAdapter afterDetailsLogisticsAdapter;
   ImageView logistics_iv;
   TextView tv_name;
   TextView tv_id;
    @BindView(R.id.mapview)
    MapView mapview;
    AMap aMap;
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_F3F5F6)
                .init();
    }

    public static AfterDetailsLogisticsFragment newInstance(String orderCode) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        AfterDetailsLogisticsFragment fragment = new AfterDetailsLogisticsFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_afterdetailslogistics;
    }
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
//        aMap = mapview.get();
//        aMap.setMapType(AMap.MAP_TYPE_NORMAL);
        afterDetailsLogisticsAdapter = new AfterDetailsLogisticsAdapter();
        recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerview.setAdapter(afterDetailsLogisticsAdapter);
        View head_afterdetailslogistics =  LayoutInflater.from(requireActivity()).inflate(R.layout.head_afterdetailslogistics,null);
        afterDetailsLogisticsAdapter.addHeaderView(head_afterdetailslogistics);
        logistics_iv=head_afterdetailslogistics.findViewById(R.id.logistics_iv);
        tv_name=head_afterdetailslogistics.findViewById(R.id.tv_name);
        tv_id=head_afterdetailslogistics.findViewById(R.id.tv_id);
        getLogisticInfo();
        orderlogistics();
    }

    //全城配查询物流轨迹
    public void getLogisticInfo() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode", getArguments().getString(EXTRA_ORDER_CODE));
        RetrofitClient.getInstance()
                .getNewApiService()
                .getLogisticInfo(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<ResponseBody>() {
                               @Override
                               public void onSubscribe(Disposable d) {

                               }

                               @Override
                               public void onNext(ResponseBody responseBody) {
                                   try {
                                       String result = responseBody.string();
                                       LogisticInfoBean logisticInfoBean = new Gson().fromJson(result, LogisticInfoBean.class);
                                       if (logisticInfoBean.getCode().equals("0")) {
                                           //deliveryCompanyName

                                       }
                                       Log.v("--->logisticsgetLog", "result=" + result);
                                   } catch (Exception e) {
                                       e.printStackTrace();
                                   }
                               }

                               @Override
                               public void onError(Throwable e) {

                               }

                               @Override
                               public void onComplete() {

                               }
                           }

                );
    }
    //极速达、半日达物流轨迹详情
    public void orderlogistics() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode", getArguments().getString(EXTRA_ORDER_CODE));
        RetrofitClient.getInstance()
                .getNewApiService()
                .orderlogistics(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<ResponseBody>() {
                               @Override
                               public void onSubscribe(Disposable d) {

                               }

                               @Override
                               public void onNext(ResponseBody responseBody) {
                                   try {
                                       String result = responseBody.string();
                                       OrderlogisticsBean orderlogisticsBea = new Gson().fromJson(result, OrderlogisticsBean.class);
                                       if (orderlogisticsBea.getCode().equals("0")) {
                                           afterDetailsLogisticsAdapter.setNewData(orderlogisticsBea.getData().getDetailVOList());
                                           tv_name.setText(orderlogisticsBea.getData().getDeliveryCompanyName());
                                           tv_id.setText(orderlogisticsBea.getData().getReceiveStatusStr());
                                       }
                                       Log.v("--->orderlogistics", "result=" + result);
                                   } catch (Exception e) {
                                       e.printStackTrace();
                                   }
                               }

                               @Override
                               public void onError(Throwable e) {

                               }

                               @Override
                               public void onComplete() {

                               }
                           }

                );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mapview.onDestroy();
    }


}
