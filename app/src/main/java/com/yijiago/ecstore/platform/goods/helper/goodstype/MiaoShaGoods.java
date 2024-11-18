package com.yijiago.ecstore.platform.goods.helper.goodstype;

import android.content.Context;
import android.text.TextUtils;
import android.widget.LinearLayout;

import com.yijiago.ecstore.o2ohome.goods.bean.MerchantProductBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.ServiceBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.platform.goods.helper.GoodsType;
import com.yijiago.ecstore.platform.goods.view.GoodsBannerView;
import com.yijiago.ecstore.platform.goods.view.GoodsCommentContainerView;
import com.yijiago.ecstore.platform.goods.view.GoodsCouponView;
import com.yijiago.ecstore.platform.goods.view.GoodsDetailView;
import com.yijiago.ecstore.platform.goods.view.GoodsIndicateView;
import com.yijiago.ecstore.platform.goods.view.GoodsServiceView;
import com.yijiago.ecstore.platform.goods.view.GoodsShopView;
import com.yijiago.ecstore.platform.goods.view.IGoodItemView;
import com.yijiago.ecstore.platform.goods.view.OnPayViewClickListener;
import com.yijiago.ecstore.platform.goods.view.TitleMiaoShaView;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;

import java.util.ArrayList;
import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

/**
 * 废弃
 */
public class MiaoShaGoods extends GoodsType {

    public MiaoShaGoods(LinearLayout container, Context context, SupportFragment fragment, OnPayViewClickListener listener, GoodsDetailCallback callback) {
        super(container, context, fragment, listener, callback);
        cartView.setType(GoodsDetailFragment.TIME_TYPE, false, -1);
    }

    @Override
    public void initHeaderList() {
        super.initHeaderList();
        IGoodItemView banner = new GoodsBannerView(context,fragment,callback);
        IGoodItemView title = new TitleMiaoShaView(context,fragment,callback);
        IGoodItemView action = new GoodsCouponView(context,fragment,callback,GoodsDetailFragment.TIME_TYPE);
        IGoodItemView service = new GoodsServiceView(context,fragment,callback);
        IGoodItemView shop = new GoodsShopView(context,fragment,callback,false);
        IGoodItemView comment = new GoodsCommentContainerView(context,fragment,callback);
        IGoodItemView indicate = new GoodsIndicateView(context,fragment,callback);
        IGoodItemView desc = new GoodsDetailView(context,fragment,callback);
        views.add(banner);
        views.add(title);
        views.add(action);
        views.add(service);
        views.add(shop);
        views.add(comment);
        views.add(indicate);
        views.add(desc);
        container.addView(banner);
        container.addView(title);
        container.addView(action);
        container.addView(service);
        container.addView(shop);
        container.addView(comment);
        container.addView(indicate);
        container.addView(desc);
//        adapter.setNewData(list);
    }

    @Override
    public int getGoodsDetailPosition() {
        return 7;
    }

    @Override
    public int getGoodsCommentPosition() {
        return 5;
    }

    @Override
    public void setBottonData(ShopDetailBean.DataBean data) {
        super.setBottonData(data);
        GoodsDetailBean bean = views.get(3).getData();
        List<String> s = new ArrayList<>();
        if (data.getDistributionInfoArray() != null) {
            for (ShopDetailBean.DataBean.DistributionInfoArrayBean arrayBean : data.getDistributionInfoArray()) {
                s.add(arrayBean.getDistributionName());
            }
        }
        bean.distributionInfo = TextUtils.join("、",s);
        views.get(3).setData(bean);
    }
    @Override
    public void setGoodsName(MerchantProductBean result) {
        super.setGoodsName(result);
    }

    @Override
    public void setAction(List<PromotionBean> result) {
        super.setAction(result);
        GoodsDetailBean bean = views.get(2).getData();
        bean.promotionIcons = result;

        GoodsDetailBean serv = views.get(3).getData();
        serv.promotionIcons = result;
        views.get(2).setData(bean);
        views.get(3).setData(serv);
    }

    @Override
    public void setShopInfo(List<ShopBean> itemList) {
        super.setShopInfo(itemList);
        GoodsDetailBean bean = views.get(4).getData();
        if (itemList != null && itemList.size() > 0) {
            bean.isGone = false;
            ShopBean shopBean = itemList.get(0);
            if (shopBean != null) {
                bean.shopBean = shopBean;
            } else {
                bean.isGone = true;
            }
        } else {
            bean.isGone = true;
        }
        views.get(4).setData(bean);
    }

    @Override
    public void setGoodsInfo(String result, String extField3) {
        super.setGoodsInfo(result, extField3);
        GoodsDetailBean bean = views.get(7).getData();
        bean.content = result;
        bean.serviceContent = extField3;
        views.get(7).setData(bean);
    }

    @Override
    public void setGoodsService(List<ServiceBean> result) {
        super.setGoodsService(result);
        GoodsDetailBean bean = views.get(3).getData();
        bean.serviceBeans = result;
        views.get(3).setData(bean);
    }

    @Override
    public void setPackInfo(List<GuiGeBean> result) {
        super.setPackInfo(result);
    }


    @Override
    public void setComment(List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> result, int total) {
        GoodsDetailBean bean = views.get(5).getData();
        bean.commentList = result;
        bean.totalCommentSize = total;
        views.get(5).setData(bean);
    }
}
