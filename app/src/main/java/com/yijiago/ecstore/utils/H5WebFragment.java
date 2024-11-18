package com.yijiago.ecstore.utils;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebBackForwardList;
import android.webkit.WebChromeClient;
import android.webkit.WebHistoryItem;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.gyf.immersionbar.ImmersionBar;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.bean.JsRO;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.coupon.fragment.MyCouponFragment;
import com.yijiago.ecstore.event.PayEvent;
import com.yijiago.ecstore.order.o2ohome.fragment.UserAgreementInfoFragment;
import com.yijiago.ecstore.pay.PaymentHelper;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.membercode.fragment.MemberCodeFragment;
import com.yijiago.ecstore.popup.OpenVipPaymentPopup;
import com.yijiago.ecstore.widget.MyWebView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URISyntaxException;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 创建时间：2021/9/22
 * 作者：李超
 */
public class H5WebFragment extends BaseFragment  {
    private String url;
    private String mPayCallback;

    public static H5WebFragment getInstance(String url) {
        H5WebFragment h5MapFragment = new H5WebFragment();
        Bundle bundle = new Bundle();
        bundle.putString("url", url);
        h5MapFragment.setArguments(bundle);
        return h5MapFragment;
    }

    private MyWebView webView;
    private RelativeLayout ly_title_bar;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_h5_web;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @SuppressLint("JavascriptInterface")
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        this.url = getArguments().getString("url");
        webView = findViewById(R.id.webview);
        ly_title_bar = findViewById(R.id.ly_title_bar);
        webView.setWebViewClient(mWebViewClient);
        webView.addJavascriptInterface(this, "android");
        findViewById(R.id.iv_goback).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(webView.canGoBack()){
                    webView.goBack();
                } else {
                    pop();
                }
            }
        });
        webView.loadUrl(url);


        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onReceivedTitle(WebView view, String title) {
                getWebTitle();
            }
        });

        getPhoneInfo();

    }

    String deviceId;
    String deviceName;
    int simCardCount;
    String macAddr;
    String lbs;
    private void getPhoneInfo() {
        //android10.0 DeviceId获取不到,暂时用ANDROID_ID
        deviceId = Settings.Secure.getString(getContext().getApplicationContext().getContentResolver(), Settings.Secure.ANDROID_ID);
        deviceName = Build.MODEL;
        TelephonyManager manager = (TelephonyManager)getContext().getSystemService(getContext().TELEPHONY_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            simCardCount = manager.getPhoneCount();
        }
        WifiManager wifi = (WifiManager)getContext().getApplicationContext().getSystemService(getContext().WIFI_SERVICE);
        WifiInfo info = wifi.getConnectionInfo();
        macAddr = info.getMacAddress();
        if(!StringUtil.isEmpty(macAddr)){
            macAddr = macAddr.replaceAll(":","-");
        }
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 0.0;
        double longitude = 0.0;
        if (latLng != null) {
            latitude = latLng.latitude;
            longitude = latLng.longitude;
            lbs = zHuan(latLng.latitude) + "/" + zHuan(latLng.longitude);
        }
    }

    private void phoneInfoResult(String callback) {
        JSONObject result = new JSONObject();
        try {
            result.put("deviceId", deviceId);
            result.put("deviceName", deviceName);
            result.put("simCardCount", simCardCount);
            result.put("macAddr", macAddr);
            result.put("lbs", lbs);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        String info = result.toString();
        if (StringUtil.isEmpty(callback)) {
            callback = "window.payTradeInfo";
        }
        //调用js
        evaluateJavascript(callback + "(" + info + ")");
    }

    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("0.00");
        return df.format(f);
    }

    @JavascriptInterface
    public void postMessage(final String msg) {
        getActivity().runOnUiThread(() -> {
            final JsRO result = JsonHelper.parseJson2Obj(msg, JsRO.class);

            try {
                switch (result.getType()) {
                    case JsRO.TYPE_PAYMENT:
                        onPayment(result.getData().getString("payData"),
                                result.getData().getString("payType"),
                                result.getData().getString("callback"));
                        break;
                    case JsRO.TYPE_BROWSER:
                        openLink(result.getData().getString("link"));
                        break;
                    case JsRO.TYPE_HIDE:
                        boolean isShow = result.getData().getBoolean("isShowTitle");
                        onHideOrShowTitle(isShow);
                        break;
                    case JsRO.TYPE_GO_MY_COUPON:
                        goMyCoupon();
                        break;
                    case JsRO.TYPE_CASH_COUPON:
                        String payData = result.getData().getString("payData");
                        toBuyCashCoupon(payData);
                        break;
                    case JsRO.TYPE_GO_DETAILS:
                        String mpId = result.getData().getString("mpId");
                        start(GoodsDetailFragment.newInstance(mpId));
                        break;
                    case JsRO.TYPE_PHONE_INFO:
                        phoneInfoResult(result.getData().getString("callback"));
                        break;
                    case JsRO.TYPE_ENTRY_TERMS:
                        start(UserAgreementInfoFragment.newInstance(result.getData().getString("entryType")));
                        break;
                    case JsRO.TYPE_BACK:
                        if(webView.canGoBack()){
                            webView.goBack();
                        } else {
                            pop();
                        }
                        break;
                    case JsRO.TYPE_MEMBER_CODE:
                        startWithPop(new MemberCodeFragment());
                        break;
                    case JsRO.TYPE_SHARE_FRIEND:
                        String picData = result.getData().getString("picData");
                        sharePic(picData);
                        break;
                }
            } catch (JSONException e) {
                showToast("参数无法解析" + e.getMessage());
                Timber.e(e, e.getMessage());
            }
        });
    }

    private void sharePic(String picData) {
        if(!StringUtil.isEmpty(picData) && picData.startsWith("http")){
            setSharedImageURL(picData);
            return;
        }
        String s = picData.replace("data:image/png;base64,", "");
        byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
        Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneSession, decodedByte);
    }

    public void setSharedImageURL(String sharedImageURL) {
        Glide.with(getContext()).asBitmap().load(sharedImageURL).into(new SimpleTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneSession, resource);
            }
        });
    }

    OpenVipPaymentPopup mPaymentPopup;
    private void toBuyCashCoupon(String payData) {
        Map<String, Object> map = getMapForJson(payData);
        mPaymentPopup = new OpenVipPaymentPopup(getContext(),this,true);
        mPaymentPopup.setOnPaymentListener(() -> {
            //付款成功，刷新界面
        });
        mPaymentPopup.setCouponPayMap(map);
        mPaymentPopup.showPopupWindow();
    }

    private void goMyCoupon() {
        SupportFragment fragment = (SupportFragment) getParentFragment();
        if (fragment == null) {
            fragment = this;
        }
        fragment.start(new MyCouponFragment());
    }

    private void openLink(String link) {
        Intent intent = new Intent();
        intent.setAction("android.intent.action.VIEW");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Uri content = Uri.parse(link);
        intent.setData(content);
        getContext().startActivity(intent);
    }

    @SuppressLint("CheckResult")
    private void onPayment(String payData, String payType, String callback) {
        mPayCallback = callback;
        PaymentHelper.getInstance().paymentByChannel(payType, payData, getActivity(), false);
    }

    private void onHideOrShowTitle(boolean show) {
        evaluateJavascript("window.statusHeight('" + SizeUtil.getStatusBarHeight(getContext()) + "')");
        ly_title_bar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    //支付回调
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayEvent(PayEvent event) {
        processPaymentResult(event.getType());
    }

    private void processPaymentResult(int type) {
        if (StringUtil.isEmpty(mPayCallback)) {
            mPayCallback = "window.payTradeInfo";
        }
        //调用js
        evaluateJavascript(mPayCallback + "(" + type + ")");
        mPayCallback = null;
    }

    //调用js
    public void evaluateJavascript(String js) {
        if (StringUtil.isEmpty(js))
            return;
        if (webView == null) {
            return;// 退出登录后调用 onSettings 出现闪退
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            webView.evaluateJavascript(js, null);
        } else {
            webView.loadUrl(js);
        }



    }


    private void getWebTitle() {
        WebBackForwardList forwardList = webView.copyBackForwardList();
        WebHistoryItem item = forwardList.getCurrentItem();
        if (item != null) {
//                setActionBarTitle(item.getTitle());
            TextView textView = findViewById(R.id.commit_comment);
            textView.setText(item.getTitle());
        }
    }

    private void onWebViewGoBack() {
        webView.goBack();
        getWebTitle();
    }

//    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (webView.canGoBack()) {
            onWebViewGoBack();
            return false;
        }
