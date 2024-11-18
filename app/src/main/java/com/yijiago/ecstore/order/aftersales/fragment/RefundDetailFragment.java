package com.yijiago.ecstore.order.aftersales.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.arrivalshop.fragment.ArrivalShopCmsFragment;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.event.OrderEvent;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.order.aftersales.bean.AfterSalesBean;
import com.yijiago.ecstore.order.myorder.bean.ExtFieldBean;
import com.yijiago.ecstore.order.platform.fragment.DoorToPickup;
import com.yijiago.ecstore.order.platform.fragment.HomeVisitDetails;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.popup.AfterSalesLogisticsTracePopup;
import com.yijiago.ecstore.popup.ContactPopup;
import com.yijiago.ecstore.popup.LogisticsFillPopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.TimeUtils;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/8/2 22:25
 * @description : 退款详情
 */
public class RefundDetailFragment extends BaseFragment {

    public static final String EXTRA_RETURN_CODE = "returnCode";
    private final List<String> shopPhone = new ArrayList<>();
    @BindView(R.id.tv_goods_list)
    RecyclerView tv_goods_list;
    @BindView(R.id.tv_shop)
    TextView tv_shop;
    @BindView(R.id.shop_type_points)
    StateButton shop_type_points;
    @BindView(R.id.iv_next_icon)
    ImageView iv_next_icon;
    @BindView(R.id.tv_add_comment)
    TextView tv_add_comment;
    @BindView(R.id.tv_add_comment1)
    TextView tv_add_comment1;
    String returnCode;

    @BindView(R.id.ll_all)
    LinearLayout ll_all;

    RefundDetailItemAdapter refundDetailItemAdapter;
    //详情
    AfterSalesBean.Data detailInfo;
    String logisticsCompany, logisticsCompanyId, courierNumber, url, sendBackStatusStr;
    private String shopKfId;//客服id
    private int operateType;//订单类型
    private long storeId;
    private int longEndTime;//退款审核结束时间
    private int miao;////退款审核结束时间  秒
    private Disposable mDisposable;
    private int orderSource;

