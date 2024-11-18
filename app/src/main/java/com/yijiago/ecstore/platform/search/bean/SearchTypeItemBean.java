package com.yijiago.ecstore.platform.search.bean;

import java.util.List;

public class SearchTypeItemBean {

    private int id;
    private String text;
    private String pic;
    private String pic2;
    public void setId(int id) {
        this.id = id;
    }
    public int getId() {
        return id;
    }

    public void setText(String text) {
        this.text = text;
    }
    public String getText() {
        return text;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }
    public String getPic() {
        return pic;
    }

    public void setPic2(String pic2) {
        this.pic2 = pic2;
    }
    public String getPic2() {
        return pic2;
    }

}