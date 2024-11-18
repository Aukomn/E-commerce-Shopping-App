package com.yijiago.ecstore.platform.membercode.bean;

public class RealNameBean {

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

        private String trueName;
        private String idNo;
        private String idCardNoId;
        public void setTrueName(String trueName) {
            this.trueName = trueName;
        }
        public String getTrueName() {
            return trueName;
        }

        public void setIdNo(String idNo) {
            this.idNo = idNo;
        }
        public String getIdNo() {
            return idNo;
        }

        public void setIdCardNoId(String idCardNoId) {
            this.idCardNoId = idCardNoId;
        }
        public String getIdCardNoId() {
            return idCardNoId;
        }

    }

}