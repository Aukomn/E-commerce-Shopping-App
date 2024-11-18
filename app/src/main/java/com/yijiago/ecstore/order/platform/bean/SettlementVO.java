package com.yijiago.ecstore.order.platform.bean;

import java.util.List;

public class SettlementVO {

    public boolean isOversea() {
        return getOversea() == 1;
    }

    private PayTypeRO payType;
    private AddressVO default_address;
    private String mobile_hide;
    private String mobile;
    private OrderSumVO total;
    private UserPointVO userPoint;
    private CouponListVO couponlist;
    private InvoiceVO invoice;
    private TotalCartVO totalCart;
    private CartInfoBean cartInfo;

    private int oversea;
    private boolean isSelfShop;
    private String md5_cart_info;
    private String pay_password;
    private int cancel_time;

    public OrderSumVO getTotal() {
        return total;
    }

    public void setTotal(OrderSumVO total) {
        this.total = total;
    }

    public PayTypeRO getPayType() {
        return payType;
    }

    public void setPayType(PayTypeRO payType) {
        this.payType = payType;
    }

    public AddressVO getDefault_address() {
        return default_address;
    }

    public void setDefault_address(AddressVO default_address) {
        this.default_address = default_address;
    }

    public String getMobile_hide() {
        return mobile_hide;
    }

    public void setMobile_hide(String mobile_hide) {
        this.mobile_hide = mobile_hide;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public UserPointVO getUserPoint() {
        return userPoint;
    }

    public void setUserPoint(UserPointVO userPoint) {
        this.userPoint = userPoint;
    }

    public CouponListVO getCouponlist() {
        return couponlist;
    }

    public void setCouponlist(CouponListVO couponlist) {
        this.couponlist = couponlist;
    }

    public InvoiceVO getInvoice() {
        return invoice;
    }

    public void setInvoice(InvoiceVO invoice) {
        this.invoice = invoice;
    }

    public TotalCartVO getTotalCart() {
        return totalCart;
    }

    public void setTotalCart(TotalCartVO totalCart) {
        this.totalCart = totalCart;
    }

    public CartInfoBean getCartInfo() {
        return cartInfo;
    }

    public void setCartInfo(CartInfoBean cartInfo) {
        this.cartInfo = cartInfo;
    }

    public int getOversea() {
        return oversea;
    }

    public void setOversea(int oversea) {
        this.oversea = oversea;
    }

    public boolean isSelfShop() {
        return isSelfShop;
    }

    public void setSelfShop(boolean selfShop) {
        isSelfShop = selfShop;
    }

    public String getMd5_cart_info() {
        return md5_cart_info;
    }

    public void setMd5_cart_info(String md5_cart_info) {
        this.md5_cart_info = md5_cart_info;
    }

    public String getPay_password() {
        return pay_password;
    }

    public void setPay_password(String pay_password) {
        this.pay_password = pay_password;
    }

    public int getCancel_time() {
        return cancel_time;
    }

    public void setCancel_time(int cancel_time) {
        this.cancel_time = cancel_time;
    }

    public static class UserPointVO {

    }

    public static class CartInfoBean {

        private List<ShopCartVO> resultCartData;

        public List<ShopCartVO> getResultCartData() {
            return resultCartData;
        }

        public void setResultCartData(List<ShopCartVO> resultCartData) {
            this.resultCartData = resultCartData;
        }

    }

}
