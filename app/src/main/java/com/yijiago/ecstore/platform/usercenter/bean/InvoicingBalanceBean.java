package com.yijiago.ecstore.platform.usercenter.bean;

public class InvoicingBalanceBean {

    private double balance;
    private String cid;
    private long companyId;
    private long createTime;
    private double historyBalance;
    private int id;
    private int invoiceAmount;
    private int isDeleted;
    private String mobile;
    private int rechargeAmount;
    private String updateTime;
    private long userId;
    public void setBalance(double balance) {
        this.balance = balance;
    }
    public double getBalance() {
        return balance;
    }

    public void setCid(String cid) {
        this.cid = cid;
    }
    public String getCid() {
        return cid;
    }

    public void setCompanyId(long companyId) {
        this.companyId = companyId;
    }
    public long getCompanyId() {
        return companyId;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
    public long getCreateTime() {
        return createTime;
    }

    public void setHistoryBalance(double historyBalance) {
        this.historyBalance = historyBalance;
    }
    public double getHistoryBalance() {
        return historyBalance;
    }

    public void setId(int id) {
        this.id = id;
    }
    public int getId() {
        return id;
    }

    public void setInvoiceAmount(int invoiceAmount) {
        this.invoiceAmount = invoiceAmount;
    }
    public int getInvoiceAmount() {
        return invoiceAmount;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }
    public int getIsDeleted() {
        return isDeleted;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
    public String getMobile() {
        return mobile;
    }

    public void setRechargeAmount(int rechargeAmount) {
        this.rechargeAmount = rechargeAmount;
    }
    public int getRechargeAmount() {
        return rechargeAmount;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }
    public String getUpdateTime() {
        return updateTime;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }
    public long getUserId() {
        return userId;
    }

}
