package com.yijiago.ecstore.pay.model;


import com.yijiago.ecstore.BuildConfig;
import com.yijiago.ecstore.platform.membercode.mode.PaymentChannelVO;
import com.yijiago.ecstore.utils.StringUtil;

import org.json.JSONObject;

//支付方式
public class PaymentInfo {

    //支付方式
    public static final String TYPE_ALI_PAY = "alipayApp"; //支付宝
    public static final String TYPE_WE_CHAT = "wxpayApp"; //微信支付
    public static final String TYPE_UNION_PAY = "wapupacp"; //银联
    public static final String TYPE_CMB_PAY = "cmbpayApp"; //招行一卡通
    public static final String TYPE_CCB_PAY = "ccbpayApp"; //建行
//    public static final String TYPE_CMB_PAY = "cmbpayApp"; //工行

    //图标
    public String imageURL;

    //名称
    public String title;

    //提示语
    public String tip;

    //是否选中
    public boolean tick;

    //类型
    public String type;


    public PaymentInfo() {
    }

    public PaymentInfo(JSONObject object) {

        type = object.optString("app_id");
        imageURL = object.optString("img");
        title = object.optString("app_display_name");
        tip = object.optString("app_des");
        if (!StringUtil.isEmpty(tip)) {
            tip = tip.replace("&nbsp;", "");
        }
    }

    //是否支持该支付方式
    public static boolean isSupport(String type) {
        switch (type) {
            case TYPE_ALI_PAY:
            case TYPE_WE_CHAT:
            case TYPE_CMB_PAY:
            case TYPE_CCB_PAY:
                return true;
            case PaymentChannelVO.TYPE_DEPOSIT:
                return BuildConfig.DEBUG;
            default:
                return false;
        }
    }
}
