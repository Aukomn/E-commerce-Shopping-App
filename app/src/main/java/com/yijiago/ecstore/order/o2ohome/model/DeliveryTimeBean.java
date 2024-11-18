package com.yijiago.ecstore.order.o2ohome.model;

import com.yijiago.ecstore.bean.Result2;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;

/**
 * ClassName: DeliveryTimeBean
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.o2ohome.model
 * @date 2021/7/28 11:11 PM
 */
public class DeliveryTimeBean {
    private String code;
    private Result2 data;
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

    public Result2 getData() {
        return data;
    }

    public void setData(Result2 data) {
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
