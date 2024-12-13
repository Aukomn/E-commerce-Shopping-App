package cn.walmart.app.base.network.interceptor;


import android.net.Uri;
import android.util.Log;

import com.tencent.bugly.crashreport.CrashReport;

import cn.walmart.app.base.App;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.utils.CacheUtil;

import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;

import okhttp3.FormBody;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * 追加公共参数
 */
public class AppendParamsInterceptor implements Interceptor {

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();

        // 标准接口请求通用参数
        final HttpUrl.Builder builder = request.url().newBuilder()
                .addQueryParameter("companyId", "3000")
                .addQueryParameter("sids", ShareInfo.getInstance().getSids());
        if (AccountHelper.getInstance().isLogin()) {
//            final String token = AccountHelper.getInstance().getToken();
//            builder.addQueryParameter("ut", "11ae1b5c7c7354878a4f788e2e3d5401e");
//            builder.addQueryParameter("ut", token);
//            Log.v("--->token","token="+token);
        } else {
            final String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
            builder.addQueryParameter("sessionId", sessionId);
        }
        final HttpUrl httpUrl = builder.build();
        if (String.valueOf(httpUrl).contains("social-web/frontapi/searchresult/mp/pricestock/list")) {
            request = request.newBuilder().url(Uri.decode(String.valueOf(httpUrl))).build();
        } else {
            request = request.newBuilder().url(httpUrl).build();
        }

        // 登录状态请求接口
        if (request.body() instanceof FormBody) {

            if (AccountHelper.getInstance().isLogin()) {


                final FormBody.Builder formBodyBuilder = new FormBody.Builder();

                //formBodyBuilder.add("accessToken", token);

                FormBody body = (FormBody) request.body();
                for (int i = 0; i < body.size(); i++) {
                    formBodyBuilder.add(body.encodedName(i), body.encodedValue(i));
                }

                final FormBody formBody = formBodyBuilder.build();

                request = request.newBuilder().post(formBody).build();
            }
        }
        if (ShareInfo.getInstance().getLatLng() != null && ShareInfo.getInstance().getLatLng().longitude != 0.0 && ShareInfo.getInstance().getLatLng().latitude != 0.0) {
            request = request.newBuilder().addHeader("CLIENTTYPE", "android").addHeader("longitude", String.valueOf(ShareInfo.getInstance().getLatLng().longitude)).addHeader("latitude", String.valueOf(ShareInfo.getInstance().getLatLng().latitude)).addHeader("device_id", CrashReport.getDeviceID(App.getInstance())).build();
        } else {
            request = request.newBuilder().addHeader("CLIENTTYPE", "android").build();
        }
        return chain.proceed(request);
    }

}
