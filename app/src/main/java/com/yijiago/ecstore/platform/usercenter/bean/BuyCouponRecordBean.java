package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.List;

public class BuyCouponRecordBean {

    private String code;
    private String message;
    private List<Data> data;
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

    public void setData(List<Data> data) {
        this.data = data;
    }
    public List<Data> getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

    public static class Data {

        private long id;
        private String rechargeTime;
        private String activityName;
        private String activityCode;
        private double paidAmt;
        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setRechargeTime(String rechargeTime) {
            this.rechargeTime = rechargeTime;
        }
        public String getRechargeTime() {
            return rechargeTime;
        }

        public void setActivityName(String activityName) {
            this.activityName = activityName;
        }
        public String getActivityName() {
            return activityName;
        }

        public void setActivityCode(String activityCode) {
            this.activityCode = activityCode;
        }
        public String getActivityCode() {
            return activityCode;
        }

        public void setPaidAmt(double paidAmt) {
            this.paidAmt = paidAmt;
        }
        public double getPaidAmt() {
            return paidAmt;
        }

    }

}
