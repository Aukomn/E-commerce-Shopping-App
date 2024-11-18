package com.yijiago.ecstore.platform.usercenter.bean;

public class BankSignBean {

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

    public static class Data {

        private String bankCardNo;
        private String bankName;
        private long id;
        private String idCardNoId;
        private String idNo;
        private String mobileNo;
        private int obpBank;
        private String signStatus;
        private long userId;
        private String userName;
        public void setBankCardNo(String bankCardNo) {
            this.bankCardNo = bankCardNo;
        }
        public String getBankCardNo() {
            return bankCardNo;
        }

        public void setBankName(String bankName) {
            this.bankName = bankName;
        }
        public String getBankName() {
            return bankName;
        }

        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setIdCardNoId(String idCardNoId) {
            this.idCardNoId = idCardNoId;
        }
        public String getIdCardNoId() {
            return idCardNoId;
        }

        public void setIdNo(String idNo) {
            this.idNo = idNo;
        }
        public String getIdNo() {
            return idNo;
        }

        public void setMobileNo(String mobileNo) {
            this.mobileNo = mobileNo;
        }
        public String getMobileNo() {
            return mobileNo;
        }

        public void setObpBank(int obpBank) {
            this.obpBank = obpBank;
        }
        public int getObpBank() {
            return obpBank;
        }

        public void setSignStatus(String signStatus) {
            this.signStatus = signStatus;
        }
        public String getSignStatus() {
            return signStatus;
        }

        public void setUserId(long userId) {
            this.userId = userId;
        }
        public long getUserId() {
            return userId;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }
        public String getUserName() {
            return userName;
        }

    }

}
