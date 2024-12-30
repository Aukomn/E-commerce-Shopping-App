package cn.walmart.app.wemother.shop.shopdetails.bean;

public class OfflineCouponListItemBean {

    private String fTypeId;
    private String couponCode;
    private long couponId;

    public OfflineCouponListItemBean(String fTypeId, String couponCode, long couponId) {
        this.fTypeId = fTypeId;
        this.couponCode = couponCode;
        this.couponId = couponId;
    }

    public String getFTypeId() {
        return fTypeId;
    }

    public void setFTypeId(String fTypeId) {
        this.fTypeId = fTypeId;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public long getCouponId() {
        return couponId;
    }

    public void setCouponId(long couponId) {
        this.couponId = couponId;
    }

}
