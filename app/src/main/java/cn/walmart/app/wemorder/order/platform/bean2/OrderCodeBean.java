package cn.walmart.app.wemorder.order.platform.bean2;

/**
 * 订单号bean
 */
public class OrderCodeBean {
    /**
     * {
     * "amount": 35.01,
     * "isPaid": 0,
     * "orderCode": "210703689140997468",
     * "orderPaymentType": 1,
     * "payConfigId": 1,
     * "userId": 2106260000016468
     * }
     */
    private double amount;
    private int isPaid;
    private String orderCode;
    private int orderPaymentType;
    private int payConfigId;
    private long userId;

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }

    public void setIsPaid(int isPaid) {
        this.isPaid = isPaid;
    }

    public int getIsPaid() {
        return isPaid;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderPaymentType(int orderPaymentType) {
        this.orderPaymentType = orderPaymentType;
    }

    public int getOrderPaymentType() {
        return orderPaymentType;
    }

    public void setPayConfigId(int payConfigId) {
        this.payConfigId = payConfigId;
    }

    public int getPayConfigId() {
        return payConfigId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getUserId() {
        return userId;
    }

}