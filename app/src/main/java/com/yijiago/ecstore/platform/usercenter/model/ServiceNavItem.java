package com.yijiago.ecstore.platform.usercenter.model;

public class ServiceNavItem {

    private String title;

    private String subTitle;

    private int src;

    public ServiceNavItem(String title, String subTitle, int src) {
        this.title = title;
        this.subTitle = subTitle;
        this.src = src;
    }

    public ServiceNavItem(String title, int src) {
        this.title = title;
        this.src = src;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubTitle() {
        return subTitle;
    }

    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    public int getSrc() {
        return src;
    }

    public void setSrc(int src) {
        this.src = src;
    }
}
