package com.yijiago.ecstore.pay.fragment;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chinaums.pppay.unify.UnifyPayPlugin;
import com.chinaums.pppay.unify.UnifyPayRequest;
import com.gnete.upbc.cashier.GnetePayChannel;
import com.gnete.upbc.cashier.GnetePayConfig;
import com.gnete.upbc.cashier.GnetePayPlugin;
import com.gnete.upbc.cashier.GnetePayRequest;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.gyf.immersionbar.ImmersionBar;
import com.helipay.sdk.minipay.api.MNApi;
import com.helipay.sdk.minipay.api.MNApiFailModel;
import com.helipay.sdk.minipay.api.MNApiSuccessModel;
import com.helipay.sdk.minipay.api.MNCallbackInterface;
import com.helipay.sdk.minipay.api.MNRequestParams;
import com.helipay.zsppay_lib.IPayListener;
import com.helipay.zsppay_lib.ZSPPayApi;
import com.helipay.zsppay_lib.ZSP_Param;
import com.sobot.chat.utils.FastClickUtils;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.MainActivity;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.depositcard.bean.DepositCardItemBean;
import com.yijiago.ecstore.depositcard.dialog.DepositCardSelectPopup;
import com.yijiago.ecstore.event.MainTabSelectEvent;
import com.yijiago.ecstore.event.PayEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.fragment.LoginBaseActivity;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.order.myorder.fragment.OrderFragment;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.bean2.PayGatewayListBean;
import com.yijiago.ecstore.pay.PaymentHelper;
import com.yijiago.ecstore.pay.bean.DeductInfo;
import com.yijiago.ecstore.pay.bean.InternalAmountInfo;
import com.yijiago.ecstore.pay.bean.PayFailResult;
import com.yijiago.ecstore.pay.bean.PromotionMsgBean;
import com.yijiago.ecstore.pay.dialog.PayPassDialog;
import com.yijiago.ecstore.pay.dialog.PayPassView;
import com.yijiago.ecstore.pay.model.LiansPaymentChannelVO;
import com.yijiago.ecstore.pay.model.LiansPaymentInfo;
import com.yijiago.ecstore.pay.model.PayGatewayInfo;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.cart.bean.CartAdSourceBean;
import com.yijiago.ecstore.platform.cart.bean.CartAdSourceItemBean;
import com.yijiago.ecstore.platform.cart.bean.PlusVipBean;
import com.yijiago.ecstore.platform.membercode.mode.PaymentChannelVO;
import com.yijiago.ecstore.platform.usercenter.fragment.OpenSuperVipFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting.SettingPayPasswordCodeFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting.SettingPayPasswordFragment;
import com.yijiago.ecstore.popup.PromptNew2Popup;
import com.yijiago.ecstore.popup.RechargePopup;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.H5WebPaymentFragment;
import com.yijiago.ecstore.utils.JsonHelper;
import com.yijiago.ecstore.utils.MD5Utils;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * @author : ZhuMing
 * @version : 1.0
 * @date : 2021/7/20 14:55
 * @description : 收银台 ( 订单支付 )
 */
public class PaymentFragment extends BaseFragment {

    public static final String EXTRA_ORDER_CODE_INFO = "orderCode";
    public static final String EXTRA_ORDER_MERCHANTLIST_INFO = "merchantList";

    @BindView(R.id.ly_container)
    View mContainerLy;
    @BindView(R.id.tv_amount_money)
    TextView mAmountMoneyTV;
    @BindView(R.id.ly_payment_timeout)
    TimerWidget mPaymentTimeoutLy;
    @BindView(R.id.rv_payment_channel_inner)
    RecyclerView mPaymentChannelInnerRV;
    @BindView(R.id.rv_payment_channel_inner_disabled)
    RecyclerView rv_payment_channel_inner_disabled;
    @BindView(R.id.rv_payment_channel_outer)
    RecyclerView mPaymentChannelOuterRV;
    @BindView(R.id.btn_payment)
    StateButton mPaymentBtn;
    @BindView(R.id.rv_payment_example)
    LinearLayout rvPaymentExample;
    @BindView(R.id.rl_inner_disabled)
    RelativeLayout rl_inner_disabled;

    @BindView(R.id.iv_plus_icon)
    ImageView iv_plus_icon;
    @BindView(R.id.rl_plus_vip_view)
    RelativeLayout rl_plus_vip_view;
    @BindView(R.id.iv_close_vip)
    ImageView iv_close_vip;
    @BindView(R.id.tv_open_plus_vip)
    TextView tv_open_plus_vip;

    //商品金额
    double amount;

    //总金额
    double needPayAmount;
    boolean isTimeEnd = false;

    //当前需要支付的金额相关
    InternalAmountInfo amountInfo;

    LiansPaymentChannelVO rebateBalanceChannelVO;

    LiansPaymentChannelVO electronicCardChannelVO;

    LiansPaymentChannelVO depositCardChannelVO;

    LiansPaymentChannelVO pointChannelVO;

    LiansPaymentChannelVO cashChannelVO;

    LiansPaymentChannelVO ccbChannelVO;

    LiansPaymentChannelVO vipChannelVO;

    //暂存一个临时内部支付，在点击的时候，暂不选中，在密码验证完成去调用内部支付数据的时候再选中
    LiansPaymentChannelVO selectLiansPaymentChannelVO;

    PaymentChannelInnerItemAdapter mPaymentChannelInnerAdapter;
    PaymentChannelOuterItemAdapter mPaymentChannelOuterAdapter;
    PaymentChannelInnerDisabledItemAdapter mPaymentChannelInnerDisabledAdapter;

    //外部支付方式
    PayGatewayListBean payGatewayListBean;
    //电子购物卡充值方式
    PayGatewayListBean payGatewayCardListBean;

    String orderCode;

    //电子购物卡充值弹窗
    RechargePopup mRechargePopup;

    DepositCardSelectPopup depositCardSelectPopup;

    ///选中的通用卡
    ArrayList<DepositCardItemBean.TykList> mSelectNumbersArr = new ArrayList<>();
    //通用卡需要扣除的金额
    double interTykAmount;
    private boolean isSetPwd = false;
    //是否需要外部支付
    private boolean isNeedOutPay = false;
    private PayPassDialog dialog;
    //单店铺的店铺信息，支付成功页面用
    private CheckoutBean.MerchantList mMerchantList;
    private String payAmount;//实付金额，支付成功页面用,改为订单金额
    private String needPayResultShowAmount;
    private PayPassView payViewPass;

    //添加一个隐藏webview来通过链接打开支付宝
    WebView webView;

    public static ISupportFragment newInstance(String orderCode) {
        PaymentFragment fragment = new PaymentFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE_INFO, orderCode);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static ISupportFragment newInstance(String orderCode, CheckoutBean.MerchantList merchantList) {
        PaymentFragment fragment = new PaymentFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE_INFO, orderCode);
        bundle.putParcelable(EXTRA_ORDER_MERCHANTLIST_INFO, merchantList);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_payment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f6fb)
                .init();

        if (!StringUtil.isEmpty(orderCode)) {
            getOrderInfoForResultNew(orderCode);
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        EventBus.getDefault().register(this);

        orderCode = getArguments().getString(EXTRA_ORDER_CODE_INFO);
        //可能为null
        mMerchantList = getArguments().getParcelable(EXTRA_ORDER_MERCHANTLIST_INFO);

        mPaymentChannelInnerAdapter = new PaymentChannelInnerItemAdapter(null);
        mPaymentChannelInnerAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.ly_recharge_tips:
                    showRechargePopup();
                    break;
            }
        });

        mPaymentChannelInnerDisabledAdapter = new PaymentChannelInnerDisabledItemAdapter(null);

        mPaymentChannelOuterAdapter = new PaymentChannelOuterItemAdapter(null);

        mPaymentChannelInnerRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_1_half)
                .colorResId(R.color.color_e8e8e8)
                .showFirstDivider()
                .build());
        mPaymentChannelInnerRV.setAdapter(mPaymentChannelInnerAdapter);

        rv_payment_channel_inner_disabled.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_1_half)
                .colorResId(R.color.color_e8e8e8)
                .showFirstDivider()
                .build());
        rv_payment_channel_inner_disabled.setAdapter(mPaymentChannelInnerDisabledAdapter);

        mPaymentChannelOuterRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_1_half)
                .colorResId(R.color.color_e8e8e8)
                .showFirstDivider()
                .build());
        mPaymentChannelOuterRV.setAdapter(mPaymentChannelOuterAdapter);

        initInnerPaymentChannel();
