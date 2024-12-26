package cn.walmart.app.wemother.search.helper;

import cn.walmart.app.wemother.search.bean.GoodsSearchBean;

public interface IGoodsCallback {
    void goToGoodsDetail(GoodsSearchBean.ProductList data);
    void addAndGoToGoodsDetail(GoodsSearchBean.ProductList data);
//    void removeAndGoToGoodsDetail(GoodsSearchBean.ProductList data);
    void goToShopDetail(GoodsSearchBean.ProductList data);
}
