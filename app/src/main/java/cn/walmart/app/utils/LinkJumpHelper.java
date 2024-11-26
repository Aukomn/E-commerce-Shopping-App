package cn.walmart.app.utils;

import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.category.CategoryFragment;
import cn.walmart.app.cmsformat.CmsFormatFragment;
import cn.walmart.app.detail.GoodsDetailActivity;
import cn.walmart.app.platform.goods.fragment.GoodsDetailFragment;
import cn.walmart.app.platform.home.bean.ActivityLinkBean;
import cn.walmart.app.platform.search.fragment.SearchAllFragment;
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
                            GoodsDetailActivity.startActivity(mFragment.getContext(), String.valueOf(goodsId));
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
                switch (linkParam.getPageType()) {
                    case ActivityLinkBean.LINK_PAGETYPE_PRIZE:
                        //跳转抽奖页面
                        break;
                    default:
                        break;
                }
            } else if (ActivityLinkBean.LINK_TYPE_CATEGORY.equals(linkParam.getType())) {
                //跳转分类页面
                mFragment.start(CategoryFragment.newInstance(true));

            } else if (ActivityLinkBean.LINK_TYPE_CMSPAGE.equals(linkParam.getType())) {
                mFragment.start(CmsFormatFragment.newInstance("2302070000563067"));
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
