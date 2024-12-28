package cn.walmart.app.wemother.pay.model;

//充值金额信息
public class RechargeAmount {

    private boolean isChoice;

    public boolean isChoice() {
        return isChoice;
    }

    public void setChoice(boolean choice) {
        isChoice = choice;
    }

    private int amount; // 充值金额
    private int obtainAmount; // 可获得

    public RechargeAmount(int amount) {
        this.amount = amount;
        if (amount >= 100 && amount <= 499) {
            obtainAmount = (int) (amount * 1.01f);
        } else if (amount >= 500 && amount <= 999) {
            obtainAmount = (int) (amount * 1.02f);
        } else if (amount >= 1000) {
            obtainAmount = (int) (amount * 1.03f);
        }
        //obtainAmount = (int) (amount * 1.03f);
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public int getObtainAmount() {
        return obtainAmount;
    }

    public void setObtainAmount(int obtainAmount) {
        this.obtainAmount = obtainAmount;
    }

}
