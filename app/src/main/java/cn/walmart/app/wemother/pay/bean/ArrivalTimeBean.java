package cn.walmart.app.wemother.pay.bean;

public class ArrivalTimeBean {

    private String code;
    private String message;
    private Data data;
    private boolean success;

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public Data getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public boolean getSuccess() {
        return success;
    }

    public static class Data {

        private long merchantId;
        private long storeId;
        private String orderCode;
        private String userMobile;
        private long userId;
        private String receiveTime;
        private String orderCreateTime;
        private String expectTimeOfArrival;
        private String timeoutFlag;
        private int status;
        private String statusStr;
        private String timeoutMinutes;
        private String couponThemeId;
        private String sendCouponStatus;
        private String sendTime;

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public long getStoreId() {
            return storeId;
        }

        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }

        public String getOrderCode() {
            return orderCode;
        }

        public void setUserMobile(String userMobile) {
            this.userMobile = userMobile;
        }

        public String getUserMobile() {
            return userMobile;
        }

        public void setUserId(long userId) {
            this.userId = userId;
        }

        public long getUserId() {
            return userId;
        }

        public void setReceiveTime(String receiveTime) {
            this.receiveTime = receiveTime;
        }

        public String getReceiveTime() {
            return receiveTime;
        }

        public void setOrderCreateTime(String orderCreateTime) {
            this.orderCreateTime = orderCreateTime;
        }

        public String getOrderCreateTime() {
            return orderCreateTime;
        }

        public void setExpectTimeOfArrival(String expectTimeOfArrival) {
            this.expectTimeOfArrival = expectTimeOfArrival;
        }

        public String getExpectTimeOfArrival() {
            return expectTimeOfArrival;
        }

        public void setTimeoutFlag(String timeoutFlag) {
            this.timeoutFlag = timeoutFlag;
        }

        public String getTimeoutFlag() {
            return timeoutFlag;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public int getStatus() {
            return status;
        }

        public void setStatusStr(String statusStr) {
            this.statusStr = statusStr;
        }

        public String getStatusStr() {
            return statusStr;
        }

        public void setTimeoutMinutes(String timeoutMinutes) {
            this.timeoutMinutes = timeoutMinutes;
        }

        public String getTimeoutMinutes() {
            return timeoutMinutes;
        }

        public void setCouponThemeId(String couponThemeId) {
            this.couponThemeId = couponThemeId;
        }

        public String getCouponThemeId() {
            return couponThemeId;
        }

        public void setSendCouponStatus(String sendCouponStatus) {
            this.sendCouponStatus = sendCouponStatus;
        }

        public String getSendCouponStatus() {
            return sendCouponStatus;
        }

        public void setSendTime(String sendTime) {
            this.sendTime = sendTime;
        }

        public String getSendTime() {
            return sendTime;
        }

    }

}