package cn.walmart.app.wemhome.bean;

import cn.walmart.app.wemwidget.LinkBean;

/**
 * 首页橱窗主题样式
 */
public class MagicCubeDataBean {
    private String subTitleNameColor;
    private String img;
    private int bgStyle;
    private int moveStyle;//是否开始滚动 1 向上滚动 2 无动效
    private String bgImg;
    private String subTitleName;
    private String titleName;
    private String bgColor;
    private String airColor;
    private String titleColor;
    private int airStyle;
    private String airTitle;
    private String airImg;
    private int moveCount;
    private String airTitleColor;
    private int selectionMethod;
    private int index;

    private LinkBean link;

    public String getSubTitleNameColor() {
        return subTitleNameColor;
    }

    public void setSubTitleNameColor(String subTitleNameColor) {
        this.subTitleNameColor = subTitleNameColor;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public int getBgStyle() {
        return bgStyle;
    }

    public void setBgStyle(int bgStyle) {
        this.bgStyle = bgStyle;
    }

    public int getMoveStyle() {
        return moveStyle;
    }

    public void setMoveStyle(int moveStyle) {
        this.moveStyle = moveStyle;
    }

    public String getBgImg() {
        return bgImg;
    }

    public void setBgImg(String bgImg) {
        this.bgImg = bgImg;
    }

    public String getSubTitleName() {
        return subTitleName;
    }

    public void setSubTitleName(String subTitleName) {
        this.subTitleName = subTitleName;
    }

    public String getTitleName() {
        return titleName;
    }

    public void setTitleName(String titleName) {
        this.titleName = titleName;
    }

    public String getBgColor() {
        return bgColor;
    }

    public void setBgColor(String bgColor) {
        this.bgColor = bgColor;
    }

    public String getAirColor() {
        return airColor;
    }

    public void setAirColor(String airColor) {
        this.airColor = airColor;
    }

    public String getTitleColor() {
        return titleColor;
    }

    public void setTitleColor(String titleColor) {
        this.titleColor = titleColor;
    }

    public int getAirStyle() {
        return airStyle;
    }

    public void setAirStyle(int airStyle) {
        this.airStyle = airStyle;
    }

    public String getAirTitle() {
        return airTitle;
    }

    public void setAirTitle(String airTitle) {
        this.airTitle = airTitle;
    }

    public String getAirImg() {
        return airImg;
    }

    public void setAirImg(String airImg) {
        this.airImg = airImg;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public void setMoveCount(int moveCount) {
        this.moveCount = moveCount;
    }

    public String getAirTitleColor() {
        return airTitleColor;
    }

    public void setAirTitleColor(String airTitleColor) {
        this.airTitleColor = airTitleColor;
    }

    public int getSelectionMethod() {
        return selectionMethod;
    }

    public void setSelectionMethod(int selectionMethod) {
        this.selectionMethod = selectionMethod;
    }

    public LinkBean getLink() {
        return link;
    }

    public void setLink(LinkBean link) {
        this.link = link;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }
}
