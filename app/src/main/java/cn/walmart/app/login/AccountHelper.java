package cn.walmart.app.login;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.text.TextUtils;
import android.util.Log;

//import cn.jpush.android.api.JPushInterface;
import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.PersistentCookieStore;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.walmartCookie;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.event.UserInfoSavedEvent;
import cn.walmart.app.login.bean.MemberInfoBean;
import cn.walmart.app.login.bean.UserInfoBean;
import cn.walmart.app.login.fragment.LoginBaseActivity;
import cn.walmart.app.login.onekey.utils.OneLoginResult;
import cn.walmart.app.login.onekey.utils.OneLoginUtils;
import cn.walmart.app.mall.MallVO;
import cn.walmart.app.platform.cart.bean.Shopcart;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.Constants;
import cn.walmart.app.utils.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

//当前登录用户信息
public class AccountHelper {

    private static AccountHelper accountHelper;
    private final OneLoginResult oneLoginResult = new OneLoginResult() {
        @Override
        public void onResult() {
        }

        @Override
        public void onResult(int flag) {
            super.onResult(flag);
            final Activity activity = App.getInstance().getTopActivity();
            if (activity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
                activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            }
        }
    };
    private String token;
    private UserInfoBean userInfo;
    private MemberInfoBean memberInfo;
    private Shopcart shopcart;
    //private TabBarVO tabBarVO;
    private String mallId;
    private MallVO mallIdBindMallVO;// 购物中心ID绑定的Mall
    private MallVO mallVO;// 当前购物中心
    private String marketsId;// 超市到家 Id
    private OnLoginHandler loginHandler;
    private OneLoginUtils oneLoginUtils;

    private AccountHelper() {
        final String token = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.token", "");

        this.token = token;
        this.shopcart = new Shopcart();
    }

    public static AccountHelper getInstance() {
        if (accountHelper == null) {
            synchronized (AccountHelper.class) {
                if (accountHelper == null) {
                    accountHelper = new AccountHelper();
                }
            }
        }

        return accountHelper;
    }

    /**
     * @return 是否登录
     */
    public boolean isLogin() {
        return !TextUtils.isEmpty(getToken());
    }

