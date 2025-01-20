package cn.walmart.app.wemutil.buriedpoint;


import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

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
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cn.walmart.app.base.App;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.buriedpoint.BuriedPoint;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/**
 * 处理埋点相关的逻辑的单例
 */
public class BuriedPointUtil {

    private static volatile BuriedPointUtil instance;
    public static Long sessionIdTime;

    private BuriedPointUtil() {
        sessionIdTime=System.currentTimeMillis();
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
    private String homePageId = "";//首页pageId
    private String containerPageId = "";//营销页pageId

    private final Gson gson = new Gson();

    private final HashSet<String> pathHistory = new HashSet<>();

    private final HashMap<String, Long> pathTime = new HashMap<>();

    /**
     * 上报埋点
     *
     * @param eventType 事件类型
     * @param eventName 事件名称
     * @param path      页面信息
     */
    public void addPoint(String eventType, String eventName, Path path) {
        addPoint(eventType, eventName, null, path);
    }

    /**
     * 上报埋点
     *
     * @param eventType 事件类型
     * @param eventName 事件名称
     * @param paramExt  扩展字段，必须是json格式
     * @param path      页面信息
     */
    public void addPoint(String eventType, String eventName, ParamExt paramExt, Path path) {
        BuriedPoint buriedPoint = new BuriedPoint();
        buriedPoint.eventType = eventType;
        buriedPoint.eventName = eventName;
        buriedPoint.paramExt = paramExt;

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
    public void addPageViewPoint(boolean isFirst, Path path, ParamExt paramExt) {
        addPageViewPoint(path, paramExt);
    }

    private void addPageViewPoint(Path path, ParamExt paramExt) {
        BuriedPoint buriedPoint = new BuriedPoint();
        buriedPoint.eventType = BuriedPointConstant.browse_wxapp_page;
        buriedPoint.eventName = BuriedPointConstant.browse_wxapp_page;

        if (paramExt == null) {
            paramExt = new ParamExt();
        }

        if (pathHistory.contains(path.path)) {
            paramExt.setIs_newly_open("false");
        } else {
            pathHistory.add(path.path);
            paramExt.setIs_newly_open("true");
        }
        buriedPoint.paramExt = paramExt;

        pageViewTime = System.currentTimeMillis();
        pathTime.put(path.path, pageViewTime);
        addPoint(buriedPoint, path);
    }

    /**
     * 上报页面离开埋点
     */
    public void addPageLeavePoint(Path path, ParamExt paramExt) {
        BuriedPoint buriedPoint = new BuriedPoint();
        buriedPoint.eventType = BuriedPointConstant.leave_wxapp_page;
        buriedPoint.eventName = BuriedPointConstant.leave_wxapp_page;
        Long old = pathTime.get(path.path);
        long time = System.currentTimeMillis() - Objects.requireNonNullElseGet(old, () -> pageViewTime);
        if (paramExt == null) {
            paramExt = new ParamExt();
        }
        if (time == 0) {
            return;
        }
        paramExt.setStay_time(time);
        buriedPoint.paramExt = paramExt;
        addPoint(buriedPoint, path);
    }

    public void cleanByPath(String path) {
        Log.i("aa----", "清空了=" + path);

        history.put(path, null);
    }

    /**
     * 上报埋点
     *
     * @param buriedPoint 事件对象
     */
    private void addPoint(BuriedPoint buriedPoint) {
        Log.i("aa----", "buriedPoint=" + gson.toJson(buriedPoint));

        if (isErrorPoint(buriedPoint)) {
            return;
        }

        if (hasPoint(buriedPoint)) {
            Log.i("aa----", "被去重的：buriedPoint=" + gson.toJson(buriedPoint));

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
        Log.i("aa----","一分钟后发送");

        alarmManager.setRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime()+time, time, pendingIntent);
    }

    public void cancel() {
        alarmManager.cancel(pendingIntent);
    }


    public void timeSend() {
        Log.i("aa----","触发时间发送");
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
                writer.write(gson.toJson(buriedPoint) + "\n");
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
                BuriedPoint buriedPoint;
                while ((line = reader.readLine()) != null) {
                    buriedPoint = gson.fromJson(line, BuriedPoint.class);
                    Log.e("aa----", "读取: " + gson.toJson(buriedPoint));

                    pointList.add(buriedPoint);
                }
                reader.close();
            } catch (IOException e) {
                Log.e("aa----", "读取日志文件出错: " + e.getMessage());
            }
        });
    }


    private boolean hasPoint(BuriedPoint buriedPoint) {
        if (buriedPoint.path == null || buriedPoint.paramExt == null || !isExpose(buriedPoint)) {
            return false;
        }
        String shortString = getShort(buriedPoint);
        HashSet<String> set = history.get(buriedPoint.path);

        if (set != null) {
            if (set.contains(shortString)) {
                return true;
            }
        } else {
            set = new HashSet<>();
            history.put(buriedPoint.path, set);
        }
        set.add(shortString);

        return false;

    }


    /**
     * 检查是不是曝光
     *
     * @param buriedPoint
     * @return
     */
    private boolean isExpose(BuriedPoint buriedPoint) {
        switch (buriedPoint.eventName) {
            case "view_navigationTabModule":
            case "view_kitchenModule":
            case "view_sku_card":

                return true;

        }

        return false;
    }

    /**
     * 去掉脏数据
     *
     * @param buriedPoint
     * @return
     */
    private boolean isErrorPoint(BuriedPoint buriedPoint) {
        if (buriedPoint.paramExt != null
                && buriedPoint.paramExt.getStay_time() != null
                && buriedPoint.paramExt.getStay_time().equals("0")) {
            return true;
        }
        return false;
    }

    private String getShort(BuriedPoint buriedPoint) {
        return gson.toJson(buriedPoint.paramExt);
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
                    writer.write(gson.toJson(buriedPoint) + "\n");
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
        try {
            JsonElement jsonElement = gson.fromJson(jsonString, JsonElement.class);
            return jsonElement != null;
        } catch (JsonSyntaxException e) {
            return false;
        }
    }

    public String getHomePageId() {
        return homePageId;
    }

    public void setHomePageId(String homePageId) {
        this.homePageId = homePageId;
    }

    public String getContainerPageId() {
        return containerPageId;
    }

    public void setContainerPageId(String containerPageId) {
        this.containerPageId = containerPageId;
    }
}
