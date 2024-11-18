package com.yijiago.ecstore.platform.goods.helper.goodstype;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.widget.LinearLayout;

import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.o2ohome.goods.bean.MerchantProductBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.ServiceBean;
import com.yijiago.ecstore.platform.goods.bean.ServicePlanBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.platform.goods.helper.GoodsType;
import com.yijiago.ecstore.platform.goods.view.GoodDeliveryView;
import com.yijiago.ecstore.platform.goods.view.GoodsBannerView;
import com.yijiago.ecstore.platform.goods.view.GoodsCommentContainerView;
import com.yijiago.ecstore.platform.goods.view.GoodsCouponView;
import com.yijiago.ecstore.platform.goods.view.GoodsDetailView;
import com.yijiago.ecstore.platform.goods.view.GoodsIndicateView;
import com.yijiago.ecstore.platform.goods.view.GoodsServicePlanView;
import com.yijiago.ecstore.platform.goods.view.GoodsShopView;
import com.yijiago.ecstore.platform.goods.view.IGoodItemView;
import com.yijiago.ecstore.platform.goods.view.OnPayViewClickListener;
import com.yijiago.ecstore.platform.goods.view.TitleServerView;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;

import java.util.ArrayList;
import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

/**
 * 服务类商品
 */
public class ServiceGoods extends GoodsType {

    boolean isCouponGoods;

    public ServiceGoods(LinearLayout container, Context context, SupportFragment fragment, OnPayViewClickListener listener, GoodsDetailCallback callback, boolean isCouponGoods) {
        super(container, context, fragment, listener, callback);
        this.isCouponGoods = isCouponGoods;
        cartView.setType(GoodsDetailFragment.SERVER_TYPE, false, -1);
    }

    /**
     * 服务类商品ScrollView中子View初始化
     */
    @Override
    public void initHeaderList() {
        super.initHeaderList();
        IGoodItemView banner = new GoodsBannerView(context,fragment,callback);
        IGoodItemView title = new TitleServerView(context,fragment,callback);
        IGoodItemView action = new GoodsCouponView(context,fragment,callback,GoodsDetailFragment.SERVER_TYPE);
        IGoodItemView deliver = new GoodDeliveryView(context);
//        IGoodItemView shop = new GoodsShopView(context,fragment,callback,true);
//        IGoodItemView indicate = new GoodsIndicateView(context,fragment,callback);
        IGoodItemView comment = new GoodsCommentContainerView(context,fragment,callback);
//        IGoodItemView servicePlan = new GoodsServicePlanView(context,fragment,callback);
        IGoodItemView desc = new GoodsDetailView(context,fragment,callback);

        views.add(banner);
        views.add(title);
//        views.add(action);
        views.add(deliver);
//        views.add(shop);
//        views.add(indicate);
        views.add(comment);
//        views.add(servicePlan);
        views.add(desc);

        container.addView(banner);
        container.addView(title);
//        container.addView(action);
        container.addView(deliver);
//        container.addView(indicate);
        container.addView(comment);
//        container.addView(servicePlan);
//        container.addView(shop);
        container.addView(desc);

    }

    /**
     * GoodsDetailView在父View中的位置
     * @return
     */
    @Override
    public int getGoodsDetailPosition() {
        return 6;
    }

    /**
     * GoodsCommentContainerView在父View中的位置
     * @return
     */
    @Override
    public int getGoodsCommentPosition() {
        return 5;
    }

    /**
     * 商品基本信息
     * @param result
     */
    @Override
    public void setGoodsName(MerchantProductBean result) {
        super.setGoodsName(result);
    }

    /**
     * 废弃
     * @return
     */
    @Override
    public int getIndicatePosition() {
        return 4;
    }

    /**
     * 促销信息
     * @param result
     */
    @Override
    public void setAction(List<PromotionBean> result) {
        super.setAction(result);
        GoodsDetailBean bean = views.get(2).getData();
        bean.promotionIcons = result;
        views.get(2).setData(bean);
    }

    @Override
    public void setShopInfo(List<ShopBean> itemList) {
        super.setShopInfo(itemList);
        GoodsDetailBean bean = views.get(3).getData();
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
        bean.isCouponGoods = isCouponGoods;
        views.get(3).setData(bean);
    }

    /**
     * h5
     * @param result
     * @param extField3
     */
    @Override
    public void setGoodsInfo(String result, String extField3) {
        super.setGoodsInfo(result, extField3);
        GoodsDetailBean bean = views.get(7).getData();
        bean.content = result;
        bean.serviceContent = extField3;
        views.get(7).setData(bean);
    }

    /**
     * 服务套餐
     */
    @Override
    public void setServicePlan(ServicePlanBean.ContentObject contentObject) {
        super.setServicePlan(contentObject);
        GoodsDetailBean bean = views.get(6).getData();
        bean.contentObject = contentObject;
        views.get(6).setData(bean);
    }

    /**
     * 服务信息
     * @param result
     */
    @Override
    public void setGoodsService(List<ServiceBean> result) {
        super.setGoodsService(result);
        GoodsDetailBean bean = views.get(1).getData();
        bean.serviceBeans = result;
        bean.isCouponGoods = isCouponGoods;
        views.get(1).setData(bean);
    }

    /**
     * 规格信息
     * @param result
     */
    @Override
    public void setPackInfo(List<GuiGeBean> result) {
        super.setPackInfo(result);
    }

//    @Override
//    public void setBottonData(ShopDetailBean.DataBean data) {
////        super.setBottonData(data);
//        cartView.setPeiSongData(data);
//    }

    @Override
    public void setBottonData(ShopDetailBean.DataBean data) {
        super.setBottonData(data);
        cartView.setStoreState("1".equals(data.getStoreStatus()));
        GoodsDetailBean bean3 = views.get(3).getData();
        bean3.latitude = data.getLatitude();
        bean3.longitude = data.getLongitude();
        views.get(3).setData(bean3);
    }


    /**
     * 评论
     * @param result
     * @param total
     */
    @Override
    public void setComment(List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> result, int total) {
        GoodsDetailBean bean = views.get(5).getData();
        bean.commentList = result;
        bean.totalCommentSize = total;
        views.get(5).setData(bean);
    }

    @Override
    public void setCoupon(List<CouponBean> coupon) {
        GoodsDetailBean bean1 = views.get(1).getData();
        bean1.coupons = coupon;
        views.get(1).setData(bean1);
    }
}
