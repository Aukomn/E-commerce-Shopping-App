package com.yijiago.ecstore.platform.goods.bean;

import java.util.List;

public class ProductStatusBean {

    private String code;
    private String message;
    private List<Data> data;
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

    public void setData(List<Data> data) {
        this.data = data;
    }
    public List<Data> getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

    public static class Data {

        private long id;
        private long selectionId;
        private String selectionCode;
        private String productStatus;
        private String timeStr;
        private String productStartTime;
        private String productEndTime;
        private int minPurchaserTurn;//起订量开关：0-关，1-开
        private int multiple;//是否倍量：0-否，1-是
        private int minPurchaseQty;//起订量

        public void setMinPurchaserTurn(int minPurchaserTurn) {
            this.minPurchaserTurn = minPurchaserTurn;
        }

        public int getMinPurchaserTurn() {
            return minPurchaserTurn;
        }

        public void setMultiple(int multiple) {
            this.multiple = multiple;
        }

        public int getMultiple() {
            return multiple;
        }

        public void setMinPurchaseQty(int minPurchaseQty) {
            this.minPurchaseQty = minPurchaseQty;
        }

        public int getMinPurchaseQty() {
            return minPurchaseQty;
        }
        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setSelectionId(long selectionId) {
            this.selectionId = selectionId;
        }
        public long getSelectionId() {
            return selectionId;
        }

        public void setSelectionCode(String selectionCode) {
            this.selectionCode = selectionCode;
        }
        public String getSelectionCode() {
            return selectionCode;
        }

        public void setProductStatus(String productStatus) {
            this.productStatus = productStatus;
        }
        public String getProductStatus() {
            return productStatus;
        }

        public void setTimeStr(String timeStr) {
            this.timeStr = timeStr;
        }
        public String getTimeStr() {
            return timeStr;
        }

        public void setProductStartTime(String productStartTime) {
            this.productStartTime = productStartTime;
        }
        public String getProductStartTime() {
            return productStartTime;
        }

        public void setProductEndTime(String productEndTime) {
            this.productEndTime = productEndTime;
        }
        public String getProductEndTime() {
            return productEndTime;
        }

    }

}
