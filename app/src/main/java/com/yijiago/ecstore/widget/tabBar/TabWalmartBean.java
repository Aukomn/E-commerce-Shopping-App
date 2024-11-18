package com.yijiago.ecstore.widget.tabBar;


public class TabWalmartBean {

    private String defaultIconPath;
    private String selectedIconPath;
    private String defaultSelectedIconPath;
    private String text;
    private String iconPath;
    private int pagePath;
    public void setDefaultIconPath(String defaultIconPath) {
        this.defaultIconPath = defaultIconPath;
    }
    public String getDefaultIconPath() {
        return defaultIconPath;
    }

    public void setSelectedIconPath(String selectedIconPath) {
        this.selectedIconPath = selectedIconPath;
    }
    public String getSelectedIconPath() {
        return selectedIconPath;
    }

    public void setDefaultSelectedIconPath(String defaultSelectedIconPath) {
        this.defaultSelectedIconPath = defaultSelectedIconPath;
    }
    public String getDefaultSelectedIconPath() {
        return defaultSelectedIconPath;
    }

    public void setText(String text) {
        this.text = text;
    }
    public String getText() {
        return text;
    }

    public void setIconPath(String iconPath) {
        this.iconPath = iconPath;
    }
    public String getIconPath() {
        return iconPath;
    }

    public void setPagePath(int pagePath) {
        this.pagePath = pagePath;
    }
    public int getPagePath() {
        return pagePath;
    }

}
