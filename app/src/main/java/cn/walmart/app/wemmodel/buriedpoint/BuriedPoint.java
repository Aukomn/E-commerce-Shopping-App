package cn.walmart.app.wemmodel.buriedpoint;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import cn.walmart.app.base.App;
import cn.walmart.app.wemother.LocationManager;

public class BuriedPoint {

    // 行为信息
    public String event_type; // 事件类型
    public String event_name; // 事件名称

    public String session_id; // 会话ID

    // 应用信息
    String app_id; // 应用唯一标识
    String app_name; //应用名称
    String app_version; // App的应用版本
    String platform = "android"; // 系统平台

    // 设备信息

    String system = "android"; // 手机系统
    String os_version; // 手机系统版本
    String brand; // 手机品牌
    String model; // 手机型号

    // SDK信息
    String sdk_version = "1.0.0"; // sdk版本

    //用户标识
    public String user_id; // hyper app 用户注册帐号(uid)
    public String hid; // 沃尔玛用户唯一id
    public String oaid; // 安卓广告标识符
    public String idfa; // ios广告标识符
    public String UUID; // 通用唯一识别码

    // 行为时间
    public long event_time; // 13位时间戳 事件发生的时间
    public long report_time; // 13位时间戳 事件上报的时间
    public long server_time; // 服务端接收的时间

    // 渠道信息
    public String chan_custom_id; // 自定义渠道标识符
    public String chan_custom_id_real; // 原始来源渠道

    // 门店信息

    public String store_id; // 根据用户定位匹配的最高优先级门店id
    public String shop_type; // 匹配到的最高优先级门店的业态
    public String store_real_id; // 匹配到的所有门店id，用英文都好隔开，极速达>半日达>全城配>全球购
    public String shop_real_type; //匹配到的所有业态，用英文逗号隔开，极速达>半日达>全城配>全球购

    //位置信息
    public double latitude;
    public double longitude;

    // 页面信息

    public String page_url; // 页面路径
    public String path; // 页面主路径
    public String page_name; // 页面名称
    public String page_id; // 页面ID
    public String refer_page_url; // 前向页面路径
    public String refer_path; // 前向页面主路径
    public String refer_page_name; // 前向页面名称
    public String refer_page_id; // 前向页面ID

    public String traceId; // 请求ID

    public String paramExt; // 扩展字段，json


    public BuriedPoint() {
        String packageName = App.getInstance().getPackageName();
        PackageManager packageManager = App.getInstance().getPackageManager();
        app_id = packageName;


        try {
            ApplicationInfo applicationInfo = packageManager.getApplicationInfo(packageName, 0);
            app_name = packageManager.getApplicationLabel(applicationInfo).toString();
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("BuriedPoint", "没有获取到app_name");
        }

        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(packageName, 0);
            app_version = packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("BuriedPoint", "没有获取到app_version");

        }

        os_version = Build.VERSION.RELEASE;
        brand = Build.BRAND;
        model = Build.MODEL;

        event_time = System.currentTimeMillis();

        latitude = LocationManager.getInstance().getLocation().getLatitude();
        longitude = LocationManager.getInstance().getLocation().getLongitude();

    }
}
