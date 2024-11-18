package com.yijiago.ecstore.o2ohome.shopdetails.bean;

import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 子类目
 */
public class ChildCategoryBean {

    private ArrayList<DataBean> data;

    public ArrayList<DataBean> getData() {
        return data;
    }

    public ChildCategoryBean(ArrayList<DataBean> data) {
        this.data = data;
    }

    public ChildCategoryBean() {
    }

    public void setData(ArrayList<DataBean> data) {
        this.data = data;
    }

    public static class DataBean implements MultiItemEntity {
        private int level;
        private long id;
        private long merchantId;
        private String name;
        private long parentId;
        private String pictureUrl;
        private long storeId;
        private int type;
        private String promotionIds;
        private boolean isCuXiaoItem;
        private ArrayList<ChildCategoryBean.DataBean> mChildCategoryData;
        //临时用一下，用来跳转二级类目
        private ArrayList<ChildCategoryBean.DataBean> tempChildCategoryData = new ArrayList<>();
        private String ruleDesc;
        /*
        记录联网加载商品数量是否完成，大分类中表示所有二级分类均加载完成，二级分类中表示当前二级分类数据加载完成
         */
        private boolean mLoadDataFinish = false;
        /**
         * 当前类目加载到那个页
         */
        private int mCurPage = 1;
        /**
         * //后台排序方式 "10","综合","12", "最新发布", "13","价格从低到高","14", "价格从高到低","15", "销量从高到低","16", "评分从高到低","17","评论数量从高到低","23","积分价格从低到高","24", "积分价格从高到低"
         * //0 表示综合 1表示销量 2表示价格升序 3表示价格降序
         */
        private int mSortType = 0;
        /**
         * 记录当前分类下的所有商品信息
         */
        private List<GoodsSearchBean.ProductList> mProductList;

        public List<GoodsSearchBean.ProductList> getProductList() {
            return mProductList;
        }

        public void setProductList(List<GoodsSearchBean.ProductList> mProductList) {
            this.mProductList = mProductList;
        }

        public int getSortType() {
            return mSortType;
        }

        public void setmSortType(int mSortType) {
            this.mSortType = mSortType;
        }

        public int getmCurPage() {
            return mCurPage;
        }

        public void setmCurPage(int mCurPage) {
            this.mCurPage = mCurPage;
        }

        public void addCurPage() {
            this.mCurPage++;
        }

        public boolean isLoadDataFinish() {
            return mLoadDataFinish;
        }

        public void setLoadDataFinish(boolean mLoadDataFinish) {
            this.mLoadDataFinish = mLoadDataFinish;
        }

        public DataBean() {
        }

        public DataBean(String name) {
            this.name = name;
        }

        public DataBean(String name, boolean isCuXiaoItem, ArrayList<ChildCategoryBean.DataBean> childCategoryData) {
            this.name = name;
            this.isCuXiaoItem = isCuXiaoItem;
            this.mChildCategoryData = childCategoryData;
        }

        public DataBean(String name, boolean isCuXiaoItem, String promotionIds, ArrayList<ChildCategoryBean.DataBean> childCategoryData) {
            this.name = name;
            this.isCuXiaoItem = isCuXiaoItem;
            this.mChildCategoryData = childCategoryData;
            this.promotionIds = promotionIds;
        }

        public DataBean(String name, String ruleDesc, String promotionIds) {
            this.name = name;
            this.ruleDesc = ruleDesc;
            this.promotionIds = promotionIds;
        }

        public DataBean(String name, boolean isCuXiaoItem, String ruleDesc, String promotionIds) {
            this.name = name;
            this.ruleDesc = ruleDesc;
            this.promotionIds = promotionIds;
            this.isCuXiaoItem = isCuXiaoItem;
        }

        public void setCuXiaoItem(boolean cuXiaoItem) {
            isCuXiaoItem = cuXiaoItem;
        }

        public boolean getIsCuXiaoItem() {
            return isCuXiaoItem;
        }

        public ArrayList<ChildCategoryBean.DataBean> getChildCategoryData() {
            return mChildCategoryData;
        }

        public void setChildCategoryData(ArrayList<ChildCategoryBean.DataBean> childCategoryData) {
            this.mChildCategoryData = childCategoryData;
        }

        public ArrayList<ChildCategoryBean.DataBean> getTempChildCategoryData() {
            return tempChildCategoryData;
        }

        public void setTempChildCategoryData(ArrayList<ChildCategoryBean.DataBean> tempChildCategoryData) {
            this.tempChildCategoryData = tempChildCategoryData;
        }


        public String getRuleDesc() {
            return ruleDesc;
        }

        public String getPromotionIds() {
            return promotionIds;
        }

        public void setPromotionIds(String promotionIds) {
            this.promotionIds = promotionIds;
        }


        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public void setLevel(int level) {
            this.level = level;
        }


        public int getLevel() {
            return level;
        }


        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }


        public long getParentId() {
            return parentId;
        }

        public void setParentId(long parentId) {
            this.parentId = parentId;
        }

        public String getPictureUrl() {
            return pictureUrl;
        }

        public void setPictureUrl(String pictureUrl) {
            this.pictureUrl = pictureUrl;
        }


        public long getStoreId() {
            return storeId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public void reset() {
            setProductList(null);
            setmCurPage(1);
            setLoadDataFinish(false);
        }

        @Override
        public int getItemType() {
            return 1;
        }
    }
}
