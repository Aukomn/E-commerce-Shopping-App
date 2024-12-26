package cn.walmart.app.wemcart.model;

public class ItemList {
    public String itemId;
public ItemList(){}
    public ItemList(String itemId) {
        this.itemId = itemId;
    }

    public String getitemId() {
        return itemId;
    }

    public void setitemId(String itemId) {
        this.itemId = itemId;
    }
}
