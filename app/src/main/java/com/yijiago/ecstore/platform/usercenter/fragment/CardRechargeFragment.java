package com.yijiago.ecstore.platform.usercenter.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chinaums.pppay.unify.UnifyPayPlugin;
import com.chinaums.pppay.unify.UnifyPayRequest;
import com.gyf.immersionbar.ImmersionBar;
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
import com.yijiago.ecstore.BuildConfig;
import com.yijiago.ecstore.MainActivity;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.event.PayEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.order.platform.bean2.PayGatewayListBean;
import com.yijiago.ecstore.pay.PaymentHelper;
import com.yijiago.ecstore.pay.bean.PayFailResult;
import com.yijiago.ecstore.pay.bean.PromotionMsgBean;
import com.yijiago.ecstore.pay.bean.RechargeAmountBean;
import com.yijiago.ecstore.pay.model.PayGatewayInfo;
import com.yijiago.ecstore.platform.membercode.mode.PaymentChannelVO;
import com.yijiago.ecstore.platform.usercenter.fragment.Invoicing.InvoicingListFragment;
import com.yijiago.ecstore.popup.ImageCartPopup;
import com.yijiago.ecstore.popup.ImagePopup;
import com.yijiago.ecstore.popup.PromptNewPopup;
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
import com.yijiago.ecstore.widget.SeaEditText;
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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import pub.devrel.easypermissions.EasyPermissions;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import timber.log.Timber;

import com.yijiago.ecstore.popup.PromptIconLeftPopup;

import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/25 17:12
 * @description : 电子购物卡 - 充值界面
 */
public class CardRechargeFragment extends BaseFragment implements View.OnClickListener {

    private static final int CONTACT_PERMISSION = 10011;        // 请求联系人权限
    private static final int PICK_CONTACT_REQUEST_CODE = 10012; // 选择联系人

    @BindView(R.id.recharge_btn)
    StateButton mRechargeBtn;       // 支付按钮
    @BindView(R.id.user_mobile)
    SeaEditText userMobile;
    @BindView(R.id.user_info)
    TextView userInfo;
    @BindView(R.id.iv_goback)
    ImageView ivGoBack;
    @BindView(R.id.select_contact)
    ImageView selectContact;
    @BindView(R.id.iv_question)
    ImageView ivQuestion;
    @BindView(R.id.tv_amount)
    TextView tv_amount;
    @BindView(R.id.user_custom_amount)
    SeaEditText userCustomAmount;
    @BindView(R.id.user_custom_amount_fragment)
    LinearLayout userCustomAmountFragment;
    @BindView(R.id.ly_user_custom_amount_fragment)
    LinearLayout lyUserCustomAmountFragment;
    RecyclerView mRechargeAmountRV;
    RecyclerView mRechargeChannelRV;

    boolean isVip;

    //支付方式
    List<PayGatewayListBean.CommonPayGatewayList> paymentChannelVOList;

    RechargeAmountItemAdapter mRechargeAmountItemAdapter;

    RechargeChannelItemAdapter mRechargeChannelItemAdapter;

    RechargeAmountBean choiceRechargeAmount;

    PaymentChannelVO choicePaymentChannelVO;


    private String getInputAmount;

    private PromptIconLeftPopup promptIconLeftPopup;

    //添加一个隐藏webview来通过链接打开支付宝
    WebView webView;

    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.recharge_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        getMyInfo();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        userCustomAmountFragment.setPadding(ScreenUtil.dp2px(12),0,ScreenUtil.dp2px(12),0);

        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();

        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

        mRechargeBtn.setOnClickListener(this);
        ivGoBack.setOnClickListener(this);
        selectContact.setOnClickListener(this);
        ivQuestion.setOnClickListener(this);

        findViewById(R.id.tv_withdrawal_details).setOnClickListener(this);
        findViewById(R.id.tv_recharge_bill).setOnClickListener(this);
        findViewById(R.id.tv_invoicing).setOnClickListener(this);
        findViewById(R.id.tv_transfer_to_friends).setOnClickListener(this);

