package com.yijiago.ecstore.platform.cart.bean;

import java.util.List;

public class CartAdSourceBean {

    private String code;
    private String message;
    private String errMsg;
    private Data data;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public void setErrMsg(String errMsg) {
        this.errMsg = errMsg;
    }
    public String getErrMsg() {
        return errMsg;
    }

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public static class Data {

        private List<Cart_list_1> cart_list_1;
        private List<Cart_list_0> cart_list_0;
        private List<ShiliOldStreetPlus> ShiliOldStreetPlus;
        private List<Cart_list_5> cart_list_5;
        private List<Cart_list_2> cart_list_2;
        public void setCart_list_1(List<Cart_list_1> cart_list_1) {
            this.cart_list_1 = cart_list_1;
        }
        public List<Cart_list_1> getCart_list_1() {
            return cart_list_1;
        }

        public void setCart_list_0(List<Cart_list_0> cart_list_0) {
            this.cart_list_0 = cart_list_0;
        }
        public List<Cart_list_0> getCart_list_0() {
            return cart_list_0;
        }

        public void setShiliOldStreetPlus(List<ShiliOldStreetPlus> ShiliOldStreetPlus) {
            this.ShiliOldStreetPlus = ShiliOldStreetPlus;
        }
        public List<ShiliOldStreetPlus> getShiliOldStreetPlus() {
            return ShiliOldStreetPlus;
        }

        public void setCart_list_5(List<Cart_list_5> cart_list_5) {
            this.cart_list_5 = cart_list_5;
        }
        public List<Cart_list_5> getCart_list_5() {
            return cart_list_5;
        }

        public void setCart_list_2(List<Cart_list_2> cart_list_2) {
            this.cart_list_2 = cart_list_2;
        }
        public List<Cart_list_2> getCart_list_2() {
            return cart_list_2;
        }

    }

    public static class Cart_list_1 {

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

    public static class Cart_list_0 {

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

    public static class ShiliOldStreetPlus {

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

    public static class Cart_list_5 {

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

    public static class Cart_list_2 {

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
