/**
 * Copyright 2020 bejson.com
 */
package cn.walmart.app.wemorder.order.aftersales.bean;

/**
 * Auto-generated: 2021-06-07 15:30:53
 *
 * @author bejson.com (i@bejson.com)
 * @website http://www.bejson.com/java2pojo/
 */
public class RefundCauseBean {

    private String id;
    private String pool;
    private String category;
    private String parentCode;
    private String code;
    private String name;
    private String dataType;
    private String language;
    private String sort;
    private String children;
    private boolean check;

    private String applyReasonName;
    private int applyReasonId;
    private int needUploadPic;
    public void setApplyReasonName(String applyReasonName) {
        this.applyReasonName = applyReasonName;
    }
    public String getApplyReasonName() {
        return applyReasonName;
    }

    public void setApplyReasonId(int applyReasonId) {
        this.applyReasonId = applyReasonId;
    }
    public int getApplyReasonId() {
        return applyReasonId;
    }

    public void setNeedUploadPic(int needUploadPic) {
        this.needUploadPic = needUploadPic;
    }
    public int getNeedUploadPic() {
        return needUploadPic;
    }

    public void setCheck(boolean check) {
        this.check = check;
    }
    public boolean getCheck() {
        return check;
    }

    public void setId(String id) {
        this.id = id;
    }
    public String getId() {
        return id;
    }

    public void setPool(String pool) {
        this.pool = pool;
    }
    public String getPool() {
        return pool;
    }

    public void setCategory(String category) {
        this.category = category;
    }
    public String getCategory() {
        return category;
    }

    public void setParentCode(String parentCode) {
        this.parentCode = parentCode;
    }
    public String getParentCode() {
        return parentCode;
    }

    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setName(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }
    public String getDataType() {
        return dataType;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
    public String getLanguage() {
        return language;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }
    public String getSort() {
        return sort;
    }

    public void setChildren(String children) {
        this.children = children;
    }
    public String getChildren() {
        return children;
    }

}