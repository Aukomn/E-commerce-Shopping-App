package com.yijiago.ecstore.platform.home.bean;

/**
 * Copyright 2024 bejson.com
 */

public class ListBean {

    private String img;
    private LinkBean link;
    private String name;
    private String imgSrc;
    private boolean open;
    private String icon;
    private String text;
    public void setText(String text) {
        this.text = text;
    }
    public String getText() {
        return text;
    }
    public void setIcon(String icon) {
        this.icon = icon;
    }
    public String getIcon() {
        return icon;
    }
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

    public void setName(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }

    public void setImgSrc(String imgSrc) {
        this.imgSrc = imgSrc;
    }
    public String getImgSrc() {
        return imgSrc;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }
    public boolean getOpen() {
        return open;
    }

}
