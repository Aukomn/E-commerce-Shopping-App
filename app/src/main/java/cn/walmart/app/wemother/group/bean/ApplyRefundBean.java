package cn.walmart.app.wemother.group.bean;

public class ApplyRefundBean {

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

        private String captainMobile;
        private String statusStr;
        private long userId;
        public void setCaptainMobile(String captainMobile) {
            this.captainMobile = captainMobile;
        }
        public String getCaptainMobile() {
            return captainMobile;
        }

        public void setStatusStr(String statusStr) {
            this.statusStr = statusStr;
        }
        public String getStatusStr() {
            return statusStr;
        }

        public void setUserId(long userId) {
            this.userId = userId;
        }
        public long getUserId() {
            return userId;
        }

    }

}