package cn.walmart.app.wemother.pay.model;

import androidx.annotation.DrawableRes;

import org.json.JSONObject;

//联盛支付
public class LiansPaymentInfo extends PaymentInfo {

    //类型
    public static final String TYPE_REBATE = "rebate"; //返利券
    public static final String TYPE_CARD = "card"; //电子购物卡
    public static final String TYPE_DEPOSIT_CARD = "deposit_card"; //通用储值卡

    //余额
    public String balance;

    //可使用金额
    public String usefulAmount;

    //当前已使用金额
    public String usedAmount;

    //图标
    public @DrawableRes
    int iconRes;

    public LiansPaymentInfo() {
    }

    public LiansPaymentInfo(JSONObject object) {
        super(object);
    }
}
