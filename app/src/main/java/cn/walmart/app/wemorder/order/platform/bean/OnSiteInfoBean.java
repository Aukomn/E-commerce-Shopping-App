package cn.walmart.app.wemorder.order.platform.bean;

public class OnSiteInfoBean {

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

    public static class Data {

        private int id;
        private String orderCode;
        private long returnId;
        private String companyCode;
        private String receiveName;
        private String receiveMobile;
        private String receiveAddress;
        private String sendName;
        private String sendMobile;
        private String sendAddress;
        private String cargo;
        private String payment;
        private String weight;
        private String remark;
        private String pickupTime;
        private String responseStatus;
        private String failMsg;
        private String taskId;
        private String orderId;
        private int status;
        private String courierName;
        private String courierMobile;
        private String freight;
        private String createTime;
        private String cancelMsg;
        private String kuaidinum;
        private String companyName;
        private String returnCode;
        private String statusStr;
        public void setId(int id) {
            this.id = id;
        }
        public int getId() {
            return id;
        }

        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }
        public String getOrderCode() {
            return orderCode;
        }

        public void setReturnId(long returnId) {
            this.returnId = returnId;
        }
        public long getReturnId() {
            return returnId;
        }

        public void setCompanyCode(String companyCode) {
            this.companyCode = companyCode;
        }
        public String getCompanyCode() {
            return companyCode;
        }

        public void setReceiveName(String receiveName) {
            this.receiveName = receiveName;
        }
        public String getReceiveName() {
            return receiveName;
        }

        public void setReceiveMobile(String receiveMobile) {
            this.receiveMobile = receiveMobile;
        }
        public String getReceiveMobile() {
            return receiveMobile;
        }

        public void setReceiveAddress(String receiveAddress) {
            this.receiveAddress = receiveAddress;
        }
        public String getReceiveAddress() {
            return receiveAddress;
        }

        public void setSendName(String sendName) {
            this.sendName = sendName;
        }
        public String getSendName() {
            return sendName;
        }

        public void setSendMobile(String sendMobile) {
            this.sendMobile = sendMobile;
        }
        public String getSendMobile() {
            return sendMobile;
        }

        public void setSendAddress(String sendAddress) {
            this.sendAddress = sendAddress;
        }
        public String getSendAddress() {
            return sendAddress;
        }

        public void setCargo(String cargo) {
            this.cargo = cargo;
        }
        public String getCargo() {
            return cargo;
        }

        public void setPayment(String payment) {
            this.payment = payment;
        }
        public String getPayment() {
            return payment;
        }

        public void setWeight(String weight) {
            this.weight = weight;
        }
        public String getWeight() {
            return weight;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }
        public String getRemark() {
            return remark;
        }

        public void setPickupTime(String pickupTime) {
            this.pickupTime = pickupTime;
        }
        public String getPickupTime() {
            return pickupTime;
        }

        public void setResponseStatus(String responseStatus) {
            this.responseStatus = responseStatus;
        }
        public String getResponseStatus() {
            return responseStatus;
        }

        public void setFailMsg(String failMsg) {
            this.failMsg = failMsg;
        }
        public String getFailMsg() {
            return failMsg;
        }

        public void setTaskId(String taskId) {
            this.taskId = taskId;
        }
        public String getTaskId() {
            return taskId;
        }

        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }
        public String getOrderId() {
            return orderId;
        }

        public void setStatus(int status) {
            this.status = status;
        }
        public int getStatus() {
            return status;
        }

        public void setCourierName(String courierName) {
            this.courierName = courierName;
        }
        public String getCourierName() {
            return courierName;
        }

        public void setCourierMobile(String courierMobile) {
            this.courierMobile = courierMobile;
        }
        public String getCourierMobile() {
            return courierMobile;
        }

        public void setFreight(String freight) {
            this.freight = freight;
        }
        public String getFreight() {
            return freight;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }
        public String getCreateTime() {
            return createTime;
        }

        public void setCancelMsg(String cancelMsg) {
            this.cancelMsg = cancelMsg;
        }
        public String getCancelMsg() {
            return cancelMsg;
        }

        public void setKuaidinum(String kuaidinum) {
            this.kuaidinum = kuaidinum;
        }
        public String getKuaidinum() {
            return kuaidinum;
        }

        public void setCompanyName(String companyName) {
            this.companyName = companyName;
        }
        public String getCompanyName() {
            return companyName;
        }

        public void setReturnCode(String returnCode) {
            this.returnCode = returnCode;
        }
        public String getReturnCode() {
            return returnCode;
        }

        public void setStatusStr(String statusStr) {
            this.statusStr = statusStr;
        }
        public String getStatusStr() {
            return statusStr;
        }

    }

}