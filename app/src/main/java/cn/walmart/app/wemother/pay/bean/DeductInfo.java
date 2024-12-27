package cn.walmart.app.wemother.pay.bean;

public class DeductInfo {

    private String deductCardNo;
    private double amount;
    private String payCode;

    public DeductInfo(){

    }

    public DeductInfo(String deductCardNo,double amount){
        this.deductCardNo = deductCardNo;
        this.amount = amount;
    }

    public String getDeductCardNo() {
        return deductCardNo;
    }

    public void setDeductCardNo(String deductCardNo) {
        this.deductCardNo = deductCardNo;
    }

    public String getPayCode() {
        return payCode;
    }

    public void setPayCode(String payCode) {
        this.payCode = payCode;
    }


    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

}
