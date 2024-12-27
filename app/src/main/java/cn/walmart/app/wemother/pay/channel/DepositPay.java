package cn.walmart.app.wemother.pay.channel;

import android.app.Activity;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.wemmodel.Result;
import cn.walmart.app.wemmodel.event.PayEvent;

public class DepositPay implements IPay {
    @Override
    public void doPay(Activity activity, String signResult) {
        boolean isJson = JSONObject.isValid(signResult);
        int errorcode = 0;
        if(isJson) {
            final Result result = JSON.parseObject(signResult, Result.class);

            errorcode = result.getErrorcode();
            final String msg = result.getMsg();
        }else {
            errorcode = 0;
        }

        //Timber.e("%d - %s", result.getErrorcode(), result.getMsg());

        if (errorcode == 0) {
            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS));
        } else {
            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_FAIL));
        }
    }
}
