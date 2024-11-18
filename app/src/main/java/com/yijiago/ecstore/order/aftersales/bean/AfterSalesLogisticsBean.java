/**
 * Copyright 2020 bejson.com
 */
package com.yijiago.ecstore.order.aftersales.bean;


public class AfterSalesLogisticsBean {

    private String time;
    private String ftime;
    private String context;
    public void setTime(String time) {
        this.time = time;
    }
    public String getTime() {
        return time;
    }

    public void setFtime(String ftime) {
        this.ftime = ftime;
    }
    public String getFtime() {
        return ftime;
    }

    public void setContext(String context) {
        this.context = context;
    }
    public String getContext() {
        return context;
    }

}