package com.yijiago.ecstore.platform.usercenter.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;

import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.sobot.chat.camera.util.DeviceUtil;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.order.aftersales.fragment.OrderRelationAfterSalesListFragment;
import com.yijiago.ecstore.order.aftersales.fragment.RefundDetailFragment;
import com.yijiago.ecstore.order.comment.fragment.CommentFragment;
import com.yijiago.ecstore.order.comment.fragment.PlatformCommentFragment;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.popup.ContactPopup;
import com.yijiago.ecstore.popup.LogisticsTracePopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/8/2 22:23
 * @description : 订单详情
 */
public class NormalOrderDetailFragment extends BaseFragment {

    @BindView(R.id.iv_goback)
    ImageView ivGoback;
    @BindView(R.id.login)
    TextView login;
    @BindView(R.id.ly_title_bar)
    RelativeLayout lyTitleBar;
    @BindView(R.id.tv_order_state)
    TextView tvOrderState;
    @BindView(R.id.tv_address)
    TextView tvAddress;
    @BindView(R.id.tv_user_name)
    TextView tvUserName;
    @BindView(R.id.tv_shop_name)
    TextView tvShopName;
    @BindView(R.id.tv_spze)
    TextView tvSpze;
    @BindView(R.id.tv_promotion)
    TextView tvPromotion;
    @BindView(R.id.ly_promotion_cuxioa)
    LinearLayout lyPromotionCuxioa;
    @BindView(R.id.tv_shop_coupons)
    TextView tvShopCoupons;
    @BindView(R.id.ly_shop_coupons)
    LinearLayout lyShopCoupons;
    @BindView(R.id.tv_refund_no)
    TextView tvRefundNo;
    @BindView(R.id.tv_duct_type1)
    TextView tvDuctType1;
    @BindView(R.id.tv_point_deduction)
    TextView tvPointDeduction;
    @BindView(R.id.ll_duct_layout)
    LinearLayout llDuctLayout;
    @BindView(R.id.tv_pay_type)
    TextView tvPayType;
    @BindView(R.id.tv_ali_pay_amount)
    TextView tvAliPayAmount;
    @BindView(R.id.ly_ali_pay_amount)
    LinearLayout lyAliPayAmount;
    @BindView(R.id.ll_yyhje)
    LinearLayout ll_yyhje;
    @BindView(R.id.tv_yyhje)
    TextView tv_yyhje;
    @BindView(R.id.tv_add_comment)
    TextView tvAddComment;
    @BindView(R.id.ly_consumed_header)
    LinearLayout lyConsumedHeader;
    @BindView(R.id.ll_good_holder)
    LinearLayout llGoodHolder;
    @BindView(R.id.tv_order_code)
    TextView tvOrderCode;
    @BindView(R.id.ly_order_code)
    LinearLayout lyOrderCode;
    @BindView(R.id.tv_order_time)
    TextView tvOrderTime;
    @BindView(R.id.ly_order_time)
    LinearLayout lyOrderTime;
    @BindView(R.id.tv_integral)
    TextView tvIntegral;
    @BindView(R.id.ly_integral)
    LinearLayout lyIntegral;
    @BindView(R.id.tv_invoice)
    TextView tvInvoice;
    @BindView(R.id.ly_invoice)
    LinearLayout lyInvoice;
    @BindView(R.id.tv_remarks)
    TextView tvRemarks;
    @BindView(R.id.ly_remarks)
    LinearLayout lyRemarks;
    @BindView(R.id.cv_refund_info)
    CardView cvRefundInfo;

    private String orderCode;
    private OrderListBean.Data detailInfo;
    private String shopKfId;
    private final List<String> shopPhone = new ArrayList<>();

    public static NormalOrderDetailFragment getInstance(String orderCode) {
        NormalOrderDetailFragment fragment = new NormalOrderDetailFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", orderCode);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        orderCode = getArguments().getString("data");
        getDetailInfo();
    }

