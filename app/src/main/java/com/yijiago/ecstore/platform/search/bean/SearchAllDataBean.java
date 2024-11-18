package com.yijiago.ecstore.platform.search.bean;

import com.yijiago.ecstore.group.bean.GroupHomeSearchBean;

import java.util.List;

public class SearchAllDataBean {

    private ShopSearchBean shopSearchBean;

    private GroupHomeSearchBean groupHomeSearchBean;

    private GoodsSearchBean goodsSearchBean;

    public ShopSearchBean getShopSearchBean() {
        return shopSearchBean;
    }

    public void setShopSearchBean(ShopSearchBean shopSearchBean) {
        this.shopSearchBean = shopSearchBean;
    }

    public GroupHomeSearchBean getGroupHomeSearchBean() {
        return groupHomeSearchBean;
    }

    public void setGroupHomeSearchBean(GroupHomeSearchBean groupHomeSearchBean) {
        this.groupHomeSearchBean = groupHomeSearchBean;
    }

    public GoodsSearchBean getGoodsSearchBean() {
        return goodsSearchBean;
    }

    public void setGoodsSearchBean(GoodsSearchBean goodsSearchBean) {
        this.goodsSearchBean = goodsSearchBean;
    }
}