package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.List;

public class EquityUsageRecordsBean {

    private String code;
    private List<Data> data;
    private String message;
    private boolean success;
    private int total;
    private String totalPages;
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

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

    public void setTotal(int total) {
        this.total = total;
    }
    public int getTotal() {
        return total;
    }

    public void setTotalPages(String totalPages) {
        this.totalPages = totalPages;
    }
    public String getTotalPages() {
        return totalPages;
    }

    public static class Data {

        private int benefitsType;
        private String benefitsTypeStr;
        private String cid;
        private String code;
        private String createTime;
        private int id;
        private String mobile;
        private String name;
        private int orgId;
        private String orgIdStr;
        private String usedTime;
        private String userId;
        public void setBenefitsType(int benefitsType) {
            this.benefitsType = benefitsType;
        }
        public int getBenefitsType() {
            return benefitsType;
        }

        public void setBenefitsTypeStr(String benefitsTypeStr) {
            this.benefitsTypeStr = benefitsTypeStr;
        }
        public String getBenefitsTypeStr() {
            return benefitsTypeStr;
        }

        public void setCid(String cid) {
            this.cid = cid;
        }
        public String getCid() {
            return cid;
        }

        public void setCode(String code) {
            this.code = code;
        }
        public String getCode() {
            return code;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }
        public String getCreateTime() {
            return createTime;
        }

        public void setId(int id) {
            this.id = id;
        }
        public int getId() {
            return id;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }
        public String getMobile() {
            return mobile;
        }

        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setOrgId(int orgId) {
            this.orgId = orgId;
        }
        public int getOrgId() {
            return orgId;
        }

        public void setOrgIdStr(String orgIdStr) {
            this.orgIdStr = orgIdStr;
        }
        public String getOrgIdStr() {
            return orgIdStr;
        }

        public void setUsedTime(String usedTime) {
            this.usedTime = usedTime;
        }
        public String getUsedTime() {
            return usedTime;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }
        public String getUserId() {
            return userId;
        }

    }

}
