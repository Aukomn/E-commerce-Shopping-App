package cn.walmart.app.wemutil.buriedpoint;


import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.util.Log;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cn.walmart.app.base.App;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.buriedpoint.BuriedPoint;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * 处理埋点相关的逻辑的单例
 */
public class BuriedPointUtil {

    private static volatile BuriedPointUtil instance;

    private BuriedPointUtil() {
    }

    public static BuriedPointUtil getInstance() {
        if (instance == null) {
            synchronized (BuriedPointUtil.class) {
                if (instance == null) {
                    instance = new BuriedPointUtil();
                }
            }
        }
        return instance;
    }


    private AlarmManager alarmManager;
    private PendingIntent pendingIntent;
    private File logFile;

    private List<BuriedPoint> pointList;

    private final long time = 60000;
    private final int count = 20;
    private boolean isSending = false;

    private ExecutorService executor;

    /**
     * 重制1分钟一次的触发
     */

    public void init() {
        alarmManager = (AlarmManager) App.getInstance().getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(App.getInstance(), BuriedPointReceiver.class);
        pendingIntent = PendingIntent.getBroadcast(App.getInstance(), 0, intent,
                PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        logFile = new File(App.getInstance().getFilesDir(), "timer_log.txt");
        pointList = new ArrayList<>();
        executor = Executors.newSingleThreadExecutor();
        readFromFile();
        startTimer();
    }

    public void startTimer() {
        cancel();
        alarmManager.setRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime() + time, time, pendingIntent);
    }

    public void cancel() {
        alarmManager.cancel(pendingIntent);
    }


    public void addPoint(String eventType, String eventName) {
        BuriedPoint buriedPoint = new BuriedPoint();
        buriedPoint.event_type = eventType;
        buriedPoint.event_name = eventName;
        addPoint(buriedPoint);
    }

    public void addPoint(BuriedPoint buriedPoint) {
        pointList.add(buriedPoint);
        saveToFile(buriedPoint);
        if (!isSending && pointList.size() >= count) {
            listSend();
        }
    }

    public void timeSend() {
        sendPoints();
    }

    public void listSend() {
        startTimer();
        sendPoints();
    }


    private synchronized void sendPoints() {
        if (isSending) {
            return;
        }
        isSending = true;
        saveBuriedPointList();
    }


    private void saveToFile(BuriedPoint buriedPoint) {
        executor.submit(() -> {
            try {
                FileWriter writer = new FileWriter(logFile, true); // 设置为追加模式，每次写入新行而不覆盖原有内容
                writer.write(new Gson().toJson(buriedPoint) + "\n");
                writer.close();
            } catch (IOException e) {

            }
        });

    }

    private void readFromFile() {
        executor.submit(() -> {
            try {
                BufferedReader reader = new BufferedReader(new FileReader(logFile));
                String line;
                Gson gson = new Gson();
                BuriedPoint buriedPoint;
                while ((line = reader.readLine()) != null) {
                    Log.i("aa----", "文件:" + line);
                    buriedPoint = gson.fromJson(line, BuriedPoint.class);
                    pointList.add(buriedPoint);
                }
                reader.close();
            } catch (IOException e) {
                Log.e("LogReader", "读取日志文件出错: " + e.getMessage());
            }
        });
    }


    /**
     * 批量新增埋点
     */
    @SuppressLint("CheckResult")
    public void saveBuriedPointList() {
        // 请求前复制一个list，因为list里一直在加东西
        List<BuriedPoint> copiedList = new ArrayList<>(pointList);

        RetrofitClient.getInstance()
                .getBuriedPointApiService()
                .saveBuriedPointList(copiedList)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result2 -> {
                    // 把本次已经请求过的给移除了
                    remove(copiedList.size());
                    refreshFile();
                    isSending = false;
                }, throwable -> {
                    isSending = false;
                });


    }

    private void remove(int removeSize) {
        Iterator<BuriedPoint> iterator = pointList.iterator();
        for (int i = 0; i < removeSize; i++) {
            if (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
    }

    private void refreshFile() {
        executor.submit(() -> {
            try {
                List<BuriedPoint> copiedList = new ArrayList<>(pointList);
                FileWriter writer = new FileWriter(logFile); // 设置为追加模式，每次写入新行而不覆盖原有内容
                for (BuriedPoint buriedPoint : copiedList) {
                    writer.write(new Gson().toJson(buriedPoint) + "\n");
                }
                writer.close();
            } catch (IOException e) {

            }
        });

    }


}
