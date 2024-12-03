package cn.walmart.app.detail.entity;

public class CouponTag {

    private Integer subTypeSort;
    private Integer discountAmount;
    private Integer subType;
    private String startTime;
    private Long id;
    private String endTime;
    private String tagName;
    private Integer type;
    private String tagDesc;

    public void setSubTypeSort(Integer subTypeSort) {
        this.subTypeSort = subTypeSort;
    }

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

    public Integer getSubTypeSort() {
        return subTypeSort;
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


}
