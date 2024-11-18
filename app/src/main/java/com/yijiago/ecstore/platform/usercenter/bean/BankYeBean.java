package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.List;

public class BankYeBean {

    private String code;
    private Data data;
    private String fullStackTrace;
    private String message;
    private boolean success;
    private String total;
    private String trace;
    private String ut;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public void setFullStackTrace(String fullStackTrace) {
        this.fullStackTrace = fullStackTrace;
    }
    public String getFullStackTrace() {
        return fullStackTrace;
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

    public void setTotal(String total) {
        this.total = total;
    }
    public String getTotal() {
        return total;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }
    public String getTrace() {
        return trace;
    }

    public void setUt(String ut) {
        this.ut = ut;
    }
    public String getUt() {
        return ut;
    }

    public static class HqBalanceDTOList {

        private String accNum;
        private String availBalance;
        private String breakFreezeAmt;
        private String balance;
        private String accType;
        private String breakStopPaymentAmt;
        private String freezeAmt;
        public void setAccNum(String accNum) {
            this.accNum = accNum;
        }
        public String getAccNum() {
            return accNum;
        }

        public void setAvailBalance(String availBalance) {
            this.availBalance = availBalance;
        }
        public String getAvailBalance() {
            return availBalance;
        }

        public void setBreakFreezeAmt(String breakFreezeAmt) {
            this.breakFreezeAmt = breakFreezeAmt;
        }
        public String getBreakFreezeAmt() {
            return breakFreezeAmt;
        }

        public void setBalance(String balance) {
            this.balance = balance;
        }
        public String getBalance() {
            return balance;
        }

        public void setAccType(String accType) {
            this.accType = accType;
        }
        public String getAccType() {
            return accType;
        }

        public void setBreakStopPaymentAmt(String breakStopPaymentAmt) {
            this.breakStopPaymentAmt = breakStopPaymentAmt;
        }
        public String getBreakStopPaymentAmt() {
            return breakStopPaymentAmt;
        }

        public void setFreezeAmt(String freezeAmt) {
            this.freezeAmt = freezeAmt;
        }
        public String getFreezeAmt() {
            return freezeAmt;
        }

    }

    public static class AcctInfoList {

        private String bankCardMask;
        private List<HqBalanceDTOList> hqBalanceDTOList;
        public void setBankCardMask(String bankCardMask) {
            this.bankCardMask = bankCardMask;
        }
        public String getBankCardMask() {
            return bankCardMask;
        }

        public void setHqBalanceDTOList(List<HqBalanceDTOList> hqBalanceDTOList) {
            this.hqBalanceDTOList = hqBalanceDTOList;
        }
        public List<HqBalanceDTOList> getHqBalanceDTOList() {
            return hqBalanceDTOList;
        }

    }

    public static class Data {

        private List<AcctInfoList> acctInfoList;
        public void setAcctInfoList(List<AcctInfoList> acctInfoList) {
            this.acctInfoList = acctInfoList;
        }
        public List<AcctInfoList> getAcctInfoList() {
            return acctInfoList;
        }

    }

}
