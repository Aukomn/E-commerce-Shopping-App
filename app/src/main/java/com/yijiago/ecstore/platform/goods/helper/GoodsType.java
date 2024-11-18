package com.yijiago.ecstore.platform.goods.helper;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.o2ohome.goods.bean.MerchantProductBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.o2ohome.goods.bean.TypeOfOperationBean;
import com.yijiago.ecstore.order.groupbuy.bean.SearchSelfStationBean;
import com.yijiago.ecstore.platform.goods.adapter.ServiceAdapter;
import com.yijiago.ecstore.platform.goods.bean.GoodsBannerBean;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.MultipleData;
import com.yijiago.ecstore.platform.goods.bean.PicBean;
import com.yijiago.ecstore.platform.goods.bean.ProductStatusBean;
import com.yijiago.ecstore.platform.goods.bean.SaleStatus;
import com.yijiago.ecstore.platform.goods.bean.ServiceBean;
import com.yijiago.ecstore.platform.goods.bean.ServicePlanBean;
import com.yijiago.ecstore.platform.goods.view.ICartView;
import com.yijiago.ecstore.platform.goods.view.IGoodItemView;
import com.yijiago.ecstore.platform.goods.view.OnPayViewClickListener;
import com.yijiago.ecstore.platform.goods.view.ShopCartView2;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.StringUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.yokeyword.fragmentation.SupportFragment;

public class GoodsType implements IGoodsType {
    protected LinearLayout container;
    //    protected List<GoodsDetailBean> list = new ArrayList<>();
    protected ICartView cartView;//底部迷你购物车
    protected OnPayViewClickListener listener;//购物车的监听
    protected List<IGoodItemView> views = new ArrayList<>();//所有view
    protected Context context;
    protected SupportFragment fragment;
    protected GoodsDetailCallback callback;//view的事件监听

    public GoodsType(LinearLayout container, Context context, SupportFragment fragment, OnPayViewClickListener listener, GoodsDetailCallback callback) {
        this.container = container;
        this.callback = callback;
        this.listener = listener;
        this.context = context;
        this.fragment = fragment;
//        list.clear();
        initHeaderList();
        initCartView(context);
    }

    protected void initCartView(Context context) {
        cartView = new ShopCartView2(context);
        cartView.setListener(listener);
    }

    @Override
    public void initHeaderList() {
//        TextView textView = new TextView(context);
//        textView.setText("hahahhdhdhhdhdhdhdhdhd");
//        container.addView(textView);
        Log.e("szfdzf", "initHeaderList");
    }

    @Override
    public void setGoodsName(MerchantProductBean result) {
        Log.e("szfdzf", "setGoodsName  "+result.getSubtitle());
        GoodsDetailBean bean = views.get(1).getData();
        bean.goodsTitle = result.getChineseName();
        bean.goodsDesc = result.getSubtitle();
        bean.productOperateType = result.getProductOperateType();
        bean.isPoint = result.getIsPoint() == 1;
        bean.youxiaoqi = result.getServiceProductExpiryValue();
        bean.productSaleTimeLimit = result.getProductSaleTimeLimit();
        bean.productSaleTime = result.getProductSaleTime();
        views.get(1).setData(bean);
    }

    @Override
    public void setAction(List<PromotionBean> action) {
        Log.e("szfdzf", "setAction:" + action.toString());
        GoodsDetailBean bean = views.get(1).getData();
        bean.promotionIcons = action;
        views.get(1).setData(bean);
    }

    @Override
    public void setSelfStation(int totalCount) {
    }

    @Override
    public void setCoupon(List<CouponBean> coupon) {
        Log.e("szfdzf", "setCoupon");
        GoodsDetailBean bean = views.get(2).getData();
        bean.coupons = coupon;
        Log.e("szfdzf", "setCoupon:" + bean.coupons.size());
        views.get(2).setData(bean);
        GoodsDetailBean bean1 = views.get(1).getData();
        bean1.coupons = coupon;
        views.get(1).setData(bean1);
    }

    @Override
    public void setSaleStatus(SaleStatus action) {
        Log.e("szfzf", "setSaleStatus");
        GoodsDetailBean bean = views.get(1).getData();
        if (action != null) {
            if (action.dataList != null && action.dataList.size() > 0) {
                SaleStatus.SaleStatusBean saleStatusBean = action.dataList.get(0);
                if (saleStatusBean != null && saleStatusBean.canSale == 0) {
                    bean.isXiaJia = true;
                } else {
                    bean.isXiaJia = false;
                }
//                bean.isXiaJia = saleStatusBean != null ? saleStatusBean.canSale != 1 : false;
            }
        }
        views.get(1).setData(bean);
        cartView.setStatus(bean.isXiaJia);
    }



