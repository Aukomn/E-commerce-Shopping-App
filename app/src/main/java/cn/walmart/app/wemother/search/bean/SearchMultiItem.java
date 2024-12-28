package cn.walmart.app.wemother.search.bean;

/**
 * 搜索结果页分类
 */
public class SearchMultiItem {

    private int itemType;

    private final SearchAllDataBean module;

    private String mKeyword;

    public SearchMultiItem(int itemType, SearchAllDataBean module) {
        super();
        this.itemType = itemType;
        this.module = module;
    }

    public SearchMultiItem(int itemType, SearchAllDataBean module, String mKeyword) {
        super();
        this.itemType = itemType;
        this.module = module;
        this.mKeyword = mKeyword;
    }


    public int getItemType() {
        return itemType;
    }

    public void setItemType(int itemType) {
        this.itemType = itemType;
    }

    public SearchAllDataBean getModule() {
        return module;
    }

    public String getKeyword() {
        return mKeyword;
    }
}