//        initOuterPaymentChannel();

        getOrderInfo(orderCode);
        getAdSource();

        webView = findViewById(R.id.for_alipay_web);
        //设置webView
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        // 设置可以访问文件
        webSettings.setAllowFileAccess(true);
        // 设置支持缩放
        webSettings.setBuiltInZoomControls(true);
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        // 使用localStorage则必须打开
        webSettings.setDomStorageEnabled(true);
        webSettings.setGeolocationEnabled(true);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                //使用WebView加载显示url
                try {
                    if ( url.startsWith("alipays://") ||
                            url.startsWith("upwrp://")) //其他自定义的scheme
                    {
                        DialogUtil.dismissYJGLoadingDialog();
                        startActivity(new Intent("android.intent.action.VIEW", Uri.parse(url)));

                        return true;
                    }
                } catch (Exception e) { //防止crash (如果手机上没有安装处理某个scheme开头的url的APP, 会导致crash)
                    DialogUtil.dismissYJGLoadingDialog();
                }

                view.loadUrl(url);
                return true;

            }

            @Override

            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                //设定加载开始的操作

            }
        });
    }

    private void getAdSource() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCartAdSourceCart("SHOPPING_CART_PAGE", "ShiliOldStreetPlus", "3")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result == null || result.getData() == null) {
                        return;
                    }
                    List<CartAdSourceBean.ShiliOldStreetPlus> ShiliOldStreetPlus = result.getData().getShiliOldStreetPlus();
                    if(ShiliOldStreetPlus != null && ShiliOldStreetPlus.size() > 0){
                        getMemberInfo();
                        String imageUrl = ShiliOldStreetPlus.get(0).getImageUrl();
                        Glide.with(getContext()).load(imageUrl).into(iv_plus_icon);
                        iv_close_vip.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                rl_plus_vip_view.setVisibility(View.GONE);
                            }
                        });
                        tv_open_plus_vip.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                start(new OpenSuperVipFragment());
                            }
                        });
                    }
                }, throwable -> {
                    Timber.e(throwable.getMessage());
                });
    }

    private void getMemberInfo() {
        Map<String, Object> options = new HashMap<>();
        String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("mobile", mobile);
        options.put("upgradeType", 3);
        RetrofitClient.getInstance().getNewApiService()
                .getMemberInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    boolean isPlus = false;
                    if(result != null && result.getData() != null){
                        List<PlusVipBean.Tags> tags = result.getData().getTags();
                        if(tags != null && tags.size() > 0){
                            for (PlusVipBean.Tags tagItem : tags) {
                                List<PlusVipBean.CustTag> custTag = tagItem.getCustTag();
                                if(custTag != null && custTag.size() > 0){
                                    for (PlusVipBean.CustTag custItem : custTag) {
                                        String key = custItem.getKey();
                                        if("SVIP".equals(key)){
                                            isPlus = true;
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if(!isPlus){
                        rl_plus_vip_view.setVisibility(View.VISIBLE);
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    ///最后的点击时间
    private long mLastTouchTime = 0;

    @OnClick({R.id.iv_goback, R.id.btn_payment})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                startWithPop(OrderFragment.newInstance(OrderFragment.TYPE_ALL, false));
                break;
            case R.id.btn_payment:
                //防止点快多次提交
                long time = System.currentTimeMillis();
                if(time - mLastTouchTime < 2000){
                    return;
                }
                mLastTouchTime = time;
                if (isTimeEnd) {
                    startWithPop(new OrderFragment());
                } else {
                    doPayment();
                }
                break;
        }
    }

    //支付回调
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayEvent(PayEvent event) {
        if (!PaymentHelper.getInstance().isRecharge()) {
            switch (event.getType()) {
                case PayEvent.TYPE_PAY_SUCCESS:
                    showToast("支付成功");
                    startWithPop(PaymentResultFragment.newInstance(orderCode, mMerchantList, payAmount));
                    break;
                case PayEvent.TYPE_PAY_FAIL:
                    //cancelOrder();
                    showToast("支付失败");
                    break;
                case PayEvent.TYPE_PAY_CANCEL:
                    EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_MINE));
                    startWithPopTo(OrderFragment.newInstance(OrderFragment.TYPE_ALL, false), MainFragment.class, false);
                    showToast("支付取消");
                    break;
            }
        }
    }

    @Override
    public void onDestroy() {
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }

    private void doPayment() {
        createOrder();
    }

    /**
     * 创建普通订单
     */
    @SuppressLint("CheckResult")
    private void createOrder() {
        if (rebateBalanceChannelVO.isChoice() || depositCardChannelVO.isChoice() || electronicCardChannelVO.isChoice() || pointChannelVO.isChoice() || cashChannelVO.isChoice() || ccbChannelVO.isChoice() || vipChannelVO.isChoice()) {
            if (isNeedOutPay) {
                final PaymentChannelVO choiceOuterChannel = mPaymentChannelOuterAdapter.getChoiceOuterChannel();
                if (choiceOuterChannel != null) {
                    getPaymentInfoByChannel();
                } else {
                    showToast("请选择支付方式");
                }
            } else {
                getPaymentInfoByChannel();
            }
        } else {
            final PaymentChannelVO choiceOuterChannel = mPaymentChannelOuterAdapter.getChoiceOuterChannel();
            if (choiceOuterChannel != null) {
                getPaymentInfoByChannel();
            } else {
                showToast("请选择支付方式");
            }
        }
    }

    String choiceOuterAppId = "";
    @SuppressLint("CheckResult")
    private void getPaymentInfoByChannel() {
        /*if(PaymentHelper.TYPE_YIN_LIAN){
            if(rvPaymentExample != null && rvPaymentExample.getVisibility() == View.VISIBLE){
                getPaymentInfoByChannelAbroad();
            }else {
                getPaymentInfoByChannelNew();
            }
            return;
        }*/

        DialogUtil.showYJGLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();

        List<DeductInfo> deductInfo = new ArrayList<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());

        final PaymentChannelVO choiceOuterChannel = mPaymentChannelOuterAdapter.getChoiceOuterChannel();
        if (choiceOuterChannel != null) {
            long paymentConfigId = choiceOuterChannel.getPaymentConfigId();
            options.put("paymentConfigId", paymentConfigId);
            options.put("screen", choiceOuterChannel.getPaymentGateway());
            choiceOuterAppId = choiceOuterChannel.getApp_id();
        }

        options.put("orderCode", orderCode);
        options.put("platformId", 0);
        options.put("lang", "zh_CN");
        options.put("platform", "1");
        options.put("promotionId", "");
        options.put("needOrder", 0);
        if (amountInfo != null) {
            options.put("payAmount", amountInfo.getOutPay());
        }
        if (rebateBalanceChannelVO.isChoice()) {
            options.put("frontDeductType", 98);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (electronicCardChannelVO.isChoice()) {
            options.put("frontDeductType", 93);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (depositCardChannelVO.isChoice()) {
            options.put("frontDeductType", 3);
            //通用卡方式二，用后台计算的金额
            deductInfo = TYKDeductInfo;
            /*//通用卡方式一，传总金额时，自己计算金额
            for (int i = 0; i < mSelectNumbersArr.size(); i++) {
                DepositCardItemBean.TykList model = mSelectNumbersArr.get(i);
                //保留两位小数
                String amount = zHuan(Double.valueOf(model.deductAmount));
                deductInfo.add(new DeductInfo(model.getTrack(), Double.valueOf(amount)));

                *//*DepositCardItemBean.TykList model = mSelectNumbersArr.get(i);
                //通用卡精度问题（金额传给服务器的时候，保留两位小数，不四舍五入）
                DecimalFormat formater = new DecimalFormat();
                formater.setMaximumFractionDigits(2);
                formater.setGroupingSize(0);
                formater.setRoundingMode(RoundingMode.FLOOR);
                String amount = formater.format(Double.valueOf(model.deductAmount));
                deductInfo.add(new DeductInfo(model.getTrack(), Double.valueOf(amount)));*//*
            }*/
        } else if (pointChannelVO.isChoice()) {
            options.put("frontDeductType", 92);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (cashChannelVO.isChoice()) {
            options.put("frontDeductType", 99);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (ccbChannelVO.isChoice()) {
            options.put("frontDeductType", 100);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (vipChannelVO.isChoice()) {
            options.put("frontDeductType", 101);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        }
        options.put("deductInfoList", deductInfo);
        options.put("isDeductPackingFee", isDeductPackingFee);

        PaymentHelper.getInstance().setIsRecharge(false);

        if(PaymentChannelVO.TYPE_DD_YL_WE_CHAT.equals(choiceOuterAppId) || PaymentChannelVO.TYPE_BFZ_YL_WE_CHAT.equals(choiceOuterAppId)){
            //订单-银联-微信
            DialogUtil.dismissYJGLoadingDialog();
            options.put("ut", AccountHelper.getInstance().getToken());
            checkoutCmbWXPay(options);
        }else {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .createPay(options)
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        //ToastUtil.alert(getContext(),resultBean);
                        DialogUtil.dismissYJGLoadingDialog();
                        if (result != null && result.contains("errorMessage")) {
                            final PayFailResult payFailResult = JsonHelper.parseJson2Obj(result, PayFailResult.class);
                            if (payFailResult != null && payFailResult.getErrorMessage() != null) {
                                showToast(payFailResult.getErrorMessage());
                            }
                            return;
                        }
                        if (choiceOuterChannel != null) {
                            if(PaymentChannelVO.TYPE_ALI_PAY.equals(choiceOuterAppId) ||PaymentChannelVO.TYPE_WE_CHAT.equals(choiceOuterAppId) ||
                                    PaymentChannelVO.TYPE_CMB_PAY.equals(choiceOuterAppId) || PaymentChannelVO.TYPE_CCB_PAY.equals(choiceOuterAppId)){
                                PaymentHelper.getInstance().paymentByChannel(choiceOuterAppId, result, getActivity(), false);
                            }else if(PaymentChannelVO.TYPE_DD_YL_ALI_PAY.equals(choiceOuterAppId) ||PaymentChannelVO.TYPE_DD_YL_YSF.equals(choiceOuterAppId)
                                    || PaymentChannelVO.TYPE_BFZ_YL_ALI_PAY.equals(choiceOuterAppId) ||PaymentChannelVO.TYPE_BFZ_YL_YSF.equals(choiceOuterAppId)
                                    ||PaymentChannelVO.TYPE_BFZ_HLB_ZFB.equals(choiceOuterAppId) ||PaymentChannelVO.TYPE_BFZ_HLB_WX.equals(choiceOuterAppId)){
                                JSONObject jsonObject = JSONObject.parseObject(result);
                                JSONObject dataJSON = jsonObject.getJSONObject("data");
                                JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                                String od = paymentMessageJSON.getString("mweb_url");
                                String paymentMessage = dataJSON.getString("paymentMessage");
                                if(PaymentChannelVO.TYPE_BFZ_HLB_ZFB.equals(choiceOuterAppId)){//合利宝支付宝
                                    String payInfo = paymentMessageJSON.getString("payInfo");
                                    payZSP(payInfo);
                                    return;
                                }
                                if(PaymentChannelVO.TYPE_BFZ_HLB_WX.equals(choiceOuterAppId)){//合利宝微信
                                    String payInfo = paymentMessageJSON.getString("payInfo");
                                    payWeiXIN(payInfo);
                                    return;
                                }
                                //webView.loadUrl(od);
                                //start(H5WebPaymentFragment.getInstance(od));
                                if(PaymentChannelVO.TYPE_DD_YL_ALI_PAY.equals(choiceOuterAppId) || PaymentChannelVO.TYPE_BFZ_YL_ALI_PAY.equals(choiceOuterAppId)) {
                                    if (AppUtil.isAliPayInstalled(getContext())) {
                                        //webView.loadUrl(od);
                                        checkoutZFBOrderPay(paymentMessage);
                                    } else {
                                        showToast("请先安装支付宝");
                                        //start(H5WebPaymentFragment.getInstance(od));
                                    }
                                }
                                if(PaymentChannelVO.TYPE_DD_YL_YSF.equals(choiceOuterAppId) || PaymentChannelVO.TYPE_BFZ_YL_YSF.equals(choiceOuterAppId)) {
                                    if (AppUtil.isUnionPayInstalled(getContext())) {
                                        //webView.loadUrl(od);
                                        checkoutYSFOrderPay(paymentMessage);
                                    } else {
                                        showToast("请先安装云闪付APP");
                                        //start(H5WebPaymentFragment.getInstance(od));
                                    }
                                }
                            }else if(PaymentChannelVO.TYPE_KJ_YL_ALI_PAY.equals(choiceOuterAppId) ||PaymentChannelVO.TYPE_KJ_YL_WE_CHAT.equals(choiceOuterAppId)){
                                JSONObject jsonObject = JSONObject.parseObject(result);
                                JSONObject dataJSON = jsonObject.getJSONObject("data");
                                JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                                String chnlUrl = paymentMessageJSON.getString("chnlUrl");
                                if(PaymentChannelVO.TYPE_KJ_YL_WE_CHAT.equals(choiceOuterAppId)){
                                    //跨境购银联微信支付
                                    checkoutCmbWXAbroadPay(chnlUrl);
                                }else if(PaymentChannelVO.TYPE_KJ_YL_ALI_PAY.equals(choiceOuterAppId)){
                                    checkoutZFBAbroadPay(chnlUrl);
                                }
                            }
                        } else {
                            if (result.contains("成功")) {
                                showToast("支付成功");
                                startWithPop(PaymentResultFragment.newInstance(orderCode, mMerchantList, needPayResultShowAmount));
                            }
                        }
                    }, throwable -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        showToast(throwable.getMessage());
                    });
        }
    }

    public void payWeiXIN(String sdkInfo){
        MNRequestParams params = new MNRequestParams();
        params.setPayInfo(sdkInfo);
        MNApi.INSTANCE.startPay(getContext(), params, new MNCallbackInterface() {
            @Override
            public void onSuccess(MNApiSuccessModel resultModel) {
            }

            @Override
            public void onFailure(MNApiFailModel error) {
            }
        });
    }

    public void payZSP(String sdkInfo){
        ZSP_Param param = new ZSP_Param(sdkInfo);
        param.setBackgroundColor(Color.WHITE); // 暂不支持透明色
        param.isAutoClose(); // 默认自动关闭
        param.setShowTime(10000L); // web页面显示时间
        param.setPro(true); // 是否生产环境
        param.setNeedPage(false); // 是否需要web页面
        param.setSdkInfo(sdkInfo); // 后端获取的信息
        ZSPPayApi.INSTANCE.startPay(getContext(), param, new IPayListener() {
            @Override
            public void onPageOpen() {
            }

            @Override
            public void onPageClose() {
            }

            @Override
            public void onSuccess(Object t) {
            }

            @Override
            public void onFail(String code, String desc) {
                Toast.makeText(getContext(), "code:" + code + " desc:" + desc, Toast.LENGTH_SHORT).show();
            }
        });
    }

    //银联支付
    @SuppressLint("CheckResult")
    private void getPaymentInfoByChannelNew() {
        //DialogUtil.showYJGLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();

        List<DeductInfo> deductInfo = new ArrayList<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());

        final PaymentChannelVO choiceOuterChannel = mPaymentChannelOuterAdapter.getChoiceOuterChannel();
        String appId = "";
        if (choiceOuterChannel != null) {
            long paymentConfigId = choiceOuterChannel.getPaymentConfigId();
            options.put("paymentConfigId", paymentConfigId);
            options.put("screen", choiceOuterChannel.getPaymentGateway());
            appId = choiceOuterChannel.getApp_id();
        }

        options.put("orderCode", orderCode);
        options.put("platformId", 0);
        options.put("lang", "zh_CN");
        options.put("platform", "1");
        options.put("promotionId", "");
        options.put("needOrder", 0);
        if (amountInfo != null) {
            options.put("payAmount", amountInfo.getOutPay());
        }
        if (rebateBalanceChannelVO.isChoice()) {
            options.put("frontDeductType", 98);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (electronicCardChannelVO.isChoice()) {
            options.put("frontDeductType", 93);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (depositCardChannelVO.isChoice()) {
            options.put("frontDeductType", 3);
            //通用卡方式二，用后台计算的金额
            deductInfo = TYKDeductInfo;
            /*//通用卡方式一，传总金额时，自己计算金额
            for (int i = 0; i < mSelectNumbersArr.size(); i++) {
                DepositCardItemBean.TykList model = mSelectNumbersArr.get(i);
                //保留两位小数
                String amount = zHuan(Double.valueOf(model.deductAmount));
                deductInfo.add(new DeductInfo(model.getTrack(), Double.valueOf(amount)));

                *//*DepositCardItemBean.TykList model = mSelectNumbersArr.get(i);
                //通用卡精度问题（金额传给服务器的时候，保留两位小数，不四舍五入）
                DecimalFormat formater = new DecimalFormat();
                formater.setMaximumFractionDigits(2);
                formater.setGroupingSize(0);
                formater.setRoundingMode(RoundingMode.FLOOR);
                String amount = formater.format(Double.valueOf(model.deductAmount));
                deductInfo.add(new DeductInfo(model.getTrack(), Double.valueOf(amount)));*//*
            }*/
        } else if (pointChannelVO.isChoice()) {
            options.put("frontDeductType", 92);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (cashChannelVO.isChoice()) {
            options.put("frontDeductType", 99);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (vipChannelVO.isChoice()) {
            options.put("frontDeductType", 101);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        }
        if(!deductInfo.isEmpty()){
            options.put("deductInfoList", deductInfo);
        }

        if("wxpayApp".equals(appId)){
            //银联微信支付
            DialogUtil.dismissYJGLoadingDialog();
            options.put("ut", AccountHelper.getInstance().getToken());
            checkoutCmbWXPay(options);
        }else/* if("alipayApp".equals(appId) || "flashPayment".equals(appId)) */{

            RetrofitClient.getInstance()
                    .getNewApiService()
                    .createPay(options)
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        //ToastUtil.alert(getContext(),resultBean);
                        DialogUtil.dismissYJGLoadingDialog();
                        if (result != null && result.contains("errorMessage")) {
                            final PayFailResult payFailResult = JsonHelper.parseJson2Obj(result, PayFailResult.class);
                            if (payFailResult != null && payFailResult.getErrorMessage() != null) {
                                showToast(payFailResult.getErrorMessage());
                            }
                            return;
                        }
                        if (choiceOuterChannel != null) {
                            /*String app_Id = choiceOuterChannel.getApp_id();
                            PaymentHelper.getInstance().paymentByChannel(app_Id, result, getActivity(), false);*/
                            JSONObject jsonObject = JSONObject.parseObject(result);
                            JSONObject dataJSON = jsonObject.getJSONObject("data");
                            JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                            String od = paymentMessageJSON.getString("mweb_url");
                            webView.loadUrl(od);
                        } else {
                            if (result.contains("成功")) {
                                showToast("支付成功");
                                startWithPop(PaymentResultFragment.newInstance(orderCode, mMerchantList, needPayResultShowAmount));
                            }
                        }
                    }, throwable -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        showToast(throwable.getMessage());
                    });
        }
    }

    //银联跨境购支付
    @SuppressLint("CheckResult")
    private void getPaymentInfoByChannelAbroad() {
        DialogUtil.showYJGLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();

        List<DeductInfo> deductInfo = new ArrayList<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());

        final PaymentChannelVO choiceOuterChannel = mPaymentChannelOuterAdapter.getChoiceOuterChannel();
        String appId = "";
        if (choiceOuterChannel != null) {
            long paymentConfigId = choiceOuterChannel.getPaymentConfigId();
            options.put("paymentConfigId", paymentConfigId);
            options.put("screen", choiceOuterChannel.getPaymentGateway());
            appId = choiceOuterChannel.getApp_id();
        }

        options.put("orderCode", orderCode);
        options.put("platformId", 0);
        options.put("lang", "zh_CN");
        options.put("platform", "1");
        options.put("promotionId", "");
        options.put("needOrder", 0);
        if (amountInfo != null) {
            options.put("payAmount", amountInfo.getOutPay());
        }
        if (rebateBalanceChannelVO.isChoice()) {
            options.put("frontDeductType", 98);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (electronicCardChannelVO.isChoice()) {
            options.put("frontDeductType", 93);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (depositCardChannelVO.isChoice()) {
            options.put("frontDeductType", 3);
            //通用卡方式二，用后台计算的金额
            deductInfo = TYKDeductInfo;
            /*//通用卡方式一，传总金额时，自己计算金额
            for (int i = 0; i < mSelectNumbersArr.size(); i++) {
                DepositCardItemBean.TykList model = mSelectNumbersArr.get(i);
                //保留两位小数
                String amount = zHuan(Double.valueOf(model.deductAmount));
                deductInfo.add(new DeductInfo(model.getTrack(), Double.valueOf(amount)));

                *//*DepositCardItemBean.TykList model = mSelectNumbersArr.get(i);
                //通用卡精度问题（金额传给服务器的时候，保留两位小数，不四舍五入）
                DecimalFormat formater = new DecimalFormat();
                formater.setMaximumFractionDigits(2);
                formater.setGroupingSize(0);
                formater.setRoundingMode(RoundingMode.FLOOR);
                String amount = formater.format(Double.valueOf(model.deductAmount));
                deductInfo.add(new DeductInfo(model.getTrack(), Double.valueOf(amount)));*//*
            }*/
        } else if (pointChannelVO.isChoice()) {
            options.put("frontDeductType", 92);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (cashChannelVO.isChoice()) {
            options.put("frontDeductType", 99);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        } else if (vipChannelVO.isChoice()) {
            options.put("frontDeductType", 101);
            deductInfo.add(new DeductInfo("", amountInfo.getInterPay()));
        }
        if(!deductInfo.isEmpty()){
            options.put("deductInfoList", deductInfo);
        }

        String finalAppId = appId;
        RetrofitClient.getInstance()
                .getNewApiService()
                .createPay(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    //ToastUtil.alert(getContext(),resultBean);
                    DialogUtil.dismissYJGLoadingDialog();
                    if (result != null && result.contains("errorMessage")) {
                        final PayFailResult payFailResult = JsonHelper.parseJson2Obj(result, PayFailResult.class);
                        if (payFailResult != null && payFailResult.getErrorMessage() != null) {
                            showToast(payFailResult.getErrorMessage());
                        }
                        return;
                    }
                    if (choiceOuterChannel != null) {
                            /*String app_Id = choiceOuterChannel.getApp_id();
                            PaymentHelper.getInstance().paymentByChannel(app_Id, result, getActivity(), false);*/
                        JSONObject jsonObject = JSONObject.parseObject(result);
                        JSONObject dataJSON = jsonObject.getJSONObject("data");
                        JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                        String chnlUrl = paymentMessageJSON.getString("chnlUrl");
                        if("wxpayApp".equals(finalAppId)){
                            //跨境购银联微信支付
                            checkoutCmbWXAbroadPay(chnlUrl);
                        }else if("alipayApp".equals(finalAppId)){
                            checkoutZFBAbroadPay(chnlUrl);
                        }
                    } else {
                        if (result.contains("成功")) {
                            showToast("支付成功");
                            startWithPop(PaymentResultFragment.newInstance(orderCode, mMerchantList, needPayResultShowAmount));
                        }
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    showToast(throwable.getMessage());
                });
    }

    private void checkoutCmbWXPay(Map<String, Object> options){
        String resData = JSON.toJSONString(options, SerializerFeature.WriteMapNullValue);
        Log.v("sasasassaa","=="+resData);
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(getContext(), appId);

        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = "gh_2bdd4e3d12f4"; // 填小程序原始id
        req.path = "pages/expand/pages/h5Payment/index?unionPay="+resData;                  ////拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
        req.miniprogramType = Constant.isOnline() ? WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE : WXLaunchMiniProgram.Req.MINIPROGRAM_TYPE_PREVIEW;
        /**
         * 如果是华为手机并且Android版本大于10.0以上,需要连续调用两次openWXApp方法,才可唤起小程序,
         * 这是华为Android10手机对微信的bug,或者说微信对华为Android的bug,
         * 我们只能暂时这样处理
         */
        if (isEMUI() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            api.openWXApp();
            api.openWXApp();
        }
        api.sendReq(req);
    }

    /**
     * 是否是华为手机
     */
    public static boolean isEMUI() {
        String manufacturer = Build.MANUFACTURER;
        if ("HUAWEI".equalsIgnoreCase(manufacturer)) {
            return true;
        }
        return false;
    }

    private void checkoutCmbWXAbroadPay(String chnlUrl){
        GnetePayConfig.builder().createWXAPI(getContext(), Constant.sdk.tencent.WE_CHAT_APP_ID);
        GnetePayRequest payRequest = new GnetePayRequest();
        payRequest.chnlUrl = chnlUrl;
        payRequest.payChannel = GnetePayChannel.WXPAY;    // 微信支付渠道
        GnetePayPlugin.sendPayRequest(getContext(), payRequest);
    }

    private void checkoutZFBAbroadPay(String chnlUrl){
        GnetePayRequest payRequest = new GnetePayRequest();
        payRequest.chnlUrl = chnlUrl;
        payRequest.payChannel = GnetePayChannel.ALIPAY;    // 支付宝支付渠道
        GnetePayPlugin.sendPayRequest(getContext(), payRequest);
    }

    private void checkoutZFBOrderPay(String appPayRequest){
        UnifyPayRequest msg = new UnifyPayRequest();
        msg.payChannel = UnifyPayRequest.CHANNEL_ALIPAY_MINI_PROGRAM;
        msg.payData = appPayRequest;
        UnifyPayPlugin.getInstance(getContext()).sendPayRequest(msg);
    }

    private void checkoutYSFOrderPay(String appPayRequest){
        String tn = "空";
        try {
            JSONObject jsonObject = JSONObject.parseObject(appPayRequest);
            tn = jsonObject.getString("tn");
        } catch (Exception e1) {
            e1.printStackTrace();
        }
        //UPPayAssistEx.startPay (getContext(), null, null, tn, "00");
        Log.d("test","云闪付支付 tn = " + tn);
    }

    //获取支付信息
    @SuppressLint("CheckResult")
    private void getOrderInfoForResultNew(String orderCode) {
        //choiceOuterAppId有值，代表选择了一种支付方式开始支付了
        if(PaymentChannelVO.TYPE_DD_YL_ALI_PAY.equals(choiceOuterAppId) ||
                PaymentChannelVO.TYPE_DD_YL_YSF.equals(choiceOuterAppId) ||
                PaymentChannelVO.TYPE_KJ_YL_ALI_PAY.equals(choiceOuterAppId) ||
                PaymentChannelVO.TYPE_KJ_YL_WE_CHAT.equals(choiceOuterAppId) ||
                PaymentChannelVO.TYPE_DD_YL_WE_CHAT.equals(choiceOuterAppId)||
                PaymentChannelVO.TYPE_BFZ_YL_YSF.equals(choiceOuterAppId) ||
                PaymentChannelVO.TYPE_BFZ_YL_ALI_PAY.equals(choiceOuterAppId) ||
                PaymentChannelVO.TYPE_BFZ_YL_WE_CHAT.equals(choiceOuterAppId) ||
                PaymentChannelVO.TYPE_BFZ_HLB_ZFB.equals(choiceOuterAppId)){
        Map<String, Object> options = new HashMap<>();
        options.put("orderCode", orderCode);
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryPayStatus(options)
                //.map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(payResult -> {
                    if(payResult.getData() != null){
                        if(payResult.getData().getPayStatus() == 2){
                            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS));
                        } else if(payResult.getData().getPayStatus() == 1){
                            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_CANCEL));
                        } else if(payResult.getData().getPayStatus() == 3){
                            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_FAIL));
                        }
                    }else {
                        EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_CANCEL));
                    }
                }, throwable -> {
                    showToast(throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
        }

    }

    //获取支付信息
    @SuppressLint("CheckResult")
    private void getOrderInfoForResult(String orderCode) {

        final String paymentChannel = PaymentHelper.getInstance().getPaymentChannel();
        if (PaymentChannelVO.TYPE_CMB_PAY.equalsIgnoreCase(paymentChannel)
                && !PaymentHelper.getInstance().isPaymentFinish()) {

            RetrofitClient.getInstance()
                    .getNewApiService()
                    .queryPayOrder(orderCode)
                    .map(new ResultCodeTransformFunction<>())
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(payResult -> {
                        //支付成功
                        if (payResult != null && !payResult.isEmpty()) {
                            if (payResult.get(0).getPayStatus() == 2) {
                                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS));
                            } else if (payResult.get(0).getPayStatus() == 3) {
                                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_FAIL));
                            }
                        }
                    }, throwable -> {
                        showToast(throwable.getMessage());
                        Timber.e(throwable, throwable.getMessage());
                    });
        }

    }

    OrderListBean.Data payDetailsBean;
    private double orderDeliveryFee;
    //获取支付信息
    @SuppressLint("CheckResult")
    private void getOrderInfo(String orderCode) {

        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fpsc");
        options.put("orderCode", orderCode);
        options.put("platformId", 3);

        RetrofitClient.getInstance()
                .getNewApiService()
                .getOrderDetails(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(payDetailsBean -> {
                    this.payDetailsBean = payDetailsBean;
                    this.orderDeliveryFee = payDetailsBean.getOrderDeliveryFee();
                    bindInfo(payDetailsBean);
                    /*if (payDetailsBean.getProductOperateType().getOperateType() != 2) {

                        findViewById(R.id.rv_payment_channel_linear).setVisibility(View.VISIBLE);
                    } else {
                        findViewById(R.id.rv_payment_channel_linear).setVisibility(View.GONE);
                    }*/

                    initOuterPaymentChannel(payDetailsBean);


                }, throwable -> {
                    showToast(throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    private void bindInfo(OrderListBean.Data payDetailsBean) {
        double needPayAmount = payDetailsBean.getNeedPaymentAmount();
        this.needPayAmount = needPayAmount;
        double amount = payDetailsBean.getOrderAmount();
        this.amount = amount;
        needPayResultShowAmount = PriceUtils.formatPrice(needPayAmount).toString();
        mAmountMoneyTV.setText(getPrice("" + StringUtil.getPrice(needPayAmount)));
        mPaymentTimeoutLy.start(payDetailsBean.getCountDownSeconds() * 1000);
        mPaymentTimeoutLy.setOnCountdownEndListener(new TimerWidget.OnCountdownEndListener() {
            @Override
            public void onEnd(TimerWidget cv) {
                isTimeEnd = true;
                mPaymentBtn.setText("跳转订单列表");
                cancelOrder();
                startWithPop(new OrderFragment());
            }
        });
        mPaymentBtn.setText("支付剩余金额" + PriceUtils.formatPrice(needPayAmount) + "元");
        //订单实付金额，支付成功页面展示用
        payAmount = PriceUtils.formatPrice(needPayAmount).toString();

        //1代表支付这种支付方式
        rebateBalanceChannelVO.setDisable(payDetailsBean.getIsFlqPay() == 0);
        electronicCardChannelVO.setDisable(payDetailsBean.getIsCardPay() == 0);
        depositCardChannelVO.setDisable(payDetailsBean.getIsTykPay() == 0);
        pointChannelVO.setDisable(payDetailsBean.getIsPointPay() == 0);
        cashChannelVO.setDisable(payDetailsBean.getIsNewCouponPay() == 0);
        vipChannelVO.setDisable(payDetailsBean.getIsKowloonPay() == 0);
        ccbChannelVO.setDisable(payDetailsBean.getIsCcbPay() == 0);

        /*List paymentChannelInnerItems = new ArrayList<LiansPaymentChannelVO>();
        List paymentChannelInnerDisabledItems = new ArrayList<LiansPaymentChannelVO>();
        if(payDetailsBean.getIsFlqPay() == 1){
            paymentChannelInnerItems.add(rebateBalanceChannelVO);
        }else {
            paymentChannelInnerDisabledItems.add(rebateBalanceChannelVO);
        }
        if(payDetailsBean.getIsCardPay() == 1){
            paymentChannelInnerItems.add(electronicCardChannelVO);
        }else {
            paymentChannelInnerDisabledItems.add(electronicCardChannelVO);
        }
        if(payDetailsBean.getIsTykPay() == 1){
            paymentChannelInnerItems.add(depositCardChannelVO);
        }else {
            paymentChannelInnerDisabledItems.add(depositCardChannelVO);
        }
        if(payDetailsBean.getIsPointPay() == 1){
            paymentChannelInnerItems.add(pointChannelVO);
        }else {
            paymentChannelInnerDisabledItems.add(pointChannelVO);
        }
        if(payDetailsBean.getIsNewCouponPay() == 1){
            paymentChannelInnerItems.add(cashChannelVO);
        }else {
            paymentChannelInnerDisabledItems.add(cashChannelVO);
        }
        if(payDetailsBean.getIsCcbPay() == 1){
            paymentChannelInnerItems.add(ccbChannelVO);
        }else {
            paymentChannelInnerDisabledItems.add(ccbChannelVO);
        }
        mPaymentChannelInnerAdapter.setNewData(paymentChannelInnerItems);
        mPaymentChannelInnerDisabledAdapter.setNewData(paymentChannelInnerDisabledItems);
        if(!paymentChannelInnerDisabledItems.isEmpty()){
            rl_inner_disabled.setVisibility(View.VISIBLE);
            rv_payment_channel_inner_disabled.setAlpha(0.6f);
        }*/

        // 0：到家商家1：实物类商家2：跨境购商家3：服务类商家4：全平台
        //if (payDetailsBean.getProductOperateType().getOperateType() != 2) {
        //获取内部支付信息
        getInnerInfo(payDetailsBean);
        //}

    }

    @SuppressLint("CheckResult")
    private void getInnerInfo(OrderListBean.Data payDetailsBean) {
        DialogUtil.showYJGLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();
        options.put("tid", orderCode);
        options.put("amount", amount);
        options.put("needPayAmount", needPayAmount);
        options.put("orderDeliveryFee", orderDeliveryFee);

        options.put("isFlqPay", payDetailsBean.getIsFlqPay());
        options.put("isNewCouponPay", payDetailsBean.getIsNewCouponPay());
        options.put("isPointPay", payDetailsBean.getIsPointPay());
        options.put("isTykPay", payDetailsBean.getIsTykPay());
        options.put("isCardPay", payDetailsBean.getIsCardPay());
        options.put("isKowloonPay", payDetailsBean.getIsKowloonPay());
        options.put("isDeductPackingFee", payDetailsBean.getIsDeductPackingFee());

        RetrofitClient.getInstance()
                .getNewApiService()
                .getPaymentDetailSec(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    amountInfo = result;
                    changeInnerInfo(result, payDetailsBean);
                    //getTradeSumInfoWithPaymentChannel(result);
                }, throwable -> {
                    showToast(throwable.getMessage());
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    //后台返回的通用卡数据（包含卡号和每张卡扣除的金额）
    List<DeductInfo> TYKDeductInfo;

    private int isDeductPackingFee;//取勾选一种内部支付后返回的值
    @SuppressLint("CheckResult")
    private void getInnerInfoIsChecked() {
        DialogUtil.showYJGLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();
        options.put("tid", orderCode);
        options.put("amount", amount);
        options.put("needPayAmount", needPayAmount);

        if (rebateBalanceChannelVO.isChoice()) {
            options.put("type", "FLQ");
        } else if (electronicCardChannelVO.isChoice()) {
            options.put("type", "YE");
        } else if (depositCardChannelVO.isChoice()) {
            options.put("type", "TYK");
            /*//通用卡方式一，传总金额
            //保留两位小数，处理精度问题
            String amount = zHuan(interTykAmount);
            options.put("interTykAmount", Double.valueOf(amount));*/

            //通用卡方式二，传卡号，后台计算金额
            List<String> cardNos = new ArrayList<>();
            for (int i = 0; i < mSelectNumbersArr.size(); i++) {
                DepositCardItemBean.TykList model = mSelectNumbersArr.get(i);
                cardNos.add(model.getTrack());
            }
            options.put("cardNo", cardNos);
        } else if (pointChannelVO.isChoice()) {
            options.put("type", "JF");
        } else if (cashChannelVO.isChoice()) {
            options.put("type", "99");
        } else if (ccbChannelVO.isChoice()) {
            options.put("type", "100");
        } else if (vipChannelVO.isChoice()) {
            options.put("type", "101");
        }

        options.put("isFlqPay", payDetailsBean.getIsFlqPay());
        options.put("isNewCouponPay", payDetailsBean.getIsNewCouponPay());
        options.put("isPointPay", payDetailsBean.getIsPointPay());
        options.put("isTykPay", payDetailsBean.getIsTykPay());
        options.put("isCardPay", payDetailsBean.getIsCardPay());
        options.put("isKowloonPay", payDetailsBean.getIsKowloonPay());
        options.put("isDeductPackingFee", payDetailsBean.getIsDeductPackingFee());
        options.put("orderDeliveryFee", orderDeliveryFee);

        RetrofitClient.getInstance()
                .getNewApiService()
                .getPaymentDetailSec(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    isDeductPackingFee = result.getIsDeductPackingFee();
                    amountInfo = result;
                    TYKDeductInfo = result.getDeductInfoList();
                    if(TYKDeductInfo != null && !TYKDeductInfo.isEmpty()){
                        for(int i=0;i<TYKDeductInfo.size();i++){
                            TYKDeductInfo.get(i).setPayCode(mSelectNumbersArr.get(i).getPayCode());
                        }
                    }
                    changeInnerInfo(result, null);
                }, throwable -> {
                    showToast(throwable.getMessage());
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    @SuppressLint("CheckResult")
    private void cancelOrder() {
        Map<String, Object> options = new HashMap<>();
        options.put("orderCanceOperateType", "0");
        options.put("orderCancelReasonId", "4");
        options.put("orderCsCancelReason", "");
        options.put("platformId", 3);
        if (!TextUtils.isEmpty(orderCode)) {
            options.put("orderCode", orderCode);
        }
        RetrofitClient.getInstance().getNewApiService()
                .cancelOrder(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    //更新内部支付显示金额
    public void changeInnerInfo(InternalAmountInfo internalAmountInfo, OrderListBean.Data payDetailsBean) {
        rebateBalanceChannelVO.setBalance(internalAmountInfo.getTotalFlq());
        rebateBalanceChannelVO.setAvailableAmount(internalAmountInfo.getCanUseFlq());
        rebateBalanceChannelVO.setChoice(rebateBalanceChannelVO.isChoice());

        electronicCardChannelVO.setBalance(internalAmountInfo.getTotalYe());
        electronicCardChannelVO.setAvailableAmount(internalAmountInfo.getCanUseYe());
        electronicCardChannelVO.setChoice(electronicCardChannelVO.isChoice());

        depositCardChannelVO.setBalance(internalAmountInfo.getTotalTyk());
        depositCardChannelVO.setAvailableAmount(internalAmountInfo.getCanUseTyk());
        depositCardChannelVO.setChoice(depositCardChannelVO.isChoice());

        pointChannelVO.setBalance(internalAmountInfo.getTotalJf());
        pointChannelVO.setAvailableAmount(internalAmountInfo.getCanUseJf());
        pointChannelVO.setPoint(internalAmountInfo.getCanUseJfAmount());
        pointChannelVO.setChoice(pointChannelVO.isChoice());

        cashChannelVO.setBalance(internalAmountInfo.getTotalXjq());
        cashChannelVO.setAvailableAmount(internalAmountInfo.getCanUseXjq());
        cashChannelVO.setChoice(cashChannelVO.isChoice());

        vipChannelVO.setBalance(internalAmountInfo.getTotalVipCoupon());
        vipChannelVO.setAvailableAmount(internalAmountInfo.getCanUseVipCoupon());
        vipChannelVO.setChoice(vipChannelVO.isChoice());

        ccbChannelVO.setBalance(internalAmountInfo.getTotalCcbCoupon());
        ccbChannelVO.setAvailableAmount(internalAmountInfo.getCanUseCcbCoupon());
        ccbChannelVO.setChoice(ccbChannelVO.isChoice());

        if(payDetailsBean != null) {
            List paymentChannelInnerItems = new ArrayList<LiansPaymentChannelVO>();
            List paymentChannelInnerDisabledItems = new ArrayList<LiansPaymentChannelVO>();
            if (payDetailsBean.getIsFlqPay() == 1) {
                paymentChannelInnerItems.add(rebateBalanceChannelVO);
            } else {
                paymentChannelInnerDisabledItems.add(rebateBalanceChannelVO);
            }
            if (payDetailsBean.getIsCardPay() == 1) {
                paymentChannelInnerItems.add(electronicCardChannelVO);
            } else {
                paymentChannelInnerDisabledItems.add(electronicCardChannelVO);
            }
            if (payDetailsBean.getIsTykPay() == 1) {
                paymentChannelInnerItems.add(depositCardChannelVO);
            } else {
                paymentChannelInnerDisabledItems.add(depositCardChannelVO);
            }
            if (payDetailsBean.getIsPointPay() == 1) {
                paymentChannelInnerItems.add(pointChannelVO);
            } else {
                paymentChannelInnerDisabledItems.add(pointChannelVO);
            }
            if (payDetailsBean.getIsNewCouponPay() == 1) {
                paymentChannelInnerItems.add(cashChannelVO);
            } else {
                paymentChannelInnerDisabledItems.add(cashChannelVO);
            }
            if (payDetailsBean.getIsKowloonPay() == 1) {
                paymentChannelInnerItems.add(vipChannelVO);
            } else {
                paymentChannelInnerDisabledItems.add(vipChannelVO);
            }
            if (payDetailsBean.getIsCcbPay() == 1 && internalAmountInfo.getCanUseCcbCoupon() > 0) {
                paymentChannelInnerItems.add(ccbChannelVO);
            }
            mPaymentChannelInnerAdapter.setNewData(paymentChannelInnerItems);
            if (!paymentChannelInnerItems.isEmpty()) {
                //if (payDetailsBean.getProductOperateType().getOperateType() != 2) {
                    findViewById(R.id.rv_payment_channel_linear).setVisibility(View.VISIBLE);
                //}
                if (paymentChannelInnerDisabledItems.isEmpty()) {
                    findViewById(R.id.rl_inner_abled).setVisibility(View.GONE);
                }
            }else {
                findViewById(R.id.rv_payment_channel_linear).setVisibility(View.GONE);
            }
        }

        double outPay = internalAmountInfo.getOutPay();
        mPaymentBtn.setText("支付剩余金额￥" + outPay + "元");
        mPaymentChannelInnerAdapter.notifyDataSetChanged();
        mPaymentChannelInnerDisabledAdapter.notifyDataSetChanged();
        //订单实付金额，支付成功页面展示用
        //payAmount = PriceUtils.formatPrice(internalAmountInfo.getOutPay()).toString();

        if (internalAmountInfo.getOutPay() <= 0) {
            List<PaymentChannelVO> outPayData = mPaymentChannelOuterAdapter.getData();
            for (PaymentChannelVO paymentChannelVO : outPayData) {
                paymentChannelVO.setChoice(false);
                paymentChannelVO.setDisable(true);
            }
            mPaymentChannelOuterAdapter.setChoiceOuterChannelCancel();
            mPaymentChannelOuterAdapter.setNewData(outPayData);
            isNeedOutPay = false;
        } else {
            List<PaymentChannelVO> outPayData = mPaymentChannelOuterAdapter.getData();
            for (PaymentChannelVO paymentChannelVO : outPayData) {
                paymentChannelVO.setDisable(false);
            }
            mPaymentChannelOuterAdapter.setNewData(outPayData);
            isNeedOutPay = true;
        }
        if (outPay == 0.0 || outPay == 0) {
            //校验完内部支付后，外部支付为0，直接去成功页
            doPayment();
        }
    }

    @Override
    public boolean onBackPressedSupport() {
        if (mRechargePopup != null) {
            mRechargePopup.dismiss();
            return true;
        }
        startWithPop(OrderFragment.newInstance(OrderFragment.TYPE_ALL, false));
        return true;
    }

    //初始化内部支付项
    private void initInnerPaymentChannel() {
        rebateBalanceChannelVO = new LiansPaymentChannelVO();
        rebateBalanceChannelVO.setApp_pay_type(LiansPaymentChannelVO.TYPE_REBATE);
        rebateBalanceChannelVO.setIconRes(R.mipmap.rebate_icon);
        rebateBalanceChannelVO.setApp_display_name("返利券");

        electronicCardChannelVO = new LiansPaymentChannelVO();
        electronicCardChannelVO.setApp_pay_type(LiansPaymentChannelVO.TYPE_CARD);
        electronicCardChannelVO.setIconRes(R.mipmap.card_icon);
        electronicCardChannelVO.setApp_display_name("联盛卡");

        depositCardChannelVO = new LiansPaymentChannelVO();
        depositCardChannelVO.setApp_pay_type(LiansPaymentChannelVO.TYPE_DEPOSIT_CARD);
        depositCardChannelVO.setIconRes(R.mipmap.deposit_card_icon);
        depositCardChannelVO.setApp_display_name("通用卡");

        pointChannelVO = new LiansPaymentChannelVO();
        pointChannelVO.setApp_pay_type(LiansPaymentChannelVO.TYPE_POINT);
        pointChannelVO.setIconRes(R.mipmap.point_pay);
        pointChannelVO.setApp_display_name("积分");

        cashChannelVO = new LiansPaymentChannelVO();
        cashChannelVO.setApp_pay_type(LiansPaymentChannelVO.TYPE_CASH);
        cashChannelVO.setIconRes(R.mipmap.cash_pay);
        cashChannelVO.setApp_display_name("现金券");

        ccbChannelVO = new LiansPaymentChannelVO();
        ccbChannelVO.setApp_pay_type(LiansPaymentChannelVO.TYPE_CCB_COUPON);
        ccbChannelVO.setIconRes(R.mipmap.cash_pay);
        ccbChannelVO.setApp_display_name("建行福利券");

        vipChannelVO = new LiansPaymentChannelVO();
        vipChannelVO.setApp_pay_type(LiansPaymentChannelVO.TYPE_VIP);
        vipChannelVO.setIconRes(R.mipmap.vip_pay);
        vipChannelVO.setApp_display_name("九龙金卡");

        List paymentChannelInnerItems = new ArrayList<LiansPaymentChannelVO>();
        paymentChannelInnerItems.add(rebateBalanceChannelVO);
        paymentChannelInnerItems.add(electronicCardChannelVO);
        paymentChannelInnerItems.add(depositCardChannelVO);
        paymentChannelInnerItems.add(pointChannelVO);
        paymentChannelInnerItems.add(cashChannelVO);
        paymentChannelInnerItems.add(vipChannelVO);

        mPaymentChannelInnerAdapter.setNewData(paymentChannelInnerItems);
    }

    /**
     * 请求接口 - 查询支付密码有没有设置
     */
    @SuppressLint("CheckResult")
    private void savePrescriptionInfo() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .payInfo()
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.getHasPayPassword()) {
//                        tv_pay_password_is_set.setText("已设置");

                        payDialog();
                    } else {
                        isSetPwd = false;
                        new PromptNew2Popup(getContext()).setImg()
                                .setContent("为了您的账户安全，\n" +
                                        "请设置支付密码后使用。")
                                .setRightText("去设置")
                                .withRightClick(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        Intent intent = LoginBaseActivity.getIntentWithFragment(getActivity(), SettingPayPasswordCodeFragment.class);
                                        CacheUtil.saveObject(getContext(), SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE, SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE_CHANGE);
                                        getActivity().startActivity(intent);
                                    }
                                })
                                .showPopupWindow();
//                        tv_pay_password_is_set.setText("未设置");
                    }
                }, throwable -> {
                });
    }

    private void checkPayPassword(String payPassword) {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        options.put("payPassword", payPassword);
        RetrofitClient.getInstance()
                .getNewApiService()
                .checkPayPassword(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();

                    if (result.getData() != null) {
                        if (result.getData().getCheck()) {
                            isSetPwd = true;
                            dialog.dismiss();
                            /*if(null!=mSelectNumbersArr){
                                depositCardChannelVO.setChoice(mSelectNumbersArr.size() != 0);
                                mPaymentChannelInnerAdapter.notifyDataSetChanged();
                            }*/
                            selectLiansPaymentChannelVO.setChoice(true);
                            getInnerInfoIsChecked();

//                            getPaymentInfoByChannel();
                        } else {
                            isSetPwd = false;
                            if (payViewPass != null) {
                                payViewPass.cleanAllTv();
                            }
                            ToastUtil.alert(getContext(), "密码输入错误");
                        }

                    } else {
                        isSetPwd = false;
                        if (payViewPass != null) {
                            payViewPass.cleanAllTv();
                        }
                        ToastUtil.alert(getContext(), result.getMessage());
                    }

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    isSetPwd = false;
                    if (payViewPass != null) {
                        payViewPass.cleanAllTv();
                    }
                    ToastUtil.alert(getContext(), "密码输入错误");
                });
    }


    private void payDialog() {
        dialog = new PayPassDialog(getContext());
        payViewPass = dialog.getPayViewPass();
        if (payViewPass != null) {
            payViewPass.setPayClickListener(new PayPassView.OnPayClickListener() {
                @Override
                public void onPassFinish(String password) {
                    //6位输入完成回调
                    checkPayPassword(password);
                }

                @Override
                public void onPayClose() {
                    dialog.dismiss();
                    //关闭回调
                }

                @Override
                public void onPayForget() {
                    dialog.dismiss();
                    //点击忘记密码回调
                    Intent intent = LoginBaseActivity.getIntentWithFragment(getActivity(), SettingPayPasswordCodeFragment.class);
                    CacheUtil.saveObject(getContext(), SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE, SettingPayPasswordFragment.EXTRA_KEY_SET_TYPE_FORGET);
                    getActivity().startActivity(intent);

                }
            });
        }
    }

    //初始化外部支付项
    private void initOuterPaymentChannel(OrderListBean.Data payDetailsBean) {
        //if(PaymentHelper.TYPE_YIN_LIAN){
            getPayGatewayPromotion(payDetailsBean);
            //getPayGatewayNewCard();
        getPayGatewayPromotion();
        /*}else {
            getPayGateway(payDetailsBean);
        }*/
    }

    @SuppressLint("CheckResult")
    private void getPayGatewayPromotion(OrderListBean.Data payDetailsBean) {

        RetrofitClient.getInstance()
                .getNewApiService()
                .getPayGatewayPromotion("getPayGatewayNew")
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result.getData() != null && result.getData().size() > 0){
                        List<PromotionMsgBean.Data> dataList = new ArrayList<>();
                        for (PromotionMsgBean.Data dataItem : result.getData()){
                            if("pay".equals(dataItem.getType())){
                                dataList.add(dataItem);
                            }
                        }
                        getPayGatewayNew(payDetailsBean, dataList);
                    }else {
                        getPayGatewayNew(payDetailsBean, null);
                    }

                }, throwable -> {
                    getPayGatewayNew(payDetailsBean, null);
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getPayGatewayNew(OrderListBean.Data payDetailsBean, List<PromotionMsgBean.Data> data) {
        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fpsc");
        options.put("platformId", 0);
        options.put("businessType", 1);
        options.put("orderCode", orderCode);

        RetrofitClient.getInstance()
                .getNewApiService()
                .getPayGatewayNew(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(paymentChannelVOList -> {
                    if(data != null && data.size() > 0){
                        List<PayGatewayListBean.CommonPayGatewayList> commonPayGatewayList = paymentChannelVOList.getCommonPayGatewayList();
                        List<PayGatewayListBean.PayGatewayList> payGatewayList = paymentChannelVOList.getPayGatewayList();
                        if(commonPayGatewayList != null && commonPayGatewayList.size() > 0){
                            for (PromotionMsgBean.Data dataItem : data){
                                for(PayGatewayListBean.CommonPayGatewayList commonPayGatewayListItem : commonPayGatewayList){
                                    if(dataItem.getPaymentGateway() == Integer.parseInt(commonPayGatewayListItem.getPaymentGateway())){
                                        commonPayGatewayListItem.setPromotionMsg(dataItem.getPromotionMsg());
                                    }
                                }
                            }
                        }
                        if(payGatewayList != null && payGatewayList.size() > 0){
                            for (PromotionMsgBean.Data dataItem : data){
                                for(PayGatewayListBean.PayGatewayList payGatewayListItem : payGatewayList){
                                    if(dataItem.getPaymentGateway() == Integer.parseInt(payGatewayListItem.getPaymentGateway())){
                                        payGatewayListItem.setPromotionMsg(dataItem.getPromotionMsg());
                                    }
                                }
                            }
                        }
                    }
                    this.payGatewayListBean = paymentChannelVOList;
                    // 0：到家商家1：实物类商家2：跨境购商家3：服务类商家4：全平台
                    if (payDetailsBean.getProductOperateType().getOperateType() == 2) {
                        mPaymentChannelOuterAdapter.setNewData(PayGatewayInfo.getInstance().getPayGatewayList(paymentChannelVOList,true, true));
                        //跨境类商品显示身份提示
                        rvPaymentExample.setVisibility(View.VISIBLE);
                    } else {
                        mPaymentChannelOuterAdapter.setNewData(PayGatewayInfo.getInstance().getPayGatewayList(paymentChannelVOList, false, true));
                        //跨境类商品显示身份提示
                        rvPaymentExample.setVisibility(View.GONE);
                    }
                }, throwable -> {
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    private void getPayGatewayPromotion() {

        RetrofitClient.getInstance()
                .getNewApiService()
                .getPayGatewayPromotion("getPayGatewayNew")
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result.getData() != null && result.getData().size() > 0){
                        List<PromotionMsgBean.Data> dataList = new ArrayList<>();
                        for (PromotionMsgBean.Data dataItem : result.getData()){
                            if("recharge".equals(dataItem.getType())){
                                dataList.add(dataItem);
                            }
                        }
                        getPayGatewayNewCard(dataList);
                    }else {
                        getPayGatewayNewCard(null);
                    }

                }, throwable -> {
                    getPayGatewayNewCard(null);
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    /**
     * 获取支付方式集合数据
     */
    @SuppressLint("CheckResult")
    private void getPayGatewayNewCard(List<PromotionMsgBean.Data> data) {
        //DialogUtil.showLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fpsc");
        options.put("orderCode", "");
        options.put("businessType", 2);
        options.put("platformId", 0);

        RetrofitClient.getInstance()
                .getNewApiService()
                .getPayGatewayRechargeNew(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(paymentChannelVOList -> {

                    if(data != null && data.size() > 0){
                        List<PayGatewayListBean.CommonPayGatewayList> commonPayGatewayList = paymentChannelVOList.getCommonPayGatewayList();
                        List<PayGatewayListBean.PayGatewayList> payGatewayList = paymentChannelVOList.getPayGatewayList();
                        if(commonPayGatewayList != null && commonPayGatewayList.size() > 0){
                            for (PromotionMsgBean.Data dataItem : data){
                                for(PayGatewayListBean.CommonPayGatewayList commonPayGatewayListItem : commonPayGatewayList){
                                    if(dataItem.getPaymentGateway() == Integer.parseInt(commonPayGatewayListItem.getPaymentGateway())){
                                        commonPayGatewayListItem.setPromotionMsg(dataItem.getPromotionMsg());
                                    }
                                }
                            }
                        }
                        if(payGatewayList != null && payGatewayList.size() > 0){
                            for (PromotionMsgBean.Data dataItem : data){
                                for(PayGatewayListBean.PayGatewayList payGatewayListItem : payGatewayList){
                                    if(dataItem.getPaymentGateway() == Integer.parseInt(payGatewayListItem.getPaymentGateway())){
                                        payGatewayListItem.setPromotionMsg(dataItem.getPromotionMsg());
                                    }
                                }
                            }
                        }
                    }

                    this.payGatewayCardListBean = paymentChannelVOList;
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    private void showRechargePopup() {
        if (mRechargePopup == null) {
            PaymentHelper.getInstance().setIsRecharge(true);
            mRechargePopup = new RechargePopup(getActivity(),this);
            //if(PaymentHelper.TYPE_YIN_LIAN){
                mRechargePopup.setPaymentChannelVOList(PayGatewayInfo.getInstance().getPayGatewayList(payGatewayCardListBean, false, false));
            /*}else {
                mRechargePopup.setPaymentChannelVOList(PayGatewayInfo.getInstance().getPayGatewayList(payGatewayListBean, false));
            }*/
            mRechargePopup.setOnRechargeListener(() -> {
                //充值结果监听
                getOrderInfo(orderCode);
                mRechargePopup.dismiss();
            });
        }
        if (!mRechargePopup.isShowing()) {
            //显示窗口 设置layout在PopupWindow中显示的位置
            mRechargePopup.showAtLocation(mContainerLy, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
        }
    }

    class PaymentChannelInnerItemAdapter extends BaseQuickAdapter<LiansPaymentChannelVO, BaseViewHolderExt> {
        public PaymentChannelInnerItemAdapter(@Nullable List<LiansPaymentChannelVO> data) {
            super(R.layout.fragment_payment_list_inner_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, LiansPaymentChannelVO liansPaymentChannelVO) {
            String accountStr;
            if (liansPaymentChannelVO.isDisable()) {
                accountStr = LiansPaymentChannelVO.TYPE_POINT.equals(liansPaymentChannelVO.getApp_pay_type()) ?
                        "可使用0积分，抵扣" + PriceUtils.formatPrice(0)
                        : "可使用" + PriceUtils.formatPrice(0);
            } else {
                accountStr = LiansPaymentChannelVO.TYPE_POINT.equals(liansPaymentChannelVO.getApp_pay_type()) ?
                        "可使用" + (int) liansPaymentChannelVO.getAvailableAmount() + "积分，抵扣" + PriceUtils.formatPrice(liansPaymentChannelVO.point)
                        : "可使用" + PriceUtils.formatPrice(liansPaymentChannelVO.getAvailableAmount());
            }
            helper.setImageResource(R.id.iv_logo, liansPaymentChannelVO.getIconRes())
                    .setText(R.id.tv_channel_name, liansPaymentChannelVO.getApp_display_name())
                    .setText(R.id.tv_balance, "余额" + (LiansPaymentChannelVO.TYPE_POINT.equals(liansPaymentChannelVO.getApp_pay_type()) ? (int) liansPaymentChannelVO.getBalance() + "积分" : PriceUtils.formatPrice(liansPaymentChannelVO.getBalance())))
                    .setText(R.id.tv_available_money, accountStr)
                    .setGone(R.id.ly_recharge_tips, LiansPaymentInfo.TYPE_CARD.equals(liansPaymentChannelVO.getApp_pay_type()))
                    .setImageDrawable(R.id.cb_item_choice, mContext.getResources().getDrawable(liansPaymentChannelVO.isDisable() ? R.mipmap.disable_check : (liansPaymentChannelVO.isChoice() ? R.mipmap.checked_icon : R.mipmap.uncheck_icon)))
                    .addOnClickListener(R.id.ly_recharge_tips)
                    .setOnClickListener(R.id.cb_item_choice, (view) -> {

                        if (!FastClickUtils.isCanClick()) {
                            return;
                        }

                        if (liansPaymentChannelVO.isDisable()) {
                            return;
                        }

                        if (liansPaymentChannelVO.getApp_pay_type().equals(LiansPaymentChannelVO.TYPE_DEPOSIT_CARD)) {
                            if (liansPaymentChannelVO.isChoice()) {
                                mSelectNumbersArr.clear();
                                depositCardSelectPopup.cancelAllSelect();
                                return;
                            }
                            depositCardSelectPopup = new DepositCardSelectPopup(PaymentFragment.this, getContext(), amount);
                            depositCardSelectPopup.mCallBack = new DepositCardSelectPopup.CardCallBack() {
                                @Override
                                public void cardConfirmCallBack(ArrayList<DepositCardItemBean.TykList> numbersArr, double cumulativeAmount) {
                                    mSelectNumbersArr = numbersArr;
                                    interTykAmount = cumulativeAmount;
                                    if (numbersArr.size() != 0) {
                                        if (isSetPwd) {
                                            depositCardChannelVO.setChoice(true);
                                        } else {
                                            selectLiansPaymentChannelVO = liansPaymentChannelVO;
                                        }
                                    } else {
                                        depositCardChannelVO.setChoice(false);
                                    }
                                    if (isSetPwd) {
                                        getInnerInfoIsChecked();
                                    } else {
                                        savePrescriptionInfo();
                                    }

                                }
                            };
                            if (!depositCardSelectPopup.isShowing()) {
                                depositCardSelectPopup.showPopupWindow();
                            }
                        } else {
                            if (liansPaymentChannelVO.isChoice()) {
                                liansPaymentChannelVO.setChoice(false);
                            } else {
                                if (isSetPwd) {
                                    liansPaymentChannelVO.setChoice(true);
                                } else {
                                    selectLiansPaymentChannelVO = liansPaymentChannelVO;
                                }
                            }
                            if (isSetPwd) {
                                getInnerInfoIsChecked();
                            } else {
                                savePrescriptionInfo();
                            }
                        }
                    });
        }
    }

    class PaymentChannelInnerDisabledItemAdapter extends BaseQuickAdapter<LiansPaymentChannelVO, BaseViewHolderExt> {
        public PaymentChannelInnerDisabledItemAdapter(@Nullable List<LiansPaymentChannelVO> data) {
            super(R.layout.fragment_payment_list_inner_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, LiansPaymentChannelVO liansPaymentChannelVO) {
            String accountStr;
            if (liansPaymentChannelVO.isDisable()) {
                accountStr = LiansPaymentChannelVO.TYPE_POINT.equals(liansPaymentChannelVO.getApp_pay_type()) ?
                        "可使用0积分，抵扣" + PriceUtils.formatPrice(0)
                        : "可使用" + PriceUtils.formatPrice(0);
            } else {
                accountStr = LiansPaymentChannelVO.TYPE_POINT.equals(liansPaymentChannelVO.getApp_pay_type()) ?
                        "可使用" + (int) liansPaymentChannelVO.getAvailableAmount() + "积分，抵扣" + PriceUtils.formatPrice(liansPaymentChannelVO.point)
                        : "可使用" + PriceUtils.formatPrice(liansPaymentChannelVO.getAvailableAmount());
            }
            helper.setImageResource(R.id.iv_logo, liansPaymentChannelVO.getIconRes())
                    .setText(R.id.tv_channel_name, liansPaymentChannelVO.getApp_display_name())
                    .setText(R.id.tv_balance, "余额" + (LiansPaymentChannelVO.TYPE_POINT.equals(liansPaymentChannelVO.getApp_pay_type()) ? (int) liansPaymentChannelVO.getBalance() + "积分" : PriceUtils.formatPrice(liansPaymentChannelVO.getBalance())))
                    .setText(R.id.tv_available_money, accountStr)
                    .setGone(R.id.ly_recharge_tips, LiansPaymentInfo.TYPE_CARD.equals(liansPaymentChannelVO.getApp_pay_type()))
                    .setImageDrawable(R.id.cb_item_choice, mContext.getResources().getDrawable(liansPaymentChannelVO.isDisable() ? R.mipmap.disable_check : (liansPaymentChannelVO.isChoice() ? R.mipmap.checked_icon : R.mipmap.uncheck_icon)))
                    .addOnClickListener(R.id.ly_recharge_tips);
        }
    }

    class PaymentChannelOuterItemAdapter extends BaseQuickAdapter<PaymentChannelVO, BaseViewHolderExt> {
        private PaymentChannelVO choiceOuterChannel;

        public PaymentChannelOuterItemAdapter(@Nullable List<PaymentChannelVO> data) {
            super(R.layout.fragment_payment_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PaymentChannelVO paymentChannelVO) {

            boolean isYinLian = false;
            if(paymentChannelVO.getPaymentGateway() == 208 || paymentChannelVO.getPaymentGateway() == 204
                    || paymentChannelVO.getPaymentGateway() == 304){
                isYinLian = true;
            }
            helper.setImageDrawable(R.id.iv_logo_2,mContext.getResources().getDrawable(R.mipmap.flash_pay_icon))
                    .setGone(R.id.iv_logo_2,isYinLian);

            helper.loadImage(R.id.iv_logo, getContext(), paymentChannelVO.getImg())
                    .setText(R.id.tv_channel_name, paymentChannelVO.getApp_display_name())
                    .setText(R.id.tv_tips, paymentChannelVO.getApp_des())
                    .setGone(R.id.tv_tips, !TextUtils.isEmpty(paymentChannelVO.getApp_des()))
                    .setImageDrawable(R.id.cb_item_choice, mContext.getResources().getDrawable(paymentChannelVO.isDisable() ? R.mipmap.disable_check : (paymentChannelVO.isChoice() ? R.mipmap.checked_icon : R.mipmap.uncheck_icon)))
                    .setOnClickListener(R.id.ly_item, (view) -> {
                        if (paymentChannelVO.isDisable()) {
                            return;
                        }

                        if (paymentChannelVO.equals(choiceOuterChannel)) {
                            paymentChannelVO.setChoice(true);
                        } else {
                            final List<PaymentChannelVO> data = getData();
                            for (PaymentChannelVO channelItem : data) {
                                channelItem.setChoice(false);
                            }
                            paymentChannelVO.setChoice(true);
                            choiceOuterChannel = paymentChannelVO;
                            notifyDataSetChanged();
                        }
                    });
        }

        public PaymentChannelVO getChoiceOuterChannel() {
            return choiceOuterChannel;
        }

        public void setChoiceOuterChannelCancel() {
            choiceOuterChannel = null;
        }
    }

    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("0.00");
        return df.format(f);
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(29)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        return spanColor;
    }
}
