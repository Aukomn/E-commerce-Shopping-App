package cn.walmart.app.wemother.group.bean;

public class WithdrawalAmountBean {

    private String code;
    private Data data;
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

    public void setData(Data data) {
        this.data = data;
    }

    public Data getData() {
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

        private double balanceAmount;
        private double cashedOutAmount;
        private double cashingOutAmount;
        private String companyId;
        private String createTime;
        private String createUserid;
        private String createUsername;
        private int cumulateAmount;
        private int freezenAmount;
        private String headPicUrl;
        private String id;
        private boolean isCommission;
        private String isDeleted;
        private String nickname;
        private String updateTime;
        private String updateUserid;
        private String updateUsername;
        private String usedAmount;
        private int yesterDayCumulate;

        public void setBalanceAmount(double balanceAmount) {
            this.balanceAmount = balanceAmount;
        }

        public double getBalanceAmount() {
            return balanceAmount;
        }

        public void setCashedOutAmount(double cashedOutAmount) {
            this.cashedOutAmount = cashedOutAmount;
        }

        public double getCashedOutAmount() {
            return cashedOutAmount;
        }

        public void setCashingOutAmount(double cashingOutAmount) {
            this.cashingOutAmount = cashingOutAmount;
        }

        public double getCashingOutAmount() {
            return cashingOutAmount;
        }

        public void setCompanyId(String companyId) {
            this.companyId = companyId;
        }

        public String getCompanyId() {
            return companyId;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateUserid(String createUserid) {
            this.createUserid = createUserid;
        }

        public String getCreateUserid() {
            return createUserid;
        }

        public void setCreateUsername(String createUsername) {
            this.createUsername = createUsername;
        }

        public String getCreateUsername() {
            return createUsername;
        }

        public void setCumulateAmount(int cumulateAmount) {
            this.cumulateAmount = cumulateAmount;
        }

        public int getCumulateAmount() {
            return cumulateAmount;
        }

        public void setFreezenAmount(int freezenAmount) {
            this.freezenAmount = freezenAmount;
        }

        public int getFreezenAmount() {
            return freezenAmount;
        }

        public void setHeadPicUrl(String headPicUrl) {
            this.headPicUrl = headPicUrl;
        }

        public String getHeadPicUrl() {
            return headPicUrl;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }

        public void setIsCommission(boolean isCommission) {
            this.isCommission = isCommission;
        }

        public boolean getIsCommission() {
            return isCommission;
        }

        public void setIsDeleted(String isDeleted) {
            this.isDeleted = isDeleted;
        }

        public String getIsDeleted() {
            return isDeleted;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getNickname() {
            return nickname;
        }

        public void setUpdateTime(String updateTime) {
            this.updateTime = updateTime;
        }

        public String getUpdateTime() {
            return updateTime;
        }

        public void setUpdateUserid(String updateUserid) {
            this.updateUserid = updateUserid;
        }

        public String getUpdateUserid() {
            return updateUserid;
        }

        public void setUpdateUsername(String updateUsername) {
            this.updateUsername = updateUsername;
        }

        public String getUpdateUsername() {
            return updateUsername;
        }

        public void setUsedAmount(String usedAmount) {
            this.usedAmount = usedAmount;
        }

        public String getUsedAmount() {
            return usedAmount;
        }

        public void setYesterDayCumulate(int yesterDayCumulate) {
            this.yesterDayCumulate = yesterDayCumulate;
        }

        public int getYesterDayCumulate() {
            return yesterDayCumulate;
        }

    }

}
