package cn.walmart.app.wemother.checkout.bean;

import java.util.List;

public class PackingTipBean {
    private String packingName;
    private String fee;
    private List<String> info;

    public String getPackingName() {
        return packingName;
    }

    public void setPackingName(String packingName) {
        this.packingName = packingName;
    }

    public String getFee() {
        return fee;
    }

    public void setFee(String fee) {
        this.fee = fee;
    }

    public List<String> getInfo() {
        return info;
    }

    public void setInfo(List<String> info) {
        this.info = info;
    }


}
