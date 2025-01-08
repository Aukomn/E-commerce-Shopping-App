package cn.walmart.app.wemutil.buriedpoint;


import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.text.TextUtils;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cn.walmart.app.base.App;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.buriedpoint.BuriedPoint;
import cn.walmart.app.wemmodel.buriedpoint.Path;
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


    private final char[] DIGITS = "0123456789".toCharArray();
    private final char[] UPPERCASE_LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    private final char[] LOWERCASE_LETTERS = "abcdefghijklmnopqrstuvwxyz".toCharArray();



    /**
     * 上报埋点
     * @param eventType 事件类型
     * @param eventName 事件名称
     */
    public void addPoint(String eventType, String eventName, Path path) {
        addPoint(eventType, eventName, "",path);
    }

    /**
     * 上报埋点
     * @param eventType 事件类型
     * @param eventName 事件名称
     * @param paramExt 扩展字段，必须是json格式
     */
    public void addPoint(String eventType, String eventName, String paramExt, Path path) {
        BuriedPoint buriedPoint = new BuriedPoint();
        buriedPoint.eventType = eventType;
        buriedPoint.eventName = eventName;
        if (!TextUtils.isEmpty(paramExt) && isJson(paramExt)) {
            buriedPoint.paramExt = paramExt;
        }
        addPoint(buriedPoint,path);
    }

    /**
     *  上报埋点
     * @param buriedPoint 事件对象
     */
    private void addPoint(BuriedPoint buriedPoint,Path path) {
        pointList.add(buriedPoint);
        saveToFile(buriedPoint);
        if (!isSending && pointList.size() >= count) {
            listSend();
        }
    }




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
                    buriedPoint = gson.fromJson(line, BuriedPoint.class);
                    pointList.add(buriedPoint);
                }
                reader.close();
            } catch (IOException e) {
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
        for (BuriedPoint buriedPoint : copiedList) {
            buriedPoint.reportTime = getCurrentTime();
//            buriedPoint.chanCustomId="";
//            buriedPoint.chanCustomIdReal="";
        }

        if (copiedList.isEmpty()) {
            isSending = false;
            return;
        }

        Map<String, Object> options = new HashMap<>();
        options.put("param", copiedList);
        options.put("appName", "WMApp");

        RetrofitClient.getInstance()
                .getBuriedPointApiService()
                .saveBuriedPointList(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result2 -> {

                    if (result2.getCode() == 0) {
                        // 把本次已经请求过的给移除了
                        remove(copiedList.size());
                        refreshFile();
                    }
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

    public String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date currentDate = new Date();
        return sdf.format(currentDate);
    }

    public String generate16BitRandomNumber() {
        long timestamp = System.currentTimeMillis();
        SecureRandom random = new SecureRandom();
        random.setSeed(timestamp);

        StringBuilder sb = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            int randomValue = random.nextInt(62);  // 总共有10个数字 + 26个大写字母 + 26个小写字母 = 62种可能
            if (randomValue < 10) {
                sb.append(DIGITS[randomValue]);
            } else if (randomValue < 36) {
                sb.append(UPPERCASE_LETTERS[randomValue - 10]);
            } else {
                sb.append(LOWERCASE_LETTERS[randomValue - 36]);
            }
        }
        return sb.toString();
    }


    public boolean isJson(String jsonString) {
        Gson gson = new Gson();
        try {
            JsonElement jsonElement = gson.fromJson(jsonString, JsonElement.class);
            return jsonElement != null;
        } catch (JsonSyntaxException e) {
            return false;
        }
    }


}
