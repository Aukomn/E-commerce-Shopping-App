package cn.walmart.app.platform.home.bean;

import cn.walmart.app.wemwidget.LinkBean;

/**
 * 轮播图
 */
public class PictureListBean {

    private String color;
    private String backgroundImg;
    private String src;
    private String imgSrc;
    private String endcolor;
    private LinkBean link;
    private int colorStyle;
    private int height;
    public void setColor(String color) {
        this.color = color;
    }
    public String getColor() {
        return color;
    }

    public void setBackgroundImg(String backgroundImg) {
        this.backgroundImg = backgroundImg;
    }
    public String getBackgroundImg() {
        return backgroundImg;
    }

    public void setSrc(String src) {
        this.src = src;
    }
    public String getSrc() {
        return src;
    }

    public void setEndcolor(String endcolor) {
        this.endcolor = endcolor;
    }
    public String getEndcolor() {
        return endcolor;
    }

    public void setLink(LinkBean link) {
        this.link = link;
    }
    public LinkBean getLink() {
        return link;
    }

    public void setColorStyle(int colorStyle) {
        this.colorStyle = colorStyle;
    }
    public int getColorStyle() {
        return colorStyle;
    }

    public void setHeight(int height) {
        this.height = height;
    }
    public int getHeight() {
        return height;
    }

    public String getImgSrc() {
        return imgSrc;
    }

    public void setImgSrc(String imgSrc) {
        this.imgSrc = imgSrc;
    }
}