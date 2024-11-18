package com.yijiago.ecstore.popup;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chinaums.pppay.unify.UnifyPayPlugin;
import com.chinaums.pppay.unify.UnifyPayRequest;
import com.helipay.sdk.minipay.api.MNApi;
import com.helipay.sdk.minipay.api.MNApiFailModel;
import com.helipay.sdk.minipay.api.MNApiSuccessModel;
import com.helipay.sdk.minipay.api.MNCallbackInterface;
import com.helipay.sdk.minipay.api.MNRequestParams;
import com.helipay.zsppay_lib.IPayListener;
import com.helipay.zsppay_lib.ZSPPayApi;
import com.helipay.zsppay_lib.ZSP_Param;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.event.PayEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.order.platform.bean2.PayGatewayListBean;
import com.yijiago.ecstore.pay.PaymentHelper;
import com.yijiago.ecstore.pay.bean.PayFailResult;
import com.yijiago.ecstore.pay.model.PayGatewayInfo;
import com.yijiago.ecstore.platform.membercode.mode.PaymentChannelVO;
import com.yijiago.ecstore.platform.usercenter.bean.BuyCouponBean;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.H5WebPaymentFragment;
import com.yijiago.ecstore.utils.JsonHelper;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

public class OpenVipPaymentPopup extends BasePopupWindow {

    StateButton mImmediatelyPaymentBtn;

    PaymentChannelItemAdapter mChannelAdapter;

    PaymentChannelVO choiceChannel;

    OnPaymentListener onPaymentListener;

    //待支付金额
    double amount;

    //添加一个隐藏webview来通过链接打开支付宝
    WebView webView;

    BaseFragment mFragment;

    private boolean isPayCoupon;
    private Map<String, Object> couponPayMap;

    BuyCouponBean.Data dataItem;

    View.OnClickListener onClickListener = v -> {
        switch (v.getId()) {
            case R.id.iv_close:

                dismiss();
                break;
            case R.id.btn_immediately_payment:

                if(dataItem != null){
                    createPayWithCoupon(dataItem);
                    dismiss();
                    return;
                }

                if(isPayCoupon){
                    doPaymentCoupon();
                }else {
                    doPayment();
                }
                break;
        }
    };

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayEvent(PayEvent event) {
        final int eventType = event.getType();
        switch (eventType) {
            case PayEvent.TYPE_PAY_SUCCESS:
                dismiss();
                if (onPaymentListener != null) {
                    onPaymentListener.onPaymentSuccess();
                }

                ToastUtil.alert(getContext(), "支付成功");
                break;
            case PayEvent.TYPE_PAY_FAIL:

                ToastUtil.alert(getContext(), "支付失败");
                break;
            case PayEvent.TYPE_PAY_CANCEL:

                ToastUtil.alert(getContext(), "支付取消");
                break;
        }
    }

    public OpenVipPaymentPopup(Context context, BaseFragment fragment, boolean isPayCoupon) {
        super(context);
        mFragment = fragment;
        this.isPayCoupon = isPayCoupon;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);

