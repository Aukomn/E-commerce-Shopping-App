package cn.walmart.app.order.aftersales.fragment;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.shuyu.gsyvideoplayer.utils.NetworkUtils;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.Constant;
import cn.walmart.app.base.FileWriteUtils;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.databinding.FragmentOnlineAftersaleslistorderBinding;
import cn.walmart.app.databinding.FragmentStoreAftersaleslistorderBinding;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.order.aftersales.bean.AfterOrderBean;
import cn.walmart.app.order.aftersales.bean.MyorderdetailreturncancelBean;
import cn.walmart.app.order.aftersales.bean.MyreverseordercenterBean;
import cn.walmart.app.order.aftersales.bean.StoreInfoBean;
import cn.walmart.app.order.aftersales.dialog.SelectTimeBean;
import cn.walmart.app.order.aftersales.dialog.SelectTimeDialog;
import cn.walmart.app.order.aftersales.dialog.SelectTimeResultDialog;
import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.order.o2ohome.adapter.OnLineAfterSalesListorderAdapter;
import cn.walmart.app.order.platform.fragment.PlatformOrderDetailFragment;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.home.selectcity.utils.ToastUtils;
import cn.walmart.app.utils.BigDecimalUtils;
import cn.walmart.app.widget.YJGEmptyView;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import okhttp3.ResponseBody;
import timber.log.Timber;

