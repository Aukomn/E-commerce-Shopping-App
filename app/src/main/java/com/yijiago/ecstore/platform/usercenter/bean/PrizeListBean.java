package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.List;

public class PrizeListBean {

    private String code;
    private String message;
    private String errMsg;
    private Data data;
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

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }
    public String getStackTrace() {
        return stackTrace;
    }

    public static class PrizeCenterDetailVOS {

        private String activityName;
        private String effStartTime;
        private String effEndTime;
        private String exchangeAddress;
        private String awardsRefName;
        private String awardsRefPicUrl;
        private int status;
        private int awardsRefNum;
        private long awardsRefId;
        private long themeRefId;
        private int awardsLevel;
        private int id;
        private int themeType;
        public void setThemeType(int themeType) {
            this.themeType = themeType;
        }
        public int getThemeType() {
            return themeType;
        }
        public void setId(int id) {
            this.id = id;
        }
        public int getId() {
            return id;
        }
        public void setActivityName(String activityName) {
            this.activityName = activityName;
        }
        public String getActivityName() {
            return activityName;
        }

        public void setEffStartTime(String effStartTime) {
            this.effStartTime = effStartTime;
        }
        public String getEffStartTime() {
            return effStartTime;
        }

        public void setEffEndTime(String effEndTime) {
            this.effEndTime = effEndTime;
        }
        public String getEffEndTime() {
            return effEndTime;
        }

        public void setExchangeAddress(String exchangeAddress) {
            this.exchangeAddress = exchangeAddress;
        }
        public String getExchangeAddress() {
            return exchangeAddress;
        }

        public void setAwardsRefName(String awardsRefName) {
            this.awardsRefName = awardsRefName;
        }
        public String getAwardsRefName() {
            return awardsRefName;
        }

        public void setAwardsRefPicUrl(String awardsRefPicUrl) {
            this.awardsRefPicUrl = awardsRefPicUrl;
        }
        public String getAwardsRefPicUrl() {
            return awardsRefPicUrl;
        }

        public void setStatus(int status) {
            this.status = status;
        }
        public int getStatus() {
            return status;
        }

        public void setAwardsRefNum(int awardsRefNum) {
            this.awardsRefNum = awardsRefNum;
        }
        public int getAwardsRefNum() {
            return awardsRefNum;
        }

        public void setAwardsRefId(long awardsRefId) {
            this.awardsRefId = awardsRefId;
        }
        public long getAwardsRefId() {
            return awardsRefId;
        }

        public void setThemeRefId(long themeRefId) {
            this.themeRefId = themeRefId;
        }
        public long getThemeRefId() {
            return themeRefId;
        }

        public void setAwardsLevel(int awardsLevel) {
            this.awardsLevel = awardsLevel;
        }
        public int getAwardsLevel() {
            return awardsLevel;
        }

    }

    public static class ListObj {

        private String activityName;
        private String effStartTime;
        private String effEndTime;
        private List<PrizeCenterDetailVOS> prizeCenterDetailVOS;
        public void setActivityName(String activityName) {
            this.activityName = activityName;
        }
        public String getActivityName() {
            return activityName;
        }

        public void setEffStartTime(String effStartTime) {
            this.effStartTime = effStartTime;
        }
        public String getEffStartTime() {
            return effStartTime;
        }

        public void setEffEndTime(String effEndTime) {
            this.effEndTime = effEndTime;
        }
        public String getEffEndTime() {
            return effEndTime;
        }

        public void setPrizeCenterDetailVOS(List<PrizeCenterDetailVOS> prizeCenterDetailVOS) {
            this.prizeCenterDetailVOS = prizeCenterDetailVOS;
        }
        public List<PrizeCenterDetailVOS> getPrizeCenterDetailVOS() {
            return prizeCenterDetailVOS;
        }

    }

    public static class Data {

        private List<ListObj> listObj;
        private int total;
        public void setListObj(List<ListObj> listObj) {
            this.listObj = listObj;
        }
        public List<ListObj> getListObj() {
            return listObj;
        }

        public void setTotal(int total) {
            this.total = total;
        }
        public int getTotal() {
            return total;
        }

    }

}
