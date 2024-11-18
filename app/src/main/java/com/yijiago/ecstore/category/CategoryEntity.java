package com.yijiago.ecstore.category;

import com.blankj.utilcode.util.ObjectUtils;
import com.yijiago.ecstore.base.BaseReq;

import java.io.Serializable;
import java.util.List;

public class CategoryEntity extends BaseReq<CategoryEntity> implements Serializable {

    private Long id;
    private List<CategoryList> categoryList;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<CategoryList> getCategoryList() {
        if(!ObjectUtils.isEmpty(categoryList)){
            categoryList.get(0).setChecked(true);
        }
        return categoryList;
    }

    public void setCategoryList(List<CategoryList> categoryList) {
        this.categoryList = categoryList;
    }



    public static class CategoryList implements Serializable {
        private Long id;
        private String categoryCode;
        private Integer level;
        private String name;
        private Long parentId;
        private String pictureUrl;
        private boolean isChecked = false;

        public boolean isChecked() {
            return isChecked;
        }

        public void setChecked(boolean checked) {
            isChecked = checked;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getCategoryCode() {
            return categoryCode;
        }

        public void setCategoryCode(String categoryCode) {
            this.categoryCode = categoryCode;
        }

        public Integer getLevel() {
            return level;
        }

        public void setLevel(Integer level) {
            this.level = level;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Long getParentId() {
            return parentId;
        }

        public void setParentId(Long parentId) {
            this.parentId = parentId;
        }

        public String getPictureUrl() {
            return pictureUrl;
        }

        public void setPictureUrl(String pictureUrl) {
            this.pictureUrl = pictureUrl;
        }
    }

//    private String code;
//    private String message;
//    private String errMsg;
//    private DataDTO data;
//    private String stackTrace;
//
//    public static class DataDTO {
//        private List<Object> productList;
//        private Object recommendStore;
//        private Object o2oRecommendStore;
//        private Object navCategoryTreeResult;
//        private Object brandResult;
//        private Object promotionTypeResult;
//        private List<?> salesAttributeResult;
//        private List<?> productAttributeResultList;
//        private List<?> distributionModes;
//        private Object sortByList;
//        private Object hotwordsRecommended;
//        private Object sortBy;
//        private Object totalCount;
//        private Object costTime;
//        private Object cacheInfo;
//        private Object zeroRecommendWord;
//        private Object zeroRecommendResult;
//        private Object maybeInterestedKeywords;
//        private Object sequenceId;
//        private Object hasMore;
//    }


}