//网购订单
//取消申请： returnStatus   4000   (根据oms返回的取货结果为“取货失败”则展示 待确认)
//  重新申请：returnStatus   4020 4041  9000
public class OnlineAfterSalesListorderFragment extends BaseFragment {
    String limit = "10";
    int page = 1;
    List<AfterOrderBean.DataDTO> dataDTOList;
    FragmentOnlineAftersaleslistorderBinding binding;
    OnLineAfterSalesListorderAdapter afterSalesListorderAdapter;
    SelectTimeResultDialog selectTimeResultDialog;
    SelectTimeDialog   selectTimeDialog;
    Map<String, Object> options;
    String selectTimeResult = "";
    RelativeLayout networkErrorLayout;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentOnlineAftersaleslistorderBinding.bind(view);
        binding.recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        afterSalesListorderAdapter=new OnLineAfterSalesListorderAdapter();
        dataDTOList=new ArrayList<>();
        YJGEmptyView yjgEmptyView = new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ORDER_GO);
        afterSalesListorderAdapter.setEmptyView(yjgEmptyView);
        yjgEmptyView.setEmptyActionText("去逛逛");
        yjgEmptyView.setEmptyActionBg(Color.parseColor("#FFFFFF"));
        yjgEmptyView.setEmptyActionStroke(Color.parseColor("#ffc9cdcf"));
        yjgEmptyView.setEmptyActionTextColor(Color.parseColor("#111314"));
        yjgEmptyView.setEmptyActionBgSe(Color.parseColor("#FFFFFF"));
        yjgEmptyView.setEmptyActionStrokeSe(Color.parseColor("#ffc9cdcf"));
        yjgEmptyView.setEmptyActionTextColorSe(Color.parseColor("#111314"));
        yjgEmptyView.setEmptyActionListener(views -> {
            EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_HOME)
                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                    .setIndex(MainFragment.TAB_INDEX_HOME));
            ((SupportFragment) getParentFragment()).popTo(MainFragment.class, false);


        });
        networkErrorLayout=view.findViewById(R.id.networkErrorLayout);
        binding.recyclerview.setAdapter(afterSalesListorderAdapter);
        view.findViewById(R.id.retry).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                page=1;
                dataDTOList.clear();
                myreverseordercenterquerylist();
            }
        });

        binding.smartrefreshlayout.setOnRefreshLoadMoreListener(new OnRefreshLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                binding.smartrefreshlayout.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        page=page+1;
                        myreverseordercenterquerylist();
                        binding.smartrefreshlayout.finishRefresh(true);
                        binding.smartrefreshlayout.finishLoadMore(true);
                    }
                }, Constant.POSTDELAYED);
            }

            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                binding.smartrefreshlayout.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        page=1;
                        dataDTOList.clear();
                        myreverseordercenterquerylist();
                        binding.smartrefreshlayout.finishRefresh(true);
                        binding.smartrefreshlayout.finishLoadMore(true);
                    }
                }, Constant.POSTDELAYED);
            }
        });
        afterSalesListorderAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
           ((SupportFragment) getParentFragment()).start(AfterSaleDetailsFragment.newInstance(dataDTOList.get(i).getId().toString()));
            }
        });
        selectTimeDialog = new SelectTimeDialog(requireActivity());
        selectTimeResultDialog = new SelectTimeResultDialog(requireActivity());

        queryarriveStoreTimelist();

        afterSalesListorderAdapter.setOnClickItem(new OnLineAfterSalesListorderAdapter.OnClickItem() {
            @Override
            public void onClick(int fatpostion, int sonpositon) {
                ((SupportFragment) getParentFragment()).start(AfterSaleDetailsFragment.newInstance(dataDTOList.get(fatpostion).getId()+""));

            }

            @Override
            public void onclickTimeSelecle(int postion) {//选择收货时间
                selectTimeDialog.show();
                options = new HashMap<>();
                options.put("id",dataDTOList.get(postion).getId());

            }
        });
        selectTimeResultDialog.setOnEvenOclickListion(new SelectTimeResultDialog.OnClickEventLisstion() {
            @Override
            public void OnClickEvent(boolean isOk) {
                if(selectTimeResultDialog!=null){
                    selectTimeResultDialog.dismiss();
                }
                if(isOk){
                    arriveStoreTimeupdate();
                }
            }
        });
        selectTimeDialog.selectTime(new SelectTimeDialog.SelectTime() {
            @Override
            public void selectime(List<String> list) {

                options.put("arriveStoreStartTime", list.get(0));
                options.put("arriveStoreEndTime", list.get(1));
                selectTimeResult = list.get(0) + "-" + list.get(1).split(" ")[1];
                Log.d("===时间==","=="+list.get(0) +"===="+ list.get(1).split(" ")[1]);
                Log.d("===时间=22=","=="+list.get(1) +"====");
                selectTimeResultDialog.selectTime(selectTimeResult);
                selectTimeResultDialog.show();
            }
        });
        afterSalesListorderAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                if(!NetworkUtils.isConnected(requireContext())){
                    ToastUtils.show(R.string.network_errormsg);
                    return;
                }
                AfterOrderBean.DataDTO dataDTO = dataDTOList.get(i);
                try {
                    if (view.getId() == R.id.tv_apply) {
                        if(dataDTO.getReturnStatus()==4020||dataDTO.getReturnStatus()==4041||dataDTO.getReturnStatus()==9000){
                            //        getmyorderdetailOrderCode(dataDTO.getOrderCode());
                           ((SupportFragment) getParentFragment()).start(PlatformOrderDetailFragment.newInstance(dataDTO.getOrderCode(), false));
                        }
                        if(dataDTO.getType()==3&&dataDTO.getGoodsReturnType().equals("1")&&!TextUtils.isEmpty(dataDTO.getArriveStoreStartTime())){
                            ((SupportFragment) getParentFragment()).start(PlatformOrderDetailFragment.newInstance(dataDTO.getOrderCode(), false));
                        }
                        if(dataDTO.getReturnStatus()==4000){
                            getMyorderdetailreturncancel(dataDTO.getId()+"");
                        }
                    }else if (view.getId()==R.id.pic_ly){
                        ((SupportFragment) getParentFragment()).start(AfterSaleDetailsFragment.newInstance(dataDTO.getId()+""));
                    }else if (view.getId() == R.id.pic_ly) {
                        ((SupportFragment) getParentFragment()).start(AfterSaleDetailsFragment.newInstance(dataDTO.getId()+""));
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        });

        IntentFilter intentFilter=new IntentFilter();
        intentFilter.addAction("storeaddress");
        requireActivity().registerReceiver(broadcastReceiver,intentFilter);

        myreverseordercenterquerylist();
    }
    public void queryarriveStoreTimelist() {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryarriveStoreTimelist()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(new Observer<ResponseBody>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(ResponseBody responseBody) {
                        try {
                            String results = responseBody.string();
                            Log.d("====时间--->", "results=" + results);
                            SelectTimeBean selectTimeBean = new Gson().fromJson(results, SelectTimeBean.class);
                            for (int index = 0; index < selectTimeBean.getData().getArriveStoreTimeList().size(); index++) {
                                selectTimeBean.getData().getArriveStoreTimeList().get(index).setCanChoice(false);
                            }
                            Log.d("====时间--->", "results=" + selectTimeBean.getData().getArriveStoreTimeList().size());

                            selectTimeDialog.setList(selectTimeBean.getData().getArriveStoreTimeList(), selectTimeBean.getData().getDate());

                        } catch (Exception e) {
                            e.printStackTrace();

                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        Log.v("--->orderdetailcancel", "results=" + e.getMessage());
                    }

                    @Override
                    public void onComplete() {
                        hideLoading();
                    }
                });
    }

    public void arriveStoreTimeupdate() {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .arriveStoreTimeupdate(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(new Observer<ResponseBody>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(ResponseBody responseBody) {
                        try {
                            String results = responseBody.string();
                            Log.v("--->myreverseo", "myreverseordercenterRequest=" + results);
                            if (!TextUtils.isEmpty(results)) {
                                MyreverseordercenterBean commonResultBean = new Gson().fromJson(results, MyreverseordercenterBean.class);
                                if (commonResultBean.getCode().equals("0")) {
                                    page=1;
                                    dataDTOList.clear();
                                    myreverseordercenterquerylist();
                                } else {
                                    cn.walmart.app.platform.home.selectcity.utils.ToastUtils.show(commonResultBean.getMessage());
                                }
                            }
                            hideLoading();
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.v("--->myreverseo", "e=" + e.getMessage());
                        }
                    }

                    @Override
                    public void onError(Throwable e) {

                    }

                    @Override
                    public void onComplete() {
                        hideLoading();
                    }
                });
    }

    public static final String EXTRA_ORDER_CODE = "orderCodeids";
    private static String orderCodeIds;

    public static OnlineAfterSalesListorderFragment newInstance(String orderCodeids) {
        orderCodeIds=orderCodeids;
        Log.d("====orderCodeids=3333","=="+orderCodeIds);
        OnlineAfterSalesListorderFragment fragment = new OnlineAfterSalesListorderFragment();
        return fragment;
    }
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_online_aftersaleslistorder;
    }
    String storeId,returnFlag;
    @SuppressLint("CheckResult")
    public void getmyorderdetailOrderCode(String orderdetailCode) {
        List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> itemsDTOList=new ArrayList<>();
        List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> salefinshList=new ArrayList<>();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getmyorderdetailOrderCode(orderdetailCode, "fdpimcsro")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    try {
                        String results = result.string();
                        MyorderdetailOrderBean myorderdetailOrderBean = JSON.parseObject(results, MyorderdetailOrderBean.class);
                        if (myorderdetailOrderBean.getCode().equals("0")) {
                            storeId=myorderdetailOrderBean.getData().getStoreId();
                            returnFlag=myorderdetailOrderBean.getData().getOrders().get(0).getReturnFlag();
                            List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO>  ordersDTOItems = myorderdetailOrderBean.getData().getOrders().get(0).getItems();
                            for(int index=0;index<ordersDTOItems.size();index++){
                                if(ordersDTOItems.get(index).getSupportedReturnTypes().isEmpty()){
                                    salefinshList.add(ordersDTOItems.get(index));
                                }else {
                                    List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.SupportedReturnTypesDTO> supportedReturnTypes = ordersDTOItems.get(index).getSupportedReturnTypes();
                                    for(int kkk=0;kkk<supportedReturnTypes.size();kkk++){
                                        if(supportedReturnTypes.get(kkk).getType().equals("2")){
                                            itemsDTOList.add(ordersDTOItems.get(index));
                                            if(BigDecimalUtils.compareBig1(supportedReturnTypes.get(kkk).getReturnedReturnProductItemNum(),"0")){
                                                ordersDTOItems.get(index).setApplynum(supportedReturnTypes.get(kkk).getReturnedReturnProductItemNum());
                                                salefinshList.add(ordersDTOItems.get(index));
                                            }
                                        }
                                    }
                                }
                            }
                            for(int index=0;index<itemsDTOList.size();index++){
                                List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.SupportedReturnTypesDTO> supportedReturnTypes = itemsDTOList.get(index).getSupportedReturnTypes();
                                for(int kkk=0;kkk<supportedReturnTypes.size();kkk++){
                                    BigDecimal bigDecimal = new BigDecimal(supportedReturnTypes.get(kkk).getAvailableReturnProductItemNum()).setScale(0, RoundingMode.DOWN);
                                    itemsDTOList.get(index).setApplynum(bigDecimal.toString());
                                }
                            }
                            if(itemsDTOList.size()==1){
                                if(BigDecimalUtils.compareBig2(itemsDTOList.get(0).getSupportedReturnTypes().get(0).getAvailableReturnProductItemNum(),"1")==0){
                                    if(salefinshList.size()==0){
                                        Log.d("====申请售后===","===售后列表=="+myorderdetailOrderBean.getData().getOrders().get(0).getExtField1());

                                        ((SupportFragment) getParentFragment()).start(ChooseAfterSalesFragment.newInstance(orderdetailCode, new Gson().toJson(itemsDTOList),storeId,"1",myorderdetailOrderBean.getData().getOrders().get(0).getExtField1()));
                                    }else {
                                        ((SupportFragment) getParentFragment()).start(ApplySaleListsFragment.newInstance(orderdetailCode));
                                    }
                                }else {
                                    ((SupportFragment) getParentFragment()).start(ApplySaleListsFragment.newInstance(orderdetailCode));
                                }
                            }else {
                                ((SupportFragment) getParentFragment()).start(ApplySaleListsFragment.newInstance(orderdetailCode));
                            }

                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Log.v("--->Exception","getMessage="+e.getMessage());
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());

                });
    }
    public void myreverseordercenterquerylist() {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .myreverseordercenterquerylist(page + "",limit,orderCodeIds)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(new Observer<ResponseBody>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(ResponseBody responseBody) {
                        try {
                            String result = responseBody.string();
                            System.out.println("==列表=="+result);
                            AfterOrderBean afterOrderBean  = JSON.parseObject(result, AfterOrderBean.class);
                            if(afterOrderBean.getCode().equals("0")){
                                if(!afterOrderBean.getData().isEmpty()&&afterOrderBean.getData().size()>0){
                                    dataDTOList.addAll(afterOrderBean.getData());
                                }
//                                if(dataDTOList.size()>=afterOrderBean.getTotal()){
//                                    binding.smartrefreshlayout.setEnableLoadMore(false);
//                                }else {
//                                    binding.smartrefreshlayout.setEnableLoadMore(true);
//                                }
                                networkErrorLayout.setVisibility(View.GONE);

                            }
                            afterSalesListorderAdapter.setNewData(dataDTOList);

                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.v("--->myreverseorde",e.getMessage());
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        Log.v("--->myreverseorde",e.getMessage());
                        networkErrorLayout.setVisibility(View.VISIBLE);
//                        binding.tvNodata.setVisibility(View.VISIBLE);
                        hideLoading();
                    }

                    @Override
                    public void onComplete() {
                     hideLoading();
                    }
                });
    }
    public void getMyorderdetailreturncancel(String id) {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMyorderdetailreturncancel(id)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(new Observer<ResponseBody>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(ResponseBody responseBody) {
                        try {
                            String results = responseBody.string();
                            Log.d("====取消==","=="+results);
                            MyorderdetailreturncancelBean myorderdetailreturncancelBean = new Gson().fromJson(results, MyorderdetailreturncancelBean.class);
                            if (myorderdetailreturncancelBean.getCode().equals("0")) {
                                 page=1;
                                dataDTOList.clear();
                                myreverseordercenterquerylist();
                            }
                        //  ToastUtils.showLong(myorderdetailreturncancelBean.getMessage());
                        } catch (Exception e) {
                            e.printStackTrace();

                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        Log.v("--->orderdetailcancel","results="+e.getMessage());
                    }

                    @Override
                    public void onComplete() {
                        hideLoading();
                    }
                });
    }
        BroadcastReceiver broadcastReceiver=new BroadcastReceiver() {
      @Override
      public void onReceive(Context context, Intent intent) {
          try {
              if(intent.getAction().equals("storeaddress")){
                 String storeId= intent.getStringExtra("storeaddress");
                  int  position= intent.getIntExtra("position",0);
                  storeInfo(storeId,position);
              }
          }catch (Exception e){
              e.printStackTrace();
          }

      }
  };
    public void storeInfo(String storeId,int position) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .storeInfo(storeId)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(new Observer<ResponseBody>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(ResponseBody responseBody) {
                        try {
                            String reuslt = responseBody.string();
                            Log.v("--->storeInfo","storeInfo="+reuslt);
                            StoreInfoBean storeInfoBean = JSON.parseObject(reuslt, StoreInfoBean.class);
                            if (storeInfoBean.getCode().equals("0")) {
                                String address = storeInfoBean.getData().getProvinceName() + storeInfoBean.getData().getCityName() + storeInfoBean.getData().getRegionName() + storeInfoBean.getData().getDetailAddress();
                                dataDTOList.get(position).setAddress(address);
                                afterSalesListorderAdapter.notifyItemChanged(position);

//                                contactMobileNo = storeInfoBean.getData().getContactMobileNo();
//                                tv_storeid.setText(storeInfoBean.getData().getStoreName());
                            }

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
                });
    }
}
