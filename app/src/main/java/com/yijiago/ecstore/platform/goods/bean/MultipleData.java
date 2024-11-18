package com.yijiago.ecstore.platform.goods.bean;


public class MultipleData {
    private int minPurchaserTurn;//起订量开关：0-关，1-开
    private int multiple;//是否倍量：0-否，1-是
    private int minPurchaseQty;//起订量

    public void setMinPurchaserTurn(int minPurchaserTurn) {
        this.minPurchaserTurn = minPurchaserTurn;
    }

    public int getMinPurchaserTurn() {
        return minPurchaserTurn;
    }

    public void setMultiple(int multiple) {
        this.multiple = multiple;
    }

    public int getMultiple() {
        return multiple;
    }

    public void setMinPurchaseQty(int minPurchaseQty) {
        this.minPurchaseQty = minPurchaseQty;
    }

    public int getMinPurchaseQty() {
        return minPurchaseQty;
    }
}
