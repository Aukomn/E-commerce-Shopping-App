package cn.walmart.app.wemother.coupon.bean;

import java.util.List;

/**
 * 创建时间：2021/8/5
 * 作者：张海清
 */
public class CouponDetailBean {
    /**
     * code : 0
     * message : 操作成功
     * errMsg : null
     * data : {"couponThemeId":"iTNSIxtEYQpyxrkAkEPKVDyTamX1ySeqT6BgWLiqv8UYrEfbNDAXri7OKMrJ7fbeOsKgrev_0Vx3ydQgdvTRGL9h45BspI3z9IqmFBAKZVdmLx4OWLXIWWe86mOE8gFTB9XhNhkZcIu4-clKW_9kMOykD3p3D2yYGZngFgK6PZg=","themeTitle":"逗彤的优惠券-水果到家4-店铺券","effdateCalcMethod":2,"startTimeConfig":null,"endTimeConfig":null,"startTime":1627903440000,"endTime":1630339200000,"effDays":30,"couponDiscountType":0,"couponAmount":1000,"couponDiscount":null,"couponValue":1000,"individualLimit":10000,"useLimit":0,"totalLimit":10000,"drawedCoupons":17,"overFlg":0,"userOverFlg":0,"useUpLimit":null,"couponUnit":"元","realCouponThemeId":2108020000030191,"receiveStatus":1,"merchantId":2107240000024425,"themeType":11,"themeDesc":"","userDayOverFlg":0,"merchantIds":[2107240000024425],"couponDeductionType":0,"useRule":"满0减1000","isStarted":null,"releaseChannels":[],"weekDay":"[0,1,2,3,4,5,6]","timeSlot":"['00:00-23:59']","fTypeId":null,"hasLast":0,"hasUniversal":0,"payForVirtual":0,"hasRandom":0,"couponThreshold":"满0.00元可用","eventId":null,"storeNames":"逗彤的水果到家店铺"}
     * stackTrace : null
     */

    private String code;
    private String message;
    private Object errMsg;
    private DataBean data;
    private Object stackTrace;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getErrMsg() {
        return errMsg;
    }

