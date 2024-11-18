package com.yijiago.ecstore.order.service.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.text.SpannableString;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.location.AMapLocationListener;
import com.azhon.appupdate.utils.LogUtil;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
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
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.ShareInfoBean;
import com.yijiago.ecstore.event.OrderEvent;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.group.bean.ShareRequestItem;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.order.aftersales.bean.AfterSalesBean;
import com.yijiago.ecstore.order.aftersales.fragment.ApplyAfterSaleFragment;
import com.yijiago.ecstore.order.aftersales.fragment.ApplyRefundFragment;
import com.yijiago.ecstore.order.aftersales.fragment.OrderRelationAfterSalesListFragment;
import com.yijiago.ecstore.order.aftersales.fragment.RefundDetailFragment;
import com.yijiago.ecstore.order.comment.fragment.CommentFragment;
import com.yijiago.ecstore.order.comment.fragment.PlatformCommentFragment;
import com.yijiago.ecstore.order.myorder.bean.ExtFieldBean;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.order.myorder.bean.SoVerificationCodeBean;
import com.yijiago.ecstore.pay.bean.PaymentResultPopBean;
import com.yijiago.ecstore.platform.goods.bean.ShareData;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.popup.ContactPopup;
import com.yijiago.ecstore.popup.PaymentPopup;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.popup.PromptReceiveRedEnvelopePopup;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.ColorUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.GetBitmapUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.ShareWXHelper;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.recyclerView.NoRecyclerView;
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
 * 服务类订单详情
 */
public class ServiceOrderDetailFragment extends BaseFragment {

    public static final String EXTRA_ORDER_CODE = "orderCode";
    private final List<String> shopPhone = new ArrayList<>();
    String orderCode;
    //详情
    OrderListBean.Data detailInfo;
    CodeListAdapter codeListAdapter;
    @BindView(R.id.rv_ticket_list)
    RecyclerView rv_ticket_list;
    @BindView(R.id.tv_shop_name)
    TextView tv_shop_name;
    @BindView(R.id.tv_shop_name_2)
    TextView tv_shop_name_2;
    @BindView(R.id.tv_shop_address)
    TextView tv_shop_address;
    @BindView(R.id.tv_order_code)
    TextView tv_order_code;
    @BindView(R.id.tv_order_time)
    TextView tv_order_time;
    @BindView(R.id.tv_integral)
    TextView tv_integral;
    @BindView(R.id.tv_invoice)
    TextView tv_invoice;
    @BindView(R.id.tv_remarks)
    TextView tv_remarks;
    @BindView(R.id.tv_ali_pay_amount)
    TextView tv_ali_pay_amount;
    @BindView(R.id.tv_add_comment)
    TextView tv_add_comment;
    @BindView(R.id.tv_add_comment_service)
    TextView tv_add_comment_service;
    @BindView(R.id.tv_add_comment_coupon)
    TextView tv_add_comment_coupon;
    @BindView(R.id.tv_refund_no)
    TextView tv_refund_no;
    @BindView(R.id.tv_shop_coupons)
    TextView tv_shop_coupons;
    @BindView(R.id.tv_shop_coupons_coupon)
    TextView tv_shop_coupons_coupon;
    @BindView(R.id.tv_promotion)
    TextView tv_promotion;
    @BindView(R.id.tv_promotion_coupon)
    TextView tv_promotion_coupon;
    @BindView(R.id.tv_pay_type)
    TextView tv_pay_type;
    @BindView(R.id.tv_ticket_validity)
    TextView tv_ticket_validity;
    @BindView(R.id.tv_html)
    TextView tv_html;
    @BindView(R.id.tv_yxq)
    TextView tv_yxq;
    @BindView(R.id.rv_consume_promise_list)
    NoRecyclerView rv_consume_promise_list;
    @BindView(R.id.ll_right_sun)
    LinearLayout groupOrderDetailSun;

    @BindView(R.id.tv_order_code_copy)
    ImageView tv_order_code_copy;

    @BindView(R.id.ly_contact_merchant)
    LinearLayout lyContactMerchant;
    @BindView(R.id.order_detail_phone_linear)
    LinearLayout orderDetailPhoneLinear;
    @BindView(R.id.order_detail_wecht_linear)
    LinearLayout orderDetailWechtLinear;
    @BindView(R.id.contact_merchant_line)
    TextView contactMerchantLine;

    @BindView(R.id.order_detail_red_package_fragment)
    FrameLayout orderDetailRedPackageFragment;

    @BindView(R.id.ll_right)
    LinearLayout ll_right;

    @BindView(R.id.shop_type_points)
    StateButton shop_type_points;

    @BindView(R.id.shop_type_points1)
    StateButton shop_type_points1;

    @BindView(R.id.iv_arrow_right)
    ImageView iv_arrow_right;

    private String shareCardUrl;//分享的卡片
    private String mShareCode;

    private Bitmap shareBitmap;
    long startTime;
    long endTime;

    String activityText;
    private String goodsId;
    private ShareData shareData = new ShareData();
    private ShareNavPopup shareNavPopup;//分享弹窗

    List<ExtFieldBean> tipsList = new ArrayList<>();//商品承诺list


