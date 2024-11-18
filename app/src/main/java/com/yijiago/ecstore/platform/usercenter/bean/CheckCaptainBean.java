package com.yijiago.ecstore.platform.usercenter.bean;

public class CheckCaptainBean {


    /**
     * code : 0
     * message : 成功
     * data : {"captainUserid":2106220000005567,"id":2106300000018571,"selfStationId":2106300000018572,"self":true}
     * success : true
     */

    private String code;
    private String message;
    private DataBean data;
    private boolean success;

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

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public static class DataBean {
        /**
         * captainUserid : 2106220000005567
         * id : 2106300000018571
         * selfStationId : 2106300000018572
         * self : true
         */

        private String captainUserid;
        private String id;
        private String selfStationId;//没有自提点id的时候 个人中心首页 收货管理 自提管理不显示
        private boolean self;
        private String captainName;
        private int sign;

        private int cityPartner;

        private String partnerId;

        public String getPartnerId() {
            return partnerId;
        }

        public void setPartnerId(String partnerId) {
            this.partnerId = partnerId;
        }

        public int getCityPartner() {
            return cityPartner;
        }

        public void setCityPartner(int cityPartner) {
            this.cityPartner = cityPartner;
        }

        public int getSign() {
            return sign;
        }

        public void setSign(int sign) {
            this.sign = sign;
        }

        public String getCaptainUserid() {
            return captainUserid;
        }

        public void setCaptainUserid(String captainUserid) {
            this.captainUserid = captainUserid;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getSelfStationId() {
            return selfStationId;
        }

        public void setSelfStationId(String selfStationId) {
            this.selfStationId = selfStationId;
        }

        public boolean isSelf() {
            return self;
        }

        public void setSelf(boolean self) {
            this.self = self;
        }

        public String getCaptainName() {
            return captainName;
        }

        public void setCaptainName(String captainName) {
            this.captainName = captainName;
        }
    }
}