    public void setErrMsg(Object errMsg) {
        this.errMsg = errMsg;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public Object getStackTrace() {
        return stackTrace;
    }

    public void setStackTrace(Object stackTrace) {
        this.stackTrace = stackTrace;
    }

    public static class DataBean {
        /**
         * couponThemeId : iTNSIxtEYQpyxrkAkEPKVDyTamX1ySeqT6BgWLiqv8UYrEfbNDAXri7OKMrJ7fbeOsKgrev_0Vx3ydQgdvTRGL9h45BspI3z9IqmFBAKZVdmLx4OWLXIWWe86mOE8gFTB9XhNhkZcIu4-clKW_9kMOykD3p3D2yYGZngFgK6PZg=
         * themeTitle : 逗彤的优惠券-水果到家4-店铺券
         * effdateCalcMethod : 2
         * startTimeConfig : null
         * endTimeConfig : null
         * startTime : 1627903440000
         * endTime : 1630339200000
         * effDays : 30
         * couponDiscountType : 0
         * couponAmount : 1000.0
         * couponDiscount : null
         * couponValue : 1000.0
         * individualLimit : 10000
         * useLimit : 0.0
         * totalLimit : 10000
         * drawedCoupons : 17
         * overFlg : 0
         * userOverFlg : 0
         * useUpLimit : null
         * couponUnit : 元
         * realCouponThemeId : 2108020000030191
         * receiveStatus : 1
         * merchantId : 2107240000024425
         * themeType : 11
         * themeDesc :
         * userDayOverFlg : 0
         * merchantIds : [2107240000024425]
         * couponDeductionType : 0
         * useRule : 满0减1000
         * isStarted : null
         * releaseChannels : []
         * weekDay : [0,1,2,3,4,5,6]
         * timeSlot : ['00:00-23:59']
         * fTypeId : null
         * hasLast : 0
         * hasUniversal : 0
         * payForVirtual : 0
         * hasRandom : 0
         * couponThreshold : 满0.00元可用
         * eventId : null
         * storeNames : 逗彤的水果到家店铺
         */

        private String couponThemeId;
        private String themeTitle;
        private int effdateCalcMethod;
        private Object startTimeConfig;
        private Object endTimeConfig;
        private long startTime;
        private long endTime;
        private int effDays;
        private int couponDiscountType;
        private double couponAmount;
        private Object couponDiscount;
        private double couponValue;
        private int individualLimit;
        private double useLimit;
        private int totalLimit;
        private int drawedCoupons;
        private int overFlg;
        private int userOverFlg;
        private Object useUpLimit;
        private String couponUnit;
        private long realCouponThemeId;
        private int receiveStatus;
        private long merchantId;
        private int themeType;
        private String themeDesc;
        private int userDayOverFlg;
        private int couponDeductionType;
        private String useRule;
        private Object isStarted;
        private String weekDay;
        private String timeSlot;
        private Object fTypeId;
        private int hasLast;
        private int hasUniversal;
        private int payForVirtual;
        private int hasRandom;
        private String couponThreshold;
        private Object eventId;
        private String storeNames;
        private List<Long> merchantIds;
        private List<?> releaseChannels;

        public String getCouponThemeId() {
            return couponThemeId;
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

        public int getEffdateCalcMethod() {
            return effdateCalcMethod;
        }

        public void setEffdateCalcMethod(int effdateCalcMethod) {
            this.effdateCalcMethod = effdateCalcMethod;
        }

        public Object getStartTimeConfig() {
            return startTimeConfig;
        }

        public void setStartTimeConfig(Object startTimeConfig) {
            this.startTimeConfig = startTimeConfig;
        }

        public Object getEndTimeConfig() {
            return endTimeConfig;
        }

        public void setEndTimeConfig(Object endTimeConfig) {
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

        public int getEffDays() {
            return effDays;
        }

        public void setEffDays(int effDays) {
            this.effDays = effDays;
        }

        public int getCouponDiscountType() {
            return couponDiscountType;
        }

        public void setCouponDiscountType(int couponDiscountType) {
            this.couponDiscountType = couponDiscountType;
        }

        public double getCouponAmount() {
            return couponAmount;
        }

        public void setCouponAmount(double couponAmount) {
            this.couponAmount = couponAmount;
        }

        public Object getCouponDiscount() {
            return couponDiscount;
        }

        public void setCouponDiscount(Object couponDiscount) {
            this.couponDiscount = couponDiscount;
        }

        public double getCouponValue() {
            return couponValue;
        }

        public void setCouponValue(double couponValue) {
            this.couponValue = couponValue;
        }

        public int getIndividualLimit() {
            return individualLimit;
        }

        public void setIndividualLimit(int individualLimit) {
            this.individualLimit = individualLimit;
        }

        public double getUseLimit() {
            return useLimit;
        }

        public void setUseLimit(double useLimit) {
            this.useLimit = useLimit;
        }

        public int getTotalLimit() {
            return totalLimit;
        }

        public void setTotalLimit(int totalLimit) {
            this.totalLimit = totalLimit;
        }

        public int getDrawedCoupons() {
            return drawedCoupons;
        }

        public void setDrawedCoupons(int drawedCoupons) {
            this.drawedCoupons = drawedCoupons;
        }

        public int getOverFlg() {
            return overFlg;
        }

        public void setOverFlg(int overFlg) {
            this.overFlg = overFlg;
        }

        public int getUserOverFlg() {
            return userOverFlg;
        }

        public void setUserOverFlg(int userOverFlg) {
            this.userOverFlg = userOverFlg;
        }

        public Object getUseUpLimit() {
            return useUpLimit;
        }

        public void setUseUpLimit(Object useUpLimit) {
            this.useUpLimit = useUpLimit;
        }

        public String getCouponUnit() {
            return couponUnit;
        }

        public void setCouponUnit(String couponUnit) {
            this.couponUnit = couponUnit;
        }

        public long getRealCouponThemeId() {
            return realCouponThemeId;
        }

        public void setRealCouponThemeId(long realCouponThemeId) {
            this.realCouponThemeId = realCouponThemeId;
        }

        public int getReceiveStatus() {
            return receiveStatus;
        }

        public void setReceiveStatus(int receiveStatus) {
            this.receiveStatus = receiveStatus;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public int getThemeType() {
            return themeType;
        }

        public void setThemeType(int themeType) {
            this.themeType = themeType;
        }

        public String getThemeDesc() {
            return themeDesc;
        }

        public void setThemeDesc(String themeDesc) {
            this.themeDesc = themeDesc;
        }

        public int getUserDayOverFlg() {
            return userDayOverFlg;
        }

        public void setUserDayOverFlg(int userDayOverFlg) {
            this.userDayOverFlg = userDayOverFlg;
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

        public Object getIsStarted() {
            return isStarted;
        }

        public void setIsStarted(Object isStarted) {
            this.isStarted = isStarted;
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

        public Object getFTypeId() {
            return fTypeId;
        }

        public void setFTypeId(Object fTypeId) {
            this.fTypeId = fTypeId;
        }

        public int getHasLast() {
            return hasLast;
        }

        public void setHasLast(int hasLast) {
            this.hasLast = hasLast;
        }

        public int getHasUniversal() {
            return hasUniversal;
        }

        public void setHasUniversal(int hasUniversal) {
            this.hasUniversal = hasUniversal;
        }

        public int getPayForVirtual() {
            return payForVirtual;
        }

        public void setPayForVirtual(int payForVirtual) {
            this.payForVirtual = payForVirtual;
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

        public List<Long> getMerchantIds() {
            return merchantIds;
        }

        public void setMerchantIds(List<Long> merchantIds) {
            this.merchantIds = merchantIds;
        }

        public List<?> getReleaseChannels() {
            return releaseChannels;
        }

        public void setReleaseChannels(List<?> releaseChannels) {
            this.releaseChannels = releaseChannels;
        }
    }
}
