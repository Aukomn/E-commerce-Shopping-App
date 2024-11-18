package com.yijiago.ecstore.pay.channel;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.text.TextUtils;

import com.alibaba.fastjson.JSONObject;
import com.icbc.paysdk.ICBCAPI;
import com.icbc.paysdk.constants.Constants;
import com.icbc.paysdk.model.UnionPayReq;
import com.yijiago.ecstore.pay.PaymentHelper;
import com.yijiago.ecstore.pay.bean.ICBCVO;
import com.yijiago.ecstore.utils.JsonHelper;

/**
 * 工行支付 - 江西分行
 */
public class ICBCPay implements IPay {

    @SuppressLint("CheckResult")
    @Override
    public void doPay(Activity activity, String signResult) {

        JSONObject jsonObject = JSONObject.parseObject(signResult);
    JSONObject dataJSON = jsonObject.getJSONObject("data");
    String paymentMessageJSON = dataJSON.getString("paymentMessage");

        PaymentHelper.getInstance().setPaymentFinish(false);
        final ICBCVO icbcvo = JsonHelper.parseJson2Obj(paymentMessageJSON, ICBCVO.class);
        // 分行独立SDK，不太规范
        final String appdomain = icbcvo.getAppdomain();
        if (!TextUtils.isEmpty(appdomain)) {
            if (appdomain.endsWith("/api")) {
                Constants.URL_APIP = icbcvo.getAppdomain();
            } else {
                Constants.URL_APIP = icbcvo.getAppdomain() + "/api";
            }
        }
        Constants.URL_EPAY = icbcvo.getH5domain();

        UnionPayReq unionPayReq = new UnionPayReq();

        unionPayReq.setAppId(icbcvo.getApp_id());
        unionPayReq.setMsgId(icbcvo.getMsg_id());
        unionPayReq.setFormat(icbcvo.getFormat());
        unionPayReq.setCharset(icbcvo.getCharset());
        unionPayReq.setSignType(icbcvo.getSign_type());
        unionPayReq.setSign(icbcvo.getSign());
        unionPayReq.setTimestamp(icbcvo.getTimestamp());
        unionPayReq.setBizContent(icbcvo.getBiz_content());

        ICBCAPI.getInstance().sendReq(activity, unionPayReq);
    }

}
