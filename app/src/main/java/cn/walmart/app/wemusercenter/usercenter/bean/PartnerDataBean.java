package cn.walmart.app.wemusercenter.usercenter.bean;

public class PartnerDataBean {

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

        private double amount;
        private int num;
        private double estimateCommission;
        private int partnerEstimateCommission;
        private int captainEstimateCommission;
        private int memberCount;
        private int addCaptainNum;

        public void setAddCaptainNum(int addCaptainNum) {
            this.addCaptainNum = addCaptainNum;
        }
        public int getAddCaptainNum() {
            return addCaptainNum;
        }
        public void setAmount(double amount) {
            this.amount = amount;
        }
        public double getAmount() {
            return amount;
        }

        public void setNum(int num) {
            this.num = num;
        }
        public int getNum() {
            return num;
        }

        public void setEstimateCommission(double estimateCommission) {
            this.estimateCommission = estimateCommission;
        }
        public double getEstimateCommission() {
            return estimateCommission;
        }

        public void setPartnerEstimateCommission(int partnerEstimateCommission) {
            this.partnerEstimateCommission = partnerEstimateCommission;
        }
        public int getPartnerEstimateCommission() {
            return partnerEstimateCommission;
        }

        public void setCaptainEstimateCommission(int captainEstimateCommission) {
            this.captainEstimateCommission = captainEstimateCommission;
        }
        public int getCaptainEstimateCommission() {
            return captainEstimateCommission;
        }

        public void setMemberCount(int memberCount) {
            this.memberCount = memberCount;
        }
        public int getMemberCount() {
            return memberCount;
        }

    }

}