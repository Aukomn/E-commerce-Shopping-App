package cn.walmart.app.wemother.pay.model;

public class Total {

    /**
     * total_fee : 100
     * allPayment : 100
     * obtain_point_fee : 0
     * totalCoupon : 0
     * totalVoucher : 0
     * voucher : 0
     * post_fee : 0
     * reduction : 0
     * smalldeposit : 0
     */

    private double total_fee;
    private double allPayment;
    private double obtain_point_fee;
    private double totalCoupon;
    private double totalVoucher;
    private double voucher;
    private double post_fee;
    private double reduction;
    private double smalldeposit;

    public double getTotal_fee() {
        return total_fee;
    }

    public void setTotal_fee(double total_fee) {
        this.total_fee = total_fee;
    }

    public double getAllPayment() {
        return allPayment;
    }

    public void setAllPayment(double allPayment) {
        this.allPayment = allPayment;
    }

    public double getObtain_point_fee() {
        return obtain_point_fee;
    }

    public void setObtain_point_fee(double obtain_point_fee) {
        this.obtain_point_fee = obtain_point_fee;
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

    public double getVoucher() {
        return voucher;
    }

    public void setVoucher(double voucher) {
        this.voucher = voucher;
    }

    public double getPost_fee() {
        return post_fee;
    }

    public void setPost_fee(double post_fee) {
        this.post_fee = post_fee;
    }

    public double getReduction() {
        return reduction;
    }

    public void setReduction(double reduction) {
        this.reduction = reduction;
    }

    public double getSmalldeposit() {
        return smalldeposit;
    }

    public void setSmalldeposit(double smalldeposit) {
        this.smalldeposit = smalldeposit;
    }
}
