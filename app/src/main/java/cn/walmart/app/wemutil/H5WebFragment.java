package cn.walmart.app.wemutil;

import static cn.walmart.app.wemutil.LinkDataUtil.getLinkValue;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.http.SslError;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.SslErrorHandler;
import android.webkit.WebBackForwardList;
import android.webkit.WebChromeClient;
import android.webkit.WebHistoryItem;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.amap.api.maps2d.model.LatLng;
import com.azhon.appupdate.utils.LogUtil;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URISyntaxException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemcategory.CategoryBackFragment;
import cn.walmart.app.wemhome.bean.StoreIdTypeBean;
import cn.walmart.app.wemhome.selectcity.utils.ToastUtils;
import cn.walmart.app.wemmembercode.MemberCodeFragment;
import cn.walmart.app.wemmodel.EntryTerm;
import cn.walmart.app.wemmodel.JsRO;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.SignEntry;
import cn.walmart.app.wemmodel.buriedpoint.ActivityInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.ParamExtCoupon;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.PayEvent;
import cn.walmart.app.wemmodel.viewmodel.PrivacyViewModel;
import cn.walmart.app.wemorder.order.o2ohome.fragment.UserAgreementInfoFragment;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemother.MyCouponFragment;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.wemother.improveorder.ImproveOrderFragment;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.pay.PaymentHelper;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.wemwidget.LinkBean;
import cn.walmart.app.wemwidget.MyWebView;
import cn.walmart.app.wemwidget.dialog.AskDialog;
import cn.walmart.app.wemwidget.dialog.PrivacyBigRoundDialog;
import cn.walmart.app.wemwidget.popup.PermissionExplainPopup;
import me.yokeyword.fragmentation.SupportFragment;
import pub.devrel.easypermissions.EasyPermissions;
import timber.log.Timber;

/**
 * 创建时间：2021/9/22
 * 作者：李超
 */
public class H5WebFragment extends BaseFragment {
    private String url;
    private String mPayCallback;

    private LocationManager.LocationHandler mLocationHandler;
    private static final int REQUEST_CODE_OPEN_GPS = 2;
    private int mLocationError;

    private static boolean requireUpdate;
    PermissionExplainPopup permissionExplainPopup;

    private String prize_level;

    private List<ActivityInfo> activityInfoList = new ArrayList<>();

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
        this.url = getArguments().getString("url");
        ly_title_bar = findViewById(R.id.ly_title_bar);
        if (url.contains("/pages/activity/lucky-turntable")) {
            ly_title_bar.setVisibility(View.GONE);

            ParamExt paramExt = new ParamExt();
            activityInfoList.clear();
            ActivityInfo info = new ActivityInfo();
            LinkBean linkBean = new LinkBean();
            linkBean.setType("1");
            linkBean.setData(url);
            info.setActivity_id(getLinkValue(linkBean, "hermesId"));
            info.setActivity_name(getLinkValue(linkBean, "title"));
            info.setActivity_type(getLinkValue(linkBean, "type"));
            activityInfoList.add(info);
            paramExt.setActivity_info(activityInfoList);
            paramExt.setPrize_level(StringUtil.isEmpty(prize_level) ? "" : prize_level);
            BuriedPointUtil.getInstance().addPageViewPoint(true, getPath(), paramExt);

        }
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        if (url.contains("/pages/activity/lucky-turntable")) {
            ParamExt paramExt = new ParamExt();
            paramExt.setActivity_info(activityInfoList);
            paramExt.setPrize_level(StringUtil.isEmpty(prize_level) ? "" : prize_level);
            BuriedPointUtil.getInstance().addPageLeavePoint(getPath(), paramExt);
        }
    }

    @SuppressLint("JavascriptInterface")
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

        webView = findViewById(R.id.webview);
        webView.setWebViewClient(mWebViewClient);

