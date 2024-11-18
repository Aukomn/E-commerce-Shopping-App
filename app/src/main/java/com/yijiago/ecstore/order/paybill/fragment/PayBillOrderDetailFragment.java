package com.yijiago.ecstore.order.paybill.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.SpannableString;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.azhon.appupdate.utils.LogUtil;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.sobot.chat.utils.LogUtils;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.event.OrderEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.order.aftersales.bean.AfterSalesBean;
import com.yijiago.ecstore.order.aftersales.fragment.ApplyAfterSaleFragment;
import com.yijiago.ecstore.order.aftersales.fragment.ApplyRefundFragment;
import com.yijiago.ecstore.order.aftersales.fragment.OrderRelationAfterSalesListFragment;
import com.yijiago.ecstore.order.aftersales.fragment.RefundDetailFragment;
import com.yijiago.ecstore.order.comment.fragment.CommentFragment;
import com.yijiago.ecstore.order.comment.fragment.PlatformCommentFragment;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.pay.bean.PaymentResultPopBean;
import com.yijiago.ecstore.popup.ContactPopup;
import com.yijiago.ecstore.popup.PaymentPopup;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.popup.PromptReceiveRedEnvelopePopup;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.GetBitmapUtil;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.ShareWXHelper;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import org.greenrobot.eventbus.EventBus;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import razerdp.widget.QuickPopup;
import timber.log.Timber;

/**
 * 买单类订单详情
 */
public class PayBillOrderDetailFragment extends BaseFragment {

    public static final String EXTRA_ORDER_CODE = "orderCode";
    private final List<String> shopPhone = new ArrayList<>();
    String orderCode;
    //详情
    OrderListBean.Data detailInfo;
    @BindView(R.id.ll_all)
    LinearLayout ll_all;
    @BindView(R.id.tv_order_code_copy)
    ImageView tv_order_code_copy;
    @BindView(R.id.tv_order_code)
    TextView tv_order_code;
    @BindView(R.id.tv_add_comment_new)
    TextView tv_add_comment_new;
    @BindView(R.id.ly_contact_merchant)
    LinearLayout lyContactMerchant;
    @BindView(R.id.contact_merchant_line)
    TextView contactMerchantLine;

    @BindView(R.id.order_detail_red_package_fragment)
    FrameLayout orderDetailRedPackageFragment;

    private String shopKfId;//客服id
    private long storeId;//店铺id

    private PaymentResultPopBean paymentResultPopBean;
    Bitmap mSharedBitmap = null;

    public static PayBillOrderDetailFragment newInstance(String orderCode) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);

        PayBillOrderDetailFragment fragment = new PayBillOrderDetailFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    @OnClick({R.id.ll_right, R.id.tv_shop, R.id.iv_goback, R.id.btn_cancel_order, R.id.btn_immediately_payment, R.id.btn_delete_order, R.id.btn_contract_service
            , R.id.btn_apply_refund, R.id.btn_apply_after_sales, R.id.btn_refund_detail, R.id.btn_immediately_rate, R.id.btn_add_rate,
            R.id.btn_delivery_check, R.id.btn_logistics_track, R.id.btn_confirm_order, R.id.tv_order_code_copy, R.id.order_detail_red_package_fragment, R.id.order_detail_red_package_close
            , R.id.order_detail_phone_linear, R.id.order_detail_wecht_linear})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.btn_delete_order:
                //删除订单
                doDeleteOrder(detailInfo.getOrderCode());
                break;
            case R.id.btn_cancel_order:
                //取消订单
                cancelOrder(orderCode, true);
                break;
            case R.id.btn_confirm_order:
                // 确认收货
                doConfirmOrder(detailInfo.getOrderCode());
                break;
            case R.id.btn_contract_service:
            case R.id.ll_right:
            case R.id.order_detail_phone_linear: //拨打商家电话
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
            case R.id.order_detail_wecht_linear:  //添加客服微信
                Bitmap bitmap = Rfile2Bitmap();
                showPlaybillPopup(bitmap);
                break;
            case R.id.btn_apply_refund:
                //申请退款
                start(ApplyRefundFragment.newInstance(detailInfo.getOrderCode()));
                break;
            case R.id.btn_refund_detail:
                //调用接口，查询是否进入退款详情
                checkRefundNum(orderCode);
                break;
            case R.id.btn_apply_after_sales:
                //申请售后
                if (detailInfo.getOrderType() == 104) {
                    start(ApplyAfterSaleFragment.newInstance(detailInfo.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_RETURN));
                } else {
                    if (detailInfo.getProductOperateType().getOperateType() != 0) {
                        if (detailInfo.getOrderSource() == 17 && detailInfo.getOrderDeliveryMethodId() == 24) {
                            start(ApplyAfterSaleFragment.newInstance(detailInfo.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_HOME));
                        } else {
                            showApplyAfterSalesPopup(detailInfo.getOrderCode());
                        }
                    } else {
                        start(ApplyAfterSaleFragment.newInstance(detailInfo.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_HOME));
                    }
                }

                break;
            case R.id.btn_immediately_rate:

                int rateType = detailInfo.getProductOperateType().getOperateType();
                // 0：到家商家1：实物类商家2：跨境购商家3：服务类商家4：全平台
                switch (rateType) {
                    case 0:
                        ((SupportFragment) getParentFragment()).start(CommentFragment.newInstance(orderCode, storeId, detailInfo.getOrders().get(0).getOrderDeliveryMethodId()));
                        break;
                    case 1:
                    case 2:
                    case 3:
                    case 4:
                        ((SupportFragment) getParentFragment()).start(PlatformCommentFragment.newInstance(orderCode, storeId, rateType));
                        break;
                }
