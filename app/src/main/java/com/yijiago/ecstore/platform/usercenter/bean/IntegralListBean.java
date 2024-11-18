package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.List;

/**
 * Auto-generated: 2022-06-10 14:54:58
 *
 * @author bejson.com (i@bejson.com)
 * @website http://www.bejson.com/java2pojo/
 */
public class IntegralListBean {

    private String code;
    private List<Data> data;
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

    public static class Data {

        private List<CustAccntLogs> custAccntLogs;
        private int pageCount;
        private int rowsCount;
        public void setCustAccntLogs(List<CustAccntLogs> custAccntLogs) {
            this.custAccntLogs = custAccntLogs;
        }
        public List<CustAccntLogs> getCustAccntLogs() {
            return custAccntLogs;
        }

        public void setPageCount(int pageCount) {
            this.pageCount = pageCount;
        }
        public int getPageCount() {
            return pageCount;
        }

        public void setRowsCount(int rowsCount) {
            this.rowsCount = rowsCount;
        }
        public int getRowsCount() {
            return rowsCount;
        }

    }

    public static class CustAccntLogs {

        private double amount;
        private double balance;
        private String logdate;

        public void setAmount(double amount) {
            this.amount = amount;
        }
        public double getAmount() {
            return amount;
        }

        public void setBalance(double balance) {
            this.balance = balance;
        }
        public double getBalance() {
            return balance;
        }


        public void setLogdate(String logdate) {
            this.logdate = logdate;
        }
        public String getLogdate() {
            return logdate;
        }

    }

}
