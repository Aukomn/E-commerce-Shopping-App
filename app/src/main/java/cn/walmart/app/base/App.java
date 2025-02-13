package cn.walmart.app.base;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.net.ConnectivityManager;
import android.text.TextUtils;
import android.util.Log;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.igexin.sdk.PushManager;
import com.kk.taurus.playerbase.config.PlayerConfig;
import com.kk.taurus.playerbase.config.PlayerLibrary;
import com.kk.taurus.playerbase.record.PlayRecordManager;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.DefaultRefreshFooterCreator;
import com.scwang.smartrefresh.layout.api.DefaultRefreshHeaderCreator;
import com.scwang.smartrefresh.layout.api.RefreshFooter;
import com.scwang.smartrefresh.layout.api.RefreshHeader;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.footer.ClassicsFooter;

import java.util.LinkedList;

import cn.walmart.app.BuildConfig;
import cn.walmart.app.R;
import cn.walmart.app.base.receiver.ApplicationLifecycleListener;
import cn.walmart.app.base.receiver.ForegroundChangedReceiver;
import cn.walmart.app.wemhome.selectcity.utils.ToastUtils;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.wemutil.network.NetworkChangeReceiver;
import cn.walmart.app.wemwidget.keyboad.KeyboardVisibilityObserver;
import cn.walmart.app.wemwidget.refresh.HomeRefreshHeader;
import me.yokeyword.fragmentation.Fragmentation;
import me.yokeyword.fragmentation.helper.ExceptionHandler;
import timber.log.Timber;


public class App extends Application {

    // 清空信息
    public static boolean clsMsg = false;

    // 记录message数量
    public static String count = "";
    public static String notify_count = "";
    public static String promotion_count = "";

    private static App sApp;
    private ApplicationLifecycleListener mListener;
    private NetworkChangeReceiver networkChangeReceiver;

    public static App getInstance() {
        return sApp;
    }

    public Activity getTopActivity() {
        return mListener.getTopActivity();
    }

    public LinkedList<Activity> getActivityStack(){
        return mListener.getActivityStack();
    }

    /**
     * 重写 getResource 方法，防止系统字体影响
     */
    @Override
    public Resources getResources() {//禁止app字体大小跟随系统字体大小调节
        Resources resources = super.getResources();
        if (resources != null && resources.getConfiguration().fontScale != 1.0f) {
            android.content.res.Configuration configuration = resources.getConfiguration();
            configuration.fontScale = 1.0f;
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        }
        return resources;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        sApp = this;
        if (Constant.getHost2().startsWith("http://mb2c.lsyj.branch")) {
            //跨境购微信SDK默认交易环境为正式环境，如需使用测试环境调试
            //GnetePayConfig.builder().env(GneteEnv.TEST);//暂用正式环境
        }
        initUtil();
        //关掉动态调试拦截
        //DebuggerUtils.checkDebuggableInNotDebugModel(this);
        initFragmentation();

        //initPlayer(this);


        LocalBroadcastManager.getInstance(this).registerReceiver(new ForegroundChangedReceiver()
                , new IntentFilter(ApplicationLifecycleListener.ACTION_FOREGROUND_CHANGED));
        registerActivityLifecycleCallbacks(mListener = new ApplicationLifecycleListener());


        if (CacheUtil.loadPrefsBoolean(this, Constant.prefs.KEY_PRIVACY_AGREEMENT, false)) {
//            JCollectionAuth.setAuth(this,true);

            if (BuildConfig.DEBUG) {
                PushManager.getInstance().setDebugLogger(this, s -> Log.i("PUSH_LOG", s));
            }

//            JCollectionAuth.enableAutoWakeup(this, false);
//            JPushInterface.init(this);
//            JPushInterface.setDebugMode(BuildConfig.DEBUG);

            //LocationManager.init(this);// 定位
            //ImageLoaderUtil.initialize(this);// 图片加载
            //StatService.autoTrace(this, true, false);

            KeyboardVisibilityObserver.getInstance().init(this);
        } else {
//            JCollectionAuth.setAuth(this,false);
        }

        random16();
        //注册网络状态监听
        networkChangeReceiver = new NetworkChangeReceiver();
        IntentFilter intentFilter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkChangeReceiver, intentFilter);

