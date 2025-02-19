package cn.walmart.app.wemwidget.popup;

import static com.tencent.bugly.crashreport.CrashReport.getContext;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chinaums.pppay.unify.UnifyPayPlugin;
import com.chinaums.pppay.unify.UnifyPayRequest;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.event.PayEvent;
import cn.walmart.app.wemother.pay.PaymentHelper;
import cn.walmart.app.wemother.pay.bean.PayFailResult;
import cn.walmart.app.wemmodel.PaymentChannelVO;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.JsonHelper;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemwidget.StateButton;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;


public class PartnersPayPopup extends PopupWindow {

    private final Activity context;
    BaseFragment mFragment;

    StateButton mRechargeBtn;

    RecyclerView mRechargeChannelRV;

    RechargeChannelItemAdapter mRechargeChannelItemAdapter;

    PaymentChannelVO choicePaymentChannelVO;

    LinearLayout ly_bg;

    ImageView iv_close;

    PartnersPayPopup.OnRechargeListener onRechargeListener;

    //添加一个隐藏webview来通过链接打开支付宝
    WebView webView;

    View.OnClickListener onClickListener = v -> {
        switch (v.getId()) {
            case R.id.btn_recharge:
                doRecharge();
                break;
            case R.id.ly_bg:
            case R.id.iv_close:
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
                    ToastUtil.alert(context, "付款成功");
                    if (onRechargeListener != null) {
                        onRechargeListener.onRechargeSuccess();
                    }

                    break;
                case PayEvent.TYPE_PAY_FAIL:

                    ToastUtil.alert(context, "付款失败");
                    break;
                case PayEvent.TYPE_PAY_CANCEL:

                    ToastUtil.alert(context, "付款取消");
                    break;
            }
        //}
    }

    public PartnersPayPopup(Activity context, BaseFragment fragment) {
        super(context);
        this.context = context;
        mFragment = fragment;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.popup_partners_pay, null);

        if (!EventBus.getDefault().isRegistered(PartnersPayPopup.this)) {
            EventBus.getDefault().register(PartnersPayPopup.this);
        }
        this.setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss() {
                EventBus.getDefault().unregister(PartnersPayPopup.this);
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
        options.put("companyId", "3000");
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

    public void setPaymentChannelVOList(List<PaymentChannelVO> paymentChannelVOList) {
        if (paymentChannelVOList == null) {
            return;
        }
        mRechargeChannelItemAdapter.setNewData(paymentChannelVOList);
    }

    private void initViews(View view) {


        mRechargeBtn = view.findViewById(R.id.btn_recharge);
        ly_bg = view.findViewById(R.id.ly_bg);
        iv_close = view.findViewById(R.id.iv_close);

        mRechargeBtn.setOnClickListener(onClickListener);
        ly_bg.setOnClickListener(onClickListener);
        iv_close.setOnClickListener(onClickListener);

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
        mRechargeBtn.setEnabled(choicePaymentChannelVO != null);
    }

    @SuppressLint("CheckResult")
    private void doRecharge() {
        if (choicePaymentChannelVO == null) {
            ToastUtil.alert(context, "请选择支付方式");
            return;
        }

        DialogUtil.showYJGLoadingDialog(context);
        final long channelId = choicePaymentChannelVO.getPaymentConfigId();
        String appId = choicePaymentChannelVO.getApp_id();
        int platformId = choicePaymentChannelVO.getPlatformId();
        if(platformId == 3) {
            if (!AppUtil.isUnionPayInstalled(context)) {
                mFragment.showToast("请先安装云闪付APP");
                return;
            }
        }
        final String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        Map<String, Object> options = new HashMap<>();
        options.put("frontDeductType", 2);
        options.put("inviteMobile", "");
        options.put("mobile", mobile);
        options.put("payOrderType", "12");
        options.put("paymentConfigId", channelId);
        options.put("needOrder", "0");
        options.put("platformId", 0);
        options.put("payAmount", 500);

        if(/*PaymentChannelVO.TYPE_CZ_YL_WE_CHAT.equals(appId)*/platformId == 1){
            DialogUtil.dismissLoadingDialog();
            //银联微信支付
//            options.put("ut", AccountHelper.getInstance().getToken());
            checkoutCmbWXPay(options);
        }else {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .couponRecharge(options)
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
                                platformId == 2 || platformId == 3){
                            JSONObject jsonObject = JSONObject.parseObject(result);
                            JSONObject dataJSON = jsonObject.getJSONObject("data");
                            JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                            String od = paymentMessageJSON.getString("mweb_url");
                            String paymentMessage = dataJSON.getString("paymentMessage");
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
                        }
                    }, throwable -> {
                        DialogUtil.dismissLoadingDialog();
                        ToastUtil.alert(context, throwable.getMessage());
                    });
        }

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
