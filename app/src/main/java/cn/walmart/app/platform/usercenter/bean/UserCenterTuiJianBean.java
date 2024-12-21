package cn.walmart.app.platform.usercenter.bean;

import java.util.List;

import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;

public class UserCenterTuiJianBean {

    private List<?> distributionModes;
    private List<?> navCategoryTreeResult;
    private List<?> salesAttributeResult;
    private boolean hasMore;
    private List<?> productAttributeResultList;
    private int totalCount;
    private String sequenceId;
    private List<?> brandResult;
    private int costTime;
    private List<GoodModuleDataBean.ListObj> productList;
    private List<?> hotwordsRecommended;

    public List<?> getDistributionModes() {
        return distributionModes;
    }

    public void setDistributionModes(List<?> distributionModes) {
        this.distributionModes = distributionModes;
    }

    public List<?> getNavCategoryTreeResult() {
        return navCategoryTreeResult;
    }

    public void setNavCategoryTreeResult(List<?> navCategoryTreeResult) {
        this.navCategoryTreeResult = navCategoryTreeResult;
    }

    public List<?> getSalesAttributeResult() {
        return salesAttributeResult;
    }

    public void setSalesAttributeResult(List<?> salesAttributeResult) {
        this.salesAttributeResult = salesAttributeResult;
    }

    public boolean isHasMore() {
        return hasMore;
    }

    public void setHasMore(boolean hasMore) {
        this.hasMore = hasMore;
    }

    public List<?> getProductAttributeResultList() {
        return productAttributeResultList;
    }

    public void setProductAttributeResultList(List<?> productAttributeResultList) {
        this.productAttributeResultList = productAttributeResultList;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public String getSequenceId() {
        return sequenceId;
    }

    public void setSequenceId(String sequenceId) {
        this.sequenceId = sequenceId;
    }

    public List<?> getBrandResult() {
        return brandResult;
    }

    public void setBrandResult(List<?> brandResult) {
        this.brandResult = brandResult;
    }

    public int getCostTime() {
        return costTime;
    }

    public void setCostTime(int costTime) {
        this.costTime = costTime;
    }

    public List<GoodModuleDataBean.ListObj> getProductList() {
        return productList;
    }

    public void setProductList(List<GoodModuleDataBean.ListObj> productList) {
        this.productList = productList;
    }

    public List<?> getHotwordsRecommended() {
        return hotwordsRecommended;
    }

    public void setHotwordsRecommended(List<?> hotwordsRecommended) {
        this.hotwordsRecommended = hotwordsRecommended;
    }


}
