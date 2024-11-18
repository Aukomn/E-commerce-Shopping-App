package com.yijiago.ecstore.platform.search.bean;

import java.util.List;


public class CommunityGrouponBean {


    private String code;
    private String message;
    private DataDTO data;
    private Boolean success;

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

    public DataDTO getData() {
        return data;
    }

    public void setData(DataDTO data) {
        this.data = data;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public static class DataDTO {
        private Long id;
        private Object createUserid;
        private String createTime;
        private Object updateUserid;
        private Object updateTime;
        private String createUsername;
        private Object updateUsername;
        private Integer companyId;
        private Integer isDeleted;
        private String title;
        private String startTime;
        private String endTime;
        private Integer status;
        private Integer type;
        private Integer subType;
        private Object descZh;
        private Object descEn;
        private Integer scope;
        private Object productScope;
        private Object auditRemark;
        private Object remark;
        private Object productRangeType;
        private Object scheduleList;
        private Object ruleList;
        private List<ConfigListDTO> configList;
        private Object selection;
        private Long communityGrouponId;
        private Long hermesId;
        private Object subTitle;
        private Integer activityType;
        private Object applyStatus;
        private Object applyStatusStr;
        private Object applyStartTime;
        private Object applyEndTime;
        private String titleImg;
        private Object label;
        private Integer groupType;
        private Integer selectionType;
        private Integer orderDistribution;
        private Object selfStationType;
        private List<CommunityGrouponSelectionDTO> communityGrouponSelection;
        private String startDeliveryOrPickUpTime;
        private String endDeliveryOrPickUpTime;
        private Object extInfo;
        private Object extField1;
        private Object extField2;
        private Object extField3;
        private Object extField4;
        private Object extField5;
        private String shareWords;
        private String activityPoster;
        private Object activityOrder;
        private String statusName;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Object getCreateUserid() {
            return createUserid;
        }

        public void setCreateUserid(Object createUserid) {
            this.createUserid = createUserid;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public Object getUpdateUserid() {
            return updateUserid;
        }

        public void setUpdateUserid(Object updateUserid) {
            this.updateUserid = updateUserid;
        }

        public Object getUpdateTime() {
            return updateTime;
        }

        public void setUpdateTime(Object updateTime) {
            this.updateTime = updateTime;
        }

        public String getCreateUsername() {
            return createUsername;
        }

        public void setCreateUsername(String createUsername) {
            this.createUsername = createUsername;
        }

        public Object getUpdateUsername() {
            return updateUsername;
        }

        public void setUpdateUsername(Object updateUsername) {
            this.updateUsername = updateUsername;
        }

        public Integer getCompanyId() {
            return companyId;
        }

        public void setCompanyId(Integer companyId) {
            this.companyId = companyId;
        }

        public Integer getIsDeleted() {
            return isDeleted;
        }

        public void setIsDeleted(Integer isDeleted) {
            this.isDeleted = isDeleted;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getStartTime() {
            return startTime;
        }

        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }

        public String getEndTime() {
            return endTime;
        }

        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public Integer getType() {
            return type;
        }

        public void setType(Integer type) {
            this.type = type;
        }

        public Integer getSubType() {
            return subType;
        }

        public void setSubType(Integer subType) {
            this.subType = subType;
        }

        public Object getDescZh() {
            return descZh;
        }

        public void setDescZh(Object descZh) {
            this.descZh = descZh;
        }

        public Object getDescEn() {
            return descEn;
        }

        public void setDescEn(Object descEn) {
            this.descEn = descEn;
        }

        public Integer getScope() {
            return scope;
        }

        public void setScope(Integer scope) {
            this.scope = scope;
        }

        public Object getProductScope() {
            return productScope;
        }

        public void setProductScope(Object productScope) {
            this.productScope = productScope;
        }

        public Object getAuditRemark() {
            return auditRemark;
        }

        public void setAuditRemark(Object auditRemark) {
            this.auditRemark = auditRemark;
        }

        public Object getRemark() {
            return remark;
        }

        public void setRemark(Object remark) {
            this.remark = remark;
        }

        public Object getProductRangeType() {
            return productRangeType;
        }

        public void setProductRangeType(Object productRangeType) {
            this.productRangeType = productRangeType;
        }

        public Object getScheduleList() {
            return scheduleList;
        }

        public void setScheduleList(Object scheduleList) {
            this.scheduleList = scheduleList;
        }

        public Object getRuleList() {
            return ruleList;
        }

        public void setRuleList(Object ruleList) {
            this.ruleList = ruleList;
        }

        public List<ConfigListDTO> getConfigList() {
            return configList;
        }

        public void setConfigList(List<ConfigListDTO> configList) {
            this.configList = configList;
        }

        public Object getSelection() {
            return selection;
        }

        public void setSelection(Object selection) {
            this.selection = selection;
        }

        public Long getCommunityGrouponId() {
            return communityGrouponId;
        }

        public void setCommunityGrouponId(Long communityGrouponId) {
            this.communityGrouponId = communityGrouponId;
        }

        public Long getHermesId() {
            return hermesId;
        }

        public void setHermesId(Long hermesId) {
            this.hermesId = hermesId;
        }

        public Object getSubTitle() {
            return subTitle;
        }

        public void setSubTitle(Object subTitle) {
            this.subTitle = subTitle;
        }

        public Integer getActivityType() {
            return activityType;
        }

        public void setActivityType(Integer activityType) {
            this.activityType = activityType;
        }

        public Object getApplyStatus() {
            return applyStatus;
        }

        public void setApplyStatus(Object applyStatus) {
            this.applyStatus = applyStatus;
        }

        public Object getApplyStatusStr() {
            return applyStatusStr;
        }

        public void setApplyStatusStr(Object applyStatusStr) {
            this.applyStatusStr = applyStatusStr;
        }

        public Object getApplyStartTime() {
            return applyStartTime;
        }

        public void setApplyStartTime(Object applyStartTime) {
            this.applyStartTime = applyStartTime;
        }

        public Object getApplyEndTime() {
            return applyEndTime;
        }

        public void setApplyEndTime(Object applyEndTime) {
            this.applyEndTime = applyEndTime;
        }

        public String getTitleImg() {
            return titleImg;
        }

        public void setTitleImg(String titleImg) {
            this.titleImg = titleImg;
        }

        public Object getLabel() {
            return label;
        }

        public void setLabel(Object label) {
            this.label = label;
        }

        public Integer getGroupType() {
            return groupType;
        }

        public void setGroupType(Integer groupType) {
            this.groupType = groupType;
        }

        public Integer getSelectionType() {
            return selectionType;
        }

        public void setSelectionType(Integer selectionType) {
            this.selectionType = selectionType;
        }

        public Integer getOrderDistribution() {
            return orderDistribution;
        }

        public void setOrderDistribution(Integer orderDistribution) {
            this.orderDistribution = orderDistribution;
        }

        public Object getSelfStationType() {
            return selfStationType;
        }

        public void setSelfStationType(Object selfStationType) {
            this.selfStationType = selfStationType;
        }

        public List<CommunityGrouponSelectionDTO> getCommunityGrouponSelection() {
            return communityGrouponSelection;
        }

        public void setCommunityGrouponSelection(List<CommunityGrouponSelectionDTO> communityGrouponSelection) {
            this.communityGrouponSelection = communityGrouponSelection;
        }

        public String getStartDeliveryOrPickUpTime() {
            return startDeliveryOrPickUpTime;
        }

        public void setStartDeliveryOrPickUpTime(String startDeliveryOrPickUpTime) {
            this.startDeliveryOrPickUpTime = startDeliveryOrPickUpTime;
        }

        public String getEndDeliveryOrPickUpTime() {
            return endDeliveryOrPickUpTime;
        }

        public void setEndDeliveryOrPickUpTime(String endDeliveryOrPickUpTime) {
            this.endDeliveryOrPickUpTime = endDeliveryOrPickUpTime;
        }

        public Object getExtInfo() {
            return extInfo;
        }

        public void setExtInfo(Object extInfo) {
            this.extInfo = extInfo;
        }

        public Object getExtField1() {
            return extField1;
        }

        public void setExtField1(Object extField1) {
            this.extField1 = extField1;
        }

        public Object getExtField2() {
            return extField2;
        }

        public void setExtField2(Object extField2) {
            this.extField2 = extField2;
        }

        public Object getExtField3() {
            return extField3;
        }

        public void setExtField3(Object extField3) {
            this.extField3 = extField3;
        }

        public Object getExtField4() {
            return extField4;
        }

        public void setExtField4(Object extField4) {
            this.extField4 = extField4;
        }

        public Object getExtField5() {
            return extField5;
        }

        public void setExtField5(Object extField5) {
            this.extField5 = extField5;
        }

        public String getShareWords() {
            return shareWords;
        }

        public void setShareWords(String shareWords) {
            this.shareWords = shareWords;
        }

        public String getActivityPoster() {
            return activityPoster;
        }

        public void setActivityPoster(String activityPoster) {
            this.activityPoster = activityPoster;
        }

        public Object getActivityOrder() {
            return activityOrder;
        }

        public void setActivityOrder(Object activityOrder) {
            this.activityOrder = activityOrder;
        }

        public String getStatusName() {
            return statusName;
        }

        public void setStatusName(String statusName) {
            this.statusName = statusName;
        }

        public static class ConfigListDTO {
            private Long id;
            private Object createUserid;
            private String createTime;
            private Object updateUserid;
            private Object updateTime;
            private String createUsername;
            private Object updateUsername;
            private Integer companyId;
            private Integer isDeleted;
            private Integer refType;
            private Long refId;
            private Integer type;
            private String value;

            public Long getId() {
                return id;
            }

            public void setId(Long id) {
                this.id = id;
            }

            public Object getCreateUserid() {
                return createUserid;
            }

            public void setCreateUserid(Object createUserid) {
                this.createUserid = createUserid;
            }

            public String getCreateTime() {
                return createTime;
            }

            public void setCreateTime(String createTime) {
                this.createTime = createTime;
            }

            public Object getUpdateUserid() {
                return updateUserid;
            }

            public void setUpdateUserid(Object updateUserid) {
                this.updateUserid = updateUserid;
            }

            public Object getUpdateTime() {
                return updateTime;
            }

            public void setUpdateTime(Object updateTime) {
                this.updateTime = updateTime;
            }

            public String getCreateUsername() {
                return createUsername;
            }

            public void setCreateUsername(String createUsername) {
                this.createUsername = createUsername;
            }

            public Object getUpdateUsername() {
                return updateUsername;
            }

            public void setUpdateUsername(Object updateUsername) {
                this.updateUsername = updateUsername;
            }

            public Integer getCompanyId() {
                return companyId;
            }

            public void setCompanyId(Integer companyId) {
                this.companyId = companyId;
            }

            public Integer getIsDeleted() {
                return isDeleted;
            }

            public void setIsDeleted(Integer isDeleted) {
                this.isDeleted = isDeleted;
            }

            public Integer getRefType() {
                return refType;
            }

            public void setRefType(Integer refType) {
                this.refType = refType;
            }

            public Long getRefId() {
                return refId;
            }

            public void setRefId(Long refId) {
                this.refId = refId;
            }

            public Integer getType() {
                return type;
            }

            public void setType(Integer type) {
                this.type = type;
            }

            public String getValue() {
                return value;
            }

            public void setValue(String value) {
                this.value = value;
            }
        }

        public static class CommunityGrouponSelectionDTO {
            private Long id;
            private Object createUserid;
            private Object createTime;
            private Object updateUserid;
            private Object updateTime;
            private Object createUsername;
            private Object updateUsername;
            private Object companyId;
            private Object isDeleted;
            private Long hermesId;
            private Object applyId;
            private Integer selectionType;
            private Long selectionRef;
            private String selectionCode;
            private String selectionName;
            private Object selectionObjectType;
            private Integer isExclude;
            private Object barCode;
            private Object typeOfProduct;
            private Object seriesParentId;
            private Object categoryId;
            private Object categoryName;
            private Long merchantId;
            private String merchantName;
            private Object salePrice;
            private Object hermesPrice;
            private Object individualLimit;
            private Object storeLimit;
            private Object merchantLimit;
            private Object selledNum;
            private Object captainCommissionType;
            private Object captainCommissionTypeValue;
            private Object extractCommissionType;
            private Object extractCommissionTypeValue;
            private Object platCommissionType;
            private Object platCommissionTypeValue;
            private Object auditStatus;
            private Object merchantPointType;
            private Object merchantPointTypeValue;
            private Object selectionPoster;
            private Object shareWords;
            private Object selectionOrder;
            private Object sortValue;
            private Object children;

            public Long getId() {
                return id;
            }

            public void setId(Long id) {
                this.id = id;
            }

            public Object getCreateUserid() {
                return createUserid;
            }

            public void setCreateUserid(Object createUserid) {
                this.createUserid = createUserid;
            }

            public Object getCreateTime() {
                return createTime;
            }

            public void setCreateTime(Object createTime) {
                this.createTime = createTime;
            }

            public Object getUpdateUserid() {
                return updateUserid;
            }

            public void setUpdateUserid(Object updateUserid) {
                this.updateUserid = updateUserid;
            }

            public Object getUpdateTime() {
                return updateTime;
            }

            public void setUpdateTime(Object updateTime) {
                this.updateTime = updateTime;
            }

            public Object getCreateUsername() {
                return createUsername;
            }

            public void setCreateUsername(Object createUsername) {
                this.createUsername = createUsername;
            }

            public Object getUpdateUsername() {
                return updateUsername;
            }

            public void setUpdateUsername(Object updateUsername) {
                this.updateUsername = updateUsername;
            }

            public Object getCompanyId() {
                return companyId;
            }

            public void setCompanyId(Object companyId) {
                this.companyId = companyId;
            }

            public Object getIsDeleted() {
                return isDeleted;
            }

            public void setIsDeleted(Object isDeleted) {
                this.isDeleted = isDeleted;
            }

            public Long getHermesId() {
                return hermesId;
            }

            public void setHermesId(Long hermesId) {
                this.hermesId = hermesId;
            }

            public Object getApplyId() {
                return applyId;
            }

            public void setApplyId(Object applyId) {
                this.applyId = applyId;
            }

            public Integer getSelectionType() {
                return selectionType;
            }

            public void setSelectionType(Integer selectionType) {
                this.selectionType = selectionType;
            }

            public Long getSelectionRef() {
                return selectionRef;
            }

            public void setSelectionRef(Long selectionRef) {
                this.selectionRef = selectionRef;
            }

            public String getSelectionCode() {
                return selectionCode;
            }

            public void setSelectionCode(String selectionCode) {
                this.selectionCode = selectionCode;
            }

            public String getSelectionName() {
                return selectionName;
            }

            public void setSelectionName(String selectionName) {
                this.selectionName = selectionName;
            }

            public Object getSelectionObjectType() {
                return selectionObjectType;
            }

            public void setSelectionObjectType(Object selectionObjectType) {
                this.selectionObjectType = selectionObjectType;
            }

            public Integer getIsExclude() {
                return isExclude;
            }

            public void setIsExclude(Integer isExclude) {
                this.isExclude = isExclude;
            }

            public Object getBarCode() {
                return barCode;
            }

            public void setBarCode(Object barCode) {
                this.barCode = barCode;
            }

            public Object getTypeOfProduct() {
                return typeOfProduct;
            }

            public void setTypeOfProduct(Object typeOfProduct) {
                this.typeOfProduct = typeOfProduct;
            }

            public Object getSeriesParentId() {
                return seriesParentId;
            }

            public void setSeriesParentId(Object seriesParentId) {
                this.seriesParentId = seriesParentId;
            }

            public Object getCategoryId() {
                return categoryId;
            }

            public void setCategoryId(Object categoryId) {
                this.categoryId = categoryId;
            }

            public Object getCategoryName() {
                return categoryName;
            }

            public void setCategoryName(Object categoryName) {
                this.categoryName = categoryName;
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

            public Object getSalePrice() {
                return salePrice;
            }

            public void setSalePrice(Object salePrice) {
                this.salePrice = salePrice;
            }

            public Object getHermesPrice() {
                return hermesPrice;
            }

            public void setHermesPrice(Object hermesPrice) {
                this.hermesPrice = hermesPrice;
            }

            public Object getIndividualLimit() {
                return individualLimit;
            }

            public void setIndividualLimit(Object individualLimit) {
                this.individualLimit = individualLimit;
            }

            public Object getStoreLimit() {
                return storeLimit;
            }

            public void setStoreLimit(Object storeLimit) {
                this.storeLimit = storeLimit;
            }

            public Object getMerchantLimit() {
                return merchantLimit;
            }

            public void setMerchantLimit(Object merchantLimit) {
                this.merchantLimit = merchantLimit;
            }

            public Object getSelledNum() {
                return selledNum;
            }

            public void setSelledNum(Object selledNum) {
                this.selledNum = selledNum;
            }

            public Object getCaptainCommissionType() {
                return captainCommissionType;
            }

            public void setCaptainCommissionType(Object captainCommissionType) {
                this.captainCommissionType = captainCommissionType;
            }

            public Object getCaptainCommissionTypeValue() {
                return captainCommissionTypeValue;
            }

            public void setCaptainCommissionTypeValue(Object captainCommissionTypeValue) {
                this.captainCommissionTypeValue = captainCommissionTypeValue;
            }

            public Object getExtractCommissionType() {
                return extractCommissionType;
            }

            public void setExtractCommissionType(Object extractCommissionType) {
                this.extractCommissionType = extractCommissionType;
            }

            public Object getExtractCommissionTypeValue() {
                return extractCommissionTypeValue;
            }

            public void setExtractCommissionTypeValue(Object extractCommissionTypeValue) {
                this.extractCommissionTypeValue = extractCommissionTypeValue;
            }

            public Object getPlatCommissionType() {
                return platCommissionType;
            }

            public void setPlatCommissionType(Object platCommissionType) {
                this.platCommissionType = platCommissionType;
            }

            public Object getPlatCommissionTypeValue() {
                return platCommissionTypeValue;
            }

            public void setPlatCommissionTypeValue(Object platCommissionTypeValue) {
                this.platCommissionTypeValue = platCommissionTypeValue;
            }

            public Object getAuditStatus() {
                return auditStatus;
            }

            public void setAuditStatus(Object auditStatus) {
                this.auditStatus = auditStatus;
            }

            public Object getMerchantPointType() {
                return merchantPointType;
            }

            public void setMerchantPointType(Object merchantPointType) {
                this.merchantPointType = merchantPointType;
            }

            public Object getMerchantPointTypeValue() {
                return merchantPointTypeValue;
            }

            public void setMerchantPointTypeValue(Object merchantPointTypeValue) {
                this.merchantPointTypeValue = merchantPointTypeValue;
            }

            public Object getSelectionPoster() {
                return selectionPoster;
            }

            public void setSelectionPoster(Object selectionPoster) {
                this.selectionPoster = selectionPoster;
            }

            public Object getShareWords() {
                return shareWords;
            }

            public void setShareWords(Object shareWords) {
                this.shareWords = shareWords;
            }

            public Object getSelectionOrder() {
                return selectionOrder;
            }

            public void setSelectionOrder(Object selectionOrder) {
                this.selectionOrder = selectionOrder;
            }

            public Object getSortValue() {
                return sortValue;
            }

            public void setSortValue(Object sortValue) {
                this.sortValue = sortValue;
            }

            public Object getChildren() {
                return children;
            }

            public void setChildren(Object children) {
                this.children = children;
            }
        }
    }
}
