package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.List;

public class PartnerHeadListBean {

    private String code;
    private String message;
    private List<Data> data;
    private Integer total;
    private Integer totalPages;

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

    public List<Data> getData() {
        return data;
    }

    public void setData(List<Data> data) {
        this.data = data;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }

    public static class Data {
        private String captainMobile;
        private String orderNumber;
        private double orderAmount;

        public String getCaptainMobile() {
            return captainMobile;
        }

        public void setCaptainMobile(String captainMobile) {
            this.captainMobile = captainMobile;
        }

        public String getOrderNumber() {
            return orderNumber;
        }

        public void setOrderNumber(String orderNumber) {
            this.orderNumber = orderNumber;
        }

        public double getOrderAmount() {
            return orderAmount;
        }

        public void setOrderAmount(double orderAmount) {
            this.orderAmount = orderAmount;
        }
    }
}
