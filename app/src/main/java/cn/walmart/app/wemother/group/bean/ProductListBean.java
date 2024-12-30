package cn.walmart.app.wemother.group.bean;

import com.chad.library.adapter.base.entity.MultiItemEntity;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.wemother.search.bean.GoodsSearchBean;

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
