package com.yijiago.ecstore.platform.goods.model;

import com.chad.library.adapter.base.entity.MultiItemEntity;

public class BannerItem implements MultiItemEntity {

    private int itemType;
    private String resourceUrl;

    @Override
    public int getItemType() {
        return itemType;
    }

    public BannerItem(int itemType, String resourceUrl) {
        this.itemType = itemType;
        this.resourceUrl = resourceUrl;
    }

    public void setItemType(int itemType) {
        this.itemType = itemType;
    }

    public String getResourceUrl() {
        return resourceUrl;
    }

    public void setResourceUrl(String resourceUrl) {
        this.resourceUrl = resourceUrl;
    }

}