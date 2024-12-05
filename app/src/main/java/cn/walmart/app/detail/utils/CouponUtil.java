package cn.walmart.app.detail.utils;

import cn.walmart.app.coupon.bean.MyCouponItemBean;
import cn.walmart.app.detail.entity.CouponTag;

public class CouponUtil {

    public static MyCouponItemBean.DataDTO mapping(CouponTag tag) {
        MyCouponItemBean.DataDTO dataDTO = new MyCouponItemBean.DataDTO();
        dataDTO.setCouponId(String.valueOf(tag.getId()));
        dataDTO.setType(tag.getType());
        dataDTO.setTitle(tag.getTagDesc());
        dataDTO.setFaceValue(tag.getDiscountAmount().toString());
        dataDTO.setStartTime(tag.getStartTime() == null ? "2024-12-03 18:00:00" : tag.getStartTime());
        dataDTO.setEndTime(tag.getEndTime() == null ? "2024-12-23 18:00:00" : tag.getEndTime());
        dataDTO.setSubType(tag.getSubType());
        dataDTO.setAppCanUse(tag.getAppCanUse());
        dataDTO.setStoreCanUse(tag.getStoreCanUse());
        dataDTO.setCouponScope(tag.getCouponScope() == null ? 2 : tag.getCouponScope());
        dataDTO.setInterestCardTag(tag.getInterestCardTag());
        dataDTO.setIsInterestCard(tag.getIsInterestCard() == null ? 0 : tag.getIsInterestCard());
        dataDTO.setUseLimit(tag.getUseLimit() == null ? 0 : tag.getUseLimit());
        dataDTO.setStackingCouponTypeList(tag.getStackingCouponTypeList());
        return dataDTO;
    }

}
