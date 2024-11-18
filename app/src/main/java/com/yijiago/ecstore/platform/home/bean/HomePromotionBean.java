package com.yijiago.ecstore.platform.home.bean;

public class HomePromotionBean {

    private long id;
    private long startTime;
    private long endTime;
    private String promTitle;
    private int promType;
    private int frontPromotionType;
    private String selectCoupon;
    private int couponPackageType;
    private String bigImageUrl;
    private String smallImageUrl;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public String getPromTitle() {
        return promTitle;
    }

    public void setPromTitle(String promTitle) {
        this.promTitle = promTitle;
    }

    public int getPromType() {
        return promType;
    }

    public void setPromType(int promType) {
        this.promType = promType;
    }

    public int getFrontPromotionType() {
        return frontPromotionType;
    }

    public void setFrontPromotionType(int frontPromotionType) {
        this.frontPromotionType = frontPromotionType;
    }

    public String getSelectCoupon() {
        return selectCoupon;
    }

    public void setSelectCoupon(String selectCoupon) {
        this.selectCoupon = selectCoupon;
    }

    public int getCouponPackageType() {
        return couponPackageType;
    }

    public void setCouponPackageType(int couponPackageType) {
        this.couponPackageType = couponPackageType;
    }

    public String getBigImageUrl() {
        return bigImageUrl;
    }

    public void setBigImageUrl(String bigImageUrl) {
        this.bigImageUrl = bigImageUrl;
    }

    public String getSmallImageUrl() {
        return smallImageUrl;
    }

    public void setSmallImageUrl(String smallImageUrl) {
        this.smallImageUrl = smallImageUrl;
    }
}
