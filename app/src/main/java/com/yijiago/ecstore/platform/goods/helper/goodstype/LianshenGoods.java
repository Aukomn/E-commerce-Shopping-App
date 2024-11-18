package com.yijiago.ecstore.platform.goods.helper.goodstype;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.widget.LinearLayout;

import com.yijiago.ecstore.o2ohome.goods.bean.MerchantProductBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.order.groupbuy.bean.SearchSelfStationBean;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.ServiceBean;
import com.yijiago.ecstore.platform.goods.bean.ServicePlanBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.platform.goods.helper.GoodsType;
import com.yijiago.ecstore.platform.goods.view.GoodsBannerView;
import com.yijiago.ecstore.platform.goods.view.GoodsCommentContainerView;
import com.yijiago.ecstore.platform.goods.view.GoodsCouponView;
import com.yijiago.ecstore.platform.goods.view.GoodsDetailView;
import com.yijiago.ecstore.platform.goods.view.GoodsGlobalInfoView;
import com.yijiago.ecstore.platform.goods.view.GoodsGuiGeView;
import com.yijiago.ecstore.platform.goods.view.GoodsIndicateView;
import com.yijiago.ecstore.platform.goods.view.GoodsMultipleView;
import com.yijiago.ecstore.platform.goods.view.GoodsServiceView;
import com.yijiago.ecstore.platform.goods.view.GoodsShopView;
import com.yijiago.ecstore.platform.goods.view.IGoodItemView;
import com.yijiago.ecstore.platform.goods.view.OnPayViewClickListener;
import com.yijiago.ecstore.platform.goods.view.TitleLianShenView;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.yokeyword.fragmentation.SupportFragment;

/**
 * 联盛团商品
 */
public class LianshenGoods extends GoodsType {

    private int groupType;
    private GoodsBannerView banner;
    private int operateType;
    boolean isCouponGoods;

    public LianshenGoods(LinearLayout container, Context context, SupportFragment fragment, OnPayViewClickListener listener, GoodsDetailCallback callback, int operateType, boolean isCouponGoods, int currType) {
        super(container, context, fragment, listener, callback);
        this.isCouponGoods = isCouponGoods;
        cartView.setType(GoodsDetailFragment.LIANSHEN_TYPE, false, currType);
        this.operateType = operateType;
    }

