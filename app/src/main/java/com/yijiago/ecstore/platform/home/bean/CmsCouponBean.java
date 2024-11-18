package com.yijiago.ecstore.platform.home.bean;

import com.chad.library.adapter.base.entity.MultiItemEntity;

import java.util.List;

public class CmsCouponBean {

    private List<ListObj> listObj;
    private List<String> navCategoryList;
    private int pageNow;
    private int total;
    private int totalPage;
    public void setListObj(List<ListObj> listObj) {
        this.listObj = listObj;
    }
    public List<ListObj> getListObj() {
        return listObj;
    }

    public void setNavCategoryList(List<String> navCategoryList) {
        this.navCategoryList = navCategoryList;
    }
    public List<String> getNavCategoryList() {
        return navCategoryList;
    }

    public void setPageNow(int pageNow) {
        this.pageNow = pageNow;
    }
    public int getPageNow() {
        return pageNow;
    }

    public void setTotal(int total) {
        this.total = total;
    }
    public int getTotal() {
        return total;
    }

    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }
    public int getTotalPage() {
        return totalPage;
    }

    public static class ListObj implements MultiItemEntity {

        private long companyId;
        private int couponAmount;
        private String couponAmountExt1;
        private int couponDeductionType;
        private int couponDiscountType;
        private String couponGiveRule;
        private String couponType;
        private String couponUnit;
        private String createMerchantId;
        private String createMerchantName;
        private long createTime;
        private String createUserid;
        private String createUsername;
        private int drawedCoupons;
        private long endTime;
        private boolean exist;
        private long id;
        private int individualLimit;
        private int isDeleted;
        private long moduleId;
        private int overFlg;
        private String receiveChannelCodes;
        private int receiveStatus;
        private long refId;
        private int refType;
        private String remark;
        private String rsCode;
        private String ruleType;
        private String sendedCouopns;
        private int sortValue;
        private long startTime;
        private String status;
        private String themeDesc;
        private String themeTitle;
        private int themeType;
        private int totalLimit;
        private String updateTime;
        private String updateUserid;
        private String updateUsername;
        private int useLimit;
        private String useRuleDesc;
        private String useUpLimit;
        private String usedCouopns;
        private String userDayOverFlg;
        private int userOverFlg;

        private int itemType;

        public void setCompanyId(long companyId) {
            this.companyId = companyId;
        }
        public long getCompanyId() {
            return companyId;
        }

        public void setCouponAmount(int couponAmount) {
            this.couponAmount = couponAmount;
        }
        public int getCouponAmount() {
            return couponAmount;
        }

        public void setCouponAmountExt1(String couponAmountExt1) {
            this.couponAmountExt1 = couponAmountExt1;
        }
        public String getCouponAmountExt1() {
            return couponAmountExt1;
        }

        public void setCouponDeductionType(int couponDeductionType) {
            this.couponDeductionType = couponDeductionType;
        }
        public int getCouponDeductionType() {
            return couponDeductionType;
        }

        public void setCouponDiscountType(int couponDiscountType) {
            this.couponDiscountType = couponDiscountType;
        }
        public int getCouponDiscountType() {
            return couponDiscountType;
        }

        public void setCouponGiveRule(String couponGiveRule) {
            this.couponGiveRule = couponGiveRule;
        }
        public String getCouponGiveRule() {
            return couponGiveRule;
        }

        public void setCouponType(String couponType) {
            this.couponType = couponType;
        }
        public String getCouponType() {
            return couponType;
        }

        public void setCouponUnit(String couponUnit) {
            this.couponUnit = couponUnit;
        }
        public String getCouponUnit() {
            return couponUnit;
        }

        public void setCreateMerchantId(String createMerchantId) {
            this.createMerchantId = createMerchantId;
        }
        public String getCreateMerchantId() {
            return createMerchantId;
        }

        public void setCreateMerchantName(String createMerchantName) {
            this.createMerchantName = createMerchantName;
        }
        public String getCreateMerchantName() {
            return createMerchantName;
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

        public void setDrawedCoupons(int drawedCoupons) {
            this.drawedCoupons = drawedCoupons;
        }
        public int getDrawedCoupons() {
            return drawedCoupons;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }
        public long getEndTime() {
            return endTime;
        }

        public void setExist(boolean exist) {
            this.exist = exist;
        }
        public boolean getExist() {
            return exist;
        }

        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setIndividualLimit(int individualLimit) {
            this.individualLimit = individualLimit;
        }
        public int getIndividualLimit() {
            return individualLimit;
        }

        public void setIsDeleted(int isDeleted) {
            this.isDeleted = isDeleted;
        }
        public int getIsDeleted() {
            return isDeleted;
        }

        public void setModuleId(long moduleId) {
            this.moduleId = moduleId;
        }
        public long getModuleId() {
            return moduleId;
        }

        public void setOverFlg(int overFlg) {
            this.overFlg = overFlg;
        }
        public int getOverFlg() {
            return overFlg;
        }

        public void setReceiveChannelCodes(String receiveChannelCodes) {
            this.receiveChannelCodes = receiveChannelCodes;
        }
        public String getReceiveChannelCodes() {
            return receiveChannelCodes;
        }

        public void setReceiveStatus(int receiveStatus) {
            this.receiveStatus = receiveStatus;
        }
        public int getReceiveStatus() {
            return receiveStatus;
        }

        public void setRefId(long refId) {
            this.refId = refId;
        }
        public long getRefId() {
            return refId;
        }

        public void setRefType(int refType) {
            this.refType = refType;
        }
        public int getRefType() {
            return refType;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }
        public String getRemark() {
            return remark;
        }

        public void setRsCode(String rsCode) {
            this.rsCode = rsCode;
        }
        public String getRsCode() {
            return rsCode;
        }

        public void setRuleType(String ruleType) {
            this.ruleType = ruleType;
        }
        public String getRuleType() {
            return ruleType;
        }

        public void setSendedCouopns(String sendedCouopns) {
            this.sendedCouopns = sendedCouopns;
        }
        public String getSendedCouopns() {
            return sendedCouopns;
        }

        public void setSortValue(int sortValue) {
            this.sortValue = sortValue;
        }
        public int getSortValue() {
            return sortValue;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }
        public long getStartTime() {
            return startTime;
        }

        public void setStatus(String status) {
            this.status = status;
        }
        public String getStatus() {
            return status;
        }

        public void setThemeDesc(String themeDesc) {
            this.themeDesc = themeDesc;
        }
        public String getThemeDesc() {
            return themeDesc;
        }

        public void setThemeTitle(String themeTitle) {
            this.themeTitle = themeTitle;
        }
        public String getThemeTitle() {
            return themeTitle;
        }

        public void setThemeType(int themeType) {
            this.themeType = themeType;
        }
        public int getThemeType() {
            return themeType;
        }

        public void setTotalLimit(int totalLimit) {
            this.totalLimit = totalLimit;
        }
        public int getTotalLimit() {
            return totalLimit;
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

        public void setUseLimit(int useLimit) {
            this.useLimit = useLimit;
        }
        public int getUseLimit() {
            return useLimit;
        }

        public void setUseRuleDesc(String useRuleDesc) {
            this.useRuleDesc = useRuleDesc;
        }
        public String getUseRuleDesc() {
            return useRuleDesc;
        }

        public void setUseUpLimit(String useUpLimit) {
            this.useUpLimit = useUpLimit;
        }
        public String getUseUpLimit() {
            return useUpLimit;
        }

        public void setUsedCouopns(String usedCouopns) {
            this.usedCouopns = usedCouopns;
        }
        public String getUsedCouopns() {
            return usedCouopns;
        }

        public void setUserDayOverFlg(String userDayOverFlg) {
            this.userDayOverFlg = userDayOverFlg;
        }
        public String getUserDayOverFlg() {
            return userDayOverFlg;
        }

        public void setUserOverFlg(int userOverFlg) {
            this.userOverFlg = userOverFlg;
        }
        public int getUserOverFlg() {
            return userOverFlg;
        }

        @Override
        public int getItemType() {
            return itemType;
        }
        public void setItemType(int itemType) {
            this.itemType = itemType;
        }
    }

}
