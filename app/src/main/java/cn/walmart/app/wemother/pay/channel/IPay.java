package cn.walmart.app.wemother.pay.channel;

import android.app.Activity;

public interface IPay {

    /**
     * 请求支付
     *
     * @param activity
     * @param signResult 服务端请求支付反馈签名结果，不同支付方式数据结构不同，有对应支付方式自行解析处理
     */
    void doPay(Activity activity, String signResult);

}
