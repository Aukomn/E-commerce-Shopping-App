package cn.walmart.app.wemorder.allorder.bean;

import android.text.TextUtils;
import android.util.ArrayMap;

import java.util.Map;

public class OrderReq {
    private final int itemsPerPage = 10;
    private int currentPage = 1;
    private final String flag = "fprsci";
    private String orderStatus = "";
    private final String excludeOrderSourceList = "17,7";
    private final String leaf = "4";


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
        params.put("leaf", 4);
        if(!TextUtils.isEmpty(orderStatus)){
            params.put("orderStatus", orderStatus);
        }
        params.put("excludeOrderSourceList", excludeOrderSourceList);
        return params;
    }

    @Override
    public String toString() {
        return "OrderReq{" +
                "itemsPerPage=" + itemsPerPage +
                ", currentPage=" + currentPage +
                ", flag='" + flag + '\'' +
                ", orderStatus='" + orderStatus + '\'' +
                ", excludeOrderSourceList='" + excludeOrderSourceList + '\'' +
                ", leaf='" + leaf + '\'' +
                '}';
    }
}
