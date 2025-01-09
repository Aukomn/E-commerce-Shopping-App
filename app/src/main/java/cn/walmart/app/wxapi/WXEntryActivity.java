/*
 * 官网地站:http://www.mob.com
 * 技术支持QQ: 4006852216
 * 官方微信:ShareSDK   （如果发布新版本的话，我们将会第一时间通过微信将版本更新内容推送给您。如果使用过程中有任何问题，也可以通过微信与我们取得联系，我们将会在24小时内给予回复）
 *
 * Copyright (c) 2013年 mob.com. All rights reserved.
 */

package cn.walmart.app.wxapi;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.tencent.mm.opensdk.constants.ConstantsAPI;
import com.tencent.mm.opensdk.modelbase.BaseReq;
import com.tencent.mm.opensdk.modelbase.BaseResp;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.SendAuth;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.wemmodel.event.AuthEvent;
import cn.walmart.app.wemmodel.event.PayEvent;
import cn.walmart.app.wemutil.constant.Constant;


/**
 * 微信客户端回调activity示例
 */
public class WXEntryActivity extends Activity implements IWXAPIEventHandler {

    private IWXAPI api;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        api = WXAPIFactory.createWXAPI(this, Constant.sdk.tencent.WE_CHAT_APP_ID);
        api.handleIntent(getIntent(), this);
        //微信分享后，需要finish掉回调界面（没走下面的onResp）
        //原本 extends 的第三方分享WechatHandlerActivity类，在他的onCreate有finish()
        finish();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        api.handleIntent(intent, this);
    }

    @Override
    public void onReq(BaseReq baseReq) {

    }

    @Override
    public void onResp(BaseResp resp) {
        int code = resp.errCode;
        if (resp.getType() == ConstantsAPI.COMMAND_LAUNCH_WX_MINIPROGRAM) {
            WXLaunchMiniProgram.Resp launchMiniProResp = (WXLaunchMiniProgram.Resp) resp;
            String extraData =launchMiniProResp.extMsg; //对应小程序组件 <button open-type="launchApp"> 中的 app-parameter 属性
            Log.v("acc","extraData=="+extraData);
            if("充值成功".equals(extraData)) {
                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS));
            }
            if(extraData != null && extraData.contains("支付成功")) {
                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS));
            }
            if(extraData != null && extraData.contains("\"payStatus\": 2")) {
                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS));
            }
            if(extraData != null && extraData.contains("requestPayment:ok")) {
                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS));
            }
            if(extraData != null && extraData.contains("\"state\":\"F\"")) {
                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_CANCEL));
            }
        }
        String result = "";
        switch (code) {
            case BaseResp.ErrCode.ERR_OK: {
                SendAuth.Resp resp1 = (SendAuth.Resp) resp;
                result = resp1.code;
            }
            break;
        }

        EventBus.getDefault().post(new AuthEvent(this, AuthEvent.TYPE_WEIXIN, result));
        finish();
    }
}