    public static RefundDetailFragment newInstance(String returnCode, String courierNumber, String logisticsCompany, String logisticsCompanyId,
                                                   String url, String sendBackStatusStr) {
        RefundDetailFragment fragment = new RefundDetailFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_RETURN_CODE, returnCode);
        fragment.setArguments(bundle);
        fragment.logisticsCompany = logisticsCompany;
        fragment.logisticsCompanyId = logisticsCompanyId;
        fragment.courierNumber = courierNumber;
        fragment.sendBackStatusStr = sendBackStatusStr;
        fragment.url = url;
        return fragment;
    }

    public static RefundDetailFragment newInstance(String returnCode) {
        RefundDetailFragment fragment = new RefundDetailFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_RETURN_CODE, returnCode);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.refund_detail_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

        returnCode = getArguments().getString(EXTRA_RETURN_CODE);

        refundDetailItemAdapter = new RefundDetailItemAdapter(null);
        tv_goods_list.setAdapter(refundDetailItemAdapter);
        refundDetailItemAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            if(orderSource == 6){
                return;
            }
            long mpid = refundDetailItemAdapter.getData().get(i).getMpId();
            start(GoodsDetailFragment.newInstance(String.valueOf(mpid)));
        });

        getGoodList();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onOrderEvent(OrderEvent event) {
        if (event.getType() == OrderEvent.TYPE_UPDATE_DATA) {
            getGoodList();
        }
    }

    /**
     * 退款详情接口
     */
    @SuppressLint("CheckResult")
    private void getGoodList() {
        Map<String, Object> options = new HashMap<>();
        options.put("returnCode", returnCode);
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .returnDetail(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    detailInfo = result;
                    bindData(result);
                    ll_all.setVisibility(View.VISIBLE);
                }, throwable -> {
                    hideLoading();
                    ll_all.setVisibility(View.GONE);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 退款详情数据展示
     *
     * @param result
     */
    private void bindData(AfterSalesBean.Data result) {
        orderSource = result.getOrderSource();
        tv_shop.setText(result.getStoreName());
        if(orderSource == 6){
            shop_type_points.setVisibility(View.VISIBLE);
            shop_type_points.setBackgroundResource(R.mipmap.integrate_label_icon);
        } else {
            shop_type_points.setVisibility(View.GONE);
        }
        iv_next_icon.setVisibility(orderSource != 6 ? View.VISIBLE : View.GONE);

        tv_add_comment.setText("￥" + zHuan(result.getApplyReturnAmount()));

//        if (result.getProductOperateType().getOperateType() == 0) {
//            tv_add_comment1.setText("￥" + zHuan(result.getApplyReturnAmount()));
//        } else {
        if(orderSource == 6){
            double doubleValue = 0;
            try {
                String returnTotalAmount = result.getReturnTotalAmount();
                doubleValue = Double.parseDouble(returnTotalAmount);
                // 使用转换后的double值
            } catch (NumberFormatException e) {
                // 处理转换错误
            }
            tv_add_comment1.setText(result.getReturnTotalPoint() +"积分"+ (doubleValue != 0 ? "+" + zHuan(result.getReturnTotalAmount()) +"元" : ""));
        } else {
            tv_add_comment1.setText("￥" + zHuan(result.getReturnTotalAmount()));
        }
//        }
        operateType = result.getProductOperateType().getOperateType();
        storeId = result.getStoreId();

        Log.v("sdasda", "result==" + result.getStrButton());
        final BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());

        findViewById(R.id.btn_contract_service).setVisibility(
                result.isOperationEnable(AfterSalesBean.Data.OPERATIONS_CONTRACT_SERVICE) ? View.VISIBLE : View.GONE);
        findViewById(R.id.btn_apply_cancel).setVisibility(
                result.isOperationEnable(AfterSalesBean.Data.OPERATIONS_APPLY_AFTER_CANCEL) ? View.VISIBLE : View.GONE);
        findViewById(R.id.btn_logistics_track).setVisibility(
                result.isOperationEnable(AfterSalesBean.Data.OPERATIONS_LOGISTICS) ? View.VISIBLE : View.GONE);
        findViewById(R.id.btn_delivery).setVisibility(
                result.isOperationEnable(AfterSalesBean.Data.OPERATIONS_FILL_LOGISTICS_NUM) ? View.VISIBLE : View.GONE);
        findViewById(R.id.btn_to_complain).setVisibility(
                result.isOperationEnable(AfterSalesBean.Data.OPERATIONS_COMPLAIN) ? View.VISIBLE : View.GONE);
        findViewById(R.id.btn_choose_door_method).setVisibility(
                result.isOperationEnable(AfterSalesBean.Data.OPERATIONS_CHOOSE_DOOR_METHOD) ? View.VISIBLE : View.GONE);
        findViewById(R.id.btn_waiting_for_doorstep).setVisibility(
                result.isOperationEnable(AfterSalesBean.Data.OPERATIONS_WAITING_FOR_DOORSTEP) ? View.VISIBLE : View.GONE);

        //title
        helper.setText(R.id.status_title, result.getReturnStatusStr());

        //根据退款状态，显示不同icon
        if (result.getReturnStatusStr().equals("已驳回")) {
            ((ImageView) helper.getView(R.id.left_icon)).setImageResource(R.mipmap.icon_ybh);
//            helper.setBackgroundRes(R.id.left_icon, R.mipmap.icon_ybh);
        } else if (result.getReturnStatusStr().equals("已申请")) {
            ((ImageView) helper.getView(R.id.left_icon)).setImageResource(R.mipmap.icon_tkxq_ysq);
//            helper.setBackgroundRes(R.id.left_icon, R.mipmap.icon_ysq);
        } else if (result.getReturnStatusStr().equals("已取消")) {
            ((ImageView) helper.getView(R.id.left_icon)).setImageResource(R.mipmap.icon_yqx);
//            helper.setBackgroundRes(R.id.left_icon, R.mipmap.icon_yqx);
        } else {
            ((ImageView) helper.getView(R.id.left_icon)).setImageResource(R.mipmap.icon_orther);
        }

//        helper.getView(R.id.ll_time_remaining).setVisibility(View.VISIBLE);

        TextView time_remaining = helper.getView(R.id.time_remaining);
        TimerWidget mPaymentTimeoutLy = helper.getView(R.id.tw_active_timer);
        mPaymentTimeoutLy.setVisibility(View.GONE);

        //判断退款状态
        if (TextUtils.equals("已申请", result.getReturnStatusStr())) {
            if (!TextUtils.isEmpty(result.getTriggerAfterCountDownSeconds())) {
//                mPaymentTimeoutLy.setVisibility(View.VISIBLE);
                longEndTime = Integer.parseInt(result.getTriggerAfterCountDownSeconds());
                miao = longEndTime;
                time_remaining.setText("超过" + TimeUtils.getDurationInString(miao) + "分钟未处理，售后申请将自动审核");
//                mPaymentTimeoutLy.start(longEndTime - System.currentTimeMillis());
                startCount(time_remaining);
            } else {
//                mPaymentTimeoutLy.stop();
//                mPaymentTimeoutLy.allShowZero();
                time_remaining.setText("申请时间：" + result.getApplyTime());
            }
        } else if (TextUtils.equals("退款成功", result.getReturnStatusStr())) {
            time_remaining.setText("已退款至您的账户，请注意查收");
        } else if (TextUtils.equals("已同意退款", result.getReturnStatusStr())) {
            time_remaining.setText("退货商品请尽快回寄，收到您的退货后，我们会尽快处理");
        } else if (TextUtils.equals("已取消", result.getReturnStatusStr())) {
            time_remaining.setText("取消时间：" + result.getUpdateTime());
        } else if (TextUtils.equals("已驳回", result.getReturnStatusStr())) {
            time_remaining.setText("驳回原因：" + result.getAuditReason());
        } else if (TextUtils.equals("商品已寄回", result.getReturnStatusStr())) {
            time_remaining.setVisibility(View.GONE);
            if (!TextUtils.isEmpty(result.getCreateTime())) {
                long getCreateTime = DateUtil.timestampFromTime(result.getCreateTime(), DateUtil.DateFormatYMdHms);
                long getInterval = result.getAutoCheckMinutes() * 1000 * 60;
                long getCreateTimeStr = getCreateTime + getInterval;
                String getCurrTime = DateUtil.getCurrentTime(DateUtil.DateFormatYMdHms);
                long getCurr = DateUtil.timestampFromTime(getCurrTime, DateUtil.DateFormatYMdHms);
                longEndTime = (int) (getCreateTimeStr - getCurr);
                ((ImageView) helper.getView(R.id.left_icon)).setImageResource(R.mipmap.icon_orther);

                longEndTime=longEndTime/1000;
                if (longEndTime > 0) {
                    miao = longEndTime;
                    time_remaining.setText(TimeUtils.getDurationInString(miao) + "后系统将自动确认收货，并将退款退至您的账户中");
//                mPaymentTimeoutLy.start(longEndTime - System.currentTimeMillis());
                    startRecyceCount(time_remaining);
                } else {
                    time_remaining.setText("已确认收货");
                }
            }

        } else if (TextUtils.equals("已同意退货", result.getReturnStatusStr())) {
            time_remaining.setText("退货商品请尽快寄回，收到您的退货后，我们会尽快处理");
        }

        helper.setText(R.id.tv_packing_fee, "￥" +

                zHuan(result.getPackagingFee()));
        if (result.getFreight() != null) {
            helper.setText(R.id.tv_psf, "￥" + zHuan(result.getFreight()));
        } else {
            helper.setText(R.id.tv_psf, "￥0.00");
        }

        helper.setGone(R.id.ll_bzf, result.getPackagingFee() != 0);

        //信息
        helper.setText(R.id.tv_refund_cause, result.getReturnReasonIdStr())
                .

                        setText(R.id.tv_refund_desc, result.getReturnRemark())
                .

                        setText(R.id.tv_refund_no, result.getReturnCode())
                .

                        setText(R.id.tv_apple_time, result.getApplyTime());

        helper.setGone(R.id.ll_desc, !TextUtils.isEmpty(result.getReturnRemark()));
        helper.setGone(R.id.ll_cause, !TextUtils.isEmpty(result.getReturnReasonIdStr()));

        shopPhone.addAll(result.getTelPhones());

        shopKfId = result.getCsTekGroupId();

        List<AfterSalesBean.ReturnProduct> returnProductList = result.getReturnProduct();
        refundDetailItemAdapter.setNewData(returnProductList);

//        helper.setGone(R.id.ll_gwk, !TextUtils.isEmpty(result.getDeductTypeStr()));
//        helper.setText(R.id.tv_gouwuka_amount, "￥" + result.getDeductAmount());
//        helper.setText(R.id.tv_thgwk, "退回" + result.getDeductTypeStr());
//
//        helper.setGone(R.id.ll_wxzf, !TextUtils.isEmpty(result.getPaymentChannelStr()));
//        helper.setText(R.id.tv_winxin_amount, "￥" + zHuan(result.getReturnTotalAmount()));
//        helper.setText(R.id.tv_thwx, "退回" + result.getPaymentChannelStr());

        //3236
        if (result.getDeductTypeStr() != null && !result.getDeductTypeStr().

                isEmpty()) {
            if (result.getDeductTypeStr().contains("退回")) {
                helper.setText(R.id.tv_thgwk, result.getDeductTypeStr());
            } else {
                helper.setText(R.id.tv_thgwk, "退回" + result.getDeductTypeStr());
            }
            helper.setText(R.id.tv_gouwuka_amount, "￥" + zHuan(result.getDeductAmount()));
            helper.setGone(R.id.ll_gwk, (!TextUtils.isEmpty(result.getDeductTypeStr()) && result.getDeductAmount() != 0));
        } else {
            if(result.getReturnTotalPoint() != 0){
                helper.setGone(R.id.ll_gwk, true);
                helper.setText(R.id.tv_thgwk, "退回积分");
                helper.setText(R.id.tv_gouwuka_amount, result.getReturnTotalPoint()+"");
            } else {
                helper.setGone(R.id.ll_gwk, (!TextUtils.isEmpty(result.getDeductTypeStr()) && result.getDeductAmount() != 0));
            }
        }

        //3236
        if (result.getPaymentChannelStr() != null && !result.getPaymentChannelStr().

                isEmpty()) {
            if (result.getPaymentChannelStr().contains("退回")) {
                helper.setText(R.id.tv_thwx, result.getPaymentChannelStr());
            } else {
                helper.setText(R.id.tv_thwx, "退回" + result.getPaymentChannelStr());
            }
            helper.setText(R.id.tv_winxin_amount, "￥" + zHuan(result.getActualReturnTotalAmount()));
            helper.setGone(R.id.ll_wxzf, (!TextUtils.isEmpty(result.getPaymentChannelStr()) && result.getActualReturnTotalAmount() != 0));
        } else {
            helper.setGone(R.id.ll_wxzf, (!TextUtils.isEmpty(result.getPaymentChannelStr()) && result.getActualReturnTotalAmount() != 0));
        }

//        helper.setGone(R.id.cv_refund_type, result.getProductOperateType().getOperateType() == 1);//bug  2996  要求隐藏
        helper.setGone(R.id.cv_refund_type, false);
        helper.setText(R.id.tv_thfs_text, result.getTypeStr());

        helper.setText(R.id.tv_spzer, "￥" +

                zHuan(result.getApplyReturnAmount()));

        //是否隐藏退款明细
        if (result.getProductOperateType().

                getOperateType() == 3 || result.getProductOperateType().

                getOperateType() == 0) {

            if (result.getProductOperateType().getOperateType() == 3) {
                helper.setGone(R.id.cv_packing_fee, false);
            } else {
                helper.setGone(R.id.cv_packing_fee, true);
                helper.setGone(R.id.ll_spzer, false);
                helper.setGone(R.id.ll_tkmx, false);
            }

        } else {
            helper.setGone(R.id.cv_packing_fee, true);
        }


//        helper.setText(R.id.tv_zonger, "退款总额");//bug  2296  要求改变
        helper.setText(R.id.tv_zonger, "商品总额");


        //bug  2296
        if (result.getProductOperateType().

                getOperateType() == 1 ||
                result.getProductOperateType().

                        getOperateType() == 2 ||
                result.getProductOperateType().

                        getOperateType() == 4) {
            helper.setText(R.id.tv_psf_tips, "运费");
        } else {
            helper.setText(R.id.tv_psf_tips, "配送费");
        }


    }

    /**
     * 设置倒计时，用于售后审核
     *
     * @param time_remaining 要显示的tv控件
     */
    private void startRecyceCount(TextView time_remaining) {
        //5秒后之后，发送，每隔1秒发送一次
        mDisposable = Observable.interval(0, 1, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(aLong -> {

                    if (miao < 1) {
                        time_remaining.setText("已收货");
//                         mDisposable.dispose();
                        miao = 0;
                        new Handler().postDelayed(() -> getGoodList(), 2000);

                    } else {
                        miao--;
                        time_remaining.setText(TimeUtils.getDurationInString(miao) + "后系统将自动确认收货，并将退款退至您的账户中");
                    }

                });

    }

    private void startCount(TextView time_remaining) {
        //5秒后之后，发送，每隔1秒发送一次
        mDisposable = Observable.interval(0, 1, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(aLong -> {

                    if (miao < 1) {
                        time_remaining.setText("售后申请正在审核");
//                         mDisposable.dispose();
                        new Handler().postDelayed(() -> getGoodList(), 2000);

                    } else {
                        miao--;
                        time_remaining.setText("超过" + TimeUtils.getDurationInString(miao) + "未处理，售后申请将自动审核");
                    }

                });

    }

    /**
     * 取消退款
     *
     * @param item
     */
    @SuppressLint("CheckResult")
    private void showCancelPrompt(AfterSalesBean.Data item) {
        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("确定要取消申请吗？");
        promptPopup.withConfirmClick(v -> {

            showLoading();

            RetrofitClient.getInstance()
                    .getNewApiService()
                    .cancelReturn(item.getId(), "0")
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        hideLoading();
                        if (result.isSuccessful()) {
                            //取消成功，刷新
                            if (mDisposable != null) {
                                mDisposable.dispose();
                            }
                            getGoodList();

                        }
                    }, throwable -> {
                        hideLoading();

                        showToast(throwable.getMessage());
                    });
        }, true);
        promptPopup.showPopupWindow();
    }


    /**
     * 拨打电话
     *
     * @param tel
     */
    private void doContractService(String tel) {
        if (TextUtils.isEmpty(tel)) {
            showToast("未发现商家联系方式");
            return;
        }

        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打 " + tel);
        promptPopup.setConfirmText("拨打");
        promptPopup.withConfirmClick(v -> {
            final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                    .with(getView(), "权限被拒绝，请授权后使用")
                    .withOpenSettingsButton(R.string.str_opening)
                    .build();

            Dexter.withActivity(getActivity())
                    .withPermission(Manifest.permission.CALL_PHONE)
                    .withListener(new CompositePermissionListener(new BasePermissionListener() {
                        @Override
                        public void onPermissionGranted(PermissionGrantedResponse response) {
                            super.onPermissionGranted(response);

                            AppUtil.makeSafePhoneCall(getContext(), tel);
                        }
                    }, snackbarOnDeniedPermissionListener))
                    .check();
        }, true);
        promptPopup.showPopupWindow();
    }

    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("0.00");
        return df.format(f);

    }

    public String zHuan(String f) {
        DecimalFormat format = new DecimalFormat("0.00");
        String a = format.format(new BigDecimal(f));
        return a;
    }

    @OnClick({R.id.ll_right, R.id.tv_shop, R.id.iv_goback, R.id.btn_logistics_track, R.id.btn_apply_cancel, R.id.btn_contract_service, R.id.btn_delivery
            , R.id.btn_to_complain, R.id.btn_choose_door_method, R.id.btn_waiting_for_doorstep})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.btn_logistics_track:
                //查询物流诡计
                String consigneeMobile = detailInfo.getConsigneeMobile();
                AfterSalesLogisticsTracePopup afterSalesLogisticsTracePopup = new AfterSalesLogisticsTracePopup(getContext(), this, courierNumber,
                        logisticsCompany, logisticsCompanyId, url, sendBackStatusStr, "", consigneeMobile);
                afterSalesLogisticsTracePopup.showPopupWindow();
                break;
            case R.id.btn_apply_cancel:
                //取消退款
                showCancelPrompt(detailInfo);
                break;
            case R.id.btn_contract_service:
            case R.id.btn_to_complain:
            case R.id.ll_right:
                //联系商家
                if (TextUtils.isEmpty(shopKfId) && shopPhone.size() == 1) {
                    doContractService(shopPhone.get(0));
                    break;
                }

                if (!TextUtils.isEmpty(shopKfId)) {
                    ContactPopup contactPopup = new ContactPopup(getContext(), this, shopKfId, shopPhone);
                    contactPopup.showPopupWindow();
                    break;
                }

                if (shopPhone.size() > 1) {
                    ContactPopup contactPopup = new ContactPopup(getContext(), this, shopKfId, shopPhone);
                    contactPopup.showPopupWindow();
                    break;
                }
                break;
            case R.id.btn_delivery:
                //填写物流信息
                Intent intent = new Intent(this.getActivity(), LogisticsFillPopup.class);
                intent.putExtra("merchantId", detailInfo.getMerchantId());
                intent.putExtra("returnCode", detailInfo.getReturnCode());
                startActivity(intent);
                break;
            case R.id.btn_choose_door_method:
                //选择退货方式
                start(DoorToPickup.newInstance(detailInfo.getOrderCode(), detailInfo.getMerchantId()+"", detailInfo.getReturnCode()));
                break;
            case R.id.btn_waiting_for_doorstep:
                //等待上门取件
                start(HomeVisitDetails.newInstance(detailInfo.getReturnProduct().get(0).getReturnId()));
                break;
            case R.id.tv_shop:
                //店铺详情
                if(orderSource == 6){
                    return;
                }
                goToShopDetail(operateType, detailInfo);
                break;
        }
    }

    /**
     * 跳转店铺详情
     */
    private void goToShopDetail(int operateType, AfterSalesBean.Data detailInfo) {
        long storeId = detailInfo.getStoreId();
        boolean isInStore = detailInfo.getInStoreFlag() == 1;
        switch (operateType) {
            case 0: // 到家商家
                if (isInStore) {
                    start(ArrivalShopCmsFragment.getInstance(detailInfo.getMerchantId(), storeId));
                } else {
                    start(HomeShopDetailsFragment.getInstance(String.valueOf(storeId)));
                }
                break;
            case 3: // 服务类商家
                start(NewServiceShopDetailFragment.getInstance(String.valueOf(storeId)));
                break;
            case 1: // 实物类商家
            case 2: // 跨境购商家
            case 4: // 全平台
                start(GlobalShopFragment.newInstance(String.valueOf(storeId)));
                break;
            case 5: // 联盛团
                start(new GroupFragment());
                break;
        }
    }

    /**
     * 退款详情中商品列表Adapter
     */
    class RefundDetailItemAdapter extends BaseQuickAdapter<AfterSalesBean.ReturnProduct, BaseViewHolderExt> {

        List<ExtFieldBean> tipsList = new ArrayList<>();

        public RefundDetailItemAdapter(@Nullable List<AfterSalesBean.ReturnProduct> data) {
            super(R.layout.platform_order_detail_goods_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, AfterSalesBean.ReturnProduct item) {
            helper.loadImage(R.id.iv_picture, getContext(), item.getProductPicPath(), 20)
                    .setText(R.id.tv_title, item.getProductCname())
                    .setText(R.id.tv_price, "￥" + zHuan(item.getProductPriceSale()))
                    .setText(R.id.tv_count, "x" + item.getReturnProductItemNum())
                    .setText(R.id.tv_sale_price, "￥" + item.getApplyReturnAmount());

            if (!TextUtils.isEmpty(item.getAttributes())) {
                helper.setText(R.id.tv_standards_desc, item.getAttributes() + "," + item.getCheckProductAttr());
            } else {
                helper.setText(R.id.tv_standards_desc, item.getAttributes());
            }


            RecyclerView rv_consume_promise_list = helper.getView(R.id.rv_consume_promise_list);

//            if (!TextUtils.isEmpty(item.getExtField2())) {

//                tips = item.getExtField2().replace("[", "");
//                tips = tips.replace("]", "");


            try {
                tipsList = new Gson().fromJson(item.getExtField2(), new TypeToken<List<ExtFieldBean>>() {
                }.getType());
            } catch (Exception e) {
                tipsList = new ArrayList<>();

            }

//                String[] tipsArr = tips.split(",");

//                tipsList.addAll(Arrays.asList(tipsArr));
//                rv_consume_promise_list.setVisibility(View.VISIBLE);
//
//            } else {
//                rv_consume_promise_list.setVisibility(View.GONE);
//            }


            rv_consume_promise_list.setAdapter(new TipsItemAdapter(tipsList));

            //判断订单类型，从而是否隐藏商品规格，显示商品承诺
            if (detailInfo.getProductOperateType().getOperateType() != 3) {
                rv_consume_promise_list.setVisibility(View.INVISIBLE);
                helper.setGone(R.id.tv_standards_desc, true);
            } else {
                rv_consume_promise_list.setVisibility(View.VISIBLE);
                helper.setGone(R.id.tv_standards_desc, false);
            }

            if(orderSource == 6){
                helper.setGone(R.id.tv_count, false);
                helper.setText(R.id.tv_price, String.format("数量：%d", item.getReturnProductItemNum()));
                helper.setText(R.id.tv_sale_price, PriceUtils.zHuan2(item.getProductPricePoint())+"积分"+ (item.getApplyReturnAmount() != 0 ? "+" + item.getApplyReturnAmount() +"元" : ""));
            }
        }
    }

    /**
     * 商品承诺adapter
     */
    class TipsItemAdapter extends BaseQuickAdapter<ExtFieldBean, BaseViewHolderExt> {
        public TipsItemAdapter(@Nullable List<ExtFieldBean> data) {
            super(R.layout.service_order_detail_goods_promise_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ExtFieldBean item) {
            helper.setText(R.id.tv_promise_desc, item.title);
            helper.loadImage(R.id.iv_promise_logo, getContext(), item.url);
        }
    }

}
