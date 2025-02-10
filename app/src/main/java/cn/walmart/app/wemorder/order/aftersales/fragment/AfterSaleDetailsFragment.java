package cn.walmart.app.wemorder.order.aftersales.fragment;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Html;
import android.text.SpannableString;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.blankj.utilcode.util.ToastUtils;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.wanglu.photoviewerlibrary.PhotoViewer;

import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemorder.aftersale.adapter.AfterSaleDetailsAdapter;
import cn.walmart.app.wemorder.aftersale.adapter.AfterSaleDetailsPicAdapter;
import cn.walmart.app.wemorder.allorder.fragment.PlatformOrderDetailFragment;
import cn.walmart.app.wemorder.dialog.SelectTimeBean;
import cn.walmart.app.wemorder.order.aftersales.bean.MyreverseordercenterBean;
import cn.walmart.app.wemorder.order.aftersales.bean.OrderdetailreturnBean;
import cn.walmart.app.wemorder.order.aftersales.bean.StoreInfoBean;
import cn.walmart.app.wemorder.order.o2ohome.dialog.DeliveryTimeListDialog;
import cn.walmart.app.wemorder.order.platform.bean.ShopMessageDataBean;
import cn.walmart.app.wemother.checkout.bean.WalmartCheckoutBean;
import cn.walmart.app.wemutil.BigDecimalUtils;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.dialog.SelectTimeDialog;
import cn.walmart.app.wemwidget.dialog.SelectTimeResultDialog;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.ResponseBody;
import timber.log.Timber;

//售后详情tv_apply
//fullGoodReceiverAddress
// goodReceiverName
// goodReceiverMobile
public class AfterSaleDetailsFragment extends BaseFragment {
    List<OrderdetailreturnBean.DataDTO.ReturnProductDTO> returnProductList;
    List<OrderdetailreturnBean.DataDTO.ReturnProductDTO> returnProductList1;
    @BindView(R.id.iv_goback)
    ImageView iv_goback;
    @BindView(R.id.tv_returnstatusstr)
    TextView tv_returnstatusstr;
    @BindView(R.id.tv_returnstatusnote)
    TextView tv_returnstatusnote;

    @BindView(R.id.recyclerview)
    RecyclerView recyclerview;

