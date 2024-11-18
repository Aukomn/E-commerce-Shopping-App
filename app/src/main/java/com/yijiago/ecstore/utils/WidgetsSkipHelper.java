package com.yijiago.ecstore.utils;

import android.content.Intent;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;

import com.sobot.chat.activity.WebViewActivity;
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
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.group.fragment.GroupHomeNewFragment;
import com.yijiago.ecstore.group.fragment.PeriodAllGoodsFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopAllCateFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailChildShopFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsSearchFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.NewHomeShopAllCateFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.YunShopDetailsSearchFragment;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.cate.fragment.PlatformClassificationContainerFragment;
import com.yijiago.ecstore.platform.cate.fragment.PlatformClassificationFragment;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.home.bean.CmsCouponBean;
import com.yijiago.ecstore.platform.home.bean.Link;
import com.yijiago.ecstore.platform.membercode.fragment.MemberCodeFragment;
import com.yijiago.ecstore.platform.search.fragment.NewPlatformSearchResultFragment;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchResultFragment;
import com.yijiago.ecstore.platform.search.fragment.SearchClassificationFragment;
import com.yijiago.ecstore.platform.search.fragment.all.SearchAllGoodsResultFragment;
import com.yijiago.ecstore.platform.search.fragment.all.SearchAllHomeResultFragment;
import com.yijiago.ecstore.platform.search.fragment.classify.GlobalSearchFragment;
import com.yijiago.ecstore.platform.search.fragment.classify.ServiceSearchFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.OpenSuperVipFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.VipInterestsFragment;
import com.yijiago.ecstore.popup.RandomCouponPopup;
import com.yijiago.ecstore.popup.VipInterestsCodePopup;
import com.yijiago.ecstore.seckill.fragment.SeckillFragment;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_CHOICE;
import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_GLOBAL;
import static com.yijiago.ecstore.platform.home.bean.ReleasePageBean.TYPE_MALL;

//首页挂件跳转工具
public class WidgetsSkipHelper {

    private BaseFragment mFragment;

    public WidgetsSkipHelper(BaseFragment fragment) {
        mFragment = fragment;
    }

