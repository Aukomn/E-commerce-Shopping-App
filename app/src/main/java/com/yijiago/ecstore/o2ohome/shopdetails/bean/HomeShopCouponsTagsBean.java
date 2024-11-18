package com.yijiago.ecstore.o2ohome.shopdetails.bean;

import java.util.ArrayList;
import java.util.List;

/**
 * 促销标签
 */
public class HomeShopCouponsTagsBean {
    private ArrayList<DataBean> data;

    public ArrayList<DataBean> getData() {
        return data;
    }

    public void setData(ArrayList<DataBean> data) {
        this.data = data;
    }

    public static class DataBean {

        private long promotionId;
        private int promType;
        private int promotionType;
        private String description;
        private String iconText;
        private String ruleDesc;
        private long storeId;

        private String promotionIds;
        private ArrayList<DataBean> promotionInfoSecExtList;

        public ArrayList<DataBean> getPromotionInfoSecExtList() {
            return promotionInfoSecExtList;
        }

        public void setPromotionInfoSecExtList(ArrayList<DataBean> promotionInfoSecExtList) {
            this.promotionInfoSecExtList = promotionInfoSecExtList;
        }

        public String getPromotionIds() {
            return promotionIds;
        }

        public void setPromotionIds(String promotionIds) {
            this.promotionIds = promotionIds;
        }


        public long getPromotionId() {
            return promotionId;
        }

        public void setPromotionId(long promotionId) {
            this.promotionId = promotionId;
        }


        public int getPromType() {
            return promType;
        }

        public void setPromType(int promType) {
            this.promType = promType;
        }


        public int getPromotionType() {
            return promotionType;
        }

        public void setPromotionType(int promotionType) {
            this.promotionType = promotionType;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getIconText() {
            return iconText;
        }

        public void setIconText(String iconText) {
            this.iconText = iconText;
        }

        public String getRuleDesc() {
            return ruleDesc;
        }


        public long getStoreId() {
            return storeId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }

    }
}
