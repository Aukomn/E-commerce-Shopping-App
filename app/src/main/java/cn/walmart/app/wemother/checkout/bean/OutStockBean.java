package cn.walmart.app.wemother.checkout.bean;


public class OutStockBean {

    public OutStockBean(String key, String value) {
        this.leakGoodCode = key;
        this.leakGoodInfo = value;
    }

    public String getLeakGoodCode() {
        return leakGoodCode;
    }

    public void setLeakGoodCode(String leakGoodCode) {
        this.leakGoodCode = leakGoodCode;
    }

    public String getLeakGoodInfo() {
        return leakGoodInfo;
    }

    public void setLeakGoodInfo(String leakGoodInfo) {
        this.leakGoodInfo = leakGoodInfo;
    }

    private String leakGoodCode;
    private String leakGoodInfo;

    public int getChecked() {
        return checked;
    }

    public void setChecked(int checked) {
        this.checked = checked;
    }

    private int checked;
}
