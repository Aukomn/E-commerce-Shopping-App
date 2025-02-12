package cn.walmart.app.wemmodel;

import com.google.gson.annotations.SerializedName;

public class ResultCode<T> {

    public int code;

    private String message;
    private String errorMessage;

    @SerializedName(value = "data", alternate = {"data"})
    public T data;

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

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
