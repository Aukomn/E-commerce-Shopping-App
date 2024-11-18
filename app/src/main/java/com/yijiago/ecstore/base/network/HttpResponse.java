package com.yijiago.ecstore.base.network;

import com.google.gson.annotations.SerializedName;

public class HttpResponse<T> {
    /**
     * private String code;
     * private String errorMessage;
     * private String fullErrStackTraceStr;
     * private boolean success;
     * private String message;
     */
    @SerializedName("code")
    public String code;

    @SerializedName(value = "message", alternate = {"errorMessage"})
    public String message;

    private String fullErrStackTraceStr;

    @SerializedName(value = "data")
    public T data;

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }


    public boolean isSuccess() {
        return "0".equals(code);
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFullErrStackTraceStr() {
        return fullErrStackTraceStr;
    }

    public void setFullErrStackTraceStr(String fullErrStackTraceStr) {
        this.fullErrStackTraceStr = fullErrStackTraceStr;
    }

    @Override
    public String toString() {
        return " {" + code + "=code , message=" + message + ",data=" + data + "}";
    }
}
