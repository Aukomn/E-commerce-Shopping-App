package com.yijiago.ecstore.platform.home.bean;

import java.util.List;

/**
 * 图片导航
 */
public class NavigationBean {

    private String src;
    private Link link;
    private String text;
    private String textColor;
    private String icontext;
    public void setSrc(String src) {
        this.src = src;
    }
    public String getSrc() {
        return src;
    }

    public void setLink(Link link) {
        this.link = link;
    }
    public Link getLink() {
        return link;
    }

    public void setText(String text) {
        this.text = text;
    }
    public String getText() {
        return text;
    }
    public void setTextColor(String textColor) {
        this.textColor = textColor;
    }
    public String getTextColor() {
        return textColor;
    }
    public void setIcontext(String icontext) {
        this.icontext = icontext;
    }
    public String getIcontext() {
        return icontext;
    }
}
