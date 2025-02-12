package cn.walmart.app.wemmodel.buriedpoint;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import cn.walmart.app.base.App;
import cn.walmart.app.wemhome.bean.StoreIdTypeBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemutil.DeviceUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;

public class BuriedPoint {

    // 行为信息
    public String eventType=""; // 事件类型
    public String eventName=""; // 事件名称

    public String sessionId=""; // 会话ID

    // 应用信息
    String appId=""; // 应用唯一标识
    String appName=""; //应用名称
    String appVersion=""; // App的应用版本
    String platform = "android"; // 系统平台

    // 设备信息

    String system = "android"; // 手机系统
    String osVersion=""; // 手机系统版本
    String brand=""; // 手机品牌
    String model=""; // 手机型号

    // SDK信息
    String sdkVersion = "1.0.1"; // sdk版本

    //用户标识
    public String userId=""; // hyper app 用户注册帐号(uid)
    public String hid=""; // 沃尔玛用户唯一id
    public String oaid=""; // 安卓广告标识符
    public String idfa=""; // ios广告标识符
    public String uuid=""; // 通用唯一识别码

    // 行为时间
    public String eventTime=""; // 13位时间戳 事件发生的时间
    public String reportTime=""; // 13位时间戳 事件上报的时间
    public String serverTime=""; // 服务端接收的时间

    // 渠道信息
    public String chanCustomId=""; // 自定义渠道标识符
    public String chanCustomIdReal=""; // 原始来源渠道

    // 门店信息

    public Integer storeId=0; // 根据用户定位匹配的最高优先级门店id
    public Integer shopType=0; // 匹配到的最高优先级门店的业态
    public String storeRealId=""; // 匹配到的所有门店id，用英文都好隔开，极速达>半日达>全城配>全球购
    public String shopRealType=""; //匹配到的所有业态，用英文逗号隔开，极速达>半日达>全城配>全球购

    //位置信息
    public Double latitude=0d;
    public Double longitude=0d;

    // 页面信息
    public String pageUrl=""; // 页面路径
    public String path=""; // 页面主路径
    public String pageName=""; // 页面名称
    public String pageId=""; // 页面ID
    public String referPageUrl=""; // 前向页面路径
    public String referPath=""; // 前向页面主路径
    public String referPageName=""; // 前向页面名称
    public String referPageId=""; // 前向页面ID


    public String traceId=""; // 请求ID
    public ParamExt paramExt; // 扩展字段，json

    public BuriedPoint() {
        String packageName = App.getInstance().getPackageName();
        PackageManager packageManager = App.getInstance().getPackageManager();
        appId = packageName;

        try {
            ApplicationInfo applicationInfo = packageManager.getApplicationInfo(packageName, 0);
            appName = packageManager.getApplicationLabel(applicationInfo).toString();
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("BuriedPoint", "没有获取到app_name");
        }

        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(packageName, 0);
            appVersion = packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("BuriedPoint", "没有获取到app_version");

        }

        osVersion = Build.VERSION.RELEASE;
        brand = Build.BRAND;
        model = Build.MODEL;
        eventTime = BuriedPointUtil.getInstance().getCurrentTime();

        if (LocationManager.getInstance().getLocation() != null) {
            latitude = LocationManager.getInstance().getLocation().getLatitude();
            longitude = LocationManager.getInstance().getLocation().getLongitude();
        }



        if (AccountHelper.getInstance().isLogin()) {
            if( AccountHelper.getInstance().getUserInfo().getData().getUserInfo()!=null){
                userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
                if (AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getId()!=null){
                    hid = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getId();
                }
            }
        }

//        oaid = "";
        uuid = DeviceUtil.getDeviceId(App.getInstance());

        //        sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        sessionId=uuid+"_"+BuriedPointUtil.sessionIdTime;

