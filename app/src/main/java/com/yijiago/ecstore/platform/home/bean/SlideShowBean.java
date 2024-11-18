package com.yijiago.ecstore.platform.home.bean;


//单行多图
public class SlideShowBean {

    private String src;
    private String desc;
    private Link link;
    public void setSrc(String src) {
        this.src = src;
    }
    public String getSrc() {
        return src;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
    public String getDesc() {
        return desc;
    }

    public void setLink(Link link) {
        this.link = link;
    }
    public Link getLink() {
        return link;
    }

}