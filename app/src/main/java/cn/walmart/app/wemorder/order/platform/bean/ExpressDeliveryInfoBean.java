package cn.walmart.app.wemorder.order.platform.bean;

public class ExpressDeliveryInfoBean {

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

        private String goodReceiverAddress;
        private String createTime;
        private String message;
        private String orderStatusStr;
        private String deliveryExpressNbr;
        private String goodReceiverMobile;
        private String deliveryCompanyId;

        private String goodReceiverUserName;

        public void setGoodReceiverUserName(String goodReceiverUserName) {
            this.goodReceiverUserName = goodReceiverUserName;
        }

        public String getGoodReceiverUserName() {
            return goodReceiverUserName;
        }

        public void setGoodReceiverAddress(String goodReceiverAddress) {
            this.goodReceiverAddress = goodReceiverAddress;
        }

        public String getGoodReceiverAddress() {
            return goodReceiverAddress;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setOrderStatusStr(String orderStatusStr) {
            this.orderStatusStr = orderStatusStr;
        }

        public String getOrderStatusStr() {
            return orderStatusStr;
        }

        public void setDeliveryExpressNbr(String deliveryExpressNbr) {
            this.deliveryExpressNbr = deliveryExpressNbr;
        }

        public String getDeliveryExpressNbr() {
            return deliveryExpressNbr;
        }

        public void setGoodReceiverMobile(String goodReceiverMobile) {
            this.goodReceiverMobile = goodReceiverMobile;
        }

        public String getGoodReceiverMobile() {
            return goodReceiverMobile;
        }

        public void setDeliveryCompanyId(String deliveryCompanyId) {
            this.deliveryCompanyId = deliveryCompanyId;
        }

        public String getDeliveryCompanyId() {
            return deliveryCompanyId;
        }

    }

    public static class ExpressDeliveryList {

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