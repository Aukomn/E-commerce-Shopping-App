package com.yijiago.ecstore.activities.bean;

public class LuckDrawBean {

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

    public static class AwardsVO {

        private long id;
        private String awardsId;
        private long awardsRefId;
        private String awardsName;
        private int awardsType;
        private int awardsNum;
        private int level;
        private String picUrl;
        private String validityDateFrom;
        private String validityDateFromStr;
        private String validityDateTo;
        private String validityDateToStr;
        private String receiveType;
        private String popTips;
        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setAwardsId(String awardsId) {
            this.awardsId = awardsId;
        }
        public String getAwardsId() {
            return awardsId;
        }

        public void setAwardsRefId(long awardsRefId) {
            this.awardsRefId = awardsRefId;
        }
        public long getAwardsRefId() {
            return awardsRefId;
        }

        public void setAwardsName(String awardsName) {
            this.awardsName = awardsName;
        }
        public String getAwardsName() {
            return awardsName;
        }

        public void setAwardsType(int awardsType) {
            this.awardsType = awardsType;
        }
        public int getAwardsType() {
            return awardsType;
        }

        public void setAwardsNum(int awardsNum) {
            this.awardsNum = awardsNum;
        }
        public int getAwardsNum() {
            return awardsNum;
        }

        public void setLevel(int level) {
            this.level = level;
        }
        public int getLevel() {
            return level;
        }

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }
        public String getPicUrl() {
            return picUrl;
        }

        public void setValidityDateFrom(String validityDateFrom) {
            this.validityDateFrom = validityDateFrom;
        }
        public String getValidityDateFrom() {
            return validityDateFrom;
        }

        public void setValidityDateFromStr(String validityDateFromStr) {
            this.validityDateFromStr = validityDateFromStr;
        }
        public String getValidityDateFromStr() {
            return validityDateFromStr;
        }

        public void setValidityDateTo(String validityDateTo) {
            this.validityDateTo = validityDateTo;
        }
        public String getValidityDateTo() {
            return validityDateTo;
        }

        public void setValidityDateToStr(String validityDateToStr) {
            this.validityDateToStr = validityDateToStr;
        }
        public String getValidityDateToStr() {
            return validityDateToStr;
        }

        public void setReceiveType(String receiveType) {
            this.receiveType = receiveType;
        }
        public String getReceiveType() {
            return receiveType;
        }

        public void setPopTips(String popTips) {
            this.popTips = popTips;
        }
        public String getPopTips() {
            return popTips;
        }

    }

    public static class Data {

        private long themeId;
        private int drawResultCode;
        private String drawResultDesc;
        private String receiveRecordId;
        private AwardsVO awardsVO;
        private boolean freeDraw;
        public void setThemeId(long themeId) {
            this.themeId = themeId;
        }
        public long getThemeId() {
            return themeId;
        }

        public void setDrawResultCode(int drawResultCode) {
            this.drawResultCode = drawResultCode;
        }
        public int getDrawResultCode() {
            return drawResultCode;
        }

        public void setDrawResultDesc(String drawResultDesc) {
            this.drawResultDesc = drawResultDesc;
        }
        public String getDrawResultDesc() {
            return drawResultDesc;
        }

        public void setReceiveRecordId(String receiveRecordId) {
            this.receiveRecordId = receiveRecordId;
        }
        public String getReceiveRecordId() {
            return receiveRecordId;
        }

        public void setAwardsVO(AwardsVO awardsVO) {
            this.awardsVO = awardsVO;
        }
        public AwardsVO getAwardsVO() {
            return awardsVO;
        }

        public void setFreeDraw(boolean freeDraw) {
            this.freeDraw = freeDraw;
        }
        public boolean getFreeDraw() {
            return freeDraw;
        }

    }

}
