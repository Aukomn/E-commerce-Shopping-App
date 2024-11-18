package com.yijiago.ecstore.platform.home.bean;

import java.util.List;

public class BirthdayBenefitsBean {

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

        private int themeId;
        private String bigImgurl;
        public void setThemeId(int themeId) {
            this.themeId = themeId;
        }
        public int getThemeId() {
            return themeId;
        }

        public void setBigImgurl(String bigImgurl) {
            this.bigImgurl = bigImgurl;
        }
        public String getBigImgurl() {
            return bigImgurl;
        }

    }

}
