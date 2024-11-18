package com.yijiago.ecstore.platform.home.bean;

/**
 * 跳转参数
 */
public class Link {

    private String data;
    private String type;
    private boolean category;
    private String appData;
    private boolean status;
    private O2OLink O2O;
    private B2BLink B2B;
    private BBCLink BBC;
    private boolean showChoice;
    private boolean showYun;
    private int couponType;

    public boolean getShowYun() {
        return showYun;
    }

    public void setShowYun(boolean showYun) {
        this.showYun = showYun;
    }

    public int getCouponType() {
        return couponType;
    }

    public void setCouponType(int couponType) {
        this.couponType = couponType;
    }

    public boolean getShowChoice() {
        return showChoice;
    }

    public void setShowChoice(boolean showChoice) {
        this.showChoice = showChoice;
    }

    public void setO2O(O2OLink O2O) {
        this.O2O = O2O;
    }

    public O2OLink getO2O() {
        return O2O;
    }

    public void setB2B(B2BLink B2B) {
        this.B2B = B2B;
    }

    public B2BLink getB2B() {
        return B2B;
    }

    public void setBBC(BBCLink BBC) {
        this.BBC = BBC;
    }

    public BBCLink getBBC() {
        return BBC;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public void setCategory(boolean category) {
        this.category = category;
    }

    public boolean getCategory() {
        return category;
    }

    public void setAppData(String appData) {
        this.appData = appData;
    }

    public String getAppData() {
        return appData;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public boolean getStatus() {
        return status;
    }

    public static class O2OLink {
        private String data;
        private String appData;

        public void setData(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }

        public void setAppData(String appData) {
            this.appData = appData;
        }

        public String getAppData() {
            return appData;
        }
    }

    public static class B2BLink {
        private String data;
        private String appData;

        public void setData(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }

        public void setAppData(String appData) {
            this.appData = appData;
        }

        public String getAppData() {
            return appData;
        }
    }

    public static class BBCLink {
        private String data;
        private String appData;

        public void setData(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }

        public void setAppData(String appData) {
            this.appData = appData;
        }

        public String getAppData() {
            return appData;
        }
    }

}