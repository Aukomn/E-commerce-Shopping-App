package cn.walmart.app.wemother.group.bean;

import java.util.List;

public class CommunityGrouponCategoryBean {


    private String code;
    private String message;
    private List<DataDTO> data;
    private Integer total;
    private Integer totalPages;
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

    public List<DataDTO> getData() {
        return data;
    }

    public void setData(List<DataDTO> data) {
        this.data = data;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public static class DataDTO {
        private String id;
        private Object createUserid;
        private String createTime;
        private Object updateUserid;
        private Object updateTime;
        private String createUsername;
        private Object updateUsername;
        private Integer companyId;
        private Object isDeleted;
        private String name;

        public String getId() {
            return id;
        }

        public void setId(String id) {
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

        public Object getIsDeleted() {
            return isDeleted;
        }

        public void setIsDeleted(Object isDeleted) {
            this.isDeleted = isDeleted;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
