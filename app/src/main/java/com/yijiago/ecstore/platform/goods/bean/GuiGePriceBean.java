package com.yijiago.ecstore.platform.goods.bean;

public class GuiGePriceBean {
    public Double price;
    public double originPrice;
    public int num;

    public GuiGePriceBean(Double price,double originPrice, int num) {
        this.price = price;
        this.originPrice = originPrice;
        this.num = num;
    }
}
