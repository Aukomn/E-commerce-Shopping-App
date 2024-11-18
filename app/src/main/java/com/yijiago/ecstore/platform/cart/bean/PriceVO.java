package com.yijiago.ecstore.platform.cart.bean;

public class PriceVO {

    /**
     * discount_price : 10.00
     * price : 45.000
     * mkt_price : 50.000
     * total_price : 90.00
     * postal_articles_tax : 0
     * blance_voucher : 0
     * isfreeshipment : 1
     * coupon_price : 0
     * admin_coupon_price : 0
     * voucher_price : 0
     * admin_voucher_price : 0
     */

    private String discount_price;
    private String price;
    private String mkt_price;
    private String total_price;
    private String postal_articles_tax;
    private String blance_voucher;
    private String isfreeshipment;
    private String coupon_price;
    private String admin_coupon_price;
    private String voucher_price;
    private String admin_voucher_price;

    public String getDiscount_price() {
        return discount_price;
    }

    public void setDiscount_price(String discount_price) {
        this.discount_price = discount_price;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getMkt_price() {
        return mkt_price;
    }

    public void setMkt_price(String mkt_price) {
        this.mkt_price = mkt_price;
    }

    public String getTotal_price() {
        return total_price;
    }

    public void setTotal_price(String total_price) {
        this.total_price = total_price;
    }

    public String getPostal_articles_tax() {
        return postal_articles_tax;
    }

    public void setPostal_articles_tax(String postal_articles_tax) {
        this.postal_articles_tax = postal_articles_tax;
    }

    public String getBlance_voucher() {
        return blance_voucher;
    }

    public void setBlance_voucher(String blance_voucher) {
        this.blance_voucher = blance_voucher;
    }

    public String getIsfreeshipment() {
        return isfreeshipment;
    }

    public void setIsfreeshipment(String isfreeshipment) {
        this.isfreeshipment = isfreeshipment;
    }

    public String getCoupon_price() {
        return coupon_price;
    }

    public void setCoupon_price(String coupon_price) {
        this.coupon_price = coupon_price;
    }

    public String getAdmin_coupon_price() {
        return admin_coupon_price;
    }

    public void setAdmin_coupon_price(String admin_coupon_price) {
        this.admin_coupon_price = admin_coupon_price;
    }

    public String getVoucher_price() {
        return voucher_price;
    }

    public void setVoucher_price(String voucher_price) {
        this.voucher_price = voucher_price;
    }

    public String getAdmin_voucher_price() {
        return admin_voucher_price;
    }

    public void setAdmin_voucher_price(String admin_voucher_price) {
        this.admin_voucher_price = admin_voucher_price;
    }
}