    public void skipFragment(Link link) {
        if (link == null) {
            //mFragment.showToast("跳转信息有误");
            return;
        }

        String type = link.getType();
        String type2 = "";

        if (StringUtil.isEmpty(type) || !type.contains("|")) {
            //mFragment.showToast("跳转信息有误");
            return;
        }
        String[] typeArr = type.split("[|]");
        if (typeArr.length == 2) {
            type = typeArr[0];
            type2 = typeArr[1];
        }

        /**
         * 类目开头
         * 单独判断一下类目，类目的appData在link对象里面的O2O，BBC，B2B里面找
         */
        //类目
        if (type.contains("类目")) {
            Link.O2OLink o2OLink = link.getO2O();
            if (o2OLink != null && o2OLink.getAppData() != null && !o2OLink.getAppData().isEmpty()) {
                String appData = o2OLink.getAppData();
                String categoryId = appData.substring(appData.indexOf("=") + 1, appData.indexOf("&"));
                //String categoryName = appData.substring(appData.lastIndexOf("=") + 1, appData.length());
                if (mFragment instanceof HomeShopDetailsFragment) {
                    String shopId = ((HomeShopDetailsFragment) mFragment).getShopId();
                    //切换tab
                    ((HomeShopDetailsFragment) mFragment).intoAllCate(categoryId);
                    //mFragment.start(HomeShopDetailsSearchFragment.newInstance(shopId,categoryId));
                    return;
                }
                if (mFragment instanceof ArrivalShopCmsFragment) {
                    String shopId = ((ArrivalShopCmsFragment) mFragment).getShopId();
                    //进入全部分类页
                    if (appData.contains("parentId")) {
                        String parentId = appData.substring(appData.indexOf("parentId=") + 9, appData.lastIndexOf("&"));
                        if (appData.contains("level=2")) {
                            mFragment.start(NewHomeShopAllCateFragment.getInstance(shopId, categoryId));
                        } else if (appData.contains("level=3")) {
                            mFragment.start(NewHomeShopAllCateFragment.getInstance(shopId, parentId, categoryId));
                        }
                    } else {
                        mFragment.start(NewHomeShopAllCateFragment.getInstance(shopId, categoryId));
                    }
                    //mFragment.start(HomeShopDetailsSearchFragment.newInstance(shopId,categoryId));
                    return;
                }
                mFragment.start(SearchAllHomeResultFragment.newInstance(categoryId, "", true));
                return;
            }

            Link.B2BLink b2BLink = link.getB2B();
            if (b2BLink != null && b2BLink.getAppData() != null && !b2BLink.getAppData().isEmpty()) {
                String appData = b2BLink.getAppData();
                String categoryId = appData.substring(appData.indexOf("=") + 1, appData.indexOf("&"));
                //String categoryName = appData.substring(appData.lastIndexOf("=") + 1, appData.length());
                if (mFragment instanceof HomeShopDetailsFragment) {
                    String shopId = ((HomeShopDetailsFragment) mFragment).getShopId();
                    mFragment.start(HomeShopDetailsSearchFragment.newInstance(shopId, categoryId));
                    return;
                }
                if (mFragment instanceof ArrivalShopCmsFragment) {
                    String shopId = ((ArrivalShopCmsFragment) mFragment).getShopId();
                    mFragment.start(HomeShopDetailsSearchFragment.newInstance(shopId, categoryId));
                    return;
                }

                //mFragment.start(PlatformSearchResultFragment.newInstance(categoryId, ""));
                mFragment.start(SearchAllGoodsResultFragment.newInstance(2, categoryId, true));
                return;
            }

            Link.BBCLink bbcLink = link.getBBC();
            if (bbcLink != null && bbcLink.getAppData() != null && !bbcLink.getAppData().isEmpty()) {
                String appData = bbcLink.getAppData();
                String categoryId = appData.substring(appData.indexOf("=") + 1, appData.indexOf("&"));
                //String categoryName = appData.substring(appData.lastIndexOf("=") + 1, appData.length());
                /*if(mFragment != null && mFragment instanceof CmsFormatFragment){
                    mFragment = (BaseFragment) mFragment.getPreFragment();
                }*/

                if (mFragment instanceof HomeShopDetailsFragment) {
                    String shopId = ((HomeShopDetailsFragment) mFragment).getShopId();
                    mFragment.start(HomeShopDetailsSearchFragment.newInstance(shopId, categoryId));
                    return;
                }
                if (mFragment instanceof ArrivalShopCmsFragment) {
                    String shopId = ((ArrivalShopCmsFragment) mFragment).getShopId();
                    if(link.getShowChoice()){
                        mFragment.start(SearchAllGoodsResultFragment.newInstance(1, categoryId, true));
                    }else if(link.getShowYun()){
                        //进入全部分类页
                        if (appData.contains("parentId")) {
                            String parentId = appData.substring(appData.indexOf("parentId=") + 9, appData.lastIndexOf("&"));
                            if (appData.contains("level=2")) {
                                mFragment.start(NewHomeShopAllCateFragment.getInstance(shopId, categoryId).setIsNewUi(true).setHasTop(true));
                            } else if (appData.contains("level=3")) {
                                mFragment.start(NewHomeShopAllCateFragment.getInstance(shopId, parentId, categoryId).setIsNewUi(true).setHasTop(true));
                            }
                        } else {
                            mFragment.start(NewHomeShopAllCateFragment.getInstance(shopId, categoryId).setIsNewUi(true).setHasTop(true));
                        }
                    }else {
                        mFragment.start(HomeShopDetailsSearchFragment.newInstance(shopId, categoryId));
                    }
                    return;
                }

                if (mFragment instanceof GlobalShopFragment) {
                    int operateType = ((GlobalShopFragment) mFragment).getOperateType();
                    String storeId = ((GlobalShopFragment) mFragment).getShopId();

                    if(link.getShowYun()){
                        //进入全部分类页
                        if (appData.contains("parentId")) {
                            String parentId = appData.substring(appData.indexOf("parentId=") + 9, appData.lastIndexOf("&"));
                            if (appData.contains("level=2")) {
                                mFragment.start(NewHomeShopAllCateFragment.getInstance(storeId, categoryId).setIsNewUi(true).setHasTop(true));
                            } else if (appData.contains("level=3")) {
                                mFragment.start(NewHomeShopAllCateFragment.getInstance(storeId, parentId, categoryId).setIsNewUi(true).setHasTop(true));
                            }
                        } else {
                            mFragment.start(NewHomeShopAllCateFragment.getInstance(storeId, categoryId).setIsNewUi(true).setHasTop(true));
                        }
                        return;
                    }

                    mFragment.start(SearchAllGoodsResultFragment.newInstance(operateType, categoryId, true, storeId));
                    return;
                }

                if (mFragment instanceof CmsFormatFragment) {
                    int pageType = ((CmsFormatFragment) mFragment).getPageType();
                    boolean isTuan = ((CmsFormatFragment) mFragment).getIsTuan();
                    if (pageType == TYPE_GLOBAL) {
                        mFragment.start(SearchAllGoodsResultFragment.newInstance(2, categoryId, true));
                    } else if (pageType == TYPE_CHOICE) {
                        mFragment.start(SearchAllGoodsResultFragment.newInstance(1, categoryId, isTuan, true));
                    } else if (pageType == TYPE_MALL) {
                        mFragment.start(SearchAllGoodsResultFragment.newInstance(3, categoryId, true));
                    }
                } else {
                    //mFragment.start(PlatformSearchResultFragment.newInstance(categoryId, ""));
                    mFragment.start(SearchAllGoodsResultFragment.newInstance(2, categoryId, true));
                }
                return;
            }

        }
        /**
         * 类目结尾
         */

        //非类目的，appData在link对象里面找
        String appData = link.getAppData();
        if (StringUtil.isEmpty(appData)) {
            //mFragment.showToast("跳转信息有误");
            return;
        }
        //站内
        if (type.contains("站内页")) {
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
        //挂件首页
        if (type.contains("页面")) {
            if (appData.length() <= 3) {
                Timber.e("连接为空");
                return;
            }
            String pageId = appData.substring(appData.indexOf("id=") + 3, appData.length());

            mFragment.start(CmsFormatFragment.newInstance(pageId, link.getShowYun()));

        }

        //商品
        if (type.contains("商品")) {
            if (appData.length() <= 7) {
                Timber.e("连接为空");
                return;
            }
            String goodsId = appData.substring(appData.indexOf("itemId=") + 7, appData.length());
            mFragment.start(GoodsDetailFragment.newInstance(goodsId));

        }

        //搜索
        if (type.contains("搜索页")) {
            if (appData.length() <= 8) {
                Timber.e("连接为空");
                return;
            }
            String keyword = appData.substring(appData.indexOf("keyword=") + 8, appData.length());
            if (mFragment instanceof HomeShopDetailsFragment) {
                String shopId = ((HomeShopDetailsFragment) mFragment).getShopId();
                if ("全部".equals(keyword)) {
                    //切换tab
                    ((HomeShopDetailsFragment) mFragment).intoAllCate("");
                    //mFragment.start(NewHomeShopAllCateFragment.getInstance(shopId));
                    return;
                }
                mFragment.start(HomeShopDetailsSearchFragment.newInstance(shopId, keyword, 0));
                return;
            }
            if (mFragment instanceof ArrivalShopCmsFragment) {
                String shopId = ((ArrivalShopCmsFragment) mFragment).getShopId();
                if ("全部".equals(keyword)) {
                    if(link.getShowYun()){
                        mFragment.start(NewHomeShopAllCateFragment.getInstance(shopId).setIsNewUi(true).setHasTop(true));
                    }else {
                        mFragment.start(NewHomeShopAllCateFragment.getInstance(shopId));
                    }
                    return;
                }
                if(link.getShowChoice()){
                    mFragment.start(SearchAllGoodsResultFragment.newInstance(1, keyword, "10"));
                }else if(link.getShowYun()){
                    mFragment.start(YunShopDetailsSearchFragment.newInstance(shopId, keyword, 0, true));
                }else {
                    mFragment.start(HomeShopDetailsSearchFragment.newInstance(shopId, keyword, 0));
                }
                return;
            }
            ISupportFragment preFragment = mFragment.getPreFragment();

            if(preFragment != null && preFragment instanceof CmsFormatFragment){
                preFragment = ((BaseFragment) preFragment).getPreFragment();
            }

            //挂件在店铺营销页时
            if (preFragment instanceof HomeShopDetailsFragment) {
                String shopId = ((HomeShopDetailsFragment) preFragment).getShopId();
                mFragment.start(HomeShopDetailsSearchFragment.newInstance(shopId, keyword, 0));
                return;
            }
            //挂件在进店营销页时
            if (preFragment instanceof ArrivalShopCmsFragment) {
                String shopId = ((ArrivalShopCmsFragment) preFragment).getShopId();
                if(link.getShowChoice()){
                    mFragment.start(SearchAllGoodsResultFragment.newInstance(1, keyword, "10"));
                }else if (link.getShowYun()){
                    mFragment.start(YunShopDetailsSearchFragment.newInstance(shopId, keyword, 0, true));
                }else {
                    mFragment.start(HomeShopDetailsSearchFragment.newInstance(shopId, keyword, 0));
                }
                return;
            }
            //挂件在全球购时
            if (preFragment instanceof GlobalShopFragment) {
                String shopId = ((GlobalShopFragment) preFragment).getShopId();
                mFragment.start(GlobalSearchFragment.newInstance(keyword,shopId));
                return;
            }
            //挂件在全球购时
            if (mFragment instanceof GlobalShopFragment) {
                String shopId = ((GlobalShopFragment) mFragment).getShopId();
                if(link.getShowYun()){
                    mFragment.start(YunShopDetailsSearchFragment.newInstance(shopId, keyword, 0, true));
                    return;
                }
                mFragment.start(GlobalSearchFragment.newInstance(keyword,shopId));
                return;
            }
            //mFragment.start(PlatformSearchResultFragment.newInstance(keyword));
            if (mFragment instanceof CmsFormatFragment) {
                int pageType = ((CmsFormatFragment) mFragment).getPageType();
                if (pageType == TYPE_GLOBAL) {
                    mFragment.start(SearchAllGoodsResultFragment.newInstance(2, keyword, "10"));
                    return;
                } else if (pageType == TYPE_CHOICE) {
                    mFragment.start(SearchAllGoodsResultFragment.newInstance(1, keyword, "10"));
                    return;
                } else if (pageType == TYPE_MALL) {
                    mFragment.start(SearchAllGoodsResultFragment.newInstance(3, keyword, "10"));
                    return;
                }
            }
            mFragment.start(NewPlatformSearchResultFragment.newInstance(keyword));

        }

        //自定义
        if (type.contains("自定义")) {
            /*Intent intent = new Intent(mFragment.getContext(), WebViewActivity.class);
            intent.putExtra("url", urlSwitch(appData));
            mFragment.startActivity(intent);*/
            //跳转小程序
            if (appData.startsWith("xcx:")) {

                if(!AppUtil.isWxAppInstalledAndSupported(mFragment.getContext())){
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

        }

        //进店
        if (type.contains("进店")) {
            mFragment.start(ArrivalShopCmsFragment.getInstance(Long.parseLong(appData)));
        }

        //优惠券
        if (type.contains("优惠券")) {
            if(link.getCouponType() == 1){
                getRandomCouponIfLogin(appData);
            }else {
                getCouponIfLogin(appData);
            }
        }

        //楼层导航
        if (type.contains("楼层导航")) {
            mFragment.start(FloorNavigationFragment.getInstance(Long.parseLong(appData)));
        }

        //楼层导航
        if (type.contains("联盛团")) {
            String regEx="[^0-9]";
            Pattern p = Pattern.compile(regEx);
            Matcher m = p.matcher(appData);
            if("团期详情".equals(type2)){
                if(appData.indexOf("kaituan") != -1){
                    mFragment.start(PeriodAllGoodsFragment.newInstance( m.replaceAll("").trim(), 1));
                }else {
                    mFragment.start(PeriodAllGoodsFragment.newInstance( m.replaceAll("").trim(), 0));
                }
            } else if("团期列表".equals(type2)){
                if(appData.indexOf("list-shouye") != -1){
                    if(StringUtil.isEmpty(m.replaceAll("").trim())){
                        mFragment.start(new GroupFragment());
                    } else {
                        GroupFragment groupFragment = new GroupFragment();
                        groupFragment.setCateId(m.replaceAll("").trim());
                        mFragment.start(groupFragment);
                    }
                }else {
                    GroupFragment groupFragment = new GroupFragment();
                    groupFragment.onYuGao();
                    mFragment.start(groupFragment);
                }
            }
        }

    }

    public String urlSwitch(String url) {
        if (!url.startsWith("http")) {
            url = "https://" + url;
        }
        return url;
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
     * 会返回小程序AppID
     *
     * @param path
     */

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

    public void getCouponIfLogin(String couponId){
        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
            getCoupon(couponId);
        });
    }

    public void getRandomCouponIfLogin(String couponId){
        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
            getRandomCoupon(couponId);
        });
    }

    public void getRandomCoupon(String couponId) {
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        Map<String, Object> options = new HashMap<>();
        options.put("activityCode", couponId);
        options.put("mobile", mMobile);

        RetrofitClient.getInstance()
                .getNewApiService()
                .receiveRandomCoupon(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result != null && result.getData() != null){
                        String couponData = result.getData();
                        if(couponData.indexOf("[") != -1){
                            List<String> coupons = new ArrayList<>();
                            JSONArray array = new JSONArray(couponData);
                            for (int i = 0; i < array.length(); i++) {
                                coupons.add(array.get(i).toString());
                            }
                            showPopup(coupons);
                        }else {
                            mFragment.showToast(result.getData());
                        }
                    }

                }, throwable -> {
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

    private void showPopup(List<String> coupons) {
        RandomCouponPopup popup = new RandomCouponPopup(mFragment.getContext(), mFragment, coupons);
        popup.showPopupWindow();
    }


}
