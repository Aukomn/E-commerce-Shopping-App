package com.yijiago.ecstore.pay.channel;

import android.app.Activity;
import android.util.Log;

import com.alibaba.fastjson.JSONObject;
import com.tencent.mm.opensdk.modelpay.PayReq;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.pay.bean.WXPayResult;
import com.yijiago.ecstore.utils.JsonHelper;

/**
 * 微信支付
 * {@link com.yijiago.ecstore.wxapi.WXPayEntryActivity}
 */
public class WXPay implements IPay {

    @Override
    public void doPay(Activity activity, String signResult) {

        JSONObject jsonObject = JSONObject.parseObject(signResult);
        JSONObject dataJSON = jsonObject.getJSONObject("data");
        JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
        JSONObject respReservedJSON = paymentMessageJSON.getJSONObject("respReserved");
        final WXPayResult wxPayResult = JsonHelper.parseJson2Obj(respReservedJSON.toString(), WXPayResult.class);
        IWXAPI api = WXAPIFactory.createWXAPI(activity, Constant.sdk.tencent.WE_CHAT_APP_ID);
        PayReq req = new PayReq();
        req.appId = wxPayResult.getAppid();
        req.nonceStr = wxPayResult.getNoncestr();
        req.partnerId = wxPayResult.getPartnerid();
        req.packageValue = wxPayResult.getPackageVal();
        req.prepayId = wxPayResult.getPrepayid();
        req.timeStamp = wxPayResult.getTimestamp();
        req.sign = wxPayResult.getSign();

        api.sendReq(req);
    }

}