//        webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);

        WebSettings webSettings = webView.getSettings();
        if (url.contains("/pages/activity/lucky-turntable")) {
            webSettings.setBuiltInZoomControls(false);
            webSettings.setSupportZoom(false);
            webSettings.setDisplayZoomControls(false);
        }

        webSettings.setJavaScriptEnabled(true);
        webSettings.setLoadsImagesAutomatically(true);
        webView.addJavascriptInterface(this, "android");
        findViewById(R.id.iv_goback).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (webView.canGoBack()) {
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

        if (url.contains("/pages/activity/lucky-turntable")) { //大转盘，特殊处理
            showBigRound(url, H5WebFragment.this);
        }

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
        getContext();
        TelephonyManager manager = (TelephonyManager) getContext().getSystemService(Context.TELEPHONY_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            simCardCount = manager.getPhoneCount();
        }
        getContext();
        WifiManager wifi = (WifiManager) getContext().getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        WifiInfo info = wifi.getConnectionInfo();
        macAddr = info.getMacAddress();
        if (!StringUtil.isEmpty(macAddr)) {
            macAddr = macAddr.replaceAll(":", "-");
        }
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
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
        //调用js
        evaluateJavascript(callback + "(" + info + ")");
    }


    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("0.00");
        return df.format(f);
    }

    private void agreeResult(int result) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("agreeValue", result);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        //调用js
        evaluateJavascript("setProtocolValue(" + jsonObject.toString() + ")");
    }


    @JavascriptInterface
    public void postMessage(final String msg) {
        getActivity().runOnUiThread(() -> {
            if (StringUtil.isEmpty(msg)) {
                showToast("请检查json数据:" + msg);
                return;
            }
            final JsRO result = JsonHelper.parseJson2Obj(msg, JsRO.class);

//            android.postMessage(json)

//            json对象：
//            {"type":"pay","data":{"payData":"","payType":"","callback":""}}  //支付
//            {"type":"browser","data":{"link":""}}  //打开浏览器
//            {"type":"title","data":{"isShowTitle":boolean}}  //是否隐藏标题栏
//            {"type":"goMyCoupon"}  //跳转到我的优惠券
//            {"type":"cashCouponRecharge","data":{"payData":Object}}  //支付方式选择
//            {"type":"goDetails","data":{"mpId":""}}  //跳转到商品详情页
//            {"type":"phoneInfo","data":{"callback":""}}  //给H5页面提供设备信息   deviceId、deviceName、simCardCount、macAddr、lbs(经纬度)
//            {"type":"entryTerms","data":{"entryType":""}}  //跳转到用户协议
//            {"type":"goback"}  //原生的返回
//            {"type":"memberCode"}  //跳转到会员码
//            {"type":"shareFriend",data":{"picData":"","type":""}}  // 微信分享picData:图片地址， type: "0" 微信对话框；  “1”  微信朋友圈
//            {"type":"GoCategoryFragment",data":{"picData":"","type":""}}  // 微信分享picData:图片地址， type: "0" 微信对话框；  “1”  微信朋友圈
//            {"type":"getut",data":{"callback":"getut"}}
//            {"type":"getlocation",data":{"callback":"getlocation"}}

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

                    case JsRO.TYPE_GO_DETAILS:
                        String mpId = result.getData().getString("mpId");
                        GoodsDetailFragment.startFragment(this, mpId);
                        break;
                    case JsRO.TYPE_PHONE_INFO:
                        phoneInfoResult(result.getData().getString("callback"));
                        break;
                    case JsRO.TYPE_ENTRY_TERMS:
                        start(UserAgreementInfoFragment.newInstance(result.getData().getString("entryType")));
                        break;
                    case JsRO.TYPE_BACK:
                        if (webView.canGoBack()) {
                            webView.goBack();
                        } else {
                            pop();
                        }
                        break;
                    case JsRO.TYPE_MEMBER_CODE:
                        startWithPop(new MemberCodeFragment());
                        break;
                    case JsRO.TYPE_SHARE_FRIEND:
                        String picData = result.getData().getString("poster");
                        String type = result.getData().getString("type");
                        sharePic(picData, type);
                        break;
                    case JsRO.TYPE_GO_CATEGORY://跳转到分类

//                        pop();
//                        EventBus.getDefault().post(new TabBarEvent()
//                                .setPageType(TabBarEvent.PAGE_HOME)
//                                .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
//                                .setIndex(MainFragment.TAB_INDEX_DISCOVER));
//                        popTo(CategoryFragment.class, false);

                        start(CategoryBackFragment.newInstance(true, ""));

                        break;
                    case JsRO.TYPE_GET_SAVEPOSTERIMAGE://下载
                        String poster = result.getData().getString("poster");
                        Dexter.withActivity(getActivity())
                                .withPermissions(
                                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                        Manifest.permission.READ_EXTERNAL_STORAGE)
                                .withListener(new BaseMultiplePermissionsListener() {
                                    @Override
                                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                                        super.onPermissionsChecked(report);
                                        if (report.areAllPermissionsGranted()) {
                                            downloadImage(poster);
                                        } else {
                                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                            intent.setData(Uri.parse("package:" + getContext().getPackageName()));
                                            startActivity(intent);
                                        }
                                    }
                                })
                                .check();

                        break;
                    case JsRO.TYPE_GET_LOCATION://定位


                        if (locationEnable() && isGpsOPen(getContext())) {
                            getLocation(result.getData().getString("callback"));
                        } else {
                            doApplyPermissions(result.getData().getString("callback"));
                        }
                        break;
                    case JsRO.TYPE_GET_UT://获取ut
                        getUT(result.getData().getString("callback"));
                        break;
                    case JsRO.TYPE_GET_STOREIDSANDUT://获取storeIdsAndut
                        getStoreIdsAndUT(result.getData().getString("callback"));
                        break;
                    case JsRO.TYPE_GET_ACTIONRESULT://获取storeIdsAndut
                        getActionResult(result.getData().getString("actionResult"));
                        break;
                    case JsRO.TYPE_GO_PROMOTIONLIST://获取storeIdsAndut
                        intentCoudan(result.getData().getString("promotionId"), result.getData().getString("promotionType"));
                        break;
                    case JsRO.TYPE_SHARE_LINK://其他连接

                        break;
                    case JsRO.TYPE_PROTOCOL_POP://提示弹框
                        showBigRound(url, H5WebFragment.this);
                        break;
                    case JsRO.TYPE_SEND_ACTIVITYINFO:
                        //JSONObject data = result.getData().getJSONObject("prize_level");
                        JSONObject data = new JSONObject(result.getData(), new String[]{"prize_level", "activity_info"});
                        prize_level = String.valueOf(data.getInt("prize_level"));
                        if (activityInfoList != null && activityInfoList.size() > 0) {
                            activityInfoList.clear();
                        }
                        activityInfoList.addAll(new Gson().fromJson(result.getData().getString("activity_info"), new TypeToken<List<ActivityInfo>>() {
                        }.getType()));
                        break;
                }
            } catch (JSONException e) {
                showToast("参数无法解析" + e.getMessage());
                Timber.e(e, e.getMessage());
            }
        });
    }

    private void intentCoudan(String promotionId, String promotionType) {

        List<ParamExtCoupon> paramExtCoupons = new ArrayList<>();
        ParamExtCoupon paramExtCoupon = new ParamExtCoupon();
        paramExtCoupon.setStatus("2");
        paramExtCoupon.setCoupon_id(promotionId);
        paramExtCoupon.setCoupon_name("");
        paramExtCoupons.add(paramExtCoupon);
        String strParamExtCoupon = new Gson().toJson(paramExtCoupons);

        start(ImproveOrderFragment.newInstancePromotion(promotionId, promotionType, "", strParamExtCoupon, null));
    }

    private void getUT(String callback) {
        JSONObject result = new JSONObject();
        try {
            result.put("ut", AccountHelper.getInstance().getToken());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        evaluateJavascript(callback + "(" + result + ")");

    }

    private void getStoreIdsAndUT(String callback) {
        JSONObject result = new JSONObject();
        try {
            result.put("storeIds", getRestordIds());
            result.put("ut", AccountHelper.getInstance().getToken());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        evaluateJavascript(callback + "(" + result + ")");

    }

    private void getActionResult(String action) {
        if (action.equals("050483")) {
            showToast("活动不存在");
        } else if (action.equals("050808")) {
            showToast("当前门店不适用此抽奖活动");
        } else if (action.equals("050809")) {
            showToast("您未在活动门店内，打卡失败");
        } else if (action.equals("050810")) {
            showToast("发放优惠券失败");
        } else if (action.equals("050811")) {
            showToast("已达到活动每日打卡上限");
        } else if (action.equals("050812")) {
            showToast("已达到活动最大打卡上限");
        }
    }

//050483 活动不存在
//050808 当前门店不适用此抽奖活动
//050809 您未在活动门店内，打卡失败
//050810 发放优惠券失败
//050811 已达到活动每日打卡上限
//050812 已达到活动最大打卡上限

    private void downloadImage(String sharePicUrl) {
        showLoading();
        new Thread(new Runnable() {
            @Override
            public void run() {
                Bitmap bitmap = Base64ToImage.getBase64ToImage(sharePicUrl);
                GetBitmapUtil.saveImageToGallery(bitmap);
                getActivity().runOnUiThread(() -> {
                    ToastUtils.show("保存到相册成功");
                    hideLoading();
                });
            }
        }).start();


    }

    private void getLocation(String callback) {

        LocationManager.getInstance().addLocationHandler(mLocationHandler = getLocationHandlerListener(callback));
        LocationManager.getInstance().startLocation(false, new LocationManager.LocationPermissionHandler() {
            @Override
            public Fragment getFragment() {
                return null;
            }
        });

    }

    private LocationManager.LocationHandler getLocationHandlerListener(final String callback) {
        return new LocationManager.LocationHandler() {
            @Override
            public void onLocationManagerAddressChange() {
            }

            @Override
            public void onLocationManagerStart() {
                if (!LocationManager.getInstance().shouldCallAddressChange()) {
                    mLocationError = LocationManager.ERROR_NOT;
                }
            }

            @Override
            public void onLocationManagerFinish() {
                DialogUtil.dismissLoadingDialog();
                if (LocationManager.getInstance().getError() == LocationManager.ERROR_NOT) {

                    LocationManager.getInstance().removeHandler(this);
                    LocationManager manager = LocationManager.getInstance();
                    mLocationError = manager.getError();
                    if (mLocationError == LocationManager.ERROR_NOT) {
                        JSONObject result = new JSONObject();
                        try {
                            result.put("lat", manager.getLatLng().latitude);
                            result.put("lng", manager.getLatLng().longitude);
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        evaluateJavascript(callback + "(" + result + ")");
                    }

                } else {
                    showToast("定位失败");
                }
            }
        };
    }

    private void sharePic(String picData, String type) {
        IWXAPI api = WXAPIFactory.createWXAPI(getContext(), Constant.sdk.tencent.WE_CHAT_APP_ID);
        if (!api.isWXAppInstalled()) {
            showToast("请先安装微信客户端");
            return;
        }
        if (!StringUtil.isEmpty(picData) && picData.startsWith("http")) {
            setSharedImageURL(picData, type);
            return;
        }
        Bitmap decodedByte = Base64ToImage.getBase64ToImage(picData);
        ShareWXHelper.getInstance().shareImage(getContext(), (StringUtil.isEmpty(type) || type.equals("0")) ? SendMessageToWX.Req.WXSceneSession : SendMessageToWX.Req.WXSceneTimeline, decodedByte);
    }

    public void setSharedImageURL(String sharedImageURL, String type) {
        Glide.with(getContext()).asBitmap().load(sharedImageURL).into(new SimpleTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                ShareWXHelper.getInstance().shareImage(getContext(), (StringUtil.isEmpty(type) || type.equals("0")) ? SendMessageToWX.Req.WXSceneSession : SendMessageToWX.Req.WXSceneTimeline, resource);
            }
        });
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

    public String getRestordIds() {
        String storeIds = "";
        if (ShareInfo.getInstance().existShopInfos()) {
            List<StoreIdTypeBean> shopInfos = ShareInfo.getInstance().getStoreIdTypeList();
            if (shopInfos != null && shopInfos.size() > 0) {
                storeIds = shopInfos.get(0).getStoreId() + "";
            }
//            for (StoreIdTypeBean info : shopInfos) {
//                storeIds += info.getStoreId() + ",";
//            }
        }
//        if (!StringUtil.isEmpty(storeIds)) {
//            storeIds = storeIds.substring(0, storeIds.length() - 1);
//        }
        return storeIds;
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
            if (url.contains("/pages/activity/lucky-turntable")) { //大转盘，特殊处理
                showBigRound(url, H5WebFragment.this);
                return false;
            }
            if (!StringUtil.isEmpty(url)) {
                return url.startsWith("http://") || url.startsWith("https://");
            }
            return true;
        }

        @Override
        public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
            super.onReceivedSslError(view, handler, error);
            handler.proceed();//接受证书
        }
    };

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
        if (url.contains("/pages/activity/lucky-turntable")) {
            ly_title_bar.setVisibility(View.VISIBLE);
        }
        if (viewModel != null) {
            viewModel = null;
        }
    }

    public static Map<String, Object> getMapForJson(String jsonStr) {
        JSONObject jsonObject;
        try {
            jsonObject = new JSONObject(jsonStr);

            Iterator<String> keyIter = jsonObject.keys();
            String key;
            Object value;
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
        if (webView.canGoBack()) {
            webView.goBack();
            return true;
        } else {
            return super.onBackPressedSupport();
        }
    }

    /**
     * 申请定位权限
     */
    private void doApplyPermissions(String result) {

        new AskDialog(getActivity())
                .setDialogTitle("提示")
                .setContent("获取当前地理位置失败，请确定您已打开定位服务")
                .setLeftText("取消")
                .setRightText("设置")
                .withRightClick(new AskDialog.ClickListener() {
                    @Override
                    public void onClick(Dialog dialog) {
                        dialog.dismiss();
                        doApplyPermissions2(result);
                    }
                })
                .show();


    }

    private void doApplyPermissions2(String result) {
        Dexter.withActivity(getActivity())
                .withPermissions(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION)
                .withListener(new BaseMultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        super.onPermissionsChecked(report);
                        if (permissionExplainPopup != null && permissionExplainPopup.isShowing()) {
                            permissionExplainPopup.dismiss();
                        }
                        if (report.areAllPermissionsGranted()) {
                            if (isGpsOPen(getContext())) {
                                getLocation(result);
                            } else {
                                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                                startActivityForResult(intent, REQUEST_CODE_OPEN_GPS);
                            }
                        } else {
                            if (!isGpsOPen(getContext())) {
                                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                                startActivityForResult(intent, REQUEST_CODE_OPEN_GPS);
                            } else {
                                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                intent.setData(Uri.parse("package:" + getContext().getPackageName()));
                                startActivity(intent);
                            }
                        }
                    }
                })
                .check();
    }

    //判断是否可以定位
    public boolean locationEnable() {
        return EasyPermissions.hasPermissions(getContext(), necessaryPermissions());
    }

    /**
     * 判断GPS是否开启，GPS或者AGPS开启一个就认为是开启的
     *
     * @param context
     * @return true 表示开启
     */
    public boolean isGpsOPen(Context context) {
        try {
            android.location.LocationManager locationManager
                    = (android.location.LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            return locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER);
        } catch (Exception e) {
            LogUtil.e("isGpsOPen", e.toString());
        }
        return false;
    }

    //定位所需权限
    public String[] necessaryPermissions() {
        return new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION};
    }

    private static PrivacyViewModel viewModel;

    @Override
    public void onStop() {
        super.onStop();
        if (viewModel != null) {
            viewModel = null;
        }
    }

    private void showBigRound(String data, BaseFragment fragment) {
        if (viewModel == null) {
            viewModel = new ViewModelProvider(fragment).get(PrivacyViewModel.class);
            viewModel.bigRoundLiveData.observe(fragment.getViewLifecycleOwner(), pair -> {
                String url = pair.first;
                List<EntryTerm> entryTerms = pair.second;
                if (entryTerms == null || entryTerms.size() == 0) {
                    agreeResult(1);
                    //                        fragment.start(H5WebFragment.getInstance(url));
                } else {
                    requireUpdate = false;
                    for (EntryTerm entryTerm : entryTerms) {
                        if (entryTerm.isRequireUpdate()) {
                            requireUpdate = true;
                            break;
                        }
                    }
                    if (!requireUpdate) {
                        agreeResult(1);
//                        fragment.start(H5WebFragment.getInstance(url));
                    } else {
                        PrivacyBigRoundDialog dialog = PrivacyBigRoundDialog.instance(fragment.getContext().getString(R.string.choujiang_xieyi), entryTerms);
                        dialog.setOnConfirmListener(agree -> {
                            if (agree) {
                                final String json = CacheUtil.loadPrefsString(fragment.getContext(), "big_round_entry_protocol", null);
                                final List<SignEntry> entries = new Gson().fromJson(json, new TypeToken<List<SignEntry>>() {
                                }.getType());
                                if (entries != null) {
                                    viewModel.signEntry(fragment, entries);
                                }
                                agreeResult(1);
//                                fragment.start(H5WebFragment.getInstance(url));
                            } else {
                                agreeResult(0);
                            }
                            dialog.dismiss();
                        });

                        assert fragment.getFragmentManager() != null;
                        dialog.show(fragment.getFragmentManager(), PrivacyBigRoundDialog.class.getName());
                    }

                }
            });
        }
        viewModel.getBigRoundPrivacy(fragment, data);

    }

    public Path getPath() {
        Path path = super.getPath();
        path.pageUrl = getClass().getName();
        path.path = BuriedPointConstantPath.bigwheel;
        if (activityInfoList != null && !activityInfoList.isEmpty()) {
            path.pageId = activityInfoList.get(0).getActivity_id();
        }
        path.pageName = "大转盘活动页";
        return path;
    }
}

