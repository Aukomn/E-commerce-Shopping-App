package com.yijiago.ecstore.platform.cart.bean;

public class CartAdSourceItemBean {

    //文描
    private String descriptionContent;
    //活动
    private String operationContent;
    private String linkUrl;
    private int channelType = -1;

    public int getChannelType() {
        return channelType;
    }

    public void setChannelType(int channelType) {
        this.channelType = channelType;
    }

    public String getDescriptionContent() {
        return descriptionContent;
    }

    public String getOperationContent() {
        return operationContent;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setDescriptionContent(String descriptionContent) {
        this.descriptionContent = descriptionContent;
    }

    public void setOperationContent(String operationContent) {
        this.operationContent = operationContent;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

}
