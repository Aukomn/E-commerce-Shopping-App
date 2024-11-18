package com.yijiago.ecstore.group.bean;

import java.util.ArrayList;
import java.util.List;

public class GroupGoodsMessageBean {

    private String code;
    private String message;
    private ArrayList<GroupGoodsListBean> date=null;
    private int total;
    private int totalPages;
    private Boolean success;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public ArrayList<GroupGoodsListBean> getDate() {
        return date;
    }

    public void setDate(ArrayList<GroupGoodsListBean> date) {
        this.date = date;
    }
}
