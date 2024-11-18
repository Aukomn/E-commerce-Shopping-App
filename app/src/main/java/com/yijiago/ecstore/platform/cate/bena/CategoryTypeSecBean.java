package com.yijiago.ecstore.platform.cate.bena;

public class CategoryTypeSecBean {

    private String code;
    private String message;
    private Data data;
    private String trace;
    private String errorMessage;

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

    public void setTrace(String trace) {
        this.trace = trace;
    }

    public String getTrace() {
        return trace;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public static class Data {

        private String operateType;
        private long parentId;

        public void setOperateType(String operateType) {
            this.operateType = operateType;
        }

        public String getOperateType() {
            return operateType;
        }

        public void setParentId(long parentId) {
            this.parentId = parentId;
        }

        public long getParentId() {
            return parentId;
        }

    }

}