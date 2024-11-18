package com.yijiago.ecstore.login.bean;

public class WXLoginResultBean {

    private boolean needBind;
    private String code;
    private String unionLoginId;
    private String sId;
    private String ut;
    private String data;

    public void setNeedBind(boolean needBind) {
        this.needBind = needBind;
    }

    public boolean getNeedBind() {
        return needBind;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setUnionLoginId(String unionLoginId) {
        this.unionLoginId = unionLoginId;
    }

    public String getUnionLoginId() {
        return unionLoginId;
    }

    public void setSId(String sId) {
        this.sId = sId;
    }

    public String getSId() {
        return sId;
    }

    public void setUt(String ut) {
        this.ut = ut;
    }

    public String getUt() {
        return ut;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }
}