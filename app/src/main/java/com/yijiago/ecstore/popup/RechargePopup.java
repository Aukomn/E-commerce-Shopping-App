package com.yijiago.ecstore.popup;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.base.network.transform.ResultTransformFunction;
import com.yijiago.ecstore.event.PayEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.order.platform.bean2.PayGatewayListBean;
import com.yijiago.ecstore.pay.PaymentHelper;
import com.yijiago.ecstore.pay.bean.OrderVO;
import com.yijiago.ecstore.pay.bean.PayFailResult;
import com.yijiago.ecstore.pay.bean.RechargeAmountBean;
import com.yijiago.ecstore.pay.model.RechargeAmount;
import com.yijiago.ecstore.platform.membercode.mode.PaymentChannelVO;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.H5WebPaymentFragment;
import com.yijiago.ecstore.utils.JsonHelper;
import com.yijiago.ecstore.utils.MD5Utils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TimeUtils;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.yijiago.ecstore.widget.SeaEditText;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

import android.widget.PopupWindow;
import android.widget.Toast;


public class RechargePopup extends PopupWindow {

    private Activity context;
    BaseFragment mFragment;

    List<PayGatewayListBean.CommonPayGatewayList> paymentChannelVOList;

    StateButton mRechargeBtn;

    RecyclerView mRechargeAmountRV;

    RecyclerView mRechargeChannelRV;

    RechargeAmountItemAdapter mRechargeAmountItemAdapter;

    RechargeChannelItemAdapter mRechargeChannelItemAdapter;

    RechargeAmountBean choiceRechargeAmount;

    PaymentChannelVO choicePaymentChannelVO;

    String paymentId;

    LinearLayout userCustomAmountFragment;
    LinearLayout lyUserCustomAmountFragment;
    SeaEditText userCustomAmount;

    String inputAmount;

    LinearLayout ly_bg;

    RechargePopup.OnRechargeListener onRechargeListener;

    //添加一个隐藏webview来通过链接打开支付宝
    WebView webView;

    View.OnClickListener onClickListener = v -> {
        switch (v.getId()) {
            case R.id.btn_recharge:
                /*if(PaymentHelper.TYPE_YIN_LIAN){
                    doRechargeNew();
                }else {*/
                    doRecharge();
                //}
                break;
            case R.id.ly_bg:
                dismiss();
                break;
        }
    };

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayEvent(PayEvent event) {
        //if (PaymentHelper.getInstance().isRecharge()) {
            final int eventType = event.getType();
            switch (eventType) {
                case PayEvent.TYPE_PAY_SUCCESS:
                    ToastUtil.alert(context, "充值成功");
                    if (onRechargeListener != null) {
                        onRechargeListener.onRechargeSuccess();
                    }

                    break;
                case PayEvent.TYPE_PAY_FAIL:

                    ToastUtil.alert(context, "充值失败");
                    break;
                case PayEvent.TYPE_PAY_CANCEL:

                    ToastUtil.alert(context, "充值取消");
                    break;
            }
        //}
    }

    public RechargePopup(Activity context, BaseFragment fragment) {
        super(context);
        this.context = context;
        mFragment = fragment;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.popup_recharge, null);