        initBuriedPointUtil();
        installPoint();

    }

    //生成16位随机数 //未登录时传sessionId，登录传ut
    public void random16() {
        final String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        if (!TextUtils.isEmpty(sessionId)) {
            return;
        }
        String strRand = "";
        for (int i = 0; i < 16; i++) {
            strRand += String.valueOf((int) (Math.random() * 10));
        }
        CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.sessionId", strRand);
    }

    private void initPlayer(Context context) {
        PlayerConfig.setUseDefaultNetworkEventProducer(true);
        //初始化库
        PlayerLibrary.init(context);

        //播放记录的配置
        //开启播放记录
        PlayerConfig.playRecord(false);
        PlayRecordManager.setRecordConfig(
                new PlayRecordManager.RecordConfig.Builder()
                        .setMaxRecordCount(30)
//                        .setRecordKeyProvider()
//                        .setOnRecordCallBack()
                        .build());
    }

    private void initFragmentation() {
        Fragmentation.builder()
                .debug(BuildConfig.DEBUG)
                .stackViewMode(Fragmentation.BUBBLE)
                .handleException(new ExceptionHandler() {
                    @Override
                    public void onException(Exception e) {
                        Timber.e(e);
                    }
                })
                .install();
    }

    //static 代码段可以防止内存泄露
    static {
        //设置全局的Header构建器
        SmartRefreshLayout.setDefaultRefreshHeaderCreator(new DefaultRefreshHeaderCreator() {
            @Override
            public RefreshHeader createRefreshHeader(Context context, RefreshLayout layout) {
                layout.setPrimaryColorsId(R.color.colorPrimary, android.R.color.white);//全局设置主题颜色
                return new HomeRefreshHeader(context);
            }
        });
        //设置全局的Footer构建器
        SmartRefreshLayout.setDefaultRefreshFooterCreator(new DefaultRefreshFooterCreator() {
            @Override
            public RefreshFooter createRefreshFooter(Context context, RefreshLayout layout) {
                //指定为经典Footer，默认是 BallPulseFooter
                return new ClassicsFooter(context).setDrawableSize(20);
            }
        });
    }

    private void initUtil() {
        ToastUtils.init(this);
        ScreenUtils.init(this);
    }

    private void initBuriedPointUtil() {

        try {
            PackageManager packageManager = getPackageManager();
            ApplicationInfo applicationInfo = packageManager.getApplicationInfo(getPackageName(), 0);
            if ((applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0 &&
                    (applicationInfo.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0) {
                BuriedPointUtil.getInstance().init();
            }
        } catch (PackageManager.NameNotFoundException e) {
            BuriedPointUtil.getInstance().init();
        }
    }

    private void installPoint() {
        String version = CacheUtil.loadPrefsString(this, Constant.prefs.KEY_APP_VERSION, "");
        if (TextUtils.isEmpty(version)) {
            CacheUtil.savePrefs(this, Constant.prefs.KEY_APP_VERSION, AppUtil.getAppVersionName(this));
            ParamExt paramExt=new ParamExt();
            paramExt.setInstall_type("first");
            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.app_install
                    , BuriedPointConstant.app_install
                    , paramExt, null);

        } else if (!AppUtil.getAppVersionName(this).equals(version)) {
            ParamExt paramExt=new ParamExt();
            paramExt.setInstall_type("update");

            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.app_install
                    , BuriedPointConstant.app_install
                    , paramExt, null);
        }
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        unregisterReceiver(networkChangeReceiver);
    }
}
