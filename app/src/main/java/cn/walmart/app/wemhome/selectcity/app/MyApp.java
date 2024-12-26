package cn.walmart.app.wemhome.selectcity.app;

import android.app.Application;

import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemhome.selectcity.utils.ToastUtils;


/**
 * Created by fySpring
 * Date : 2017/10/9
 * To do :
 */

public class MyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        init();
    }

    private void init() {
        ToastUtils.init(this);
        ScreenUtils.init(this);
    }
}
