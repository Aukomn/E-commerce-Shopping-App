/**
 * Copyright 2020 bejson.com
 */
package cn.walmart.app.wemorder.order.aftersales.bean;


public class AfterSalesResultBean1 {

    public Data data;
    private String code;
    private String message;
    private boolean success;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }


    public boolean getSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }


    public static class Data {
        public String returnAmount;
    }

}