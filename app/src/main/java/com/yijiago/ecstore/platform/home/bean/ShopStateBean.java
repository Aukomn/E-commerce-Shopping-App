package com.yijiago.ecstore.platform.home.bean;

public class ShopStateBean {

    private long storeId;
    private boolean storeState;

    public void setStoreId(long storeId) {
        this.storeId = storeId;
    }

    public long getStoreId() {
        return storeId;
    }

    public void setStoreState(boolean storeState) {
        this.storeState = storeState;
    }

    public boolean getStoreState() {
        return storeState;
    }

}
