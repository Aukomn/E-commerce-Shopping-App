package cn.walmart.app.wemmodel.buriedpoint;

public class ParamExtCoupon {
//    "[{coupon_id: 优惠券模板id,status:优惠券状态,coupon_name :优惠券名称}]
//    优惠券状态，1：未领取，2：未使用，3：已使用，4：已过期，5：已抢光，6：不可用
//    或者开发补充枚举值"
    private String coupon_id;
    private String status;
    private String coupon_name;

    public String getCoupon_id() {
        return coupon_id;
    }

    public void setCoupon_id(String coupon_id) {
        this.coupon_id = coupon_id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCoupon_name() {
        return coupon_name;
    }

    public void setCoupon_name(String coupon_name) {
        this.coupon_name = coupon_name;
    }
}
