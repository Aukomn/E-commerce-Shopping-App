package com.yijiago.ecstore.bean;

import com.google.gson.annotations.SerializedName;

public class ResultCode2<T> {

    private int code;

    private String message;

    @SerializedName(value = "data", alternate = {"data"})
    private T data;

    public boolean isSuccessful() {
        return code == 0;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
