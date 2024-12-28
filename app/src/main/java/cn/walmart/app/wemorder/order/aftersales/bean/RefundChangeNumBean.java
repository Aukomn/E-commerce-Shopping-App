/**
 * Copyright 2020 bejson.com
 */
package cn.walmart.app.wemorder.order.aftersales.bean;

public class RefundChangeNumBean {

    private int productItemNum;
    private long id;

    public void setProductItemNum(int productItemNum) {
        this.productItemNum = productItemNum;
    }
    public int getProductItemNum() {
        return productItemNum;
    }

    public void setId(long id) {
        this.id = id;
    }
    public long getId() {
        return id;
    }

}