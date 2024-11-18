package com.yijiago.ecstore.platform.search.bean;

public class IconBean {
    private String bgColor;//背景颜色
    private String fontColor;//字体颜色
    private String iconText;//标签文字
    private int operateType;//门店的经营类型

    public String getBgColor() {
        return bgColor;
    }

    public IconBean setBgColor(String bgColor) {
        this.bgColor = bgColor;
        return this;
    }

    public String getFontColor() {
        return fontColor;
    }

    public IconBean setFontColor(String fontColor) {
        this.fontColor = fontColor;
        return this;
    }

    public String getIconText() {
        return iconText;
    }

    public IconBean setIconText(String iconText) {
        this.iconText = iconText;
        return this;
    }

    public int getOperateType() {
        return operateType;
    }

    public IconBean setOperateType(int operateType) {
        this.operateType = operateType;
        return this;
    }
}
