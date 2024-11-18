package com.yijiago.ecstore.platform.cart.bean;

import java.util.List;

public class PlusVipBean {

    private String code;
    private Data data;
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

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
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

    public static class CustTag {

        private String key;
        private String ntag;
        private String value;
        public void setKey(String key) {
            this.key = key;
        }
        public String getKey() {
            return key;
        }

        public void setNtag(String ntag) {
            this.ntag = ntag;
        }
        public String getNtag() {
            return ntag;
        }

        public void setValue(String value) {
            this.value = value;
        }
        public String getValue() {
            return value;
        }

    }

    public static class Tags {

        private List<CustTag> custTag;
        public void setCustTag(List<CustTag> custTag) {
            this.custTag = custTag;
        }
        public List<CustTag> getCustTag() {
            return custTag;
        }

    }

    public static class Data {

        private int custType;
        private String custTypename;
        private List<Tags> tags;
        public void setCustType(int custType) {
            this.custType = custType;
        }
        public int getCustType() {
            return custType;
        }

        public void setCustTypename(String custTypename) {
            this.custTypename = custTypename;
        }
        public String getCustTypename() {
            return custTypename;
        }

        public void setTags(List<Tags> tags) {
            this.tags = tags;
        }
        public List<Tags> getTags() {
            return tags;
        }

    }

}
