package cn.walmart.app.wemorder.order.platform.bean;


public class DeliveryAddressBean {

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

        private String consigneeAddress;
        private String consigneeMobile;
        private String consigneeName;
        private String orderCode;
        private String returnCode;
        private long soReturnId;
        public void setConsigneeAddress(String consigneeAddress) {
            this.consigneeAddress = consigneeAddress;
        }
        public String getConsigneeAddress() {
            return consigneeAddress;
        }

        public void setConsigneeMobile(String consigneeMobile) {
            this.consigneeMobile = consigneeMobile;
        }
        public String getConsigneeMobile() {
            return consigneeMobile;
        }

        public void setConsigneeName(String consigneeName) {
            this.consigneeName = consigneeName;
        }
        public String getConsigneeName() {
            return consigneeName;
        }

        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }
        public String getOrderCode() {
            return orderCode;
        }

        public void setReturnCode(String returnCode) {
            this.returnCode = returnCode;
        }
        public String getReturnCode() {
            return returnCode;
        }

        public void setSoReturnId(long soReturnId) {
            this.soReturnId = soReturnId;
        }
        public long getSoReturnId() {
            return soReturnId;
        }

    }

}
