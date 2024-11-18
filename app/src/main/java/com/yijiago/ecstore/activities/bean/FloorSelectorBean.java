package com.yijiago.ecstore.activities.bean;

import java.util.List;

public class FloorSelectorBean {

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

        private String code;
        private long companyId;
        private long createTime;
        private String createUserid;
        private String createUsername;
        private long id;
        private int isDeleted;
        private int level;
        private String name;
        private long navId;
        private int sortType;
        private String updateTime;
        private String updateUserid;
        private String updateUsername;
        public void setCode(String code) {
            this.code = code;
        }
        public String getCode() {
            return code;
        }

        public void setCompanyId(long companyId) {
            this.companyId = companyId;
        }
        public long getCompanyId() {
            return companyId;
        }

        public void setCreateTime(long createTime) {
            this.createTime = createTime;
        }
        public long getCreateTime() {
            return createTime;
        }

        public void setCreateUserid(String createUserid) {
            this.createUserid = createUserid;
        }
        public String getCreateUserid() {
            return createUserid;
        }

        public void setCreateUsername(String createUsername) {
            this.createUsername = createUsername;
        }
        public String getCreateUsername() {
            return createUsername;
        }

        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setIsDeleted(int isDeleted) {
            this.isDeleted = isDeleted;
        }
        public int getIsDeleted() {
            return isDeleted;
        }

        public void setLevel(int level) {
            this.level = level;
        }
        public int getLevel() {
            return level;
        }

        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setNavId(long navId) {
            this.navId = navId;
        }
        public long getNavId() {
            return navId;
        }

        public void setSortType(int sortType) {
            this.sortType = sortType;
        }
        public int getSortType() {
            return sortType;
        }

        public void setUpdateTime(String updateTime) {
            this.updateTime = updateTime;
        }
        public String getUpdateTime() {
            return updateTime;
        }

        public void setUpdateUserid(String updateUserid) {
            this.updateUserid = updateUserid;
        }
        public String getUpdateUserid() {
            return updateUserid;
        }

        public void setUpdateUsername(String updateUsername) {
            this.updateUsername = updateUsername;
        }
        public String getUpdateUsername() {
            return updateUsername;
        }

    }

}