//                startRatePage(detailInfo.getOrderCode());
                break;
            case R.id.btn_add_rate:
                break;
            case R.id.btn_immediately_payment:


                // 0：到家商家1：实物类商家2：跨境购商家3：服务类商家4：全平台
                int operateType = detailInfo.getProductOperateType().getOperateType();
                //判断是否是全球购，全球购传false支付方式只有微信和支付宝
                if (operateType == 2) {
                    showPaymentPopup(detailInfo.getOrderCode(), detailInfo.getNeedPaymentAmount(), true);
                } else {
                    showPaymentPopup(detailInfo.getOrderCode(), detailInfo.getNeedPaymentAmount(), false);
                }
//
//                //支付
//                showPaymentPopup(detailInfo.getOrderCode(), detailInfo.getNeedPaymentAmount());
                break;
            case R.id.btn_delivery_check:
//
                break;
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_shop:
                //进入店铺详情
                start(NewServiceShopDetailFragment.getInstance(String.valueOf(storeId)));
                break;

            case R.id.tv_order_code_copy:
                //点击复制订单号
//                copyUrl(tv_order_code.getText().toString());
                break;
            case R.id.order_detail_red_package_fragment:
                PromptReceiveRedEnvelopePopup promptReceiveRedEnvelopePopup = new PromptReceiveRedEnvelopePopup(getContext());
                promptReceiveRedEnvelopePopup.showPopupWindow();
                Glide.with(getContext()).load(paymentResultPopBean.getData().getSharePicUrl2()).into(promptReceiveRedEnvelopePopup.tvContentShare);
                promptReceiveRedEnvelopePopup.setGoodsOnClickListener(new PromptReceiveRedEnvelopePopup.GoodsOnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (v.getId() == R.id.tv_content_share) {
                            showPopShare(orderCode, paymentResultPopBean.getData().getSharePicUrl1(), promptReceiveRedEnvelopePopup);
                        } else if (v.getId() == R.id.tv_content_close) {
                            promptReceiveRedEnvelopePopup.dismiss();
                        }
                    }
                });
                break;

            case R.id.order_detail_red_package_close:
                if (orderDetailRedPackageFragment.getVisibility() != View.GONE) {
                    orderDetailRedPackageFragment.setVisibility(View.GONE);
                }


        }
    }

    public Bitmap Rfile2Bitmap() {
        //修改R.drawable.pic为你自己的文件即可
        return BitmapFactory.decodeResource(getResources(), R.mipmap.order_detail_customer_home);//此处实现文件类型的转换
    }

    //分享图片/分享店铺（需要自己设置对应的图片内容）
    public void showPlaybillPopup(Bitmap bitmap) {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_share_order_customer_service)
                .config(new QuickPopupConfig()
                        .withClick(R.id.ly_wechat_friend, v -> {

                            if (bitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneSession, bitmap);
                            }
                        }, true)
                        .withClick(R.id.ly_wechat_moments, v -> {
                            if (bitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, bitmap);
                            }

                        }, true)
                        .withClick(R.id.ll_customer_service_bg, null, true)
                        .withDismissAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(false))
                        .withShowAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(true))
                        .dismissOnOutSideTouch(true)
                )
                .show();


        //设置海报图片内容
        ImageView billPic = quickPopup.findViewById(R.id.iv_playbill_image);
        if (bitmap != null) {
            billPic.setImageBitmap(bitmap);
        }
        //赋值海报bitmap
        //playbillBitmap = “xxx”;

        // 保存图片
        quickPopup.findViewById(R.id.ly_save_playbill).setOnClickListener(v -> {

            final View playbillLy = quickPopup.findViewById(R.id.iv_playbill_image);

            playbillLy.setDrawingCacheEnabled(true);
            playbillLy.buildDrawingCache();

            Bitmap getBitmap = Bitmap.createBitmap(playbillLy.getDrawingCache());
            playbillLy.setDrawingCacheEnabled(false);

            GetBitmapUtil.saveImageToGallery(getBitmap);

            ToastUtil.alert(getContext(), "保存到相册成功");

            quickPopup.dismiss();
        });
    }


