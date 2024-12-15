package cn.walmart.app.order.aftersales.bean;


public class LogisticInfoBean {

    private String code;

    private String message;
 
    private DataDTO data;
 
    private Boolean success;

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

    public DataDTO getData() {
        return data;
    }

    public void setData(DataDTO data) {
        this.data = data;
    }

    public Boolean isSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }
 
    public static class DataDTO {
 
        private String deliveryBusinessId;
    
        private String latitude;
 
        private String url;
      
        private String courierName;
 
        private String deliveryId;
 
        private String arrivalTimeStr;
 
        private String deliveryCompanyName;
   
        private String deliveryCompanyPhone;
 
        private String arrivalTime;
 
        private String deliveryLogoUrl;
 
        private String courierPhone;
 
        private String logisticsStatus;
 
        private String riderDistanceStr;
 
        private String longitude;
        private String extField7;
        private String extField8;


        public String getExtField7() {
            return extField7;
        }

        public void setExtField7(String extField7) {
            this.extField7 = extField7;
        }

        public String getExtField8() {
            return extField8;
        }

        public void setExtField8(String extField8) {
            this.extField8 = extField8;
        }

        public String getDeliveryBusinessId() {
            return deliveryBusinessId;
        }

        public void setDeliveryBusinessId(String deliveryBusinessId) {
            this.deliveryBusinessId = deliveryBusinessId;
        }

        public String getLatitude() {
            return latitude;
        }

        public void setLatitude(String latitude) {
            this.latitude = latitude;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getCourierName() {
            return courierName;
        }

        public void setCourierName(String courierName) {
            this.courierName = courierName;
        }

        public String getDeliveryId() {
            return deliveryId;
        }

        public void setDeliveryId(String deliveryId) {
            this.deliveryId = deliveryId;
        }

        public String getArrivalTimeStr() {
            return arrivalTimeStr;
        }

        public void setArrivalTimeStr(String arrivalTimeStr) {
            this.arrivalTimeStr = arrivalTimeStr;
        }

        public String getDeliveryCompanyName() {
            return deliveryCompanyName;
        }

        public void setDeliveryCompanyName(String deliveryCompanyName) {
            this.deliveryCompanyName = deliveryCompanyName;
        }

        public String getDeliveryCompanyPhone() {
            return deliveryCompanyPhone;
        }

        public void setDeliveryCompanyPhone(String deliveryCompanyPhone) {
            this.deliveryCompanyPhone = deliveryCompanyPhone;
        }

        public String getArrivalTime() {
            return arrivalTime;
        }

        public void setArrivalTime(String arrivalTime) {
            this.arrivalTime = arrivalTime;
        }

        public String getDeliveryLogoUrl() {
            return deliveryLogoUrl;
        }

        public void setDeliveryLogoUrl(String deliveryLogoUrl) {
            this.deliveryLogoUrl = deliveryLogoUrl;
        }

        public String getCourierPhone() {
            return courierPhone;
        }

        public void setCourierPhone(String courierPhone) {
            this.courierPhone = courierPhone;
        }

        public String getLogisticsStatus() {
            return logisticsStatus;
        }

        public void setLogisticsStatus(String logisticsStatus) {
            this.logisticsStatus = logisticsStatus;
        }

        public String getRiderDistanceStr() {
            return riderDistanceStr;
        }

        public void setRiderDistanceStr(String riderDistanceStr) {
            this.riderDistanceStr = riderDistanceStr;
        }

        public String getLongitude() {
            return longitude;
        }

        public void setLongitude(String longitude) {
            this.longitude = longitude;
        }
    }
}
