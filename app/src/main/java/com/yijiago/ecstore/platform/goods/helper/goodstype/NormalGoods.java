package com.yijiago.ecstore.platform.goods.helper.goodstype;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.widget.LinearLayout;

import com.blankj.utilcode.util.ObjectUtils;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.o2ohome.goods.bean.MerchantProductBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.platform.goods.bean.GoodsBannerBean;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.ServiceBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.platform.goods.helper.GoodsType;
import com.yijiago.ecstore.platform.goods.view.GoodDeliveryView;
import com.yijiago.ecstore.platform.goods.view.GoodsBannerView;
import com.yijiago.ecstore.platform.goods.view.GoodsCommentContainerView;
import com.yijiago.ecstore.platform.goods.view.GoodsCommentView;
import com.yijiago.ecstore.platform.goods.view.GoodsCouponView;
import com.yijiago.ecstore.platform.goods.view.GoodsDetailView;
import com.yijiago.ecstore.platform.goods.view.GoodsGuiGeView;
import com.yijiago.ecstore.platform.goods.view.GoodsIndicateView;
import com.yijiago.ecstore.platform.goods.view.GoodsMultipleView;
import com.yijiago.ecstore.platform.goods.view.GoodsServiceView;
import com.yijiago.ecstore.platform.goods.view.GoodsShopView;
import com.yijiago.ecstore.platform.goods.view.IGoodItemView;
import com.yijiago.ecstore.platform.goods.view.OnPayViewClickListener;
import com.yijiago.ecstore.platform.goods.view.TitleNormalView;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.yokeyword.fragmentation.SupportFragment;

/**
 * 普通商品
 */
public class NormalGoods extends GoodsType {
    private boolean isCouponGoods;
    private GoodsBannerView banner;

    public NormalGoods(LinearLayout container, Context context, SupportFragment fragment, OnPayViewClickListener listener, GoodsDetailCallback callback, boolean isCouponGoods) {
        super(container, context, fragment, listener, callback);
        this.isCouponGoods = isCouponGoods;
        cartView.setType(GoodsDetailFragment.NORMAL_TYPE, isCouponGoods, -1);
    }

    /**
     * 普通商品View初始化
     */
    @Override
    public void initHeaderList() {
        super.initHeaderList();
        banner = new GoodsBannerView(context, fragment, callback);
        IGoodItemView title = new TitleNormalView(context);
        IGoodItemView deliver = new GoodDeliveryView(context);
        IGoodItemView comment = new GoodsCommentView(context, fragment);
//        GoodsMultipleView multipleView = new GoodsMultipleView(context,fragment,callback,GoodsDetailFragment.NORMAL_TYPE);
//        IGoodItemView guige = new GoodsGuiGeView(context, fragment, callback);
//        IGoodItemView action = new GoodsCouponView(context, fragment, callback,GoodsDetailFragment.NORMAL_TYPE);
//        IGoodItemView service = new GoodsServiceView(context, fragment, callback);
//        IGoodItemView shop = new GoodsShopView(context, fragment, callback, false);
//        IGoodItemView comment = new GoodsCommentContainerView(context, fragment, callback);
//        IGoodItemView indicate = new GoodsIndicateView(context, fragment, callback);
        IGoodItemView desc = new GoodsDetailView(context, fragment, callback);
        views.add(banner);
        views.add(title);
        views.add(deliver);
        views.add(comment);
//        views.add(multipleView);
//        views.add(guige);
//        views.add(action);
//        views.add(service);
//        views.add(shop);
//        views.add(comment);
//        views.add(indicate);
        views.add(desc);

        container.addView(banner);
        container.addView(title);
        container.addView(deliver);
        container.addView(comment);
//        container.addView(multipleView);
//        container.addView(guige);
//        container.addView(action);
//        container.addView(service);
//        container.addView(shop);
//        container.addView(comment);
//        container.addView(indicate);
        container.addView(desc);
    }

    @Override
    public int getGoodsPosition() {
        return 1;
    }

    /**
     * GoodsDetailView在父View中的位置
     */
    @Override
    public int getGoodsDetailPosition() {
        return 4;
    }

    /**
     * GoodsCommentContainerView在父View中的位置
     */
    @Override
    public int getGoodsCommentPosition() {
        return 3;
    }

    /**
     * 商铺状态、配送信息等
     *
     * @param data
     */
    @Override
    public void setBottonData(ShopDetailBean.DataBean data) {
        super.setBottonData(data);
//        cartView.setStoreState("1".equals(data.getStoreStatus()));
//        GoodsDetailBean bean = views.get(2).getData();
//        List<String> s = new ArrayList<>();
//        if (data.getDistributionInfoArray() != null) {
//            for (ShopDetailBean.DataBean.DistributionInfoArrayBean arrayBean : data.getDistributionInfoArray()) {
//                s.add(arrayBean.getDistributionName());
//            }
//        }
//        bean.distributionInfo = TextUtils.join("、", s);
//        bean.isCouponGoods = isCouponGoods;
//        views.get(2).setData(bean);
    }

    @Override
    public void setShipTo(String address) {
        super.setShipTo(address);
//        GoodsDetailBean bean = views.get(2).getData();
//        bean.shipToAddress = address;
//        views.get(2).setData(bean);
    }

