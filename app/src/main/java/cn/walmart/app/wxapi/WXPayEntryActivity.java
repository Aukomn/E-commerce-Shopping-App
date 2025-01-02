package cn.walmart.app.wxapi;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Build;
import android.os.Bundle;

import com.tencent.mm.opensdk.modelbase.BaseReq;
import com.tencent.mm.opensdk.modelbase.BaseResp;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.wemmodel.event.PayEvent;
import cn.walmart.app.wemutil.constant.Constant;

public class WXPayEntryActivity extends Activity implements IWXAPIEventHandler{

	private static final String TAG = "cn.walmart.app.wxapi.WXPayEntryActivity";

    private IWXAPI api;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
		if (android.os.Build.VERSION.SDK_INT != Build.VERSION_CODES.O) {
			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
		}

    	api = WXAPIFactory.createWXAPI(this, Constant.sdk.tencent.WE_CHAT_APP_ID);
        api.handleIntent(getIntent(), this);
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
	public void onResp(final BaseResp resp) {

    	int code = resp.errCode;
    	int type = PayEvent.TYPE_PAY_FAIL;
    	switch (code){
			case BaseResp.ErrCode.ERR_OK : {
				type = PayEvent.TYPE_PAY_SUCCESS;
			}
			break;
			case BaseResp.ErrCode.ERR_USER_CANCEL : {
				type = PayEvent.TYPE_PAY_CANCEL;
			}
			break;
		}

		EventBus.getDefault().post(new PayEvent(this, type));

		finish();
	}
}