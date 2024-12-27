package cn.walmart.app.wemmodel;

public class MainCouponResultBean {
    private int canReceive;
    private int couponStatus;
    private int isReceive;
    private String couponId;
    private String couponCode;

    public int getCanReceive() { return canReceive; }
    public void setCanReceive(int value) { this.canReceive = value; }

    public int getCouponStatus() { return couponStatus; }
    public void setCouponStatus(int value) { this.couponStatus = value; }

    public int getIsReceive() { return isReceive; }
    public void setIsReceive(int value) { this.isReceive = value; }

    public String getCouponId() { return couponId; }
    public void setCouponId(String value) { this.couponId = value; }

    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String value) { this.couponCode = value; }
}
