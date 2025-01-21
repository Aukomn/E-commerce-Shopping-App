package cn.walmart.app.wemother.goods.detail.model;

public class CouponTag {

    private Double discountAmount;
    private Integer subType;
    private Integer hasCoupon;
    private Integer couponStatus;
    private Integer receivable;
    private int[] stackingCouponTypeList;
    private String startTime;
    private Long id;
    private String endTime;
    private String tagName;
    private Integer type;
    private String tagDesc;
    private String title;
    private Integer appCanUse;
    private Integer storeCanUse;
    private Integer couponScope;
    private Integer isInterestCard;
    private Float useLimit;
    private String interestCardTag;
    private String firstLevelTagDesc;

    public Integer getCouponStatus() {
        return couponStatus;
    }

    public void setCouponStatus(Integer couponStatus) {
        this.couponStatus = couponStatus;
    }

    public void setDiscountAmount(Double discountAmount) {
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

    public Double getDiscountAmount() {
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

    public Integer getHasCoupon() {
        return hasCoupon;
    }

    public void setHasCoupon(Integer hasCoupon) {
        this.hasCoupon = hasCoupon;
    }

    public Integer getReceivable() {
        return receivable;
    }

    public void setReceivable(Integer receivable) {
        this.receivable = receivable;
    }

    public int[] getStackingCouponTypeList() {
        return stackingCouponTypeList;
    }

    public void setStackingCouponTypeList(int[] stackingCouponTypeList) {
        this.stackingCouponTypeList = stackingCouponTypeList;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Float getUseLimit() {
        return useLimit;
    }

    public void setUseLimit(Float useLimit) {
        this.useLimit = useLimit;
    }

    public String getFirstLevelTagDesc() {
        return firstLevelTagDesc;
    }

    public void setFirstLevelTagDesc(String firstLevelTagDesc) {
        this.firstLevelTagDesc = firstLevelTagDesc;
    }
}
