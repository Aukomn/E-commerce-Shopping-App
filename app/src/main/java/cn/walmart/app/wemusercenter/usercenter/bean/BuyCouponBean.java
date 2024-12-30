package cn.walmart.app.wemusercenter.usercenter.bean;

import java.util.List;

/**
 * Copyright 2024 bejson.com
 */
public class BuyCouponBean {

    private String code;
    private String message;
    private String errMsg;
    private List<Data> data;
    private String stackTrace;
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

    public void setErrMsg(String errMsg) {
        this.errMsg = errMsg;
    }
    public String getErrMsg() {
        return errMsg;
    }

    public void setData(List<Data> data) {
        this.data = data;
    }
    public List<Data> getData() {
        return data;
    }

    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }
    public String getStackTrace() {
        return stackTrace;
    }

    public static class Data {

        private String activityDesc;
        private String activityImg;
        private double threshold;
        private long activityId;
        private String activityCode;
        private String activityName;
        public void setActivityDesc(String activityDesc) {
            this.activityDesc = activityDesc;
        }
        public String getActivityDesc() {
            return activityDesc;
        }

        public void setActivityImg(String activityImg) {
            this.activityImg = activityImg;
        }
        public String getActivityImg() {
            return activityImg;
        }

        public void setThreshold(double threshold) {
            this.threshold = threshold;
        }
        public double getThreshold() {
            return threshold;
        }

        public void setActivityId(long activityId) {
            this.activityId = activityId;
        }
        public long getActivityId() {
            return activityId;
        }

        public void setActivityCode(String activityCode) {
            this.activityCode = activityCode;
        }
        public String getActivityCode() {
            return activityCode;
        }

        public void setActivityName(String activityName) {
            this.activityName = activityName;
        }
        public String getActivityName() {
            return activityName;
        }

    }

}