        this.setOnBeforeShowCallback((contentView, anchorView, hasShowAnimate) -> {
            if (!EventBus.getDefault().isRegistered(OpenVipPaymentPopup.this)) {
                EventBus.getDefault().register(OpenVipPaymentPopup.this);
            }
            return true;
        });
        this.setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss() {
                EventBus.getDefault().unregister(OpenVipPaymentPopup.this);
            }
        });

        initViews();
    }

    public void setCouponPayMap(Map<String, Object> couponPayMap) {
        this.couponPayMap = couponPayMap;
    }

    public void setDataItem(BuyCouponBean.Data dataItem) {
        this.dataItem = dataItem;
    }

    public void setPaymentAmount(double paymentAmount) {
        amount = paymentAmount;
    }

    public void setOnPaymentListener(OnPaymentListener onPaymentListener) {
        this.onPaymentListener = onPaymentListener;
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_open_vip_payment);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
    }

    private void initViews() {

        findViewById(R.id.iv_close).setOnClickListener(onClickListener);

        mChannelAdapter = new PaymentChannelItemAdapter(null);
        mChannelAdapter.setOnItemClickListener((adapter, view, position) -> {
            final PaymentChannelVO item = mChannelAdapter.getItem(position);
            if (!item.isChoice()) {
                final List<PaymentChannelVO> data = mChannelAdapter.getData();
                for (PaymentChannelVO channelItem : data) {
                    channelItem.setChoice(false);
                }
                item.setChoice(true);
                choiceChannel = item;

                mChannelAdapter.notifyDataSetChanged();
                mImmediatelyPaymentBtn.setEnabled(true);
            }
        });

        RecyclerView mChannelListRV = findViewById(R.id.rv_channel_list);
        mChannelListRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_e8e8e8)
                .sizeResId(R.dimen.dp_1_half)
                .build());
        mChannelListRV.setAdapter(mChannelAdapter);

        mImmediatelyPaymentBtn = findViewById(R.id.btn_immediately_payment);
        mImmediatelyPaymentBtn.setOnClickListener(onClickListener);

        getPaymentChannelList();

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

                        getContext().startActivity(new Intent("android.intent.action.VIEW", Uri.parse(url)));

                        return true;
                    }
                } catch (Exception e) { //防止crash (如果手机上没有安装处理某个scheme开头的url的APP, 会导致crash)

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

    @SuppressLint("CheckResult")
    private void doPayment() {

        long paymentConfigId = choiceChannel.getPaymentConfigId();
        String appId = choiceChannel.getApp_id();
        int platformId = choiceChannel.getPlatformId();
        final String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        Map<String, Object> options = new HashMap<>();
        options.put("screen", choiceChannel.getPaymentGateway());
        options.put("mobile",mobile);
        options.put("payOrderType","5");
        options.put("paymentConfigId",paymentConfigId);
        options.put("needOrder","0");
        options.put("platformId",0);
        options.put("lang","zh_CN");
        options.put("payAmount",amount);
        if(/*PaymentChannelVO.TYPE_CZ_YL_WE_CHAT.equals(appId)*/platformId == 1 && !("702".equals(appId) || "703".equals(appId))){
            DialogUtil.dismissLoadingDialog();
            //银联微信支付
            options.put("ut", AccountHelper.getInstance().getToken());
            checkoutCmbWXPay(options);
        }else {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .createPay(options)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        //ToastUtil.alert(getContext(),resultBean);
                        if (result != null && result.contains("errorMessage")) {
                            final PayFailResult payFailResult = JsonHelper.parseJson2Obj(result, PayFailResult.class);
                            if (payFailResult != null && payFailResult.getErrorMessage() != null) {
                                ToastUtil.alert(getContext(), payFailResult.getErrorMessage());
                            }
                            return;
                        }
                        if(PaymentChannelVO.TYPE_ALI_PAY.equals(appId) ||PaymentChannelVO.TYPE_WE_CHAT.equals(appId) ||
                                PaymentChannelVO.TYPE_CMB_PAY.equals(appId)) {
                            PaymentHelper.getInstance().paymentByChannel(appId, result, getContext(), false);
                        }else if(/*PaymentChannelVO.TYPE_CZ_YL_ALI_PAY.equals(appId) ||PaymentChannelVO.TYPE_CZ_YL_YSF.equals(appId)*/
                                platformId == 1 || platformId == 2 || platformId == 3){
                            JSONObject jsonObject = JSONObject.parseObject(result);
                            JSONObject dataJSON = jsonObject.getJSONObject("data");
                            JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                            String od = paymentMessageJSON.getString("mweb_url");
                            String paymentMessage = dataJSON.getString("paymentMessage");
                            if("703".equals(appId)){//合利宝支付宝
                                String payInfo = paymentMessageJSON.getString("payInfo");
                                payZSP(payInfo);
                                return;
                            }
                            if("702".equals(appId)){//合利宝微信
                                String payInfo = paymentMessageJSON.getString("payInfo");
                                payWeiXIN(payInfo);
                                return;
                            }
                            //webView.loadUrl(od);
                            //mFragment.start(H5WebPaymentFragment.getInstance(od));
                            if(/*PaymentChannelVO.TYPE_CZ_YL_ALI_PAY.equals(appId)*/platformId == 2) {
                                if (AppUtil.isAliPayInstalled(getContext())) {
                                    //webView.loadUrl(od);
                                    checkoutZFBOrderPay(paymentMessage);
                                } else {
                                    ToastUtil.alertCenter(getContext(), "请先安装支付宝");
                                    //mFragment.start(H5WebPaymentFragment.getInstance(od));
                                }
                            }
                            if(/*PaymentChannelVO.TYPE_CZ_YL_YSF.equals(appId)*/platformId == 3) {
                                if (AppUtil.isUnionPayInstalled(getContext())) {
                                    //webView.loadUrl(od);
                                    checkoutYSFOrderPay(paymentMessage);
                                } else {
                                    ToastUtil.alertCenter(getContext(), "请先安装云闪付APP");
                                    //mFragment.start(H5WebPaymentFragment.getInstance(od));
                                }
                            }
                            dismiss();
                        }
                    }, throwable -> {
                        ToastUtil.alert(getContext(), throwable.getMessage());
                    });
        }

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

    @SuppressLint("CheckResult")
    private void doPaymentCoupon() {
        if(couponPayMap == null){
            ToastUtil.alert(getContext(), "参数异常");
            return;
        }

        long paymentConfigId = choiceChannel.getPaymentConfigId();
        String appId = choiceChannel.getApp_id();
        int platformId = choiceChannel.getPlatformId();
        couponPayMap.put("platformId",0);
        couponPayMap.put("paymentConfigId",paymentConfigId);
        couponPayMap.put("needOrder",0);
        if(/*PaymentChannelVO.TYPE_CZ_YL_WE_CHAT.equals(appId)*/platformId == 1 && !("702".equals(appId) || "703".equals(appId))){
            DialogUtil.dismissLoadingDialog();
            //银联微信支付
            couponPayMap.put("ut", AccountHelper.getInstance().getToken());
            checkoutCmbWXPay(couponPayMap);
        }else {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .createPayWithCoupon(couponPayMap)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        //ToastUtil.alert(getContext(),resultBean);
                        if (result != null && result.contains("errorMessage")) {
                            final PayFailResult payFailResult = JsonHelper.parseJson2Obj(result, PayFailResult.class);
                            if (payFailResult != null && payFailResult.getErrorMessage() != null) {
                                ToastUtil.alert(getContext(), payFailResult.getErrorMessage());
                            }
                            return;
                        }
                        if(PaymentChannelVO.TYPE_ALI_PAY.equals(appId) ||PaymentChannelVO.TYPE_WE_CHAT.equals(appId) ||
                                PaymentChannelVO.TYPE_CMB_PAY.equals(appId)) {
                            PaymentHelper.getInstance().paymentByChannel(appId, result, getContext(), false);
                        }else if(/*PaymentChannelVO.TYPE_CZ_YL_ALI_PAY.equals(appId) ||PaymentChannelVO.TYPE_CZ_YL_YSF.equals(appId)*/
                                platformId == 1 || platformId == 2 || platformId == 3){
                            JSONObject jsonObject = JSONObject.parseObject(result);
                            JSONObject dataJSON = jsonObject.getJSONObject("data");
                            JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                            String od = paymentMessageJSON.getString("mweb_url");
                            String paymentMessage = dataJSON.getString("paymentMessage");
                            if("703".equals(appId)){//合利宝支付宝
                                String payInfo = paymentMessageJSON.getString("payInfo");
                                payZSP(payInfo);
                                return;
                            }
                            if("702".equals(appId)){//合利宝微信
                                String payInfo = paymentMessageJSON.getString("payInfo");
                                payWeiXIN(payInfo);
                                return;
                            }
                            //webView.loadUrl(od);
                            //mFragment.start(H5WebPaymentFragment.getInstance(od));
                            if(/*PaymentChannelVO.TYPE_CZ_YL_ALI_PAY.equals(appId)*/platformId == 2) {
                                if (AppUtil.isAliPayInstalled(getContext())) {
                                    //webView.loadUrl(od);
                                    checkoutZFBOrderPay(paymentMessage);
                                } else {
                                    ToastUtil.alertCenter(getContext(), "请先安装支付宝");
                                    //mFragment.start(H5WebPaymentFragment.getInstance(od));
                                }
                            }
                            if(/*PaymentChannelVO.TYPE_CZ_YL_YSF.equals(appId)*/platformId == 3) {
                                if (AppUtil.isUnionPayInstalled(getContext())) {
                                    //webView.loadUrl(od);
                                    checkoutYSFOrderPay(paymentMessage);
                                } else {
                                    ToastUtil.alertCenter(getContext(), "请先安装云闪付APP");
                                    //mFragment.start(H5WebPaymentFragment.getInstance(od));
                                }
                            }
                            dismiss();
                        }
                    }, throwable -> {
                        ToastUtil.alert(getContext(), throwable.getMessage());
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

    private void checkoutCmbWXPay(Map<String, Object> options){
        String resData = JSON.toJSONString(options, SerializerFeature.WriteMapNullValue);
        Log.v("sasasassaa","=="+resData);
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(getContext(), appId);

        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = "gh_2bdd4e3d12f4"; // 填小程序原始id
        req.path = "pages/expand/pages/h5Payment/index?unionPay="+resData;                  ////拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
        req.miniprogramType = Constant.isOnline() ? WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE : WXLaunchMiniProgram.Req.MINIPROGRAM_TYPE_PREVIEW;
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

    @SuppressLint("CheckResult")
    private void getPaymentChannelList() {
        Map<String, Object> options = new HashMap<>();
        options.put("flag","fpsc");
        options.put("orderCode","");
        options.put("platformId",0);
        options.put("businessType", 2);

        RetrofitClient.getInstance().getNewApiService()
                .getPayGatewayRechargeNew(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(paymentChannelVOList -> {
                    DialogUtil.dismissLoadingDialog();
                    if(isPayCoupon){
                        mChannelAdapter.setNewData(PayGatewayInfo.getInstance().getPayGatewayListCoupon(paymentChannelVOList,false));
                    }else {
                        mChannelAdapter.setNewData(PayGatewayInfo.getInstance().getPayGatewayList(paymentChannelVOList,false, false));
                    }

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    private void createPayWithCoupon(BuyCouponBean.Data dataItem) {
        long paymentConfigId = choiceChannel.getPaymentConfigId();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        Map<String, Object> option = new HashMap<>();
        option.put("activityCode",dataItem.getActivityCode());
        option.put("configMsg",dataItem.getActivityCode());
        option.put("payOrderType",14);
        option.put("buyNum",1);
        option.put("payAmount",dataItem.getThreshold());
        option.put("frontDeductType",2);
        option.put("mobile",mMobile);
        option.put("paymentConfigId",paymentConfigId);
        option.put("platformId",0);
        option.put("needOrder",0);
        String appId = choiceChannel.getApp_id();
        int platformId = choiceChannel.getPlatformId();

        if(/*PaymentChannelVO.TYPE_CZ_YL_WE_CHAT.equals(appId)*/platformId == 1 && !("702".equals(appId) || "703".equals(appId))){
            DialogUtil.dismissLoadingDialog();
            //银联微信支付
            option.put("ut", AccountHelper.getInstance().getToken());
            checkoutCmbWXPay(option);
        }else {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .createPayWithCoupon(option)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        //ToastUtil.alert(getContext(),resultBean);
                        if (result != null && result.contains("errorMessage")) {
                            final PayFailResult payFailResult = JsonHelper.parseJson2Obj(result, PayFailResult.class);
                            if (payFailResult != null && payFailResult.getErrorMessage() != null) {
                                ToastUtil.alert(getContext(), payFailResult.getErrorMessage());
                            }
                            return;
                        }
                        if(PaymentChannelVO.TYPE_ALI_PAY.equals(appId) ||PaymentChannelVO.TYPE_WE_CHAT.equals(appId) ||
                                PaymentChannelVO.TYPE_CMB_PAY.equals(appId)) {
                            PaymentHelper.getInstance().paymentByChannel(appId, result, getContext(), false);
                        }else if(/*PaymentChannelVO.TYPE_CZ_YL_ALI_PAY.equals(appId) ||PaymentChannelVO.TYPE_CZ_YL_YSF.equals(appId)*/
                                platformId == 1 || platformId == 2 || platformId == 3){
                            JSONObject jsonObject = JSONObject.parseObject(result);
                            JSONObject dataJSON = jsonObject.getJSONObject("data");
                            JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                            String od = paymentMessageJSON.getString("mweb_url");
                            String paymentMessage = dataJSON.getString("paymentMessage");
                            if("703".equals(appId)){//合利宝支付宝
                                String payInfo = paymentMessageJSON.getString("payInfo");
                                payZSP(payInfo);
                                return;
                            }
                            if("702".equals(appId)){//合利宝微信
                                String payInfo = paymentMessageJSON.getString("payInfo");
                                payWeiXIN(payInfo);
                                return;
                            }
                            //webView.loadUrl(od);
                            //mFragment.start(H5WebPaymentFragment.getInstance(od));
                            if(/*PaymentChannelVO.TYPE_CZ_YL_ALI_PAY.equals(appId)*/platformId == 2) {
                                if (AppUtil.isAliPayInstalled(getContext())) {
                                    //webView.loadUrl(od);
                                    checkoutZFBOrderPay(paymentMessage);
                                } else {
                                    ToastUtil.alertCenter(getContext(), "请先安装支付宝");
                                    //mFragment.start(H5WebPaymentFragment.getInstance(od));
                                }
                            }
                            if(/*PaymentChannelVO.TYPE_CZ_YL_YSF.equals(appId)*/platformId == 3) {
                                if (AppUtil.isUnionPayInstalled(getContext())) {
                                    //webView.loadUrl(od);
                                    checkoutYSFOrderPay(paymentMessage);
                                } else {
                                    ToastUtil.alertCenter(getContext(), "请先安装云闪付APP");
                                    //mFragment.start(H5WebPaymentFragment.getInstance(od));
                                }
                            }
                            dismiss();
                        }
                    }, throwable -> {
                        ToastUtil.alert(getContext(), throwable.getMessage());
                    });
        }

    }

    public class PaymentChannelItemAdapter extends BaseQuickAdapter<PaymentChannelVO, BaseViewHolderExt> {

        public PaymentChannelItemAdapter(List data) {
            super(R.layout.popup_payment_channel_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PaymentChannelVO item) {
            helper.loadImage(R.id.iv_logo, getContext(), item.getImg())
                    .setText(R.id.tv_channel_name, item.getApp_display_name())
                    .setText(R.id.tv_tips, item.getApp_des())
                    .setGone(R.id.tv_tips, !TextUtils.isEmpty(item.getApp_des()))
                    .setChecked(R.id.cb_item_choice, item.isChoice());
        }
    }

    public interface OnPaymentListener {
        void onPaymentSuccess();
    }

}
