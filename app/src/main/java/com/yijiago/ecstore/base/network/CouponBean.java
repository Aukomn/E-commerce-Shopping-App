package com.yijiago.ecstore.base.network;

import android.graphics.Color;

import com.google.gson.annotations.SerializedName;
import com.yijiago.ecstore.utils.ColorUtil;

import java.util.List;

public class CouponBean {

    public String couponThemeId;
    public String themeTitle;
    public String couponId;
    public int payForVirtual;//1表示买单券
    public double couponValueNow;
    public Integer effdateCalcMethod;
    public long startTimeConfig;
    public long endTimeConfig;
    public long startTime;
    public long endTime;
    public String effDays;
    public Integer couponDiscountType;
    public double couponAmount;
    public Integer couponDiscount;
    public double couponValue;
    public double ruleAmount;
    public Integer individualLimit;
    public Double useLimit;
    public Integer totalLimit;
    public Integer drawedCoupons;
    public Integer overFlg;
    public Integer userOverFlg;
    public Double useUpLimit;
    public String couponUnit;
    public Long realCouponThemeId;
    public Integer receiveStatus;
    public long merchantId;
    public Integer themeType;
    public String themeDesc;
    public Object userDayOverFlg;
    public List<Long> merchantIds;
    public int couponDeductionType;
    public String useRule;
    public Integer isStarted;
    public List<?> releaseChannels;
    public String weekDay;
    public String timeSlot;
    public Object fTypeId;
    public Integer hasLast;
    public Integer hasUniversal;
    public int hasRandom; //1 随机金额
    public String couponThreshold;
    public Object eventId;
    public String storeNames;

    /**
     * 是否可以领取优惠券
     */
    public boolean getIsGetCoupon() {
        boolean getState;
        if (receiveStatus == 1) {
            getState = true;
        } else {//其他情况默认为已领取
            getState = false;
        }
        return getState;
    }

    public String getCouponGetState() {
        String getState = "";
        if (receiveStatus == 1) {
            getState = "立即领取";
        } else if (receiveStatus == 2) {
            getState = "已领完";
        } else {//其他情况默认为已领取
            getState = "已领取";
        }
        return getState;
    }

    public int getCouponColor() {
        int color = Color.RED;
        if (getIsGetCoupon()) {
            color = ColorUtil.hex2Int("#FF5F15", Color.RED);
        } else {
            color = ColorUtil.hex2Int("#BABABA", Color.RED);
        }
        return color;
    }

    public String getCouponId() {
        return couponId;
    }

    public void setCouponId(String couponId) {
        this.couponId = couponId;
    }

    public String getCouponThemeId() {
        return couponThemeId;
    }

    public double getCouponValueNow() {
        return couponValueNow;
    }

    public void setCouponValueNow(double couponValueNow) {
        this.couponValueNow = couponValueNow;
    }

    public void setCouponThemeId(String couponThemeId) {
        this.couponThemeId = couponThemeId;
    }

    public String getThemeTitle() {
        return themeTitle;
    }

    public void setThemeTitle(String themeTitle) {
        this.themeTitle = themeTitle;
    }

    public Integer getEffdateCalcMethod() {
        return effdateCalcMethod;
    }

    public int getPayForVirtual() {
        return payForVirtual;
    }

    public void setPayForVirtual(int payForVirtual) {
        this.payForVirtual = payForVirtual;
    }

    public void setEffdateCalcMethod(Integer effdateCalcMethod) {
        this.effdateCalcMethod = effdateCalcMethod;
    }

    public long getStartTimeConfig() {
        return startTimeConfig;
    }

    public void setStartTimeConfig(long startTimeConfig) {
        this.startTimeConfig = startTimeConfig;
    }

    public long getEndTimeConfig() {
        return endTimeConfig;
    }

