package com.yijiago.ecstore.platform.usercenter.bean;

public class PartnerUserDataBean {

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

        private int inviteCount;
        private int percent;
        private int itemCount;
        public void setInviteCount(int inviteCount) {
            this.inviteCount = inviteCount;
        }
        public int getInviteCount() {
            return inviteCount;
        }

        public void setPercent(int percent) {
            this.percent = percent;
        }
        public int getPercent() {
            return percent;
        }

        public void setItemCount(int itemCount) {
            this.itemCount = itemCount;
        }
        public int getItemCount() {
            return itemCount;
        }

    }

}