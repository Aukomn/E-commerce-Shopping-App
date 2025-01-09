package cn.walmart.app.wemother.group.bean;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * 发放明细
 */
public class DistirbutionDetailChildBean {
    /**
     * code : 0
     * message : null
     * fullStackTrace : null
     * trace : null
     * ut : null
     * total : null
     * data : {"listObj":[],"total":0}
     * success : true
     * new : null
     */

    private String code;
    private String message;
    private String fullStackTrace;
    private String trace;
    private String ut;
    private int total;
    private DataBean data;
    private boolean success;
    @SerializedName("new")
    private String newX;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Object getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getFullStackTrace() {
        return fullStackTrace;
    }

    public void setFullStackTrace(String fullStackTrace) {
        this.fullStackTrace = fullStackTrace;
    }

    public Object getTrace() {
        return trace;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }

    public Object getUt() {
        return ut;
    }

    public void setUt(String ut) {
        this.ut = ut;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Object getNewX() {
        return newX;
    }

    public void setNewX(String newX) {
        this.newX = newX;
    }

    public static class DataBean {
        /**
         * listObj : []
         * total : 0
         */

        public static class Item {
            private double amount;
            private String captainOrderAuditTime;
            private int captainOrderAuditStatus;
            private String orderCode;

            public double getAmount() {
                return amount;
            }

            public void setAmount(double amount) {
                this.amount = amount;
            }

            public String getCaptainOrderAuditTime() {
                return captainOrderAuditTime;
            }

            public void setCaptainOrderAuditTime(String captainOrderAuditTime) {
                this.captainOrderAuditTime = captainOrderAuditTime;
            }

            public int getCaptainOrderAuditStatus() {
                return captainOrderAuditStatus;
            }

            public void setCaptainOrderAuditStatus(int captainOrderAuditStatus) {
                this.captainOrderAuditStatus = captainOrderAuditStatus;
            }

            public String getOrderCode() {
                return orderCode;
            }

            public void setOrderCode(String orderCode) {
                this.orderCode = orderCode;
            }
        }

        private int total;
        private List<Item> listObj;

        public int getTotal() {
            return total;
        }

        public void setTotal(int total) {
            this.total = total;
        }

        public List<Item> getListObj() {
            return listObj;
        }

        public void setListObj(List<Item> listObj) {
            this.listObj = listObj;
        }
    }
}
