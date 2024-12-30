package cn.walmart.app.wemother.pay.bean;

public class PayFailResult {

    private String errorMessage;
    private String fullStackTrace;
    private String code;
    private String message;
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    public String getErrorMessage() {
        return errorMessage;
    }

    public void setFullStackTrace(String fullStackTrace) {
        this.fullStackTrace = fullStackTrace;
    }
    public String getFullStackTrace() {
        return fullStackTrace;
    }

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

}