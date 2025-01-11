package cn.walmart.app.wemorder.aftersale;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.databinding.FragmentOnlineAftersaleslistorderBinding;
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemhome.selectcity.utils.ToastUtils;
import cn.walmart.app.wemmodel.event.TabBarEvent;
import cn.walmart.app.wemorder.aftersale.adapter.StoreAfterListSonAdapter;
import cn.walmart.app.wemorder.allorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.wemorder.allorder.fragment.PlatformOrderDetailFragment;
import cn.walmart.app.wemorder.dialog.SelectTimeBean;
import cn.walmart.app.wemorder.order.aftersales.bean.MyreverseordercenterBean;
import cn.walmart.app.wemorder.order.aftersales.bean.StoreInfoBean;
import cn.walmart.app.wemorder.order.aftersales.fragment.AfterSaleDetailsFragment;
import cn.walmart.app.wemorder.order.aftersales.fragment.ApplySaleListsFragment;
import cn.walmart.app.wemorder.orderbean.AfterOrderBean;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemutil.BigDecimalUtils;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemwidget.adapter.BaseRVAdapter;
import cn.walmart.app.wemwidget.adapter.holder.BaseViewHolder;
import cn.walmart.app.wemwidget.dialog.SelectTimeDialog;
import cn.walmart.app.wemwidget.dialog.SelectTimeResultDialog;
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
    private final List<AfterOrderBean.DataDTO> dataDTOList=new ArrayList<>();
    FragmentOnlineAftersaleslistorderBinding binding;
    SelectTimeResultDialog selectTimeResultDialog;
    SelectTimeDialog   selectTimeDialog;
    Map<String, Object> options;
    String selectTimeResult = "";
    private  RelativeLayout networkErrorLayout;
    private RelativeLayout zanwuLayout;
    private  BaseRVAdapter baseRVAdapter;
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentOnlineAftersaleslistorderBinding.bind(view);
        binding.recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));


        networkErrorLayout=view.findViewById(R.id.networkErrorLayout);
        zanwuLayout=view.findViewById(R.id.zanwuLayout);
         baseRVAdapter=new BaseRVAdapter(getActivity(),dataDTOList) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.item_onlineaftersaleslistorder;
            }

            @Override
            public void onBind(BaseViewHolder baseViewHolder, int position) {
                try {
                    AfterOrderBean.DataDTO  dataDTO=dataDTOList.get(position);

                    TextView tv_applyTime = baseViewHolder.getView(R.id.tv_applyTime);
                    ConstraintLayout ctl_address = baseViewHolder.getView(R.id.ctl_address);
                    ctl_address.setVisibility(View.GONE);
                    TextView tv_store_address = baseViewHolder.getView(R.id.tv_store_address);
                    TextView tv_apply = baseViewHolder.getView(R.id.tv_apply);
                    TextView tv_money = baseViewHolder.getView(R.id.tv_money);
                    TextView tv_state = baseViewHolder.getView(R.id.tv_state);
                    TextView tv_number = baseViewHolder.getView(R.id.tv_number);
                    ConstraintLayout ctl_apply = baseViewHolder.getView(R.id.ctl_apply);
                    TextView tv_pick_time = baseViewHolder.getView(R.id.tv_pick_time);
                    TextView tv_hintTime=baseViewHolder.getView(R.id.tv_hintTime);
                    TextView tv_hint = baseViewHolder.getView(R.id.tv_hint);
                    tv_apply.setVisibility(View.GONE);
                    ctl_apply.setVisibility(View.GONE);
                    tv_hintTime.setVisibility(View.GONE);
                    tv_hintTime.setText(dataDTO.getReturnStatusNote());
                    String result = "0";
                    for (int index = 0; index < dataDTO.getReturnProduct().size(); index++) {
                        result = BigDecimalUtils.add1(result, dataDTO.getReturnProduct().get(index).getReturnProductItemNum() + "").setScale(0, RoundingMode.DOWN).toString();
                    }
                    tv_number.setText("共" + result + "件");
                    if (dataDTO.getType() == 3 && !TextUtils.isEmpty(dataDTO.getArriveStoreStartTime()) && dataDTO.getGoodsReturnType().equals("1")) {
                        tv_pick_time.setVisibility(View.VISIBLE);
                        tv_hint.setVisibility(View.VISIBLE);
                        tv_pick_time.setText(dataDTO.getArriveStoreStartTime() + "-" + dataDTO.getArriveStoreEndTime().split(" ")[1]);
                    } else {
                        tv_pick_time.setVisibility(View.GONE);
                        tv_hint.setVisibility(View.GONE);
                    }

                    TextView tv_goods_name = baseViewHolder.getView(R.id.tv_goods_name);

                    RecyclerView pic_ry = baseViewHolder.getView(R.id.pic_ry);
                    double getFreight=0;
                    double getActualReturnPackagingFee=0;
                    if(!TextUtils.isEmpty(dataDTO.getFreight())){
                        getFreight=Double.parseDouble(dataDTO.getFreight());
                    }
                    if(!TextUtils.isEmpty(dataDTO.getActualReturnPackagingFee())){
                        getActualReturnPackagingFee=Double.parseDouble(dataDTO.getActualReturnPackagingFee());
                    }
                    double pricess=dataDTO.getApplyUnionReturnAmount()+getFreight+getActualReturnPackagingFee;
                    tv_money.setText("" + PriceUtils.formatPrice(pricess));
                   baseViewHolder.getView(R.id.cl_itemOnclick).setOnClickListener(new View.OnClickListener() {
                       @Override
                       public void onClick(View view) {
                           ((SupportFragment) getParentFragment()).start(AfterSaleDetailsFragment.newInstance(dataDTOList.get(position).getId().toString(),null,"售后列表"));

                       }
                   });
                    tv_apply.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if(dataDTO.getReturnStatus()==4020||dataDTO.getReturnStatus()==4041||dataDTO.getReturnStatus()==9000){
                                //        getmyorderdetailOrderCode(dataDTO.getOrderCode());
                                ((SupportFragment) getParentFragment()).start(PlatformOrderDetailFragment.newInstance(dataDTO.getOrderCode(), false));
                        }
                        if(dataDTO.getType()==3&&dataDTO.getGoodsReturnType().equals("1")&&!TextUtils.isEmpty(dataDTO.getArriveStoreStartTime())){
                            ((SupportFragment) getParentFragment()).start(PlatformOrderDetailFragment.newInstance(dataDTO.getOrderCode(), false));
                        }
                        Log.d("===点击取消==","=="+dataDTO.getReturnStatus());
                        if(dataDTO.getReturnStatus()==4000){
                            getMyorderdetailreturncancel(dataDTO.getId()+"");
                        }
                        }
                    });
                    LinearLayout ll_recyImage=baseViewHolder.getView(R.id.ll_recyImage);
                    if (!dataDTO.getReturnProduct().isEmpty() && dataDTO.getReturnProduct().size() > 0) {
                        pic_ry.setLayoutManager(new LinearLayoutManager(baseViewHolder.itemView.getContext(), LinearLayoutManager.HORIZONTAL, false));
                        StoreAfterListSonAdapter storeAfterListSonAdapter = new StoreAfterListSonAdapter();
                        pic_ry.setAdapter(storeAfterListSonAdapter);
                        if(dataDTO.getReturnProduct().size()>=3){
                            int width = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 216, mContext.getResources().getDisplayMetrics());
                            ll_recyImage.setLayoutParams(new LinearLayout.LayoutParams(width, LinearLayout.LayoutParams.WRAP_CONTENT));
                        }else {
                            ll_recyImage.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

                        }
                        dataDTO.getReturnProduct().get(0).setOrderSource(dataDTO.getOrderSource());
                        storeAfterListSonAdapter.setNewData(dataDTO.getReturnProduct());
                        pic_ry.setVisibility(View.VISIBLE);

                        if (dataDTO.getReturnProduct().size() > 1) {

                            tv_goods_name.setVisibility(View.GONE);
                        } else {
                            tv_goods_name.setVisibility(View.VISIBLE);
                            tv_goods_name.setText(dataDTO.getReturnProduct().get(0).getProductCname());
                        }
                        storeAfterListSonAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                            @Override
                            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                                ((SupportFragment) getParentFragment()).start(AfterSaleDetailsFragment.newInstance(dataDTOList.get(position).getId().toString(),null,"售后列表"));

                            }
                        });
                    } else {
                        pic_ry.setVisibility(View.GONE);
                    }
                    if (!TextUtils.isEmpty(dataDTO.getApplyTime())) {
                        tv_applyTime.setText("申请时间：" + dataDTO.getApplyTime());
                        tv_applyTime.setVisibility(View.VISIBLE);
                    } else {
                        tv_applyTime.setVisibility(View.INVISIBLE);
                    }
                    if (!TextUtils.isEmpty(dataDTO.getTypeStr())) {
                        TextView tv_type = baseViewHolder.getView(R.id.tv_type);
                        tv_type.setText(dataDTO.getTypeStr());
                    }
                    if (!TextUtils.isEmpty(dataDTO.getReturnStatusStr())) {
                        tv_state.setText(dataDTO.getReturnStatusStr());
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            if (dataDTO.getReturnStatusStr().equals("未成功取货")) {
                                tv_state.setTextColor(baseViewHolder.itemView.getContext().getColor(R.color.color_ed220b));
                            } else if (dataDTO.getReturnStatusStr().equals("未通过审核")) {
                                tv_state.setTextColor(baseViewHolder.itemView.getContext().getColor(R.color.color_ed220b));
                            } else {
                                tv_state.setTextColor(baseViewHolder.itemView.getContext().getColor(R.color.color_111314));
                            }
                        }
                    }
