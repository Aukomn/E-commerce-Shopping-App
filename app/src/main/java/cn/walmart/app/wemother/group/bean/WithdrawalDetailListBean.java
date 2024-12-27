package cn.walmart.app.wemother.group.bean;

import java.util.List;

public class WithdrawalDetailListBean {

    private List<WithdrawalDetailItem> listObj;
    private int total;

    public void setListObj(List<WithdrawalDetailItem> listObj) {
        this.listObj = listObj;
    }

    public List<WithdrawalDetailItem> getListObj() {
        return listObj;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getTotal() {
        return total;
    }

    public static class WithdrawalDetailItem {

        private String cashOutCode;
        private String mobile;
        private double cashAmount;
        private int auditStatus;
        private String auditTime;
        private String auditUsername;
        private String createTime;
        private int receiptType;
        private String accountNo;
        private String accountName;
        private String id;
        private String remark;

        public void setCashOutCode(String cashOutCode) {
            this.cashOutCode = cashOutCode;
        }

        public String getCashOutCode() {
            return cashOutCode;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }

        public String getMobile() {
            return mobile;
        }

        public void setCashAmount(double cashAmount) {
            this.cashAmount = cashAmount;
        }

        public double getCashAmount() {
            return cashAmount;
        }

        public void setAuditStatus(int auditStatus) {
            this.auditStatus = auditStatus;
        }

        public int getAuditStatus() {
            return auditStatus;
        }

        public void setAuditTime(String auditTime) {
            this.auditTime = auditTime;
        }

        public String getAuditTime() {
            return auditTime;
        }

        public void setAuditUsername(String auditUsername) {
            this.auditUsername = auditUsername;
        }

        public String getAuditUsername() {
            return auditUsername;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setReceiptType(int receiptType) {
            this.receiptType = receiptType;
        }

        public int getReceiptType() {
            return receiptType;
        }

        public void setAccountNo(String accountNo) {
            this.accountNo = accountNo;
        }

        public String getAccountNo() {
            return accountNo;
        }

        public void setAccountName(String accountName) {
            this.accountName = accountName;
        }

        public String getAccountName() {
            return accountName;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }

        public String getRemark() {
            return remark;
        }

    }

}