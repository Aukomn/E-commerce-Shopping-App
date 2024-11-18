package com.yijiago.ecstore.group.bean;

import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;

import java.util.ArrayList;
import java.util.List;

public class ProductListBean implements MultiItemEntity {

    private int itemType;

    private String title;

    public void setTitle(String title) {
        this.title = title;
    }
    public String getTitle() {
        return title;
    }

    private List<GoodsSearchBean.ProductList> productList = new ArrayList<>();

    public void setProductList(List<GoodsSearchBean.ProductList> productList) {
        this.productList = productList;
    }

    public List<GoodsSearchBean.ProductList> getProductList() {
        return productList;
    }

    @Override
    public int getItemType() {
        return itemType;
    }

    public void setItemType(int itemType) {
        this.itemType = itemType;
    }
}
