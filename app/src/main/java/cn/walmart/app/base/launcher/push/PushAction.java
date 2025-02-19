package cn.walmart.app.base.launcher.push;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.gson.Gson;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.MainActivity;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemmodel.event.TabBarEvent;
import cn.walmart.app.wemorder.allorder.fragment.PlatformOrderDetailFragment;
import cn.walmart.app.wemorder.order.aftersales.fragment.AfterSaleDetailsFragment;
import cn.walmart.app.wemother.MyCouponFragment;
import cn.walmart.app.wemother.messagecenter.model.entity.MsgItem;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import me.yokeyword.fragmentation.SupportFragment;

/**
 * @author j0d0pdy
 */
@SuppressLint("LogNotTimber")
public final class PushAction {
    public static final String PUSH_DATA_KEY = "payload";
    public static final String PUSH_ONLINE_TASK_ID_KEY = "walmart_taskId";
    public static final String PUSH_ONLINE_MSG_ID_KEY = "walmart_messageId";

    private static final Gson GSON = new Gson();

    private static final String CHANNEL_ID = "walmart_channel_id";
    private static final String CHANNEL_NAME = "walmart notifications";
    private static final int NOTIFICATION_ID = 888;

    public static void onReceiveMsg(String payload, SupportFragment fragment) {
        Log.d("PUSH MSG", "payload = " + payload);
        if (TextUtils.isEmpty(payload)) {
            return;
        }

        MsgItem msgItem;
        try {
            msgItem = GSON.fromJson(payload, MsgItem.class);

        } catch (Exception e) {
            Log.e("PUSH MSG", "parse payload exception:" + e.getMessage());
            return;
        }

        action(fragment, msgItem);
    }

    public static void onReceiveOnlineMsg(Context context, String payload, String taskId, String messageId) {
        Log.d("PUSH MSG", "payload = " + payload);
        if (TextUtils.isEmpty(payload)) {
            return;
        }

        MsgItem msgItem;
        try {
            msgItem = GSON.fromJson(payload, MsgItem.class);

        } catch (Exception e) {
            Log.e("PUSH MSG", "parse payload exception:" + e.getMessage());
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra(PUSH_DATA_KEY, payload);
        intent.putExtra(PUSH_ONLINE_TASK_ID_KEY, taskId);
        intent.putExtra(PUSH_ONLINE_MSG_ID_KEY, messageId);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(App.getInstance(), CHANNEL_ID)
                .setSmallIcon(R.drawable.push_small)
                .setContentTitle(msgItem.msgTitle)
                .setContentText(msgItem.msgContent)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(context);
        notificationManagerCompat.notify(NOTIFICATION_ID, builder.build());

        PushReport.pushGtShow(context, taskId, messageId);
    }

    private static void action(SupportFragment fragment, MsgItem msgItem) {
        switch (msgItem.pageType) {
            // 去个人中心
            case 1:
            case 2:
            case 3:
            case 4:
            case 8:
                fragment.popTo(MainFragment.class, false);
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_MINE));
                break;

            // 去订单详情
            case 7:
            case 9:
            case 10:
            case 11:
            case 12:
                if (TextUtils.isEmpty(msgItem.appUrl)) {
                    ToastUtil.alertCenter(App.getInstance(), "订单信息错误");
                    return;
                }

                String[] orderData = msgItem.appUrl.split("=");
                if (orderData.length != 2) {
                    ToastUtil.alertCenter(App.getInstance(), "订单信息错误");
                    return;
                }

                String orderId = orderData[1];
                if (TextUtils.isEmpty(orderId)) {
                    ToastUtil.alertCenter(App.getInstance(), "订单信息错误");
                    return;
                }

                fragment.start(PlatformOrderDetailFragment.newInstance(orderId, false));
                break;
            // 去售后详情
            case 13:
            case 14:
                if (TextUtils.isEmpty(msgItem.appUrl)) {
                    ToastUtil.alertCenter(App.getInstance(), "订单信息错误");
                    return;
                }

                String[] orderData2 = msgItem.appUrl.split("=");

                String orderId2 = orderData2[1];
                if (TextUtils.isEmpty(orderId2)) {
                    ToastUtil.alertCenter(App.getInstance(), "订单信息错误");
                    return;
                }
                fragment.start(AfterSaleDetailsFragment.newInstance(orderId2, BuriedPointConstantPath.orderMessage, "订单信息"));

                break;

            case 15:
            case 16:
            case 17:
                // 去首页
                fragment.popTo(MainFragment.class, false);
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_HOME));
                break;

            case 20:
                fragment.start(new MyCouponFragment());
                break;
        }
    }
}
