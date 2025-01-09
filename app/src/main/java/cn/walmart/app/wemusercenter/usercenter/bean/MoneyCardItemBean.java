package cn.walmart.app.wemusercenter.usercenter.bean;

public class MoneyCardItemBean {
    private long id;//券id
    private int hermesSubType;//券子类型
    private int platformId;//平台ID 1：运营平台 2： 商家平台
    private int scope;//参与范围
    private String hermesTitle;//券名称
    private String startTime;//券有效开始时间
    private String endTime;//券有效结束时间
    private String faceValue;//票面价值
    private String couponForm;//券形式：固定面额券
    private String tag;//右上角标签
    private int hermesType;//券类型
    private int receiveNum;//数量
    private float useLimit;//使用限制0无限制其他订单满金额使用
    private Object isDirectionalCoupon;//是否定向券
    private Object isSupportIssueCoupon;//是否支持发券
    private int couponScope;//优惠券类型:(2-全场券,21-商品券)
    private String couponCode;//沃尔玛优惠券id
    private String couponStatus;//优惠券状态：用户券状态: 0-未使用，1-已使用 2-作废 4-已过期
    private String hermesId;//

    public String getHermesId() {
        return hermesId;
    }

    public void setHermesId(String hermesId) {
        this.hermesId = hermesId;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public String getCouponStatus() {
        return couponStatus;
    }

    public void setCouponStatus(String couponStatus) {
        this.couponStatus = couponStatus;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getHermesSubType() {
        return hermesSubType;
    }

    public void setHermesSubType(int hermesSubType) {
        this.hermesSubType = hermesSubType;
    }

    public int getPlatformId() {
        return platformId;
    }

    public void setPlatformId(int platformId) {
        this.platformId = platformId;
    }

    public int getScope() {
        return scope;
    }

    public void setScope(int scope) {
        this.scope = scope;
    }

    public String getHermesTitle() {
        return hermesTitle;
    }

    public void setHermesTitle(String hermesTitle) {
        this.hermesTitle = hermesTitle;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getFaceValue() {
        return faceValue;
    }

    public void setFaceValue(String faceValue) {
        this.faceValue = faceValue;
    }

    public String getCouponForm() {
        return couponForm;
    }

    public void setCouponForm(String couponForm) {
        this.couponForm = couponForm;
    }

    public int getHermesType() {
        return hermesType;
    }

    public void setHermesType(int hermesType) {
        this.hermesType = hermesType;
    }

    public int getReceiveNum() {
        return receiveNum;
    }

    public void setReceiveNum(int receiveNum) {
        this.receiveNum = receiveNum;
    }

    public float getUseLimit() {
        return useLimit;
    }

    public void setUseLimit(float useLimit) {
        this.useLimit = useLimit;
    }

    public Object getIsDirectionalCoupon() {
        return isDirectionalCoupon;
    }

    public void setIsDirectionalCoupon(Object isDirectionalCoupon) {
        this.isDirectionalCoupon = isDirectionalCoupon;
    }

    public Object getIsSupportIssueCoupon() {
        return isSupportIssueCoupon;
    }

    public void setIsSupportIssueCoupon(Object isSupportIssueCoupon) {
        this.isSupportIssueCoupon = isSupportIssueCoupon;
    }

    public int getCouponScope() {
        return couponScope;
    }

    public void setCouponScope(int couponScope) {
        this.couponScope = couponScope;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }
}
