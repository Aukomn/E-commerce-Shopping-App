package cn.walmart.app.platform.usercenter.bean;

public class SATISFACTIONDataBean {


    public String id;
    public Object pool;
    public String category;
    public Object parentCode;
    public String code;
    public String name;
    public String dataType;
    public String language;
    public int sort;
    public Object children;
    private  boolean isSelect=false;

    public boolean isSelect() {
        return isSelect;
    }

    public void setSelect(boolean select) {
        isSelect = select;
    }
}