    @BindView(R.id.tv_apply)
    TextView tv_apply;
    @BindView(R.id.ctl_apply)
    ConstraintLayout ctl_apply;
    RecyclerView pic_ry;
    AfterSaleDetailsAdapter afterSaleDetailsAdapter;
    TextView tv_ordercreatetime;
    TextView tv_ordercode;
    TextView tv_returncode;
    TextView tv_returnreason;
    TextView tv_storeid;
    TextView tv_saleafter;
    TextView tv_type;
    TextView tv_returnremark;
    TextView tv_detailAddress;
    TextView tv_goodsreturntype;
    AfterSaleDetailsPicAdapter afterSaleDetailsPicAdapter;
    String returnStatus = "";
    String orderCode;
    TextView tv_name_phone, tv_consigneeAddress, tv_arrivestorestarttime;
    TextView tv_total_money;
    SelectTimeDialog selectTimeDialog;
    Map<String, Object> options;
    SelectTimeResultDialog selectTimeResultDialog;
    String selectTimeResult = "";
    String goodsReturnType = "";
    String type = "";
    String actualReturnExtField1 = "";
    ConstraintLayout ctl_address;
    View foot_down;
    TextView tv_total_amount;
    OrderdetailreturnBean.DataDTO orderdetailreturnBeandto;
    ConstraintLayout ctl_pick_time;
    String contactMobileNo = "";
    TextView tv_freight;
    View view_lineXX;
    private String ShStoreId;
    private LinearLayout ll_tuikuanYY,ll_tuikuanSM;
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_aftersaledetails;
    }

    public static final String EXTRA_CODE = "id";
    public  String EXTRA_CODEID ;

    public static AfterSaleDetailsFragment newInstance(String orderCode,String referPath,String referPageName) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_CODE, orderCode);
        bundle.putString("referPath", referPath);
        bundle.putString("referPageName", referPageName);
        AfterSaleDetailsFragment fragment = new AfterSaleDetailsFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_F3F5F6)
                .init();
    }
    class RtlGridLayoutManager extends GridLayoutManager {
        public RtlGridLayoutManager(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
            super(context, attrs, defStyleAttr, defStyleRes);
        }

        public RtlGridLayoutManager(Context context, int spanCount) {
            super(context, spanCount);
        }

        public RtlGridLayoutManager(Context context, int spanCount, int orientation, boolean reverseLayout) {
            super(context, spanCount, orientation, reverseLayout);
        }

        @Override
        protected boolean isLayoutRTL() {
            return true;
        }

    }
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        selectTimeResultDialog = new SelectTimeResultDialog(requireActivity());
        EXTRA_CODEID= getArguments().getString(EXTRA_CODE);
        options = new HashMap<>();
        options.put("id", EXTRA_CODEID);
        returnProductList = new ArrayList<>();
        returnProductList1 = new ArrayList<>();
        recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        afterSaleDetailsAdapter = new AfterSaleDetailsAdapter();

        recyclerview.setAdapter(afterSaleDetailsAdapter);
        View foot_aftersaledetails = LayoutInflater.from(getContext()).inflate(R.layout.foot_aftersaledetails, null);
        View head_aftersaledetails = LayoutInflater.from(getContext()).inflate(R.layout.head_aftersaledetails, null);
        ll_tuikuanYY=foot_aftersaledetails.findViewById(R.id.ll_tuikuanYY);
        ll_tuikuanSM=foot_aftersaledetails.findViewById(R.id.ll_tuikuanSM);

        tv_freight = head_aftersaledetails.findViewById(R.id.tv_freight);
        tv_ordercreatetime = foot_aftersaledetails.findViewById(R.id.tv_ordercreatetime);
        tv_ordercode = foot_aftersaledetails.findViewById(R.id.tv_ordercode);
        tv_returncode = foot_aftersaledetails.findViewById(R.id.tv_returncode);
        tv_storeid = foot_aftersaledetails.findViewById(R.id.tv_storeid);
        tv_type = foot_aftersaledetails.findViewById(R.id.tv_type);
        tv_saleafter = foot_aftersaledetails.findViewById(R.id.tv_saleafter);
        tv_returnremark = foot_aftersaledetails.findViewById(R.id.tv_returnremark);
        tv_detailAddress = foot_aftersaledetails.findViewById(R.id.tv_detailAddress);
        pic_ry = foot_aftersaledetails.findViewById(R.id.pic_ry);
        tv_returnreason = foot_aftersaledetails.findViewById(R.id.tv_returnReason);

        pic_ry.setLayoutManager(new RtlGridLayoutManager(getActivity(), 5));

        afterSaleDetailsPicAdapter = new AfterSaleDetailsPicAdapter();
        pic_ry.setAdapter(afterSaleDetailsPicAdapter);
        afterSaleDetailsPicAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int posion) {
                PhotoViewer.INSTANCE
                        //设置图片数据
                        .setData((ArrayList<String>)  afterSaleDetailsPicAdapter.getData())
                        //设置当前位置
                        .setCurrentPage(posion)
                        .setIndicatorType("INDICATOR_TYPE_TEXT")
                        //设置图片控件容器
                        //他需要容器的目的是
                        //显示缩放动画
                        .setImgContainer(pic_ry)
                        //设置图片加载回调
                        .setShowImageViewInterface((imageView, url) -> {
                            Glide.with(getActivity())
                                    .load(url)
                                    .into(imageView);
                        })
                        //启动界面
                        .start(AfterSaleDetailsFragment.this);
            }
        });
        afterSaleDetailsAdapter.addFooterView(foot_aftersaledetails);
        afterSaleDetailsAdapter.addHeaderView(head_aftersaledetails);
        foot_down = LayoutInflater.from(requireContext()).inflate(R.layout.foot_down, null);
        tv_total_amount = foot_down.findViewById(R.id.tv_total_amount);
        foot_down.setVisibility(View.GONE);
        afterSaleDetailsAdapter.addFooterView(foot_down, 0);
        ctl_address = head_aftersaledetails.findViewById(R.id.ctl_address);
        tv_name_phone = head_aftersaledetails.findViewById(R.id.tv_name_phone);
        tv_consigneeAddress = head_aftersaledetails.findViewById(R.id.tv_consigneeAddress);
        tv_goodsreturntype = head_aftersaledetails.findViewById(R.id.tv_goodsreturntype);
        tv_arrivestorestarttime = head_aftersaledetails.findViewById(R.id.tv_arrivestorestarttime);
        tv_total_money = head_aftersaledetails.findViewById(R.id.tv_total_money);
        ctl_pick_time = head_aftersaledetails.findViewById(R.id.ctl_pick_time);
        view_lineXX=head_aftersaledetails.findViewById(R.id.view_lineXX);
        foot_down.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                foot_down.setVisibility(View.GONE);
                afterSaleDetailsAdapter.setNewData(returnProductList);
            }
        });
        iv_goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pop();
            }
        });

        selectTimeDialog = new SelectTimeDialog(requireActivity());
        DeliveryTimeListDialog deliveryTimeListDialog = new DeliveryTimeListDialog(requireActivity(), this);
        deliveryTimeListDialog.setUpdateTimeCallBack(new DeliveryTimeListDialog.UpdateTimeCallBack() {
            @Override
            public void onCallBack(WalmartCheckoutBean.EstimateTimeList data) {

                Log.v("--->sb_sure", "checkTimeItem1" + new Gson().toJson(data));
            }
        });

        tv_arrivestorestarttime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (tv_arrivestorestarttime.getText().toString().contains("时间")) {
                    selectTimeDialog.show();
                } else if (tv_arrivestorestarttime.getText().toString().contains("联系门店")) {
                    getShopData(ShStoreId);
                }else if((tv_arrivestorestarttime.getText().toString().contains("查看物流"))){
                    start(AfterDetailsLogisticsFragment.newInstance(orderdetailreturnBeandto.getReturnCode(),orderdetailreturnBeandto.getExtField1()));
                }else {
                    //returnStatus  退货状态 4000 待审核；4010 审核通过；4020 审核不通过；4030 待验货；4040 验货通过；4041 验货不通过；4099 已完成；9000 已关闭
                    if (!TextUtils.isEmpty(returnStatus)) {
                        if (returnStatus.equals("4000")) {

                        }
//                        if (returnStatus.equals("4010")) {
//                            start(AfterDetailsLogisticsFragment.newInstance(orderdetailreturnBeandto.getReturnCode()));
//                        }
//                        if (returnStatus.equals("4020")) {
//                           // ShowCallDialog(contactMobileNo);
//                        }
//                        if (returnStatus.equals("4030")) {
//                            start(AfterDetailsLogisticsFragment.newInstance(orderdetailreturnBeandto.getReturnCode()));
//                        }
//                        if (returnStatus.equals("4040")) {
//                            start(AfterDetailsLogisticsFragment.newInstance(orderdetailreturnBeandto.getReturnCode()));
//                        }
//                        if (returnStatus.equals("4041")) {
//
//                        }
//                        if (returnStatus.equals("4099")) {
//                            start(AfterDetailsLogisticsFragment.newInstance(orderdetailreturnBeandto.getReturnCode()));
//                        }
//                        if (returnStatus.equals("9000")) {
//
//                        }
                    }
                }
            }
        });
        tv_apply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (!TextUtils.isEmpty(returnStatus)) {
                    if (returnStatus.equals("4020")) {
                        startWithPop(PlatformOrderDetailFragment.newInstance(orderCode, false));
                    }
                    if (returnStatus.equals("4041")) {
                        startWithPop(PlatformOrderDetailFragment.newInstance(orderCode, false));
                    }
                    if (returnStatus.equals("9000")) {
                        startWithPop(PlatformOrderDetailFragment.newInstance(orderCode, false));
                    }
                    if (returnStatus.equals("4000")) {
                        getMyorderdetailreturncancel();
                    }
                }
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
                Log.d("===时间==","=="+selectTimeResult);
                selectTimeResultDialog.selectTime(selectTimeResult);
                selectTimeResultDialog.show();

            }
        });
        getmyorderdetailOrderCode();
        queryarriveStoreTimelist();
    }

    @SuppressLint("CheckResult")
    public void getmyorderdetailOrderCode() {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMyorderdetailreturnid(EXTRA_CODEID)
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
                            OrderdetailreturnBean orderdetailreturnBean = new Gson().fromJson(results, OrderdetailreturnBean.class);
                            //type 1未发货取消 2仅退款已发货 3退款退货4 换货 5按重量退差
                            //goodsReturnType 寄回方式 0 前往门店退货 ,1 上门取货
                            //returnStatus  退货状态 4000 待审核；4010 审核通过；4020 审核不通过；4030 待验货；4040 验货通过；4041 验货不通过；4099 已完成；9000 已关闭
                            if (orderdetailreturnBean.getCode().equals("0")) {
                                tv_apply.setVisibility(View.GONE);
                                ctl_apply.setVisibility(View.GONE);
                                actualReturnExtField1 = orderdetailreturnBean.getData().getActualReturnExtField1();
                                orderdetailreturnBeandto = orderdetailreturnBean.getData();
                                orderCode = orderdetailreturnBean.getData().getOrderCode();
                                returnStatus = orderdetailreturnBean.getData().getReturnStatus();
                                ShStoreId=orderdetailreturnBean.getData().getStoreId();

                                if (orderdetailreturnBean.getData().getReturnStatus().equals("4000")) {
                                    tv_arrivestorestarttime.setVisibility(View.GONE);
                                    tv_apply.setText("取消申请");
//                                    tv_apply.setVisibility(View.VISIBLE);
//                                    ctl_apply.setVisibility(View.VISIBLE);
                                    if (orderdetailreturnBean.getData().getType() == 1) {
                                        ctl_address.setVisibility(View.GONE);
                                    }
                                    if(orderdetailreturnBean.getData().getType()!=1&& !"3009".equals(orderdetailreturnBean.getData().getReturnReason())){
                                        Log.d("===ctl_apply==","=="+orderdetailreturnBean.getData().getIsCancel());
                                        if(!TextUtils.isEmpty(orderdetailreturnBean.getData().getIsCancel())&&orderdetailreturnBean.getData().getIsCancel().equals("1")){
                                            ctl_apply.setVisibility(View.GONE);
                                        }else {
                                            tv_apply.setVisibility(View.VISIBLE);
                                            ctl_apply.setVisibility(View.VISIBLE);
                                        }

                                    }else if(orderdetailreturnBean.getData().getType()==3&&orderdetailreturnBean.getData().getGoodsReturnType() == 0){

                                    }else {
                                        ctl_apply.setVisibility(View.GONE);
                                    }

                                }
                                if (orderdetailreturnBean.getData().getReturnStatus().equals("4010")) {
                                    if (orderdetailreturnBean.getData().getType() == 1 || orderdetailreturnBean.getData().getType() == 2) {
                                        if (orderdetailreturnBean.getData().getGoodsReturnType() == 0) {
                                            ctl_address.setVisibility(View.GONE);
                                        }
                                    }

                                }
                                if (orderdetailreturnBean.getData().getReturnStatus().equals("4020")) {
                                    tv_apply.setText(R.string.immediate_order);
                                    tv_apply.setVisibility(View.VISIBLE);
                                    ctl_apply.setVisibility(View.VISIBLE);
//                                    if (orderdetailreturnBean.getData().getType() == 3) {
//                                        if (orderdetailreturnBean.getData().getGoodsReturnType() == 1) {
//                                            ctl_address.setVisibility(View.GONE);
//                                        }
//                                    }
                                    ctl_address.setVisibility(View.GONE);
//

                                }
                                if (orderdetailreturnBean.getData().getReturnStatus().equals("4030")||orderdetailreturnBean.getData().getReturnStatus().equals("4040") ) {
                                    if (orderdetailreturnBean.getData().getType() == 3) {
                                        if (orderdetailreturnBean.getData().getGoodsReturnType() == 1) { //退款退货且选择商家上门取货
                                            tv_arrivestorestarttime.setVisibility(View.VISIBLE);
                                            Log.d("===时间==","=="+orderdetailreturnBean.getData().getArriveStoreStartTime());
                                            //待验货状态下且没有选择取货时间显示选择取货时间按钮
                                            setTimeData(orderdetailreturnBean.getData().getArriveStoreStartTime(),orderdetailreturnBean.getData().getArriveStoreEndTime(),true);
                                        }else if (orderdetailreturnBean.getData().getGoodsReturnType() == 0){//前往门店退货
                                            tv_name_phone.setVisibility(View.GONE);
                                            tv_arrivestorestarttime.setText("联系门店");
                                            tv_arrivestorestarttime.setTextColor(Color.parseColor("#0787F3"));
                                            tv_arrivestorestarttime.setCompoundDrawables(null, null, null, null);
                                            tv_arrivestorestarttime.setVisibility(View.VISIBLE);
                                        }
                                    }
                                }
                                if (orderdetailreturnBean.getData().getReturnStatus().equals("4041")) {
                                    tv_apply.setText(R.string.immediate_order);
                                    tv_apply.setVisibility(View.VISIBLE);
                                    ctl_apply.setVisibility(View.VISIBLE);
                                    if (orderdetailreturnBean.getData().getType() == 1) {
                                        ctl_address.setVisibility(View.GONE);
                                    }
                                    tv_arrivestorestarttime.setVisibility(View.GONE);
                                }

                                if (orderdetailreturnBean.getData().getReturnStatus().equals("4099")) {
                                    tv_arrivestorestarttime.setText("联系门店");
                                    tv_arrivestorestarttime.setCompoundDrawables(null, null, null, null);
                                    tv_arrivestorestarttime.setTextColor(Color.parseColor("#0787F3"));
                                    tv_arrivestorestarttime.setVisibility(View.VISIBLE);
                                    if (orderdetailreturnBean.getData().getType() == 1) {//仅退款
                                        if (orderdetailreturnBean.getData().getGoodsReturnType() == 0) {//退款成功
                                            tv_name_phone.setVisibility(View.GONE);
                                            tv_consigneeAddress.setText("门店地址：" + orderdetailreturnBean.getData().getFullGoodReceiverAddress());
                                            tv_consigneeAddress.setTextColor(Color.parseColor("#111314"));
                                            tv_consigneeAddress.setVisibility(View.VISIBLE);
                                            ctl_address.setVisibility(View.GONE);
                                        }else {
                                            tv_arrivestorestarttime.setVisibility(View.GONE);

                                        }
                                    }else  if (orderdetailreturnBean.getData().getType() == 3){//退货退款

                                        if (orderdetailreturnBean.getData().getGoodsReturnType() == 0) {//退款成功
                                            tv_name_phone.setVisibility(View.GONE);
                                            ctl_address.setVisibility(View.VISIBLE);
                                        }else if (orderdetailreturnBean.getData().getGoodsReturnType() == 1) {
                                            if (!TextUtils.isEmpty(orderdetailreturnBean.getData().getArriveStoreStartTime())) {
                                                if(!orderdetailreturnBeandto.getExtField1().equals("3")){
                                                    tv_arrivestorestarttime.setTextColor(Color.parseColor("#111314"));
                                                    tv_arrivestorestarttime.setVisibility(View.VISIBLE);
                                                    setTimeData(orderdetailreturnBean.getData().getArriveStoreStartTime(),orderdetailreturnBean.getData().getArriveStoreEndTime(),true);
                                                }else {
                                                    tv_arrivestorestarttime.setVisibility(View.GONE);
                                                }
                                            }else {
                                                tv_arrivestorestarttime.setVisibility(View.GONE);

                                            }
                                        }

                                    }
                                }
                                if (orderdetailreturnBean.getData().getReturnStatus().equals("9000")) {
                                    ctl_pick_time.setVisibility(View.GONE);
                                    view_lineXX.setVisibility(View.GONE);
                                    tv_apply.setText(R.string.immediate_order);
                                    tv_apply.setVisibility(View.VISIBLE);
                                    ctl_apply.setVisibility(View.VISIBLE);
                                    tv_arrivestorestarttime.setVisibility(View.GONE);
                                    if(orderdetailreturnBean.getData().getType() == 1&&orderdetailreturnBean.getData().getGoodsReturnType() == 0){//已取消售后
                                        ctl_address.setVisibility(View.GONE);
                                    }else if(orderdetailreturnBean.getData().getType() == 3&&orderdetailreturnBean.getData().getGoodsReturnType() == 0){
                                        tv_name_phone.setVisibility(View.GONE);
                                        ctl_address.setVisibility(View.VISIBLE);
                                        ctl_pick_time.setVisibility(View.VISIBLE);
                                        tv_arrivestorestarttime.setCompoundDrawables(null, null, null, null);
                                        tv_arrivestorestarttime.setTextColor(Color.parseColor("#0787F3"));
                                        tv_arrivestorestarttime.setText("联系门店");
                                        tv_arrivestorestarttime.setVisibility(View.VISIBLE);

                                    }
                                }

                                if (orderdetailreturnBean.getData().getType() == 2) {
                                    ctl_pick_time.setVisibility(View.GONE);
                                    view_lineXX.setVisibility(View.GONE);
                                    ctl_address.setVisibility(View.GONE);

                                }
                                if(!TextUtils.isEmpty(orderdetailreturnBean.getData().getReturnStatusNote())){
                                    tv_returnstatusstr.setText(orderdetailreturnBean.getData().getReturnStatusNote());
                                }else {
                                    if(orderdetailreturnBean.getData().getReturnStatus().equals("4020")){
                                        tv_returnstatusstr.setText(""+orderdetailreturnBean.getData().getAuditReason());
                                    }else if(orderdetailreturnBean.getData().getReturnStatus().equals("9000")){
                                        tv_returnstatusstr.setText("您已撤销本次退款申请");
                                    }
                                }
                                tv_returnstatusnote.setText(orderdetailreturnBean.getData().getReturnStatusStr());
                                if (!orderdetailreturnBean.getData().getReturnProduct().isEmpty() && orderdetailreturnBean.getData().getReturnProduct().size() > 0) {
                                   if(orderdetailreturnBean.getData().getReturnProduct().size()>0){
                                       orderdetailreturnBean.getData().getReturnProduct().get(0).setOrderSource(orderdetailreturnBean.getData().getOrderSource());
                                   }
                                    returnProductList.addAll(orderdetailreturnBean.getData().getReturnProduct());
                                    returnProductList1.clear();
                                    if (orderdetailreturnBean.getData().getReturnProduct().size() > 3) {
                                        for (int index = 0; index < 3; index++) {
                                            returnProductList1.add(orderdetailreturnBean.getData().getReturnProduct().get(index));
                                        }
                                    } else {
                                        returnProductList1.addAll(orderdetailreturnBean.getData().getReturnProduct());
                                    }
                                }
                                if (returnProductList.size() > 3) {
                                    foot_down.setVisibility(View.VISIBLE);
                                } else {
                                    foot_down.setVisibility(View.GONE);
                                }
                                String totalresult = "0";

                                for (int index = 0; index < returnProductList.size(); index++) {
                                    totalresult = BigDecimalUtils.add1(totalresult, returnProductList.get(index).getNum() + "").setScale(0, RoundingMode.DOWN).toString();
                                }
                                tv_total_amount.setText("共" + totalresult + "件");

                                String result_total_money = orderdetailreturnBean.getData().getApplyUnionReturnAmount()+"";
//                                for (int index = 0; index < orderdetailreturnBean.getData().getReturnProduct().size(); index++) {
//                                    result_total_money =BigDecimalUtils.multiply(returnProductList.get(index).getNum()+"",returnProductList.get(index).getProductPriceSale()+"").toString();
//                                }
                                SpannableString span3 = StringUtil.changTVsize("" + PriceUtils.formatPrice(result_total_money), 0.7f);//包装费不显示负号
                                tv_total_money.setText(span3);
                                if (!TextUtils.isEmpty(orderdetailreturnBean.getData().getActualReturnPackagingFee())&&!TextUtils.isEmpty(orderdetailreturnBean.getData().getFreight())) {
                                   String baozhuangtext="";
                                    String yunfeiText="";
                                    double baoozhuan=Double.parseDouble(orderdetailreturnBean.getData().getActualReturnPackagingFee());
                                    if(baoozhuan>0){
                                        baozhuangtext= "包装费"+PriceUtils.formatPrice(orderdetailreturnBean.getData().getActualReturnPackagingFee() );
                                    }
                                    double yunfeiPrice=Double.parseDouble(orderdetailreturnBean.getData().getFreight());
                                    if(yunfeiPrice>0){
                                        yunfeiText= "运费"+PriceUtils.formatPrice(orderdetailreturnBean.getData().getFreight() );
                                    }
                                    tv_freight.setVisibility(View.VISIBLE);
                                    if(baoozhuan>0&&yunfeiPrice>0){
                                        tv_freight.setText("(含" +baozhuangtext+ "，" + yunfeiText+ ")");
                                    }else if(baoozhuan>0){
                                        tv_freight.setText("(含" +baozhuangtext+ ")");
                                    }else if(yunfeiPrice>0){
                                        tv_freight.setText("(含" +yunfeiText+ ")");
                                    }else {
                                        tv_freight.setVisibility(View.GONE);
                                    }

                                    double price=Double.parseDouble(orderdetailreturnBean.getData().getActualReturnPackagingFee())+Double.parseDouble(orderdetailreturnBean.getData().getFreight());
                                    double pricess=Double.parseDouble(result_total_money)+price;
                                    SpannableString span1 = StringUtil.changTVsize("" + PriceUtils.formatPrice(pricess), 0.7f);//包装费不显示负号
                                    tv_total_money.setText(span1);

                                }else if(!TextUtils.isEmpty(orderdetailreturnBean.getData().getActualReturnPackagingFee())){
                                    tv_freight.setVisibility(View.VISIBLE);
                                    tv_freight.setText("(含包装费" +PriceUtils.formatPrice(orderdetailreturnBean.getData().getActualReturnPackagingFee())+")" );
                                    double baozhuanprice=Double.parseDouble(orderdetailreturnBean.getData().getActualReturnPackagingFee());
                                    double pricess=Double.parseDouble(result_total_money)+baozhuanprice;
                                    SpannableString span1 = StringUtil.changTVsize("" + PriceUtils.formatPrice(pricess), 0.7f);//包装费不显示负号
                                    tv_total_money.setText(span1);
                                    if(baozhuanprice>0){
                                        tv_freight.setVisibility(View.VISIBLE);
                                    }else {
                                        tv_freight.setVisibility(View.GONE);
                                    }

                                }else  if(!TextUtils.isEmpty(orderdetailreturnBean.getData().getFreight())){
                                    tv_freight.setVisibility(View.VISIBLE);
                                    tv_freight.setText("(含运费" + orderdetailreturnBean.getData().getFreight() + ")");
                                    double yunfeiprice=Double.parseDouble(orderdetailreturnBean.getData().getFreight());
                                    double pricess=Double.parseDouble(result_total_money)+yunfeiprice;
                                    SpannableString span1 = StringUtil.changTVsize("" + PriceUtils.formatPrice(pricess), 0.7f);//包装费不显示负号
                                    tv_total_money.setText(span1);
                                    if(yunfeiprice>0){
                                        tv_freight.setVisibility(View.VISIBLE);
                                    }else {
                                        tv_freight.setVisibility(View.GONE);
                                    }
                                }else {
                                    tv_freight.setVisibility(View.GONE);
                                }

                                afterSaleDetailsAdapter.setNewData(returnProductList1);
                                tv_ordercreatetime.setText(orderdetailreturnBean.getData().getOrderCreateTime());
                                tv_ordercode.setText(orderdetailreturnBean.getData().getOrderCode() + "  复制");
                                tv_ordercode.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        copy(orderdetailreturnBean.getData().getOrderCode());
                                    }
                                });
                                tv_returncode.setText(orderdetailreturnBean.getData().getReturnCode() + "  复制");
                                tv_returncode.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        copy(orderdetailreturnBean.getData().getReturnCode());
                                    }
                                });

                                if (!TextUtils.isEmpty(orderdetailreturnBean.getData().getConsigneeAddress())) {
                                    tv_storeid.setText(orderdetailreturnBean.getData().getConsigneeAddress());
                                }
                                if (TextUtils.isEmpty(orderdetailreturnBean.getData().getGoodsReturnTypeStr())) {
                                    tv_goodsreturntype.setVisibility(View.GONE);
                                } else {
                                    tv_goodsreturntype.setVisibility(View.VISIBLE);
                                    tv_goodsreturntype.setText(orderdetailreturnBean.getData().getGoodsReturnTypeStr());
                                    if (orderdetailreturnBean.getData().getGoodsReturnTypeStr().equals("待审核")) {
                                        tv_arrivestorestarttime.setVisibility(View.GONE);
                                    }
                                }
                                goodsReturnType = orderdetailreturnBean.getData().getGoodsReturnType() + "";

                                type = orderdetailreturnBean.getData().getType() + "";
                                tv_saleafter.setText(orderdetailreturnBean.getData().getTypeStr());
                                tv_returnremark.setText(orderdetailreturnBean.getData().getReturnReason());
                                if(orderdetailreturnBean.getData().getOrderSource()==19){
                                    ll_tuikuanYY.setVisibility(View.GONE);
                                }
                                if(orderdetailreturnBean.getData().getOrderSource()==19){
                                    ll_tuikuanSM.setVisibility(View.GONE);
                                }
                                if(orderdetailreturnBean.getData().getReturnReason().equals("3009")){
                                    tv_returnremark.setText("拒收");
                                    ctl_address.setVisibility(View.GONE);
                                }else if(orderdetailreturnBean.getData().getReturnReason().equals("1009")){
                                    tv_returnremark.setText("缺货");
                                }else  if(orderdetailreturnBean.getData().getReturnReason().equals("2007")){
                                    tv_returnremark.setText("其他");
                                }else {
                                    tv_returnremark.setText("无");
                                }
                                if(!TextUtils.isEmpty(orderdetailreturnBean.getData().getReturnRemark())){
                                    tv_returnreason.setText(orderdetailreturnBean.getData().getReturnRemark());
                                }else {
                                    tv_returnreason.setText("无");

                                }

                                if (!TextUtils.isEmpty(orderdetailreturnBean.getData().getGoodReceiverName())) {
                                    tv_name_phone.setText(orderdetailreturnBean.getData().getGoodReceiverName() + "  " + orderdetailreturnBean.getData().getGoodReceiverMobile());
                                    tv_consigneeAddress.setText(orderdetailreturnBean.getData().getFullGoodReceiverAddress());
                                }


                                if (!orderdetailreturnBean.getData().getStoreId().isEmpty()) {
                                    storeInfo(orderdetailreturnBean.getData().getStoreId());
                                }
                                afterSaleDetailsPicAdapter.setNewData(orderdetailreturnBean.getData().getPicUrlList());


                            } else {
                                ToastUtils.showLong(orderdetailreturnBean.getMessage());
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.v("--->getMyorderdetail", "Exception=" + e.getMessage());
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        hideLoading();
                    }

                    @Override
                    public void onComplete() {
                        hideLoading();
                    }
                });
    }
    private void setTimeData(String StartTime,String EndTime,boolean isWuliu){
        if (!TextUtils.isEmpty(StartTime)) {
            LocalDate localDate=LocalDate.now();
            LocalDate  tomorrow=  localDate.plusDays(1);
            String startime=StartTime.split(" ")[1];
            String endtime=EndTime.split(" ")[1];
            String startimeD=startime.split(":")[0]+":"+startime.split(":")[1];
            String endtimeD=endtime.split(":")[0]+":"+endtime.split(":")[1];
            if(localDate.toString().equals(StartTime.split(" ")[0])){
                String timeContent="今天"+startimeD+"-"+endtimeD;
                Log.d("===getExtField1==","=="+orderdetailreturnBeandto.getExtField1());
                if(isWuliu){////极速达，准时达显示时间和查看物流按钮
                    if(orderdetailreturnBeandto.getExtField1().equals("1")||orderdetailreturnBeandto.getExtField1().equals("2")){//显示时间 查看物流
                        timeContent=timeContent+"<font color='#0787F3'>"+" 查看物流" + "</font>";
                    }
                }else {
//                    timeContent=timeContent+"<font color='#111314'>"+" 上门取件" + "</font>";
                //全城配 显示时间
                }
                tv_arrivestorestarttime.setText(Html.fromHtml(timeContent));
            }else if(tomorrow.toString().equals(StartTime.split(" ")[0])){
                String timeContent="明天"+startimeD+"-"+endtimeD;
                if(isWuliu){
                    if(orderdetailreturnBeandto.getExtField1().equals("1")||orderdetailreturnBeandto.getExtField1().equals("2")){
                        timeContent=timeContent+"<font color='#0787F3'>"+" 查看物流" + "</font>";
                    }
                }else {
//                    timeContent=timeContent+"<font color='#111314'>"+" 上门取件" + "</font>";

                }
                tv_arrivestorestarttime.setText(Html.fromHtml(timeContent));
            }else {
//                tv_arrivestorestarttime.setText(StartTime.split(" ")[0]+" "+startimeD+"-"+endtimeD+"\n上门取件");
                String timeContent=StartTime.split(" ")[0]+" "+startimeD+"-"+endtimeD;
                if(isWuliu){
                    if(orderdetailreturnBeandto.getExtField1().equals("1")||orderdetailreturnBeandto.getExtField1().equals("2")){
                        timeContent=timeContent+"<font color='#0787F3'>"+" 查看物流" + "</font>";
                    }
                }else {
//                    timeContent=timeContent+"<font color='#111314'>"+" 上门取件" + "</font>";

                }
                tv_arrivestorestarttime.setText(Html.fromHtml(timeContent));
            }
        } else {
            tv_arrivestorestarttime.setText(orderdetailreturnBeandto.getReturnStatusNote());

        }
    }
    private void copy(String text) {
        try {
            android.content.ClipboardManager cmb = (android.content.ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", text);
            cmb.setPrimaryClip(mClipData);
            showToast( "复制成功");
        } catch (Exception e) {

        }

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
                                    tv_arrivestorestarttime.setText(selectTimeResult);
                                    tv_arrivestorestarttime.setVisibility(View.VISIBLE);
                                    getmyorderdetailOrderCode();


                                } else {
                                    cn.walmart.app.wemhome.selectcity.utils.ToastUtils.show(commonResultBean.getMessage());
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

    public void storeInfo(String storeId) {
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
                            Log.v("--->storeInfo", "storeId=" + storeId);
                            Log.v("--->storeInfo", "storeInfo=" + reuslt);
                            StoreInfoBean storeInfoBean = JSON.parseObject(reuslt, StoreInfoBean.class);
                            if (storeInfoBean.getCode().equals("0")) {
                                tv_detailAddress.setText(storeInfoBean.getData().getProvinceName() + storeInfoBean.getData().getCityName() + storeInfoBean.getData().getRegionName() + storeInfoBean.getData().getDetailAddress());
                                contactMobileNo = storeInfoBean.getData().getContactMobileNo();
                                tv_storeid.setText(storeInfoBean.getData().getStoreName());
                                if (orderdetailreturnBeandto.getType() == 3 && orderdetailreturnBeandto.getGoodsReturnType() == 0) {
                                    tv_consigneeAddress.setText("门店地址："+storeInfoBean.getData().getProvinceName() + storeInfoBean.getData().getCityName() + storeInfoBean.getData().getRegionName() + storeInfoBean.getData().getDetailAddress());
                                    tv_consigneeAddress.setTextColor(Color.parseColor("#111314"));
                                    tv_name_phone.setVisibility(View.GONE);
                                    tv_arrivestorestarttime.setText("联系门店");
                                    tv_arrivestorestarttime.setTextColor(Color.parseColor("#0787F3"));
                                    tv_arrivestorestarttime.setCompoundDrawables(null, null, null, null);
                                    tv_arrivestorestarttime.setVisibility(View.VISIBLE);
                                }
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

    public void getMyorderdetailreturncancel() {
        DialogUtil.showYJGLoadingDialog(this.getContext());

        RetrofitClient.getInstance()
                .getNewApiService()
                .getMyorderdetailreturncancel(EXTRA_CODEID)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    try {
                        Log.d("====取消==","=="+new Gson().toJson(result));
                        if (result.isSuccess()){
//                            String data=result.getData();
//                             org.json.JSONObject jsonObject=new org.json.JSONObject(data);
//                            Log.d("====取消==","=="+jsonObject.getString("returnStatusNote"));
//                            showToast(jsonObject.getString("returnStatusNote"));
                            getmyorderdetailOrderCode();
                        }else {
                            if(TextUtils.isEmpty(result.getMessage())){
                                showToast(result.getMessage());
                            }
                        }


                    } catch (Exception e) {
                        e.printStackTrace();

                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });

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
                            Log.v("--->orderdetailcancel", "results=" + results);
                            SelectTimeBean selectTimeBean = new Gson().fromJson(results, SelectTimeBean.class);
                            for (int index = 0; index < selectTimeBean.getData().getArriveStoreTimeList().size(); index++) {
                                selectTimeBean.getData().getArriveStoreTimeList().get(index).setXZcanChoice(false);
                            }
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
    //门店信息
    private void getShopData(String storeId){
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getShopMessageData(storeId)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    Log.d("=====result==","=="+result.data);
                    hideLoading();
                    if (result != null && result.code.equals("0")) {
                        ShowCenterDialog(result);

                    }
                }, throwable -> {
                    hideLoading();
                    Log.e("=====resultgetMessage==","=="+throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private PopupWindow popupWindowShop;
    private void ShowCenterDialog(ShopMessageDataBean result){
        if(popupWindowShop!=null){
            if(popupWindowShop.isShowing()){
                return;
            }
        }
        View inflateCard = View.inflate(getActivity(), R.layout.show_centershop_messagelayout, null);
        popupWindowShop = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        popupWindowShop.setFocusable(true);
        popupWindowShop.setOutsideTouchable(true);
        popupWindowShop.setAnimationStyle(R.style.anim_popup_centerbar);
        WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
        lp.alpha = 0.8f;
        getActivity().getWindow().setAttributes(lp);
        TextView tv_mendianMessage=inflateCard.findViewById(R.id.tv_mendianMessage);
        TextView tv_mendianAddress=inflateCard.findViewById(R.id.tv_mendianAddress);
        TextView tv_mendianPhone=inflateCard.findViewById(R.id.tv_mendianPhone);
        tv_mendianMessage.setText(result.data.storeName);
        tv_mendianAddress.setText(result.data.provinceName+result.data.cityName+result.data.regionName+result.data.detailAddress);
        tv_mendianPhone.setText(result.data.contactMobileNo);

        popupWindowShop.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
                lp.alpha = 1f;
                getActivity().getWindow().setAttributes(lp);
            }
        });
        inflateCard.findViewById(R.id.btn_closeBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowShop.dismiss();
            }
        });
        popupWindowShop.showAtLocation(getActivity().findViewById(R.id.all_linyout),
                Gravity.CENTER, 0, 0);
    }
//    private PopupWindow popupWindowCall;
//    private void ShowCallDialog(String phone){
//        if(popupWindowCall!=null){
//            if(popupWindowCall.isShowing()){
//                return;
//            }
//        }
//        View inflateCard = View.inflate(getActivity(), R.layout.show_bottom_calllayout, null);
//        popupWindowCall = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
//        popupWindowCall.setFocusable(true);
//        popupWindowCall.setOutsideTouchable(true);
//        popupWindowCall.setAnimationStyle(R.style.anim_menu_bottombar);
//        WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
//        lp.alpha = 0.8f;
//        getActivity().getWindow().setAttributes(lp);
//        TextView tv_callPhone=inflateCard.findViewById(R.id.tv_callPhone);
//        TextView tv_lianxititle=inflateCard.findViewById(R.id.tv_lianxititle);
//        tv_lianxititle.setText("联系门店");
//
//        tv_callPhone.setText("呼叫 "+phone);
//        popupWindowCall.setOnDismissListener(new PopupWindow.OnDismissListener() {
//            @Override
//            public void onDismiss() {
//                WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
//                lp.alpha = 1f;
//                getActivity().getWindow().setAttributes(lp);
//            }
//        });
//        inflateCard.findViewById(R.id.tv_callPhone).setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
//                        .with(getView(), "权限被拒绝，请授权后使用")
//                        .withOpenSettingsButton(R.string.str_opening)
//                        .build();
//
//                Dexter.withActivity(getActivity())
//                        .withPermission(Manifest.permission.CALL_PHONE)
//                        .withListener(new CompositePermissionListener(new BasePermissionListener() {
//                            @Override
//                            public void onPermissionGranted(PermissionGrantedResponse response) {
//                                super.onPermissionGranted(response);
//
//                                AppUtil.makeSafePhoneCall(getContext(), phone);
//                            }
//                        }, snackbarOnDeniedPermissionListener))
//                        .check();
//            }
//        });
//        inflateCard.findViewById(R.id.tv_cancleBtn).setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                popupWindowCall.dismiss();
//            }
//        });
//        popupWindowCall.showAtLocation(getActivity().findViewById(R.id.all_linyout),
//                Gravity.BOTTOM, 0, 0);
//    }
}


