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

        private Double latitude;

        private String latestUpdateTime;

        private String remark;

        private Object url;


        private String courierName;

        private String deliveryId;

        private Object arrivalTimeStr;

        private Object arrivalTime;

        private Integer distince;

        private String courierPhone;

        private String logisticsStatus;

        private Object riderDistanceStr;

        private Double longitude;

        private String deliveryLogoUrl;

        public String getDeliveryLogoUrl() {
            return deliveryLogoUrl;
        }

        public void setDeliveryLogoUrl(String deliveryLogoUrl) {
            this.deliveryLogoUrl = deliveryLogoUrl;
        }

        public String getDeliveryBusinessId() {
            return deliveryBusinessId;
        }

        public void setDeliveryBusinessId(String deliveryBusinessId) {
            this.deliveryBusinessId = deliveryBusinessId;
        }

        public Double getLatitude() {
            return latitude;
        }

        public void setLatitude(Double latitude) {
            this.latitude = latitude;
        }

        public String getLatestUpdateTime() {
            return latestUpdateTime;
        }

        public void setLatestUpdateTime(String latestUpdateTime) {
            this.latestUpdateTime = latestUpdateTime;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }

        public Object getUrl() {
            return url;
        }

        public void setUrl(Object url) {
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

        public Object getArrivalTimeStr() {
            return arrivalTimeStr;
        }

        public void setArrivalTimeStr(Object arrivalTimeStr) {
            this.arrivalTimeStr = arrivalTimeStr;
        }

        public Object getArrivalTime() {
            return arrivalTime;
        }

        public void setArrivalTime(Object arrivalTime) {
            this.arrivalTime = arrivalTime;
        }

        public Integer getDistince() {
            return distince;
        }

        public void setDistince(Integer distince) {
            this.distince = distince;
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

        public Object getRiderDistanceStr() {
            return riderDistanceStr;
        }

        public void setRiderDistanceStr(Object riderDistanceStr) {
            this.riderDistanceStr = riderDistanceStr;
        }

        public Double getLongitude() {
            return longitude;
        }

        public void setLongitude(Double longitude) {
            this.longitude = longitude;
        }
    }
}
