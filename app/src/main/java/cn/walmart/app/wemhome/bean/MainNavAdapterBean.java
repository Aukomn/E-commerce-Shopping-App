package cn.walmart.app.wemhome.bean;

import cn.walmart.app.wemwidget.LinkBean;

public class MainNavAdapterBean {
    String id;
    String icon;
    String name;
    String fontColor;
    int fontSize;
    LinkBean link;
    boolean showMark;
    String markColor;
    String markImg;
    String markTitle;

    public boolean isShowMark() {
        return showMark;
    }

    public void setShowMark(boolean showMark) {
        this.showMark = showMark;
    }

    public String getMarkColor() {
        return markColor;
    }

    public void setMarkColor(String markColor) {
        this.markColor = markColor;
    }

    public String getMarkImg() {
        return markImg;
    }

    public void setMarkImg(String markImg) {
        this.markImg = markImg;
    }

    public String getMarkTitle() {
        return markTitle;
    }

    public void setMarkTitle(String markTitle) {
        this.markTitle = markTitle;
    }

    public String getFontColor() {
        return fontColor;
    }

    public void setFontColor(String fontColor) {
        this.fontColor = fontColor;
    }

    public int getFontSize() {
        return fontSize;
    }

    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LinkBean getLink() {
        return link;
    }

    public void setLink(LinkBean click) {
        this.link = click;
    }
}
