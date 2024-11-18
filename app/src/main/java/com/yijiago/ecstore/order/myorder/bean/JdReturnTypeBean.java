package com.yijiago.ecstore.order.myorder.bean;

public class JdReturnTypeBean {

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

        private int returnType;
        public void setReturnType(int returnType) {
            this.returnType = returnType;
        }
        public int getReturnType() {
            return returnType;
        }

    }

}
