package cn.walmart.app.wemusercenter.usercenter.bean;

import java.util.List;

public class VipInterestsBean {

    private String code;
    private List<Data> data;
    private String fullStackTrace;
    private String message;
    private boolean success;
    private String total;
    private String trace;
    private String ut;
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

    public void setFullStackTrace(String fullStackTrace) {
        this.fullStackTrace = fullStackTrace;
    }
    public String getFullStackTrace() {
        return fullStackTrace;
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

    public void setTotal(String total) {
        this.total = total;
    }
    public String getTotal() {
        return total;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }
    public String getTrace() {
        return trace;
    }

    public void setUt(String ut) {
        this.ut = ut;
    }
    public String getUt() {
        return ut;
    }

    public static class Data {

        private String desc;
        private String ext;
        private String icon;
        private int id;
        private String name;
        private String phone;
        private String site;
        private int type;
        public void setDesc(String desc) {
            this.desc = desc;
        }
        public String getDesc() {
            return desc;
        }

        public void setExt(String ext) {
            this.ext = ext;
        }
        public String getExt() {
            return ext;
        }

        public void setIcon(String icon) {
            this.icon = icon;
        }
        public String getIcon() {
            return icon;
        }

        public void setId(int id) {
            this.id = id;
        }
        public int getId() {
            return id;
        }

        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }
        public String getPhone() {
            return phone;
        }

        public void setSite(String site) {
            this.site = site;
        }
        public String getSite() {
            return site;
        }

        public void setType(int type) {
            this.type = type;
        }
        public int getType() {
            return type;
        }

    }

    public static class Ext {

        private String benefitsDesc;
        private int dateType;
        private int limit;
        private int used;
        private boolean isReservation;
        public void setBenefitsDesc(String benefitsDesc) {
            this.benefitsDesc = benefitsDesc;
        }
        public String getBenefitsDesc() {
            return benefitsDesc;
        }

        public void setDateType(int dateType) {
            this.dateType = dateType;
        }
        public int getDateType() {
            return dateType;
        }

        public void setLimit(int limit) {
            this.limit = limit;
        }
        public int getLimit() {
            return limit;
        }

        public void setUsed(int used) {
            this.used = used;
        }
        public int getUsed() {
            return used;
        }

        public void setIsReservation(boolean isReservation) {
            this.isReservation = isReservation;
        }
        public boolean getIsReservation() {
            return isReservation;
        }

        public String getDateTypeString() {
            switch (dateType) {
                case 1:
                    return "年";
                case 2:
                    return "月";
                case 3:
                    return "日";
            }
            return "月";
        }

    }

}