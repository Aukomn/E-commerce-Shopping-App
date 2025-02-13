package cn.walmart.app.wemutil;

import android.view.View;

import java.util.HashMap;

public class ClickUtil {

    private static volatile ClickUtil instance;
    private final HashMap<String, Long> clickMap = new HashMap<>();


    public static ClickUtil getInstance() {
        if (instance == null) {
            synchronized (ClickUtil.class) {
                if (instance == null) {
                    instance = new ClickUtil();
                }
            }
        }
        return instance;
    }

    private ClickUtil() {
    }

    private long time = 500;

    public boolean canViewClick(View view) {
        Long oldTime = clickMap.get(view.getClass().getSimpleName()+view.getId());
        long now = System.currentTimeMillis();
        boolean canClick;
        if (oldTime == null) {
            canClick = true;
            clickMap.put(view.getClass().getSimpleName()+view.getId(), now);
        } else {
            canClick = now - oldTime > time;
            if (canClick) {
                clickMap.put(view.getClass().getSimpleName()+view.getId(), now);
            }
        }
        return canClick;
    }


}
