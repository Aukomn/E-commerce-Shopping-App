package cn.walmart.app.wemother.login.bean;

public class LoginResult {
    private String code;
    private String data;
    private String ut;
    private boolean success;

    private String trace;
    private String message;
    private String errorMessage;

    public boolean isSuccessful() {
        return "0".equals(code);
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

    public void setUt(String ut) {
        this.ut = ut;
    }

    public String getUt() {
        return ut;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public boolean getSuccess() {
        return success;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }

    public String getTrace() {
        return trace;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}

