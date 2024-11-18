package com.yijiago.ecstore.order.platform.bean2;

import java.util.List;

/**
 * ClassName: CheckoutDataBean
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.platform.bean2
 * @date 2021/7/27 12:51 AM
 */
public class CheckoutDataBean {
    private String code;
    private CheckoutBean data;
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

    public CheckoutBean getData() {
        return data;
    }

    public void setData(CheckoutBean data) {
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
