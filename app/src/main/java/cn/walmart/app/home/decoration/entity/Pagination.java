package cn.walmart.app.home.decoration.entity;

public class Pagination {

    public int pageSize = 20;
    public int pageNum;
    public String moduleId;
    public String sequenceId;
    public boolean hasMore;
    public Throwable throwable;

    public Pagination() {
        init();
    }

    public void init() {
        pageNum = 1;
        hasMore = true;
        moduleId = "";
        sequenceId = "";
        throwable = null;
    }

}
