package cn.walmart.app.wemhome.bean;

import java.util.List;

public class HomepageStoreBean {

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

    public static class Data {

        private ExpressDeliveryStore expressDeliveryStore;
        private String halfDayDeliveryStore;
        private String citywideDeliveryStore;
        private String globalShoppingDeliveryStore;
        private List<DeliveryStoreList> deliveryStoreList;
        public void setExpressDeliveryStore(ExpressDeliveryStore expressDeliveryStore) {
            this.expressDeliveryStore = expressDeliveryStore;
        }
        public ExpressDeliveryStore getExpressDeliveryStore() {
            return expressDeliveryStore;
        }

        public void setHalfDayDeliveryStore(String halfDayDeliveryStore) {
            this.halfDayDeliveryStore = halfDayDeliveryStore;
        }
        public String getHalfDayDeliveryStore() {
            return halfDayDeliveryStore;
        }

        public void setCitywideDeliveryStore(String citywideDeliveryStore) {
            this.citywideDeliveryStore = citywideDeliveryStore;
        }
        public String getCitywideDeliveryStore() {
            return citywideDeliveryStore;
        }

        public void setGlobalShoppingDeliveryStore(String globalShoppingDeliveryStore) {
            this.globalShoppingDeliveryStore = globalShoppingDeliveryStore;
        }
        public String getGlobalShoppingDeliveryStore() {
            return globalShoppingDeliveryStore;
        }

        public void setDeliveryStoreList(List<DeliveryStoreList> deliveryStoreList) {
            this.deliveryStoreList = deliveryStoreList;
        }
        public List<DeliveryStoreList> getDeliveryStoreList() {
            return deliveryStoreList;
        }

    }

    public static class ExpressDeliveryStore {

        private long storeId;
        private long storeCoverageId;
        private int deliveryType;
        private double storeLatitude;
        private double storeLongitude;
        private int storeDistance;
        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }
        public long getStoreId() {
            return storeId;
        }

        public void setStoreCoverageId(long storeCoverageId) {
            this.storeCoverageId = storeCoverageId;
        }
        public long getStoreCoverageId() {
            return storeCoverageId;
        }

        public void setDeliveryType(int deliveryType) {
            this.deliveryType = deliveryType;
        }
        public int getDeliveryType() {
            return deliveryType;
        }

        public void setStoreLatitude(double storeLatitude) {
            this.storeLatitude = storeLatitude;
        }
        public double getStoreLatitude() {
            return storeLatitude;
        }

        public void setStoreLongitude(double storeLongitude) {
            this.storeLongitude = storeLongitude;
        }
        public double getStoreLongitude() {
            return storeLongitude;
        }

        public void setStoreDistance(int storeDistance) {
            this.storeDistance = storeDistance;
        }
        public int getStoreDistance() {
            return storeDistance;
        }

    }

    public static class DeliveryStoreList {

        private long storeId;
        private long storeCoverageId;
        private int deliveryType;
        private double storeLatitude;
        private double storeLongitude;
        private double storeDistance;
        private int walmartCode;
        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }
        public long getStoreId() {
            return storeId;
        }

        public void setStoreCoverageId(long storeCoverageId) {
            this.storeCoverageId = storeCoverageId;
        }
        public long getStoreCoverageId() {
            return storeCoverageId;
        }

        public void setDeliveryType(int deliveryType) {
            this.deliveryType = deliveryType;
        }
        public int getDeliveryType() {
            return deliveryType;
        }

        public void setStoreLatitude(double storeLatitude) {
            this.storeLatitude = storeLatitude;
        }
        public double getStoreLatitude() {
            return storeLatitude;
        }

        public void setStoreLongitude(double storeLongitude) {
            this.storeLongitude = storeLongitude;
        }
        public double getStoreLongitude() {
            return storeLongitude;
        }

        public void setStoreDistance(double storeDistance) {
            this.storeDistance = storeDistance;
        }
        public double getStoreDistance() {
            return storeDistance;
        }

        public int getWalmartCode() {
            return walmartCode;
        }

        public void setWalmartCode(int walmartCode) {
            this.walmartCode = walmartCode;
        }
    }

}
