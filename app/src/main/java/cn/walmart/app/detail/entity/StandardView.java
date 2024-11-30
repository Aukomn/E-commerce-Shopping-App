package cn.walmart.app.detail.entity;

import java.util.List;

public class StandardView {

    private String title;
    private List<Standard> list;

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
}
