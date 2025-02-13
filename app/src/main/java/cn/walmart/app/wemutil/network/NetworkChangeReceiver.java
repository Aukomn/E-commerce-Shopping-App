package cn.walmart.app.wemutil.network;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import org.greenrobot.eventbus.EventBus;

public class NetworkChangeReceiver extends BroadcastReceiver {
    private boolean mIsContented = true;
    @Override
    public void onReceive(Context context, Intent intent) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        boolean isConnected = activeNetwork != null && activeNetwork.isConnectedOrConnecting();

        // 在这里处理网络状态变化的逻辑，比如更新UI、保存状态等
        if (isConnected) {
            // 网络已连接
            EventBus.getDefault().post(new NetworkEvent(mIsContented,isConnected));
        } else {
            // 网络已断开
        }
        mIsContented = isConnected;
    }
}
