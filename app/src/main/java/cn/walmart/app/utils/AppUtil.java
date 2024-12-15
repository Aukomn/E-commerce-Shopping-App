package cn.walmart.app.utils;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.core.content.ContextCompat;

import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import cn.walmart.app.R;
import cn.walmart.app.base.Constant;
import cn.walmart.app.platform.home.fragment.PlatformHomeFragment;
import cn.walmart.app.platform.search.adapter.LinearShopAdapter;
import cn.walmart.app.platform.usercenter.UserCenterFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pub.devrel.easypermissions.EasyPermissions;

/**
 * app有关的工具类
 */

public class AppUtil {

    static final String SHORTCUT_INSTALLED = "SHORTCUT_INSTALLED";

    /**
     * 获取app版本号
     *
     * @param context
     * @return
     */
    public static int getAppVersionCode(Context context) {
        int ver = 0;
        try {
            String packageName = context.getPackageName();
            PackageManager packageManager = context.getPackageManager();
            ver = packageManager.getPackageInfo(packageName, 0).versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

        return ver;
    }

    public static void loge(String tag, String msg) {  //信息太长,分段打印
        //因为String的length是字符数量不是字节数量所以为了防止中文字符过多，
        //  把4*1024的MAX字节打印长度改为2001字符数
        int max_str_length = 2001 - tag.length();
        //大于4000时
        while (msg.length() > max_str_length) {
            String substring = msg.substring(0, max_str_length);
            String all = substring.replaceAll("http", "htp");
            Log.e(tag, all);
            msg = msg.substring(max_str_length);
        }
        //剩余部分
        Log.e(tag, msg);
    }

    /**
     * 获取app版本名
     *
     * @param context
     * @return
     */
    public static String getAppVersionName(Context context) {
        String ver = "";
        try {
            String packageName = context.getPackageName();
            PackageManager packageManager = context.getPackageManager();
            ver = packageManager.getPackageInfo(packageName, 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

        return ver;
    }

    /**
     * 获取app包名
     *
     * @param context
     * @return 包名
     */
    public static String getAppPackageName(Context context) {
        return context.getPackageName();
    }

    /**
     * 创建桌面快捷方式
     *
     * @param appName    app名称
     * @param appIconRes app图标
     */
    public static void createShortcut(Context context, String appName, @DrawableRes int appIconRes) {

        if (!CacheUtil.loadPrefsBoolean(context, SHORTCUT_INSTALLED, false)) {
            CacheUtil.savePrefs(context, SHORTCUT_INSTALLED, true);

            Intent main = new Intent();
            main.setComponent(new ComponentName(context, context.getClass()));
            main.setAction(Intent.ACTION_MAIN);
            main.addCategory(Intent.CATEGORY_LAUNCHER);

            //要添加这句话
            main.setFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED | Intent.FLAG_ACTIVITY_NEW_TASK);

            Intent shortcutIntent = new Intent("com.android.launcher.action.INSTALL_SHORTCUT");
            shortcutIntent.putExtra("duplicate", true);
            shortcutIntent.putExtra(Intent.EXTRA_SHORTCUT_NAME, appName);
            shortcutIntent.putExtra(Intent.EXTRA_SHORTCUT_INTENT, main);
            shortcutIntent.putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE, Intent.ShortcutIconResource.fromContext
                    (context, appIconRes));
            context.sendBroadcast(shortcutIntent);
        }
    }


    //拨打电话 会请求权限
    private static void requestPhoneCall(final Context context, final String mobile) {
        if (EasyPermissions.hasPermissions(context, Manifest.permission.CALL_PHONE)) {
            makeSafePhoneCall(context, mobile);
        } else {
            /*if (context instanceof AppBaseActivity) {
                final AppBaseActivity activity = (AppBaseActivity) context;
                activity.setPermissionCallbacks(new EasyPermissions.PermissionCallbacks() {
                    @Override
                    public void onPermissionsGranted(int requestCode, @NonNull List<String> perms) {
                        activity.setPermissionCallbacks(null);
                        makeSafePhoneCall(context, mobile);
                    }

                    @Override
                    public void onPermissionsDenied(int requestCode, @NonNull List<String> perms) {
                        activity.setPermissionCallbacks(null);
                    }

                    @Override
                    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                                           @NonNull int[] grantResults) {

                    }
                });
                EasyPermissions.requestPermissions(activity, "", 20101, Manifest.permission.CALL_PHONE);
            }*/
        }
    }

    // 安全的拨打电话，需要权限
    public static void makeSafePhoneCall(Context context, String mobile) {
        String nPhone = mobile;
        if (nPhone.contains("-")) {
            nPhone = nPhone.replaceAll("-", "");
        }
        try {
            Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + nPhone));
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    /**
     * 跳转拨号页面
     *
     * @param context
     * @param phone
     */
    public static void makeCallPhoneDial(Context context, String phone) {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    /**
     * 关闭软键盘
     *
     * @param context 上下文
     * @param view    当前焦点
     */
    public static void hideSoftInputMethod(Context context, View view) {
        if (view != null) {
            try {
                // 隐藏软键盘
                ((InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE))
                        .hideSoftInputFromWindow(view.getWindowToken(), 0);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 打开软键盘
     *
     * @param context 上下文
     * @param view    当前焦点
     */
    public static void showSoftInputMethod(Context context, View view) {
        try {
            // 打开软键盘
            view.requestFocus();
            ((InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE))
                    .showSoftInput(view, InputMethodManager.SHOW_FORCED);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 打开高德地图（公交出行，起点位置使用地图当前位置）
     * <p>
     * t = 0（驾车）= 1（公交）= 2（步行）= 3（骑行）= 4（火车）= 5（长途客车）
     *
     * @param dlat  终点纬度
     * @param dlon  终点经度
     * @param dname 终点名称
     */
    public static boolean openGaoDeMap(Context context, float dlat, float dlon, String dname) {
        if (checkMapAppsIsExist(context, "com.autonavi.minimap")) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setPackage("com.autonavi.minimap");
            intent.addCategory(Intent.CATEGORY_DEFAULT);
            final Uri uri = Uri.parse("amapuri://route/plan/").buildUpon() // 路径规划
                    .appendQueryParameter("sourceApplication", context.getString(R.string.app_name))
//                    .appendQueryParameter("slat", dlat + "") // 终点位置经度
//                    .appendQueryParameter("slon", dlon + "") // 起点坐标纬度
//                    .appendQueryParameter("sname", "我的位置") // 起点位置名称
//                    .appendQueryParameter("did", "B000A60DA1") // 终点的POI ID （例如天安门为B000A60DA1）
                    .appendQueryParameter("dlat", dlat + "") // 终点位置经度
                    .appendQueryParameter("dlon", dlon + "") // 终点坐标纬度
                    .appendQueryParameter("dname", dname) // 终点名称
                    .appendQueryParameter("dev", "0")
                    .appendQueryParameter("t", "1")
                    .build();
            intent.setData(uri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        }
        return false;
    }

    /**
     * 打开高德地图（公交出行，起点位置使用地图当前位置）
     * <p>
     * t = 0（驾车）= 1（公交）= 2（步行）= 3（骑行）= 4（火车）= 5（长途客车）
     *
     * @param dlat  终点纬度
     * @param dlon  终点经度
     * @param dname 终点名称
     */
    public static void openGaoDeMap(Context context, double slat, double slon, double dlat, double dlon, String dname, String provice) {
        if (checkMapAppsIsExist(context, "com.autonavi.minimap")) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setPackage("com.autonavi.minimap");
            intent.addCategory(Intent.CATEGORY_DEFAULT);
            final Uri uri = Uri.parse("amapuri://route/plan/").buildUpon() // 路径规划
                    .appendQueryParameter("sourceApplication", context.getString(R.string.app_name))
//                    .appendQueryParameter("slat", dlat + "") // 终点位置经度
//                    .appendQueryParameter("slon", dlon + "") // 起点坐标纬度
//                    .appendQueryParameter("sname", "我的位置") // 起点位置名称
//                    .appendQueryParameter("did", "B000A60DA1") // 终点的POI ID （例如天安门为B000A60DA1）
                    .appendQueryParameter("dlat", dlat + "") // 终点位置经度
                    .appendQueryParameter("dlon", dlon + "") // 终点坐标纬度
                    .appendQueryParameter("dname", dname) // 终点名称
                    .appendQueryParameter("dev", "0")
                    .appendQueryParameter("t", "1")
                    .build();
            intent.setData(uri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } else {
            String url = "http://api.map.baidu.com/direction?origin=latlng:" + slat + "," + slon + "|name:我的位置&destination=latlng:" + dlat + "," + dlon + "|name:" + dname + "&mode=driving&region=" + provice + "&output=html&src=webapp.baidu.openAPIdemo";
//            Toast.makeText(context, "高德地图未安装", Toast.LENGTH_SHORT).show();
            Uri uri = Uri.parse(url);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            context.startActivity(intent);

        }
    }

    /**
     * 打开百度地图（公交出行，起点位置使用地图当前位置）
     * <p>
     * mode = transit（公交）、driving（驾车）、walking（步行）和riding（骑行）. 默认:driving
     * 当 mode=transit 时 ： sy = 0：推荐路线 、 2：少换乘 、 3：少步行 、 4：不坐地铁 、 5：时间短 、 6：地铁优先
     *
     * @param dlat  终点纬度
     * @param dlon  终点经度
     * @param dname 终点名称
     */
    public static void openBaiduMap(Context context, double dlat, double dlon, String dname) {
        if (checkMapAppsIsExist(context, "com.baidu.BaiduMap")) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("baidumap://map/direction?origin=我的位置&destination=name:"
                    + dname
                    + "|latlng:" + dlat + "," + dlon
                    + "&mode=transit&sy=3&index=0&target=1"));
            context.startActivity(intent);
        } else {
            Toast.makeText(context, "百度地图未安装", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 打开腾讯地图（公交出行，起点位置使用地图当前位置）
     * <p>
     * 公交：type=bus，policy有以下取值
     * 0：较快捷 、 1：少换乘 、 2：少步行 、 3：不坐地铁
     * 驾车：type=drive，policy有以下取值
     * 0：较快捷 、 1：无高速 、 2：距离短
     * policy的取值缺省为0
     *
     * @param context
     * @param dlat    终点纬度
     * @param dlon    终点经度
     * @param dname   终点名称
     */
    public static void openTencent(Context context, double dlat, double dlon, String dname) {
        if (checkMapAppsIsExist(context, "com.tencent.map")) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("qqmap://map/routeplan?type=bus&from=我的位置&fromcoord=0,0"
                    + "&to=" + dname
                    + "&tocoord=" + dlat + "," + dlon
                    + "&policy=1&referer=myapp"));
            context.startActivity(intent);
        } else {
            Toast.makeText(context, "腾讯地图未安装", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 检测地图应用是否安装
     *
     * @param context
     * @param packagename
     * @return
     */
    public static boolean checkMapAppsIsExist(Context context, String packagename) {
        PackageInfo packageInfo;
        try {
            packageInfo = context.getPackageManager().getPackageInfo(packagename, 0);
        } catch (Exception e) {
            packageInfo = null;
            e.printStackTrace();
        }
        return packageInfo != null;
    }


    //打开app设置详情
    public static void openAppSettings(Context context) {
        String MARK = Build.MANUFACTURER.toLowerCase();

        Intent intent = null;
        if (MARK.contains("huawei")) {
            intent = huawei(context);
        } else if (MARK.contains("xiaomi")) {
            intent = xiaomi(context);
        } else if (MARK.contains("oppo")) {
            intent = oppo(context);
        } else if (MARK.contains("vivo")) {
            intent = vivo(context);
        } else if (MARK.contains("meizu")) {
            intent = meizu(context);
        }

        if (intent == null || !hasIntent(context, intent)) {
            intent = google(context);
        }

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            context.startActivity(intent);
        } catch (Exception ignored) {
            intent = google(context);
            context.startActivity(intent);
        }
    }

    public static boolean setStatusBarStyle(Window window, @ColorInt int backgroundColor, boolean isLight) {
        return AppUtil.setStatusBarStyle(window, backgroundColor, isLight, backgroundColor == 0);
    }

    /**
     * 设置状态栏样式
     *
     * @param window          对应window
     * @param backgroundColor 背景颜色 0不改变并且全屏
     * @param isLight         内容是否是浅色(白色）
     * @param overlay         状态栏是否是否覆盖在布局上面
     * @return 是否成功
     */
    public static boolean setStatusBarStyle(Window window, @ColorInt int backgroundColor, boolean isLight,
                                            boolean overlay) {

        if (window == null)
            return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            //android6.0以后可以对状态栏文字颜色和图标进行修改
            if (backgroundColor != 0) {
                window.setStatusBarColor(backgroundColor);
            }
            if (isLight) {
                int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
                if (overlay) {
                    flags = flags | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                }
                window.getDecorView().setSystemUiVisibility(flags);
            } else {
                int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (overlay) {
                    flags = flags | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                }
                window.getDecorView().setSystemUiVisibility(flags);
            }

            return true;
        }

        return false;
    }

    public static boolean setStatusBarTranslucent(Window window, boolean translucent) {

        if (window == null)
            return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            View decorView = window.getDecorView();
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE;

            //android6.0以后可以对状态栏文字颜色和图标进行修改
//            if (!window.getContext().getResources().getBoolean(R.bool.status_bar_is_light)) {
//                flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
//            }
            if (translucent) {
                flags = flags | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
            } else {
                flags = flags | View.SYSTEM_UI_FLAG_VISIBLE;
            }
            decorView.setSystemUiVisibility(flags);
            window.setStatusBarColor(translucent ? Color.TRANSPARENT : ContextCompat.getColor(window.getContext(), R.color
                    .color_white));

            return true;
        }
//        else if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT){
//            if(translucent){
//                window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
//            }else {
//                window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
//            }
//        }

        return false;
    }

    private static Intent google(Context context) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.fromParts("package", context.getPackageName(), null));
        return intent;
    }

    private static Intent huawei(Context context) {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.permissionmanager.ui" +
                ".MainActivity"));
        if (hasIntent(context, intent)) return intent;
        intent.setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.addviewmonitor.AddViewMonitorActivity"));
        if (hasIntent(context, intent)) return intent;
        intent.setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.notificationmanager.ui.NotificationManagmentActivity"));
        return intent;
    }

    private static Intent xiaomi(Context context) {
        Intent intent = new Intent("miui.intent.action.APP_PERM_EDITOR");
        intent.putExtra("extra_pkgname", context.getPackageName());
        if (hasIntent(context, intent)) return intent;

        intent.setPackage("com.miui.securitycenter");
        if (hasIntent(context, intent)) return intent;

        intent.setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.AppPermissionsEditorActivity");
        if (hasIntent(context, intent)) return intent;

        intent.setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity");
        return intent;
    }

    private static Intent oppo(Context context) {
        Intent intent = new Intent();
        intent.putExtra("packageName", context.getPackageName());
        intent.setClassName("com.color.safecenter", "com.color.safecenter.permission.floatwindow.FloatWindowListActivity");
        if (hasIntent(context, intent)) return intent;

        intent.setClassName("com.coloros.safecenter", "com.coloros.safecenter.sysfloatwindow.FloatWindowListActivity");
        if (hasIntent(context, intent)) return intent;

        intent.setClassName("com.oppo.safe", "com.oppo.safe.permission.PermissionAppListActivity");
        return intent;
    }

    private static Intent vivo(Context context) {
        Intent intent = new Intent();
        intent.setClassName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.FloatWindowManager");
        intent.putExtra("packagename", context.getPackageName());
        if (hasIntent(context, intent)) return intent;

        intent.setComponent(new ComponentName("com.iqoo.secure", "com.iqoo.secure.safeguard.SoftPermissionDetailActivity"));
        return intent;
    }

    private static Intent meizu(Context context) {
        Intent intent = new Intent("com.meizu.safe.security.SHOW_APPSEC");
        intent.putExtra("packageName", context.getPackageName());
        intent.setComponent(new ComponentName("com.meizu.safe", "com.meizu.safe.security.AppSecActivity"));
        return intent;
    }

    private static boolean hasIntent(Context context, Intent intent) {
        return context.getPackageManager().queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY).size() > 0;
    }

    public static String formatDistance(int distance) {
        if (distance > 1000) {
            if (distance > 999999) {
                distance = 999999;
            }
            return String.format(Locale.getDefault(), "%.2fkm", distance / 1000.0f);
        } else {
            return String.format(Locale.getDefault(), "%dm", distance);
        }
    }

    public static boolean isAliPayInstalled(Context context) {
        Uri uri = Uri.parse("alipays://platformapi/startApp");
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        ComponentName componentName = intent.resolveActivity(context.getPackageManager());
        return componentName != null;
    }

    public static boolean isUnionPayInstalled(Context context) {
        final PackageManager packageManager = context.getPackageManager();//获取packagemanager
        List<PackageInfo> pinfo = packageManager.getInstalledPackages(0);//获取所有已安装程序的包信息
        List<String> pName = new ArrayList<String>();//用于存储所有已安装程序的包名
        //从pinfo中将包名字逐一取出，压入pName list中
        if(pinfo != null){
            for(int i = 0; i < pinfo.size(); i++){
                String pn = pinfo.get(i).packageName;
                pName.add(pn);
            }
        }
        return pName.contains("com.unionpay");//判断pName中是否有目标程序的包名，有TRUE，没有FALSE
    }

    public static boolean isWeChatInstalled(Context context) {
        PackageManager packageManager = context.getPackageManager();
        try {
            // 获取微信应用程序的信息
            packageManager.getPackageInfo("com.tencent.mm", PackageManager.GET_META_DATA);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            // 未找到微信应用程序
            return false;
        }
    }

    public static boolean isCyberIdentityInstalled(Context context) {
        final PackageManager packageManager = context.getPackageManager();//获取packagemanager
        List<PackageInfo> pinfo = packageManager.getInstalledPackages(0);//获取所有已安装程序的包信息
        List<String> pName = new ArrayList<String>();//用于存储所有已安装程序的包名
        //从pinfo中将包名字逐一取出，压入pName list中
        if(pinfo != null){
            for(int i = 0; i < pinfo.size(); i++){
                String pn = pinfo.get(i).packageName;
                pName.add(pn);
            }
        }
        return pName.contains("cn.cyberIdentity.certification");//判断pName中是否有目标程序的包名，有TRUE，没有FALSE
    }

    /**
     * 判断手机是否安装微信
     *
     * @param context 上下文
     * @return
     */
    public static boolean isWxAppInstalledAndSupported(Context context) {
        IWXAPI wxApi = WXAPIFactory.createWXAPI(context, Constant.sdk.tencent.WE_CHAT_APP_ID);

        boolean bIsWXAppInstalledAndSupported = wxApi.isWXAppInstalled();
        if (!bIsWXAppInstalledAndSupported) {
            final PackageManager packageManager = context.getPackageManager();// 获取packagemanager
            List<PackageInfo> pinfo = packageManager.getInstalledPackages(0);// 获取所有已安装程序的包信息
            if (pinfo != null) {
                for (int i = 0; i < pinfo.size(); i++) {
                    String pn = pinfo.get(i).packageName;
                    if (pn.equals("com.tencent.mm")) {
                        return true;
                    }
                }
            }
            return false;
        }

        return true;
    }

}
