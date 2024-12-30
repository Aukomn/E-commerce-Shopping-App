package cn.walmart.app.wemother.pay.bean;

import java.util.List;

public class PromotionMsgBean {

    private String code;
    private List<Data> data;
    private String message;
    private boolean success;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setData(List<Data> data) {
        this.data = data;
    }
    public List<Data> getData() {
        return data;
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

    public static class Data {

        private String promotionMsg;
        private int paymentGateway;

        private String type;

        public void setType(String type) {
            this.type = type;
        }
        public String getType() {
            return type;
        }
        public void setPromotionMsg(String promotionMsg) {
            this.promotionMsg = promotionMsg;
        }
        public String getPromotionMsg() {
            return promotionMsg;
        }

        public void setPaymentGateway(int paymentGateway) {
            this.paymentGateway = paymentGateway;
        }
        public int getPaymentGateway() {
            return paymentGateway;
        }

    }

}
