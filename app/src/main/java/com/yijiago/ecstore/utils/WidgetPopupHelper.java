package com.yijiago.ecstore.utils;

import android.os.Build;
import android.text.TextUtils;
import android.util.Log;

import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.yijiago.ecstore.BuildConfig;
import com.yijiago.ecstore.activities.FloorNavigationFragment;
import com.yijiago.ecstore.arrivalshop.fragment.ArrivalShopCmsFragment;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.coupon.fragment.GetCouponFragment;
import com.yijiago.ecstore.event.TabBarEvent;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.group.fragment.GroupHomeNewFragment;
import com.yijiago.ecstore.group.fragment.PeriodAllGoodsFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsSearchFragment;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.cate.fragment.PlatformClassificationContainerFragment;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.membercode.fragment.MemberCodeFragment;
import com.yijiago.ecstore.platform.search.fragment.NewPlatformSearchResultFragment;
import com.yijiago.ecstore.seckill.fragment.SeckillFragment;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//弹窗跳转
public class WidgetPopupHelper {

    private BaseFragment mFragment;

    public WidgetPopupHelper(BaseFragment fragment) {
        mFragment = fragment;
    }

    public void linkJump(String linkUrl) {
        if (TextUtils.isEmpty(linkUrl)) {
            return;
        }

        try {
            linkUrl = URLDecoder.decode(linkUrl, "utf-8");
            JSONObject jsonObject = new JSONObject(linkUrl);
            String type = (String) jsonObject.get("type");
            String type2 = "";

            if (StringUtil.isEmpty(type) || !type.contains("|")) {
                return;
            }
            String[] typeArr = type.split("[|]");
            if (typeArr.length == 2) {
                type = typeArr[0];
                type2 = typeArr[1];
            }
            if (type.contains("商品")) {
                //商品详情
                if (linkUrl.contains("itemId=")) {
                    String data = (String) jsonObject.get("appData");
                    if (data.length() <= 7) {
                        return;
                    }
                    String goodsId = data.substring(data.indexOf("itemId=") + 7, data.length());
                    mFragment.start(GoodsDetailFragment.newInstance(goodsId));
                }
            } else if (type.contains("搜索页")) {
                String keyword = type2;
                if (mFragment instanceof HomeShopDetailsFragment) {
                    String shopId = ((HomeShopDetailsFragment) mFragment).getShopId();
                    mFragment.start(HomeShopDetailsSearchFragment.newInstance(shopId, keyword, 0));
                    return;
                }
                mFragment.start(NewPlatformSearchResultFragment.newInstance(keyword));
            } else if (type.contains("自定义")) {
                String appData = (String) jsonObject.get("appData");
                //跳转小程序
                if (appData.startsWith("xcx:")) {

                    if (!AppUtil.isWxAppInstalledAndSupported(mFragment.getContext())) {
                        mFragment.showToast("需要跳转微信小程序，请先安装微信");
                    }

                    boolean status = appData.contains("appid2=");
                    if (status) {
                        String getPath = appData.substring(appData.indexOf("xcx:") + 4, appData.indexOf("?"));
                        String params = appData.split("\\?")[1];
                        String[] paramsArray = params.split("&");
                        Map<String, String> jsonStr = new HashMap<>();
                        for (int i = 0; i < paramsArray.length; i++) {
                            String[] str = paramsArray[i].split("=");
                            jsonStr.put(str[0], str[1]);
                        }
                        String getUserName = jsonStr.get("appid2");
                        //String getUserName = appData.substring(appData.indexOf("appid2=") + 7, appData.length());
                        checkoutCmbWXPayApplet(getPath, getUserName);
                    } else {
                        String getPath = appData.substring(appData.indexOf("xcx:") + 4, appData.length());
                        checkoutCmbWXPay(getPath);
                    }
                    return;
                }

                if (appData.contains("isNeedUT=1")) {
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                        String token = AccountHelper.getInstance().getToken();
                        String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
                        mFragment.start(H5WebFragment.getInstance(urlSwitch(appData) + "&ut=" + token + "&mobile=" + mobile));
                    });
                } else {
                    mFragment.start(H5WebFragment.getInstance(urlSwitch(appData)));
                }

            } else if (type.contains("页面")) {
                String appData = (String) jsonObject.get("appData");
                String pageId = appData.substring(appData.indexOf("id=") + 3, appData.length());
                mFragment.start(CmsFormatFragment.newInstance(pageId, false));
            } else if (type.contains("进店")) {
                long appData = (long) jsonObject.get("appData");
                mFragment.start(ArrivalShopCmsFragment.getInstance(appData));
            } else if (type.contains("优惠券")) {
                String appData = (String) jsonObject.get("appData");
                getCouponIfLogin(appData);
            } else if (type.contains("楼层导航")) {
                long appData = (long) jsonObject.get("appData");
                mFragment.start(FloorNavigationFragment.getInstance(appData));
            } else if (type.contains("联盛团")) {
                String appData = (String) jsonObject.get("appData");
                String regEx = "[^0-9]";
                Pattern p = Pattern.compile(regEx);
                Matcher m = p.matcher(appData);
                if ("团期详情".equals(type2)) {
                    if (appData.indexOf("kaituan") != -1) {
                        mFragment.start(PeriodAllGoodsFragment.newInstance(m.replaceAll("").trim(), 1));
                    } else {
                        mFragment.start(PeriodAllGoodsFragment.newInstance(m.replaceAll("").trim(), 0));
                    }
                } else if ("团期列表".equals(type2)) {
                    if (appData.indexOf("list-shouye") != -1) {
                        if (StringUtil.isEmpty(m.replaceAll("").trim())) {
                            mFragment.start(new GroupFragment());
                        } else {
                            GroupFragment groupFragment = new GroupFragment();
                            groupFragment.setCateId(m.replaceAll("").trim());
                            mFragment.start(groupFragment);
                        }
                    } else {
                        GroupFragment groupFragment = new GroupFragment();
                        groupFragment.onYuGao();
                        mFragment.start(groupFragment);
                    }
                }
            } else if (type.contains("站内页")) {
                String appData = (String) jsonObject.get("appData");
                //秒杀页
                if (appData.contains("seckill.html")) {
                    mFragment.start(new SeckillFragment());
                }
                //联盛团
                if (appData.contains("my-group.html")) {
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                        mFragment.start(new GroupFragment());
                    });
                }
                //领券中心
                if (appData.contains("coupons-list.html")) {
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                        mFragment.start(new GetCouponFragment());
                    });
                }
                //会员码
                if (appData.contains("membershipCode.html")) {
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                        //mFragment.start(new MemberCodeFragment());
                        ToMemberCodeUtil toMemberCodeUtil = new ToMemberCodeUtil(mFragment);
                        toMemberCodeUtil.needRealNameAuth();
                    });
                }
                //平台分类
                if (appData.contains("category.html")) {
                    mFragment.popTo(MainFragment.class, false);
                    EventBus.getDefault().post(new TabBarEvent()
                            .setPageType(TabBarEvent.PAGE_HOME)
                            .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                            .setIndex(MainFragment.TAB_INDEX_DISCOVER));
                }
                //购物车
                if (appData.contains("cart.html")) {
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                        mFragment.popTo(MainFragment.class, false);
                        EventBus.getDefault().post(new TabBarEvent()
                                .setPageType(TabBarEvent.PAGE_HOME)
                                .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                                .setIndex(MainFragment.TAB_INDEX_CART));
                    });
                }
                //个人中心
                if (appData.contains("my/home.html")) {
                    mFragment.popTo(MainFragment.class, false);
                    EventBus.getDefault().post(new TabBarEvent()
                            .setPageType(TabBarEvent.PAGE_HOME)
                            .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                            .setIndex(MainFragment.TAB_INDEX_MINE));
                }
                //商圈分类
                if (appData.contains("community.html")) {
                    mFragment.start(PlatformClassificationContainerFragment.newInstance(true, "3"));
                }
                //精选好货
                if (appData.contains("promotion/index.html")) {
                    String pageId = appData.substring(appData.indexOf("id=") + 3, appData.length());
                    mFragment.start(CmsFormatFragment.newInstance(pageId));
                }
                //团期预告
                if (appData.contains("group/prediction.html")) {
                    mFragment.start(new GroupHomeNewFragment());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String urlSwitch(String url) {
        if (!url.startsWith("http")) {
            url = "https://" + url;
        }
        return url;
    }

    private void checkoutCmbWXPayApplet(String path, String userName) {
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(mFragment.getContext(), appId);

        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = userName; // 填小程序原始id
        req.path = path.contains("?") ? path + "&from=app" : path + "?from=app";                  ////拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
        if (BuildConfig.DEBUG) {
            //体验版
            req.miniprogramType = WXMiniProgramObject.MINIPROGRAM_TYPE_PREVIEW;
        } else {
            //正式版
            req.miniprogramType = WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE;
        }
        /**
         * 如果是华为手机并且Android版本大于10.0以上,需要连续调用两次openWXApp方法,才可唤起小程序,
         * 这是华为Android10手机对微信的bug,或者说微信对华为Android的bug,
         * 我们只能暂时这样处理
         */
        if (isEMUI() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            api.openWXApp();
            api.openWXApp();
        }
        // 可选打开 开发版，体验版和正式版
        api.sendReq(req);
    }

    private void checkoutCmbWXPay(String path) {
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(mFragment.getContext(), appId);

        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = "gh_2bdd4e3d12f4"; // 填小程序原始id
        req.path = path.contains("?") ? path + "&from=app" : path + "?from=app";                  ////拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
        if (BuildConfig.DEBUG) {
            //体验版
            req.miniprogramType = WXMiniProgramObject.MINIPROGRAM_TYPE_PREVIEW;
        } else {
            //正式版
            req.miniprogramType = WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE;
        }
        /**
         * 如果是华为手机并且Android版本大于10.0以上,需要连续调用两次openWXApp方法,才可唤起小程序,
         * 这是华为Android10手机对微信的bug,或者说微信对华为Android的bug,
         * 我们只能暂时这样处理
         */
        if (isEMUI() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            api.openWXApp();
            api.openWXApp();
        }
        // 可选打开 开发版，体验版和正式版
        api.sendReq(req);
    }

    /**
     * 是否是华为手机
     */
    public static boolean isEMUI() {
        String manufacturer = Build.MANUFACTURER;
        if ("HUAWEI".equalsIgnoreCase(manufacturer) || "Xiaomi".equalsIgnoreCase(manufacturer) || "Redmi".equalsIgnoreCase(manufacturer)) {
            return true;
        }
        return false;
    }

    public void getCouponIfLogin(String couponId) {
        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
            getCoupon(couponId);
        });
    }

    public void getCoupon(String couponId) {
        Map<String, Object> options = new HashMap<>();
        options.put("couponThemeId", couponId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .receiveCoupon(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccessful()) {
                        mFragment.showToast("领取成功");
                    } else {
                        mFragment.showToast(result.getMessage());
                    }

                }, throwable -> {
                });
    }
}
