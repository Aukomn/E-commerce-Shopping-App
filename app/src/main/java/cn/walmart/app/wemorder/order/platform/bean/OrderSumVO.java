package cn.walmart.app.wemorder.order.platform.bean;

public class OrderSumVO {

    /**
     * total : {"allPayment":189.8,"allPostfee":70,"disCountfee":0,"shop":[{"payment":189.8,"change_post_fee":null,"total_fee":119.8,"discount_fee":0,"obtain_point_fee":23,"post_fee":"70.00","totalWeight":10,"contain_tax":0,"total_voucher_allPayment":119.8,"smalldeposit_value":119.8,"shop_id":1}],"total_discount_fee":0,"total_voucher_allPayment":0,"smalldeposit_value":119.8,"area":true,"totalCoupon":0,"totalVoucher":0,"total_contain_tax":0,"use_coupon_num":0}
     * userPoint : {"huhuibi":0,"points":0,"huhuibao":{"r_voucher":0,"voucher":0},"smalldeposit":94796.75}
     */
    private TotalCartVO total;
    private UserPointVO userPoint;

    /**
     * @return 数据结构太混乱，外层做兼容处理
     */
    public TotalCartVO getTotal() {
        return total;
    }

    public void setTotal(TotalCartVO total) {
        this.total = total;
    }

    public UserPointVO getUserPoint() {
        return userPoint;
    }

    public void setUserPoint(UserPointVO userPoint) {
        this.userPoint = userPoint;
    }

    private double allPayment;
    private double allPostfee;
    private double disCountfee;
    private double total_discount_fee;
    private double total_voucher_allPayment;
    private double smalldeposit_value;
    private double obtain_point_fee;
    private double totalCoupon;
    private double totalVoucher;
    private double generalcard_blance;
    private double usable_generalcard;
    private double point_total;
    private double usable_point;
    private double usable_point_number;

    public void setGeneralcard_blance(double generalcard_blance) {
        this.generalcard_blance = generalcard_blance;
    }

    public void setUsable_generalcard(double usable_generalcard) {
        this.usable_generalcard = usable_generalcard;
    }

    public void setPoint_total(double point_total) {
        this.point_total = point_total;
    }

    public void setUsable_point_number(double usable_point_number) {
        this.usable_point_number = usable_point_number;
    }

    public void setUsable_point(double usable_point) {
        this.usable_point = usable_point;
    }

    public double getPoint_total() {
        if (total != null)
        {
            return total.point_total;
        }
        return point_total;
    }



    public double getUsable_point() {
        if (total != null)
        {
            return total.usable_point;
        }
        return usable_point;
    }

    public double getUsable_point_number() {
        if (total != null)
        {
            return total.usable_point_number;
        }
        return usable_point_number;
    }


    public double getGeneralcard_blance() {
        if (total != null) {
            return total.getGeneralcard_blance();
        }
        return generalcard_blance;
    }

    public double getUsable_generalcard() {
        if (total != null) {
            return total.getUsable_generalcard();
        }
        return usable_generalcard;
    }

    public double getAllPayment() {
        if (total != null) {
            total.getAllPayment();
        }
        return allPayment;
    }

    public void setAllPayment(double allPayment) {
        this.allPayment = allPayment;
    }

    public double getTotal_discount_fee() {
        if (total != null) {
            return total.getTotal_discount_fee();
        }
        return total_discount_fee;
    }

    public void setTotal_discount_fee(double total_discount_fee) {
        this.total_discount_fee = total_discount_fee;
    }

    public double getTotal_voucher_allPayment() {
        if (total != null) {
            return total.getTotal_voucher_allPayment();
        }
        return total_voucher_allPayment;
    }

    public void setTotal_voucher_allPayment(double total_voucher_allPayment) {
        this.total_voucher_allPayment = total_voucher_allPayment;
    }

    public double getSmalldeposit_value() {
        if (total != null) {
            return total.getSmalldeposit_value();
        }
        return smalldeposit_value;
    }

    public void setSmalldeposit_value(double smalldeposit_value) {
        this.smalldeposit_value = smalldeposit_value;
    }

    public double getObtain_point_fee() {
        if (total != null) {
            return total.getObtain_point_fee();
        }
        return obtain_point_fee;
    }

    public void setObtain_point_fee(double obtain_point_fee) {
        this.obtain_point_fee = obtain_point_fee;
    }

    public double getTotalCoupon() {
        if (total != null) {
            return total.getTotalCoupon();
        }
        return totalCoupon;
    }

    public void setTotalCoupon(double totalCoupon) {
        this.totalCoupon = totalCoupon;
    }

    public double getTotalVoucher() {
        if (total != null) {
            total.getTotalVoucher();
        }
        return totalVoucher;
    }

    public void setTotalVoucher(double totalVoucher) {
        this.totalVoucher = totalVoucher;
    }

    public double getAllPostfee() {
        return allPostfee;
    }

    public void setAllPostfee(double allPostfee) {
        this.allPostfee = allPostfee;
    }

    public double getDisCountfee() {
        return disCountfee;
    }

    public void setDisCountfee(double disCountfee) {
        this.disCountfee = disCountfee;
    }
}
