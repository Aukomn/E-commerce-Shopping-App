package com.yijiago.ecstore.platform.search.bean;

import java.util.List;

public class ShopSearchBean {
    private List<ShopBean> dataList;
    private List<ShopBean> zeroRecommendList;
    private List<GoodsSearchBean.NavCategoryTreeResult> navCategoryTreeResult;
    private List<GoodsSearchBean.NavCategoryTreeResult> districTreeResule;

    public List<ShopBean> getDataList() {
        return dataList;
    }

    public List<GoodsSearchBean.NavCategoryTreeResult> getDistricTreeResule() {
        return districTreeResule;
    }

    public void setDistricTreeResule(List<GoodsSearchBean.NavCategoryTreeResult> districTreeResule) {
        this.districTreeResule = districTreeResule;
    }

    public ShopSearchBean setDataList(List<ShopBean> dataList) {
        this.dataList = dataList;
        return this;
    }

    public List<GoodsSearchBean.NavCategoryTreeResult> getNavCategoryTreeResult() {
        return navCategoryTreeResult;
    }

    public void setNavCategoryTreeResult(List<GoodsSearchBean.NavCategoryTreeResult> navCategoryTreeResult) {
        this.navCategoryTreeResult = navCategoryTreeResult;
    }

    public List<ShopBean> getZeroRecommendList() {
        return zeroRecommendList;
    }

    public ShopSearchBean setZeroRecommendList(List<ShopBean> zeroRecommendList) {
        this.zeroRecommendList = zeroRecommendList;
        return this;
    }
}
