package cn.walmart.app.category;


import com.blankj.utilcode.util.ObjectUtils;

import java.io.Serializable;
import java.util.List;

public class SecondaryCategoryEntity implements Serializable {
    private long id;
    private String name;
    private String name_lan2;
    private String pictureUrl;
    private String listSort;
    private List<SecondaryCategoryEntity> children;
    private String count;

    private boolean isSelected = false;

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName_lan2() {
        return name_lan2;
    }

    public void setName_lan2(String name_lan2) {
        this.name_lan2 = name_lan2;
    }

    public String getPictureUrl() {
        return pictureUrl;
    }

    public void setPictureUrl(String pictureUrl) {
        this.pictureUrl = pictureUrl;
    }

    public String getListSort() {
        return listSort;
    }

    public void setListSort(String listSort) {
        this.listSort = listSort;
    }

    public List<SecondaryCategoryEntity> getChildren() {
//        if (!ObjectUtils.isEmpty(children)) {
//            children.get(0).setSelected(true);
//        }
        return children;
    }

    public void setChildren(List<SecondaryCategoryEntity> children) {
        this.children = children;
    }

    public String getCount() {
        return count;
    }

    public void setCount(String count) {
        this.count = count;
    }
}
