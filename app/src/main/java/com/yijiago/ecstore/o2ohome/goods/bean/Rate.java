package com.yijiago.ecstore.o2ohome.goods.bean;


import com.yijiago.ecstore.platform.goods.bean.RateInfoVO;

public class Rate {

    public static final int TYPE_ALL = 0;
    public static final int TYPE_GOOD = 1;
    public static final int TYPE_NEUTRAL = 2;
    public static final int TYPE_BAD = 3;
    public static final int TYPE_PICTURE = 4;

    private int item_id;
    private String title;

    private int countRateData;
    private int countRateGood;
    private int countRateNeutral;
    private int countRateBad;
    private int countRatePic;

    private RateInfoVO rateData;
    private RateInfoVO rateGood;
    private RateInfoVO rateNeutral;
    private RateInfoVO rateBad;
    private RateInfoVO ratePic;

    public int getItem_id() {
        return item_id;
    }

    public void setItem_id(int item_id) {
        this.item_id = item_id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getCountRateData() {
        return countRateData;
    }

    public void setCountRateData(int countRateData) {
        this.countRateData = countRateData;
    }

    public int getCountRateGood() {
        return countRateGood;
    }

    public void setCountRateGood(int countRateGood) {
        this.countRateGood = countRateGood;
    }

    public int getCountRateNeutral() {
        return countRateNeutral;
    }

    public void setCountRateNeutral(int countRateNeutral) {
        this.countRateNeutral = countRateNeutral;
    }

    public int getCountRateBad() {
        return countRateBad;
    }

    public void setCountRateBad(int countRateBad) {
        this.countRateBad = countRateBad;
    }

    public int getCountRatePic() {
        return countRatePic;
    }

    public void setCountRatePic(int countRatePic) {
        this.countRatePic = countRatePic;
    }

    public RateInfoVO getRateData() {
        return rateData;
    }

    public void setRateData(RateInfoVO rateData) {
        this.rateData = rateData;
    }

    public RateInfoVO getRateGood() {
        return rateGood;
    }

    public void setRateGood(RateInfoVO rateGood) {
        this.rateGood = rateGood;
    }

    public RateInfoVO getRateNeutral() {
        return rateNeutral;
    }

    public void setRateNeutral(RateInfoVO rateNeutral) {
        this.rateNeutral = rateNeutral;
    }

    public RateInfoVO getRateBad() {
        return rateBad;
    }

    public void setRateBad(RateInfoVO rateBad) {
        this.rateBad = rateBad;
    }

    public RateInfoVO getRatePic() {
        return ratePic;
    }

    public void setRatePic(RateInfoVO ratePic) {
        this.ratePic = ratePic;
    }

}
