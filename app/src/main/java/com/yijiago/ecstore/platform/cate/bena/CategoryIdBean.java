package com.yijiago.ecstore.platform.cate.bena;

public class CategoryIdBean {

    private String memo;
    private long id;
    private int type;
    public void setMemo(String memo) {
        this.memo = memo;
    }
    public String getMemo() {
        return memo;
    }

    public void setId(long id) {
        this.id = id;
    }
    public long getId() {
        return id;
    }

    public void setType(int type) {
        this.type = type;
    }
    public int getType() {
        return type;
    }

}