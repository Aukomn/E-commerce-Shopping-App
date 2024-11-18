package com.yijiago.ecstore.platform.search.bean;


import java.util.List;

public class HotwordSearchBean {

    private List<Searchword> searchword;
    private List<Hotword> hotword;
    public void setSearchword(List<Searchword> searchword) {
        this.searchword = searchword;
    }
    public List<Searchword> getSearchword() {
        return searchword;
    }

    public void setHotword(List<Hotword> hotword) {
        this.hotword = hotword;
    }
    public List<Hotword> getHotword() {
        return hotword;
    }

    public static class Searchword {

        private long id;
        private String name;
        private long startTime;
        private long endTime;
        private long sort;
        private int type;
        private String title;
        private String content;
        private int refType;
        private String refId;
        private String linkUrl;
        private String imageUrl;
        private String imageTitle;
        private String refObject;
        private String productCode;
        private String tabType;
        private String probability;
        private String assocId;
        private String cacheTimeStr;
        private String logoUrl;
        private String label;
        private String labels;
        private int labelRule;
        private int showType;
        private int platform;
        private String channelCode;
        private String countdown;
        private boolean goods;
        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }
        public long getStartTime() {
            return startTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }
        public long getEndTime() {
            return endTime;
        }

        public void setSort(long sort) {
            this.sort = sort;
        }
        public long getSort() {
            return sort;
        }

        public void setType(int type) {
            this.type = type;
        }
        public int getType() {
            return type;
        }

        public void setTitle(String title) {
            this.title = title;
        }
        public String getTitle() {
            return title;
        }

        public void setContent(String content) {
            this.content = content;
        }
        public String getContent() {
            return content;
        }

        public void setRefType(int refType) {
            this.refType = refType;
        }
        public int getRefType() {
            return refType;
        }

        public void setRefId(String refId) {
            this.refId = refId;
        }
        public String getRefId() {
            return refId;
        }

        public void setLinkUrl(String linkUrl) {
            this.linkUrl = linkUrl;
        }
        public String getLinkUrl() {
            return linkUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }
        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageTitle(String imageTitle) {
            this.imageTitle = imageTitle;
        }
        public String getImageTitle() {
            return imageTitle;
        }

        public void setRefObject(String refObject) {
            this.refObject = refObject;
        }
        public String getRefObject() {
            return refObject;
        }

        public void setProductCode(String productCode) {
            this.productCode = productCode;
        }
        public String getProductCode() {
            return productCode;
        }

        public void setTabType(String tabType) {
            this.tabType = tabType;
        }
        public String getTabType() {
            return tabType;
        }

        public void setProbability(String probability) {
            this.probability = probability;
        }
        public String getProbability() {
            return probability;
        }

        public void setAssocId(String assocId) {
            this.assocId = assocId;
        }
        public String getAssocId() {
            return assocId;
        }

        public void setCacheTimeStr(String cacheTimeStr) {
            this.cacheTimeStr = cacheTimeStr;
        }
        public String getCacheTimeStr() {
            return cacheTimeStr;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }
        public String getLogoUrl() {
            return logoUrl;
        }

        public void setLabel(String label) {
            this.label = label;
        }
        public String getLabel() {
            return label;
        }

        public void setLabels(String labels) {
            this.labels = labels;
        }
        public String getLabels() {
            return labels;
        }

        public void setLabelRule(int labelRule) {
            this.labelRule = labelRule;
        }
        public int getLabelRule() {
            return labelRule;
        }

        public void setShowType(int showType) {
            this.showType = showType;
        }
        public int getShowType() {
            return showType;
        }

        public void setPlatform(int platform) {
            this.platform = platform;
        }
        public int getPlatform() {
            return platform;
        }

        public void setChannelCode(String channelCode) {
            this.channelCode = channelCode;
        }
        public String getChannelCode() {
            return channelCode;
        }

        public void setCountdown(String countdown) {
            this.countdown = countdown;
        }
        public String getCountdown() {
            return countdown;
        }

        public void setGoods(boolean goods) {
            this.goods = goods;
        }
        public boolean getGoods() {
            return goods;
        }

    }

    public static class Hotword {

        private long id;
        private String name;
        private long startTime;
        private long endTime;
        private long sort;
        private int type;
        private String title;
        private String content;
        private int refType;
        private String refId;
        private String linkUrl;
        private String imageUrl;
        private String imageTitle;
        private String refObject;
        private String productCode;
        private String tabType;
        private String probability;
        private String assocId;
        private String cacheTimeStr;
        private String logoUrl;
        private String label;
        private String labels;
        private int labelRule;
        private int showType;
        private int platform;
        private String channelCode;
        private String countdown;
        private boolean goods;
        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }
        public long getStartTime() {
            return startTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }
        public long getEndTime() {
            return endTime;
        }

        public void setSort(long sort) {
            this.sort = sort;
        }
        public long getSort() {
            return sort;
        }

        public void setType(int type) {
            this.type = type;
        }
        public int getType() {
            return type;
        }

        public void setTitle(String title) {
            this.title = title;
        }
        public String getTitle() {
            return title;
        }

        public void setContent(String content) {
            this.content = content;
        }
        public String getContent() {
            return content;
        }

        public void setRefType(int refType) {
            this.refType = refType;
        }
        public int getRefType() {
            return refType;
        }

        public void setRefId(String refId) {
            this.refId = refId;
        }
        public String getRefId() {
            return refId;
        }

        public void setLinkUrl(String linkUrl) {
            this.linkUrl = linkUrl;
        }
        public String getLinkUrl() {
            return linkUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }
        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageTitle(String imageTitle) {
            this.imageTitle = imageTitle;
        }
        public String getImageTitle() {
            return imageTitle;
        }

        public void setRefObject(String refObject) {
            this.refObject = refObject;
        }
        public String getRefObject() {
            return refObject;
        }

        public void setProductCode(String productCode) {
            this.productCode = productCode;
        }
        public String getProductCode() {
            return productCode;
        }

        public void setTabType(String tabType) {
            this.tabType = tabType;
        }
        public String getTabType() {
            return tabType;
        }

        public void setProbability(String probability) {
            this.probability = probability;
        }
        public String getProbability() {
            return probability;
        }

        public void setAssocId(String assocId) {
            this.assocId = assocId;
        }
        public String getAssocId() {
            return assocId;
        }

        public void setCacheTimeStr(String cacheTimeStr) {
            this.cacheTimeStr = cacheTimeStr;
        }
        public String getCacheTimeStr() {
            return cacheTimeStr;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }
        public String getLogoUrl() {
            return logoUrl;
        }

        public void setLabel(String label) {
            this.label = label;
        }
        public String getLabel() {
            return label;
        }

        public void setLabels(String labels) {
            this.labels = labels;
        }
        public String getLabels() {
            return labels;
        }

        public void setLabelRule(int labelRule) {
            this.labelRule = labelRule;
        }
        public int getLabelRule() {
            return labelRule;
        }

        public void setShowType(int showType) {
            this.showType = showType;
        }
        public int getShowType() {
            return showType;
        }

        public void setPlatform(int platform) {
            this.platform = platform;
        }
        public int getPlatform() {
            return platform;
        }

        public void setChannelCode(String channelCode) {
            this.channelCode = channelCode;
        }
        public String getChannelCode() {
            return channelCode;
        }

        public void setCountdown(String countdown) {
            this.countdown = countdown;
        }
        public String getCountdown() {
            return countdown;
        }

        public void setGoods(boolean goods) {
            this.goods = goods;
        }
        public boolean getGoods() {
            return goods;
        }

    }

}