    public void setEndTimeConfig(long endTimeConfig) {
        this.endTimeConfig = endTimeConfig;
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

    public String getEffDays() {
        return effDays;
    }

    public void setEffDays(String effDays) {
        this.effDays = effDays;
    }

    public Integer getCouponDiscountType() {
        return couponDiscountType;
    }

    public void setCouponDiscountType(Integer couponDiscountType) {
        this.couponDiscountType = couponDiscountType;
    }

    public double getCouponAmount() {
        return couponAmount;
    }

    public void setCouponAmount(double couponAmount) {
        this.couponAmount = couponAmount;
    }

    public Integer getCouponDiscount() {
        return couponDiscount;
    }

    public void setCouponDiscount(Integer couponDiscount) {
        this.couponDiscount = couponDiscount;
    }

    public double getCouponValue() {
        return couponValue;
    }

    public void setCouponValue(double couponValue) {
        this.couponValue = couponValue;
    }

    public double getRuleAmount() {
        return ruleAmount;
    }

    public void setRuleAmount(double ruleAmount) {
        this.ruleAmount = ruleAmount;
    }

    public Integer getIndividualLimit() {
        return individualLimit;
    }

    public void setIndividualLimit(Integer individualLimit) {
        this.individualLimit = individualLimit;
    }

    public Double getUseLimit() {
        return useLimit;
    }

    public void setUseLimit(Double useLimit) {
        this.useLimit = useLimit;
    }

    public Integer getTotalLimit() {
        return totalLimit;
    }

    public void setTotalLimit(Integer totalLimit) {
        this.totalLimit = totalLimit;
    }

    public Integer getDrawedCoupons() {
        return drawedCoupons;
    }

    public void setDrawedCoupons(Integer drawedCoupons) {
        this.drawedCoupons = drawedCoupons;
    }

    public Integer getOverFlg() {
        return overFlg;
    }

    public void setOverFlg(Integer overFlg) {
        this.overFlg = overFlg;
    }

    public Integer getUserOverFlg() {
        return userOverFlg;
    }

    public void setUserOverFlg(Integer userOverFlg) {
        this.userOverFlg = userOverFlg;
    }

    public Double getUseUpLimit() {
        return useUpLimit;
    }

    public void setUseUpLimit(Double useUpLimit) {
        this.useUpLimit = useUpLimit;
    }

    public String getCouponUnit() {
        return couponUnit;
    }

    public void setCouponUnit(String couponUnit) {
        this.couponUnit = couponUnit;
    }

    public Long getRealCouponThemeId() {
        return realCouponThemeId;
    }

    public void setRealCouponThemeId(Long realCouponThemeId) {
        this.realCouponThemeId = realCouponThemeId;
    }

    public Integer getReceiveStatus() {
        return receiveStatus;
    }

    public void setReceiveStatus(Integer receiveStatus) {
        this.receiveStatus = receiveStatus;
    }

    public long getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(long merchantId) {
        this.merchantId = merchantId;
    }

    public Integer getThemeType() {
        return themeType;
    }

    public void setThemeType(Integer themeType) {
        this.themeType = themeType;
    }

    public String getThemeDesc() {
        return themeDesc;
    }

    public void setThemeDesc(String themeDesc) {
        this.themeDesc = themeDesc;
    }

    public Object getUserDayOverFlg() {
        return userDayOverFlg;
    }

    public void setUserDayOverFlg(Object userDayOverFlg) {
        this.userDayOverFlg = userDayOverFlg;
    }

    public List<Long> getMerchantIds() {
        return merchantIds;
    }

    public void setMerchantIds(List<Long> merchantIds) {
        this.merchantIds = merchantIds;
    }

    public int getCouponDeductionType() {
        return couponDeductionType;
    }

    public void setCouponDeductionType(int couponDeductionType) {
        this.couponDeductionType = couponDeductionType;
    }

    public String getUseRule() {
        return useRule;
    }

    public void setUseRule(String useRule) {
        this.useRule = useRule;
    }

    public Integer getIsStarted() {
        return isStarted;
    }

    public void setIsStarted(Integer isStarted) {
        this.isStarted = isStarted;
    }

    public List<?> getReleaseChannels() {
        return releaseChannels;
    }

    public void setReleaseChannels(List<?> releaseChannels) {
        this.releaseChannels = releaseChannels;
    }

    public String getWeekDay() {
        return weekDay;
    }

    public void setWeekDay(String weekDay) {
        this.weekDay = weekDay;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public Object getfTypeId() {
        return fTypeId;
    }

    public void setfTypeId(Object fTypeId) {
        this.fTypeId = fTypeId;
    }

    public Integer getHasLast() {
        return hasLast;
    }

    public void setHasLast(Integer hasLast) {
        this.hasLast = hasLast;
    }

    public Integer getHasUniversal() {
        return hasUniversal;
    }

    public void setHasUniversal(Integer hasUniversal) {
        this.hasUniversal = hasUniversal;
    }

    public int getHasRandom() {
        return hasRandom;
    }

    public void setHasRandom(int hasRandom) {
        this.hasRandom = hasRandom;
    }

    public String getCouponThreshold() {
        return couponThreshold;
    }

    public void setCouponThreshold(String couponThreshold) {
        this.couponThreshold = couponThreshold;
    }

    public Object getEventId() {
        return eventId;
    }

    public void setEventId(Object eventId) {
        this.eventId = eventId;
    }

    public String getStoreNames() {
        return storeNames;
    }

    public void setStoreNames(String storeNames) {
        this.storeNames = storeNames;
    }
}
