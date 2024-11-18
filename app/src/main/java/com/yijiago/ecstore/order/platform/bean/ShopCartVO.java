package com.yijiago.ecstore.order.platform.bean;

import androidx.annotation.DrawableRes;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.cart.bean.GoodsVO;
import com.yijiago.ecstore.platform.goods.model.ShopType;

import java.util.List;

public class ShopCartVO {

    private boolean isExpands;

    private String remark;

    private DeliveryVO choiceDelivery;
    private DeliveryVO expressDelivery;// 快递类型
    private DeliveryVO pickupDelivery;// 自提配送
    private List<DiscountCouponVO> shopCoupons;

    public List<DiscountCouponVO> getShopCoupons() {
        return shopCoupons;
    }

    public void setShopCoupons(List<DiscountCouponVO> shopCoupons) {
        this.shopCoupons = shopCoupons;
    }

    public DeliveryVO getChoiceDelivery() {
        return choiceDelivery;
    }

    public void setChoiceDelivery(DeliveryVO choiceDelivery) {
        this.choiceDelivery = choiceDelivery;
    }

    public DeliveryVO getExpressDelivery() {
        return expressDelivery;
    }

    public void setExpressDelivery(DeliveryVO expressDelivery) {
        this.expressDelivery = expressDelivery;
    }

    public DeliveryVO getPickupDelivery() {
        return pickupDelivery;
    }

    public void setPickupDelivery(DeliveryVO pickupDelivery) {
        this.pickupDelivery = pickupDelivery;
    }

    public boolean isOverseas() {
        return "flag".equals(shop_type) && national_ornot == 1;
    }

    public boolean isSelfRun() {
        return "self".equals(shop_type);
    }

    public boolean isService() {
        return "service".equals(shop_type);
    }

    public String getBusinessHours() {
        if (operate_start_time == null || operate_start_time == null)
            return "";
        return String.format("%s-%s", operate_start_time, operate_start_time);
    }

    @DrawableRes
    public int getShopLabelImageRes() {
        if (ShopType.TYPE_MARKET.equals(getShop_type())) {
            return R.mipmap.ic_label_markets;
        } else if (ShopType.TYPE_OVERSEAS.equals(getShop_type()) && getNational_ornot() == 1) {
            return R.mipmap.ic_label_overseas;
        } else if (ShopType.TYPE_SELF.equals(getShop_type()) && getNational_ornot() != 1) {
            return R.mipmap.ic_label_self_run;
        } else {
            return 0;
        }
    }

    private String shop_id;
    private String shop_name;
    private String shop_type;
    private String shop_addr;
    private String shop_status;
    private String yy_status;
    private String storeCode;
    private String mobile;

    private String operate_start_time;
    private String operate_end_time;
    private String usedCartPromotionAddWeightPrice;
    private Object cartPromotion;
    private String fullpresentmsg;
    private int obtain_point_fee;
    private int totalItem;
    private int national_ornot;
    private String g_price;

    private TotalCartVO cartCount;
    private ShippingVO shipping;
    private String shipping_type;
    private CouponListVO couponlist;
    private List<GoodsVO> items;

    public int getNational_ornot() {
        return national_ornot;
    }

    public void setNational_ornot(int national_ornot) {
        this.national_ornot = national_ornot;
    }

    public boolean isExpands() {
        return isExpands;
    }

    public void setExpands(boolean expands) {
        isExpands = expands;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public TotalCartVO getCartCount() {
        return cartCount;
    }

    public void setCartCount(TotalCartVO cartCount) {
        this.cartCount = cartCount;
    }

    public List<GoodsVO> getItems() {
        return items;
    }

    public void setItems(List<GoodsVO> items) {
        this.items = items;
    }

    public String getShop_id() {
        return shop_id;
    }

    public void setShop_id(String shop_id) {
        this.shop_id = shop_id;
    }

    public String getShop_name() {
        return shop_name;
    }

    public String getShop_addr() {
        return shop_addr;
    }

    public void setShop_addr(String shop_addr) {
        this.shop_addr = shop_addr;
    }

    public void setShop_name(String shop_name) {
        this.shop_name = shop_name;
    }

    public String getShop_type() {
        return shop_type;
    }

    public void setShop_type(String shop_type) {
        this.shop_type = shop_type;
    }

    public String getShop_status() {
        return shop_status;
    }

    public void setShop_status(String shop_status) {
        this.shop_status = shop_status;
    }

    public String getYy_status() {
        return yy_status;
    }

    public void setYy_status(String yy_status) {
        this.yy_status = yy_status;
    }

    public String getStoreCode() {
        return storeCode;
    }

    public void setStoreCode(String storeCode) {
        this.storeCode = storeCode;
    }

    public String getOperate_start_time() {
        return operate_start_time;
    }

    public void setOperate_start_time(String operate_start_time) {
        this.operate_start_time = operate_start_time;
    }

    public String getOperate_end_time() {
        return operate_end_time;
    }

    public void setOperate_end_time(String operate_end_time) {
        this.operate_end_time = operate_end_time;
    }

    public String getUsedCartPromotionAddWeightPrice() {
        return usedCartPromotionAddWeightPrice;
    }

    public void setUsedCartPromotionAddWeightPrice(String usedCartPromotionAddWeightPrice) {
        this.usedCartPromotionAddWeightPrice = usedCartPromotionAddWeightPrice;
    }

    public Object getCartPromotion() {
        return cartPromotion;
    }

    public void setCartPromotion(Object cartPromotion) {
        this.cartPromotion = cartPromotion;
    }

    public String getFullpresentmsg() {
        return fullpresentmsg;
    }

    public void setFullpresentmsg(String fullpresentmsg) {
        this.fullpresentmsg = fullpresentmsg;
    }

    public int getObtain_point_fee() {
        return obtain_point_fee;
    }

    public void setObtain_point_fee(int obtain_point_fee) {
        this.obtain_point_fee = obtain_point_fee;
    }

    public int getTotalItem() {
        return totalItem;
    }

    public void setTotalItem(int totalItem) {
        this.totalItem = totalItem;
    }

    public String getG_price() {
        return g_price;
    }

    public void setG_price(String g_price) {
        this.g_price = g_price;
    }

    public ShippingVO getShipping() {
        return shipping;
    }

    public void setShipping(ShippingVO shipping) {
        this.shipping = shipping;
    }

    public String getShipping_type() {
        return shipping_type;
    }

    public void setShipping_type(String shipping_type) {
        this.shipping_type = shipping_type;
    }

    public CouponListVO getCouponlist() {
        return couponlist;
    }

    public void setCouponlist(CouponListVO couponlist) {
        this.couponlist = couponlist;
    }

}
