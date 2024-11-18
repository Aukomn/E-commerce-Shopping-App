package com.yijiago.ecstore.bean;

public class Result<T> {

    private int errorcode;

    private String msg;

    private T data;

    public boolean isSuccessful() {
        return errorcode == 0;
    }

    public int getErrorcode() {
        return errorcode;
    }

    public void setErrorcode(int errorcode) {
        this.errorcode = errorcode;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
