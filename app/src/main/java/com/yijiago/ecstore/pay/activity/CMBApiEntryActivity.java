package com.yijiago.ecstore.pay.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.event.PayEvent;
import com.yijiago.ecstore.pay.PaymentHelper;

import org.greenrobot.eventbus.EventBus;

import cmbapi.CMBApi;
import cmbapi.CMBApiFactory;
import cmbapi.CMBEventHandler;
import cmbapi.CMBResponse;

//招行一卡通支付回调
public class CMBApiEntryActivity extends Activity implements CMBEventHandler {

    CMBApi mApi;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mApi = CMBApiFactory.createCMBAPI(this, Constant.sdk.bank.CMB_APP_ID);
        mApi.handleIntent(getIntent(), this);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        mApi.handleIntent(intent, this);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        mApi.handleIntent(data, this);
    }

    @Override
    public void onResp(CMBResponse cmbResponse) {
        PaymentHelper.getInstance().setPaymentFinish(true);

        int type = PayEvent.TYPE_PAY_FAIL;
        if (cmbResponse.respCode == 0) {
            type = PayEvent.TYPE_PAY_SUCCESS;
        }
        EventBus.getDefault().post(new PayEvent(this, type));

        finish();
    }
}
