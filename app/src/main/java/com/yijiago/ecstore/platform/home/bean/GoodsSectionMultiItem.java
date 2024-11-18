package com.yijiago.ecstore.platform.home.bean;

import com.chad.library.adapter.base.entity.MultiItemEntity;

/**
 * 平台首页与购物中心商品分类
 */
public class GoodsSectionMultiItem implements MultiItemEntity {

    private int itemType;

    private NewWidgets.ParamsBean paramsBean;

    public GoodsSectionMultiItem(int itemType, NewWidgets.ParamsBean paramsBean) {
        super();
        this.itemType = itemType;
        this.paramsBean = paramsBean;
    }

    @Override
    public int getItemType() {
        return itemType;
    }

    public void setItemType(int itemType) {
        this.itemType = itemType;
    }

    public NewWidgets.ParamsBean getParamsBean() {
        return paramsBean;
    }

    public void setParamsBean(NewWidgets.ParamsBean paramsBean) {
        this.paramsBean = paramsBean;
    }

}