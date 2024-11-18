package com.yijiago.ecstore.platform.search.bean;

import java.util.List;

public class SearchTypeBean {

    private String code;
    private List<Data> data;
    private String message;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setData(List<Data> data) {
        this.data = data;
    }
    public List<Data> getData() {
        return data;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public static class Data {

        private String children;
        private String companyId;
        private int id;
        private String isDeleted;
        private String key;
        private String note;
        private String parentKey;
        private String pool;
        private int sort;
        private String value;
        public void setChildren(String children) {
            this.children = children;
        }
        public String getChildren() {
            return children;
        }

        public void setCompanyId(String companyId) {
            this.companyId = companyId;
        }
        public String getCompanyId() {
            return companyId;
        }

        public void setId(int id) {
            this.id = id;
        }
        public int getId() {
            return id;
        }

        public void setIsDeleted(String isDeleted) {
            this.isDeleted = isDeleted;
        }
        public String getIsDeleted() {
            return isDeleted;
        }

        public void setKey(String key) {
            this.key = key;
        }
        public String getKey() {
            return key;
        }

        public void setNote(String note) {
            this.note = note;
        }
        public String getNote() {
            return note;
        }

        public void setParentKey(String parentKey) {
            this.parentKey = parentKey;
        }
        public String getParentKey() {
            return parentKey;
        }

        public void setPool(String pool) {
            this.pool = pool;
        }
        public String getPool() {
            return pool;
        }

        public void setSort(int sort) {
            this.sort = sort;
        }
        public int getSort() {
            return sort;
        }

        public void setValue(String value) {
            this.value = value;
        }
        public String getValue() {
            return value;
        }

    }

}