//        return super.onKeyDown(keyCode, event);

        return true;
    }


    protected WebViewClient mWebViewClient = new WebViewClient() {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return !shouldOpenURL(view, url);
        }


        @Override
        public void onPageFinished(WebView view, String url) {

        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
        }

        //当前url是否可以打开
        private boolean shouldOpenURL(WebView view, String url) {

            //打开招商银行
            if (url.contains("cmbmobilebank://")) {
                Intent intent;
                try {
                    intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                } catch (URISyntaxException e) {
                    return false;
                }
                try {
                    intent.setComponent(null);
                    getActivity().startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    return false;
                }
                return false;
            }

            //下载apk
            if (url.contains(".apk")) {
                try {
                    Uri uri = Uri.parse(url);
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {

                }
                return false;
            }

            if (!StringUtil.isEmpty(url)) {
                return url.startsWith("http://") || url.startsWith("https://");
            }
            return true;
        }
    };

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    public static Map<String, Object> getMapForJson(String jsonStr){
        JSONObject jsonObject ;
        try {
            jsonObject = new JSONObject(jsonStr);

            Iterator<String> keyIter= jsonObject.keys();
            String key;
            Object value ;
            Map<String, Object> valueMap = new HashMap<String, Object>();
            while (keyIter.hasNext()) {
                key = keyIter.next();
                value = jsonObject.get(key);
                valueMap.put(key, value);
            }
            return valueMap;
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean onBackPressedSupport() {
        if(webView.canGoBack()){
            webView.goBack();
            return true;
        } else {
            return super.onBackPressedSupport();
        }
    }
}
