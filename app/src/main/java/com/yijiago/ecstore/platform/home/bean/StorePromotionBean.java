package com.yijiago.ecstore.platform.home.bean;

import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;

import java.util.List;

public class StorePromotionBean {
    private List<PromotionIcon> tagList;
    public void setTagList(List<PromotionIcon> tagList) {
        this.tagList = tagList;
    }
    public List<PromotionIcon> getTagList() {
        return tagList;
    }

    public static class TagList {

        private String mpId;
        private long promotionId;
        private String promotionPrice;
        private int promType;
        private int contentType;
        private int promotionType;
        private String description;
        private String iconText;
        private String iconUrl;
        private String url;
        private String startTime;
        private String endTime;
        private String bc;
        private String fc;
        private String giftType;
        private String giftNum;
        private int contentValue;
        private String channelMerchantLimit;
        private String channelStoreLimit;
        private String limitValue;
        private int level;
        private int conditionType;
        private String ruleDesc;
        private String iconWeight;
        private String channelIndividualLimit;
        private long storeId;
        private int conditionValue;
        public void setMpId(String mpId) {
            this.mpId = mpId;
        }
        public String getMpId() {
            return mpId;
        }

        public void setPromotionId(long promotionId) {
            this.promotionId = promotionId;
        }
        public long getPromotionId() {
            return promotionId;
        }

        public void setPromotionPrice(String promotionPrice) {
            this.promotionPrice = promotionPrice;
        }
        public String getPromotionPrice() {
            return promotionPrice;
        }

        public void setPromType(int promType) {
            this.promType = promType;
        }
        public int getPromType() {
            return promType;
        }

        public void setContentType(int contentType) {
            this.contentType = contentType;
        }
        public int getContentType() {
            return contentType;
        }

        public void setPromotionType(int promotionType) {
            this.promotionType = promotionType;
        }
        public int getPromotionType() {
            return promotionType;
        }

        public void setDescription(String description) {
            this.description = description;
        }
        public String getDescription() {
            return description;
        }

        public void setIconText(String iconText) {
            this.iconText = iconText;
        }
        public String getIconText() {
            return iconText;
        }

        public void setIconUrl(String iconUrl) {
            this.iconUrl = iconUrl;
        }
        public String getIconUrl() {
            return iconUrl;
        }

        public void setUrl(String url) {
            this.url = url;
        }
        public String getUrl() {
            return url;
        }

        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }
        public String getStartTime() {
            return startTime;
        }

        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }
        public String getEndTime() {
            return endTime;
        }

        public void setBc(String bc) {
            this.bc = bc;
        }
        public String getBc() {
            return bc;
        }

        public void setFc(String fc) {
            this.fc = fc;
        }
        public String getFc() {
            return fc;
        }

        public void setGiftType(String giftType) {
            this.giftType = giftType;
        }
        public String getGiftType() {
            return giftType;
        }

        public void setGiftNum(String giftNum) {
            this.giftNum = giftNum;
        }
        public String getGiftNum() {
            return giftNum;
        }

        public void setContentValue(int contentValue) {
            this.contentValue = contentValue;
        }
        public int getContentValue() {
            return contentValue;
        }

        public void setChannelMerchantLimit(String channelMerchantLimit) {
            this.channelMerchantLimit = channelMerchantLimit;
        }
        public String getChannelMerchantLimit() {
            return channelMerchantLimit;
        }

        public void setChannelStoreLimit(String channelStoreLimit) {
            this.channelStoreLimit = channelStoreLimit;
        }
        public String getChannelStoreLimit() {
            return channelStoreLimit;
        }

        public void setLimitValue(String limitValue) {
            this.limitValue = limitValue;
        }
        public String getLimitValue() {
            return limitValue;
        }

        public void setLevel(int level) {
            this.level = level;
        }
        public int getLevel() {
            return level;
        }

        public void setConditionType(int conditionType) {
            this.conditionType = conditionType;
        }
        public int getConditionType() {
            return conditionType;
        }

        public void setRuleDesc(String ruleDesc) {
            this.ruleDesc = ruleDesc;
        }
        public String getRuleDesc() {
            return ruleDesc;
        }

        public void setIconWeight(String iconWeight) {
            this.iconWeight = iconWeight;
        }
        public String getIconWeight() {
            return iconWeight;
        }

        public void setChannelIndividualLimit(String channelIndividualLimit) {
            this.channelIndividualLimit = channelIndividualLimit;
        }
        public String getChannelIndividualLimit() {
            return channelIndividualLimit;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }
        public long getStoreId() {
            return storeId;
        }

        public void setConditionValue(int conditionValue) {
            this.conditionValue = conditionValue;
        }
        public int getConditionValue() {
            return conditionValue;
        }

    }

}
