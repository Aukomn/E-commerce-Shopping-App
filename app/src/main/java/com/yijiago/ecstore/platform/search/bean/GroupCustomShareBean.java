package com.yijiago.ecstore.platform.search.bean;

import java.util.List;


public class GroupCustomShareBean {


    private String code;
    private String message;
    private Object errMsg;
    private DataDTO data;
    private Object stackTrace;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getErrMsg() {
        return errMsg;
    }

    public void setErrMsg(Object errMsg) {
        this.errMsg = errMsg;
    }

    public DataDTO getData() {
        return data;
    }

    public void setData(DataDTO data) {
        this.data = data;
    }

    public Object getStackTrace() {
        return stackTrace;
    }

    public void setStackTrace(Object stackTrace) {
        this.stackTrace = stackTrace;
    }

    public static class DataDTO {
        private List<BrandResultDTO> brandResult;
        private Integer costTime;
        private List<?> navCategoryTreeResult;
        private List<AttributeResultDTO> attributeResult;
        private Object sortBy;
        private Object cacheInfo;
        private List<SortByListDTO> sortByList;
        private Integer totalCount;
        private List<ProductListDTO> productList;
        private List<?> hotwordsRecommended;

        public List<BrandResultDTO> getBrandResult() {
            return brandResult;
        }

        public void setBrandResult(List<BrandResultDTO> brandResult) {
            this.brandResult = brandResult;
        }

        public Integer getCostTime() {
            return costTime;
        }

        public void setCostTime(Integer costTime) {
            this.costTime = costTime;
        }

        public List<?> getNavCategoryTreeResult() {
            return navCategoryTreeResult;
        }

        public void setNavCategoryTreeResult(List<?> navCategoryTreeResult) {
            this.navCategoryTreeResult = navCategoryTreeResult;
        }

        public List<AttributeResultDTO> getAttributeResult() {
            return attributeResult;
        }

        public void setAttributeResult(List<AttributeResultDTO> attributeResult) {
            this.attributeResult = attributeResult;
        }

        public Object getSortBy() {
            return sortBy;
        }

        public void setSortBy(Object sortBy) {
            this.sortBy = sortBy;
        }

        public Object getCacheInfo() {
            return cacheInfo;
        }

        public void setCacheInfo(Object cacheInfo) {
            this.cacheInfo = cacheInfo;
        }

        public List<SortByListDTO> getSortByList() {
            return sortByList;
        }

        public void setSortByList(List<SortByListDTO> sortByList) {
            this.sortByList = sortByList;
        }

        public Integer getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(Integer totalCount) {
            this.totalCount = totalCount;
        }

        public List<ProductListDTO> getProductList() {
            return productList;
        }

        public void setProductList(List<ProductListDTO> productList) {
            this.productList = productList;
        }

        public List<?> getHotwordsRecommended() {
            return hotwordsRecommended;
        }

        public void setHotwordsRecommended(List<?> hotwordsRecommended) {
            this.hotwordsRecommended = hotwordsRecommended;
        }

        public static class BrandResultDTO {
            private Long id;
            private String name;
            private String englishName;
            private Integer count;
            private Object logo;

            public Long getId() {
                return id;
            }

            public void setId(Long id) {
                this.id = id;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public String getEnglishName() {
                return englishName;
            }

            public void setEnglishName(String englishName) {
                this.englishName = englishName;
            }

            public Integer getCount() {
                return count;
            }

            public void setCount(Integer count) {
                this.count = count;
            }

            public Object getLogo() {
                return logo;
            }

            public void setLogo(Object logo) {
                this.logo = logo;
            }
        }

        public static class AttributeResultDTO {
            private Long id;
            private String name;
            private List<AttributeValuesDTO> attributeValues;
            private Integer count;

            public Long getId() {
                return id;
            }

            public void setId(Long id) {
                this.id = id;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public List<AttributeValuesDTO> getAttributeValues() {
                return attributeValues;
            }

            public void setAttributeValues(List<AttributeValuesDTO> attributeValues) {
                this.attributeValues = attributeValues;
            }

            public Integer getCount() {
                return count;
            }

            public void setCount(Integer count) {
                this.count = count;
            }

            public static class AttributeValuesDTO {
                private Integer id;
                private String code;
                private String value;
                private Long attrId;
                private Integer count;
                private Integer sortValue;

                public Integer getId() {
                    return id;
                }

                public void setId(Integer id) {
                    this.id = id;
                }

                public String getCode() {
                    return code;
                }

                public void setCode(String code) {
                    this.code = code;
                }

                public String getValue() {
                    return value;
                }

                public void setValue(String value) {
                    this.value = value;
                }

                public Long getAttrId() {
                    return attrId;
                }

                public void setAttrId(Long attrId) {
                    this.attrId = attrId;
                }

                public Integer getCount() {
                    return count;
                }

                public void setCount(Integer count) {
                    this.count = count;
                }

                public Integer getSortValue() {
                    return sortValue;
                }

                public void setSortValue(Integer sortValue) {
                    this.sortValue = sortValue;
                }
            }
        }

