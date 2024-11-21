package cn.walmart.app.launcher;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.Nullable;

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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.launcher.bean.ADInfoPhp;
import cn.walmart.app.launcher.bean.EntryTerm;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.login.fragment.PrivacyAgreementText;
import cn.walmart.app.login.onekey.utils.OneLoginUtils;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.ImageLoaderUtil;
import cn.walmart.app.widget.dialog.PrivacyPolicyDialog;
import cn.walmart.app.widget.keyboad.KeyboardVisibilityObserver;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.anim.DefaultNoAnimator;
import timber.log.Timber;

public class LauncherFragment extends BaseFragment {

    static final Integer DELAYS = 1;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_launcher;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        ImmersionBar.with(this).hideBar(BarHide.FLAG_HIDE_STATUS_BAR).init();

        //未申请权限前，不要去定位
//        LocationHelper.getInstance().startLocation();
//        getHomeAndGetWel();
//        if (CacheUtil.loadPrefsBoolean(getContext(), Constant.prefs.KEY_PRIVACY_AGREEMENT, false)) {
//
//        } else {
//            //getMessageInfo();
//            privacyAgreementDialog2();
//        }
        getPrivacyPolicy();

//        privacyAgreementPermissions();
    }

    boolean isClickLink = false;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        if (isClickLink) {
            //getMessageInfo();
            privacyAgreementDialog2();
            isClickLink = false;
        }
    }

    private void privacyAgreementDialog2() {
        PrivacyPolicyDialog dialog = new PrivacyPolicyDialog(_mActivity);
        dialog.setTitle("温馨提示");
        dialog.setPositive("同意");
        dialog.setNegtive("拒绝");
        dialog.setMessage(PrivacyAgreementText.getClickableHtml(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "protocol.txt"), getContext(), this, new LaunchOnClickListener() {

            @Override
            public void launchOnClick() {
                isClickLink = true;
                dialog.dismiss();
            }
        }));
        dialog.setOnClickBottomListener(new PrivacyPolicyDialog.OnClickBottomListener() {
            @Override
            public void onPositiveClick() {
                CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_PRIVACY_AGREEMENT, true);
                Log.e("隐私政策", " dialog.setOnClickBottom");
                initThirdPartySDK();
                privacyAgreementPermissions();
                dialog.dismiss();
            }

            @Override
            public void onNegtiveClick() {
                privacyAgreementNoDialog();
                dialog.dismiss();
            }

            @Override
            public void onCounterClick() {

            }
        });
        dialog.show();
    }

    private void privacyAgreementDialog2(String message, String title) {
        PrivacyPolicyDialog dialog = new PrivacyPolicyDialog(_mActivity);
        if (TextUtils.isEmpty(title)) {
            dialog.setTitle("温馨提示");
        } else {
            dialog.setTitle(title);
        }
        dialog.setPositive("同意");
        dialog.setNegtive("拒绝");
        dialog.setMessage(PrivacyAgreementText.getClickableHtml(message, getContext(), this, new LaunchOnClickListener() {

            @Override
            public void launchOnClick() {
                isClickLink = true;
                dialog.dismiss();
            }
        }));
        dialog.setOnClickBottomListener(new PrivacyPolicyDialog.OnClickBottomListener() {
            @Override
            public void onPositiveClick() {
                CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_PRIVACY_AGREEMENT, true);
                Log.e("隐私政策", " dialog.setOnClickBottom157");
                initThirdPartySDK();
                privacyAgreementPermissions();
                dialog.dismiss();
            }

            @Override
            public void onNegtiveClick() {
                privacyAgreementNoDialog();
                dialog.dismiss();
            }

            @Override
            public void onCounterClick() {

            }
        });
        dialog.show();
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

    private void privacyAgreementPermissions() {
        PrivacyPolicyDialog dialog = new PrivacyPolicyDialog(_mActivity, R.layout.permission_description_dialog);
        dialog.setTitle("温馨提示");
        dialog.setPositive("确定");
        dialog.setSingle(true);
        dialog.setOnClickBottomListener(new PrivacyPolicyDialog.OnClickBottomListener() {
            @Override
            public void onPositiveClick() {
                if (CacheUtil.loadPrefsBoolean(getContext(), Constant.prefs.KEY_PRIVACY_NOTIFICATION, false)) {
                    getHomeAndGetWel();
                } else {
                    privacyAgreementNotification();
                }
                dialog.dismiss();
            }

            @Override
            public void onNegtiveClick() {
                dialog.dismiss();
            }

            @Override
            public void onCounterClick() {

            }
        });
        dialog.show();
    }

    private void privacyAgreementNotification() {
        //getContext()可能会空
        PrivacyPolicyDialog dialog = new PrivacyPolicyDialog(_mActivity, R.layout.notification_description_dialog);
        dialog.setTitle("订单状态、活动促销不错过");
        dialog.setMessage("随时了解订单状态、优惠活动等消息，请允许沃尔玛向您发送通知");
        dialog.setPositive("确定");
        dialog.setSingle(true);
        dialog.setOnClickBottomListener(new PrivacyPolicyDialog.OnClickBottomListener() {
            @Override
            public void onPositiveClick() {
                CacheUtil.savePrefs(_mActivity, Constant.prefs.KEY_PRIVACY_NOTIFICATION, true);
                getHomeAndGetWel();
                dialog.dismiss();
            }

            @Override
            public void onNegtiveClick() {
                getHomeAndGetWel();
                dialog.dismiss();
            }

            @Override
            public void onCounterClick() {

            }
        });
        dialog.show();
    }

    private void privacyAgreementNoDialog() {
        PrivacyPolicyDialog dialog = new PrivacyPolicyDialog(_mActivity, R.layout.not_agree_description_dialog);
        dialog.setTitle("请您仔细阅读相关协议政策内容");
        dialog.setMessage("如果您不同意其中观点，很遗憾我们将无法为您提供服务");
        dialog.setPositive("查看协议");
        dialog.setNegtive("仍不同意");
        dialog.setOnClickBottomListener(new PrivacyPolicyDialog.OnClickBottomListener() {
            @Override
            public void onPositiveClick() {
                //getMessageInfo();
                privacyAgreementDialog2();
                dialog.dismiss();
            }

            @Override
            public void onNegtiveClick() {
                System.exit(0);
                dialog.dismiss();
            }

            @Override
            public void onCounterClick() {

            }
        });
        dialog.show();
    }

    private void getHomeAndGetWel() {
        getWelcomeInfo();
    }

    @SuppressLint("CheckResult")
    private void getWelcomeInfo() {
        RetrofitClient.getInstance().getNewApiService()
                .getReleasePageByType("20")
                .map(new ResultCodeTransformFunction<ADInfoPhp>())
                .timeout(5, TimeUnit.SECONDS)
                .flatMap(adInfoPhp -> {
                    if (adInfoPhp != null) {
                        try {
//                                bean.imageURL = adInfoPhp.getModuleList().get(0).getTemplateVariable().getPictureList().get(0).getSrc();
//                                // 预加载图片
//                                final Drawable drawable = Glide.with(getContext()).load(bean.imageURL)
//                                        .submit(ScreenUtil.getDisplayWidth(), ScreenUtil.getDisplayHeight())
//                                        .get();
                            ShareInfo.getInstance().startAdInfo = adInfoPhp;
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    return Observable.timer(DELAYS, TimeUnit.SECONDS);
                })
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(o -> {
                    startMainPageIfNotNeedGuide();
                }, throwable -> {
                    startMainPageIfNotNeedGuide();
                    Timber.e(throwable, throwable.getMessage());
                }, () -> {
                    Timber.e("初始化结束");
                });
    }

    @SuppressLint("CheckResult")
    private void getMessageInfo() {
        Map<String, Object> options = new HashMap<>();
        options.put("entryType", 20);
        RetrofitClient.getInstance().getNewApiService()
                .getEntryTermsList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(releasePageBean -> {

                    if (releasePageBean == null || releasePageBean.getData() == null) {
                        getHomeAndGetWel();
                    } else {
                        if (!TextUtils.isEmpty(releasePageBean.getData().getTitle())) {
                            if (!TextUtils.isEmpty(releasePageBean.getData().getContent())) {
                                privacyAgreementDialog2(releasePageBean.getData().getContent(), releasePageBean.getData().getTitle());
                            } else {
                                privacyAgreementDialog2("", releasePageBean.getData().getTitle());
                            }
                        } else {
                            if (!TextUtils.isEmpty(releasePageBean.getData().getContent())) {
                                privacyAgreementDialog2(releasePageBean.getData().getContent(), "");
                            } else {
                                privacyAgreementDialog2("", "");
                            }
                        }
                    }
                }, throwable -> {
                    getHomeAndGetWel();
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    private void startMainPageIfNotNeedGuide() {
        final int currentVersionCode = AppUtil.getAppVersionCode(_mActivity);
        final int lastVersionCode = CacheUtil.loadPrefsInt(getContext(), Constant.prefs.KEY_LAST_APP_CODE, 0);
        if (lastVersionCode < currentVersionCode) {
            //说明没有走同意隐私政策那一步（没配置）
            if (!CacheUtil.loadPrefsBoolean(getContext(), Constant.prefs.KEY_PRIVACY_AGREEMENT, false)) {
                CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_PRIVACY_AGREEMENT, true);
                Log.e("隐私政策", "说明没有走同意隐私政策那一步（没配置）");
                initThirdPartySDK();
            }
            // 首次进入不展示广告页
            ShareInfo.getInstance().welcomeAdInfo = null;
            startWithPop(new SplashFragment());
        } else {
            startWelcomeADPageIfExistADInfo();
        }
    }

    private void startWelcomeADPageIfExistADInfo() {
        if (ShareInfo.getInstance().startAdInfo != null
                && ShareInfo.getInstance().startAdInfo.getModuleList() != null
                && !ShareInfo.getInstance().startAdInfo.getModuleList().isEmpty()) {
            WelcomeADFragment welcomeADFragment = new WelcomeADFragment(ShareInfo.getInstance().startAdInfo);
            welcomeADFragment.setFragmentAnimator(new DefaultNoAnimator());
            startWithPop(welcomeADFragment);
        } else {
            startWithPop(new MainFragment());
        }
    }

    private void getPrivacyPolicy() {
        Disposable subscribe = RetrofitClient.getInstance().getNewApiService()
                .getEntryTermsList(1, 1, new int[]{1001, 1002, 1003, 1004})
                .map(new ResultCodeTransformFunction<List<EntryTerm>>())
                .timeout(5, TimeUnit.SECONDS)
                .compose(bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(terms -> {
                            final boolean needUpdate = checkUpdate(terms);
                            if (needUpdate) {
                                PrivacyDialog dialog = PrivacyDialog.instance(getString(R.string.privacy_policy_update), terms);
                                dialog.setOnConfirmListener(agree -> {
                                    if (agree) {
                                        CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_PRIVACY_AGREEMENT, true);
                                        startMainPageIfNotNeedGuide();
                                    } else {
                                        System.exit(0);
                                    }

                                });
                                dialog.show(getChildFragmentManager(), PrivacyDialog.class.getName());
                            } else {
                                startMainPageIfNotNeedGuide();
                            }
                        },
                        throwable -> {
                            Timber.tag("==========>").e(throwable);
                            startMainPageIfNotNeedGuide();
                        },
                        () -> Timber.d("get content of privacy policy finished"));
    }

    private boolean checkUpdate(List<EntryTerm> serverTerms) {
//        String json = CacheUtil.loadPrefsString(App.getInstance(), PrivacyDialog.KEY_PRIVACY_POLICY, null);
//        if (StringUtil.isEmpty(json)) {
//            return true;
//        }
//
//        Map<Integer, EntryTerm> savedMap = new Gson().fromJson(json, new TypeToken<Map<Integer, EntryTerm>>() {
//        }.getType());
//
//        for (EntryTerm serverTerm : serverTerms) {
//            if (savedMap.containsKey(serverTerm.getEntryType())) {
//                EntryTerm savedTerm = savedMap.get(serverTerm.getEntryType());
//                if (savedTerm.getVersionNo() < serverTerm.getVersionNo()) {
//                    return true;
//                }
//
//            } else {
//                return true;
//            }
//        }
//
        for (EntryTerm entryTerm : serverTerms) {
            if (entryTerm.isRequireUpdate()) {
                return true;
            }
        }
        return false;
    }

    public interface LaunchOnClickListener {
        public void launchOnClick();
    }
}
