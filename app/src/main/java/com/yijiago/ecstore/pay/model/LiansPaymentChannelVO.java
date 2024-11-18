package com.yijiago.ecstore.pay.model;

import androidx.annotation.DrawableRes;

import com.yijiago.ecstore.platform.membercode.mode.PaymentChannelVO;


public class LiansPaymentChannelVO extends PaymentChannelVO {

    public static final String TYPE_REBATE = "rebate"; //返利券
    public static final String TYPE_CARD = "card"; //电子购物卡
    public static final String TYPE_DEPOSIT_CARD = "deposit_card"; //储值卡
    public static final String TYPE_POINT = "point"; //积分
    public static final String TYPE_CASH = "cash"; //现金券
    public static final String TYPE_CCB_COUPON = "ccb_coupon"; //建行券
    public static final String TYPE_VIP = "vip"; //九龙金卡

    @Override
    public boolean isDisable() {
        return availableAmount <= 0 || super.isDisable();
    }

    @DrawableRes
    private int iconRes;
    private double balance;
    private double availableAmount;
    public double point;
    private double usedAmount;

    public int getIconRes() {
        return iconRes;
    }

    public void setIconRes(int iconRes) {
        this.iconRes = iconRes;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public double getAvailableAmount() {
        return availableAmount;
    }

    public void setAvailableAmount(double availableAmount) {
        this.availableAmount = availableAmount;
    }

    public double getUsedAmount() {
        return usedAmount;
    }

    public void setUsedAmount(double usedAmount) {
        this.usedAmount = usedAmount;
    }

    public double getPoint() {
        return point;
    }

    public void setPoint(double point) {
        this.point = point;
    }
}
