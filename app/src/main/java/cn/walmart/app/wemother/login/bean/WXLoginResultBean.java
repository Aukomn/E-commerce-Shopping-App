package cn.walmart.app.wemother.login.bean;

public class WXLoginResultBean {

    private Boolean needBind;
    private String unionLoginId;
    private String isNew;
    private String ut;

    public Boolean getNeedBind() {
        return needBind;
    }

    public void setNeedBind(Boolean needBind) {
        this.needBind = needBind;
    }

    public String getUnionLoginId() {
        return unionLoginId;
    }

    public void setUnionLoginId(String unionLoginId) {
        this.unionLoginId = unionLoginId;
    }

    public String getIsNew() {
        return isNew;
    }

    public void setIsNew(String isNew) {
        this.isNew = isNew;
    }

    public String getUt() {
        return ut;
    }

    public void setUt(String ut) {
        this.ut = ut;
    }

}