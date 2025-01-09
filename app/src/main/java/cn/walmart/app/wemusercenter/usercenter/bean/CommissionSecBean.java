package cn.walmart.app.wemusercenter.usercenter.bean;

public class CommissionSecBean {

    private String code;
    private String message;
    private double data;
    private boolean success;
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

    public void setData(double data) {
        this.data = data;
    }
    public double getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

}