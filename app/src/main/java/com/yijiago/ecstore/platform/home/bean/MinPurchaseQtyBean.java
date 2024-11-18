package com.yijiago.ecstore.platform.home.bean;

public class MinPurchaseQtyBean {

    private long id;
    private int minPurchaseQty;
    private int multiple;
    private int minPurchaserTurn;
    public void setId(long id) {
        this.id = id;
    }
    public long getId() {
        return id;
    }

    public void setMinPurchaseQty(int minPurchaseQty) {
        this.minPurchaseQty = minPurchaseQty;
    }
    public int getMinPurchaseQty() {
        return minPurchaseQty;
    }

    public void setMultiple(int multiple) {
        this.multiple = multiple;
    }
    public int getMultiple() {
        return multiple;
    }

    public void setMinPurchaserTurn(int minPurchaserTurn) {
        this.minPurchaserTurn = minPurchaserTurn;
    }
    public int getMinPurchaserTurn() {
        return minPurchaserTurn;
    }

}
