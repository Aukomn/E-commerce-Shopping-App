package com.yijiago.ecstore.platform.goods.bean;

import java.util.List;

public class AttributeProductListAttrData {

    private long id;
    private long attId;
    private String attName;
    private String attName2;
    private int attType;
    private int enableAdd;
    private int level;
    private boolean required;
    private int inputType;
    private String value;
    private String categoryId;
    private long mpId;
    private List<Items> items;
    private int removed;
    public void setId(long id) {
        this.id = id;
    }
    public long getId() {
        return id;
    }

    public void setAttId(long attId) {
        this.attId = attId;
    }
    public long getAttId() {
        return attId;
    }

    public void setAttName(String attName) {
        this.attName = attName;
    }
    public String getAttName() {
        return attName;
    }

    public void setAttName2(String attName2) {
        this.attName2 = attName2;
    }
    public String getAttName2() {
        return attName2;
    }

    public void setAttType(int attType) {
        this.attType = attType;
    }
    public int getAttType() {
        return attType;
    }

    public void setEnableAdd(int enableAdd) {
        this.enableAdd = enableAdd;
    }
    public int getEnableAdd() {
        return enableAdd;
    }

    public void setLevel(int level) {
        this.level = level;
    }
    public int getLevel() {
        return level;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }
    public boolean getRequired() {
        return required;
    }

    public void setInputType(int inputType) {
        this.inputType = inputType;
    }
    public int getInputType() {
        return inputType;
    }

    public void setValue(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }
    public String getCategoryId() {
        return categoryId;
    }

    public void setMpId(long mpId) {
        this.mpId = mpId;
    }
    public long getMpId() {
        return mpId;
    }

    public void setItems(List<Items> items) {
        this.items = items;
    }
    public List<Items> getItems() {
        return items;
    }

    public void setRemoved(int removed) {
        this.removed = removed;
    }
    public int getRemoved() {
        return removed;
    }

    public class Items {

        private String code;
        private String value;
        private String valueLan2;
        private int sortValue;
        private int isAdded;
        private boolean checked;
        private boolean readonly;
        public void setCode(String code) {
            this.code = code;
        }
        public String getCode() {
            return code;
        }

        public void setValue(String value) {
            this.value = value;
        }
        public String getValue() {
            return value;
        }

        public void setValueLan2(String valueLan2) {
            this.valueLan2 = valueLan2;
        }
        public String getValueLan2() {
            return valueLan2;
        }

        public void setSortValue(int sortValue) {
            this.sortValue = sortValue;
        }
        public int getSortValue() {
            return sortValue;
        }

        public void setIsAdded(int isAdded) {
            this.isAdded = isAdded;
        }
        public int getIsAdded() {
            return isAdded;
        }

        public void setChecked(boolean checked) {
            this.checked = checked;
        }
        public boolean getChecked() {
            return checked;
        }

        public void setReadonly(boolean readonly) {
            this.readonly = readonly;
        }
        public boolean getReadonly() {
            return readonly;
        }

    }

}
