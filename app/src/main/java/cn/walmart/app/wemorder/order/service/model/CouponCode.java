package cn.walmart.app.wemorder.order.service.model;

public class CouponCode {

    private String coupon_code;

    public CouponCode(String coupon_code) {
        this.coupon_code = coupon_code;
    }

    public String getCoupon_code() {
        return coupon_code;
    }

    public void setCoupon_code(String coupon_code) {
        this.coupon_code = coupon_code;
    }
}
