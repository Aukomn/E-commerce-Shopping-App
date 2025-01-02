package cn.walmart.app.wemother.coupon.bean;

import java.util.List;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description :
 */
public class MyCouponDetailBean {
    /**
     * code : 0
     * data : {"canShare":false,"channelCodes":["110002","210011","110003","120001","110001"],"couponCode":"0000002359784243","couponDeductionType":0,"couponLimitType":1,"couponUseType":1,"couponValue":0.5,"couponValueNow":0.5,"endTime":1629043200000,"endTimeStr":"21.08.16 00:00","fTypeId":"ZK210525000001","hasLast":0,"hasUniversal":1,"individualLimit":10000,"isStarted":1,"merchantId":2105110000013716,"merchantName":"九江联盛到家商家-餐饮","overDate":0,"payLimitStr":"不限支付方式","qrCode":"141503374588647","refDescription":"每个帐号限用数量:10000 部分商品不能使用 ","startTime":1626451200000,"startTimeStr":"21.07.17 00:00","status":1,"themeDesc":"测试测试测试","themeId":2105270000000058,"themeTitle":"27日测试测试测试","themeType":11,"type":1,"useRange":1,"userPayLimit":[]}
     * message : 操作成功
     */

    private String code;
    private DataBean data;
    private String message;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public static class DataBean {
        /**
         * canShare : false
         * channelCodes : ["110002","210011","110003","120001","110001"]
         * couponCode : 0000002359784243
         * couponDeductionType : 0
         * couponLimitType : 1
         * couponUseType : 1
         * couponValue : 0.5
         * couponValueNow : 0.5
         * endTime : 1629043200000
         * endTimeStr : 21.08.16 00:00
         * fTypeId : ZK210525000001
         * hasLast : 0
         * hasUniversal : 1
         * individualLimit : 10000
         * isStarted : 1
         * merchantId : 2105110000013716
         * merchantName : 九江联盛到家商家-餐饮
         * overDate : 0
         * payLimitStr : 不限支付方式
         * qrCode : 141503374588647
         * refDescription : 每个帐号限用数量:10000 部分商品不能使用
         * startTime : 1626451200000
         * startTimeStr : 21.07.17 00:00
         * status : 1
         * themeDesc : 测试测试测试
         * themeId : 2105270000000058
         * themeTitle : 27日测试测试测试
         * themeType : 11
         * type : 1
         * useRange : 1
         * userPayLimit : []
         */

        private boolean canShare;
        private String couponCode;
        private int couponDeductionType;
        private int couponLimitType;
        private int couponUseType;
        private double couponValue;
        private double couponValueNow;
        private long endTime;
        private String endTimeStr;
        private String fTypeId;
        private int hasLast;
        private int hasUniversal;
        private int individualLimit;
        private int isStarted;
        private long merchantId;
        private String merchantName;
        private int overDate;
        private String payLimitStr;
        private String qrCode;
        private String refDescription;
        private long startTime;
        private String startTimeStr;
        private int status;
        private String themeDesc;
        private long themeId;
        private String themeTitle;
        private int themeType;
        private int type;
        private int useRange;
        private List<String> channelCodes;
        private List<?> userPayLimit;
        private String couponThreshold;
        private String storeNames;

        public String getStoreNames() {
            return storeNames;
        }

        public void setStoreNames(String storeNames) {
            this.storeNames = storeNames;
        }

        public String getCouponThreshold() {
            return couponThreshold;
        }

        public void setCouponThreshold(String couponThreshold) {
            this.couponThreshold = couponThreshold;
        }

        public boolean isCanShare() {
            return canShare;
        }

        public void setCanShare(boolean canShare) {
            this.canShare = canShare;
        }

        public String getCouponCode() {
            return couponCode;
        }

        public void setCouponCode(String couponCode) {
            this.couponCode = couponCode;
        }

        public int getCouponDeductionType() {
            return couponDeductionType;
        }

        public void setCouponDeductionType(int couponDeductionType) {
            this.couponDeductionType = couponDeductionType;
        }

        public int getCouponLimitType() {
            return couponLimitType;
        }

        public void setCouponLimitType(int couponLimitType) {
            this.couponLimitType = couponLimitType;
        }

        public int getCouponUseType() {
            return couponUseType;
        }

        public void setCouponUseType(int couponUseType) {
            this.couponUseType = couponUseType;
        }

        public double getCouponValue() {
            return couponValue;
        }

        public void setCouponValue(double couponValue) {
            this.couponValue = couponValue;
        }

        public double getCouponValueNow() {
            return couponValueNow;
        }

        public void setCouponValueNow(double couponValueNow) {
            this.couponValueNow = couponValueNow;
        }

        public long getEndTime() {
            return endTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        public String getEndTimeStr() {
            return endTimeStr;
        }

        public void setEndTimeStr(String endTimeStr) {
            this.endTimeStr = endTimeStr;
        }

        public String getFTypeId() {
            return fTypeId;
        }

        public void setFTypeId(String fTypeId) {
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

        public int getIndividualLimit() {
            return individualLimit;
        }

        public void setIndividualLimit(int individualLimit) {
            this.individualLimit = individualLimit;
        }

        public int getIsStarted() {
            return isStarted;
        }

        public void setIsStarted(int isStarted) {
            this.isStarted = isStarted;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public int getOverDate() {
            return overDate;
        }

        public void setOverDate(int overDate) {
            this.overDate = overDate;
        }

        public String getPayLimitStr() {
            return payLimitStr;
        }

        public void setPayLimitStr(String payLimitStr) {
            this.payLimitStr = payLimitStr;
        }

        public String getQrCode() {
            return qrCode;
        }

        public void setQrCode(String qrCode) {
            this.qrCode = qrCode;
        }

        public String getRefDescription() {
            return refDescription;
        }

        public void setRefDescription(String refDescription) {
            this.refDescription = refDescription;
        }

        public long getStartTime() {
            return startTime;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public String getStartTimeStr() {
            return startTimeStr;
        }

        public void setStartTimeStr(String startTimeStr) {
            this.startTimeStr = startTimeStr;
        }

        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public String getThemeDesc() {
            return themeDesc;
        }

        public void setThemeDesc(String themeDesc) {
            this.themeDesc = themeDesc;
        }

        public long getThemeId() {
            return themeId;
        }

        public void setThemeId(long themeId) {
            this.themeId = themeId;
        }

        public String getThemeTitle() {
            return themeTitle;
        }

        public void setThemeTitle(String themeTitle) {
            this.themeTitle = themeTitle;
        }

        public int getThemeType() {
            return themeType;
        }

        public void setThemeType(int themeType) {
            this.themeType = themeType;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public int getUseRange() {
            return useRange;
        }

        public void setUseRange(int useRange) {
            this.useRange = useRange;
        }

        public List<String> getChannelCodes() {
            return channelCodes;
        }

        public void setChannelCodes(List<String> channelCodes) {
            this.channelCodes = channelCodes;
        }

        public List<?> getUserPayLimit() {
            return userPayLimit;
        }

        public void setUserPayLimit(List<?> userPayLimit) {
            this.userPayLimit = userPayLimit;
        }
    }
}
