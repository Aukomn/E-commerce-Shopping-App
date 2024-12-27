package cn.walmart.app.wemorder.order.platform.bean;

import java.util.List;

public class TotalCartVO {

    /**
     * @return 折扣优惠汇总
     */
    public double getDiscountSum() {
        return totalCoupon + totalVoucher;
    }

    /**
     * totalWeight : 5
     * number : 7
     * totalPrice : 890
     * totalAfterDiscount : 880
     * totalDiscount : 10
     * totalCoupon : 0
     * totalVoucher : 0
     * totalPostal_articles_tax : 0
     * obtain_point_fee : 40050
     * total_contain_tax : 0
     */
    private List<TotalCartVO> shop;

    private String totalWeight; // 总重量
    private int number; // 数量
    private double totalPrice; // 合计金额
    private double totalAfterDiscount; // 折扣后金额
    private double totalDiscount; // 总折扣金额
    private double totalCoupon;
    private double totalVoucher;
    private double totalPostal_articles_tax;
    private double obtain_point_fee;
    private double total_contain_tax;
    private double allPostfee;

    String total_weight;
    private int itemnum;
    private double total_fee;
    private double total_discount;
    private double coupon_dicount_price;
    private double post_fee;
    private double voucher_dicount_price;
    private double admin_coupon_dicount_price;
    private double admin_voucher_dicount_price;
    private double postal_articles_tax;

    private double payment;
    private double change_post_fee;
    private double discount_fee;
    private double contain_tax;

    private double allPayment;
    private double disCountfee;
    private double total_discount_fee;
    private double total_voucher_allPayment;
    private double smalldeposit_value;
    private boolean area;
    private double use_coupon_num;

    private double generalcard_blance;
    private double usable_generalcard;

    public double point_total;
    public double usable_point;
    public double usable_point_number;

    private String shop_id;
    private String shipping_type;

    public double getChange_post_fee() {
        return change_post_fee;
    }

    public void setChange_post_fee(double change_post_fee) {
        this.change_post_fee = change_post_fee;
    }

    public double getDiscount_fee() {
        return discount_fee;
    }

    public void setDiscount_fee(double discount_fee) {
        this.discount_fee = discount_fee;
    }

    public double getContain_tax() {
        return contain_tax;
    }

    public void setContain_tax(double contain_tax) {
        this.contain_tax = contain_tax;
    }

    public String getShop_id() {
        return shop_id;
    }

    public void setShop_id(String shop_id) {
        this.shop_id = shop_id;
    }

    public String getShipping_type() {
        return shipping_type;
    }

    public void setShipping_type(String shipping_type) {
        this.shipping_type = shipping_type;
    }

    public String getTotalWeight() {
        return totalWeight;
    }