//                    Log.d("==列表=",dataDTO.getApplyTime()+"=="+dataDTO.getReturnStatus()+"==="+dataDTO.getType());
                    if (dataDTO.getReturnStatus() == 4000) {
                        tv_apply.setText("取消申请");
                        if (dataDTO.getReturnReason().equals("1009")) {
                            tv_apply.setText("缺货");
                        }
                        if (dataDTO.getReturnReason().equals("3009")) {
                            tv_apply.setText("拒收");
                        }
                        if(dataDTO.getType()!=1&& !dataDTO.getReturnReason().equals("3009")){
                            if(!TextUtils.isEmpty(dataDTO.getIsCancel())&&dataDTO.getIsCancel().equals("1")){
                                tv_apply.setVisibility(View.GONE);
                                ctl_apply.setVisibility(View.GONE);
                            }else {
                                tv_apply.setVisibility(View.VISIBLE);
                                ctl_apply.setVisibility(View.VISIBLE);
                            }
                        }else {
                            ctl_apply.setVisibility(View.GONE);
                        }
                    } else if (dataDTO.getReturnStatus() == 4010) {
                        tv_apply.setVisibility(View.GONE);
                        ctl_apply.setVisibility(View.GONE);
                    } else if (dataDTO.getReturnStatus() == 4020) {
                        tv_apply.setText(R.string.immediate_order);
                        tv_apply.setVisibility(View.VISIBLE);
                        ctl_apply.setVisibility(View.VISIBLE);
                        tv_pick_time.setVisibility(View.GONE);
                        tv_hint.setVisibility(View.GONE);

                    } else if (dataDTO.getReturnStatus() == 4030) {
                        tv_apply.setVisibility(View.GONE);

                        if (dataDTO.getType() == 3 && dataDTO.getGoodsReturnType().equals("1") && !TextUtils.isEmpty(dataDTO.getArriveStoreStartTime())) {
                            tv_hint.setVisibility(View.VISIBLE);
                            tv_pick_time.setVisibility(View.VISIBLE);

                            LocalDate localDate=LocalDate.now();
                            LocalDate  tomorrow=  localDate.plusDays(1);
                            String startime=dataDTO.getArriveStoreStartTime().split(" ")[1];
                            String endtime=dataDTO.getArriveStoreEndTime().split(" ")[1];
                            String startimeD=startime.split(":")[0]+":"+startime.split(":")[1];
                            String endtimeD=endtime.split(":")[0]+":"+endtime.split(":")[1];
                            if(localDate.toString().equals(dataDTO.getArriveStoreStartTime().split(" ")[0])){
                                tv_pick_time.setText("今天"+startimeD+"-"+endtimeD+" 上门取件");
                            }else if(tomorrow.toString().equals(dataDTO.getArriveStoreStartTime().split(" ")[0])){
                                tv_pick_time.setText("明天"+startimeD+"-"+endtimeD+" 上门取件");
                            }else {
                                tv_pick_time.setText(dataDTO.getArriveStoreStartTime().split(" ")[0]+" "+startimeD+"-"+endtimeD+"\n上门取件");
                            }

                            ctl_address.setVisibility(View.GONE);
                            ctl_apply.setVisibility(View.GONE);
                            tv_store_address.setText(dataDTO.getAddress());
                            tv_apply.setText(R.string.immediate_order);
                            if (TextUtils.isEmpty(dataDTO.getAddress())) {
                                storeInfo(dataDTO.getStoreId()+"",position);
                            }

                        }else if(dataDTO.getType() == 3 && dataDTO.getGoodsReturnType().equals("0")){
//                    Log.d("===")
                            tv_pick_time.setText(dataDTO.getReturnStatusNote());
                            tv_store_address.setText(dataDTO.getAddress());
                            tv_pick_time.setVisibility(View.VISIBLE);
                            ctl_address.setVisibility(View.VISIBLE);
                            if (TextUtils.isEmpty(dataDTO.getAddress())) {
                                storeInfo(dataDTO.getStoreId()+"",position);
                            }

                        }else {
                            tv_hint.setVisibility(View.GONE);
                            tv_hintTime.setVisibility(View.VISIBLE);
                            tv_pick_time.setVisibility(View.GONE);
                            tv_hintTime.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    selectTimeDialog.show();
                                    options = new HashMap<>();
                                    options.put("id",dataDTOList.get(position).getId());
                                }
                            });

                        }
                    } else if (dataDTO.getReturnStatus() == 4041) {
                        tv_apply.setText(R.string.immediate_order);
                        tv_apply.setVisibility(View.VISIBLE);
                        ctl_apply.setVisibility(View.VISIBLE);

                    } else if(dataDTO.getReturnStatus() == 4099){
                        tv_pick_time.setVisibility(View.GONE);
                        ctl_address.setVisibility(View.GONE);
                        tv_hint.setVisibility(View.GONE);
                    }else if (dataDTO.getReturnStatus() == 9000) {
                        tv_apply.setText(R.string.immediate_order);
                        tv_apply.setVisibility(View.VISIBLE);
                        ctl_apply.setVisibility(View.VISIBLE);
                        tv_pick_time.setVisibility(View.GONE);
                        ctl_address.setVisibility(View.GONE);
                        tv_hint.setVisibility(View.GONE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }


        };


        binding.recyclerview.setAdapter(baseRVAdapter);
        view.findViewById(R.id.tv_goguangguang).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_HOME)
                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                    .setIndex(MainFragment.TAB_INDEX_HOME));
            ((SupportFragment) getParentFragment()).popTo(MainFragment.class, false);
            }
        });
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
                page=page+1;
                myreverseordercenterquerylist();
                binding.smartrefreshlayout.finishRefresh(true);
                binding.smartrefreshlayout.finishLoadMore(true);

            }

            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                page=1;
                dataDTOList.clear();
                myreverseordercenterquerylist();
                binding.smartrefreshlayout.finishRefresh(true);
                binding.smartrefreshlayout.finishLoadMore(true);

            }
        });

        selectTimeDialog = new SelectTimeDialog(requireActivity());
        selectTimeResultDialog = new SelectTimeResultDialog(requireActivity());

        queryarriveStoreTimelist();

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
                selectTimeResultDialog.selectTime(selectTimeResult);
                selectTimeResultDialog.show();
            }
        });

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
                                selectTimeBean.getData().getArriveStoreTimeList().get(index).setXZcanChoice(false);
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
                                    ToastUtils.show(commonResultBean.getMessage());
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
    private String storeId,returnFlag;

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
                                if(dataDTOList.size()>0){
                                    zanwuLayout.setVisibility(View.GONE);
                                }else {
                                    zanwuLayout.setVisibility(View.VISIBLE);
                                }
                                if(afterOrderBean.getData().size()==0){
                                    binding.ivShowMoreView.setVisibility(View.VISIBLE);
                                }else {
                                    binding.ivShowMoreView.setVisibility(View.GONE);

                                }
                                networkErrorLayout.setVisibility(View.GONE);

                            }
                            baseRVAdapter.notifyDataSetChanged();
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

        String token = AccountHelper.getInstance().getToken();
        DialogUtil.showYJGLoadingDialog(this.getContext());
//        Log.d("===点击取消==",token+"=22="+id);

        RetrofitClient.getInstance()
                .getNewApiService()
                .getMyorderdetailreturncancel(id)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    try {
                        Log.d("====取消==","=="+"");
                        if (result.isSuccess()){
//                            String data=result.getData();
//                            org.json.JSONObject jsonObject=new org.json.JSONObject(data);
//                            Log.d("====取消==","=="+jsonObject.getString("returnStatusNote"));
//                            showToast(jsonObject.getString("returnStatusNote"));
                            page=1;
                            dataDTOList.clear();
                            myreverseordercenterquerylist();
                        }else {
                            if(TextUtils.isEmpty(result.getMessage())){
                                showToast(result.getMessage());
                            }
                        }


                    } catch (Exception e) {
                        e.printStackTrace();

                    }
                }, throwable -> {
                    page=1;
                    dataDTOList.clear();
                    myreverseordercenterquerylist();
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });

    }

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
                                baseRVAdapter.notifyItemChanged(position);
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
}
