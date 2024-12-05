package cn.walmart.app.order.aftersales.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.shuyu.gsyvideoplayer.utils.NetworkUtils;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.databinding.FragmentOnlineAftersaleslistorderBinding;
import cn.walmart.app.databinding.FragmentStoreAftersaleslistorderBinding;
import cn.walmart.app.order.aftersales.bean.AfterOrderBean;
import cn.walmart.app.order.o2ohome.adapter.OnLineAfterSalesListorderAdapter;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import okhttp3.ResponseBody;
//{
//        "4000":[
//        {
//        "name":"待商家处理",
//        "note":"等待商家审核",
//        "conds":[
//
//        ]
//        }
//        ],
//        "4010":[
//        {
//        "name":"退款中",
//        "note":"审核已通过，商家退款中",
//        "conds":[
//        "type == 3 && isPickUp == 0"
//        ]
//        },
//        {
//        "name":"审核通过",
//        "note":"审核已通过，换货订单已生成",
//        "conds":[
//        "type == 4 && isPickUp == 0"
//        ]
//        },
//        {
//        "name":"退款中",
//        "note":"审核已通过，商家退款中",
//        "conds":[
//        "type == 1 || type == 2"
//        ]
//        },
//        {
//        "name":"待退货",
//        "note":"审核通过，用户退货并填写退货信息",
//        "conds":[
//        "type != 1 && isPickUp == 1 && applyTime == null"
//        ]
//        }
//        ],
//        "4020":[
//        {
//        "name":"审核失败",
//        "note":"售后审核未通过",
//        "conds":[
//
//        ]
//        }
//        ],
//        "4030":[
//        {
//        "name":"待退货",
//        "note":"审核已通过，请按照退货地址退货，并记录退货运货单",
//        "conds":[
//        "applyTime == null"
//        ]
//        },
//        {
//        "name":"待商家验货",
//        "note":"退货成功，待商家验货",
//        "conds":[
//
//        ]
//        }
//        ],
//        "4040":[
//        {
//        "name":"换货成功",
//        "note":"商品验货已通过，换货订单已生成",
//        "conds":[
//        "type == 4"
//        ]
//        },
//        {
//        "name":"退款中",
//        "note":"验货已通过，商家退款中",
//        "conds":[
//
//        ]
//        }
//        ],
//        "4041":[
//        {
//        "name":"验货失败",
//        "note":"商家验货未通过，商品将退回",
//        "conds":[
//
//        ]
//        }
//        ],
//        "4099":[
//        {
//        "name":"换货成功",
//        "note":"商品验货已通过，换货订单已生成",
//        "conds":[
//        "type == 4 && isPickUp == 1"
//        ]
//        },
//        {
//        "name":"换货成功",
//        "note":"审核已通过，换货订单已生成",
//        "conds":[
//        "type == 4 && isPickUp == 0"
//        ]
//        },
//        {
//        "name":"退款成功",
//        "note":"售后完成",
//        "conds":[
//
//        ]
//        }
//        ],
//        "9000":[
//        {
//        "name":"服务关闭",
//        "note":"售后服务已取消",
//        "conds":[
//
//        ]
//        }
//        ]
//        }
//网购订单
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
        afterSalesListorderAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                AfterOrderBean.DataDTO dataDTO = dataDTOList.get(i);
                try {
                    if (view.getId() == R.id.tv_apply) {
                        if(dataDTO.getReturnStatus()==4020||dataDTO.getReturnStatus()==4041||dataDTO.getReturnStatus()==9000){
                            ((SupportFragment) getParentFragment()).start(ApplySaleListsFragment.newInstance(dataDTO.getOrderCode()));
                        }
                        if(dataDTO.getReturnStatus()==4000){
                            Log.v("--->getReturnStatus", "getReturnStatus="+dataDTO.getReturnStatus()+"getOrderCode="+dataDTO.getOrderCode()+",getReturnCode="+dataDTO.getReturnCode());
                            ((SupportFragment) getParentFragment()).start(AfterSaleDetailsFragment.newInstance(dataDTO.getId()+""));
                        }
                    }else if (view.getId()==R.id.cl_itemOnclick){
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

}