        public static class SortByListDTO {
            private String sortTypeCode;
            private String sortTypeDesc;
            private String sortTypeShort;

            public String getSortTypeCode() {
                return sortTypeCode;
            }

            public void setSortTypeCode(String sortTypeCode) {
                this.sortTypeCode = sortTypeCode;
            }

            public String getSortTypeDesc() {
                return sortTypeDesc;
            }

            public void setSortTypeDesc(String sortTypeDesc) {
                this.sortTypeDesc = sortTypeDesc;
            }

            public String getSortTypeShort() {
                return sortTypeShort;
            }

            public void setSortTypeShort(String sortTypeShort) {
                this.sortTypeShort = sortTypeShort;
            }
        }

        public static class ProductListDTO {
            private Integer productId;
            private Long mpId;
            private String code;
            private String name;
            private Integer type;
            private Long brandId;
            private String brandName;
            private Long categoryId;
            private String categoryName;
            private Object merchantSeriesId;
            private Integer companyId;
            private Long merchantId;
            private String merchantName;
            private Integer merchantType;
            private Long storeId;
            private Object itemId;
            private String storeName;
            private Object saleType;
            private Double price;
            private Object marketPrice;
            private Integer stockNum;
            private Object lackOfStock;
            private Object titleIconTexts;
            private Object titleIconUrls;
            private Integer mpSalesVolume;
            private Integer volume4sale;
            private Object isAreaSale;
            private String picUrl;
            private Object videoUrl;
            private DataDTO.ProductListDTO.CommentInfoDTO commentInfo;
            private List<?> scripts;
            private Object attrVOS;
            private Integer typeOfProduct;
            private String url60x60;
            private String url100x100;
            private String url120x120;
            private String url160x160;
            private String url220x220;
            private String url300x300;
            private String url400x400;
            private String url500x500;
            private String url800x800;
            private Object englishName;
            private Integer combineType;
            private Integer minPrice;
            private Double merchantRate;
            private Integer storeStatus;
            private Object rank;
            private Object artNo;
            private Integer pointVolume4sale;
            private Object liveStatus;
            private Object expiryDateType;
            private Object expiryDateValue;
            private Object expiryDateUnit;
            private Object expiryDateTime;
            private Object packageNum;
            private Object packagePrice;
            private List<IconsDTO> icons;
            private String operateType;
            private Object typeOfOperation;
            private Object distance;
            private String logoUrl;
            private Integer inStoreFlag;
            private Object mCategoryIds;
            private Object cmsmoduleId;

            public Integer getProductId() {
                return productId;
            }

            public void setProductId(Integer productId) {
                this.productId = productId;
            }

            public Long getMpId() {
                return mpId;
            }

            public void setMpId(Long mpId) {
                this.mpId = mpId;
            }

            public String getCode() {
                return code;
            }

