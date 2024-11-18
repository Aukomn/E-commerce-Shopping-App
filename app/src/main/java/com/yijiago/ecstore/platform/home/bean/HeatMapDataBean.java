package com.yijiago.ecstore.platform.home.bean;

public class HeatMapDataBean {

    private double top;
    private double left;
    private LinkBean link;
    private double width;
    private double height;
    public void setTop(double top) {
        this.top = top;
    }
    public double getTop() {
        return top;
    }

    public void setLeft(double left) {
        this.left = left;
    }
    public double getLeft() {
        return left;
    }

    public void setLink(LinkBean link) {
        this.link = link;
    }
    public LinkBean getLink() {
        return link;
    }

    public void setWidth(double width) {
        this.width = width;
    }
    public double getWidth() {
        return width;
    }

    public void setHeight(double height) {
        this.height = height;
    }
    public double getHeight() {
        return height;
    }

}