//    //复制订单号
//    private void copyUrl(String url) {
//        if (TextUtils.isEmpty(url)) {
//            return;
//        }
//        if (Build.VERSION.SDK_INT >= 11) {
//            LogUtils.i("API是大于11");
//            android.content.ClipboardManager cmb = (android.content.ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
//            ClipData mClipData = ClipData.newPlainText("Label", url);
//            cmb.setPrimaryClip(mClipData);
//            cmb.getText();
//        } else {
//            LogUtils.i("API是小于11");
//            android.text.ClipboardManager cmb = (android.text.ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
//            cmb.setText(url);
//            cmb.getText();
//        }
//
//
//        ToastUtil.alertCenter(getContext(), "已复制到剪切板");
//    }


    /**
     * 支付订单
     *
     * @param orderCode         订单code
     * @param needPaymentAmount 支付金额
     */
    private void showPaymentPopup(String orderCode, double needPaymentAmount, boolean isRecharge) {
        PaymentPopup mPaymentPopup = new PaymentPopup(getContext(), isRecharge, this);
        mPaymentPopup.setOnPaymentListener(() -> {
            //付款成功，刷新列表
            getDetailInfo();
        });
        mPaymentPopup.setOrderNoWithPaymentAmount(orderCode, needPaymentAmount);
        mPaymentPopup.showPopupWindow();
    }


    @Override
    protected int getLayoutId() {
        return R.layout.pay_bill_order_detail_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f7f7)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        orderCode = getArguments().getString(EXTRA_ORDER_CODE);

        getDetailInfo();
        getShowPopup();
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

    /**
     * 订单详情接口
     */
    private void getDetailInfo() {
        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fdpimcsr");
        options.put("orderCode", orderCode);
        options.put("platformId", 3);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getOrderDetails(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    detailInfo = result;
                    lyContactMerchant.setVisibility(View.VISIBLE);
                    contactMerchantLine.setVisibility(View.VISIBLE);
                    bindData(result);
                    ll_all.setVisibility(View.VISIBLE);
                }, throwable -> {
                    hideLoading();
                    ll_all.setVisibility(View.GONE);
                    ToastUtil.alert(getContext(), "系统异常！");
                    Timber.e(throwable, throwable.getMessage());
                });

    }


    /**
     * 绑定订单详情接口数据
     *
     * @param result 订单详情model
     */
    private void bindData(OrderListBean.Data result) {

        final BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());
        final List<OrderListBean.Orders> ordersBeanList = result.getOrders();
        OrderListBean.Orders ordersBean = ordersBeanList.get(0);
        OrderListBean.Items item = ordersBean.getItems().get(0);


        storeId = result.getStoreId();
        if (result.getOrderStatus() == 1010) {

            TimerWidget mPaymentTimeoutLy = helper.getView(R.id.tw_active_timer);

            String endTime = result.getCountDownEndTimeStr();
            if (!TextUtils.isEmpty(endTime)) {
                long longEndTime = DateUtil.timestampFromTime(endTime, DateUtil.DateFormatYMdHms);
                mPaymentTimeoutLy.start(longEndTime - System.currentTimeMillis());

                mPaymentTimeoutLy.setOnCountdownEndListener(cv -> new Handler().postDelayed(() -> {
                    cancelOrder(detailInfo.getOrderCode(), false);
                }, 2000));
            } else {
                mPaymentTimeoutLy.stop();
                mPaymentTimeoutLy.allShowZero();
            }


            helper.setGone(R.id.tw_active_timer, true);
        } else {
            helper.setGone(R.id.tw_active_timer, false);
        }

        SpannableString span = StringUtil.changTVsize(String.format("%.2f", result.getProductAmount()) + "", 0.5f);

        SpannableString span1;
        //title
        helper.setText(R.id.title_status, result.getOrderStatusStr());
        helper.setGone(R.id.ll_time_remaining, false);
        helper.setGone(R.id.ll_amoun_to_be_paid, result.getOrderStatusStr().contains("待付款"));
        if (result.getOrderStatusStr().contains("待付款")) {
            helper.setText(R.id.title_status, "等待支付");
            span1 = StringUtil.changTVsize("￥" + result.getNeedPaymentAmount(), 0.7f);
            helper.setText(R.id.tv_tips_sfje, "剩余应付金额:");
            helper.setText(R.id.tv_sfje_tips_new, "待付金额");
            helper.setGone(R.id.ll_time_remaining, true);
        } else if (result.getOrderStatusStr().contains("已取消")) {

            if (result.getOrderPaymentStatus() == 0) {
                span1 = StringUtil.changTVsize("￥" + result.getNeedPaymentAmount(), 0.7f);
                helper.setText(R.id.tv_tips_sfje, "剩余应付金额:");
            } else {
                span1 = StringUtil.changTVsize("￥" + result.getPaymentAmount(), 0.7f);
                helper.setText(R.id.tv_tips_sfje, "实付金额:");
            }
            helper.setGone(R.id.ll_time_remaining, true);
            helper.setText(R.id.time_remaining, "取消时间：" + result.getOrderCancelDateStr());
        } else {
            if (result.getOrderStatusStr().contains("用户已签收")) {
                helper.setGone(R.id.ll_time_remaining, true);
                helper.setText(R.id.time_remaining, "签收时间：" + result.getReceiveTimeStr());
            } else if (result.getOrderStatusStr().contains("已完成")) {
                helper.setGone(R.id.ll_time_remaining, true);
                helper.setText(R.id.time_remaining, "完成时间：" + result.getOrderCompleteDateStr());
            }
            span1 = StringUtil.changTVsize("￥" + result.getPaymentAmount(), 0.7f);
            helper.setText(R.id.tv_tips_sfje, "实付金额:");
        }

        //header
        helper.setText(R.id.tv_shop, detailInfo.getStoreName())
                .setText(R.id.tv_add_comment1, span);

        helper.setText(R.id.tv_add_comment, span1);
        tv_add_comment_new.setText(span1);


        //发票
        helper.setGone(R.id.ly_invoice, !TextUtils.isEmpty(ordersBean.getInvoiceTitleContent()));
        helper.setText(R.id.tv_invoice, ordersBean.getInvoiceTitleContent() + "\n" + ordersBean.getTaxpayerIdentificationCode());

        //备注
        helper.setGone(R.id.ly_remarks, false);
        helper.setText(R.id.tv_remarks, ordersBean.getOrderRemarkUser());

        //积分
        helper.setGone(R.id.ly_integral, result.getOrderGivePoints() > 0);
        helper.setText(R.id.tv_integral, result.getOrderGivePoints() + "");

        //订单号
        helper.setText(R.id.tv_order_code, result.getOrderCode());

        //下单时间
        helper.setText(R.id.tv_order_time, result.getOrderCreateTimeStr());

        //促销优惠
        helper.setText(R.id.tv_promotion, "-￥" + result.getOrderPromotionDiscount());

        //支付方式
        helper.setText(R.id.tv_pay_type, result.getPaymentChannelStr());

        helper.setGone(R.id.ll_duct_layout, !TextUtils.isEmpty(result.getDeductType()));
        if (!TextUtils.isEmpty(result.getDeductType())) {
            helper.setText(R.id.tv_duct_type1, result.getDeductType());
            helper.setText(R.id.tv_point_deduction, "￥" + result.getDeductAmount());
        }

        helper.setGone(R.id.ly_ali_pay_amount, !TextUtils.isEmpty(result.getPaymentChannelStr()));
        if (!TextUtils.isEmpty(result.getPaymentChannelStr())) {
            helper.setText(R.id.tv_pay_type, result.getPaymentChannelStr());
            helper.setText(R.id.tv_ali_pay_amount, "￥" + result.getPaymentChannelAmount());
        }

        //联系商家电话
        shopPhone.addAll(result.getTelPhones());

        //客服id
        shopKfId = result.getCsTekGroupId();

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

        helper.setGone(R.id.all_state_button, ordersBean.getExtField1() != null);


        //---------------------
        if (result.getOrderPaidByCoupon() != 0) {
            helper.setText(R.id.tv_shop_coupons, "-￥" + result.getOrderPaidByCoupon());
            helper.setGone(R.id.ly_shop_coupons, true);
        } else {
            helper.setGone(R.id.ly_shop_coupons, false);

        }
        helper.setGone(R.id.ll_spze_1, false);

        helper.setGone(R.id.ly_promotion_cuxioa, result.getOrderPromotionDiscount() != 0);
        helper.setText(R.id.tv_spze, "￥" + ordersBean.getTotalProductAmount());


        helper.setGone(R.id.ll_yyhje, (result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon()) != 0);
        helper.setText(R.id.tv_yyhje, "￥" + zHuan(String.valueOf(result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon())));

    }


    /**
     * 订单详情接口调用
     */
    @SuppressLint("CheckResult")
    private void getShowPopup() {
        Map<String, Object> options = new HashMap<>();
        options.put("activityCode", "202204141654210021");
        options.put("orderCode", orderCode);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getShowPopup(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    paymentResultPopBean = result;
                    hideLoading();
                    if ("0".equals(paymentResultPopBean.getCode()) & "true".equals(paymentResultPopBean.getData().getShowFlag())) {
                        orderDetailRedPackageFragment.setVisibility(View.VISIBLE);
                    } else {
                        orderDetailRedPackageFragment.setVisibility(View.GONE);
                    }
                }, throwable -> {
//                    orderDetailRedPackageFragment.setVisibility(View.GONE);
                    hideLoading();
                    Log.e("pay","系统异常");
//                    ToastUtil.alert(getContext(), "系统异常！");
                    Timber.e(throwable, throwable.getMessage());
                });

    }


    /* 分享弹窗
     */
    private void showPopShare(String getOrderCode, String sharedImageURL, PromptReceiveRedEnvelopePopup promptReceiveRedEnvelopePopup) {
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (userinfo == null) {
            return;
        }
        String title = userinfo.getNickname() + "给你发红包啦，快来领取吧！ 比比谁最大~";
        String mSharedContent = "领红包啦";

        Glide.with(getContext()).asBitmap().load(sharedImageURL).into(new SimpleTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                mSharedBitmap = resource;
                ShareWXHelper.getInstance().shareMimiProgramShopAndRedBackageActive(getContext(), mSharedBitmap, title, mSharedContent, sharedImageURL, getOrderCode);
            }
        });
    }


    public String zHuan(String f) {
        DecimalFormat format = new DecimalFormat("0.00");
        String a = format.format(new BigDecimal(f));
        return a;
    }

    /**
     * 申请售后
     *
     * @param orderCode 订单code
     */
    private void showApplyAfterSalesPopup(String orderCode) {
        QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_after_sales)
                .config(new QuickPopupConfig()
                        .gravity(Gravity.BOTTOM)
                        .dismissOnOutSideTouch(true)
                        .withShowAnimation(SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400))
                        .withDismissAnimation(SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400))
                        .withClick(R.id.iv_close, null, true)
                        .withClick(R.id.ly_return, v -> {
                            start(ApplyAfterSaleFragment.newInstance(orderCode, ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_RETURN));
                        }, true)
                        .withClick(R.id.ly_refund, v -> {
                            start(ApplyAfterSaleFragment.newInstance(orderCode, ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_ONLY));
                        }, true)
                )
                .show();
    }

    /**
     * 弹窗 取消订单
     */
    @SuppressLint("CheckResult")
    private void cancelOrder(String orderNo, boolean isShowToast) {

        if (isShowToast) {
            new PromptNewPopup(getContext())
                    .setImg()
                    .setContent("确定取消订单吗？")
                    .setLeftText("取消")
                    .setRightText("确定")
                    .withRightClick(v -> {
                        showLoading();

                        Map<String, Object> options = new HashMap<>();
                        options.put("orderCanceOperateType", "0");
                        options.put("orderCancelReasonId", "4");
                        options.put("orderCsCancelReason", "");
                        options.put("platformId", 3);
                        options.put("orderCode", orderNo);

                        RetrofitClient.getInstance().getNewApiService()
                                .cancelOrder(options)
                                //.map(new ResultCodeTransformFunction<>())
                                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                                .subscribeOn(Schedulers.io())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe(result -> {
                                    hideLoading();
                                    if (isShowToast) {
                                        showToast("取消订单成功");
                                    }
                                    getDetailInfo();
                                }, throwable -> {
                                    hideLoading();
                                    Timber.e(throwable, throwable.getMessage());
                                });
                    })
                    .showPopupWindow();
        } else {
            showLoading();

            Map<String, Object> options = new HashMap<>();
            options.put("orderCanceOperateType", "0");
            options.put("orderCancelReasonId", "4");
            options.put("orderCsCancelReason", "");
            options.put("platformId", 3);
            options.put("orderCode", orderNo);

            RetrofitClient.getInstance().getNewApiService()
                    .cancelOrder(options)
                    //.map(new ResultCodeTransformFunction<>())
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        hideLoading();
                        if (isShowToast) {
                            showToast("取消订单成功");
                        }
                        getDetailInfo();
                    }, throwable -> {
                        hideLoading();
                        Timber.e(throwable, throwable.getMessage());
                    });

        }

    }

    private void showTicketQrCodePopup(String ticket) {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_ticket_qrcode)
                .config(QuickPopupConfig.generateDefault()
                        .withClick(R.id.iv_close, null, true))
                .show();

        TextView mTicketCodeTV = quickPopup.findViewById(R.id.tv_ticket_code);
        ImageView mTicketQrCodeIV = quickPopup.findViewById(R.id.tv_ticket_qrcode);

        mTicketCodeTV.setText(String.format("消费码：%s", ticket));

        final int size = ScreenUtil.dp2px(120);
        final Bitmap qrCodeBitmap = GetBitmapUtil.createQrCode(ticket, size, size);

        mTicketQrCodeIV.setImageBitmap(qrCodeBitmap);
    }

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
     * @param tel 电话号码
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

    /**
     * 删除订单
     *
     * @param orderNo
     */
    @SuppressLint("CheckResult")
    private void doDeleteOrder(String orderNo) {
        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("订单删除之后，将无法恢复\n确认删除订单？");
        promptPopup.withConfirmClick(v -> {
            showLoading();

            RetrofitClient.getInstance()
                    .getNewApiService()
                    .OrderDelete(orderNo, "3")
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        hideLoading();

                        if (result.getCode() == 0) {
                            pop();
                            showToast("删除订单成功");
                        }
                    }, throwable -> {
                        hideLoading();

                        showToast(throwable.getMessage());

                        Timber.e(throwable, throwable.getMessage());
                    });
        }, true);
        promptPopup.showPopupWindow();
    }

    /**
     * 确认收货
     *
     * @param orderNo 订单ID
     */
    @SuppressLint("CheckResult")
    private void doConfirmOrder(String orderNo) {
        new PromptNewPopup(getContext())
                .setImg()
                .setContent("确定是否已收到货？")
                .setLeftText("取消")
                .setRightText("确定")
                .withRightClick(v -> {
                    showLoading();

                    RetrofitClient.getInstance()
                            .getNewApiService()
                            .confirmReceived(orderNo, "3")
                            .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribeOn(Schedulers.io())
                            .subscribe(result -> {
                                DialogUtil.dismissLoadingDialog();
                                getDetailInfo();
                                EventBus.getDefault().post(new OrderEvent(this, OrderEvent.TYPE_UPDATE_DATA, orderNo));
                            }, throwable -> {
                                DialogUtil.dismissLoadingDialog();
                                Timber.e(throwable, throwable.getMessage());
                            });

                }, true)
                .showPopupWindow();
    }

    private void startRatePage(String orderCode) {
        //start(CommentFragment.newInstance(orderCode));
    }


}
