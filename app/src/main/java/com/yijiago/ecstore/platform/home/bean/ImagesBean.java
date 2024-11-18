package com.yijiago.ecstore.platform.home.bean;


//单列多图
public class ImagesBean {

    private int oriWidth;
    private int oriHeight;
    private String src;
    private Link link;
    private String desc;
    public void setOriWidth(int oriWidth) {
        this.oriWidth = oriWidth;
    }
    public int getOriWidth() {
        return oriWidth;
    }

    public void setOriHeight(int oriHeight) {
        this.oriHeight = oriHeight;
    }
    public int getOriHeight() {
        return oriHeight;
    }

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

    public void setDesc(String desc) {
        this.desc = desc;
    }
    public String getDesc() {
        return desc;
    }

}
