package cn.walmart.app.wemhome.bean;

import cn.walmart.app.wemwidget.LinkBean;

public class HeatMapCoordinate {

    private double x1;
    private double x2;
    private LinkBean link;
    private double y1;
    private double y2;
    private boolean open;

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public void setX1(double x1) {
        this.x1 = x1;
    }
    public double getX1() {
        return x1;
    }

    public void setX2(double x2) {
        this.x2 = x2;
    }
    public double getX2() {
        return x2;
    }

    public void setLink(LinkBean link) {
        this.link = link;
    }
    public LinkBean getLink() {
        return link;
    }

    public void setY1(double y1) {
        this.y1 = y1;
    }
    public double getY1() {
        return y1;
    }

    public void setY2(double y2) {
        this.y2 = y2;
    }
    public double getY2() {
        return y2;
    }

}