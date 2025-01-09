package cn.walmart.app.wemother.address.model;

import java.util.List;

/**
 * Copyright 2021 bejson.com
 */
public class AddressListBean {

    private String code;
    private List<AddressListItem> data;
    private String fullStackTrace;
    private String message;
    private boolean success;
    private String total;
    private String trace;
    private String ut;

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setData(List<AddressListItem> data) {
        this.data = data;
    }

    public List<AddressListItem> getData() {
        return data;
    }

    public void setFullStackTrace(String fullStackTrace) {
        this.fullStackTrace = fullStackTrace;
    }

    public String getFullStackTrace() {
        return fullStackTrace;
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

    public void setTotal(String total) {
        this.total = total;
    }

    public String getTotal() {
        return total;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }

    public String getTrace() {
        return trace;
    }

    public void setUt(String ut) {
        this.ut = ut;
    }

    public String getUt() {
        return ut;
    }

}
