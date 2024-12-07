package cn.walmart.app.popup;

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
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chinapay.mobilepayment.activity.MainActivity;
import com.chinapay.mobilepayment.utils.Utils;
import com.chinaums.pppay.unify.UnifyPayPlugin;
import com.chinaums.pppay.unify.UnifyPayRequest;
import com.gnete.upbc.cashier.GnetePayChannel;
import com.gnete.upbc.cashier.GnetePayConfig;
import com.gnete.upbc.cashier.GnetePayPlugin;
import com.gnete.upbc.cashier.GnetePayRequest;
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
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.base.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.event.MainTabSelectEvent;
import cn.walmart.app.event.PayEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.order.myorder.bean.OrderListBean;
import cn.walmart.app.order.myorder.fragment.OrderFragment;
import cn.walmart.app.order.platform.bean2.PayGatewayListBean;
import cn.walmart.app.pay.PaymentHelper;
import cn.walmart.app.pay.bean.DeductInfo;
import cn.walmart.app.pay.bean.PayFailResult;
import cn.walmart.app.pay.bean.PromotionMsgBean;
import cn.walmart.app.pay.fragment.PaymentResultFragment;
import cn.walmart.app.pay.model.PayGatewayInfo;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.membercode.mode.PaymentChannelVO;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.H5WebPaymentFragment;
import cn.walmart.app.utils.JsonHelper;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.StateButton;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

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

public class PaymentPopup extends BasePopupWindow {

    StateButton mImmediatelyPaymentBtn;

    TextView mPaymentAmountTV;

    PaymentChannelItemAdapter mChannelAdapter;

    PaymentChannelVO choiceChannel;

    OnPaymentListener onPaymentListener;

    //添加一个隐藏webview来通过链接打开支付宝
    WebView webView;
    BaseFragment mFragment;

    //待支付金额
    double amount;
    //待支付订单号
    String orderCode;
    boolean mIsRecharge;

    ///最后的点击时间
    private long mLastTouchTime = 0;

