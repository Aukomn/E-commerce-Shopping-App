package cn.walmart.app.wemhome.bean;

import cn.walmart.app.wemwidget.LinkBean;

public class HeatMapDataBean {

    private double top;
    private double left;
    private LinkBean link;
    private double width;
    private double height;
    private boolean open;

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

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