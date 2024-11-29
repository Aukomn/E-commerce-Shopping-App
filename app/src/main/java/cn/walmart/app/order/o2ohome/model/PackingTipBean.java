package cn.walmart.app.order.o2ohome.model;

import java.util.List;

import cn.walmart.app.bean.Result2;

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
