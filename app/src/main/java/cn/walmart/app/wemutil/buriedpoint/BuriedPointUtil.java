package cn.walmart.app.wemutil.buriedpoint;


import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cn.walmart.app.base.App;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.buriedpoint.BuriedPoint;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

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

    private final HashMap<String, HashSet<String>> history = new HashMap<>();

    private long pageViewTime = 0;//浏览页面开始时间毫秒数
    /**
     * 上报埋点
     *
     * @param eventType 事件类型
     * @param eventName 事件名称
     * @param path      页面信息
     */
    public void addPoint(String eventType, String eventName, Path path) {
        addPoint(eventType, eventName, "", path);
    }

    /**
     * 上报埋点
     *
     * @param eventType 事件类型
     * @param eventName 事件名称
     * @param paramExt  扩展字段，必须是json格式
     * @param path      页面信息
     */
    public void addPoint(String eventType, String eventName, String paramExt, Path path) {
        BuriedPoint buriedPoint = new BuriedPoint();
        buriedPoint.eventType = eventType;
        buriedPoint.eventName = eventName;
        if (!TextUtils.isEmpty(paramExt) && isJson(paramExt)) {
            buriedPoint.paramExt = paramExt;
        }
        addPoint(buriedPoint, path);
    }

    /**
     * 上报埋点
     *
     * @param buriedPoint 事件对象
     * @param path        页面信息
     */
    private void addPoint(BuriedPoint buriedPoint, Path path) {
        buriedPoint.setPath(path);
        addPoint(buriedPoint);
    }

    /**
     * 上报页面浏览埋点
     */
    public void addPageViewPoint(boolean isFirst, Path path,String paramExt) {
        BuriedPoint buriedPoint = new BuriedPoint();
        buriedPoint.eventType = BuriedPointConstant.browse_wxapp_page;
        buriedPoint.eventName = BuriedPointConstant.browse_wxapp_page;
        try {
            JSONObject json;
            if (!TextUtils.isEmpty(paramExt) && isJson(paramExt)) {
                json = new JSONObject(paramExt);
                json.put("is_newly_open",isFirst?"true":"false");
            }else {
                json = new JSONObject();
                json.put("is_newly_open",isFirst?"true":"false");
            }
            buriedPoint.paramExt = json.toString();
        }catch (Exception e){
            e.printStackTrace();
        }
        pageViewTime = System.currentTimeMillis();
        addPoint(buriedPoint, path);
    }
    /**
     * 上报页面浏览埋点
     */
    public void addPageLeavePoint(Path path,String paramExt) {
        BuriedPoint buriedPoint = new BuriedPoint();
        buriedPoint.eventType = BuriedPointConstant.leave_wxapp_page;
        buriedPoint.eventName = BuriedPointConstant.leave_wxapp_page;
        long time = System.currentTimeMillis() - pageViewTime;
        try {
            JSONObject json;
            if (!TextUtils.isEmpty(paramExt) && isJson(paramExt)) {
                json = new JSONObject(paramExt);
                json.put("stay_time",time);
            }else {
                json = new JSONObject();
                json.put("stay_time",time);
            }
            buriedPoint.paramExt = json.toString();
        }catch (Exception e){
            e.printStackTrace();
        }
        addPoint(buriedPoint, path);
    }

    public void cleanByPath(String path) {
        history.put(path, null);
    }

    /**
     * 上报埋点
     *
     * @param buriedPoint 事件对象
     */
    private void addPoint(BuriedPoint buriedPoint) {
        Log.i("aa----", "buriedPoint=" + new Gson().toJson(buriedPoint));

        if (hasPoint(buriedPoint)) {
            Log.i("aa----", "被去重的：buriedPoint=" + new Gson().toJson(buriedPoint));

            return;
        }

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
                    Log.i("aa----", "文件:" + line);
                    buriedPoint = gson.fromJson(line, BuriedPoint.class);
                    pointList.add(buriedPoint);
                }
                reader.close();
            } catch (IOException e) {
                Log.e("aa----", "读取日志文件出错: " + e.getMessage());
            }
        });
    }


    private boolean hasPoint(BuriedPoint buriedPoint) {
        String shortString = getShort(buriedPoint);

        if (buriedPoint.path == null || TextUtils.isEmpty(buriedPoint.paramExt)) {
            return false;
        }

        HashSet<String> set = history.get(buriedPoint.path);
        if (set != null) {
            if (set.contains(shortString)) {
                return true;
            }
        }else {
            set=new HashSet<>();
        }
        set.add(shortString);

        return false;

    }

    private String getShort(BuriedPoint buriedPoint) {
        return buriedPoint.paramExt;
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

        Log.i("aa----", "发起请求");

        RetrofitClient.getInstance().sendBuriedPoint(options, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                isSending = false;
                Log.i("aa----", "接口失败了");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                if (response.code() == 200) {
                    String json = response.body().string();
                    Log.i("aa----", "json==" + json);
                    JsonObject jsonObject = (JsonObject) JsonParser.parseString(json);
                    Log.i("aa----", "jsonObject==" + jsonObject);
                    if (jsonObject.get("code").getAsInt() == 0) {
                        // 把本次已经请求过的给移除了
                        remove(copiedList.size());
                        refreshFile();
                        Log.i("aa----", "接口成功啦");
                    } else {
                        Log.i("aa----", "接口异常了");
                    }
                } else {
                    Log.i("aa----", "请求异常了");

                }
                isSending = false;
            }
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
