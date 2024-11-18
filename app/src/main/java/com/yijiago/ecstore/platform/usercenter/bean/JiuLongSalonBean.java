package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.List;

public class JiuLongSalonBean {

    private String code;
    private String message;
    private String errMsg;
    private Data data;
    private String stackTrace;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public void setErrMsg(String errMsg) {
        this.errMsg = errMsg;
    }
    public String getErrMsg() {
        return errMsg;
    }

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }
    public String getStackTrace() {
        return stackTrace;
    }

    public static class ListObj {

        private String imgUrl;
        private String link;
        private int id;
        private String activityName;
        private String registrationStartTime;
        private String registrationEndTime;
        private String activityStartTime;
        private String activityEndTime;
        private int registrationNum;
        private String activityAddress;
        private String descr;
        private String registrationCondition;
        private int status;
        private String createTime;
        private String createUserid;
        private String createUsername;
        private String updateTime;
        private String updateUserid;
        private String updateUsername;
        private String isDeleted;
        private String companyId;
        private String extField1;
        private String extField2;
        private String extField3;
        public void setImgUrl(String imgUrl) {
            this.imgUrl = imgUrl;
        }
        public String getImgUrl() {
            return imgUrl;
        }

        public void setLink(String link) {
            this.link = link;
        }
        public String getLink() {
            return link;
        }

        public void setId(int id) {
            this.id = id;
        }
        public int getId() {
            return id;
        }

        public void setActivityName(String activityName) {
            this.activityName = activityName;
        }
        public String getActivityName() {
            return activityName;
        }

        public void setRegistrationStartTime(String registrationStartTime) {
            this.registrationStartTime = registrationStartTime;
        }
        public String getRegistrationStartTime() {
            return registrationStartTime;
        }

        public void setRegistrationEndTime(String registrationEndTime) {
            this.registrationEndTime = registrationEndTime;
        }
        public String getRegistrationEndTime() {
            return registrationEndTime;
        }

        public void setActivityStartTime(String activityStartTime) {
            this.activityStartTime = activityStartTime;
        }
        public String getActivityStartTime() {
            return activityStartTime;
        }

        public void setActivityEndTime(String activityEndTime) {
            this.activityEndTime = activityEndTime;
        }
        public String getActivityEndTime() {
            return activityEndTime;
        }

        public void setRegistrationNum(int registrationNum) {
            this.registrationNum = registrationNum;
        }
        public int getRegistrationNum() {
            return registrationNum;
        }

        public void setActivityAddress(String activityAddress) {
            this.activityAddress = activityAddress;
        }
        public String getActivityAddress() {
            return activityAddress;
        }

        public void setDescr(String descr) {
            this.descr = descr;
        }
        public String getDescr() {
            return descr;
        }

        public void setRegistrationCondition(String registrationCondition) {
            this.registrationCondition = registrationCondition;
        }
        public String getRegistrationCondition() {
            return registrationCondition;
        }

        public void setStatus(int status) {
            this.status = status;
        }
        public int getStatus() {
            return status;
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

        public void setIsDeleted(String isDeleted) {
            this.isDeleted = isDeleted;
        }
        public String getIsDeleted() {
            return isDeleted;
        }

        public void setCompanyId(String companyId) {
            this.companyId = companyId;
        }
        public String getCompanyId() {
            return companyId;
        }

        public void setExtField1(String extField1) {
            this.extField1 = extField1;
        }
        public String getExtField1() {
            return extField1;
        }

        public void setExtField2(String extField2) {
            this.extField2 = extField2;
        }
        public String getExtField2() {
            return extField2;
        }

        public void setExtField3(String extField3) {
            this.extField3 = extField3;
        }
        public String getExtField3() {
            return extField3;
        }

    }

    public static class Data {

        private List<ListObj> listObj;
        private int total;
        public void setListObj(List<ListObj> listObj) {
            this.listObj = listObj;
        }
        public List<ListObj> getListObj() {
            return listObj;
        }

        public void setTotal(int total) {
            this.total = total;
        }
        public int getTotal() {
            return total;
        }

    }

}