    IGoodItemView global;
    /**
     * 联盛团商品ScrollView中子View初始化
     */
    @Override
    public void initHeaderList() {
        Log.e("szfdzf", "LianshenGoods initHeaderList");
        super.initHeaderList();
        banner = new GoodsBannerView(context,fragment,callback);
        IGoodItemView title = new TitleLianShenView(context,fragment,callback);
        GoodsMultipleView multipleView = new GoodsMultipleView(context,fragment,callback,GoodsDetailFragment.LIANSHEN_TYPE);
        /*IGoodItemView guige = new GoodsGuiGeView(context,fragment,callback);
        IGoodItemView action = new GoodsCouponView(context,fragment,callback,GoodsDetailFragment.LIANSHEN_TYPE);
        global = new GoodsGlobalInfoView(context,fragment,callback);
        IGoodItemView service = new GoodsServiceView(context,fragment,callback);*/
        IGoodItemView shop = new GoodsShopView(context,fragment,callback,false);
        IGoodItemView comment = new GoodsCommentContainerView(context,fragment,callback);
        IGoodItemView indicate = new GoodsIndicateView(context,fragment,callback);
        IGoodItemView desc = new GoodsDetailView(context,fragment,callback);
        views.add(banner);
        views.add(title);
        views.add(multipleView);
        /*views.add(guige);
        views.add(action);
        views.add(service);*/
        views.add(shop);
        views.add(comment);
        views.add(indicate);
        views.add(desc);
        //views.add(global);
        container.addView(banner);
        container.addView(title);
        container.addView(multipleView);
        /*container.addView(guige);
        container.addView(action);
        container.addView(service);*/
        container.addView(shop);
        container.addView(comment);
        container.addView(indicate);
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
        return 4;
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
     * 商品信息
     * @param result
     */
    @Override
    public void setGoodsName(MerchantProductBean result) {
        super.setGoodsName(result);
//        GoodsDetailBean bean = adapter.getItem(1);
//        bean.goodsTitle = result.getChineseName();
//        bean.goodsDesc = result.getSubtitle();
//        bean.productOperateType = result.getProductOperateType().getOperateType();
//        adapter.notifyDataSetChanged();
        if(operateType == 2) {
            GoodsDetailBean bean = views.get(2).getData();
            if (result.getMerchantProdOverseasVO() != null) {
                bean.country = result.getMerchantProdOverseasVO().country;
                bean.warehouseName = result.getMerchantProdOverseasVO().warehouseName;
                bean.expiration = result.getMerchantProdOverseasVO().expiration;
                bean.branchName = result.getBrandName();
                bean.operateType = 2;
            }
            views.get(2).setData(bean);
            GoodsDetailBean bean1 = views.get(1).getData();
            bean1.operateType = 2;
            views.get(1).setData(bean1);
        }
        if(operateType == 3) {
            GoodsDetailBean bean = views.get(2).getData();
            bean.operateType = 3;
            views.get(2).setData(bean);
            GoodsDetailBean bean2 = views.get(3).getData();
            bean2.operateType = 3;
            views.get(3).setData(bean2);
        }
        if(operateType == 1) {
            GoodsDetailBean bean1 = views.get(1).getData();
            bean1.operateType = 1;
            views.get(1).setData(bean1);
        }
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
        GoodsDetailBean bean1 = views.get(1).getData();
        bean1.promotionIcons = result;
        bean1.isCouponGoods = isCouponGoods;
        views.get(2).setData(bean);
        views.get(1).setData(bean1);

    }

    /**
     * 自提点数量
     * @param totalCount
     */
    @Override
    public void setSelfStation(int totalCount) {
        super.setSelfStation(totalCount);
        GoodsDetailBean bean = views.get(2).getData();
        bean.totalCount = totalCount;
        views.get(2).setData(bean);
    }


    /**
     * 商铺信息
     * @param itemList
     */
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
        GoodsDetailBean bean = views.get(6).getData();
        bean.content = result;
        bean.serviceContent = extField3;
        views.get(6).setData(bean);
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
     * 规格信息
     * @param result
     */
    @Override
    public void setPackInfo(List<GuiGeBean> result) {
        super.setPackInfo(result);
        GoodsDetailBean bean = views.get(2).getData();
        bean.result = result;
        views.get(2).setData(bean);
    }

    /**
     * 规格信息
     * @param guiGeMap
     * @param currGuiGe
     */
    @Override
    public void setGuiGeInfo(Map<String, String> guiGeMap, String currGuiGe) {
        super.setGuiGeInfo(guiGeMap, currGuiGe);
        GoodsDetailBean bean = views.get(2).getData();
        bean.hasGuiGe = !guiGeMap.isEmpty();
        bean.currGuiGe = currGuiGe;
        views.get(2).setData(bean);
    }

    /**
     * 评论
     * @param result
     * @param total
     */
    @Override
    public void setComment(List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> result, int total) {
        GoodsDetailBean bean = views.get(4).getData();
        bean.commentList = result;
        bean.totalCommentSize = total;
        views.get(4).setData(bean);
    }

    /**
     * 服务
     * @param result
     */
    @Override
    public void setGoodsService(List<ServiceBean> result) {
        super.setGoodsService(result);
        GoodsDetailBean bean1 = views.get(1).getData();
        bean1.serviceBeans = result;
        views.get(1).setData(bean1);
        /*if (groupType != 2) {
            GoodsDetailBean bean = views.get(2).getData();
            bean.serviceBeans = result;
            views.get(2).setData(bean);
        }*/
    }

    /**
     * 联盛团类型 --> 服务团、自提团、快递团
     * @param groupType
     */
    @Override
    public void setPromotionType(int groupType) {
        super.setPromotionType(groupType);
        this.groupType = groupType;
    }

    /**
     * 商铺状态、配送信息
     * @param data
     */
    @Override
    public void setBottonData(ShopDetailBean.DataBean data) {
        super.setBottonData(data);
        cartView.setStoreState("1".equals(data.getStoreStatus()));
        GoodsDetailBean bean = views.get(2).getData();
        List<String> s = new ArrayList<>();
        if (data.getDistributionInfoArray() != null) {
            for (ShopDetailBean.DataBean.DistributionInfoArrayBean arrayBean : data.getDistributionInfoArray()) {
                s.add(arrayBean.getDistributionName());
            }
        }
        bean.distributionInfo = TextUtils.join("、",s);
        views.get(2).setData(bean);

        GoodsDetailBean bean3 = views.get(3).getData();
        bean3.latitude = data.getLatitude();
        bean3.longitude = data.getLongitude();
        views.get(3).setData(bean3);
    }

    @Override
    public void setShipTo(String address) {
        super.setShipTo(address);
        GoodsDetailBean bean = views.get(2).getData();
        bean.shipToAddress = address;
        views.get(2).setData(bean);
    }

    /**
     * 活动时间
     * @param startDeliveryOrPickUpTime
     * @param endDeliveryOrPickUpTime
     */
    @Override
    public void setPromotionTime(long startDeliveryOrPickUpTime, long endDeliveryOrPickUpTime) {
        GoodsDetailBean bean1 = views.get(1).getData();
        bean1.startDeliveryOrPickUpTime = startDeliveryOrPickUpTime;
        bean1.endDeliveryOrPickUpTime = endDeliveryOrPickUpTime;
        views.get(1).setData(bean1);
    }

    @Override
    public void setCloseVideo() {
        if (banner!=null){
            banner.needCloseVideo();
        }
    }
}
