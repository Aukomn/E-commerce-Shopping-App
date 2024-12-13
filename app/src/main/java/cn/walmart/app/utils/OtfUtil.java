package cn.walmart.app.utils;

import android.graphics.Typeface;
import cn.walmart.app.base.App;

//字体库引用类
public class OtfUtil {

    /**
     * 字体库
     * 显示价格使用
     *
     * @param
     * @return
     */
    public static Typeface getBogleBold() {
        return Typeface.createFromAsset(App.getInstance().getAssets(), "fonts/Bogle-Bold_576244641.otf");
    }

}
