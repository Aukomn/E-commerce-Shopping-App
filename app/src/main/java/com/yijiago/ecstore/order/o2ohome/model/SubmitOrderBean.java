package com.yijiago.ecstore.order.o2ohome.model;

import com.yijiago.ecstore.bean.Result2;

import java.util.List;

public class SubmitOrderBean {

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

    public static class PointShare {

        private String point;
        private int usedMoney;
        private int usedPoint;
        public void setPoint(String point) {
            this.point = point;
        }
        public String getPoint() {
            return point;
        }

        public void setUsedMoney(int usedMoney) {
            this.usedMoney = usedMoney;
        }
        public int getUsedMoney() {
            return usedMoney;
        }

        public void setUsedPoint(int usedPoint) {
            this.usedPoint = usedPoint;
        }
        public int getUsedPoint() {
            return usedPoint;
        }

    }

    public static class ProductList {

        private int productType;
        private String productCode;
        private String productName;
        private long mpId;
        private long storeMpId;
        private double productItemAmount;
        private int productItemNum;
        private double productPriceSale;
        private String barCode;
        public void setProductType(int productType) {
            this.productType = productType;
        }
        public int getProductType() {
            return productType;
        }

        public void setProductCode(String productCode) {
            this.productCode = productCode;
        }
        public String getProductCode() {
            return productCode;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }
        public String getProductName() {
            return productName;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }
        public long getMpId() {
            return mpId;
        }

        public void setStoreMpId(long storeMpId) {
            this.storeMpId = storeMpId;
        }
        public long getStoreMpId() {
            return storeMpId;
        }

        public void setProductItemAmount(double productItemAmount) {
            this.productItemAmount = productItemAmount;
        }
        public double getProductItemAmount() {
            return productItemAmount;
        }

        public void setProductItemNum(int productItemNum) {
            this.productItemNum = productItemNum;
        }
        public int getProductItemNum() {
            return productItemNum;
        }

        public void setProductPriceSale(double productPriceSale) {
            this.productPriceSale = productPriceSale;
        }
        public double getProductPriceSale() {
            return productPriceSale;
        }

        public void setBarCode(String barCode) {
            this.barCode = barCode;
        }
        public String getBarCode() {
            return barCode;
        }

    }
    public static class SubOrderList {

        private String orderCode;
        private String orderCreateTime;
        private long merchantId;
        private String merchantName;
        private long userId;
        private String mobile;
        private double orderAmount;
        private int actualPayAmount;
        private int reducedAmount;
        private List<ProductList> productList;
        private int giftCardAmount;
        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }
        public String getOrderCode() {
            return orderCode;
        }

        public void setOrderCreateTime(String orderCreateTime) {
            this.orderCreateTime = orderCreateTime;
        }
        public String getOrderCreateTime() {
            return orderCreateTime;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }
        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }
        public String getMerchantName() {
            return merchantName;
        }

        public void setUserId(long userId) {
            this.userId = userId;
        }
        public long getUserId() {
            return userId;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }
        public String getMobile() {
            return mobile;
        }

        public void setOrderAmount(double orderAmount) {
            this.orderAmount = orderAmount;
        }
        public double getOrderAmount() {
            return orderAmount;
        }

        public void setActualPayAmount(int actualPayAmount) {
            this.actualPayAmount = actualPayAmount;
        }
        public int getActualPayAmount() {
            return actualPayAmount;
        }

        public void setReducedAmount(int reducedAmount) {
            this.reducedAmount = reducedAmount;
        }
        public int getReducedAmount() {
            return reducedAmount;
        }

        public void setProductList(List<ProductList> productList) {
            this.productList = productList;
        }
        public List<ProductList> getProductList() {
            return productList;
        }

        public void setGiftCardAmount(int giftCardAmount) {
            this.giftCardAmount = giftCardAmount;
        }
        public int getGiftCardAmount() {
            return giftCardAmount;
        }

    }

    public static class Data {

        private String orderCode;
        private double orderAmount;
        private double actualPayAmount;
        private int reducedAmount;
        private int orderWebStatus;
        private int orderPaymentStatus;
        private int orderGivePoints;
        private double totalAmount;
        private int giftCardAmount;
        private int couponShare;
        private PointShare pointShare;
        private List<SubOrderList> subOrderList;
        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }
        public String getOrderCode() {
            return orderCode;
        }

        public void setOrderAmount(double orderAmount) {
            this.orderAmount = orderAmount;
        }
        public double getOrderAmount() {
            return orderAmount;
        }

        public void setActualPayAmount(double actualPayAmount) {
            this.actualPayAmount = actualPayAmount;
        }
        public double getActualPayAmount() {
            return actualPayAmount;
        }

        public void setReducedAmount(int reducedAmount) {
            this.reducedAmount = reducedAmount;
        }
        public int getReducedAmount() {
            return reducedAmount;
        }

        public void setOrderWebStatus(int orderWebStatus) {
            this.orderWebStatus = orderWebStatus;
        }
        public int getOrderWebStatus() {
            return orderWebStatus;
        }

        public void setOrderPaymentStatus(int orderPaymentStatus) {
            this.orderPaymentStatus = orderPaymentStatus;
        }
        public int getOrderPaymentStatus() {
            return orderPaymentStatus;
        }

        public void setOrderGivePoints(int orderGivePoints) {
            this.orderGivePoints = orderGivePoints;
        }
        public int getOrderGivePoints() {
            return orderGivePoints;
        }

        public void setTotalAmount(double totalAmount) {
            this.totalAmount = totalAmount;
        }
        public double getTotalAmount() {
            return totalAmount;
        }

        public void setGiftCardAmount(int giftCardAmount) {
            this.giftCardAmount = giftCardAmount;
        }
        public int getGiftCardAmount() {
            return giftCardAmount;
        }

        public void setCouponShare(int couponShare) {
            this.couponShare = couponShare;
        }
        public int getCouponShare() {
            return couponShare;
        }

        public void setPointShare(PointShare pointShare) {
            this.pointShare = pointShare;
        }
        public PointShare getPointShare() {
            return pointShare;
        }

        public void setSubOrderList(List<SubOrderList> subOrderList) {
            this.subOrderList = subOrderList;
        }
        public List<SubOrderList> getSubOrderList() {
            return subOrderList;
        }

    }

}
