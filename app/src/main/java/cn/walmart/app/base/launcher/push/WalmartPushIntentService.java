package cn.walmart.app.base.launcher.push;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;

import com.igexin.sdk.GTIntentService;
import com.igexin.sdk.PushManager;
import com.igexin.sdk.message.GTCmdMessage;
import com.igexin.sdk.message.GTNotificationMessage;
import com.igexin.sdk.message.GTTransmitMessage;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.wemmodel.event.PushOnlineEvent;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.PreferenceUtil;
import cn.walmart.app.wemutil.SharedPreferencesUtils;
import cn.walmart.app.wemutil.constant.Constant;

/**
 * @author j0d0pdy
 */
@SuppressLint("LogNotTimber")
public class WalmartPushIntentService extends GTIntentService {
    @Override
    public void onReceiveServicePid(Context context, int pid) {
    }

    /**
     * 此方法用于接收和处理透传消息。透传消息个推只传递数据，不做任何处理，客户端接收到透传消息后处理，如通知栏展示、弹框等。
     * 如果开发者在客户端将透传消息创建了通知栏展示，建议将展示和点击回执上报给个推。
     */
    @Override
    public void onReceiveMessageData(Context context, GTTransmitMessage gtTransmitMessage) {
        byte[] payload = gtTransmitMessage.getPayload();
        String data = new String(payload);
        //透传消息文本内容
        Log.d(TAG, "PUSH MSG ====> receiver payload = " + data);

        // 用于回执上报的必要参数。详情见下方文档“6.2 上报透传消息的展示和点击数据”
        String taskId = gtTransmitMessage.getTaskId();
        String messageId = gtTransmitMessage.getMessageId();

        EventBus.getDefault().post(new PushOnlineEvent(data, taskId, messageId));

        int badgeNum = CacheUtil.loadPrefsInt(context, Constant.prefs.KEY_APP_BADGENUM, 0);
        badgeNum += 1;
        CacheUtil.savePrefs(context, Constant.prefs.KEY_APP_BADGENUM, badgeNum);
        PushManager.getInstance().setBadgeNum(context, badgeNum);
    }

    // 通知到达，只有个推通道下发的通知会回调此方法
    @Override
    public void onNotificationMessageArrived(Context context, GTNotificationMessage msg) {
        Log.d(TAG, "PUSH MSG ====> onNotificationMessageArrived -> " + "msg = " + msg.getContent());
    }

    // 接收 cid
    @Override
    public void onReceiveClientId(Context context, String clientId) {
        Log.i(TAG, "PUSH MSG ====> onReceiveClientId -> " + "clientId = " + clientId);
    }

    // cid 离线上线通知
    @Override
    public void onReceiveOnlineState(Context context, boolean online) {

    }

    // 各种事件处理回执
    @Override
    public void onReceiveCommandResult(Context context, GTCmdMessage cmdMessage) {
        Log.d(TAG, "PUSH MSG ====> onReceiveCommandResult -> " + "cmdMessage = " + cmdMessage.toString());
    }

    // 通知点击，只有个推通道下发的通知会回调此方法
    @Override
    public void onNotificationMessageClicked(Context context, GTNotificationMessage msg) {
        Log.d(TAG, "PUSH MSG ====> onNotificationMessageClicked -> " + "msg = " + msg.getContent());
    }
}
