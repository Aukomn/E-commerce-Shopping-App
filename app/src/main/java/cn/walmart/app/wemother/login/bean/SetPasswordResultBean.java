package cn.walmart.app.wemother.login.bean;

public class SetPasswordResultBean {

    private String code;
    private String data;
    private String fullStackTrace;
    private String message;
    private String errorMessage;
    private boolean success;
    private String total;
    private String trace;
    private String ut;

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getData() {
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

}