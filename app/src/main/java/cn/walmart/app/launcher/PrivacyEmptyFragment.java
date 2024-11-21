package cn.walmart.app.launcher;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gyf.immersionbar.BarHide;
import com.gyf.immersionbar.ImmersionBar;
import com.helipay.sdk.minipay.api.MNApi;
import com.helipay.zsppay_lib.ZSPPayApi;
import com.sobot.chat.SobotApi;
import com.sobot.chat.SobotUIConfig;
import com.sobot.chat.ZCSobotApi;
import com.sobot.chat.api.apiUtils.SobotBaseUrl;
import com.sobot.chat.api.enumtype.SobotChatAvatarDisplayMode;
import com.sobot.chat.api.enumtype.SobotChatTitleDisplayMode;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.concurrent.TimeUnit;

import cn.jiguang.api.utils.JCollectionAuth;
import cn.jpush.android.api.JPushInterface;
import cn.walmart.app.BuildConfig;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.login.onekey.utils.OneLoginUtils;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.ImageLoaderUtil;
import cn.walmart.app.widget.keyboad.KeyboardVisibilityObserver;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class PrivacyEmptyFragment extends BaseFragment {
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_empty;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        ImmersionBar.with(this).hideBar(BarHide.FLAG_HIDE_BAR).init();

// 或 webView.loadData(htmlString, "text/html; charset=utf-8", "UTF-8"); // 加载HTML字符串
        initPrivacy();
//        content.loadData(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "protocol2.txt"),"text/html; charset=utf-8", "UTF-8");
        //"PrivacyAgreementText.getClickableHtml( getContext(), this, new LauncherFragment.LaunchOnClickListener() {
//
//            @Override
//            public void launchOnClick() {
//
//            }
//        }));
        //这一句很重要，否则ClickableSpan内的onClick方法将无法触发！！
//        text_counter.setMovementMethod(LinkMovementMethod.getInstance());
//        text_counter.setHighlightColor(getContext().getResources().getColor(R.color.transparent));
//        text_counter.setLinkTextColor(getContext().getResources().getColor(R.color.blue));

    }

    static final Integer DELAYS = 1;
    String privacyString = "";

    @SuppressLint("CheckResult")
    private void initPrivacy() {
        //                    startMainPageIfNotNeedGuide();
        RetrofitClient.getInstance().getNewApiService()
                .getEntryTermsList(1, 1, new int[]{1001})
                .map(new ResultCodeTransformFunction<String>())
                .timeout(5, TimeUnit.SECONDS)
                .flatMap(jsonStr -> {

                    try {
                        JSONArray jsonArray = JSON.parseArray(jsonStr);
                        for (int i = 0; i < jsonArray.size(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            int entryType = jsonObject.getIntValue("entryType");
                            String contentStr = jsonObject.getString("content");
                            if (entryType == 1001) {
                                Log.e("隐私政策", contentStr);
                                privacyString = contentStr;
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }


                    return Observable.timer(DELAYS, TimeUnit.SECONDS);
                })
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(o -> {
//                    startMainPageIfNotNeedGuide();
                    PrivacyDialog dialog = PrivacyDialog.instance(privacyString);
                    dialog.setOnConfirmListener(new PrivacyDialog.OnConfirmListener() {
                        @Override
                        public void onConfirm(boolean agree) {
                            if (agree) {
                                CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_PRIVACY_AGREEMENT, true);
                                Log.e("隐私政策", "R.id.agree同意隐私政策");
                                initThirdPartySDK();
                                startWithPop(new SplashFragment());
                            } else {
                                System.exit(0);
                            }

                        }
                    });
                    dialog.show(getChildFragmentManager(), "");
//                    text_counter.setText(privacyString.toString());
                }, Timber::e, () -> {
                    Timber.e("初始化结束");
                });

    }

    //同意隐私后，再初始化第三方sdk
    public void initThirdPartySDK() {
        JCollectionAuth.setAuth(App.getInstance(), true);
        JCollectionAuth.enableAutoWakeup(App.getInstance(), false);
        JPushInterface.init(App.getInstance());
        JPushInterface.setDebugMode(BuildConfig.DEBUG);
        /**
         * OneLogin 初始化
         */
        OneLoginUtils.init(App.getInstance());

        //智齿
        SobotBaseUrl.setApi_Host(Constant.SobotApi.API_HOST);
        initSobotApp();
        setSobotUIConfig();

        LocationManager.init(App.getInstance());// 定位
        ImageLoaderUtil.initialize(App.getInstance());// 图片加载
        //StatService.autoTrace(App.getInstance(), true, false);

        ZSPPayApi.INSTANCE.init(App.getInstance());
        MNApi.INSTANCE.init(App.getInstance(), "wx4145da3baa17d077");

        KeyboardVisibilityObserver.getInstance().init(App.getInstance());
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
        ZCSobotApi.initSobotSDK(App.getInstance(), Constant.SobotApi.APP_KEY, "");
        // initPlatformUnion()在initSobotSDK()之后调用
        ZCSobotApi.initPlatformUnion(App.getInstance(), Constant.SobotApi.PLATFORM_UNION_CODE, Constant.SobotApi.PLATFORM_SECRET_KEY); // platformUnionCode - 平台id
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
        ZCSobotApi.setChatTitleDisplayMode(App.getInstance(), SobotChatTitleDisplayMode.ShowFixedText, "易佳客服", true);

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
        SobotApi.setChatAvatarDisplayMode(App.getInstance(), SobotChatAvatarDisplayMode.Default, url, false);
    }
}