        if (!EventBus.getDefault().isRegistered(RechargePopup.this)) {
            EventBus.getDefault().register(RechargePopup.this);
        }
        this.setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss() {
                EventBus.getDefault().unregister(RechargePopup.this);
            }
        });

        //设置SelectPicPopupWindow的View
        this.setContentView(view);

        //设置SelectPicPopupWindow弹出窗体的宽
        this.setWidth(LinearLayout.LayoutParams.MATCH_PARENT);
        //设置SelectPicPopupWindow弹出窗体的高
        this.setHeight(LinearLayout.LayoutParams.MATCH_PARENT);
        //设置SelectPicPopupWindow弹出窗体可点击
        this.setFocusable(true);
        //设置SelectPicPopupWindow弹出窗体动画效果
        this.setAnimationStyle(R.style.take_photo_anim);
        //实例化一个ColorDrawable颜色为半透明
        ColorDrawable dw = new ColorDrawable(0xb0000000);
        //设置SelectPicPopupWindow弹出窗体的背景
        this.setBackgroundDrawable(dw);

        initViews(view);

        syncCid();

        loadMemberInfo();
    }

    @SuppressLint("CheckResult")
    private void loadMemberInfo() {

        String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        Map<String, String> options = new HashMap<>();
        options.put("idKeyWord", mobile);
        options.put("companyId", "2100001");
        options.put("idType", "2");

        RetrofitClient.getInstance()
                .getNewApiService()
                .queryMemberInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(memberInfoBean -> {

                    if (memberInfoBean.getData() == null && memberInfoBean.getMessage() != null) {
                        ToastUtil.alertCenter(context, memberInfoBean.getMessage());
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void syncCid() {
        Map<String, Object> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("idKeyWord", mMobile);

        RetrofitClient.getInstance()
                .getNewApiService()
                .syncCid(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                }, throwable -> {
                });
    }

    public void setOnRechargeListener(OnRechargeListener onRechargeListener) {
        this.onRechargeListener = onRechargeListener;
    }

    private void getRechargeAmount() {
        RetrofitClient.getInstance().getNewApiService()
                .userCommissionAccount()
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(resultList -> {
                    DialogUtil.dismissLoadingDialog();
                    List<RechargeAmountBean> rechargeAmountBeanList = resultList;
                    mRechargeAmountItemAdapter.setNewData(rechargeAmountBeanList);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(context, throwable.getMessage());
                });
    }

    public void setPaymentChannelVOList(List<PaymentChannelVO> paymentChannelVOList) {
        if (paymentChannelVOList == null) {
            return;
        }
        getRechargeAmount();
        mRechargeChannelItemAdapter.setNewData(paymentChannelVOList);
    }

    private void initViews(View view) {


        mRechargeBtn = view.findViewById(R.id.btn_recharge);
        userCustomAmount = view.findViewById(R.id.user_custom_amount);
        userCustomAmountFragment = view.findViewById(R.id.user_custom_amount_fragment);
        lyUserCustomAmountFragment = view.findViewById(R.id.ly_user_custom_amount_fragment);
        ly_bg = view.findViewById(R.id.ly_bg);

        userCustomAmountFragment.setPadding(ScreenUtil.dp2px(12), 0, ScreenUtil.dp2px(12), 0);

        userCustomAmount.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // TODO Auto-generated method stub

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
                // TODO Auto-generated method stub

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!StringUtil.touzi_ed_values22.equals(userCustomAmount.getText().toString().trim().replaceAll(",", ""))) {
                    userCustomAmount.setText(StringUtil.addComma(userCustomAmount.getText().toString().trim().replaceAll(",", ""), userCustomAmount));
                    userCustomAmount.setSelection(StringUtil.addComma(userCustomAmount.getText().toString().trim().replaceAll(",", ""), userCustomAmount).length());
                }


            }
        });


        mRechargeBtn.setOnClickListener(onClickListener);
        ly_bg.setOnClickListener(onClickListener);


        mRechargeAmountItemAdapter = new RechargeAmountItemAdapter(null);
        mRechargeAmountItemAdapter.setOnItemClickListener((adapter, view2, position) -> {
            switch (view2.getId()) {
                case R.id.ly_item:
                    final RechargeAmountBean rechargeAmount = mRechargeAmountItemAdapter.getItem(position);
                    if ("0".equals(rechargeAmount.getValue())) {
                        //自定义金额显示输入金额框
                        lyUserCustomAmountFragment.setVisibility(View.VISIBLE);
                    } else {
                        //自定义金额隐藏输入金额框
                        lyUserCustomAmountFragment.setVisibility(View.GONE);
                        userCustomAmount.setText("");
                    }
                    if (!rechargeAmount.isChoice()) {
                        for (RechargeAmountBean item : mRechargeAmountItemAdapter.getData()) {
                            item.setChoice(false);
                        }
                        rechargeAmount.setChoice(true);
                        mRechargeAmountItemAdapter.notifyDataSetChanged();
                    }
                    choiceRechargeAmount = rechargeAmount;

                    verifyRechargeEnable();

                    break;
            }
        });

        mRechargeAmountRV = view.findViewById(R.id.rv_recharge_amount_list);
        mRechargeAmountRV.addItemDecoration(new GridItemDecoration.Builder(context)
                .horSize(ScreenUtil.dp2px(12))
                .showLastDivider(true)
                .build());
        mRechargeAmountRV.setAdapter(mRechargeAmountItemAdapter);

        mRechargeChannelItemAdapter = new RechargeChannelItemAdapter(null);
        mRechargeChannelItemAdapter.setOnItemClickListener((adapter, view2, position) -> {
            switch (view2.getId()) {
                case R.id.ly_item:
                    final PaymentChannelVO paymentChannelVO = mRechargeChannelItemAdapter.getItem(position);
                    if (!paymentChannelVO.isChoice()) {
                        for (PaymentChannelVO item : mRechargeChannelItemAdapter.getData()) {
                            item.setChoice(false);
                        }
                        paymentChannelVO.setChoice(true);
                        mRechargeChannelItemAdapter.notifyDataSetChanged();
                    }

                    choicePaymentChannelVO = paymentChannelVO;

                    verifyRechargeEnable();
                    break;
            }
        });

        mRechargeChannelRV = view.findViewById(R.id.rv_channel_list);
        mRechargeChannelRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(context)
                .colorResId(R.color.color_transparent)
                .sizeResId(R.dimen.dp_16)
                .showLastDivider()
                .build());
        mRechargeChannelRV.setAdapter(mRechargeChannelItemAdapter);

        webView = view.findViewById(R.id.for_alipay_web);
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

                        context.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(url)));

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

    private void verifyRechargeEnable() {
        if (choiceRechargeAmount != null && choicePaymentChannelVO != null) {
            mRechargeBtn.setEnabled(true);
        } else {
            mRechargeBtn.setEnabled(false);
        }
    }

    @SuppressLint("CheckResult")
    private void doRecharge() {
        if (choiceRechargeAmount == null || choicePaymentChannelVO == null) {
            ToastUtil.alert(context, "请选择充值金额和支付方式");
            return;
        }

        final String amount;
        if ("0".equals(choiceRechargeAmount.getValue())) {
            inputAmount = userCustomAmount.getText().toString().replace(",", "");
            if (TextUtils.isEmpty(inputAmount)) {
                ToastUtil.alertCenter(context, "请输入充值金额");
                return;
            }
            Double getDouble = Double.parseDouble(inputAmount);
            if (getDouble < 1000) {
                ToastUtil.alertCenter(context, "请输入金额不低于1000");
                return;
            }
            if (getDouble > 20000) {
                ToastUtil.alertCenter(context, "单次充值金额最高不超过20,000元");
                return;
            }
            amount = inputAmount;
        } else {
            amount = choiceRechargeAmount.getValue();
        }

        DialogUtil.showYJGLoadingDialog(context);
        final long channelId = choicePaymentChannelVO.getPaymentConfigId();
        String appId = choicePaymentChannelVO.getApp_id();
        int platformId = choicePaymentChannelVO.getPlatformId();
        final String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        Map<String, Object> options = new HashMap<>();
        options.put("screen", choicePaymentChannelVO.getPaymentGateway());
        options.put("mobile", mobile);
        options.put("payOrderType", "4");
        options.put("paymentConfigId", channelId);
        options.put("needOrder", "0");
        options.put("platformId", 0);
        options.put("lang", "zh_CN");
        options.put("payAmount", amount);
        options.put("timestamp", TimeUtils.getInstance().getTimeStamp());
        String niCai = geFileFromAssetsForAS(context, "nicai.txt");
        String param = "companyId="+Constant.cz.COMPANY_ID+"&mobile="+mobile+"&needOrder="+Constant.cz.NEED_ORDER+"&payAmount="+amount
                +"&payOrderType="+Constant.cz.PAY_ORDER_TYPE+"&paymentConfigId="+channelId+"&platformId="+Constant.cz.PLATFORM_ID+"&timestamp="
                + TimeUtils.getInstance().getTimeStamp()+"&secretKey="+niCai;
        String sign = MD5Utils.getMd5Decode(param).toUpperCase();
        options.put("sign", sign);

        if(/*PaymentChannelVO.TYPE_CZ_YL_WE_CHAT.equals(appId)*/platformId == 1 && !("702".equals(appId) || "703".equals(appId))){
            DialogUtil.dismissLoadingDialog();
            //银联微信支付
            options.put("ut", AccountHelper.getInstance().getToken());
            checkoutCmbWXPay(options);
        }else {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .createPayWithCard(options)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        DialogUtil.dismissLoadingDialog();
                        if (result != null && result.contains("errorMessage")) {
                            final PayFailResult payFailResult = JsonHelper.parseJson2Obj(result, PayFailResult.class);
                            if (payFailResult != null && payFailResult.getErrorMessage() != null) {
                                ToastUtil.alert(context, payFailResult.getErrorMessage());
                            }
                            return;
                        }
                        if(PaymentChannelVO.TYPE_ALI_PAY.equals(appId) ||PaymentChannelVO.TYPE_WE_CHAT.equals(appId) ||
                                PaymentChannelVO.TYPE_CMB_PAY.equals(appId)) {
                            PaymentHelper.getInstance().paymentByChannel(appId, result, context, true);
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
                                if (AppUtil.isAliPayInstalled(context)) {
                                    //webView.loadUrl(od);
                                    checkoutZFBOrderPay(paymentMessage);
                                } else {
                                    ToastUtil.alertCenter(context, "请先安装支付宝");
                                    //mFragment.start(H5WebPaymentFragment.getInstance(od));
                                }
                            }
                            if(/*PaymentChannelVO.TYPE_CZ_YL_YSF.equals(appId)*/platformId == 3) {
                                if (AppUtil.isUnionPayInstalled(context)) {
                                    //webView.loadUrl(od);
                                    checkoutYSFOrderPay(paymentMessage);
                                } else {
                                    ToastUtil.alertCenter(context, "请先安装云闪付APP");
                                    //mFragment.start(H5WebPaymentFragment.getInstance(od));
                                }
                            }
                            dismiss();
                        }
                    }, throwable -> {
                        DialogUtil.dismissLoadingDialog();
                        ToastUtil.alert(context, throwable.getMessage());
                    });
        }

    }

    public static String geFileFromAssetsForAS(Context context, String fileName) {
        if (context == null || TextUtils.isEmpty(fileName)) {
            return null;
        }

        StringBuilder s = new StringBuilder("");
        try {
            InputStreamReader in = new InputStreamReader(context.getClass().getClassLoader().getResourceAsStream("assets/" + fileName));
            BufferedReader br = new BufferedReader(in);
            String line;
            while ((line = br.readLine()) != null) {
                s.append(line);
            }
            return s.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void payWeiXIN(String sdkInfo){
        MNRequestParams params = new MNRequestParams();
        params.setPayInfo(sdkInfo);
        MNApi.INSTANCE.startPay(context, params, new MNCallbackInterface() {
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


        ZSPPayApi.INSTANCE.startPay(context, param, new IPayListener() {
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
                Toast.makeText(context, "code:" + code + " desc:" + desc, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkoutZFBOrderPay(String appPayRequest){
        UnifyPayRequest msg = new UnifyPayRequest();
        msg.payChannel = UnifyPayRequest.CHANNEL_ALIPAY_MINI_PROGRAM;
        msg.payData = appPayRequest;
        UnifyPayPlugin.getInstance(context).sendPayRequest(msg);
    }

    private void checkoutYSFOrderPay(String appPayRequest){
        String tn = "空";
        try {
            JSONObject jsonObject = JSONObject.parseObject(appPayRequest);
            tn = jsonObject.getString("tn");
        } catch (Exception e1) {
            e1.printStackTrace();
        }
        //UPPayAssistEx.startPay (context, null, null, tn, "00");
        Log.d("test","云闪付支付 tn = " + tn);
    }

    @SuppressLint("CheckResult")
    private void doRechargeNew() {
        if (choiceRechargeAmount == null || choicePaymentChannelVO == null) {
            ToastUtil.alert(context, "请选择充值金额和支付方式");
            return;
        }

        final String amount;
        if ("0".equals(choiceRechargeAmount.getValue())) {
            inputAmount = userCustomAmount.getText().toString().replace(",", "");
            if (TextUtils.isEmpty(inputAmount)) {
                ToastUtil.alertCenter(context, "请输入充值金额");
                return;
            }
            Double getDouble = Double.parseDouble(inputAmount);
            if (getDouble < 1000) {
                ToastUtil.alertCenter(context, "请输入金额不低于1000");
                return;
            }
            amount = inputAmount;
        } else {
            amount = choiceRechargeAmount.getValue();
        }


        final long channelId = choicePaymentChannelVO.getPaymentConfigId();
        String appId = choicePaymentChannelVO.getApp_id();
        final String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        Map<String, Object> options = new HashMap<>();
        options.put("screen", choicePaymentChannelVO.getPaymentGateway());
        options.put("mobile", mobile);
        options.put("payOrderType", "4");
        options.put("paymentConfigId", channelId);
        options.put("needOrder", "0");
        options.put("platformId", 0);
        options.put("lang", "zh_CN");
        options.put("payAmount", amount);

        if("wxpayApp".equals(appId)){
            DialogUtil.dismissLoadingDialog();
            //银联微信支付
            options.put("ut", AccountHelper.getInstance().getToken());
            checkoutCmbWXPay(options);
        }else if("alipayApp".equals(appId) || "flashPayment".equals(appId)){
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .createPay(options)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        DialogUtil.dismissLoadingDialog();
                        /*PaymentHelper.getInstance().paymentByChannel(appId, result, context, true);*/
                        JSONObject jsonObject = JSONObject.parseObject(result);
                        JSONObject dataJSON = jsonObject.getJSONObject("data");
                        JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                        String od = paymentMessageJSON.getString("mweb_url");
                        webView.loadUrl(od);
                    }, throwable -> {
                        DialogUtil.dismissLoadingDialog();
                        ToastUtil.alert(context, throwable.getMessage());
                    });
        }

    }

    private void checkoutCmbWXPay(Map<String, Object> options){
        String resData = JSON.toJSONString(options, SerializerFeature.WriteMapNullValue);
        Log.v("sasasassaa","=="+resData);
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(context, appId);

        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = "gh_2bdd4e3d12f4"; // 填小程序原始id
        req.path = "pages/expand/pages/h5Payment/index?unionPay="+resData;                  ////拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
        req.miniprogramType = Constant.isOnline() ? WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE : WXLaunchMiniProgram.Req.MINIPROGRAM_TYPE_PREVIEW;
        api.sendReq(req);
    }


    public class RechargeAmountItemAdapter extends BaseQuickAdapter<RechargeAmountBean, BaseViewHolderExt> {

        public RechargeAmountItemAdapter(@Nullable List<RechargeAmountBean> data) {
            super(R.layout.popup_recharge_money_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, RechargeAmountBean item) {
            helper.setSelected(R.id.ly_item, item.isChoice())
                    .setTextColorRes(R.id.tv_obtain_amount, item.isChoice() ? R.color.color_white : R.color.color_757575)
                    .setTextColorRes(R.id.tv_amount, item.isChoice() ? R.color.color_white : R.color.card_red_color)
                    .setText(R.id.tv_obtain_amount, item.getDesc())
                    .setGone(R.id.tv_obtain_amount, !StringUtil.isEmpty(item.getDesc()))
                    .setText(R.id.tv_amount, item.getName());
        }
    }

    public class RechargeChannelItemAdapter extends BaseQuickAdapter<PaymentChannelVO, BaseViewHolderExt> {
        public RechargeChannelItemAdapter(@Nullable List<PaymentChannelVO> data) {
            super(R.layout.popup_recharge_channel_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PaymentChannelVO item) {
            helper.setSelected(R.id.ly_item, item.isChoice())
                    .loadImage(R.id.iv_logo, context, item.getImg())
                    .setText(R.id.tv_promotion_msg, item.getApp_des())
                    .setGone(R.id.tv_promotion_msg, !TextUtils.isEmpty(item.getApp_des()))
                    .setText(R.id.tv_channel_name, item.getApp_display_name());
        }
    }

    public interface OnRechargeListener {
        void onRechargeSuccess();
    }

}
