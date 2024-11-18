package com.yijiago.ecstore.activities.bean;

import java.util.List;

public class FloorStoreListBean {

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

        private long bindMerchantId;
        private String bindMerchantName;
        private long bindStoreId;
        private String bindStoreName;
        private String brandImgUrl;
        private String brandName;
        private String companyId;
        private String createTime;
        private String createUserid;
        private String createUsername;
        private long detailId;
        private String floorDetailCode;
        private int floorDetailLevel;
        private String floorDetailName;
        private long id;
        private String isDeleted;
        private long navId;
        private int sortValue;
        private int status;
        private int storeOperateType;
        private int storeVolume;
        private String updateTime;
        private String updateUserid;
        private String updateUsername;
        public void setBindMerchantId(long bindMerchantId) {
            this.bindMerchantId = bindMerchantId;
        }
        public long getBindMerchantId() {
            return bindMerchantId;
        }

        public void setBindMerchantName(String bindMerchantName) {
            this.bindMerchantName = bindMerchantName;
        }
        public String getBindMerchantName() {
            return bindMerchantName;
        }

        public void setBindStoreId(long bindStoreId) {
            this.bindStoreId = bindStoreId;
        }
        public long getBindStoreId() {
            return bindStoreId;
        }

        public void setBindStoreName(String bindStoreName) {
            this.bindStoreName = bindStoreName;
        }
        public String getBindStoreName() {
            return bindStoreName;
        }

        public void setBrandImgUrl(String brandImgUrl) {
            this.brandImgUrl = brandImgUrl;
        }
        public String getBrandImgUrl() {
            return brandImgUrl;
        }

        public void setBrandName(String brandName) {
            this.brandName = brandName;
        }
        public String getBrandName() {
            return brandName;
        }

        public void setCompanyId(String companyId) {
            this.companyId = companyId;
        }
        public String getCompanyId() {
            return companyId;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }
        public String getCreateTime() {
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

        public void setDetailId(long detailId) {
            this.detailId = detailId;
        }
        public long getDetailId() {
            return detailId;
        }

        public void setFloorDetailCode(String floorDetailCode) {
            this.floorDetailCode = floorDetailCode;
        }
        public String getFloorDetailCode() {
            return floorDetailCode;
        }

        public void setFloorDetailLevel(int floorDetailLevel) {
            this.floorDetailLevel = floorDetailLevel;
        }
        public int getFloorDetailLevel() {
            return floorDetailLevel;
        }

        public void setFloorDetailName(String floorDetailName) {
            this.floorDetailName = floorDetailName;
        }
        public String getFloorDetailName() {
            return floorDetailName;
        }

        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setIsDeleted(String isDeleted) {
            this.isDeleted = isDeleted;
        }
        public String getIsDeleted() {
            return isDeleted;
        }

        public void setNavId(long navId) {
            this.navId = navId;
        }
        public long getNavId() {
            return navId;
        }

        public void setSortValue(int sortValue) {
            this.sortValue = sortValue;
        }
        public int getSortValue() {
            return sortValue;
        }

        public void setStatus(int status) {
            this.status = status;
        }
        public int getStatus() {
            return status;
        }

        public void setStoreOperateType(int storeOperateType) {
            this.storeOperateType = storeOperateType;
        }
        public int getStoreOperateType() {
            return storeOperateType;
        }

        public void setStoreVolume(int storeVolume) {
            this.storeVolume = storeVolume;
        }
        public int getStoreVolume() {
            return storeVolume;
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
