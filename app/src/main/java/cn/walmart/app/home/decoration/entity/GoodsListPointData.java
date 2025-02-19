package cn.walmart.app.home.decoration.entity;

public class GoodsListPointData {
    private String moduleId;
    private String title;
    private int index;
    private String tabsTitle;
    private int tabsIndex;

    public String getModuleId() {
        return moduleId;
    }

    public void setModuleId(String moduleId) {
        this.moduleId = moduleId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public String getTabsTitle() {
        return tabsTitle;
    }

    public void setTabsTitle(String tabsTitle) {
        this.tabsTitle = tabsTitle;
    }

    public int getTabsIndex() {
        return tabsIndex;
    }

    public void setTabsIndex(int tabsIndex) {
        this.tabsIndex = tabsIndex;
    }
}
