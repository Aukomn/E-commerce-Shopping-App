package com.yijiago.ecstore.utils;

//import com.tencent.bugly.crashreport.CrashReport;

import android.text.format.Time;

import io.reactivex.disposables.Disposable;

public class TimerHelper {

    private static TimerHelper sInstance;
    private static volatile long sTimestamp = System.currentTimeMillis();

    private Disposable subscribe;

    public static TimerHelper getInstance() {
        if (sInstance == null) {
            synchronized (TimerHelper.class) {
                if (sInstance == null) {
                    sInstance = new TimerHelper();
                }
            }
        }

        return sInstance;
    }

    private TimerHelper() {
    }

    /**
     * 更新同步服务器时间到本地
     */
    /*private void updateLocalTime() {
        if (subscribe != null) {
            subscribe.dispose();
        }

        subscribe = RetrofitClient.getInstance()
                .getApiService()
                .getServerTime()
                .map(new ResultTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .flatMap(new Function<ServerTimeVO, ObservableSource<Long>>() {
                    @Override
                    public ObservableSource<Long> apply(ServerTimeVO serverTimeVO) throws Exception {
                        final long stime = serverTimeVO.getStime();

                        Timber.i("服务器时间：%s", DateUtil.formatTime(stime, DateUtil.DateFormatYMdHms));

                        sTimestamp = stime * 1000;

                        return Observable.interval(1000, TimeUnit.MILLISECONDS)
                                .subscribeOn(Schedulers.io());
                    }
                })
                .subscribe(aLong -> {
                    sTimestamp += 1000;

                    Timber.d("timestamp: %d", sTimestamp);
                }, throwable -> {
                    Timber.e(throwable, "同步时间计时器中断");

                    CrashReport.postCatchedException(throwable);
                }, () -> {

                    Timber.i("同步时间计时器停止");
                });
    }*/

    public void startTimer() {
        //updateLocalTime();
    }

    public void stopTimer() {
        if (subscribe != null) {
            subscribe.dispose();
        }
    }

    public long getCurrentTimestamp() {
        return sTimestamp;
    }

    /**
     * 判断当前系统时间是否在指定时间的范围内
     * <p>
     * beginHour 开始小时,例如22
     * beginMin  开始小时的分钟数,例如30
     * endHour   结束小时,例如 8
     * endMin    结束小时的分钟数,例如0
     * true表示在范围内, 否则false
     */
    public boolean isCurrentInTimeScope(long currentTimeMillis,int beginHour, int beginMin, int endHour, int endMin) {
        boolean result = false;
        final long aDayInMillis = 1000 * 60 * 60 * 24;
        Time now = new Time();
        now.set(currentTimeMillis);
        Time startTime = new Time();
        startTime.set(currentTimeMillis);
        startTime.hour = beginHour;
        startTime.minute = beginMin;
        Time endTime = new Time();
        endTime.set(currentTimeMillis);
        endTime.hour = endHour;
        endTime.minute = endMin;
        // 跨天的特殊情况(比如22:00-8:00)
        if (!startTime.before(endTime)) {
            startTime.set(startTime.toMillis(true) - aDayInMillis);
            result = !now.before(startTime) && !now.after(endTime); // startTime <= now <= endTime
            Time startTimeInThisDay = new Time();
            startTimeInThisDay.set(startTime.toMillis(true) + aDayInMillis);
            if (!now.before(startTimeInThisDay)) {
                result = true;
            }
        } else {
            //普通情况(比如 8:00 - 14:00)
            result = !now.before(startTime) && !now.after(endTime); // startTime <= now <= endTime
        }
        return result;
    }

    /**
     * 当不在营业时间段时，判断下一个营业时间是几点
     * <p>
     * beginHour 开始小时,例如22
     * beginMin  开始小时的分钟数,例如30
     * endHour   结束小时,例如 8
     * endMin    结束小时的分钟数,例如0
     * true表示在范围内, 否则false
     */
    public boolean isNextBusinessTime(long currentTimeMillis,int beginHour, int beginMin) {
        boolean result = false;
        Time now = new Time();
        now.set(currentTimeMillis);
        Time startTime = new Time();
        startTime.set(currentTimeMillis);
        startTime.hour = beginHour;
        startTime.minute = beginMin;
        //普通情况(比如 8:00 - 14:00)
        result = now.before(startTime); //当前时间在开始时间前
        return result;
    }

}
