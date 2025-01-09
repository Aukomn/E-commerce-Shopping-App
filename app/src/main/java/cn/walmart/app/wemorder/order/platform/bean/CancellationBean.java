package cn.walmart.app.wemorder.order.platform.bean;

public class CancellationBean {

    private String code;
    private String message;
    private boolean data;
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

    public void setData(boolean data) {
        this.data = data;
    }
    public boolean getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

}