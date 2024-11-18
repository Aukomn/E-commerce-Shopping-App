package com.yijiago.ecstore.depositcard.bean;

import java.util.List;

public class DepositCardBillItemBean {

    private String date;
    private String mkt;
    private String money;
    private String track;
    private String trans;

    public void setDate(String date) {
        this.date = date;
    }

    public String getDate() {
        return date;
    }

    public void setMkt(String mkt) {
        this.mkt = mkt;
    }

    public String getMkt() {
        return mkt;
    }

    public void setMoney(String money) {
        this.money = money;
    }

    public String getMoney() {
        return money;
    }

    public void setTrack(String track) {
        this.track = track;
    }

    public String getTrack() {
        return track;
    }

    public void setTrans(String trans) {
        this.trans = trans;
    }

    public String getTrans() {
        return trans;
    }

}
