package cn.walmart.app.wemusercenter.usercenter.bean;

public class RechargeListBean {

    private String batchNo;
    private int changeAmt;
    private String createTime;
    private double money;
    private String no;
    private String orderCode;
    private String orderCodeInner;
    private int orderType;
    private int paidAmt;
    private int payStatus;
    private String paymentGateway;
    private int promotionAmount;
    private String promotionId;
    private String receivableAmt;
    private String rechargeTime;

    public String rechargeStatus(int status){
        switch (status) {
            case 1:
                return "充值中";
            case 2:
                return "充值成功";
            case 3:
                return "充值失败";
        }
        return "充值中";
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }
    public String getBatchNo() {
        return batchNo;
    }

    public void setChangeAmt(int changeAmt) {
        this.changeAmt = changeAmt;
    }
    public int getChangeAmt() {
        return changeAmt;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
    public String getCreateTime() {
        return createTime;
    }

    public void setMoney(double money) {
        this.money = money;
    }
    public double getMoney() {
        return money;
    }

    public void setNo(String no) {
        this.no = no;
    }
    public String getNo() {
        return no;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }
    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCodeInner(String orderCodeInner) {
        this.orderCodeInner = orderCodeInner;
    }
    public String getOrderCodeInner() {
        return orderCodeInner;
    }

    public void setOrderType(int orderType) {
        this.orderType = orderType;
    }
    public int getOrderType() {
        return orderType;
    }

    public void setPaidAmt(int paidAmt) {
        this.paidAmt = paidAmt;
    }
    public int getPaidAmt() {
        return paidAmt;
    }

    public void setPayStatus(int payStatus) {
        this.payStatus = payStatus;
    }
    public int getPayStatus() {
        return payStatus;
    }

    public void setPaymentGateway(String paymentGateway) {
        this.paymentGateway = paymentGateway;
    }
    public String getPaymentGateway() {
        return paymentGateway;
    }

    public void setPromotionAmount(int promotionAmount) {
        this.promotionAmount = promotionAmount;
    }
    public int getPromotionAmount() {
        return promotionAmount;
    }

    public void setPromotionId(String promotionId) {
        this.promotionId = promotionId;
    }
    public String getPromotionId() {
        return promotionId;
    }

    public void setReceivableAmt(String receivableAmt) {
        this.receivableAmt = receivableAmt;
    }
    public String getReceivableAmt() {
        return receivableAmt;
    }

    public void setRechargeTime(String rechargeTime) {
        this.rechargeTime = rechargeTime;
    }
    public String getRechargeTime() {
        return rechargeTime;
    }

}