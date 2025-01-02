package cn.walmart.app.wemother.goods.detail.model;

import java.util.List;

public class RespCouponTag {

    private Long id;
    private List<CouponTag> singleTagList;
    private List<CouponTag> optionTagList;
    private List<CouponTag> couponTagList;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<CouponTag> getSingleTagList() {
        return singleTagList;
    }

    public void setSingleTagList(List<CouponTag> singleTagList) {
        this.singleTagList = singleTagList;
    }

    public List<CouponTag> getOptionTagList() {
        return optionTagList;
    }

    public void setOptionTagList(List<CouponTag> optionTagList) {
        this.optionTagList = optionTagList;
    }

    public List<CouponTag> getCouponTagList() {
        return couponTagList;
    }

    public void setCouponTagList(List<CouponTag> couponTagList) {
        this.couponTagList = couponTagList;
    }
}
