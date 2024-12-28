package cn.walmart.app.wemusercenter.usercenter.bean;

public class ApplyPartnersBean {

    private String code;
    private String message;
    private boolean success;
    private String data;

    public void setData(String data) {
        this.data = data;
    }
    public String getData() {
        return data;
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

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

}