    public void setTotalWeight(String totalWeight) {
        this.totalWeight = totalWeight;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getTotalAfterDiscount() {
        return totalAfterDiscount;
    }

    public void setTotalAfterDiscount(double totalAfterDiscount) {
        this.totalAfterDiscount = totalAfterDiscount;
    }

    public double getTotalDiscount() {
        return totalDiscount;
    }

    public void setTotalDiscount(double totalDiscount) {
        this.totalDiscount = totalDiscount;
    }

    public double getTotalCoupon() {
        return totalCoupon;
    }

    public void setTotalCoupon(double totalCoupon) {
        this.totalCoupon = totalCoupon;
    }

    public double getTotalVoucher() {
        return totalVoucher;
    }

    public void setTotalVoucher(double totalVoucher) {
        this.totalVoucher = totalVoucher;
    }

    public double getTotalPostal_articles_tax() {
        return totalPostal_articles_tax;
    }

    public void setTotalPostal_articles_tax(double totalPostal_articles_tax) {
        this.totalPostal_articles_tax = totalPostal_articles_tax;
    }

    public double getObtain_point_fee() {
        return obtain_point_fee;
    }

    public void setObtain_point_fee(double obtain_point_fee) {
        this.obtain_point_fee = obtain_point_fee;
    }

    public double getTotal_contain_tax() {
        return total_contain_tax;
    }

    public void setTotal_contain_tax(double total_contain_tax) {
        this.total_contain_tax = total_contain_tax;
    }

    public double getAllPostfee() {
        return allPostfee;
    }

    public void setAllPostfee(double allPostfee) {
        this.allPostfee = allPostfee;
    }

    public String getTotal_weight() {
        return total_weight;
    }

    public void setTotal_weight(String total_weight) {
        this.total_weight = total_weight;
    }

    public int getItemnum() {
        return itemnum;
    }

    public void setItemnum(int itemnum) {
        this.itemnum = itemnum;
    }

    public double getTotal_fee() {
        return total_fee;
    }

    public void setTotal_fee(double total_fee) {
        this.total_fee = total_fee;
    }

    public double getTotal_discount() {
        return total_discount;
    }

    public void setTotal_discount(double total_discount) {
        this.total_discount = total_discount;
    }

    public double getCoupon_dicount_price() {
        return coupon_dicount_price;
    }

    public void setCoupon_dicount_price(double coupon_dicount_price) {
        this.coupon_dicount_price = coupon_dicount_price;
    }

    public double getPost_fee() {
        return post_fee;
    }

    public void setPost_fee(double post_fee) {
        this.post_fee = post_fee;
    }

    public double getVoucher_dicount_price() {
        return voucher_dicount_price;
    }

    public void setVoucher_dicount_price(double voucher_dicount_price) {
        this.voucher_dicount_price = voucher_dicount_price;
    }

    public double getAdmin_coupon_dicount_price() {
        return admin_coupon_dicount_price;
    }

    public void setAdmin_coupon_dicount_price(double admin_coupon_dicount_price) {
        this.admin_coupon_dicount_price = admin_coupon_dicount_price;
    }

    public double getAdmin_voucher_dicount_price() {
        return admin_voucher_dicount_price;
    }

    public void setAdmin_voucher_dicount_price(double admin_voucher_dicount_price) {
        this.admin_voucher_dicount_price = admin_voucher_dicount_price;
    }

    public double getPostal_articles_tax() {
        return postal_articles_tax;
    }

    public void setPostal_articles_tax(double postal_articles_tax) {
        this.postal_articles_tax = postal_articles_tax;
    }

    public double getPayment() {
        return payment;
    }

    public void setPayment(double payment) {
        this.payment = payment;
    }

    public double getAllPayment() {
        return allPayment;
    }

    public void setAllPayment(double allPayment) {
        this.allPayment = allPayment;
    }

    public double getDisCountfee() {
        return disCountfee;
    }

    public void setDisCountfee(double disCountfee) {
        this.disCountfee = disCountfee;
    }

    public double getTotal_discount_fee() {
        return total_discount_fee;
    }

    public void setTotal_discount_fee(double total_discount_fee) {
        this.total_discount_fee = total_discount_fee;
    }

    public double getTotal_voucher_allPayment() {
        return total_voucher_allPayment;
    }

    public void setTotal_voucher_allPayment(double total_voucher_allPayment) {
        this.total_voucher_allPayment = total_voucher_allPayment;
    }

    public double getSmalldeposit_value() {
        return smalldeposit_value;
    }

    public void setSmalldeposit_value(double smalldeposit_value) {
        this.smalldeposit_value = smalldeposit_value;
    }

    public double getUsable_generalcard() {
        return usable_generalcard;
    }

    public void setUsable_generalcard(double usable_generalcard) {
        this.usable_generalcard = usable_generalcard;
    }

    public double getGeneralcard_blance() {
        return generalcard_blance;
    }

    public void setGeneralcard_blance(double generalcard_blance) {
        this.generalcard_blance = generalcard_blance;
    }

    public boolean isArea() {
        return area;
    }

    public void setArea(boolean area) {
        this.area = area;
    }

    public double getUse_coupon_num() {
        return use_coupon_num;
    }

    public void setUse_coupon_num(double use_coupon_num) {
        this.use_coupon_num = use_coupon_num;
    }

    public List<TotalCartVO> getShop() {
        return shop;
    }

    public void setShop(List<TotalCartVO> shop) {
        this.shop = shop;
    }
}