    /**
     * 记录登录状态并处理登录回调
     *
     * @param token
     */
    @SuppressLint("CheckResult")
    public void login(SupportFragment loginFragment, String token) {
        this.token = token;
        ShareInfo info = ShareInfo.getInstance();
        info.setClickCouponPopup(false);
//        queryOnlineState(token, loginFragment);
        initUserInfo(loginFragment);
        //if (loginHandler != null) {
//        Map<String, Object> options = new HashMap<>();
//        options.put("companyId", "3000");
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .getUserInfo(options)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(account -> {
//
////                    AccountHelper.getInstance().setUserInfo(account);
////                    CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.mobile", account.getData().getUserInfo().getMobile());
////                    CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.id", account.getData().getUserInfo().getUserId());
////                    CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.headPicUrl", null == account.getData().getUserInfo().getHeadPicUrl() ? "" : account.getData().getUserInfo().getHeadPicUrl());
////                    if (loginHandler != null) {
////                        loginHandler.next(loginFragment);
////                        loginHandler = null;
////                    }
////                    getCheckCaptain();
//                    initUserInfo(loginFragment);
//                }, throwable -> {
//                    Timber.e(throwable, "同步失败");
//                    if (loginHandler != null) {
//                        loginHandler.next(loginFragment);
//                        loginHandler = null;
//                    }
//                });
        //}
        CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.token", token);
    }

    /**
     * 获取个人信息
     *
     * @param loginFragment
     */
    @SuppressLint("CheckResult")
    private void initUserInfo(SupportFragment loginFragment) {
        RetrofitClient.getInstance().getNewApiService().getPersonInfo()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                            if (null != result) {
                                if (result.getData() != null) {
                                    UserInfoBean userInfoBean = new UserInfoBean();
                                    userInfoBean.setCode(result.getErrorcode() + "");
                                    UserInfoBean.UserInfo userInfo = new UserInfoBean.UserInfo();
                                    userInfo.setHeadPicUrl(result.getData().getHeadPicUrl());
                                    userInfo.setMobile(result.getData().getMobile());
                                    userInfo.setNickname(result.getData().getNickname());
                                    userInfo.setUserId(result.getData().getId() + "");
                                    userInfo.setExtField1(result.getData().getExtField1());
                                    UserInfoBean.Data data = new UserInfoBean.Data();
                                    data.setUserInfo(userInfo);
                                    userInfoBean.setData(data);
                                    AccountHelper.getInstance().setUserInfo(userInfoBean);
                                    Log.e("PERSON result", userInfoBean.toString());

                                    if (!TextUtils.isEmpty(result.getData().getHeadPicUrl())) {
//                                    Glide.with(getContext()).load(mBean.getHeadPicUrl()).apply(RequestOptions.bitmapTransform(new CircleCrop())).into(avatar);
                                        CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.headPicUrl", null == result.getData().getHeadPicUrl() ?
                                                "" : result.getData().getHeadPicUrl());
                                    }
                                    if (!TextUtils.isEmpty("" + result.getData().getId())) {
//                                    Glide.with(getContext()).load(mBean.getHeadPicUrl()).apply(RequestOptions.bitmapTransform(new CircleCrop())).into(avatar);
                                        CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.id", "" + result.getData().getId());
                                    }
                                    if (!TextUtils.isEmpty(result.getData().getMobile())) {
//                                    Glide.with(getContext()).load(mBean.getHeadPicUrl()).apply(RequestOptions.bitmapTransform(new CircleCrop())).into(avatar);
                                        CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.mobile", null == result.getData().getMobile() ?
                                                "" : result.getData().getMobile());
                                    }

                                    EventBus.getDefault().post(new UserInfoSavedEvent());
                                }

//                                personalInfoUid.setText("" + mBean.getId());
//                                personalInfoPhone.setText("" + mBean.getMobile());
//                                CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.mobile", mBean.getMobile());
//                                CacheUtil.savePrefs(App.getInstance(), "com.yijiago.user.id", mBean.getUserId());
                                if (loginHandler != null) {
                                    loginHandler.next(loginFragment);
                                    loginHandler = null;
                                }
//                                getCheckCaptain();
                            } else {
                                Timber.e("登录获取个人信息同步失败");
                                if (loginHandler != null) {
                                    loginHandler.next(loginFragment);
                                    loginHandler = null;
                                }
                            }
                        }, throwable -> {
                            Timber.e(throwable, "同步失败");
                            if (loginHandler != null) {
                                loginHandler.next(loginFragment);
                                loginHandler = null;
                            }
                        }
                );
    }

    private void getCheckCaptain() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .checkCaptain()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(checkCaptainBean -> {
                    CacheUtil.saveObject(App.getInstance(), Constants.TUAN_ZHANG_ID, checkCaptainBean.getData().getId());
                    CacheUtil.saveObject(App.getInstance(), Constants.TUAN_ZHANG_NAME, checkCaptainBean.getData().getCaptainName());
                    CacheUtil.saveObject(App.getInstance(), Constants.TUAN_ZHANG_ZITI_ID, checkCaptainBean.getData().getSelfStationId());
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void queryOnlineState(String ut, SupportFragment loginFragment) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryOnlineState()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.getCode() == 1) {
                        logout();
                        ToastUtil.alertCenter(loginFragment.getContext(), "账号被冻结");
                    }
                }, throwable -> {
                });
    }

    /**
     * 退出登录
     */
    public void logout() {
        emptyLoginData();
        unbundleAlias();
    }

    public void emptyLoginData() {
        accountHelper = null;
        token = null;

        CacheUtil.removePrefs(App.getInstance(), "com.yijiago.user.token");
        CacheUtil.removePrefs(App.getInstance(), "com.yijiago.user.id");
        CacheUtil.removePrefs(App.getInstance(), "com.yijiago.user.com.yijiago.user.headPicUrl");
        CacheUtil.removePrefs(App.getInstance(), Constants.TUAN_ZHANG_ID);
        CacheUtil.removePrefs(App.getInstance(), Constants.TUAN_ZHANG_ZITI_ID);


        /**
         * OneLogin 初始化
         */
        OneLoginUtils.init(App.getInstance());
        walmartCookie mWalmartCookie = new walmartCookie(App.getInstance());
        mWalmartCookie.removeAll();
    }

    public void unbundleAlias() {
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .unbundleAlias(JPushInterface.getRegistrationID(App.getInstance().getApplicationContext()), 1)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(MmsCode -> {
//                    /*accountHelper = null;
//                    token = null;
//
//                    CacheUtil.removePrefs(App.getInstance(), "com.yijiago.user.token");
//                    CacheUtil.removePrefs(App.getInstance(), "com.yijiago.user.id");
//                    CacheUtil.removePrefs(App.getInstance(), Constants.TUAN_ZHANG_ID);
//                    CacheUtil.removePrefs(App.getInstance(), Constants.TUAN_ZHANG_ZITI_ID);
//
//                    *//**
//                     * OneLogin 初始化
//                     *//*
//                    OneLoginUtils.init(App.getInstance());*/
//                }, throwable -> {
//                    /*accountHelper = null;
//                    token = null;
//
//                    CacheUtil.removePrefs(App.getInstance(), "com.yijiago.user.token");
//                    CacheUtil.removePrefs(App.getInstance(), "com.yijiago.user.id");
//                    CacheUtil.removePrefs(App.getInstance(), Constants.TUAN_ZHANG_ID);
//                    CacheUtil.removePrefs(App.getInstance(), Constants.TUAN_ZHANG_ZITI_ID);
//
//                    *//**
//                     * OneLogin 初始化
//                     *//*
//                    OneLoginUtils.init(App.getInstance());*/
//                });

    }

    public UserInfoBean getUserInfo() {
        if (userInfo == null){
            userInfo = new UserInfoBean();
        }
        return userInfo;
    }

    public void setUserInfo(UserInfoBean userInfo) {
        this.userInfo = userInfo;
    }

    public MemberInfoBean getMemberInfo() {
        return memberInfo;
    }

    public void setMemberInfo(MemberInfoBean memberInfo) {
        this.memberInfo = memberInfo;
    }

    public Shopcart getShopcart() {
        return shopcart;
    }

    /*public TabBarVO getTabBar() {
        return tabBarVO;
    }

    public void setTabBar(TabBarVO tabBarVO) {
        this.tabBarVO = tabBarVO;
    }*/

    public void setShopcart(Shopcart shopcartInfo) {
        this.shopcart = shopcartInfo;
    }

    public MallVO getMall() {
        return mallVO;
    }

    public void setMall(MallVO mallVO) {
        this.mallVO = mallVO;
    }

    public String getToken() {
        return token;
//        return "11e815f6d20604d3ab0c9815d1df1dd7f";
    }

    /**
     * @param handler
     * @return 是否已经登录
     */
    public boolean doLoginIfNeed(BaseFragment fragment, OnLoginHandler handler) {
        boolean isLogin = false;
        if (isLogin()) {
            isLogin = true;
            if (handler != null) {
                handler.next(null);
                handler = null;
            }
        } else {
            this.loginHandler = handler;
            // 暂时使用 Activity 跳转（Fragment）
            final Activity activity = App.getInstance().getTopActivity();
            //防止连点两次登录
            if (activity instanceof LoginBaseActivity) {
                return false;
            }
            //老的登录
            //Intent intent = LoginBaseActivity.getIntentWithFragment(activity, OneKeyLoginFragment.class);
            //activity.startActivity(intent);
            //一键登录
            if (activity != null) {
//                Intent intent = LoginBaseActivity.getIntentWithFragment(activity, LoginFragment.class);
                activity.startActivity(new Intent(activity, LoginActivity.class));
            }
        }
        return isLogin;
    }

    public String getMarketsId() {
        return marketsId;
    }

    public void setMarketsId(String marketsId) {
        this.marketsId = marketsId;
    }

    public String getMallId() {
        return mallId;
    }

    public void setMallId(String mallId) {
        this.mallId = mallId;
    }

    public MallVO getMallIdBindMallVO() {
        return mallIdBindMallVO;
    }

    public void setMallIdBindMallVO(MallVO mallIdBindMallVO) {
        this.mallIdBindMallVO = mallIdBindMallVO;
    }

    public interface OnLoginHandler {
        /**
         * 下一步
         */
        void next(SupportFragment currentFragment);
    }


}
