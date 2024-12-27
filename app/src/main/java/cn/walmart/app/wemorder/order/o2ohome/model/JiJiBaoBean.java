package cn.walmart.app.wemorder.order.o2ohome.model;

import java.util.List;

/**
 * Auto-generated: 2024-01-02 16:4:34
 *
 * @author bejson.com (i@bejson.com)
 * @website http://www.bejson.com/java2pojo/
 */
public class JiJiBaoBean {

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

        private String couponName;
        private String faceValue;
        private String period;
        private int sortValue;
        public void setCouponName(String couponName) {
            this.couponName = couponName;
        }
        public String getCouponName() {
            return couponName;
        }

        public void setFaceValue(String faceValue) {
            this.faceValue = faceValue;
        }
        public String getFaceValue() {
            return faceValue;
        }

        public void setPeriod(String period) {
            this.period = period;
        }
        public String getPeriod() {
            return period;
        }

        public void setSortValue(int sortValue) {
            this.sortValue = sortValue;
        }
        public int getSortValue() {
            return sortValue;
        }

    }

}
