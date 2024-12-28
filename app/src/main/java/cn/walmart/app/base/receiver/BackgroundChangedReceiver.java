package cn.walmart.app.base.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import timber.log.Timber;

/**
 * 后台切换广播监听
 * {@link ApplicationLifecycleListener.ACTION_BACKGROUND_CHANGED}
 */
public class BackgroundChangedReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        Timber.i("ReceiverAction: " + intent.getAction());

    }

}
