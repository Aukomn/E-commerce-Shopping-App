package cn.walmart.app.wemorder.order.platform.bean;

public class OnSiteSubmissionBean {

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

        private String taskId;
        private String orderId;
        private String kuaidinum;
        private String attach;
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

        public void setKuaidinum(String kuaidinum) {
            this.kuaidinum = kuaidinum;
        }
        public String getKuaidinum() {
            return kuaidinum;
        }

        public void setAttach(String attach) {
            this.attach = attach;
        }
        public String getAttach() {
            return attach;
        }

    }

}