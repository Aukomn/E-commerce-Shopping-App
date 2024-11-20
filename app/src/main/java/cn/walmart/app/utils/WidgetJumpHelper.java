package cn.walmart.app.utils;

import android.text.TextUtils;
import android.util.Log;

import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.cmsformat.CmsFormatFragment;
import cn.walmart.app.coupon.fragment.GetCouponFragment;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.group.GroupFragment;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsSearchFragment;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.cate.fragment.PlatformClassificationContainerFragment;
import cn.walmart.app.platform.goods.fragment.GoodsDetailFragment;
import cn.walmart.app.platform.membercode.fragment.MemberCodeFragment;
import cn.walmart.app.platform.search.fragment.NewPlatformSearchResultFragment;
import cn.walmart.app.platform.search.fragment.PlatformSearchResultFragment;
import cn.walmart.app.platform.usercenter.JiuLongVipFragment;
import cn.walmart.app.seckill.fragment.SeckillFragment;

import org.greenrobot.eventbus.EventBus;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

import timber.log.Timber;

public class WidgetJumpHelper {

    private BaseFragment mFragment;

    public WidgetJumpHelper(BaseFragment fragment) {
        mFragment = fragment;
    }

    public void linkJump(String linkUrl) {
        if (TextUtils.isEmpty(linkUrl)) {
            return;
        }

        try {
            linkUrl = URLDecoder.decode(linkUrl, "utf-8");
            //搜索
            if (linkUrl.contains("/search.html")) {
                if (linkUrl.length() <= 8) {
                    Timber.e("连接为空");
                    return;
                }
                String keyword = linkUrl.substring(linkUrl.indexOf("keyword=") + 8, linkUrl.length());
                if (mFragment instanceof HomeShopDetailsFragment) {
                    String shopId = ((HomeShopDetailsFragment) mFragment).getShopId();
                    mFragment.start(HomeShopDetailsSearchFragment.newInstance(shopId, keyword, 0));
                    return;
                }
                mFragment.start(NewPlatformSearchResultFragment.newInstance(keyword));
            } else if(linkUrl.contains("https:") || linkUrl.contains("http:")){
                //自定义
                //mFragment.start(H5WebFragment.getInstance(urlSwitch(linkUrl)));

                if (linkUrl.contains("isNeedUT=1")) {
                    String finalLinkUrl = linkUrl;
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                        String token = AccountHelper.getInstance().getToken();
                        String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
                        mFragment.start(H5WebFragment.getInstance(urlSwitch(finalLinkUrl) + "&ut=" + token + "&mobile=" + mobile));
                    });
                } else {
                    mFragment.start(H5WebFragment.getInstance(urlSwitch(linkUrl)));
                }


            } else if(linkUrl.contains("detail.html")){
                //商品详情
                if(linkUrl.contains("itemId=")) {
                    String goodsId = linkUrl.substring(linkUrl.indexOf("itemId=") + 7, linkUrl.length());
                    mFragment.start(GoodsDetailFragment.newInstance(goodsId));
                }
            } else {
                //站内页
                //秒杀页
                if (linkUrl.contains("seckill.html")) {
                    mFragment.start(new SeckillFragment());
                }
                //联盛团
                if (linkUrl.contains("my-group.html")) {
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                        mFragment.start(new GroupFragment());
                    });
                }
                //领券中心
                if (linkUrl.contains("coupons-list.html")) {
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                        mFragment.start(new GetCouponFragment());
                    });
                }
                //会员码
                if (linkUrl.contains("membershipCode.html")) {
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                        //mFragment.start(new MemberCodeFragment());
                        ToMemberCodeUtil toMemberCodeUtil = new ToMemberCodeUtil(mFragment);
                        toMemberCodeUtil.needRealNameAuth();
                    });
                }
                //平台分类
                if (linkUrl.contains("category.html")) {
                    mFragment.popTo(MainFragment.class, false);
                    EventBus.getDefault().post(new TabBarEvent()
                            .setPageType(TabBarEvent.PAGE_HOME)
                            .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                            .setIndex(MainFragment.TAB_INDEX_DISCOVER));
                }
                //购物车
                if (linkUrl.contains("cart.html")) {
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                        mFragment.popTo(MainFragment.class, false);
                        EventBus.getDefault().post(new TabBarEvent()
                                .setPageType(TabBarEvent.PAGE_HOME)
                                .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                                .setIndex(MainFragment.TAB_INDEX_CART));
                    });
                }
                //个人中心
                if (linkUrl.contains("my/home.html")) {
                    mFragment.popTo(MainFragment.class, false);
                    EventBus.getDefault().post(new TabBarEvent()
                            .setPageType(TabBarEvent.PAGE_HOME)
                            .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                            .setIndex(MainFragment.TAB_INDEX_MINE));
                }
                //商圈分类
                if (linkUrl.contains("community.html")) {
                    mFragment.start(PlatformClassificationContainerFragment.newInstance(true, "3"));
                }
                //精选好货
                if (linkUrl.contains("promotion/index.html")) {
                    String pageId = linkUrl.substring(linkUrl.indexOf("id=") + 3, linkUrl.length());
                    mFragment.start(CmsFormatFragment.newInstance(pageId));
                }
            }

        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }

    public String urlSwitch(String url) {
        if (!url.startsWith("http")) {
            url = "https://" + url;
        }
        return url;
    }
}
