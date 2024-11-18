package com.yijiago.ecstore.base;

import android.app.Activity;
import android.content.Context;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.text.TextUtils;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.multidex.MultiDex;
import androidx.multidex.MultiDexApplication;

import com.baidu.mobstat.StatService;
import com.gnete.upbc.cashier.GneteEnv;
import com.gnete.upbc.cashier.GnetePayConfig;
import com.helipay.sdk.minipay.api.MNApi;
import com.helipay.zsppay_lib.ZSPPayApi;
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
import com.sobot.chat.SobotApi;
import com.sobot.chat.SobotUIConfig;
import com.sobot.chat.ZCSobotApi;
import com.sobot.chat.api.apiUtils.SobotBaseUrl;
import com.sobot.chat.api.enumtype.SobotChatAvatarDisplayMode;
import com.sobot.chat.api.enumtype.SobotChatTitleDisplayMode;
import com.yijiago.ecstore.BuildConfig;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.location.LocationManager;
import com.yijiago.ecstore.login.onekey.utils.OneLoginUtils;
import com.yijiago.ecstore.platform.home.selectcity.utils.ScreenUtils;
import com.yijiago.ecstore.platform.home.selectcity.utils.ToastUtils;
import com.yijiago.ecstore.receiver.ApplicationLifecycleListener;
import com.yijiago.ecstore.receiver.ForegroundChangedReceiver;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DebuggerUtils;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.widget.keyboad.KeyboardVisibilityObserver;
import com.yijiago.ecstore.widget.refresh.HomeRefreshHeader;

import cn.jiguang.api.utils.JCollectionAuth;
import cn.jpush.android.api.JPushInterface;
import me.yokeyword.fragmentation.Fragmentation;
import me.yokeyword.fragmentation.helper.ExceptionHandler;
import timber.log.Timber;


public class App extends MultiDexApplication {

    // 清空信息
    public static boolean clsMsg = false;

    // 记录message数量
    public static String count = "";
    public static String notify_count = "";
    public static String promotion_count = "";

    private static App sApp;
    private ApplicationLifecycleListener mListener;

    public static App getInstance() {
        return sApp;
    }

    public Activity getTopActivity() {
        return mListener.getTopActivity();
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
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        sApp = this;
        if(Constant.getHost2().startsWith("http://mb2c.lsyj.branch")) {
            //跨境购微信SDK默认交易环境为正式环境，如需使用测试环境调试
            //GnetePayConfig.builder().env(GneteEnv.TEST);//暂用正式环境
        }
        initUtil();
        //关掉动态调试拦截
        //DebuggerUtils.checkDebuggableInNotDebugModel(this);
        initFragmentation();

        initPlayer(this);


        LocalBroadcastManager.getInstance(this).registerReceiver(new ForegroundChangedReceiver()
                , new IntentFilter(ApplicationLifecycleListener.ACTION_FOREGROUND_CHANGED));
        registerActivityLifecycleCallbacks(mListener = new ApplicationLifecycleListener());


        if (CacheUtil.loadPrefsBoolean(this, Constant.prefs.KEY_PRIVACY_AGREEMENT, false)) {
            JCollectionAuth.setAuth(this,true);
            //智齿
            SobotBaseUrl.setApi_Host(Constant.SobotApi.API_HOST);
            initSobotApp();
            setSobotUIConfig();
            JCollectionAuth.enableAutoWakeup(this, false);
            JPushInterface.init(this);
            JPushInterface.setDebugMode(BuildConfig.DEBUG);
            /**
             * OneLogin 初始化
             */
            OneLoginUtils.init(this);

            LocationManager.init(this);// 定位
            ImageLoaderUtil.initialize(this);// 图片加载
            //StatService.autoTrace(this, true, false);

            ZSPPayApi.INSTANCE.init(this);
            MNApi.INSTANCE.init(this, "wx4145da3baa17d077");

            KeyboardVisibilityObserver.getInstance().init(this);
        } else {
            JCollectionAuth.setAuth(this,false);
        }

        random16();



    }

    /**
     * 初始化智齿 sdk
     */
    private void initSobotApp() {
        /*
         * 初始化sdk
         * @param context 上下文  必填
         * @param appkey  用户的appkey  必填 如果是平台版用户需要传总公司的appkey
         * @param uid     用户的唯一标识，不能传一样的值，可以为空
         */
        ZCSobotApi.initSobotSDK(getApplicationContext(), Constant.SobotApi.APP_KEY, "");
        // initPlatformUnion()在initSobotSDK()之后调用
        ZCSobotApi.initPlatformUnion(getApplicationContext(), Constant.SobotApi.PLATFORM_UNION_CODE, Constant.SobotApi.PLATFORM_SECRET_KEY); // platformUnionCode - 平台id
    }

    /**
     * 设置智齿的UI
     */
    private void setSobotUIConfig() {
        //设置 toolbar右边第一个按钮是否显示，默认显示（更多 2.9.5新增）
        SobotUIConfig.sobot_title_right_menu1_display = false;
        //设置 toolbar右边第二个按钮是否显示，默认隐藏（评价）
        SobotUIConfig.sobot_title_right_menu2_display = false;
        //设置 toolbar右边第三个按钮是否显示，默认隐藏（电话 2.9.5新增）
        SobotUIConfig.sobot_title_right_menu3_display = true;
        //修改toolbar右边第三个按钮的图片(电话图标R.drawable.sobot_phone)
        SobotUIConfig.sobot_title_right_menu3_bg = R.mipmap.icon_message_chat_service;
//        //设置toolbar右边第三个按钮电话需要拨打的号码
//        //SobotUIConfig.sobot_title_right_menu3_call_num = "18510000000";

        /*
         * 设置聊天界面头部标题栏的昵称模式
         *
         * @param context      上下文对象
         * @param title_type   titile的显示模式
         *    SobotChatTitleDisplayMode.Default:显示客服昵称(默认)
         *    SobotChatTitleDisplayMode.ShowFixedText:显示固定文本
         *    SobotChatTitleDisplayMode.ShowCompanyName:显示console设置的企业名称
         * @param custom_title 如果需要显示固定文本，需要传入此参数，其他模式可以不传
         * @param isShowTitle  是否显示标题
         */
        ZCSobotApi.setChatTitleDisplayMode(getApplicationContext(), SobotChatTitleDisplayMode.ShowFixedText, "易佳客服", true);

        /*
         * 设置聊天界面标题栏的头像模式
         *
         * @param context           上下文对象
         * @param avatar_type       头像的显示模式
         * SobotChatAvatarDisplayMode.Default:显示客服头像(默认)
         * SobotChatAvatarDisplayMode.ShowFixedAvatar:显示固定头像
         * SobotChatAvatarDisplayMode.ShowCompanyAvatar:显示console设置的企业名称
         * @param custom_avatar_url 如果需要显示固定头像，需要传入此参数，其他模式可以不传
         * @param isShowAvatar      是否显示头像
         */
        String url = "https://sobot-test.oss-cn-beijing.aliyuncs.com/console/66a522ea3ef944a98af45bac09220861/userImage/20191024164346682.PNG";
        SobotApi.setChatAvatarDisplayMode(getApplicationContext(), SobotChatAvatarDisplayMode.Default, url, false);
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

}
