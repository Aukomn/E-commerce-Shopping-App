package com.yijiago.ecstore.pay.channel;

import android.app.Activity;

import com.alibaba.fastjson.JSONObject;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.pay.PaymentHelper;

import cmbapi.CMBApiFactory;
import cmbapi.CMBRequest;

/**
 * 招商银行
 * {@link com.yijiago.ecstore.pay.activity.CMBApiEntryActivity}
 */
public class CMBPay implements IPay {

    @Override
    public void doPay(Activity activity, String signResult) {
        //signResult = "{\"code\":\"0\",\"data\":{\"paymentAmount\":12.9,\"paymentConfigId\":2107070000013810,\"paymentMessage\":{\"reqData\":{\"dateTime\":\"20210709165953\",\"date\":\"20210709\",\"amount\":\"1290\",\"orderNo\":\"1625821193164151430\",\"payNoticeUrl\":\"http://admin.lsyj.branch.oudianyun.com/opay-web/payApiAction/opayNotify/143\",\"branchNo\":\"0791\",\"merchantNo\":\"000016\"},\"sign\":\"885D9C7976B1A0929D11ED70DE57A72D49CD35C20D498B3FC347148E2D6003FD\",\"signType\":\"SHA-256\",\"version\":\"1.0\"}},\"message\":\"成功\",\"success\":true}";

        PaymentHelper.getInstance().setPaymentFinish(false);

        JSONObject jsonObject = JSONObject.parseObject(signResult);
        JSONObject dataJSON = jsonObject.getJSONObject("data");
        String paymentMessageJSON = dataJSON.getString("paymentMessage");

        String json = paymentMessageJSON.replace("\\/", "/");

        CMBRequest request = new CMBRequest();

        request.requestData = "charset=utf-8&jsonRequestData=" + json;
        request.method = "pay";

        if(Constant.getHost2().startsWith("http://www.yijiago.com/")){
            //生产环境
            request.CMBH5Url = "https://netpay.cmbchina.com/netpayment/BaseHttp.dll?H5PayJsonSDK";
            request.CMBJumpAppUrl = "cmbmobilebank://CMBLS/FunctionJump?action=gofuncid&funcid=200013&serverid=CMBEUserPay&requesttype=post&cmb_app_trans_parms_start=here";
        }else {
            //测试环境
            request.CMBH5Url = "http://121.15.180.66:801/netpayment/BaseHttp.dll?H5PayJsonSDK";
            request.CMBJumpAppUrl = "cmbmobilebank://CMBLS/FunctionJump?action=gofuncid&funcid=200013&serverid=CMBEUserPay" +
                    "&requesttype=post&cmb_app_trans_parms_start=here";
        }

        //测试环境
        //request.mH5Url = "http://121.15.180.66:801/netpayment/BaseHttp.dll?H5PayJsonSDK";
        //request.mCMBJumpUrl = "cmbmobilebank://CMBLS/FunctionJump?action=gofuncid&funcid=200013&serverid=CMBEUserPay" +
                //"&requesttype=post&cmb_app_trans_parms_start=here";

        //生产环境
        //request.mH5Url = "https://netpay.cmbchina.com/netpayment/BaseHttp.dll?H5PayJsonSDK";
        //request.mCMBJumpUrl = "cmbmobilebank://CMBLS/FunctionJump?action=gofuncid&funcid=200013&serverid=CMBEUserPay&requesttype=post&cmb_app_trans_parms_start=here";

        CMBApiFactory.createCMBAPI(activity, Constant.sdk.bank.CMB_APP_ID).sendReq(request);
    }

}
