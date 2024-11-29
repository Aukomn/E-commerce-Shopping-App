package cn.walmart.app.detail.entity;

import java.util.List;

public class Standard {

    private String standardName;
    private List<StandardAttr> standardList;

    public Standard(String standardName, List<StandardAttr> standardList) {
        this.standardName = standardName;
        this.standardList = standardList;
    }

    public List<StandardAttr> getStandardList() {
        return standardList;
    }

    public void setStandardList(List<StandardAttr> standardList) {
        this.standardList = standardList;
    }

    public String getStandardName() {
        return standardName;
    }

    public void setStandardName(String standardName) {
        this.standardName = standardName;
    }

}
