package com.yijiago.ecstore.order.myorder.bean;

import android.util.ArrayMap;

import java.util.Map;

public class OrderReq {
    private int itemsPerPage = 10;
    private int currentPage = 1;
    private String flag = "fprsci";
    private String orderStatus = "";
    private String excludeOrderSourceList = "17,7";

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public void firstPage() {
        this.currentPage = 1;
    }

    public void nextPage() {
        this.currentPage++;
    }

    public int getCurrentPage(){
        return currentPage;
    }

    public Map<String, Object> getParams() {
        Map<String, Object> params = new ArrayMap<>();
        params.put("itemsPerPage", itemsPerPage);
        params.put("currentPage", currentPage);
        params.put("flag", flag);
        params.put("orderStatus", orderStatus);
        params.put("excludeOrderSourceList", excludeOrderSourceList);
        return params;
    }
}