        if (ShareInfo.getInstance().getStoreIdTypeList() != null) {
            StoreIdTypeBean storeIdTypeBean;
            String[] realId = {"", "", "", ""};
            String[] realType = {"", "", "", ""};

            for (int i = 0; i < ShareInfo.getInstance().getStoreIdTypeList().size(); i++) {
                storeIdTypeBean = ShareInfo.getInstance().getStoreIdTypeList().get(i);
                if (i == 0) {
                    try {
                        storeId =  storeIdTypeBean.getWalmartCode();
                    } catch (Exception e) {
                    }
                    shopType = storeIdTypeBean.getDeliveryType();
                }
                realId[storeIdTypeBean.getDeliveryType() - 1] = String.valueOf(storeIdTypeBean.getWalmartCode());
                realType[storeIdTypeBean.getDeliveryType() - 1] = String.valueOf(storeIdTypeBean.getDeliveryType());
            }


            storeRealId = String.join(",", realId);
            shopRealType = String.join(",", realType);
        }
    }

    public void setPath(Path path) {
        if (path != null) {
            pageUrl = path.pageUrl;
            this.path = path.path;
            pageName = path.pageName;
            pageId = path.pageId==null?"":path.pageId;
            referPageUrl = path.referPageUrl==null?"":path.referPageUrl;
            referPath = path.referPath==null?"":path.referPath;
            referPageName = path.referPageName==null?"":path.referPageName;
            referPageId = path.referPageId==null?"":path.referPageId;
        }
    }


    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getSystem() {
        return system;
    }

    public void setSystem(String system) {
        this.system = system;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getSdkVersion() {
        return sdkVersion;
    }

    public void setSdkVersion(String sdkVersion) {
        this.sdkVersion = sdkVersion;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getHid() {
        return hid;
    }

    public void setHid(String hid) {
        this.hid = hid;
    }

    public String getOaid() {
        return oaid;
    }

    public void setOaid(String oaid) {
        this.oaid = oaid;
    }

    public String getIdfa() {
        return idfa;
    }

    public void setIdfa(String idfa) {
        this.idfa = idfa;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getEventTime() {
        return eventTime;
    }

    public void setEventTime(String eventTime) {
        this.eventTime = eventTime;
    }

    public String getReportTime() {
        return reportTime;
    }

    public void setReportTime(String reportTime) {
        this.reportTime = reportTime;
    }

    public String getServerTime() {
        return serverTime;
    }

    public void setServerTime(String serverTime) {
        this.serverTime = serverTime;
    }

    public String getChanCustomId() {
        return chanCustomId;
    }

    public void setChanCustomId(String chanCustomId) {
        this.chanCustomId = chanCustomId;
    }

    public String getChanCustomIdReal() {
        return chanCustomIdReal;
    }

    public void setChanCustomIdReal(String chanCustomIdReal) {
        this.chanCustomIdReal = chanCustomIdReal;
    }

    public Integer getStoreId() {
        return storeId;
    }

    public void setStoreId(Integer storeId) {
        this.storeId = storeId;
    }

    public Integer getShopType() {
        return shopType;
    }

    public void setShopType(Integer shopType) {
        this.shopType = shopType;
    }

    public String getStoreRealId() {
        return storeRealId;
    }

    public void setStoreRealId(String storeRealId) {
        this.storeRealId = storeRealId;
    }

    public String getShopRealType() {
        return shopRealType;
    }

    public void setShopRealType(String shopRealType) {
        this.shopRealType = shopRealType;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getPageUrl() {
        return pageUrl;
    }

    public void setPageUrl(String pageUrl) {
        this.pageUrl = pageUrl;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getPageName() {
        return pageName;
    }

    public void setPageName(String pageName) {
        this.pageName = pageName;
    }

    public String getPageId() {
        return pageId;
    }

    public void setPageId(String pageId) {
        this.pageId = pageId;
    }

    public String getReferPageUrl() {
        return referPageUrl;
    }

    public void setReferPageUrl(String referPageUrl) {
        this.referPageUrl = referPageUrl;
    }

    public String getReferPath() {
        return referPath;
    }

    public void setReferPath(String referPath) {
        this.referPath = referPath;
    }

    public String getReferPageName() {
        return referPageName;
    }

    public void setReferPageName(String referPageName) {
        this.referPageName = referPageName;
    }

    public String getReferPageId() {
        return referPageId;
    }

    public void setReferPageId(String referPageId) {
        this.referPageId = referPageId;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public ParamExt getParamExt() {
        return paramExt;
    }

    public void setParamExt(ParamExt paramExt) {
        this.paramExt = paramExt;
    }
}
