package cn.walmart.app.wemmodel.event;

public class CategoryEvent extends BaseEvent {

    private String categoryId;//一级类目id

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }
}