    @SuppressLint("CheckResult")
    private void getDetailInfo() {
        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fdpimcsro");
        options.put("orderCode", orderCode);
        options.put("platformId", 3);

        RetrofitClient.getInstance()
                .getNewApiService()
                .getOrderDetails(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    detailInfo = result;
                    bindData(result);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void bindData(OrderListBean.Data result) {
        shopPhone.addAll(result.getTelPhones());
        shopKfId = result.getCsTekGroupId();
        tvOrderState.setText(result.getOrderStatusStr());
        tvAddress.setText(result.getFullGoodReceiverAddress());
        if (null != result.getGoodReceiverMobile()) {
            String phoneNumber = result.getGoodReceiverMobile().replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            tvUserName.setText(result.getGoodReceiverName() + "   " + phoneNumber);
        } else {
            tvUserName.setText(result.getGoodReceiverName());
        }
        tvShopName.setText(result.getStoreName());
        List<OrderListBean.Items> goods = result.getOrders().get(0).getItems();
        int size = goods.size();
        for (int i = 0; i < size; i++) {
            OrderListBean.Items items = goods.get(i);
            View item = LayoutInflater.from(getContext()).inflate(R.layout.layout_group_normal_order_item, llGoodHolder, false);
            ((TextView) item.findViewById(R.id.tv_good_title)).setText(items.getProductCname());
            ImageLoaderUtil.displayRoundImage((ImageView) item.findViewById(R.id.iv_cover), items.getProductPicPath(), ScreenUtil.dp2px(5));


            if (TextUtils.isEmpty(items.getStandard())) {
                ((TextView) item.findViewById(R.id.tv_good_guige)).setVisibility(View.INVISIBLE);
            } else {
                if (!TextUtils.isEmpty(items.getCheckProductAttr())) {
                    ((TextView) item.findViewById(R.id.tv_good_guige)).setText("规格:" + items.getStandard() + "," + items.getCheckProductAttr());
                } else {
                    ((TextView) item.findViewById(R.id.tv_good_guige)).setText("规格:" + items.getStandard());
                }
            }
            ((TextView) item.findViewById(R.id.tv_real_price)).setText(items.getProductPriceFinal() + "");
            ((TextView) item.findViewById(R.id.tv_price)).setText("￥" + items.getProductPriceMarket());
            ((TextView) item.findViewById(R.id.tv_price)).getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
            ((TextView) item.findViewById(R.id.tv_num)).setText("×" + items.getProductItemNum() + "");
            llGoodHolder.addView(item, llGoodHolder.getChildCount() - 1);
        }
        final List<OrderListBean.Orders> ordersBeanList = result.getOrders();
        OrderListBean.Orders ordersBean = ordersBeanList.get(0);
        OrderListBean.Items item = ordersBean.getItems().get(0);
        BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());
        helper.setText(R.id.tv_spze, "￥" + ordersBean.getTotalProductAmount());
        tvPromotion.setText("-￥" + result.getOrderPromotionDiscount());
        if (result.getOrderPromotionDiscount() > 0) {
            ll_yyhje.setVisibility(View.VISIBLE);
            tv_yyhje.setText("￥" + result.getOrderPromotionDiscount());
        }
        tvShopCoupons.setText("-￥" + result.getOrderPaidByCoupon());
        if (result.getOrderPaidByCoupon() <= 0) {
            lyShopCoupons.setVisibility(View.GONE);
        }
        helper.setGone(R.id.ll_duct_layout, !TextUtils.isEmpty(result.getDeductType()));
        if (!TextUtils.isEmpty(result.getDeductType())) {
            helper.setText(R.id.tv_duct_type1, result.getDeductType());
            helper.setText(R.id.tv_point_deduction, "-￥" + result.getDeductAmount());
        }
        helper.setGone(R.id.ly_ali_pay_amount, !TextUtils.isEmpty(result.getPaymentChannelStr()));
        if (!TextUtils.isEmpty(result.getPaymentChannelStr())) {
            helper.setText(R.id.tv_pay_type, result.getPaymentChannelStr());
            helper.setText(R.id.tv_ali_pay_amount, "-￥" + result.getPaymentChannelAmount());
        }
        tvAddComment.setText("￥" + result.getPaymentAmount());
        tvOrderCode.setText(result.getOrderCode());
        tvOrderTime.setText(result.getOrderCreateTimeStr());
        tvIntegral.setText(result.getOrderGivePoints() + "");
        if (result.getOrderGivePoints() <= 0) {
            lyIntegral.setVisibility(View.GONE);
        }
        if (TextUtils.isEmpty(ordersBean.getInvoiceTitleContent())) {
            lyInvoice.setVisibility(View.GONE);
        } else {
            tvInvoice.setText(ordersBean.getInvoiceTitleContent() + "\n" + ordersBean.getTaxpayerIdentificationCode());
        }
        if (TextUtils.isEmpty(ordersBean.getOrderRemarkUser())) {
            lyRemarks.setVisibility(View.GONE);
        } else {
            lyRemarks.setVisibility(View.VISIBLE);
            tvRemarks.setText(ordersBean.getOrderRemarkUser());
        }
        /*helper.setGone(R.id.btn_refund_detail, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_AFTER_SALES_DETAIL))
                .setGone(R.id.btn_logistics_track, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_LOGISTICS));*/

        //按钮
        helper.setGone(R.id.btn_cancel_order, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_CANCEL))
                .setGone(R.id.btn_immediately_payment, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_PAY))
                .setGone(R.id.btn_delete_order, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_DELETE))
                .setGone(R.id.btn_contract_service, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_CONTRACT_SERVICE))
                .setGone(R.id.btn_apply_refund, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_APPLY_REFUND))
                .setGone(R.id.btn_apply_after_sales, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_APPLY_AFTER_SALES))
                .setGone(R.id.btn_refund_detail, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_AFTER_SALES_DETAIL))
                .setGone(R.id.btn_immediately_rate, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_COMMENT))
                .setGone(R.id.btn_add_rate, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_ADDITIONAL_COMMENT))
                .setGone(R.id.btn_delivery_check, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_DELIVERY_QUERY))
                .setGone(R.id.btn_logistics_track, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_LOGISTICS))
                .setGone(R.id.btn_confirm_order, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_CONFIRM));
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_group_normal_order_detail;
    }

    @OnClick({R.id.iv_goback, R.id.btn_refund_detail, R.id.ll_right, R.id.tv_shop_name, R.id.btn_logistics_track, R.id.btn_immediately_rate})
    public void onViewClicked(View veiw) {
        switch (veiw.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.btn_refund_detail:
                // 退款详情
                checkRefundNum(orderCode);
                break;
            case R.id.ll_right:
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
            case R.id.tv_shop_name:
                if (detailInfo != null) {
                    start(GlobalShopFragment.newInstance(String.valueOf(detailInfo.getStoreId())));
                }
                break;
            case R.id.btn_logistics_track:
                //查询物流轨迹
                showLogisticsTrackPopup(detailInfo);
                break;
            case R.id.btn_immediately_rate:
                //订单评论
                int rateType = detailInfo.getProductOperateType().getOperateType();
                // 0：到家商家1：实物类商家2：跨境购商家3：服务类商家4：全平台
                switch (rateType) {
                    case 0:
                        start(CommentFragment.newInstance(orderCode, detailInfo.getStoreId(), detailInfo.getOrders().get(0).getOrderDeliveryMethodId()));
                        break;
                    case 1:
                    case 2:
                    case 3:
                    case 4:
                        start(PlatformCommentFragment.newInstance(orderCode, detailInfo.getStoreId(), rateType));
                        break;
                }
        }
    }

    /**
     * 查询物流
     *
     * @param item
     */
    private void showLogisticsTrackPopup(OrderListBean.Data item) {
        //不知道为啥要有一个orders数组，取第一个吧
        OrderListBean.Orders ordersBean = item.getOrders().get(0);
        String orderCode = ordersBean.getOrderCode();
        String consigneeInformation = item.getGoodReceiverName() + "," + item.getGoodReceiverMobile() + "," + item.getGoodReceiverAddress();
        ArrayList<String> codeList = new ArrayList<>();
        List<OrderListBean.PackageList> packageCodeList = ordersBean.getPackageList();
        for (OrderListBean.PackageList packageList : packageCodeList) {
            codeList.add(packageList.getPackageCode());
        }
        LogisticsTracePopup logisticsTracePopup = new LogisticsTracePopup(getContext(), this, orderCode, codeList, consigneeInformation);
        logisticsTracePopup.showPopupWindow();
    }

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

    /**
     * 退款详情 - 请求 售后列表
     */
    @SuppressLint("CheckResult")
    private void checkRefundNum(String orderNo) {
        Map<String, Object> options = new HashMap<>();
        Map<String, Object> filters = new HashMap<>();
        filters.put("orderCode", orderNo);
        options.put("limit", "99");
        options.put("page", 1);
        options.put("filters", filters);
        options.put("platformId", "3");

        RetrofitClient.getInstance().getNewApiService()
                .soReturnList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.getData().size() == 1) {
                        String returnCode = result.getData().get(0).getReturnCode();
                        start(RefundDetailFragment.newInstance(returnCode));
                    } else if (result.getData().size() > 1) {
                        start(OrderRelationAfterSalesListFragment.newInstance(orderNo));
                    }
                }, throwable -> {
                    hideLoading();
                    showToast(throwable.getMessage());
                });
    }
}
