package cn.walmart.app.wemother.pay.bean;

import java.util.List;

public class PayStatusBean {

    private boolean flag;
    private String errorMessage;
    private String successMsg;
    private Data data;
    private String code;
    private String fullErrStackTraceStr;
    private List<String> errStatckTrace;
    private boolean serviceSucceed;
    public void setFlag(boolean flag) {
        this.flag = flag;
    }
    public boolean getFlag() {
        return flag;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    public String getErrorMessage() {
        return errorMessage;
    }

    public void setSuccessMsg(String successMsg) {
        this.successMsg = successMsg;
    }
    public String getSuccessMsg() {
        return successMsg;
    }

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setFullErrStackTraceStr(String fullErrStackTraceStr) {
        this.fullErrStackTraceStr = fullErrStackTraceStr;
    }
    public String getFullErrStackTraceStr() {
        return fullErrStackTraceStr;
    }

    public void setErrStatckTrace(List<String> errStatckTrace) {
        this.errStatckTrace = errStatckTrace;
    }
    public List<String> getErrStatckTrace() {
        return errStatckTrace;
    }

    public void setServiceSucceed(boolean serviceSucceed) {
        this.serviceSucceed = serviceSucceed;
    }
    public boolean getServiceSucceed() {
        return serviceSucceed;
    }

    public static class Data {

        private String orderCode;
        private String attach;
        private String orderCodeInner;
        private String no;
        private double money;
        private long companyId;
        private int paymentGateway;
        private int payStatus;
        private String saleChannelCode;
        private String transNo;
        private String payTime;
        private String errorMsg;
        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }
        public String getOrderCode() {
            return orderCode;
        }

        public void setAttach(String attach) {
            this.attach = attach;
        }
        public String getAttach() {
            return attach;
        }

        public void setOrderCodeInner(String orderCodeInner) {
            this.orderCodeInner = orderCodeInner;
        }
        public String getOrderCodeInner() {
            return orderCodeInner;
        }

        public void setNo(String no) {
            this.no = no;
        }
        public String getNo() {
            return no;
        }

        public void setMoney(double money) {
            this.money = money;
        }
        public double getMoney() {
            return money;
        }

        public void setCompanyId(long companyId) {
            this.companyId = companyId;
        }
        public long getCompanyId() {
            return companyId;
        }

        public void setPaymentGateway(int paymentGateway) {
            this.paymentGateway = paymentGateway;
        }
        public int getPaymentGateway() {
            return paymentGateway;
        }

        public void setPayStatus(int payStatus) {
            this.payStatus = payStatus;
        }
        public int getPayStatus() {
            return payStatus;
        }

        public void setSaleChannelCode(String saleChannelCode) {
            this.saleChannelCode = saleChannelCode;
        }
        public String getSaleChannelCode() {
            return saleChannelCode;
        }

        public void setTransNo(String transNo) {
            this.transNo = transNo;
        }
        public String getTransNo() {
            return transNo;
        }

        public void setPayTime(String payTime) {
            this.payTime = payTime;
        }
        public String getPayTime() {
            return payTime;
        }

        public void setErrorMsg(String errorMsg) {
            this.errorMsg = errorMsg;
        }
        public String getErrorMsg() {
            return errorMsg;
        }

    }

}
