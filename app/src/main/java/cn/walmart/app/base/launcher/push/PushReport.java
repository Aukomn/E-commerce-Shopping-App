package cn.walmart.app.base.launcher.push;

import android.content.Context;

import com.igexin.sdk.PushManager;

/**
 * @author j0d0pdy
 */
public final class PushReport {
    /**
     * 上报个推透传消息的展示回执。如果透传消息本地创建通知栏消息“展示”了，则调用此方法上报。
     */
    public static boolean pushGtShow(Context context, String taskId, String messageId) {
        // 传入60001表示个推渠道消息展示了
        final int gtActionId = 60001;
        return PushManager.getInstance().sendFeedbackMessage(context, taskId, messageId, gtActionId);
    }

    /**
     * 上报个推透传消息的点击回执。如果透传消息本地创建通知栏消息被“点击”了，则调用此方法上报。
     */
    public static boolean pushGtClick(Context context, String taskId, String messageId) {
        // 传入60002表示个推渠道消息点击了
        int gtActionId = 60002;
        return PushManager.getInstance().sendFeedbackMessage(context, taskId, messageId, gtActionId);
    }
}