    View.OnClickListener onClickListener = v -> {
        switch (v.getId()) {
            case R.id.iv_close:

                dismiss();
                break;
            case R.id.btn_immediately_payment:
                //防止点快多次提交
                long time = System.currentTimeMillis();
                if(time - mLastTouchTime < 2000){
                    return;
                }
//                dismiss();
                mLastTouchTime = time;
//                doPayment();
                getItemCateData();
                break;
        }
    };

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayEvent(PayEvent event) {
        final int eventType = event.getType();

        dismiss();
        switch (eventType) {
            case PayEvent.TYPE_PAY_SUCCESS:
                if (onPaymentListener != null) {
                    onPaymentListener.onPaymentSuccess();
                }
                mFragment.startWithPop(PaymentResultFragment.newInstance(orderCode, null, amount+"", true, null));

                ToastUtil.alert(getContext(), "支付成功");
                break;
            case PayEvent.TYPE_PAY_FAIL:
                mFragment.startWithPop(PaymentResultFragment.newInstance(orderCode, null, amount+"", false, null));

                ToastUtil.alert(getContext(), "支付失败");
                break;
            case PayEvent.TYPE_PAY_CANCEL:
                EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_MINE));
                mFragment.startWithPopTo(OrderFragment.newInstance(OrderFragment.TYPE_ALL, false), MainFragment.class, false);
                ToastUtil.alert(getContext(), "支付取消");
                break;
        }
    }

    public PaymentPopup(Context context, boolean isRecharge, BaseFragment fragment) {
        super(context);
        this.mIsRecharge = isRecharge;
        mFragment = fragment;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);

        this.setOnBeforeShowCallback((contentView, anchorView, hasShowAnimate) -> {
            if (!EventBus.getDefault().isRegistered(PaymentPopup.this)) {
                EventBus.getDefault().register(PaymentPopup.this);
            }
            return true;
        });
        this.setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss() {
                EventBus.getDefault().unregister(PaymentPopup.this);
            }
        });

        initViews();
        addOrderArrivalWithTx();
    }

    private void addOrderArrivalWithTx() {
        Map<String, Object> option = new HashMap<>();
        option.put("orderCode", orderCode);
        RetrofitClient.getInstance()
                .getNewApiService()
                .addOrderArrivalWithTx(option)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void setOrderNoWithPaymentAmount(String orderNo, double paymentAmount) {
        amount = paymentAmount;
        orderCode = orderNo;
        mPaymentAmountTV.setText(String.format("%s", PriceUtils.formatPrice(paymentAmount,false)));
        getPayGatewayNew("0",orderNo,"1");
//        getPayGatewayPromotion();
    }

    public void setOnPaymentListener(OnPaymentListener onPaymentListener) {
        this.onPaymentListener = onPaymentListener;
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_payment);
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

        mPaymentAmountTV = findViewById(R.id.tv_payment_money);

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

        //getPaymentChannelList();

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
    public void getItemCateData() {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        long paymentConfigId = choiceChannel.getPaymentConfigId();
        options.put("paymentConfigId", paymentConfigId);
        String choiceOuterAppId = choiceChannel.getPayChannel();
        options.put("activityPlatform", "1");
        options.put("orderCode", orderCode);
        options.put("orderAmount", amount);
        options.put("userAgent", "APP");
        RetrofitClient.getInstance()
                .getNewApiService()
                .payAdd(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Log.v("=======",PaymentChannelVO.TYPE_ALI_PAY+"===result=="+choiceOuterAppId);
                    if(PaymentChannelVO.TYPE_ALI_PAY.equals(choiceOuterAppId) ||PaymentChannelVO.TYPE_WE_CHAT.equals(choiceOuterAppId)){
                        PaymentHelper.getInstance().paymentByChannel(choiceOuterAppId, result,getContext(), false);
                    } else if (PaymentChannelVO.TYPE_DD_YL_YSF.equals(choiceOuterAppId)) {
                        JSONObject jsonObject = JSONObject.parseObject(result);
                        JSONObject dataJSON = jsonObject.getJSONObject("data");
                        JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                        String od = paymentMessageJSON.getString("mweb_url");
                        String respReserved = paymentMessageJSON.getString("respReserved");
                        Log.d("=====respReserved==",respReserved);
                        if (AppUtil.isUnionPayInstalled(getContext())) {
                            //webView.loadUrl(od);
                            checkoutYSFOrderPay(respReserved);
                        } else {
                            mFragment.showToast("请先安装云闪付APP");

                            //start(H5WebPaymentFragment.getInstance(od));
                        }
                    }else if (PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(choiceOuterAppId)) {
                        JSONObject jsonObject = JSONObject.parseObject(result);
                        JSONObject dataJSON = jsonObject.getJSONObject("data");
                        JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                        String payStatus = paymentMessageJSON.getString("payStatus");
                        String payResult = paymentMessageJSON.getString("payResult");
                        dismiss();
                        if("PAY_SUCCESS".equals(payStatus)){
                            mFragment.showToast(payResult);
                            mFragment.startWithPop(PaymentResultFragment.newInstance(orderCode, null, amount+"", true, null));
                        } else {
                            mFragment.showToast(payResult);
                            mFragment.startWithPop(PaymentResultFragment.newInstance(orderCode, null, amount+"", false, null, null));
                        }
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();

                });
    }

    @SuppressLint("CheckResult")
    private void doPayment() {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();

        long paymentConfigId = choiceChannel.getPaymentConfigId();
        String appId = choiceChannel.getApp_id();
        options.put("paymentConfigId", paymentConfigId);
        options.put("screen", choiceChannel.getPaymentGateway());
        options.put("orderCode", orderCode);
        options.put("platformId", 0);
        options.put("lang", "zh_CN");
        options.put("platform", "1");
        options.put("promotionId", "");
        options.put("needOrder", 0);
        options.put("payAmount", amount);
        if(PaymentChannelVO.TYPE_DD_YL_WE_CHAT.equals(appId) || PaymentChannelVO.TYPE_BFZ_YL_WE_CHAT.equals(appId)){
            //订单-银联-微信
            DialogUtil.dismissYJGLoadingDialog();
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
                        DialogUtil.dismissLoadingDialog();
                        Log.d("====支付===","=="+result);
                        if (result != null && result.contains("errorMessage")) {
                            final PayFailResult payFailResult = JsonHelper.parseJson2Obj(result, PayFailResult.class);
                            if (payFailResult != null && payFailResult.getErrorMessage() != null) {
                                ToastUtil.alert(getContext(), payFailResult.getErrorMessage());
                            }
                            return;
                        }
                        if(PaymentChannelVO.TYPE_ALI_PAY.equals(appId) ||PaymentChannelVO.TYPE_WE_CHAT.equals(appId) ||
                                PaymentChannelVO.TYPE_CMB_PAY.equals(appId) || PaymentChannelVO.TYPE_CCB_PAY.equals(appId)){
                            PaymentHelper.getInstance().paymentByChannel(appId, result, getContext(), false);
                        }else if(PaymentChannelVO.TYPE_DD_YL_ALI_PAY.equals(appId) ||PaymentChannelVO.TYPE_DD_YL_YSF.equals(appId)
                                || PaymentChannelVO.TYPE_BFZ_YL_ALI_PAY.equals(appId) ||PaymentChannelVO.TYPE_BFZ_YL_YSF.equals(appId)
                                ||PaymentChannelVO.TYPE_BFZ_HLB_ZFB.equals(appId) ||PaymentChannelVO.TYPE_BFZ_HLB_WX.equals(appId)){
                            JSONObject jsonObject = JSONObject.parseObject(result);

                            JSONObject dataJSON = jsonObject.getJSONObject("data");
                            JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                            String od = paymentMessageJSON.getString("mweb_url");
                            String paymentMessage = dataJSON.getString("paymentMessage");
                            if(PaymentChannelVO.TYPE_BFZ_HLB_ZFB.equals(appId)){//合利宝支付宝
                                String payInfo = paymentMessageJSON.getString("payInfo");
                                payZSP(payInfo);
                                return;
                            }
                            if(PaymentChannelVO.TYPE_BFZ_HLB_WX.equals(appId)){//合利宝微信
                                String payInfo = paymentMessageJSON.getString("payInfo");
                                payWeiXIN(payInfo);
                                return;
                            }
                            //webView.loadUrl(od);
                            //mFragment.start(H5WebPaymentFragment.getInstance(od));
                            if(PaymentChannelVO.TYPE_DD_YL_ALI_PAY.equals(appId) || PaymentChannelVO.TYPE_BFZ_YL_ALI_PAY.equals(appId)) {
                                if (AppUtil.isAliPayInstalled(getContext())) {
                                    //webView.loadUrl(od);
                                    checkoutZFBOrderPay(paymentMessage);
                                } else {
                                    ToastUtil.alertCenter(getContext(), "请先安装支付宝");
                                    //mFragment.start(H5WebPaymentFragment.getInstance(od));
                                }
                            }
                            if(PaymentChannelVO.TYPE_DD_YL_YSF.equals(appId) || PaymentChannelVO.TYPE_BFZ_YL_YSF.equals(appId)) {
                                if (AppUtil.isUnionPayInstalled(getContext())) {
                                    //webView.loadUrl(od);
                                    checkoutYSFOrderPay(paymentMessage);
                                } else {
                                    ToastUtil.alertCenter(getContext(), "请先安装云闪付APP");
                                    //mFragment.start(H5WebPaymentFragment.getInstance(od));
                                }
                            }
                            dismiss();
                        }else if(PaymentChannelVO.TYPE_KJ_YL_ALI_PAY.equals(appId) ||PaymentChannelVO.TYPE_KJ_YL_WE_CHAT.equals(appId)){
                            JSONObject jsonObject = JSONObject.parseObject(result);
                            JSONObject dataJSON = jsonObject.getJSONObject("data");
                            JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                            String chnlUrl = paymentMessageJSON.getString("chnlUrl");
                            if(PaymentChannelVO.TYPE_KJ_YL_WE_CHAT.equals(appId)){
                                //跨境购银联微信支付
                                checkoutCmbWXAbroadPay(chnlUrl);
                            }else if(PaymentChannelVO.TYPE_KJ_YL_ALI_PAY.equals(appId)){
                                checkoutZFBAbroadPay(chnlUrl);
                            }
                        }
                    }, throwable -> {
                        DialogUtil.dismissLoadingDialog();
                        ToastUtil.alert(getContext(), throwable.getMessage());
                    });
        }

    }
    private void checkoutYSFOrderPay(String appPayRequest){
        Utils.setPackageName(getContext().getPackageName());
        Intent intent = new Intent(getContext(), MainActivity.class);
        intent.putExtra("orderInfo", appPayRequest);
        //mode 01 测试 00 生产
        intent.putExtra("mode", "00");
        // orderInfo 为 Json 字符串。
        getContext().startActivity(intent);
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

    private void checkoutZFBOrderPay(String appPayRequest){
        UnifyPayRequest msg = new UnifyPayRequest();
        msg.payChannel = UnifyPayRequest.CHANNEL_ALIPAY_MINI_PROGRAM;
        msg.payData = appPayRequest;
        UnifyPayPlugin.getInstance(getContext()).sendPayRequest(msg);
    }

//    private void checkoutYSFOrderPay(String appPayRequest){
//        String tn = "空";
//        try {
//            JSONObject jsonObject = JSONObject.parseObject(appPayRequest);
//            tn = jsonObject.getString("tn");
//        } catch (Exception e1) {
//            e1.printStackTrace();
//        }
//        //UPPayAssistEx.startPay (getContext(), null, null, tn, "00");
//        Log.d("test","云闪付支付 tn = " + tn);
//    }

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
    public void getPayGatewayNew(String isOverseas,String orderCode,String activityPlatform) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPayGatewayWalmart("0", orderCode, "1")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    Log.d("====getMessage==","=="+result.toString());
                    mChannelAdapter.setNewData(PayGatewayInfo.getInstance().getPayGatewayList(result, mIsRecharge, true));
                    if(!result.getCode().equals("0")){
                       mFragment.showToast(""+result.getMessage());
                   }
                }, throwable -> {
//                    mFragment.showToast(""+throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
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
                            if("pay".equals(dataItem.getType())){
                                dataList.add(dataItem);
                            }
                        }
                        getPaymentChannelList(dataList);
                    }else {
                        getPaymentChannelList(null);
                    }

                }, throwable -> {
                    getPaymentChannelList(null);
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getPaymentChannelList(List<PromotionMsgBean.Data> data) {
        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fpsc");
        options.put("orderCode", orderCode);
        options.put("platformId", 0);
        options.put("businessType", 1);

        RetrofitClient.getInstance().getNewApiService()
                .getPayGatewayNew(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(paymentChannelVOList -> {
                    DialogUtil.dismissLoadingDialog();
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

                    mChannelAdapter.setNewData(PayGatewayInfo.getInstance().getPayGatewayList(paymentChannelVOList, mIsRecharge, true));

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    public class PaymentChannelItemAdapter extends BaseQuickAdapter<PaymentChannelVO, BaseViewHolderExt> {

        public PaymentChannelItemAdapter(List data) {
            super(R.layout.popup_payment_channel_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PaymentChannelVO item) {

            boolean isYinLian = false;
            if(item.getPaymentGateway() == 208 || item.getPaymentGateway() == 204
                    || item.getPaymentGateway() == 304){
                isYinLian = true;
            }
            TextView tv_isggouwuka=helper.getView(R.id.tv_isggouwuka);
//            CheckBox cb_item_choice=helper.getView(R.id.cb_item_choice);


            helper.setImageDrawable(R.id.iv_logo_2,mContext.getResources().getDrawable(R.mipmap.flash_pay_icon))
                    .setGone(R.id.iv_logo_2,isYinLian);

            Log.d("====msg==","=="+item.getMsg());
            helper.loadImage(R.id.iv_logo, getContext(), item.getImg())
                    .setText(R.id.tv_channel_name, item.getApp_display_name())
                    .setText(R.id.tv_tips, item.getMsg())
                    .setGone(R.id.tv_tips, !TextUtils.isEmpty(item.getMsg()))
                    .setChecked(R.id.cb_item_choice, item.isChoice());


        }
    }

    public interface OnPaymentListener {
        void onPaymentSuccess();
    }

}