            public void setCode(String code) {
                this.code = code;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public Integer getType() {
                return type;
            }

            public void setType(Integer type) {
                this.type = type;
            }

            public Long getBrandId() {
                return brandId;
            }

            public void setBrandId(Long brandId) {
                this.brandId = brandId;
            }

            public String getBrandName() {
                return brandName;
            }

            public void setBrandName(String brandName) {
                this.brandName = brandName;
            }

            public Long getCategoryId() {
                return categoryId;
            }

            public void setCategoryId(Long categoryId) {
                this.categoryId = categoryId;
            }

            public String getCategoryName() {
                return categoryName;
            }

            public void setCategoryName(String categoryName) {
                this.categoryName = categoryName;
            }

            public Object getMerchantSeriesId() {
                return merchantSeriesId;
            }

            public void setMerchantSeriesId(Object merchantSeriesId) {
                this.merchantSeriesId = merchantSeriesId;
            }

            public Integer getCompanyId() {
                return companyId;
            }

            public void setCompanyId(Integer companyId) {
                this.companyId = companyId;
            }

            public Long getMerchantId() {
                return merchantId;
            }

            public void setMerchantId(Long merchantId) {
                this.merchantId = merchantId;
            }

            public String getMerchantName() {
                return merchantName;
            }

            public void setMerchantName(String merchantName) {
                this.merchantName = merchantName;
            }

            public Integer getMerchantType() {
                return merchantType;
            }

            public void setMerchantType(Integer merchantType) {
                this.merchantType = merchantType;
            }

            public Long getStoreId() {
                return storeId;
            }

            public void setStoreId(Long storeId) {
                this.storeId = storeId;
            }

            public Object getItemId() {
                return itemId;
            }

            public void setItemId(Object itemId) {
                this.itemId = itemId;
            }

            public String getStoreName() {
                return storeName;
            }

            public void setStoreName(String storeName) {
                this.storeName = storeName;
            }

            public Object getSaleType() {
                return saleType;
            }

            public void setSaleType(Object saleType) {
                this.saleType = saleType;
            }

            public Double getPrice() {
                return price;
            }

            public void setPrice(Double price) {
                this.price = price;
            }

            public Object getMarketPrice() {
                return marketPrice;
            }

            public void setMarketPrice(Object marketPrice) {
                this.marketPrice = marketPrice;
            }

            public Integer getStockNum() {
                return stockNum;
            }

            public void setStockNum(Integer stockNum) {
                this.stockNum = stockNum;
            }

            public Object getLackOfStock() {
                return lackOfStock;
            }

            public void setLackOfStock(Object lackOfStock) {
                this.lackOfStock = lackOfStock;
            }

            public Object getTitleIconTexts() {
                return titleIconTexts;
            }

            public void setTitleIconTexts(Object titleIconTexts) {
                this.titleIconTexts = titleIconTexts;
            }

            public Object getTitleIconUrls() {
                return titleIconUrls;
            }

            public void setTitleIconUrls(Object titleIconUrls) {
                this.titleIconUrls = titleIconUrls;
            }

            public Integer getMpSalesVolume() {
                return mpSalesVolume;
            }

            public void setMpSalesVolume(Integer mpSalesVolume) {
                this.mpSalesVolume = mpSalesVolume;
            }

            public Integer getVolume4sale() {
                return volume4sale;
            }

            public void setVolume4sale(Integer volume4sale) {
                this.volume4sale = volume4sale;
            }

            public Object getIsAreaSale() {
                return isAreaSale;
            }

            public void setIsAreaSale(Object isAreaSale) {
                this.isAreaSale = isAreaSale;
            }

            public String getPicUrl() {
                return picUrl;
            }

            public void setPicUrl(String picUrl) {
                this.picUrl = picUrl;
            }

            public Object getVideoUrl() {
                return videoUrl;
            }

            public void setVideoUrl(Object videoUrl) {
                this.videoUrl = videoUrl;
            }

            public CommentInfoDTO getCommentInfo() {
                return commentInfo;
            }

            public void setCommentInfo(CommentInfoDTO commentInfo) {
                this.commentInfo = commentInfo;
            }

            public List<?> getScripts() {
                return scripts;
            }

            public void setScripts(List<?> scripts) {
                this.scripts = scripts;
            }

            public Object getAttrVOS() {
                return attrVOS;
            }

            public void setAttrVOS(Object attrVOS) {
                this.attrVOS = attrVOS;
            }

            public Integer getTypeOfProduct() {
                return typeOfProduct;
            }

            public void setTypeOfProduct(Integer typeOfProduct) {
                this.typeOfProduct = typeOfProduct;
            }

            public String getUrl60x60() {
                return url60x60;
            }

            public void setUrl60x60(String url60x60) {
                this.url60x60 = url60x60;
            }

            public String getUrl100x100() {
                return url100x100;
            }

            public void setUrl100x100(String url100x100) {
                this.url100x100 = url100x100;
            }

            public String getUrl120x120() {
                return url120x120;
            }

            public void setUrl120x120(String url120x120) {
                this.url120x120 = url120x120;
            }

            public String getUrl160x160() {
                return url160x160;
            }

            public void setUrl160x160(String url160x160) {
                this.url160x160 = url160x160;
            }

            public String getUrl220x220() {
                return url220x220;
            }

            public void setUrl220x220(String url220x220) {
                this.url220x220 = url220x220;
            }

            public String getUrl300x300() {
                return url300x300;
            }

            public void setUrl300x300(String url300x300) {
                this.url300x300 = url300x300;
            }

            public String getUrl400x400() {
                return url400x400;
            }

            public void setUrl400x400(String url400x400) {
                this.url400x400 = url400x400;
            }

            public String getUrl500x500() {
                return url500x500;
            }

            public void setUrl500x500(String url500x500) {
                this.url500x500 = url500x500;
            }

            public String getUrl800x800() {
                return url800x800;
            }

            public void setUrl800x800(String url800x800) {
                this.url800x800 = url800x800;
            }

            public Object getEnglishName() {
                return englishName;
            }

            public void setEnglishName(Object englishName) {
                this.englishName = englishName;
            }

            public Integer getCombineType() {
                return combineType;
            }

            public void setCombineType(Integer combineType) {
                this.combineType = combineType;
            }

            public Integer getMinPrice() {
                return minPrice;
            }

            public void setMinPrice(Integer minPrice) {
                this.minPrice = minPrice;
            }

            public Double getMerchantRate() {
                return merchantRate;
            }

            public void setMerchantRate(Double merchantRate) {
                this.merchantRate = merchantRate;
            }

            public Integer getStoreStatus() {
                return storeStatus;
            }

            public void setStoreStatus(Integer storeStatus) {
                this.storeStatus = storeStatus;
            }

            public Object getRank() {
                return rank;
            }

            public void setRank(Object rank) {
                this.rank = rank;
            }

            public Object getArtNo() {
                return artNo;
            }

            public void setArtNo(Object artNo) {
                this.artNo = artNo;
            }

            public Integer getPointVolume4sale() {
                return pointVolume4sale;
            }

            public void setPointVolume4sale(Integer pointVolume4sale) {
                this.pointVolume4sale = pointVolume4sale;
            }

            public Object getLiveStatus() {
                return liveStatus;
            }

            public void setLiveStatus(Object liveStatus) {
                this.liveStatus = liveStatus;
            }

            public Object getExpiryDateType() {
                return expiryDateType;
            }

            public void setExpiryDateType(Object expiryDateType) {
                this.expiryDateType = expiryDateType;
            }

            public Object getExpiryDateValue() {
                return expiryDateValue;
            }

            public void setExpiryDateValue(Object expiryDateValue) {
                this.expiryDateValue = expiryDateValue;
            }

            public Object getExpiryDateUnit() {
                return expiryDateUnit;
            }

            public void setExpiryDateUnit(Object expiryDateUnit) {
                this.expiryDateUnit = expiryDateUnit;
            }

            public Object getExpiryDateTime() {
                return expiryDateTime;
            }

            public void setExpiryDateTime(Object expiryDateTime) {
                this.expiryDateTime = expiryDateTime;
            }

            public Object getPackageNum() {
                return packageNum;
            }

            public void setPackageNum(Object packageNum) {
                this.packageNum = packageNum;
            }

            public Object getPackagePrice() {
                return packagePrice;
            }

            public void setPackagePrice(Object packagePrice) {
                this.packagePrice = packagePrice;
            }

            public List<IconsDTO> getIcons() {
                return icons;
            }

            public void setIcons(List<IconsDTO> icons) {
                this.icons = icons;
            }

            public String getOperateType() {
                return operateType;
            }

            public void setOperateType(String operateType) {
                this.operateType = operateType;
            }

            public Object getTypeOfOperation() {
                return typeOfOperation;
            }

            public void setTypeOfOperation(Object typeOfOperation) {
                this.typeOfOperation = typeOfOperation;
            }

            public Object getDistance() {
                return distance;
            }

            public void setDistance(Object distance) {
                this.distance = distance;
            }

            public String getLogoUrl() {
                return logoUrl;
            }

            public void setLogoUrl(String logoUrl) {
                this.logoUrl = logoUrl;
            }

            public Integer getInStoreFlag() {
                return inStoreFlag;
            }

            public void setInStoreFlag(Integer inStoreFlag) {
                this.inStoreFlag = inStoreFlag;
            }

            public Object getmCategoryIds() {
                return mCategoryIds;
            }

            public void setmCategoryIds(Object mCategoryIds) {
                this.mCategoryIds = mCategoryIds;
            }

            public Object getCmsmoduleId() {
                return cmsmoduleId;
            }

            public void setCmsmoduleId(Object cmsmoduleId) {
                this.cmsmoduleId = cmsmoduleId;
            }

            public static class CommentInfoDTO {
                private Long mpid;
                private Integer commentNum;
                private Integer goodRate;

                public Long getMpid() {
                    return mpid;
                }

                public void setMpid(Long mpid) {
                    this.mpid = mpid;
                }

                public Integer getCommentNum() {
                    return commentNum;
                }

                public void setCommentNum(Integer commentNum) {
                    this.commentNum = commentNum;
                }

                public Integer getGoodRate() {
                    return goodRate;
                }

                public void setGoodRate(Integer goodRate) {
                    this.goodRate = goodRate;
                }
            }

            public static class IconsDTO {
                private Object bgColor;
                private Object fontColor;
                private String iconText;
                private Integer operateType;

                public Object getBgColor() {
                    return bgColor;
                }

                public void setBgColor(Object bgColor) {
                    this.bgColor = bgColor;
                }

                public Object getFontColor() {
                    return fontColor;
                }

                public void setFontColor(Object fontColor) {
                    this.fontColor = fontColor;
                }

                public String getIconText() {
                    return iconText;
                }

                public void setIconText(String iconText) {
                    this.iconText = iconText;
                }

                public Integer getOperateType() {
                    return operateType;
                }

                public void setOperateType(Integer operateType) {
                    this.operateType = operateType;
                }
            }
        }
    }
}
