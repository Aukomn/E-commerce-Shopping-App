package com.yijiago.ecstore.platform.goods.bean;

public class StockStateBean {

    private String code;
    private String message;
    private boolean data;
    private String trace;
    private String errorMessage;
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

    public void setData(boolean data) {
        this.data = data;
    }
    public boolean getData() {
        return data;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }
    public String getTrace() {
        return trace;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    public String getErrorMessage() {
        return errorMessage;
    }

}