package com.yijiago.ecstore.pay;

import android.app.Activity;
import android.util.Log;

import com.yijiago.ecstore.event.PayEvent;
import com.yijiago.ecstore.pay.channel.AliPay;
import com.yijiago.ecstore.pay.channel.CCBPay;
import com.yijiago.ecstore.pay.channel.CMBPay;
import com.yijiago.ecstore.pay.channel.DepositPay;
import com.yijiago.ecstore.pay.channel.ICBCPay;
import com.yijiago.ecstore.pay.channel.IPay;
import com.yijiago.ecstore.pay.channel.WXPay;
import com.yijiago.ecstore.platform.membercode.mode.PaymentChannelVO;

import org.greenrobot.eventbus.EventBus;

import java.util.HashMap;

import timber.log.Timber;

/**
 * 支付完成后使用发送 PayEvent
 */
public class PaymentHelper {
    public static final boolean TYPE_YIN_LIAN = true; //银联支付

    private static PaymentHelper sInstance;

    private boolean isRecharge;
    private boolean isPaymentFinish;// 处理银行支付渠道返回不会回调问题
    private String paymentChannel;
    private HashMap<String, IPay> mPayChannelMap;

    public static PaymentHelper getInstance() {
        if (sInstance == null) {
            synchronized (PaymentHelper.class) {
                if (sInstance == null) {
                    sInstance = new PaymentHelper();
                }
            }
        }

        return sInstance;
    }

    private PaymentHelper() {
        mPayChannelMap = new HashMap<>();

        mPayChannelMap.put(PaymentChannelVO.TYPE_ALI_PAY, new AliPay());
        mPayChannelMap.put(PaymentChannelVO.TYPE_WE_CHAT, new WXPay());
        mPayChannelMap.put(PaymentChannelVO.TYPE_CMB_PAY, new CMBPay());
        mPayChannelMap.put(PaymentChannelVO.TYPE_CCB_PAY, new CCBPay());
        mPayChannelMap.put(PaymentChannelVO.TYPE_ICBC_PAY, new ICBCPay());
        mPayChannelMap.put(PaymentChannelVO.TYPE_DEPOSIT, new DepositPay());
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public boolean isPaymentFinish() {
        return isPaymentFinish;
    }

    public void setPaymentFinish(boolean CCBPaymentFinish) {
        isPaymentFinish = CCBPaymentFinish;
    }

    public boolean isRecharge() {
        return isRecharge;
    }

    public void setIsRecharge(boolean isRecharge) {
        this.isRecharge = isRecharge;
    }

    /**
     * 根据渠道进行支付
     *
     * @param paymentChannel 支付渠道
     * @param result         服务端返回支付信息
     * @param activity
     * @param isRecharge     是否充值（充值与结算）
     */
    public void paymentByChannel(String paymentChannel, String result, Activity activity, boolean isRecharge) {
        this.isRecharge = isRecharge;
        this.paymentChannel = paymentChannel;

        Timber.i("去支付：%s - %s", paymentChannel, result);
        Log.v("daasaaa","3==");
        final IPay iPay = mPayChannelMap.get(paymentChannel);
        Log.v("daasaaa","3=="+iPay);
        if (iPay != null) {

            iPay.doPay(activity, result);
        } else {

            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_FAIL));

            Timber.e("未匹配到可用的支付渠道");
        }
    }

}
