/**
 * Copyright 2020 bejson.com
 */
package cn.walmart.app.wemother.login.bean;

public class LoginUTBean {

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

        private String ut;
        private boolean isNew;
        private String message;

        public void setUt(String ut) {
            this.ut = ut;
        }

        public String getUt() {
            return ut;
        }

        public void setIsNew(boolean isNew) {
            this.isNew = isNew;
        }

        public boolean getIsNew() {
            return isNew;
        }

        public boolean isNew() {
            return isNew;
        }

        public void setNew(boolean aNew) {
            isNew = aNew;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

}