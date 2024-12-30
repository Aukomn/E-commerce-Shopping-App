package cn.walmart.app.wemorder.order.platform.bean2;

/**
 * 订单号bean
 */
public class OrderCodeDataBean {
    private String code;
    private OrderCodeBean data;
    private String errorMessage;
    private String fullErrStackTraceStr;
    private boolean success;
    private String message;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public OrderCodeBean getData() {
        return data;
    }

    public void setData(OrderCodeBean data) {
        this.data = data;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getFullErrStackTraceStr() {
        return fullErrStackTraceStr;
    }

    public void setFullErrStackTraceStr(String fullErrStackTraceStr) {
        this.fullErrStackTraceStr = fullErrStackTraceStr;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}