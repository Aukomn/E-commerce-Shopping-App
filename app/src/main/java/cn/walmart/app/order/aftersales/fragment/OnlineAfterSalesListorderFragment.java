package cn.walmart.app.order.aftersales.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.alibaba.fastjson.JSON;
import com.blankj.utilcode.util.ToastUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.shuyu.gsyvideoplayer.utils.NetworkUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.Constant;
import cn.walmart.app.base.FileWriteUtils;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.databinding.FragmentOnlineAftersaleslistorderBinding;
import cn.walmart.app.databinding.FragmentStoreAftersaleslistorderBinding;
import cn.walmart.app.order.aftersales.bean.AfterOrderBean;
import cn.walmart.app.order.aftersales.bean.MyorderdetailreturncancelBean;
import cn.walmart.app.order.aftersales.dialog.SelectTimeDialog;
import cn.walmart.app.order.aftersales.dialog.SelectTimeResultDialog;
import cn.walmart.app.order.o2ohome.adapter.OnLineAfterSalesListorderAdapter;
import cn.walmart.app.order.platform.fragment.PlatformOrderDetailFragment;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import okhttp3.ResponseBody;

//网购订单
//取消申请： returnStatus   4000   (根据oms返回的取货结果为“取货失败”则展示 待确认)
//  重新申请：returnStatus   4020 4041  9000
public class OnlineAfterSalesListorderFragment extends BaseFragment {
    String limit = "10";
    int page = 1;
    List<AfterOrderBean.DataDTO> dataDTOList;
    FragmentOnlineAftersaleslistorderBinding binding;
    OnLineAfterSalesListorderAdapter afterSalesListorderAdapter;


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentOnlineAftersaleslistorderBinding.bind(view);
        binding.recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        afterSalesListorderAdapter=new OnLineAfterSalesListorderAdapter();
        dataDTOList=new ArrayList<>();
        binding.recyclerview.setAdapter(afterSalesListorderAdapter);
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
        afterSalesListorderAdapter.setOnClickItem(new OnLineAfterSalesListorderAdapter.OnClickItem() {
            @Override
            public void onClick(int fatpostion, int sonpositon) {
                ((SupportFragment) getParentFragment()).start(AfterSaleDetailsFragment.newInstance(dataDTOList.get(fatpostion).getId()+""));
            }
        });
        afterSalesListorderAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                AfterOrderBean.DataDTO dataDTO = dataDTOList.get(i);
                try {
                    if (view.getId() == R.id.tv_apply) {
                        if(dataDTO.getReturnStatus()==4020||dataDTO.getReturnStatus()==4041||dataDTO.getReturnStatus()==9000){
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
        myreverseordercenterquerylist();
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

    public void myreverseordercenterquerylist() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .myreverseordercenterquerylist(page + "",limit,orderCodeIds)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(new Observer<ResponseBody>() {
                    @Override
                    public void onSubscribe(Disposable d) {
                        Log.v("--->myreverseord","onSubscribe");
                    }

                    @Override
                    public void onNext(ResponseBody responseBody) {
                        try {
                            String result = responseBody.string();

                            AfterOrderBean afterOrderBean  =  JSON.parseObject(result, AfterOrderBean.class);
                            if(afterOrderBean.getCode().equals("0")){
                                if(!afterOrderBean.getData().isEmpty()&&afterOrderBean.getData().size()>0){
                                    dataDTOList.addAll(afterOrderBean.getData());
                                }
                                if(dataDTOList.size()>=afterOrderBean.getTotal()){
                                    binding.smartrefreshlayout.setEnableLoadMore(false);
                                }else {
                                    binding.smartrefreshlayout.setEnableLoadMore(true);
                                }
                            }
                            afterSalesListorderAdapter.setNewData(dataDTOList);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        Log.v("--->myreverseord", e.getMessage());
                    }

                    @Override
                    public void onComplete() {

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

}