//{
//        "4000":[
//        {
//        "name":"待审核",
//        "note":"正在加快审核中，请耐心等待",
//        "conds":[
//
//        ]
//        }
//        ],
//        "4010":[
//        {
//        "name":"退款中",
//        "note":"商家已同意，退款处理中",
//        "conds":[
//        "type == 1 || type == 2"
//        ]
//        },
//        {
//        "name":"商家已同意退货",
//        "note":"",
//        "conds":[
//        "type == 3 && goodsReturnType == 0"
//        ]
//        },
//        {
//        "name":"商家已同意退货",
//        "note":"请尽快选择上门时间",
//        "conds":[
//        "type == 3 && goodsReturnType == 1 && arriveStoreStartTime == null"
//        ]
//        },
//        {
//        "name":"商家已同意退货",
//        "note":"请保持手机畅通，等待骑手上门取货",
//        "conds":[
//        "type == 3 && goodsReturnType == 1 && arriveStoreStartTime != null"
//        ]
//        }
//        ],
//        "4020":[
//        {
//        "name":"未通过审核",
//        "note":"",
//        "conds":[
//
//        ]
//        }
//        ],
//        "4030":[
//        {
//        "name":"退货处理中",
//        "note":"正在加速处理中，请耐心等待",
//        "conds":[
//        "type == 3 && goodsReturnType == 1 && arriveStoreStartTime != null"
//        ]
//        },
//        {
//        "name":"退款中",
//        "note":"商家已同意，退款处理中",
//        "conds":[
//
//        ]
//        }
//        ],
//        "4040":[
//        {
//        "name":"退款中",
//        "note":"商家已同意，退款处理中",
//        "conds":[
//
//        ]
//        }
//        ],
//        "4041":[
//        {
//        "name":"未通过审核",
//        "note":"",
//        "conds":[
//
//        ]
//        }
//        ],
//        "4099":[
//        {
//        "name":"退款成功",
//        "note":"退款成功，请注意查收账户",
//        "conds":[
//
//        ]
//        }
//        ],
//        "9000":[
//        {
//        "name":"已取消售后",
//        "note":"",
//        "conds":[
//
//        ]
//        }
//        ]
//        }