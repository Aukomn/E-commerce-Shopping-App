package cn.walmart.app.utils;

import android.content.Intent;
import android.text.TextUtils;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONArray;
import org.json.JSONObject;

import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.category.CategoryFragment;
import cn.walmart.app.cmsformat.CmsFormatFragment;
import cn.walmart.app.coupon.fragment.GetCouponFragment;
import cn.walmart.app.detail.GoodsDetailActivity;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.group.GroupFragment;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.fragment.LoginBaseActivity;
import cn.walmart.app.login.fragment.LoginFragment;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.cart.fragment.CartContainerFragment;
import cn.walmart.app.platform.goods.fragment.GoodsDetailFragment;
import cn.walmart.app.platform.home.bean.ActivityLinkBean;
import cn.walmart.app.platform.home.fragment.PlatformHomeFragment;
import cn.walmart.app.platform.search.fragment.SearchAllFragment;
import cn.walmart.app.seckill.fragment.SeckillFragment;
import timber.log.Timber;

public class LinkJumpHelper {


    private BaseFragment mFragment;

    public LinkJumpHelper(BaseFragment fragment) {
        mFragment = fragment;
    }

    public void linkJump(String linkData) {
        if (TextUtils.isEmpty(linkData)) {
            return;
        }
        ActivityLinkBean linkParam = new ActivityLinkBean();
        try {
            JSONObject linkJsonObj = new JSONObject(linkData);
            linkParam.setRef(JsonUtil.optString(linkJsonObj, "ref"));
            linkParam.setData(JsonUtil.optString(linkJsonObj, "data"));
            linkParam.setPageType(JsonUtil.optString(linkJsonObj, "pageType"));
            linkParam.setType(JsonUtil.optString(linkJsonObj, "type"));

            if (ActivityLinkBean.LINK_TYPE_H5.equals(linkParam.getType())) {
                String linkUrl = linkParam.getData();
                if (!TextUtils.isEmpty(linkUrl)) {
                    mFragment.start(H5WebFragment.getInstance(urlSwitch(linkUrl)));
                }
            } else if (ActivityLinkBean.LINK_TYPE_COMMONDITY.equals(linkParam.getType())) {
                //商品详情
                if (TextUtils.isEmpty(linkParam.getRef())) {
                    return;
                }
                JSONArray refJarry = linkJsonObj.getJSONArray("ref");
                if (refJarry != null && refJarry.length() > 0) {
                    JSONObject jCommondity = refJarry.getJSONObject(0);
                    if (jCommondity != null && jCommondity.has("mpId")) {
                        String goodsId = jCommondity.getString("mpId");
                        if (!TextUtils.isEmpty(goodsId)) {
//                            mFragment.start(GoodsDetailFragment.newInstance(goodsId));
                            GoodsDetailActivity.startActivity(mFragment.getContext(), goodsId);
                        }
                    }
                }
            } else if (ActivityLinkBean.LINK_TYPE_SEARCH.equals(linkParam.getType())) {
                String keyword = linkParam.getData();
                if (TextUtils.isEmpty(keyword)) {
                    Timber.e("搜索关键字为空");
                    return;
                }
                mFragment.start(SearchAllFragment.newInstance(keyword));
            } else if (ActivityLinkBean.LINK_TYPE_ONSITE.equals(linkParam.getType())) {
                String pageName = linkParam.getData();
                if (TextUtils.isEmpty(pageName)) {
                    return;
                }
                switch (pageName) {
                    case ActivityLinkBean.PAGE_TYPE_HOME:
                        //首页
                        break;
                    case ActivityLinkBean.PAGE_TYPE_MINE:
                        //个人中心
                        mFragment.popTo(MainFragment.class, false);
                        EventBus.getDefault().post(new TabBarEvent()
                                .setPageType(TabBarEvent.PAGE_HOME)
                                .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                                .setIndex(MainFragment.TAB_INDEX_MINE));
                        break;
                    case ActivityLinkBean.PAGE_TYPE_CART:
                        //购物车
                        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                            mFragment.start(CartContainerFragment.newInstance());
                        });
                        break;
                    case ActivityLinkBean.PAGE_TYPE_CATEGORY:
                        //分类
                        mFragment.start(CategoryFragment.newInstance(true));
                        break;
                    case ActivityLinkBean.PAGE_TYPE_NOTIFY:
                        //消息
                        break;
                    case ActivityLinkBean.PAGE_TYPE_LOGIN:
                        //登录
                        Intent intent = LoginBaseActivity.getIntentWithFragment(mFragment.getContext(), LoginFragment.class);
                        mFragment.getContext().startActivity(intent);
                        break;
//                    case ActivityLinkBean.PAGE_TYPE_COUPON:
//                        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
//                            mFragment.start(new GetCouponFragment());
//                        });
//                        break;
                    default:
                        break;
                }
            } else if (ActivityLinkBean.LINK_TYPE_CATEGORY.equals(linkParam.getType())) {
                //跳转分类页面
                mFragment.start(CategoryFragment.newInstance(true));
            } else if (ActivityLinkBean.LINK_TYPE_CMSPAGE.equals(linkParam.getType())) {
                JSONArray refJarry = linkJsonObj.getJSONArray("ref");
                if (refJarry != null && refJarry.length() > 0) {
                    JSONObject refobj = refJarry.getJSONObject(0);
                    if (refobj != null && refobj.has("pageRefList")) {
                        JSONArray jPageRefList = refobj.getJSONArray ("pageRefList");
                        if (jPageRefList != null && jPageRefList.length() > 0) {
                            JSONObject pageRef = jPageRefList.getJSONObject(0);
                            if(pageRef!=null&&pageRef.has("pageId")){
                                String pageId =pageRef.getString("pageId");
                                if (!TextUtils.isEmpty(pageId)) {
                                    mFragment.start(CmsFormatFragment.newInstance(pageId, false));
                                }
                            }

                        }

                    }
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
}
