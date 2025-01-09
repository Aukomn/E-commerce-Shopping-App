package cn.walmart.app.wemutil.buriedpoint;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * 埋点的定时器监听
 */
public class BuriedPointReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        BuriedPointUtil.getInstance().timeSend();
    }
}