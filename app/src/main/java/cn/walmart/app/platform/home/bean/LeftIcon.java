package cn.walmart.app.platform.home.bean;

import cn.walmart.app.wemwidget.LinkBean;

public class LeftIcon {

    private String img;
    private LinkBean link;
    private String defaultUrl;
    public void setImg(String img) {
        this.img = img;
    }
    public String getImg() {
        return img;
    }

    public void setLink(LinkBean link) {
        this.link = link;
    }
    public LinkBean getLink() {
        return link;
    }

    public void setDefaultUrl(String defaultUrl) {
        this.defaultUrl = defaultUrl;
    }
    public String getDefaultUrl() {
        return defaultUrl;
    }

}