package com.yijiago.ecstore.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.event.AppEvent;

import org.greenrobot.eventbus.EventBus;

import timber.log.Timber;

/**
 * 前台切换广播监听
 * {@link ApplicationLifecycleListener.ACTION_FOREGROUND_CHANGED}
 */
public class ForegroundChangedReceiver extends BroadcastReceiver {

    /**
     * @param context - 使用本地广播是 Context == Application
     *                - 注册广播时 Context == register所用Context
     *                - 静态注册 Context == ReceiverRestrictedContext（备注：android:process=":remote" 可实现跨进程弹窗）
     * @param intent
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        Timber.i("ReceiverAction: " + intent.getAction());

        // TODO 待整理
        EventBus.getDefault().post(new AppEvent(App.getInstance(), AppEvent.TYPE_ENTER_FOREGROUND));

        //TimeUtils.getInstance().updateTime();

        //TimerHelper.getInstance().startTimer();

        //JPushInterface.clearAllNotifications(App.getInstance().getApplicationContext());
    }

}
