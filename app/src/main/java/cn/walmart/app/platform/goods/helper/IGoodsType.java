package cn.walmart.app.platform.goods.helper;

import cn.walmart.app.base.network.CouponBean;
import cn.walmart.app.o2ohome.goods.bean.MerchantProductBean;
import cn.walmart.app.o2ohome.goods.bean.PromotionBean;
import cn.walmart.app.o2ohome.goods.bean.TypeOfOperationBean;
import cn.walmart.app.order.groupbuy.bean.SearchSelfStationBean;
import cn.walmart.app.platform.goods.bean.GuiGeBean;
import cn.walmart.app.platform.goods.bean.MultipleData;
import cn.walmart.app.platform.goods.bean.PicBean;
import cn.walmart.app.platform.goods.bean.ProductStatusBean;
import cn.walmart.app.platform.goods.bean.SaleStatus;
import cn.walmart.app.platform.goods.bean.ServiceBean;
import cn.walmart.app.platform.goods.bean.ServicePlanBean;
import cn.walmart.app.platform.goods.view.ICartView;
import cn.walmart.app.platform.search.bean.ShopBean;
import cn.walmart.app.service.shopdetails.bean.ShopCommentBean;
import cn.walmart.app.service.shopdetails.bean.ShopDetailBean;

import java.util.List;
import java.util.Map;

public interface IGoodsType {

    void initHeaderList();

    void setGoodsName(MerchantProductBean result);

    //活动
    void setAction(List<PromotionBean> action);

    //自提点
    void setSelfStation(int totalCount);

    //优惠券
    void setCoupon(List<CouponBean> coupon);

    //是否下架
    void setSaleStatus(SaleStatus action);

    //是否开团
    void setGroupStart(SaleStatus action);


    //当前地区是否可售
    void setAreaSale(boolean b);

    //价格
    void setPrice(double price, double originalPrice, String packagePrice, double marketPrice);

    //销售数量
    void setSaleNum(String result);

    //联盛团限购数量
    void setLimitNum(int limitNum);

    //联盛团开售时间
    void setProductStatus(ProductStatusBean.Data productStatus);

    void setBanner(List<PicBean> result);

    //是否收藏
    void setCollectedState(boolean isFav);

    void setShopInfo(List<ShopBean> itemList);

    //商品详情
    void setGoodsInfo(String result, String extField3);

    //服务商品套餐
    void setServicePlan(ServicePlanBean.ContentObject contentObject);

    //保障信息
    void setGoodsService(List<ServiceBean> result);

    //设置评论
    void setComment(List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> result, int total);

    //规格包装
    void setPackInfo(List<GuiGeBean> result);

    ICartView getCartView();

    //购物车数量
    void setCardNum(int cartTotalNum, int size, int currGoodsNum);

    int getIndicatePosition();

    //分享赚钱
    void setShareMoney(double money);

    //自购省
    void setEconomizeMoney(double money);

    //服务类商品底部view数据
    void setBottonData(ShopDetailBean.DataBean data);

    void setShipTo(String address);

    //设置起送量
    void setMultipleData(MultipleData data);

    //设置目前总价格
    void setTotalPrice(double totalPrice, double beforeAmount, double packagingFee,String cannotCheckoutReason);

    void setPeiSongPromotion(String promotionName);

    //全球购 设置规格信息
    void setGuiGeInfo(Map<String, String> guiGeMap, String currGuiGe);

    void setOutDistance(boolean overDistance);

    int getGoodsPosition();
    int getGoodsDetailPosition();
    int getGoodsCommentPosition();

    //设置已优惠价格
    void setDiscount(double discount);

    //设置配送费
    void setCardPeiSong(double peiSong);

    void setStockNum(int stockNum);
    void setStockNum(boolean isJDStockNum);
    void setAddCartFlag(boolean addCartFlag);
    void setPromotionType(int groupType);

    //到家商铺
    void setDaoJiaStoreStatus(boolean storeState);

    //标签
    void setTypeOfOperation(TypeOfOperationBean typeOfOperation);

    void setPromotionTime(long startDeliveryOrPickUpTime, long endDeliveryOrPickUpTime);

    void setCloseVideo();
}
