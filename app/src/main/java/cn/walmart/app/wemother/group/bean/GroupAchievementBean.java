package cn.walmart.app.wemother.group.bean;

public class GroupAchievementBean {

    private double amount;
    private int num;
    private double estimateCommission;

    private int memberCount;

    private double captainEstimateCommission;

    public void setCaptainEstimateCommission(double captainEstimateCommission) {
        this.captainEstimateCommission = captainEstimateCommission;
    }
    public double getCaptainEstimateCommission() {
        return captainEstimateCommission;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public int getMemberCount() {
        return memberCount;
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

}