    @BindView(R.id.ly_remarks)
    LinearLayout ly_remarks;
    @BindView(R.id.ll_html)
    LinearLayout ll_html;
    @BindView(R.id.ly_invoice)
    LinearLayout ly_invoice;
    @BindView(R.id.ll_all)
    LinearLayout ll_all;
    private String shopKfId;//客服id
    private long storeId;//店铺id
    private String city;//定为的城市
    private double mylat;//我的坐标
    private double mylong;//我的坐标

    private PaymentResultPopBean paymentResultPopBean;
    Bitmap mSharedBitmap = null;

    private String expiryTimeStr = "";//有限期

    private String extField4 = "0";//订单类型（区分一下普通和联盛团）

    //声明定位回调监听器
    public AMapLocationListener mLocationListener = new AMapLocationListener() {
        @Override
        public void onLocationChanged(AMapLocation amapLocation) {
            if (amapLocation != null) {
                if (amapLocation.getErrorCode() == 0) {
                    //定位成功回调信息，设置相关消息
                    mylat = amapLocation.getLatitude();//获取纬度
                    mylong = amapLocation.getLongitude();//获取经度
                } else {
                    //显示错误信息ErrCode是错误码，errInfo是错误信息，详见错误码表。
                    Log.e("AmapError", "location Error, ErrCode:"
                            + amapLocation.getErrorCode() + ", errInfo:"
                            + amapLocation.getErrorInfo());
                }
            }
        }
    };
    private AMapLocationClient mLocationClient;
    private AMapLocationClientOption mLocationOption;


    public static ServiceOrderDetailFragment newInstance(String orderCode) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);

        ServiceOrderDetailFragment fragment = new ServiceOrderDetailFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    @OnClick({R.id.ly_consume_goods, R.id.iv_goback, R.id.call_phone, R.id.ll_shop_name, R.id.ll_shop_name_2, R.id.btn_cancel_order, R.id.btn_immediately_payment, R.id.btn_delete_order, R.id.btn_contract_service
            , R.id.btn_apply_refund, R.id.btn_apply_after_sales, R.id.btn_refund_detail, R.id.btn_immediately_rate, R.id.btn_add_rate,
            R.id.btn_delivery_check, R.id.btn_logistics_track, R.id.btn_confirm_order, R.id.ll_right, R.id.ll_right_sun, R.id.tv_order_code_copy, R.id.order_detail_phone_linear,
            R.id.order_detail_wecht_linear, R.id.order_detail_red_package_fragment, R.id.order_detail_red_package_close, R.id.btn_sun_order})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.btn_delete_order:
                //删除订单
                doDeleteOrder(detailInfo.getOrderCode());
                break;
            case R.id.btn_confirm_order:
                // 确认收货
                doConfirmOrder(detailInfo.getOrderCode());
                break;
            case R.id.call_phone:
                // 获取服务类商家经纬度,然后进入导航
                getShopInfo(storeId, true);
