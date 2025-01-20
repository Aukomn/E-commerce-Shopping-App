package cn.walmart.app.base.receiver;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import java.util.LinkedList;

import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import timber.log.Timber;

/**
 * 全局生命周期监听
 */
public class ApplicationLifecycleListener implements Application.ActivityLifecycleCallbacks {

    /**
     * 后台切换广播
     */
    public static final String ACTION_BACKGROUND_CHANGED = "app.intent.action.BACKGROUND_CHANGED";

    /**
     * 前台切换广播
     */
    public static final String ACTION_FOREGROUND_CHANGED = "app.intent.action.FOREGROUND_CHANGED";

    /**
     * 可见 Activity 数量，用于识别前后台切换
     */
    private int activeCount = 0;

    /**
     * 应用是否处于后台
     */
    private boolean isBackground = true;

    private Activity preActivity;

    private Activity currActivity;

    private final LinkedList<Activity> activityStack = new LinkedList<>();


    private long startTime;
    private long totalTime;

    public static String from=BuriedPointConstant.desktop;


    /**
     * @return 应用前后台状态
     */
    public boolean isBackground() {
        return isBackground;
    }

    /**
     * @return 当前任务栈栈顶下的 Activity 索引
     */
    @Nullable
    public Activity getPreActivity() {
        return preActivity;
    }// 有问题，待调整

    /**
     * @return 当前任务栈栈顶 Activity 索引
     */
    @Nullable
    public Activity getTopActivity() {
        return currActivity;
    }

    /**
     * @return Activity 任务栈
     */
    public LinkedList<Activity> getActivityStack() {
        return new LinkedList<>(activityStack);
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        Timber.i("onActivityCreated：%s", activity.getClass().getSimpleName());
        activityStack.add(activity);

        if (activeCount == 0) {
            ParamExt paramExt=new ParamExt();
            paramExt.setLaunch_type(from);
            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.app_launch, BuriedPointConstant.app_launch, paramExt, null);
        }

        Log.i("aa----","create");


    }

    @Override
    public void onActivityStarted(Activity activity) {
        Timber.i("onActivityStarted：%s", activity.getClass().getSimpleName());

        activeCount++;

        if (activeCount == 1) {
            startTime=System.currentTimeMillis();
        }
    }

    @Override
    public void onActivityResumed(Activity activity) {
        Timber.i("onActivityResumed：%s", activity.getClass().getSimpleName());
        if (isBackground) {
            isBackground = false;
            foreground(activity);
        }

        currActivity = activityStack.peekLast();

        Timber.d("PreActivity:" + preActivity);
        Timber.d("CurrActivity:" + currActivity);

    }

    @Override
    public void onActivityPaused(Activity activity) {
        Timber.i("onActivityPaused：%s", activity.getClass().getSimpleName());

        preActivity = activity;
        if (activity.isFinishing()) {// 移除正在关闭 Activity, 处理延迟销毁问题
            activityStack.pollLast();
            if (activityStack.size() > 1) {
                preActivity = activityStack.get(activityStack.size() - 2);
            } else {
                preActivity = null;
            }
        }
    }

    @Override
    public void onActivityStopped(Activity activity) {
        Timber.i("onActivityStopped：%s", activity.getClass().getSimpleName());

        activeCount--;
        if (activeCount == 0) {
            isBackground = true;
            background(activity);

            ParamExt paramExt=new ParamExt();
            long time=System.currentTimeMillis()-startTime;
            totalTime+=time;
            paramExt.setStay_time(time);
            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.exit_app, BuriedPointConstant.exit_app, paramExt, null);


            if (activityStack.size() > 1) {// 切换到后台, 重新调整 preActivity 索引
                preActivity = activityStack.get(activityStack.size() - 2);
            } else {
                preActivity = null;
            }



        }


        BuriedPointUtil.getInstance().timeSend();

    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        Timber.i("onActivityDestroyed：%s", activity.getClass().getSimpleName());

        activityStack.remove(activity);
        if (!activityStack.isEmpty()) {
            currActivity = activityStack.getLast();
        }

        if (activity == preActivity) preActivity = null;
        if (activity == currActivity) currActivity = null;

        Timber.d("PreActivity:" + preActivity);
        Timber.d("CurrActivity:" + currActivity);
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        Timber.i("onActivitySaveInstanceState：%s", activity.getClass().getSimpleName());
    }

    /**
     * 切换后台调用
     */
    private void background(Activity activity) {
        Timber.i("The background to switch");
        LocalBroadcastManager.getInstance(activity).sendBroadcast(new Intent(ACTION_BACKGROUND_CHANGED));
    }

    /**
     * 切换前台调用
     */
    private void foreground(Activity activity) {
        Timber.i("The foreground to switch");
        LocalBroadcastManager.getInstance(activity).sendBroadcast(new Intent(ACTION_FOREGROUND_CHANGED));
    }

}
