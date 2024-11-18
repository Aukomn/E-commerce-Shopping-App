/**
 * Copyright 2020 bejson.com
 */
package com.yijiago.ecstore.order.aftersales.bean;


import java.util.Arrays;
import java.util.List;

public class AfterSalesResultBean {

    private String code;
    private String message;
    private List<String> data;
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

    public void setData(List<String> data) {
        this.data = data;
    }
    public List<String> getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

}