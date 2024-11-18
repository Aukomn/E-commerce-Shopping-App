package com.yijiago.ecstore.pay.channel;

import android.app.Activity;

import com.alibaba.fastjson.JSONObject;
import com.ccb.ccbnetpay.message.CcbPayResultListener;
import com.ccb.ccbnetpay.platform.CcbPayPlatform;
import com.ccb.ccbnetpay.platform.Platform;
import com.yijiago.ecstore.event.PayEvent;
import com.yijiago.ecstore.pay.PaymentHelper;
import com.yijiago.ecstore.platform.membercode.mode.PaymentChannelVO;

import org.greenrobot.eventbus.EventBus;

import java.util.Map;

/**
 * 建行支付
 */
public class CCBPay implements IPay {
    @Override
    public void doPay(Activity activity, String signResult) {
        PaymentHelper.getInstance().setPaymentFinish(false);
        JSONObject jsonObject = JSONObject.parseObject(signResult);
        JSONObject dataJSON = jsonObject.getJSONObject("data");
        String paymentMessageJSON = dataJSON.getString("paymentMessage");
        Platform ccbPayPlatform = new CcbPayPlatform.Builder()
                .setActivity(activity)
                // 支付回调
                .setListener(new CcbPayResultListener() {
                    @Override
                    public void onSuccess(Map<String, String> map) {
                        PaymentHelper.getInstance().setPaymentFinish(true);

                        final String success = map.get("SUCCESS");
                        if ("Y".equalsIgnoreCase(success)) {
                            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS, PaymentChannelVO.TYPE_CCB_PAY));
                        } else {
                            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_FAIL, PaymentChannelVO.TYPE_CCB_PAY));
                        }
                    }

                    @Override
                    public void onFailed(String s) {
                        PaymentHelper.getInstance().setPaymentFinish(true);

                        if (s.equals("取消支付")) {
                            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_CANCEL, PaymentChannelVO.TYPE_CCB_PAY));
                        } else {
                            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_FAIL, PaymentChannelVO.TYPE_CCB_PAY));
                        }
                    }
                })
                // 商户串 格式见 （3.1）
                .setParams(paymentMessageJSON)
                // 支付模式  建行H5 支付
                .setPayStyle(Platform.PayStyle.APP_OR_H5_PAY)
                .build();
        ccbPayPlatform.pay();
    }
}
