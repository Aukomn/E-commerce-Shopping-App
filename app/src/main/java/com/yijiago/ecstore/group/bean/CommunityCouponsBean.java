package com.yijiago.ecstore.group.bean;

import com.yijiago.ecstore.base.network.CouponBean;

import java.util.List;

public class CommunityCouponsBean {

    private String code;
    private String message;
    private List<CouponBean> data;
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

    public void setData(List<CouponBean> data) {
        this.data = data;
    }
    public List<CouponBean> getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }


}
