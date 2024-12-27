package cn.walmart.app.wemother.depositcard.bean;

public class DepositCardCodeBean {

    private String paycode;
    private String qrcode;
    private int ye;

    public void setPaycode(String paycode) {
        this.paycode = paycode;
    }

    public String getPaycode() {
        return paycode;
    }

    public void setQrcode(String qrcode) {
        this.qrcode = qrcode;
    }

    public String getQrcode() {
        return qrcode;
    }

    public void setYe(int ye) {
        this.ye = ye;
    }

    public int getYe() {
        return ye;
    }

}