//              AppUtil.openGaoDeMap()
                break;
            case R.id.btn_contract_service:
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
            case R.id.btn_apply_refund:
                //申请退款
                start(ApplyRefundFragment.newInstance(detailInfo.getOrderCode()));
                break;
            case R.id.btn_refund_detail:
                //调用接口，确定是否进入退款详情
                checkRefundNum(orderCode);
                break;
            case R.id.btn_apply_after_sales:
                //申请售后
                if (detailInfo.getOrderType() == 104) {
                    if (detailInfo.getOrders().get(0).getItems().get(0).getType() == 40) {
                        start(ApplyAfterSaleFragment.newInstance(detailInfo.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_HOME, true));
                    } else {
                        start(ApplyAfterSaleFragment.newInstance(detailInfo.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_RETURN));
                    }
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
                        start(CommentFragment.newInstance(orderCode, storeId, detailInfo.getOrders().get(0).getOrderDeliveryMethodId()));
                        break;
                    case 1:
                    case 2:
                    case 3:
                    case 4:
                        start(PlatformCommentFragment.newInstance(orderCode, storeId, rateType));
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

                //支付订单
//                showPaymentPopup(detailInfo.getOrderCode(), detailInfo.getNeedPaymentAmount());
                break;
            case R.id.btn_delivery_check:
//
                break;
            case R.id.btn_cancel_order:
                //取消订单
                cancelOrder(detailInfo.getOrderCode(), true);
                break;
            case R.id.ll_shop_name:
            case R.id.ll_shop_name_2:
                //进入店铺详情
                if(detailInfo.getOrderSource() == 6){
                    return;
                }
                start(NewServiceShopDetailFragment.getInstance(String.valueOf(storeId)));
                break;
            case R.id.iv_goback:
                pop();
//
                break;
            case R.id.ly_consume_goods:
                //进入商品详情
                if(detailInfo.getOrderSource() == 6){
                    return;
                }
                long mpid = detailInfo.getOrders().get(0).getItems().get(0).getMpId();
                start(GoodsDetailFragment.newInstance(String.valueOf(mpid)));
                break;
            case R.id.ll_right_sun:
            case R.id.btn_sun_order:
                if (shareData != null) {
                    goodsId = detailInfo.getOrders().get(0).getSoCommunityGroupon().getId();
                    getSearchHeaderInfo(detailInfo.getOrders().get(0).getSoCommunityGroupon().getHermesId(), detailInfo);
                }

                break;

            case R.id.tv_order_code_copy:
//                copyUrl(tv_order_code.getText().toString());
                break;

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

                break;

        }
    }

    /**
     * 取消订单
     *
     * @param orderNo     订单id
     * @param isShowToast 是否toast取消订单
     */
    private void cancelOrder(String orderNo, boolean isShowToast) {

        if (isShowToast) {
            final PromptPopup promptPopup = new PromptPopup(getContext());
            promptPopup.setContent("取消订单后，本单享有的优惠将一并取消，请确认是否继续？")
                    .withConfirmClick(v -> {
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

                    }, true)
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

    @Override
    protected int getLayoutId() {
        return R.layout.service_order_detail_fragment;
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

        codeListAdapter = new CodeListAdapter(null);
        rv_ticket_list.setAdapter(codeListAdapter);
        startLocaion();
        getDetailInfo();
        getShowPopup();

    }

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


    /**
     * 服务类订单详情接口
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
                    extField4 = result.getExtField4();
                    if (detailInfo.getOrders().get(0).getSoCommunityGroupon() != null && detailInfo.getOrders().get(0).getSoCommunityGroupon().getHermesId() != null) {
                        groupOrderDetailSun.setVisibility(View.VISIBLE);
                        lyContactMerchant.setVisibility(View.VISIBLE);
                        contactMerchantLine.setVisibility(View.VISIBLE);
                        ll_right.setVisibility(View.VISIBLE);
                    } else {
                        lyContactMerchant.setVisibility(View.GONE);
                        contactMerchantLine.setVisibility(View.GONE);
//                        ll_right.setVisibility(View.VISIBLE);
                    }
                    bindData(result);
                    getShopInfo(result.getStoreId(), false);

                }, throwable -> {
                    hideLoading();
                    ll_all.setVisibility(View.GONE);
                    ToastUtil.alert(getContext(), "系统异常！");
                    Timber.e(throwable, throwable.getMessage());
                });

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
                    ToastUtil.alert(getContext(), "系统异常！");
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


    /**
     * 获取店铺信息，店铺的经纬度
     *
     * @param storeId 店铺id
     * @param isClick 是否是点击事件之后进行请求
     */
    private void getShopInfo(long storeId, boolean isClick) {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", storeId);
        options.put("platformId", 3);

        RetrofitClient.getInstance().getNewApiService()
                .getShopInfo(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    tv_shop_name.setText(result.data.storeName);
                    tv_shop_name_2.setText(result.data.storeName);
                    tv_shop_address.setText(result.data.detailAddress);
                    ll_all.setVisibility(View.VISIBLE);
                    if (isClick == true) {
                        AppUtil.openGaoDeMap(getContext(), mylat, mylong, Double.parseDouble(result.data.latitude), Double.parseDouble(result.data.longitude), result.data.storeName, city);
                    }

                }, throwable -> {
                    hideLoading();
                    showToast("地址获取失败，请重试!");
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    /**
     * 高德地图sdk  开始定位
     */
    public void startLocaion() {

        mLocationClient = new AMapLocationClient(getContext());
        mLocationClient.setLocationListener(mLocationListener);

        mLocationOption = new AMapLocationClientOption();
        //设置定位模式为AMapLocationMode.Hight_Accuracy，高精度模式。
        mLocationOption.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
        //设置是否返回地址信息（默认返回地址信息）
        mLocationOption.setNeedAddress(true);
        //获取一次定位结果：
        //该方法默认为false。
        mLocationOption.setOnceLocation(true);
        //设置是否允许模拟位置,默认为false，不允许模拟位置
        mLocationOption.setMockEnable(false);

        //给定位客户端对象设置定位参数
        mLocationClient.setLocationOption(mLocationOption);
        //启动定位
        mLocationClient.startLocation();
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
     * 绑定订单详情接口数据
     *
     * @param result 订单详情model
     */
    private void bindData(OrderListBean.Data result) {

        final BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());
        final List<OrderListBean.Orders> ordersBeanList = result.getOrders();
        OrderListBean.Orders ordersBean = ordersBeanList.get(0);
        OrderListBean.Items item = ordersBean.getItems().get(0);

        try {
            tipsList = new Gson().fromJson(item.getExtField2(), new TypeToken<List<ExtFieldBean>>() {
            }.getType());
            rv_consume_promise_list.setVisibility(View.VISIBLE);
        } catch (Exception e) {
            tipsList = new ArrayList<>();
            rv_consume_promise_list.setVisibility(View.GONE);
        }
        rv_consume_promise_list.setAdapter(new TipsItemAdapter(tipsList));

        storeId = result.getStoreId();
        city = result.getGoodReceiverCity();

        helper.setGone(R.id.ly_integral, result.getOrderGivePoints() > 0);
        tv_integral.setText(result.getOrderGivePoints() + "");
        tv_order_code.setText(result.getOrderCode());
        tv_order_time.setText(result.getOrderCreateTimeStr());
        tv_promotion.setText("-￥" + result.getOrderPromotionDiscount());
        tv_promotion_coupon.setText("-￥" + result.getOrderPromotionDiscount());
        SpannableString span1;
        //title
        if (TextUtils.isEmpty(result.getOrderStatusStr())) {
            return;
        }
        helper.setText(R.id.title_status, result.getOrderStatusStr());
        helper.setGone(R.id.ll_time_remaining, false);
        helper.setGone(R.id.ll_amoun_to_be_paid_service, result.getOrderStatusStr().contains("待付款"));
        if (result.getOrderStatusStr().contains("待付款")) {
            helper.setText(R.id.title_status, "等待支付");
            span1 = StringUtil.changTVsize("￥" + result.getNeedPaymentAmount(), 0.7f);
            helper.setText(R.id.tv_tips_sfje, "剩余应付金额:");
            helper.setText(R.id.tv_tips_sfje_coupon, "剩余应付金额:");
            helper.setGone(R.id.ll_time_remaining, true);
        } else if (result.getOrderStatusStr().contains("已取消")) {
            if (result.getOrderPaymentStatus() == 0) {
                span1 = StringUtil.changTVsize("￥" + result.getNeedPaymentAmount(), 0.7f);
                helper.setText(R.id.tv_tips_sfje, "剩余应付金额:");
                helper.setText(R.id.tv_tips_sfje_coupon, "剩余应付金额:");
            } else {
                span1 = StringUtil.changTVsize("￥" + result.getPaymentAmount(), 0.7f);
                helper.setText(R.id.tv_tips_sfje, "实付金额:");
                helper.setText(R.id.tv_tips_sfje_coupon, "实付金额:");
            }
            helper.setGone(R.id.ll_time_remaining, true);
            helper.setText(R.id.time_remaining, "取消时间：" + result.getOrderCancelDateStr());
        } else {
            if (result.getOrderStatusStr().contains("待消费")) {
                helper.setGone(R.id.ll_time_remaining, true);
                helper.setText(R.id.title_status, "待使用");
                helper.setText(R.id.time_remaining, "有效期：" + item.getExpiryTimeStr().split(" ")[0]);
            } else if (result.getOrderStatusStr().contains("已完成")) {
                helper.setGone(R.id.ll_time_remaining, true);
                helper.setText(R.id.time_remaining, "完成时间：" + result.getOrderCompleteDateStr());
            }
            span1 = StringUtil.changTVsize("￥" + result.getPaymentAmount(), 0.7f);
            helper.setText(R.id.tv_tips_sfje, "实付金额:");
            helper.setText(R.id.tv_tips_sfje_coupon, "实付金额:");
        }
        tv_add_comment.setText(span1);
        tv_add_comment_service.setText(span1);
        tv_add_comment_coupon.setText(span1);
        tv_pay_type.setText(result.getPaymentChannelStr());
        tv_invoice.setText(ordersBean.getInvoiceTitleContent() + "\n" + ordersBean.getTaxpayerIdentificationCode());
        if (!TextUtils.isEmpty(item.getExpiryTimeStr().split(" ")[0])) {
            tv_ticket_validity.setText("有效期：" + item.getExpiryTimeStr().split(" ")[0]);
            expiryTimeStr = "有效期：" + item.getExpiryTimeStr().split(" ")[0];
        }

        if (TextUtils.isEmpty(item.getExtField3())) {
            ll_html.setVisibility(View.GONE);
        } else {
            ll_html.setVisibility(View.VISIBLE);
            tv_html.setText(Html.fromHtml(item.getExtField3()));
        }

        shopPhone.addAll(result.getTelPhones());

        shopKfId = result.getCsTekGroupId();

        if (TextUtils.isEmpty(ordersBean.getInvoiceTitleContent())) {
            ly_invoice.setVisibility(View.GONE);
        } else {
            ly_invoice.setVisibility(View.VISIBLE);
        }

        if (TextUtils.isEmpty(ordersBean.getOrderRemarkUser())) {
            ly_remarks.setVisibility(View.GONE);
        } else {
            ly_remarks.setVisibility(View.VISIBLE);
            tv_remarks.setText(ordersBean.getOrderRemarkUser());
        }

        helper.setGone(R.id.ly_ali_pay_amount, !TextUtils.isEmpty(result.getPaymentChannelStr()));
        if (!TextUtils.isEmpty(result.getPaymentChannelStr())) {
            helper.setText(R.id.tv_pay_type, result.getPaymentChannelStr());
            helper.setText(R.id.tv_ali_pay_amount, "￥" + result.getPaymentChannelAmount());
        }

        tv_yxq.setText(item.getExpiryTimeStr().split(" ")[0]);
        tv_shop_coupons.setText("-￥" + result.getOrderPaidByCoupon());
        tv_shop_coupons_coupon.setText("-￥" + result.getOrderPaidByCoupon());

        helper.setGone(R.id.ll_duct_layout, !TextUtils.isEmpty(result.getDeductType()));
        helper.setGone(R.id.ll_duct_layout_coupon, !TextUtils.isEmpty(result.getDeductType()));
        if (!TextUtils.isEmpty(result.getDeductType())) {
            helper.setText(R.id.tv_duct_type1, result.getDeductType());
            helper.setText(R.id.tv_duct_type1_coupon, result.getDeductType());
            helper.setText(R.id.tv_point_deduction, "￥" + result.getDeductAmount());
            helper.setText(R.id.tv_point_deduction_coupon, "￥" + result.getDeductAmount());
        }

        int pmUsedPoints = result.getPmUsedPoints();
        if(detailInfo.getOrderSource() == 6){
            helper.setText(R.id.tv_consume_price, "数量：" + (item.getProductItemNum() - item.getAvailableReturnProductItemNum()));
            helper.setText(R.id.tv_consume_count, PriceUtils.zHuan2(pmUsedPoints)+"积分"+ (item.getProductPriceOriginal() != 0 ? "+" + item.getProductPriceOriginal() +"元" : ""))
                    .setTextColor(R.id.tv_consume_count, Color.parseColor("#FF2942"));
        } else {
            helper.setText(R.id.tv_consume_price, "￥ " + item.getProductPriceOriginal());
            helper.setText(R.id.tv_consume_count, "x" + (item.getProductItemNum() - item.getAvailableReturnProductItemNum()))
                    .setTextColor(R.id.tv_consume_count, Color.parseColor("#000000"));
        }
        if(detailInfo.getOrderSource() == 6){
            shop_type_points.setVisibility(View.VISIBLE);
            shop_type_points.setBackgroundResource(R.mipmap.integrate_label_icon);
        } else {
            shop_type_points.setVisibility(View.GONE);
        }
        if (result.getOrderStatus() == 1010) {
            helper.setTextColor(R.id.title_status, Color.parseColor("#FF2942"));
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

        //header
        helper.loadImage(R.id.iv_consume_picture, getContext(), item.getProductPicPath(), 20)
                .setText(R.id.tv_consume_order_desc, item.getProductCname());

        //有消费码
        if (ordersBean.getSoVerificationCodeList() != null && ordersBean.getSoVerificationCodeList().size() > 0) {
            helper.setGone(R.id.ly_tickets, true);

            List<SoVerificationCodeBean> soVerificationCodeList = ordersBean.getSoVerificationCodeList();
            codeListAdapter.setNewData(soVerificationCodeList);

        }

        helper.setGone(R.id.tv_label_pickup, "5".equals(extField4));


        //按钮
        helper.setGone(R.id.btn_cancel_order, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_CANCEL))
                .setGone(R.id.btn_sun_order, detailInfo.getOrders().get(0).getSoCommunityGroupon() != null && detailInfo.getOrders().get(0).getSoCommunityGroupon().getHermesId() != null)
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

        //券商品不显示查询物流
        if (ordersBean.getItems() != null && !ordersBean.getItems().isEmpty()) {
            helper.setGone(R.id.btn_logistics_track, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_LOGISTICS) && !(ordersBean.getItems().get(0).getType() == 40));
            helper.setGone(R.id.btn_apply_refund, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_APPLY_REFUND) && !"待到账".equals(ordersBean.getOrderStatusStr()));
        }
        //---------------------
        if (result.getOrderPaidByCoupon() != 0) {
            helper.setText(R.id.tv_shop_coupons, "-￥" + result.getOrderPaidByCoupon());
            helper.setText(R.id.tv_shop_coupons_coupon, "-￥" + result.getOrderPaidByCoupon());
            helper.setGone(R.id.ly_shop_coupons, true);
            helper.setGone(R.id.ly_shop_coupons_coupon, true);
        } else {
            helper.setGone(R.id.ly_shop_coupons, false);
            helper.setGone(R.id.ly_shop_coupons_coupon, false);
        }

        helper.setGone(R.id.ly_promotion_cuxioa, result.getOrderPromotionDiscount() != 0);
        helper.setGone(R.id.ly_promotion_cuxioa_coupon, result.getOrderPromotionDiscount() != 0);
        helper.setText(R.id.tv_spze, "￥" + ordersBean.getTotalProductAmount());
        if (ordersBean.getItems().get(0).getType() == 40) {
            helper.setText(R.id.tv_spze_2, "￥" + ordersBean.getTotalProductAmount());
            helper.setGone(R.id.tv_spze_2, true);
            helper.setGone(R.id.ll_shop_coupon, true);
            helper.setGone(R.id.ly_pickup, false);
            helper.setGone(R.id.ly_consumed_header_tip, false);
            helper.setGone(R.id.ly_consumed_header, false);
            helper.setGone(R.id.ly_service_order_detail_amount_coupon, true);
//            helper.setVisible(R.id.ll_right, false);
        } else {
            helper.setGone(R.id.ll_shop_coupon, false);
            helper.setGone(R.id.ly_consumed_header, true);
            helper.setGone(R.id.ly_service_order_detail_amount_coupon, false);
        }

        if (TextUtils.isEmpty(result.getGoodReceiverMobile()) || ordersBean.getItems().get(0).getType() == 40) {
            helper.setGone(R.id.ly_order_phone, false);
        } else {
            String mobile = result.getGoodReceiverMobile();
            helper.setGone(R.id.ly_order_phone, true);
            helper.setText(R.id.tv_order_phone, mobile.substring(0, 3) + "****" + mobile.substring(7, 11));

        }

        helper.setGone(R.id.ll_yyhje, (result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon()) != 0);
        helper.setGone(R.id.ll_yyhje_coupon, (result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon()) != 0);
        helper.setGone(R.id.ll_yyhje_service, (result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon()) != 0);
        helper.setText(R.id.tv_yyhje, "￥" + zHuan(String.valueOf(result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon())));
        helper.setText(R.id.tv_yyhje_coupon, "￥" + zHuan(String.valueOf(result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon())));
        helper.setText(R.id.tv_yyhje_service, "￥" + zHuan(String.valueOf(result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon())));

        //helper.setText(R.id.tv_consume_count, "x" + (item.getProductItemNum() - item.getAvailableReturnProductItemNum()));

        StateButton shop_type = helper.getView(R.id.shop_type);
        if (ordersBean.getProductOperateType() != null) {
            if (ordersBean.getProductOperateType().getBgColor() != null && !ordersBean.getProductOperateType().getBgColor().isEmpty()) {
                if (ordersBean.getProductOperateType().getBgColor().contains("#")) {
                    shop_type.setNormalBackgroundColor(ColorUtil.hex2Int(ordersBean.getProductOperateType().getBgColor()
                            , Color.parseColor("#f7f7f7")));
                } else {
                    shop_type.setNormalBackgroundColor(ColorUtil.hex2Int("#" + ordersBean.getProductOperateType().getBgColor()
                            , Color.parseColor("#f7f7f7")));
                }
            }

            if (ordersBean.getProductOperateType().getFontColor() != null && !ordersBean.getProductOperateType().getFontColor().isEmpty()) {
                if (ordersBean.getProductOperateType().getFontColor().contains("#")) {
                    shop_type.setNormalTextColor(ColorUtil.hex2Int(ordersBean.getProductOperateType().getFontColor()
                            , Color.parseColor("#f7f7f7")));
                } else {
                    shop_type.setNormalTextColor(ColorUtil.hex2Int("#" + ordersBean.getProductOperateType().getFontColor()
                            , Color.parseColor("#f7f7f7")));
                }
            }

            shop_type.setText(ordersBean.getProductOperateType().getIconText());

        }

        if (ordersBean.getProductOperateType() != null) {
            helper.setGone(R.id.shop_type, !TextUtils.isEmpty(ordersBean.getProductOperateType().getIconText()));
        }

        if(detailInfo.getOrderSource() == 6){
            helper.setGone(R.id.ll_shop_coupon, true);
            shop_type_points1.setVisibility(View.VISIBLE);
            shop_type_points1.setBackgroundResource(R.mipmap.integrate_label_icon);
            shop_type.setVisibility(View.GONE);
            iv_arrow_right.setVisibility(View.GONE);
        } else {
            shop_type_points1.setVisibility(View.GONE);
            if (ordersBean.getProductOperateType() != null) {
                helper.setGone(R.id.shop_type, !TextUtils.isEmpty(ordersBean.getProductOperateType().getIconText()));
                iv_arrow_right.setVisibility(View.VISIBLE);
            }
        }


//        int operateType = detailInfo.getProductOperateType().getOperateType();
//
//        //判断是否是团购
//        if (operateType==5){
//            groupOrderDetailSun.setVisibility(View.VISIBLE);
//        }else {
//            groupOrderDetailSun.setVisibility(View.GONE);
//        }
//


    }

    public String zHuan(String f) {
        DecimalFormat format = new DecimalFormat("0.00");
        String a = format.format(new BigDecimal(f));
        return a;
    }

    /**
     * 服务类订单二维码展示
     *
     * @param ticket 票据信息code
     */
    private void showTicketQrCodePopup(String ticket) {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_ticket_qrcode_new)
                .config(QuickPopupConfig.generateDefault())
                .show();

        TextView mTicketCodeTV = quickPopup.findViewById(R.id.tv_ticket_code);
        ImageView mTicketQrCodeIV = quickPopup.findViewById(R.id.tv_ticket_qrcode);
        RelativeLayout rl_ticket_code = quickPopup.findViewById(R.id.rl_ticket_code);
        if("5".equals(extField4)){
            rl_ticket_code.setBackgroundResource(R.mipmap.popup_ticket_qrcode_group_bg);
        } else {
            rl_ticket_code.setBackgroundResource(R.mipmap.popup_ticket_qrcode_bg);
        }
        if(detailInfo.getOrderSource() == 6){
            rl_ticket_code.setBackgroundResource(R.mipmap.popup_ticket_points_qrcode_bg);
        }

        mTicketCodeTV.setText(ticket);

        final int size = ScreenUtil.dp2px(120);
        final Bitmap qrCodeBitmap = GetBitmapUtil.createQrCode(ticket, size, size);

        mTicketQrCodeIV.setImageBitmap(qrCodeBitmap);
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
     * 删除订单
     *
     * @param orderNo 订单id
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
     * @param orderNo 订单id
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

    /**
     * 申请售后弹窗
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

//    private void startRatePage(String orderCode) {
//        start(PlatformCommentFragment.newInstance(orderCode, storeId,));
//    }

    /**
     * 服务类订单，code码展示adapter
     */
    class CodeListAdapter extends BaseQuickAdapter<SoVerificationCodeBean, BaseViewHolderExt> {
        public CodeListAdapter(@Nullable List<SoVerificationCodeBean> data) {
            super(R.layout.platform_order_detail_consume_header_item_new, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, SoVerificationCodeBean item) {
            helper.setText(R.id.tv_ticket_code, item.getVerificationCode())
                    .setText(R.id.tv_period_of_validity, expiryTimeStr);
            if (item.getVerifiedNum().equals("1") || item.getVerifiedNum().equals("1.0") || item.getVerifiedNum().equals("1.00")) {
                helper.setText(R.id.tv_ticket_state, "已使用");
                helper.setTextColor(R.id.tv_ticket_state, Color.parseColor("#FF4050"));
                helper.setBackgroundRes(R.id.tv_ticket_state, R.drawable.bg_ff2942_round);
                helper.getView(R.id.ly_item).setAlpha(0.4f);
            }

            if (item.getRefundedNum() == 1) {
                helper.setTextColor(R.id.tv_ticket_state, Color.parseColor("#222222"));
                helper.setBackgroundRes(R.id.tv_ticket_state, R.drawable.bg_66222222_round);
                helper.setText(R.id.tv_ticket_state, "已取消");
                helper.getView(R.id.ly_item).setAlpha(0.4f);
            }


            if (item.getCanVerifyNum() - item.getRefundingNum() > 0) {
                helper.setTextColor(R.id.tv_ticket_state, Color.parseColor("#FF4050"));
                helper.setBackgroundRes(R.id.tv_ticket_state, R.drawable.bg_ff2942_round);
                helper.setText(R.id.tv_ticket_state, "出示券码");
                helper.getView(R.id.ly_item).setAlpha(1f);
                helper.setOnClickListener(R.id.ly_item, v -> {
                    showTicketQrCodePopup(item.getVerificationCode());
                });
            }

            if (item.getRefundingNum() > 0) {
                helper.setTextColor(R.id.tv_ticket_state, Color.parseColor("#222222"));
                helper.setBackgroundRes(R.id.tv_ticket_state, R.drawable.bg_66222222_round);
                helper.setText(R.id.tv_ticket_state, "已取消");
                helper.getView(R.id.ly_item).setAlpha(0.4f);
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

    //获取团期时间

    /**
     * 获取头部信息
     */
    @SuppressLint("CheckResult")
    private void getSearchHeaderInfo(String promotionId, OrderListBean.Data result) {
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getGroupSearchHeaderInfo(promotionId)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<GroupGoodsListBean>(_mActivity) {
                    @Override
                    public void onSuccess(GroupGoodsListBean groupGoodsListBean) {
                        if (groupGoodsListBean != null) {
                            long getStart = Long.parseLong(groupGoodsListBean.startTime);
                            long getEnd = Long.parseLong(groupGoodsListBean.endTime);

                            String time = DateUtil.getTime(getStart, 18);
                            startTime = getStart;
                            String time1 = DateUtil.getTime(getEnd, 19);
                            endTime = getEnd;
                            activityText = time + "-" + time1;
                            getShareImg(result);
                        }

                    }
                });
    }


    /**
     * 获取分享数据--shareCode
     * 分联盛团和非联盛团两种
     */
    private void getShareImg(OrderListBean.Data result) {
//        Log.e("ssss", "shareBitmap:" + shareBitmap);
        final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        Map<String, Object> options = new HashMap<>();
        options.put("type", "52");
        options.put("platformId", "3");
        options.put("companyId", "2100001");
        options.put("guid", userId);
        options.put("bizValue", result.getOrders().get(0).getSoCommunityGroupon().getHermesId());
        if (!TextUtils.isEmpty(result.getOrders().get(0).getSoCommunityGroupon().getCaptainId())) {
            options.put("paramId", result.getOrders().get(0).getSoCommunityGroupon().getCaptainId());
        }
        RetrofitClient.getInstance().getNewApiService()
                .getShareDataNew(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<ShareInfoBean>(_mActivity) {
                    @Override
                    public void onSuccess(ShareInfoBean shareInfoBean) {
                        mShareCode = shareInfoBean != null ? shareInfoBean.shareCode : "";
                        shareData.title = "我刚在联盛团下单啦\n超实惠！快到团里来";
                        shareData.content = shareInfoBean.content;
                        shareData.sharePicUrl = shareInfoBean.sharePicUrl;
                        shareData.linkUrl = shareInfoBean.linkUrl;


                        getShareImgReal(shareInfoBean, result);
                        getShareImgCardReal(shareInfoBean, result);

                    }
                });

        if (shareBitmap != null) return;

    }


    //联盛团分享图片
    private void getShareImgReal(ShareInfoBean shareInfoBean, OrderListBean.Data result) {
        if (TextUtils.isEmpty(activityText)) return;
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (userinfo == null) {
            return;
        }
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        Map<String, Object> options = new HashMap<>();
        String scene = "";
        if (!TextUtils.isEmpty(shareInfoBean.shareCode)) {
            scene = shareInfoBean.shareCode + "," + result.getOrders().get(0).getSoCommunityGroupon().getId();
        } else {
            scene = result.getOrders().get(0).getSoCommunityGroupon().getId();
        }
        options.put("scene", shareInfoBean.shareCode);//mpid=123456&code=xxxxxx
        options.put("name", userinfo.getNickname());
        options.put("path", Constant.web.URL_GROUP_INDEX_PAGE);
        options.put("userHead", userinfo.getHeadPicUrl());
        options.put("activityTimeStart", startTime);
        options.put("activityTimeEnd", endTime);
        options.put("savePrice", zHuan2(String.valueOf(result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon())));
        options.put("itemNum", result.getOrders().get(0).getTotalProductNum());


        ArrayList<ShareRequestItem> items = new ArrayList<>();

        final List<OrderListBean.Orders> ordersBeanList = result.getOrders();
        OrderListBean.Orders ordersBean = ordersBeanList.get(0);
        OrderListBean.Items item = ordersBean.getItems().get(0);
        ShareRequestItem shareRequestItem = new ShareRequestItem();
        shareRequestItem.setTitle(item.getProductCname());
        shareRequestItem.setImageUrl(item.getProductPicPath());
        shareRequestItem.setPrice(PriceUtils.zHuan2(item.getProductPriceSale()));
        shareRequestItem.setOldPrice(PriceUtils.zHuan2(item.getProductPriceOriginal()));
        shareRequestItem.setTop(0);
        items.add(shareRequestItem);

        options.put("items", items);

        RetrofitClient.getInstance().getNewApiService()
                .getOrderPosterShare(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    getPicUrl(share.getData());
                    showShare();
                }, throwable -> {
                    hideLoading();
                    Log.e("szfdzf", "share ：" + throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 将后台返回的base64格式的数据转为bitmap格式
     */
    public void getCardPicUrl(String url) {
        shareCardUrl = url;
    }


    //联盛团分享卡片
    private void getShareImgCardReal(ShareInfoBean shareInfoBean, OrderListBean.Data result) {

        if (TextUtils.isEmpty(activityText)) return;
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (userinfo == null) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        String scene = "";
//        if (!TextUtils.isEmpty(shareInfoBean.shareCode)) {
//            scene = shareInfoBean.shareCode + "," + goodsId;
//        } else {
//            scene = goodsId;
//        }
        options.put("scene", shareInfoBean.shareCode);//mpid=123456&code=xxxxxx
        options.put("name", userinfo.getNickname());
        options.put("userHead", userinfo.getHeadPicUrl());
        options.put("activityTimeStart", startTime);
        options.put("activityTimeEnd", endTime);
        options.put("path", Constant.web.URL_GROUP_INDEX_PAGE);
        options.put("savePrice", zHuan2(String.valueOf(result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon())));
        options.put("itemNum", result.getOrders().get(0).getTotalProductNum());

        ArrayList<ShareRequestItem> items = new ArrayList<>();
        final List<OrderListBean.Orders> ordersBeanList = result.getOrders();
        OrderListBean.Orders ordersBean = ordersBeanList.get(0);
        OrderListBean.Items item = ordersBean.getItems().get(0);
        ShareRequestItem shareRequestItem = new ShareRequestItem();
        shareRequestItem.setTitle(item.getProductCname());
        shareRequestItem.setImageUrl(item.getProductPicPath());
        shareRequestItem.setPrice(PriceUtils.zHuan2(item.getProductPriceSale()));
        shareRequestItem.setOldPrice(PriceUtils.zHuan2(item.getProductPriceOriginal()));
        shareRequestItem.setTop(0);
        items.add(shareRequestItem);
        options.put("items", items);

        RetrofitClient.getInstance().getNewApiService()
                .getOrderCardShare(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    getCardPicUrl(share.getData());
                    showShare();
                }, throwable -> {
                    hideLoading();
                    Log.e("szfdzf", "share ：" + throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    /**
     * 分享弹窗
     */
    private void showShare() {
        hideLoading();
        if (shareBitmap == null) return;
        if (shareData != null) {
            if (shareNavPopup == null) {
                shareNavPopup = new ShareNavPopup(getContext());
            }
            shareNavPopup.setShareType(ShareNavPopup.TYPE_ORDER);
            shareNavPopup.setGoodId(goodsId);
            shareNavPopup.setPlaybillBitmap(shareBitmap);
            shareNavPopup.setSharedTitle(shareData.title);
            shareNavPopup.setSharedContent(shareData.content);
            shareNavPopup.setSharedImageURL(shareCardUrl);
//            shareNavPopup.setSharedCardImage(shareCardBitmap);
            shareNavPopup.setSharedURL(String.format(Constant.web.URL_GROUP_ACTIVE, detailInfo.getOrders().get(0).getSoCommunityGroupon().getHermesId(), mShareCode));
            shareNavPopup.setShareCode(mShareCode);
            shareNavPopup.showPopupWindow();
        }
    }


    public Bitmap Rfile2Bitmap() {
        //修改R.drawable.pic为你自己的文件即可
        return BitmapFactory.decodeResource(getResources(), R.mipmap.order_detail_customer_service);//此处实现文件类型的转换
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


    /**
     * 将后台返回的base64格式的数据转为bitmap格式
     *
     * @param base64
     */
    public void getPicUrl(String base64) {
        String s = base64.replace("data:image/png;base64,", "");
        byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
        Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        shareBitmap = decodedByte;
        if (shareNavPopup != null) {
            shareNavPopup.setPlaybillBitmap(shareBitmap);
        }
    }

    public String zHuan2(String f) {
        DecimalFormat format = new DecimalFormat("0.##");
        String a = format.format(new BigDecimal(f));
        return a;
    }

}
