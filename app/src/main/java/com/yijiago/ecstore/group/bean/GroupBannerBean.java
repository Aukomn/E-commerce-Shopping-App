package com.yijiago.ecstore.group.bean;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * ClassName: GroupBannerBean
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.group.bean
 * @date 2021/7/1 12:30 AM
 */
public class GroupBannerBean {

    public List<GroupBannerItem> carousel;

    public List<GroupBannerItem> testAd;

    public List<GroupBannerItem> getCarousel() {
        return carousel;
    }

    public void setCarousel(List<GroupBannerItem> carousel) {
        this.carousel = carousel;
    }

    public List<GroupBannerItem> getTestAd() {
        return testAd;
    }

    public void setTestAd(List<GroupBannerItem> testAd) {
        this.testAd = testAd;
    }

    public static class GroupBannerItem {
        /**
         * refObject : null
         * refType : 0
         * goods : false
         * tabType : null
         * type : 1
         * title : null
         * content : null
         * cacheTimeStr : 2021-07-01 00:22:46
         * platform : 5
         * assocId : null
         * labelRule : 0
         * imageUrl : https://public-2020.ks3-cn-shanghai.ksyun.com/stg/ad-whale-web/1624932720792_34.54376888960464_46d6d8f2-494f-4b87-b596-8cd21ac11c84.jpg
         * linkUrl : null
         * showType : 1
         * startTime : 1624932624000
         * id : 2106290000000832
         * imageTitle : null
         * channelCode : 110001
         * probability : null
         * countdown : 剩余5天
         * sort : 1624932724550
         * label : null
         * logoUrl : null
         * labels : null
         * productCode : null
         * name : 联盛团活动页首焦
         * endTime : 1625537424000
         * refId : null
         */
        public String refObject;
        public int refType;
        public boolean goods;
        public String tabType;
        public int type;
        public String title;
        public String content;
        public String cacheTimeStr;
        public int platform;
        public String assocId;
        public int labelRule;
        public String imageUrl;
        public String linkUrl;
        public int showType;
        public long startTime;
        public long id;
        public String imageTitle;
        public String channelCode;
        public String probability;
        public String countdown;
        public long sort;
        public String label;
        public String logoUrl;
        public String labels;
        public String productCode;
        public String name;
        public long endTime;
        public String refId;

        public String getRefObject() {
            return refObject;
        }

        public void setRefObject(String refObject) {
            this.refObject = refObject;
        }

        public int getRefType() {
            return refType;
        }

        public void setRefType(int refType) {
            this.refType = refType;
        }

        public boolean isGoods() {
            return goods;
        }

        public void setGoods(boolean goods) {
            this.goods = goods;
        }

        public String getTabType() {
            return tabType;
        }

        public void setTabType(String tabType) {
            this.tabType = tabType;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getCacheTimeStr() {
            return cacheTimeStr;
        }

        public void setCacheTimeStr(String cacheTimeStr) {
            this.cacheTimeStr = cacheTimeStr;
        }

        public int getPlatform() {
            return platform;
        }

        public void setPlatform(int platform) {
            this.platform = platform;
        }

        public String getAssocId() {
            return assocId;
        }

        public void setAssocId(String assocId) {
            this.assocId = assocId;
        }

        public int getLabelRule() {
            return labelRule;
        }

        public void setLabelRule(int labelRule) {
            this.labelRule = labelRule;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public String getLinkUrl() {
            return linkUrl;
        }

        public void setLinkUrl(String linkUrl) {
            this.linkUrl = linkUrl;
        }

        public int getShowType() {
            return showType;
        }

        public void setShowType(int showType) {
            this.showType = showType;
        }

        public long getStartTime() {
            return startTime;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getImageTitle() {
            return imageTitle;
        }

        public void setImageTitle(String imageTitle) {
            this.imageTitle = imageTitle;
        }

        public String getChannelCode() {
            return channelCode;
        }

        public void setChannelCode(String channelCode) {
            this.channelCode = channelCode;
        }

        public String getProbability() {
            return probability;
        }

        public void setProbability(String probability) {
            this.probability = probability;
        }

        public String getCountdown() {
            return countdown;
        }

        public void setCountdown(String countdown) {
            this.countdown = countdown;
        }

        public long getSort() {
            return sort;
        }

        public void setSort(long sort) {
            this.sort = sort;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public String getLogoUrl() {
            return logoUrl;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }

        public String getLabels() {
            return labels;
        }

        public void setLabels(String labels) {
            this.labels = labels;
        }

        public String getProductCode() {
            return productCode;
        }

        public void setProductCode(String productCode) {
            this.productCode = productCode;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public long getEndTime() {
            return endTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        public String getRefId() {
            return refId;
        }

        public void setRefId(String refId) {
            this.refId = refId;
        }
    }
}
