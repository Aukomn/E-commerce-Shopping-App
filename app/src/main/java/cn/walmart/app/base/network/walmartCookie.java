package cn.walmart.app.base.network;

import android.content.Context;
import android.util.Log;


import java.util.Collections;
import java.util.List;

import cn.walmart.app.login.AccountHelper;
import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.HttpUrl;

/**
 * 文件名：cn.walmart.app.base.network.walmartCookie
 * 描  述：
 * 时  间：2024/12/09/
 */
public class walmartCookie implements CookieJar {

    private static final String TAG = "walmartCookie";
    private static Context mContext;
    private static PersistentCookieStore cookieStore;
    private String token;



    public walmartCookie(Context context) {
        mContext = context;
        if (cookieStore == null) {
            cookieStore = new PersistentCookieStore(mContext);
        }
    }

    /**
     * 方法会在服务端给客户端发送Cookie时调用。此时需要我们自己实现保存Cookie的方式。
     * 这里使用了最简单的Map来保存域名与Cookie的关系
     *
     * @param url
     * @param cookies
     */
    @Override
    public void saveFromResponse(HttpUrl url, List<Cookie> cookies) {
        if (cookies != null && cookies.size() > 0) {
            for (Cookie item : cookies) {
                cookieStore.add(url, item);
            }
        }
    }

    /**
     * 每当这个client访问到某一个域名时，就会通过此方法获取保存的Cookie，并且发送给服务器
     *
     * @param url
     * @return
     */
    @Override
    public List<Cookie> loadForRequest(HttpUrl url) {
        List<Cookie> cookies = cookieStore.get(url);
        token = AccountHelper.getInstance().getToken();
//        Log.d("===token=","=="+token);
        if (token != null) {
            // 创建一个新的 Cookie 来存储 Token
            Cookie tokenCookie = new Cookie.Builder()
                    .name("ut") // 或者其他字段名
                    .value(token)
                    .domain(url.host())
                    .path("/")
                    .build();
            cookies.add(tokenCookie);
        }
        return cookies;
    }


    public void removeAll() {
        cookieStore.removeAll();
    }
}