    /**
     * 商品基本信息
     */
    @Override
    public void setGoodsName(MerchantProductBean result) {
        super.setGoodsName(result);
        GoodsDetailBean bean0 = views.get(0).getData();
        if (!ObjectUtils.isEmpty(result.merchantProdMediaList)) {
            for (MerchantProductBean.MerchantProdMediaListDTO item : result.merchantProdMediaList) {
                GoodsBannerBean bannerBean = new GoodsBannerBean();
                bannerBean.id = item.itemId;
                bannerBean.pictureUrl = item.pictureUrl;
                bannerBean.type = item.type;
                bannerBean.sortValue = item.sortValue;
                bannerBean.videoUrl = item.videoUrl;
                bannerBean.merchantProductId = item.merchantProdId;
                bannerBean.isMainPicture = item.isMainPicture;
                bannerBean.clientType = item.clientType;
                bannerBean.isVideo = !TextUtils.isEmpty(item.videoUrl);
                bean0.bannerBeans.add(bannerBean);
            }
            views.get(0).setData(bean0);
        }


        GoodsDetailBean bean1 = views.get(1).getData();
        bean1.branchName = result.productInfoVO.chineseName;
        bean1.price = result.productVO.price;
        //        bean.goodsDesc = result.productInfoVO.
        bean1.originPrice = result.productVO.marketPrice;
        views.get(1).setData(bean1);

        GoodsDetailBean bean2 = views.get(2).getData();
        bean2.safeguard = result.productInfoVO.getReturnPolicy();
        bean2.warm = result.productInfoVO.extField1;
        views.get(2).setData(bean2);

        GoodsDetailBean bean4 = views.get(4).getData();
        bean4.goodsDetails = result.describeList;
        views.get(4).setData(bean4);


    }

    /**
     * 优惠券
     *
     * @param coupon
     */
    @Override
    public void setCoupon(List<CouponBean> coupon) {
//        GoodsDetailBean bean = views.get(2).getData();
//        bean.coupons = coupon;
//        views.get(2).setData(bean);
//        GoodsDetailBean bean1 = views.get(1).getData();
//        bean1.coupons = coupon;
//        views.get(1).setData(bean1);
    }

    /**
     * 促销信息
     *
     * @param result
     */
    @Override
    public void setAction(List<PromotionBean> result) {
        super.setAction(result);
//        GoodsDetailBean bean = views.get(2).getData();
//        bean.promotionIcons = result;
//
//        GoodsDetailBean serv = views.get(2).getData();
//        serv.promotionIcons = result;
//        views.get(2).setData(bean);
//        views.get(2).setData(serv);
    }

    /**
     * 商铺信息
     *
     * @param itemList
     */
    @Override
    public void setShopInfo(List<ShopBean> itemList) {
        super.setShopInfo(itemList);
//        GoodsDetailBean bean = views.get(3).getData();
//        if (itemList != null && itemList.size() > 0) {
//            bean.isGone = false;
//            ShopBean shopBean = itemList.get(0);
//            if (shopBean != null) {
//                bean.shopBean = shopBean;
//                bean.shopBean.setAddress("");
//            } else {
//                bean.isGone = true;
//            }
//        } else {
//            bean.isGone = true;
//        }
//        views.get(3).setData(bean);
    }

    /**
     * h5
     *
     * @param result
     * @param extField3
     */
    @Override
    public void setGoodsInfo(String result, String extField3) {
        super.setGoodsInfo(result, extField3);
//        GoodsDetailBean bean = views.get(6).getData();
//        bean.content = result;
//        bean.serviceContent = extField3;
//        views.get(6).setData(bean);
    }

    /**
     * 规格信息
     *
     * @param guiGeMap
     * @param currGuiGe
     */
    @Override
    public void setGuiGeInfo(Map<String, String> guiGeMap, String currGuiGe) {
        super.setGuiGeInfo(guiGeMap, currGuiGe);
//        GoodsDetailBean bean = views.get(2).getData();
//        bean.hasGuiGe = !guiGeMap.isEmpty();
//        bean.currGuiGe = currGuiGe;
//        views.get(2).setData(bean);
    }

    /**
     * 服务信息
     *
     * @param result
     */
    @Override
    public void setGoodsService(List<ServiceBean> result) {
        super.setGoodsService(result);
        /*GoodsDetailBean bean = views.get(2).getData();
        bean.serviceBeans = result;
        views.get(2).setData(bean);*/
//        GoodsDetailBean bean1 = views.get(1).getData();
//        bean1.serviceBeans = result;
//        views.get(1).setData(bean1);
    }

    /**
     * 规格信息
     *
     * @param result
     */
    @Override
    public void setPackInfo(List<GuiGeBean> result) {
        super.setPackInfo(result);
//        GoodsDetailBean bean = views.get(2).getData();
//        bean.result = result;
//        views.get(2).setData(bean);
    }

    /**
     * 评论
     */
    @Override
    public void setComment(List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> result, int total) {
        GoodsDetailBean bean = views.get(3).getData();
        bean.commentList = result;
        bean.totalCommentSize = total;
        views.get(3).setData(bean);
    }

    @Override
    public void setCloseVideo() {
        if (banner != null) {
            banner.needCloseVideo();
        }
    }
}
