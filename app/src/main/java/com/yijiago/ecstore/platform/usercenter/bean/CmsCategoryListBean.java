package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.List;

public class CmsCategoryListBean {

    private List<ChildrenBean> children;

    public List<ChildrenBean> getChildren() {
        return children;
    }

    public void setChildren(List<ChildrenBean> children) {
        this.children = children;
    }

    public static class ChildrenBean {

        private List<ArticleByCategoryBean> child_list;

        private String categoryCode;
        private String categoryName;
        private int categoryType;
        private int companyId;
        private long createTime;
        private String createUsername;
        private long id;
        private String images;
        private int isAvailable;
        private int isDeleted;
        private int isSystem;
        private int levelValue;
        private int sortValue;
        private long superCategory;

        public List<ArticleByCategoryBean> getChild_list() {
            return child_list;
        }

        public void setChild_list(List<ArticleByCategoryBean> child_list) {
            this.child_list = child_list;
        }

        public String getCategoryCode() {
            return categoryCode;
        }

        public void setCategoryCode(String categoryCode) {
            this.categoryCode = categoryCode;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public int getCategoryType() {
            return categoryType;
        }

        public void setCategoryType(int categoryType) {
            this.categoryType = categoryType;
        }

        public int getCompanyId() {
            return companyId;
        }

        public void setCompanyId(int companyId) {
            this.companyId = companyId;
        }

        public long getCreateTime() {
            return createTime;
        }

        public void setCreateTime(long createTime) {
            this.createTime = createTime;
        }

        public String getCreateUsername() {
            return createUsername;
        }

        public void setCreateUsername(String createUsername) {
            this.createUsername = createUsername;
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getImages() {
            return images;
        }

        public void setImages(String images) {
            this.images = images;
        }

        public int getIsAvailable() {
            return isAvailable;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }

        public int getIsDeleted() {
            return isDeleted;
        }

        public void setIsDeleted(int isDeleted) {
            this.isDeleted = isDeleted;
        }

        public int getIsSystem() {
            return isSystem;
        }

        public void setIsSystem(int isSystem) {
            this.isSystem = isSystem;
        }

        public int getLevelValue() {
            return levelValue;
        }

        public void setLevelValue(int levelValue) {
            this.levelValue = levelValue;
        }

        public int getSortValue() {
            return sortValue;
        }

        public void setSortValue(int sortValue) {
            this.sortValue = sortValue;
        }

        public long getSuperCategory() {
            return superCategory;
        }

        public void setSuperCategory(long superCategory) {
            this.superCategory = superCategory;
        }
    }
}