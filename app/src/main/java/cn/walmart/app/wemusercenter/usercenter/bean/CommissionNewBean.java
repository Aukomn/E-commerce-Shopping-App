package cn.walmart.app.wemusercenter.usercenter.bean;

public class CommissionNewBean {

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

        private double captainEstimateCommission;
        private double estimateCommission;
        private double partnerEstimateCommission;
        public void setCaptainEstimateCommission(double captainEstimateCommission) {
            this.captainEstimateCommission = captainEstimateCommission;
        }
        public double getCaptainEstimateCommission() {
            return captainEstimateCommission;
        }

        public void setEstimateCommission(double estimateCommission) {
            this.estimateCommission = estimateCommission;
        }
        public double getEstimateCommission() {
            return estimateCommission;
        }

        public void setPartnerEstimateCommission(double partnerEstimateCommission) {
            this.partnerEstimateCommission = partnerEstimateCommission;
        }
        public double getPartnerEstimateCommission() {
            return partnerEstimateCommission;
        }

    }

}