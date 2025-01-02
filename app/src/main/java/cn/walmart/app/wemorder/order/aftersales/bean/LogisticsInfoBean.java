/**
 * Copyright 2020 bejson.com
 */
package cn.walmart.app.wemorder.order.aftersales.bean;

import java.util.List;

public class LogisticsInfoBean {

    private OrderInfo orderInfo;
    private List<OrderMessageList> orderMessageList;
    public void setOrderInfo(OrderInfo orderInfo) {
        this.orderInfo = orderInfo;
    }
    public OrderInfo getOrderInfo() {
        return orderInfo;
    }

    public void setOrderMessageList(List<OrderMessageList> orderMessageList) {
        this.orderMessageList = orderMessageList;
    }
    public List<OrderMessageList> getOrderMessageList() {
        return orderMessageList;
    }

    public static class ProductList {

        private long mpId;
        private String name;
        private String picUrl;
        private String propertyTags;
        private int num;
        public void setMpId(long mpId) {
            this.mpId = mpId;
        }
        public long getMpId() {
            return mpId;
        }

        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }
        public String getPicUrl() {
            return picUrl;
        }

        public void setPropertyTags(String propertyTags) {
            this.propertyTags = propertyTags;
        }
        public String getPropertyTags() {
            return propertyTags;
        }

        public void setNum(int num) {
            this.num = num;
        }
        public int getNum() {
            return num;
        }

    }

    public static class OrderInfo {

        private String orderId;
        private String orderStatus;
        private String orderStatusName;
        private int deliveryMode;
        private String deliverName;
        private String deliverMobile;
        private String distributors;
        private String trackingNumber;
        private int packageStatus;
        private String packageStatusName;
        private int mpCount;
        private List<ProductList> productList;
        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }
        public String getOrderId() {
            return orderId;
        }

        public void setOrderStatus(String orderStatus) {
            this.orderStatus = orderStatus;
        }
        public String getOrderStatus() {
            return orderStatus;
        }

        public void setOrderStatusName(String orderStatusName) {
            this.orderStatusName = orderStatusName;
        }
        public String getOrderStatusName() {
            return orderStatusName;
        }

        public void setDeliveryMode(int deliveryMode) {
            this.deliveryMode = deliveryMode;
        }
        public int getDeliveryMode() {
            return deliveryMode;
        }

        public void setDeliverName(String deliverName) {
            this.deliverName = deliverName;
        }
        public String getDeliverName() {
            return deliverName;
        }

        public void setDeliverMobile(String deliverMobile) {
            this.deliverMobile = deliverMobile;
        }
        public String getDeliverMobile() {
            return deliverMobile;
        }

        public void setDistributors(String distributors) {
            this.distributors = distributors;
        }
        public String getDistributors() {
            return distributors;
        }

        public void setTrackingNumber(String trackingNumber) {
            this.trackingNumber = trackingNumber;
        }
        public String getTrackingNumber() {
            return trackingNumber;
        }

        public void setPackageStatus(int packageStatus) {
            this.packageStatus = packageStatus;
        }
        public int getPackageStatus() {
            return packageStatus;
        }

        public void setPackageStatusName(String packageStatusName) {
            this.packageStatusName = packageStatusName;
        }
        public String getPackageStatusName() {
            return packageStatusName;
        }

        public void setMpCount(int mpCount) {
            this.mpCount = mpCount;
        }
        public int getMpCount() {
            return mpCount;
        }

        public void setProductList(List<ProductList> productList) {
            this.productList = productList;
        }
        public List<ProductList> getProductList() {
            return productList;
        }

    }

    public static class OrderMessageList {

        private String message;
        private String createTime;
        public void setMessage(String message) {
            this.message = message;
        }
        public String getMessage() {
            return message;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }
        public String getCreateTime() {
            return createTime;
        }

    }

}