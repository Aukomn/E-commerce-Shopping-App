package cn.walmart.app.wemother.group.bean;

import java.util.List;

public class GroupPeriodList {

    private String code;
    private String message;
    private List<GroupGoodsListBean> data;
    private int total;
    private int totalPages;
    private boolean success;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public void setData(List<GroupGoodsListBean> data) {
        this.data = data;
    }
    public List<GroupGoodsListBean> getData() {
        return data;
    }

    public void setTotal(int total) {
        this.total = total;
    }
    public int getTotal() {
        return total;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }
    public int getTotalPages() {
        return totalPages;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

}
