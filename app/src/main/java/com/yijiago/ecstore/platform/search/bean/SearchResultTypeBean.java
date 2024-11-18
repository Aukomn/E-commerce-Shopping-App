package com.yijiago.ecstore.platform.search.bean;

public class SearchResultTypeBean {
    private String sortType;//筛选条件
    private String name;//名称

    public SearchResultTypeBean(String name,String sortType){
        this.name = name;
        this.sortType = sortType;
    }

    public String getSortType() {
        return sortType;
    }

    public void setSortType(String sortType) {
        this.sortType = sortType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
