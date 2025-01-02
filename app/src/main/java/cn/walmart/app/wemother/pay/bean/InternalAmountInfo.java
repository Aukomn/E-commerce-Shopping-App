package cn.walmart.app.wemother.pay.bean;

import java.util.List;

public class InternalAmountInfo {

    private double canUseFlq;
    private double canUseJf;
    private double canUseJfAmount;
    private double canUseTyk;
    private double canUseYe;
    private double outPay;
    private double totalFlq;
    private double totalJf;
    private double totalTyk;
    private double totalYe;
    private double interPay;
    private double canUseXjq;
    private double totalXjq;
    private double canUseCcbCoupon;
    private double totalCcbCoupon;
    private double canUseVipCoupon;
    private double totalVipCoupon;
    //是否支付内部资产抵扣运费
    private int isDeductPackingFee;

    public int getIsDeductPackingFee() {
        return isDeductPackingFee;
    }

    public void setIsDeductPackingFee(int isDeductPackingFee) {
        this.isDeductPackingFee = isDeductPackingFee;
    }

    public void setCanUseVipCoupon(double canUseVipCoupon) {
        this.canUseVipCoupon = canUseVipCoupon;
    }
    public double getCanUseVipCoupon() {
        return canUseVipCoupon;
    }
    public void setTotalVipCoupon(double totalVipCoupon) {
        this.totalVipCoupon = totalVipCoupon;
    }
    public double getTotalVipCoupon() {
        return totalVipCoupon;
    }

    public void setCanUseCcbCoupon(double canUseCcbCoupon) {
        this.canUseCcbCoupon = canUseCcbCoupon;
    }
    public double getCanUseCcbCoupon() {
        return canUseCcbCoupon;
    }
    public void setTotalCcbCoupon(double totalCcbCoupon) {
        this.totalCcbCoupon = totalCcbCoupon;
    }
    public double getTotalCcbCoupon() {
        return totalCcbCoupon;
    }

    public void setCanUseXjq(double canUseXjq) {
        this.canUseXjq = canUseXjq;
    }
    public double getCanUseXjq() {
        return canUseXjq;
    }
    public void setTotalXjq(double totalXjq) {
        this.totalXjq = totalXjq;
    }
    public double getTotalXjq() {
        return totalXjq;
    }
    private List<DeductInfo> deductInfoList;

    public void setDeductInfoList(List<DeductInfo> deductInfoList) {
        this.deductInfoList = deductInfoList;
    }
    public List<DeductInfo> getDeductInfoList() {
        return deductInfoList;
    }

    public void setInterPay(double interPay) {
        this.interPay = interPay;
    }
    public double getInterPay() {
        return interPay;
    }

    public void setCanUseFlq(double canUseFlq) {
        this.canUseFlq = canUseFlq;
    }
    public double getCanUseFlq() {
        return canUseFlq;
    }

    public void setCanUseJf(double canUseJf) {
        this.canUseJf = canUseJf;
    }
    public double getCanUseJf() {
        return canUseJf;
    }

    public void setCanUseJfAmount(double canUseJfAmount) {
        this.canUseJfAmount = canUseJfAmount;
    }
    public double getCanUseJfAmount() {
        return canUseJfAmount;
    }

    public void setCanUseTyk(double canUseTyk) {
        this.canUseTyk = canUseTyk;
    }
    public double getCanUseTyk() {
        return canUseTyk;
    }

    public void setCanUseYe(double canUseYe) {
        this.canUseYe = canUseYe;
    }
    public double getCanUseYe() {
        return canUseYe;
    }

    public void setOutPay(double outPay) {
        this.outPay = outPay;
    }
    public double getOutPay() {
        return outPay;
    }

    public void setTotalFlq(double totalFlq) {
        this.totalFlq = totalFlq;
    }
    public double getTotalFlq() {
        return totalFlq;
    }

    public void setTotalJf(double totalJf) {
        this.totalJf = totalJf;
    }
    public double getTotalJf() {
        return totalJf;
    }

    public void setTotalTyk(double totalTyk) {
        this.totalTyk = totalTyk;
    }
    public double getTotalTyk() {
        return totalTyk;
    }

    public void setTotalYe(double totalYe) {
        this.totalYe = totalYe;
    }
    public double getTotalYe() {
        return totalYe;
    }

}