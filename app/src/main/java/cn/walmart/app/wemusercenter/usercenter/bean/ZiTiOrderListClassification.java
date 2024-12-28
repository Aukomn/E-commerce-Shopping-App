package cn.walmart.app.wemusercenter.usercenter.bean;

import java.util.List;

public class ZiTiOrderListClassification {

    private List<ZiTiOrderListBean.Data> allZiTiData;
    private List<ZiTiOrderListBean.Data> canZiTiData;
    private List<ZiTiOrderListBean.Data> alreadyZiTiData;
    private boolean checked;

    public void setAllZiTiData(List<ZiTiOrderListBean.Data> data) {
        this.allZiTiData = data;
    }

    public List<ZiTiOrderListBean.Data> getAllZiTiData() {
        return allZiTiData;
    }

    public boolean getChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    public void setCanZiTiData(List<ZiTiOrderListBean.Data> data) {
        this.canZiTiData = data;
    }

    public List<ZiTiOrderListBean.Data> getCanZiTiData() {
        return canZiTiData;
    }

    public void setAlreadyZiTiData(List<ZiTiOrderListBean.Data> data) {
        this.alreadyZiTiData = data;
    }

    public List<ZiTiOrderListBean.Data> getAlreadyZiTiData() {
        return alreadyZiTiData;
    }

}