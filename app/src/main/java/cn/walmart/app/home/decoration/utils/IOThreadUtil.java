package cn.walmart.app.home.decoration.utils;

import io.reactivex.schedulers.Schedulers;

public class IOThreadUtil {

    public static void runIOThread(Runnable runnable) {
        Schedulers.io().scheduleDirect(runnable);
    }

}
