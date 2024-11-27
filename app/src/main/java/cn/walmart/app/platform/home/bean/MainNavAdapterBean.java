package cn.walmart.app.platform.home.bean;

public class MainNavAdapterBean {
    String id;
    String icon;
    String name;
    String fontColor;
    int fontSize;
    LinkBean link;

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
