package com.yijiago.ecstore.platform.usercenter.bean;

import java.io.Serializable;
import java.util.List;

public class CollectionShopBean implements Serializable{

    private String code;
    private Data data;
    private String fullStackTrace;
    private String message;
    private boolean success;
    private String total;
    private String trace;
    private String ut;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public void setFullStackTrace(String fullStackTrace) {
        this.fullStackTrace = fullStackTrace;
    }
    public String getFullStackTrace() {
        return fullStackTrace;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

    public void setTotal(String total) {
        this.total = total;
    }
    public String getTotal() {
        return total;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }
    public String getTrace() {
        return trace;
    }

    public void setUt(String ut) {
        this.ut = ut;
    }
    public String getUt() {
        return ut;
    }

    public static class ListObj implements Serializable{


        private String cityCode;
        private String contactMobile;
        private String createDateStr;
        private String detailAddress;
        private int favoriteNum;
        private String latitude;
        private String logoUrl;
        private String longitude;
        private ProductOperateTypeBean productOperateType;
        private long storeId;
        private String storeName;
        private String merchantRate;//店铺评分

        public String getCreateDateStr() {
            return createDateStr;
        }

        public void setCreateDateStr(String createDateStr) {
            this.createDateStr = createDateStr;
        }

        public String getDetailAddress() {
            return detailAddress;
        }

        public void setDetailAddress(String detailAddress) {
            this.detailAddress = detailAddress;
        }

        public int getFavoriteNum() {
            return favoriteNum;
        }

        public void setFavoriteNum(int favoriteNum) {
            this.favoriteNum = favoriteNum;
        }

        public String getLatitude() {
            return latitude;
        }

        public void setLatitude(String latitude) {
            this.latitude = latitude;
        }

        public String getLogoUrl() {
            return logoUrl;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }

        public String getLongitude() {
            return longitude;
        }

        public void setLongitude(String longitude) {
            this.longitude = longitude;
        }

        public ProductOperateTypeBean getProductOperateType() {
            return productOperateType;
        }

        public void setProductOperateType(ProductOperateTypeBean productOperateType) {
            this.productOperateType = productOperateType;
        }

        public long getStoreId() {
            return storeId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public String getMerchantRate() {
            return merchantRate;
        }

        public void setMerchantRate(String merchantRate) {
            this.merchantRate = merchantRate;
        }

        public static class ProductOperateTypeBean {
            private String iconText;
            private int operateType;

            public String getIconText() {
                return iconText;
            }

            public void setIconText(String iconText) {
                this.iconText = iconText;
            }

            public int getOperateType() {
                return operateType;
            }

            public void setOperateType(int operateType) {
                this.operateType = operateType;
            }
        }


    }


    public static class Data implements Serializable{

        private List<ListObj> listObj;
        private int total;
        public void setListObj(List<ListObj> listObj) {
            this.listObj = listObj;
        }
        public List<ListObj> getListObj() {
            return listObj;
        }

        public void setTotal(int total) {
            this.total = total;
        }
        public int getTotal() {
            return total;
        }

    }

}