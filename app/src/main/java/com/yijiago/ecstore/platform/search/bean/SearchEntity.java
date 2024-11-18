package com.yijiago.ecstore.platform.search.bean;

import com.yijiago.ecstore.category.CategoryProductEntity;

import java.io.Serializable;
import java.util.List;

public class SearchEntity implements Serializable {

    public List<CategoryProductEntity> productList;
    public List<?> navCategoryTreeResult;
    public List<BrandResultDTO> brandResult;
    public Object promotionTypeResult;
    public List<?> salesAttributeResult;
    public List<?> productAttributeResultList;
    public List<?> distributionModes;
    public List<?> hotwordsRecommended;
    public Object sortBy;
    public Integer totalCount;
    public Integer costTime;
    public Object cacheInfo;
    public Object zeroRecommendWord;
    public Object zeroRecommendResult;
    public Object maybeInterestedKeywords;
    public String sequenceId;
    public Object hasMore;




    public static class BrandResultDTO {
        public Long id;
        public String name;
        public String englishName;
        public Integer count;
        public String logo;
    }
}
