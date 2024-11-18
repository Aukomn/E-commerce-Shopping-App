package com.yijiago.ecstore.platform.goods.bean;

import java.util.List;

public class LimitNumBean {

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
        private long hermesId;
        private long selectionId;
        private String limitType;
        private String limitRef;
        private String limitCode;
        private String limitName;
        private String saleCount;
        private int limitCount;
        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setHermesId(long hermesId) {
            this.hermesId = hermesId;
        }
        public long getHermesId() {
            return hermesId;
        }

        public void setSelectionId(long selectionId) {
            this.selectionId = selectionId;
        }
        public long getSelectionId() {
            return selectionId;
        }

        public void setLimitType(String limitType) {
            this.limitType = limitType;
        }
        public String getLimitType() {
            return limitType;
        }

        public void setLimitRef(String limitRef) {
            this.limitRef = limitRef;
        }
        public String getLimitRef() {
            return limitRef;
        }

        public void setLimitCode(String limitCode) {
            this.limitCode = limitCode;
        }
        public String getLimitCode() {
            return limitCode;
        }

        public void setLimitName(String limitName) {
            this.limitName = limitName;
        }
        public String getLimitName() {
            return limitName;
        }

        public void setSaleCount(String saleCount) {
            this.saleCount = saleCount;
        }
        public String getSaleCount() {
            return saleCount;
        }

        public void setLimitCount(int limitCount) {
            this.limitCount = limitCount;
        }
        public int getLimitCount() {
            return limitCount;
        }

    }

}