    @Override
    public void setGroupStart(SaleStatus action) {
        GoodsDetailBean bean = views.get(1).getData();
        long currTime = System.currentTimeMillis();
        boolean getIsStart = true;//活动是否开始
        String promotionId = "";
        if (action != null) {
            for (PromotionBean promotionIcon : bean.promotionIcons) {
                if (currTime >= promotionIcon.startTime) {//活动已经开始
                    getIsStart = true;
                } else {//活动未开始
                    getIsStart = false;
                }
            }
        }
        cartView.setIsStart(getIsStart);
    }



    @Override
    public void setSaleNum(String result) {
        Log.e("szfzf", "setSaleNum");
        GoodsDetailBean bean = views.get(1).getData();
        bean.saleNum = result;
        views.get(1).setData(bean);
    }

    @Override
    public void setLimitNum(int limitNum) {
        Log.e("szfzf", "setSaleNum");
        GoodsDetailBean bean = views.get(1).getData();
        bean.limitNum = limitNum;
        views.get(1).setData(bean);
    }

    @Override
    public void setProductStatus(ProductStatusBean.Data productStatus) {
        cartView.setProductStatus(productStatus);
    }


    @Override
    public void setAreaSale(boolean b) {
        Log.e("szfzf", "setAreaSale");
        GoodsDetailBean bean = views.get(1).getData();
        bean.canSale = b;
        views.get(1).setData(bean);
    }

    @Override
    public void setPrice(double price, double originalPrice, String packagePrice, double marketPrice) {
        Log.e("szfzf", "setPrice" + price + "  originalPrice:" + originalPrice + " packagePrice:" + packagePrice);
        GoodsDetailBean bean = views.get(1).getData();
        bean.price = price;
        bean.originPrice = originalPrice;
        bean.packagePrice = GoodsDetailBean.getPackagePrice(packagePrice);
        bean.marketPrice = marketPrice;
        Log.e("szfzf", "setPrice----" + bean.price + "  originalPrice:" + bean.originPrice);
        views.get(1).setData(bean);
    }

    @Override
    public void setCollectedState(boolean isFav) {
        Log.e("szfzf", "setCollectedState");
        GoodsDetailBean bean = views.get(1).getData();
        bean.isFav = isFav;
        views.get(1).setData(bean);
    }




    @Override
    public void setShopInfo(List<ShopBean> itemList) {
        Log.e("szfdzf", "setShopInfo");
    }

    @Override
    public void setGoodsInfo(String result, String extField3) {
        Log.e("szfdzf", "setGoodsInfo:" + result);
    }

    @Override
    public void setServicePlan(ServicePlanBean.ContentObject contentObject) {

    }

    @Override
    public void setGoodsService(List<ServiceBean> result) {
        Log.e("szfdzf", "setGoodsService");
    }

    @Override
    public void setComment(List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> result, int total) {
        Log.e("szfdzf", "setComment");
        /*if (result == null || result.isEmpty()) return;
        GoodsCommentTitleView titleView = new GoodsCommentTitleView(context, null, null);
        views.add(titleView);
        container.addView(titleView);
        for (int i = 0; i < result.size(); i++) {
            GoodsDetailBean bean = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_COMMENT);
            bean.comment = result.get(i);
            GoodsCommentView commentView = new GoodsCommentView(context, null, null);
            commentView.setData(bean);
            views.add(commentView);

            container.addView(commentView);
        }*/
    }

    @Override
    public void setPackInfo(List<GuiGeBean> result) {
        cartView.setPackInfo(result);
    }

    @Override
    public ICartView getCartView() {
        return cartView;
    }

    @Override
    public void setCardNum(int cartTotalNum, int size, int currGoodsNum) {
        cartView.setCardNum(cartTotalNum,size);
    }

    @Override
    public int getIndicatePosition() {
        return -1;
    }

    @Override
    public void setShareMoney(double money) {
        GoodsDetailBean bean = views.get(1).getData();
        GoodsDetailBean bean0 = views.get(0).getData();
        //bean.isCaptain = true;
        if (money > 0) {
            bean.sharePrice = "分享赚 分享给好友再赚" + PriceUtils.zHuan2(money) + "元";
            bean0.sharePrice = money+"";
        }
        views.get(1).setData(bean);
        //views.get(0).setData(bean0);
    }

