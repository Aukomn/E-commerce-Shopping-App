package cn.walmart.app.wemother.pay.channel;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.util.Log;

import com.alibaba.fastjson.JSONObject;
import com.alipay.sdk.app.PayTask;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.wemmodel.event.PayEvent;
import cn.walmart.app.wemutil.StringUtil;
import io.reactivex.Observable;
import io.reactivex.schedulers.Schedulers;

public class AliPay implements IPay {

    @SuppressLint("CheckResult")
    @Override
    public void doPay(Activity activity, String signResult) {
        JSONObject jsonObject = JSONObject.parseObject(signResult);
        JSONObject dataJSON = jsonObject.getJSONObject("data");
        JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
        String respReserved = paymentMessageJSON.getString("respReserved");
        JSONObject jsonObject2 = JSONObject.parseObject(respReserved);
        // 获取orderStr的值
        String orderStr = jsonObject2.getString("orderStr");
        Observable.just(orderStr)
                .observeOn(Schedulers.io())
                .subscribe(result -> {
                    final PayTask task = new PayTask(activity);
                    final String rawResult = task.pay(orderStr, true);

                    final AliPayResult aliPayResult = new AliPayResult(rawResult);

                    String status = aliPayResult.getResultStatus();
                    if (!StringUtil.isEmpty(status)) {
                        switch (status) {
                            case "9000":
                                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS));
                                break;
                            case "6001":
                                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_CANCEL));
                                break;
                            case "4000":
                                //支付宝指纹解锁的时候返回4000
                                break;
                            default:
                                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_FAIL));
                                break;
                        }
                    }
                });
    }

    private class AliPayResult {

        private String resultStatus;
        private String result;
        private String memo;

        public AliPayResult(String rawResult) {
            Log.v("dsaaaaa","rawResult=="+rawResult);
            if (rawResult == null) {
                return;
            }

            String[] resultParams = rawResult.split(";");
            for (String resultParam : resultParams) {
                if (resultParam.startsWith("resultStatus")) {
                    resultStatus = gatValue(resultParam, "resultStatus");
                }
                if (resultParam.startsWith("result")) {
                    result = gatValue(resultParam, "result");
                }
                if (resultParam.startsWith("memo")) {
                    memo = gatValue(resultParam, "memo");
                }
            }
        }

        private String gatValue(String content, String key) {
            String prefix = key + "={";
            return content.substring(content.indexOf(prefix) + prefix.length(),
                    content.lastIndexOf("}"));
        }


        public String getResultStatus() {
            return resultStatus;
        }

        public String getMemo() {
            return memo;
        }

        public String getResult() {
            return result;
        }
    }

}