        mRechargeAmountItemAdapter = new RechargeAmountItemAdapter(null);
        mRechargeAmountItemAdapter.setOnItemClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.ly_item:
                    // 支付金额选择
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

        mRechargeAmountRV = findViewById(R.id.rv_recharge_amount_list);
        mRechargeAmountRV.addItemDecoration(new GridItemDecoration.Builder(getContext())
                .horSize(ScreenUtil.dp2px(12))
                .showLastDivider(true)
                .build());
        mRechargeAmountRV.setAdapter(mRechargeAmountItemAdapter);

        mRechargeChannelItemAdapter = new RechargeChannelItemAdapter(null);
        mRechargeChannelItemAdapter.setOnItemClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.ly_item:
                    // 支付方式选择
                    userMobile.setFocusable(false);
                    userMobile.setFocusableInTouchMode(true);

                    PaymentChannelVO paymentChannelVO = mRechargeChannelItemAdapter.getItem(position);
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

        mRechargeChannelRV = findViewById(R.id.rv_channel_list);
        mRechargeChannelRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_transparent)
                .sizeResId(R.dimen.dp_16)
                .showLastDivider()
                .build());
        mRechargeChannelRV.setAdapter(mRechargeChannelItemAdapter);

        userMobile.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (!TextUtils.isEmpty(charSequence) && charSequence.length() == 11) {
                    userInfo.setVisibility(View.VISIBLE);
                    getAmount(false, charSequence.toString());
                } else {
                    userInfo.setText("");
                    userInfo.setVisibility(View.GONE);
                }
                verifyRechargeEnable();
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });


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

                        startActivity(new Intent("android.intent.action.VIEW", Uri.parse(url)));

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


        //getMyInfo();
        getRechargeAmount();
        //if(PaymentHelper.TYPE_YIN_LIAN){
            //getPayGatewayNew();
        getPayGatewayPromotion();
        /*}else {
            getPayGateway();
        }*/
        syncCid();

        ShareInfo info = ShareInfo.getInstance();
        ImageCartPopup adImagePopup = new ImageCartPopup(getContext());
        if(!info.isClickCardPopup){
            adImagePopup.showPopupWindow();
        }
        info.setClickCardPopup(true);
    }

    private void syncCid() {
        Map<String, Object> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("idKeyWord", mMobile);

        RetrofitClient.getInstance()
                .getNewApiService()
                .syncCid(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                }, throwable -> {
                });
    }

    private void verifyRechargeEnable() {
        if (choiceRechargeAmount != null && choicePaymentChannelVO != null && isVip && userMobile.getText().length() == 11) {
            mRechargeBtn.setEnabled(true);
        } else {
            mRechargeBtn.setEnabled(false);
        }
    }

    @SuppressLint("CheckResult")
    private void doRecharge() {
        if (choiceRechargeAmount == null || choicePaymentChannelVO == null) {
            ToastUtil.alert(getContext(), "请选择充值金额和支付方式");
            return;
        }


        final String amount;
        if ("0".equals(choiceRechargeAmount.getValue())) {

            getInputAmount = userCustomAmount.getText().toString().replace(",", "");
            if (TextUtils.isEmpty(getInputAmount)) {
                ToastUtil.alertCenter(getContext(), "请输入充值金额");
                return;
            }

            Double getDouble = Double.parseDouble(getInputAmount);
            if (getDouble < 1000) {
                ToastUtil.alertCenter(getContext(), "请输入金额不低于1000");
                return;
            }
            if (getDouble > 20000) {
                ToastUtil.alertCenter(getContext(), "单次充值金额最高不超过20,000元");
                return;
            }
            amount = getInputAmount;
        } else {
            amount = choiceRechargeAmount.getValue();
        }

        DialogUtil.showLoadingDialog(getContext());
        final long channelId = choicePaymentChannelVO.getPaymentConfigId();
        String appId = choicePaymentChannelVO.getApp_id();
        int platformId = choicePaymentChannelVO.getPlatformId();
        Map<String, Object> options = new HashMap<>();
        options.put("screen", choicePaymentChannelVO.getPaymentGateway());
        options.put("payOrderType", "4");
        options.put("paymentConfigId", channelId);
        options.put("needOrder", "0");
        options.put("platformId", 0);
        options.put("lang", "zh_CN");
        options.put("payAmount", amount);
        if (!StringUtil.isEmpty(userMobile.getText())) {
            options.put("mobile", userMobile.getText().toString());
        }
        long mTimeStamp = System.currentTimeMillis();
        options.put("timestamp", mTimeStamp);
        String niCai = geFileFromAssetsForAS(getContext(), "nicai.txt");
        String param = "companyId="+Constant.cz.COMPANY_ID+"&mobile="+userMobile.getText().toString()+"&needOrder="+Constant.cz.NEED_ORDER+"&payAmount="+amount
                +"&payOrderType="+Constant.cz.PAY_ORDER_TYPE+"&paymentConfigId="+channelId+"&platformId="+Constant.cz.PLATFORM_ID+"&timestamp="
                + mTimeStamp+"&secretKey="+niCai;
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
                                ToastUtil.alert(getContext(), payFailResult.getErrorMessage());
                            }
                            return;
                        }
                        if(PaymentChannelVO.TYPE_ALI_PAY.equals(appId) ||PaymentChannelVO.TYPE_WE_CHAT.equals(appId) ||
                                PaymentChannelVO.TYPE_CMB_PAY.equals(appId)) {
                            PaymentHelper.getInstance().paymentByChannel(appId, result, getActivity(), false);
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
                            //start(H5WebPaymentFragment.getInstance(od));
                            if(/*PaymentChannelVO.TYPE_CZ_YL_ALI_PAY.equals(appId)*/platformId == 2) {
                                if (AppUtil.isAliPayInstalled(getContext())) {
                                    //webView.loadUrl(od);
                                    checkoutZFBOrderPay(paymentMessage);
                                } else {
                                    showToast("请先安装支付宝");
                                    //start(H5WebPaymentFragment.getInstance(od));
                                }
                            }
                            if(/*PaymentChannelVO.TYPE_CZ_YL_YSF.equals(appId)*/platformId == 3) {
                                if (AppUtil.isUnionPayInstalled(getContext())) {
                                    //webView.loadUrl(od);
                                    checkoutYSFOrderPay(paymentMessage);
                                } else {
                                    showToast("请先安装云闪付APP");
                                    //start(H5WebPaymentFragment.getInstance(od));
                                }
                            }
                        }
                    }, throwable -> {
                        DialogUtil.dismissLoadingDialog();
                        ToastUtil.alert(getContext(), throwable.getMessage());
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
        Log.v("dasaaaas","appPayRequest=="+appPayRequest);
        UnifyPayRequest msg = new UnifyPayRequest();
        msg.payChannel = UnifyPayRequest.CHANNEL_ALIPAY_MINI_PROGRAM;
        msg.payData = appPayRequest;
        UnifyPayPlugin.getInstance(getContext()).sendPayRequest(msg);
    }

    private void checkoutYSFOrderPay(String appPayRequest){
        Log.v("dasaaaas","appPayRequest=="+appPayRequest);
        String tn = "空";
        try {
            JSONObject jsonObject = JSONObject.parseObject(appPayRequest);
            tn = jsonObject.getString("tn");
            Log.v("dasaaaas","tn=="+tn);
        } catch (Exception e1) {
            e1.printStackTrace();
        }
        //UPPayAssistEx.startPay (getContext(), null, null, tn, "00");
        Log.d("test","云闪付支付 tn = " + tn);
    }

    private void checkoutCmbWXPay(Map<String, Object> options){
        String resData = JSON.toJSONString(options, SerializerFeature.WriteMapNullValue);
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
     * 获取充值金额集合数据
     */
    @SuppressLint("CheckResult")
    private void getRechargeAmount() {
        DialogUtil.showLoadingDialog(getContext());

        RetrofitClient.getInstance()
                .getNewApiService()
                .userCommissionAccount()
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(resultList -> {
                    DialogUtil.dismissLoadingDialog();
                    List<RechargeAmountBean> rechargeAmountBeanList = resultList;
                    //默认选中第一个
                    if(rechargeAmountBeanList.size() > 0){
                        RechargeAmountBean rechargeAmount = rechargeAmountBeanList.get(0);
                        rechargeAmount.setChoice(true);
                        choiceRechargeAmount = rechargeAmount;
                    }

                    mRechargeAmountItemAdapter.setNewData(rechargeAmountBeanList);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    /**
     * 获取支付方式集合数据
     */
    @SuppressLint("CheckResult")
    private void getPayGateway() {
        DialogUtil.showLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fpsc");
        options.put("orderCode", "");
        options.put("platformId", 0);

        RetrofitClient.getInstance()
                .getNewApiService()
                .getPayGateway(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(paymentChannelVOList -> {
                    DialogUtil.dismissLoadingDialog();
                    setPaymentChannelVOList(PayGatewayInfo.getInstance().getPayGatewayList(paymentChannelVOList, false, false));
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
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
                        getPayGatewayNew(dataList);
                    }else {
                        getPayGatewayNew(null);
                    }

                }, throwable -> {
                    getPayGatewayNew(null);
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    /**
     * 获取支付方式集合数据
     */
    @SuppressLint("CheckResult")
    private void getPayGatewayNew(List<PromotionMsgBean.Data> data) {
        DialogUtil.showLoadingDialog(getContext());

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

                    setPaymentChannelVOList(PayGatewayInfo.getInstance().getPayGatewayList(paymentChannelVOList, false, false));
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable);
                    //ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    public void setPaymentChannelVOList(List<PaymentChannelVO> paymentChannelVOList) {
        if (paymentChannelVOList == null) {
            return;
        }
        mRechargeChannelItemAdapter.setNewData(paymentChannelVOList);
    }

    // 获取用户金额
    private void getMyInfo() {
//        MemberInfoBean memberInfoBean = AccountHelper.getInstance().getMemberInfo();
//        if (memberInfoBean != null && memberInfoBean.getData() != null && memberInfoBean.getData().getAccntInfoResponseData() != null) {
//            tv_amount.setText("¥" + memberInfoBean.getData().getAccntInfoResponseData().getYe());
//
//            if (!TextUtils.isEmpty(memberInfoBean.getData().getAuthKeyword())) {
//                userMobile.setText(memberInfoBean.getData().getAuthKeyword());
//            }
//
//            StringBuffer buffer = new StringBuffer();
//            buffer.append("姓名:");
//            if (!TextUtils.isEmpty(memberInfoBean.getData().getName())) {
//                buffer.append(memberInfoBean.getData().getName());
//                buffer.append("  ");
//            }
//            buffer.append("卡号:");
//            if (!TextUtils.isEmpty(memberInfoBean.getData().getCid())) {
//                buffer.append(memberInfoBean.getData().getCid());
//            }
//            userInfo.setText(buffer.toString());
//        } else {
        String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        if (!TextUtils.isEmpty(mobile)) {
            getAmount(true, mobile);
        }
//        }
    }

    /**
     * 通过手机号请求接口获取会员相关信息
     */
    @SuppressLint("CheckResult")
    private void getAmount(boolean isFirst, String mobile) {
        DialogUtil.showLoadingDialog(getContext());

        boolean isMe = false;
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        if (!TextUtils.isEmpty(mMobile) && TextUtils.equals(mMobile, mobile)) {
            isMe = true;
        }
        final boolean isMeM = isMe;

        Map<String, String> options = new HashMap<>();
        options.put("idKeyWord", mobile);
        options.put("companyId", "2100001");
        options.put("idType", "2");

        RetrofitClient.getInstance()
                .getNewApiService()
                .queryMemberInfo(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(memberInfoBean -> {
                    DialogUtil.dismissLoadingDialog();

                    if (memberInfoBean.getData() != null) {
                        if (isMeM && memberInfoBean.getData().getAccntInfoResponseData() != null) {
                            userInfo.setVisibility(View.VISIBLE);

                            AccountHelper.getInstance().setMemberInfo(memberInfoBean);
                            tv_amount.setText("¥" + memberInfoBean.getData().getAccntInfoResponseData().getYe());
                        }

                        if (isFirst && !TextUtils.isEmpty(memberInfoBean.getData().getAuthKeyword())) {
                            userMobile.setText(memberInfoBean.getData().getAuthKeyword());
                        }

                        StringBuffer buffer = new StringBuffer();
                        buffer.append("姓名: ");
                        if (!TextUtils.isEmpty(memberInfoBean.getData().getName())) {
                            String name = memberInfoBean.getData().getName();
                            if (name.length() > 1) {
                                buffer.append(name.substring(0, 1));
                                String n = name.substring(1, name.length());
                                for (int i = 0; i < n.length(); i++) {
                                    buffer.append("*");
                                }
                            } else {
                                buffer.append(name);
                            }
                        }
                        buffer.append("   卡号: ");
                        if (!TextUtils.isEmpty(memberInfoBean.getData().getCid())) {
                            String cid = memberInfoBean.getData().getCid().replaceAll("(\\d{5})\\d{4}(\\d{4})", "$1****$2");
                            buffer.append(cid);
                        }
                        userInfo.setText(buffer.toString());
                        isVip = true;
                        verifyRechargeEnable();
                        if (!isMeM) {
                            confirmCancelSettlement();
                        }
                    } else {
                        userInfo.setText("姓名:    卡号: ");
                        userInfo.setVisibility(View.GONE);
                        tv_amount.setText("¥0");
                        isVip = false;
                        verifyRechargeEnable();
                        showToast("该账号非联盛会员，无法进行充值");
                    }

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 返回确认弹框
     */
    protected void confirmCancelSettlement() {

        if (promptIconLeftPopup == null) {
            promptIconLeftPopup = new PromptIconLeftPopup(getContext());
            promptIconLeftPopup.setTitle("沃尔玛提醒您，请勿轻信他人，谨防电信诈骗,网络刷单,充值陷阱！！！");
            promptIconLeftPopup.setContent("该号码并非您登录的会员手机号，请确认是否继续为此账号充值？");
            promptIconLeftPopup.setLeftText("取消");
            promptIconLeftPopup.setRightText("确定");
            promptIconLeftPopup.withLeftClick(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    userMobile.setText("");
                }
            });
            promptIconLeftPopup.showPopupWindow();
        } else {
            if (!promptIconLeftPopup.isShowing()) {
                promptIconLeftPopup.showPopupWindow();
            }

        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.iv_question:
                // 右上角 - 问号
                QuickPopupBuilder.with(getContext())
                        .contentView(R.layout.popup_recharge_intro)
                        .config(QuickPopupConfig.generateDefault()
                                .withClick(R.id.iv_close, null, true))
                        .show();
                break;
            case R.id.recharge_btn:
                // 立即充值
                /*if(PaymentHelper.TYPE_YIN_LIAN){
                    doRechargeNew();
                }else {*/
                    doRecharge();
                //}
                break;
            case R.id.select_contact:
                // 联系人按钮
                pickContactsSafe();
                break;
            case R.id.tv_withdrawal_details:
                // 跳转 - 消费明细
                start(new ConsumptionDetailsListFragment());
                break;
            case R.id.tv_recharge_bill:
                // 跳转 - 充值账单
                start(new RechargeBillListFragment());
                break;
            case R.id.tv_invoicing:
                // 跳转 - 开发票
                start(new InvoicingListFragment());
                break;
            case R.id.tv_transfer_to_friends:
                // 跳转 - 转赠
                transferToFriends();
                break;
        }
    }

    private void transferToFriends() {
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(getContext(), appId);

        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = Constant.isOnline() ? "gh_2bdd4e3d12f4" : "gh_328ab3fa25c1"; // 填小程序原始id
        req.path = "pages/redPacket/pages/shoppingCardTransfer/index";                  ////拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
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
        // 可选打开 开发版，体验版和正式版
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

    // 选择联系人
    private void pickContactsSafe() {
        String[] permissions = needPermissions();
        if (EasyPermissions.hasPermissions(getContext(), permissions)) {
            pickContacts();
        } else {
            EasyPermissions.requestPermissions(this, getContext().getString(R.string.app_name) +
                    "需要获取您的联系人", CONTACT_PERMISSION, permissions);
        }
    }

    // 联系人所需权限
    private String[] needPermissions() {
        return new String[]{Manifest.permission.READ_CONTACTS};
    }

    // 查看联系人
    private void pickContacts() {
        Intent intent = new Intent();
        intent.setAction(Intent.ACTION_PICK);
        intent.addCategory(Intent.CATEGORY_DEFAULT);
        intent.setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);
        startActivityForResult(intent, PICK_CONTACT_REQUEST_CODE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        /*if(mPayHelper != null && mPaying){
            mPayHelper.onActivityResult(requestCode, resultCode, data, mActivity);
        }*/
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case PICK_CONTACT_REQUEST_CODE: {
                    //返回的联系人
                    ContentResolver contentResolver = getContext().getContentResolver();
                    Uri uri = data.getData();

                    Cursor cursor = contentResolver.query(uri, null, null, null, null, null);
                    if (cursor != null && cursor.moveToFirst()) {

                        String id = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts._ID));

                        String mobile = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                        cursor.close();

                        if (StringUtil.isEmpty(mobile)) {
                            Cursor mobileCursor = contentResolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                                    null, ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + id,
                                    null, null, null);

                            if (mobileCursor != null) {
                                while (mobileCursor.moveToNext()) {
                                    mobile = mobileCursor.getString(mobileCursor.getColumnIndex(ContactsContract
                                            .CommonDataKinds.Phone.NUMBER));
                                    if (!StringUtil.isEmpty(mobile)) {
                                        break;
                                    }
                                }
                                mobileCursor.close();
                            }
                        }

                        if (!StringUtil.isEmpty(mobile)) {
                            mobile = mobile.replaceAll("[-\\s]", "");
                            mobile = mobile.replaceAll("\\+86", "");
                            userMobile.setText(mobile);
                            getAmount(false, mobile);
                            break;
                        }
                    }

                    if (cursor != null) {
                        cursor.close();
                    }

                }
                break;
            }
        }
    }

    //支付回调
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayEvent(PayEvent event) {
        if (!PaymentHelper.getInstance().isRecharge()) {
            switch (event.getType()) {
                case PayEvent.TYPE_PAY_SUCCESS:
                    showToast("支付成功");
                    String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
                    if (!TextUtils.isEmpty(mobile)) {
                        getAmount(false, mobile);
                    }
                    break;
                case PayEvent.TYPE_PAY_FAIL:
                    showToast("支付失败");
                    break;
                case PayEvent.TYPE_PAY_CANCEL:
                    showToast("支付取消");
                    break;
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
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
                    .loadImage(R.id.iv_logo, getContext(), item.getImg())
                    .setText(R.id.tv_promotion_msg, item.getApp_des())
                    .setGone(R.id.tv_promotion_msg, !TextUtils.isEmpty(item.getApp_des()))
                    .setText(R.id.tv_channel_name, item.getApp_display_name());
        }
    }

}
