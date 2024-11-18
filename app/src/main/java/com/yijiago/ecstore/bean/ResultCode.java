package com.yijiago.ecstore.bean;

import com.google.gson.annotations.SerializedName;

public class ResultCode<T> {

    private int code;

    private String message;

    @SerializedName(value = "data", alternate = {"data"})
    private T data;

    public boolean isSuccessful() {
        return code == 0;
    }

    public int getErrorcode() {
        return code;
    }

    public void setErrorcode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return message;
    }

    public void setMsg(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