    /**
     * 服务类商品底部view数据
     * @param data
     */
    @Override
    public void setBottonData(ShopDetailBean.DataBean data) {
        cartView.setStoreState("1".equals(data.getStoreStatus()));
    }

    @Override
    public void setShipTo(String address) {
    }

    @Override
    public void setMultipleData(MultipleData data) {
        cartView.setMultipleData(data);
    }

    @Override
    public void setEconomizeMoney(double money) {
        cartView.setEconomizeMoney(money);
    }

    @Override
    public void setTotalPrice(double totalPrice,double beforeAmount,double packagingFee,String cannotCheckoutReason) {
        cartView.setTotalPrice(totalPrice,beforeAmount,packagingFee,cannotCheckoutReason);
    }

    @Override
    public void setPeiSongPromotion(String promotionName) {
        cartView.setPeiSongPromotion(promotionName);
    }

    @Override
    public void setGuiGeInfo(Map<String, String> guiGeMap, String currGuiGe) {
        Log.e("szfdzf", "setGuiGeInfo guiGeMap:" + guiGeMap.toString() + "  currGuiGe：" + currGuiGe);
    }

    @Override
    public void setOutDistance(boolean overDistance) {

    }

    @Override
    public int getGoodsPosition() {
        return 1;
    }

    @Override
    public int getGoodsDetailPosition() {
        return 0;
    }

    @Override
    public int getGoodsCommentPosition() {
        return 0;
    }

    @Override
    public void setDiscount(double discount) {
        cartView.setDiscount(discount);
    }

    @Override
    public void setCardPeiSong(double peiSong) {
        cartView.setCartPeiSong(peiSong);
    }

    @Override
    public void setStockNum(int stockNum) {
        Log.e("szfdzfL>>>>>","stockNum:"+stockNum);
        cartView.setStockNum(stockNum);
        GoodsDetailBean bean = views.get(1).getData();
        bean.stockNum = stockNum;
        views.get(1).setData(bean);
    }

    @Override
    public void setAddCartFlag(boolean addCartFlag) {
        cartView.setAddCartFlag(addCartFlag);
        GoodsDetailBean bean = views.get(1).getData();
        bean.addCartFlag = addCartFlag;
        views.get(1).setData(bean);
    }

    @Override
    public void setStockNum(boolean isJDStockNum) {
        Log.e("szfdzfL>>>>>","stockNum:"+isJDStockNum);
        cartView.setStockNumJD(isJDStockNum);
        GoodsDetailBean bean = views.get(1).getData();
        bean.isJDStockNum = isJDStockNum;
        views.get(1).setData(bean);
    }

    @Override
    public void setPromotionType(int groupType) {

        cartView.setGroupType(groupType);
    }

    @Override
    public void setDaoJiaStoreStatus(boolean storeState) {
        cartView.setStoreState(storeState);
        GoodsDetailBean bean = views.get(1).getData();
        bean.storeState = storeState;
        views.get(1).setData(bean);
    }

    @Override
    public void setTypeOfOperation(TypeOfOperationBean typeOfOperation) {
        GoodsDetailBean bean = views.get(1).getData();
        bean.typeOfOperation = typeOfOperation;
        views.get(1).setData(bean);
    }

    @Override
    public void setPromotionTime(long startDeliveryOrPickUpTime, long endDeliveryOrPickUpTime) {

    }

    @Override
    public void setCloseVideo() {

    }

    @Override
    public void setBanner(List<PicBean> result) {
        GoodsDetailBean bean = views.get(0).getData();
//        bean.bannerBeans.clear();
        if (result != null) {
            for (PicBean datum : result) {
                GoodsBannerBean banner = new GoodsBannerBean();
                banner.pictureUrl = datum.pictureUrl;
                banner.videoUrl = datum.videoUrl;
                banner.isVideo = datum.isVideo;
                banner.playTime = datum.playTime;
                bean.bannerBeans.add(banner);
            }
        }
//        if (bean.bannerBeans.size() == 0){
//            for (int i = 0; i < 10; i++) {
//                GoodsBannerBean banner = new GoodsBannerBean();
//                bean.bannerBeans.add(banner);
//            }
//        }
        views.get(0).setData(bean);


    }
}
