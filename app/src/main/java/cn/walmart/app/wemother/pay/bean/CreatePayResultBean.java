package cn.walmart.app.wemother.pay.bean;

public class CreatePayResultBean {

    private int paymentAmount;
    private long paymentConfigId;
    private PaymentMessage paymentMessage;
    public void setPaymentAmount(int paymentAmount) {
        this.paymentAmount = paymentAmount;
    }
    public int getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentConfigId(long paymentConfigId) {
        this.paymentConfigId = paymentConfigId;
    }
    public long getPaymentConfigId() {
        return paymentConfigId;
    }

    public void setPaymentMessage(PaymentMessage paymentMessage) {
        this.paymentMessage = paymentMessage;
    }
    public PaymentMessage getPaymentMessage() {
        return paymentMessage;
    }

    public class PaymentMessage {

        private String od;
        public void setOd(String od) {
            this.od = od;
        }
        public String getOd() {
            return od;
        }

    }

}
