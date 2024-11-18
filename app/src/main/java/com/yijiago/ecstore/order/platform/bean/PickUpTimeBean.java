package com.yijiago.ecstore.order.platform.bean;

import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;

import java.util.List;

public class PickUpTimeBean {

    private String code;
    private String message;
    private Data data;
    private boolean success;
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

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

    public static class ListDate {

        private String dateStr;
        private String dayStr;
        private List<String> rangeTimes;
        public void setDateStr(String dateStr) {
            this.dateStr = dateStr;
        }
        public String getDateStr() {
            return dateStr;
        }

        public void setDayStr(String dayStr) {
            this.dayStr = dayStr;
        }
        public String getDayStr() {
            return dayStr;
        }

        public void setRangeTimes(List<String> rangeTimes) {
            this.rangeTimes = rangeTimes;
        }
        public List<String> getRangeTimes() {
            return rangeTimes;
        }

    }

    public static class Data {

        private List<ListDate> listDate;
        public void setListDate(List<ListDate> listDate) {
            this.listDate = listDate;
        }
        public List<ListDate> getListDate() {
            return listDate;
        }

    }

}
