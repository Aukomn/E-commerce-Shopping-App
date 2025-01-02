package cn.walmart.app.wemother.shop.shopdetails.bean;

import com.google.gson.annotations.SerializedName;

/**
 * 作者：张海清
 * 是否收藏
 */
public class CheckCollectedBean {
    /**
     * code : 0
     * data : {"isFavorite":0}
     * fullStackTrace : null
     * message : 未收藏
     * new : null
     * success : true
     * total : null
     * trace : null
     * ut : null
     */

    private String code;
    private DataBean data;
    private Object fullStackTrace;
    private String message;
    @SerializedName("new")
    private Object newX;
    private boolean success;
    private Object total;
    private Object trace;
    private Object ut;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public Object getFullStackTrace() {
        return fullStackTrace;
    }

    public void setFullStackTrace(Object fullStackTrace) {
        this.fullStackTrace = fullStackTrace;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getNewX() {
        return newX;
    }

    public void setNewX(Object newX) {
        this.newX = newX;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Object getTotal() {
        return total;
    }

    public void setTotal(Object total) {
        this.total = total;
    }

    public Object getTrace() {
        return trace;
    }

    public void setTrace(Object trace) {
        this.trace = trace;
    }

    public Object getUt() {
        return ut;
    }

    public void setUt(Object ut) {
        this.ut = ut;
    }

    public static class DataBean {
        /**
         * isFavorite : 0
         */

        private int isFavorite;

        public int getIsFavorite() {
            return isFavorite;
        }

        public void setIsFavorite(int isFavorite) {
            this.isFavorite = isFavorite;
        }
    }
}
