package cn.walmart.app.wemother.goods.detail.model;

import com.chad.library.adapter.base.entity.MultiItemEntity;

import java.util.List;

public class StandardView implements MultiItemEntity {

    private String title;
    private List<Standard> list;
    private int type;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<Standard> getList() {
        return list;
    }

    public void setList(List<Standard> list) {
        this.list = list;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    @Override
    public int getItemType() {
        return getType();
    }

}
