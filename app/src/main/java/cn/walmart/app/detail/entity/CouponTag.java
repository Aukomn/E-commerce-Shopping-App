package cn.walmart.app.detail.entity;

public class CouponTag {

    private Integer discountAmount;
    private Integer subType;
    private String startTime;
    private Long id;
    private String endTime;
    private String tagName;
    private Integer type;
    private String tagDesc;
    private Integer appCanUse;
    private Integer storeCanUse;
    private Integer couponScope;
    private Integer isInterestCard;
    private String interestCardTag;


    public void setDiscountAmount(Integer discountAmount) {
        this.discountAmount = discountAmount;
    }

    public void setSubType(Integer subType) {
        this.subType = subType;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public void setTagDesc(String tagDesc) {
        this.tagDesc = tagDesc;
    }

    public Integer getDiscountAmount() {
        return discountAmount;
    }

    public Integer getSubType() {
        return subType;
    }

    public String getStartTime() {
        return startTime;
    }

    public Long getId() {
        return id;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getTagName() {
        return tagName;
    }

    public Integer getType() {
        return type;
    }

    public String getTagDesc() {
        return tagDesc;
    }

    public Integer getAppCanUse() {
        return appCanUse;
    }

    public void setAppCanUse(Integer appCanUse) {
        this.appCanUse = appCanUse;
    }

    public Integer getStoreCanUse() {
        return storeCanUse;
    }

    public void setStoreCanUse(Integer storeCanUse) {
        this.storeCanUse = storeCanUse;
    }

    public Integer getCouponScope() {
        return couponScope;
    }

    public void setCouponScope(Integer couponScope) {
        this.couponScope = couponScope;
    }

    public Integer getIsInterestCard() {
        return isInterestCard;
    }

    public void setIsInterestCard(Integer isInterestCard) {
        this.isInterestCard = isInterestCard;
    }

    public String getInterestCardTag() {
        return interestCardTag;
    }

    public void setInterestCardTag(String interestCardTag) {
        this.interestCardTag = interestCardTag;
    }
}
