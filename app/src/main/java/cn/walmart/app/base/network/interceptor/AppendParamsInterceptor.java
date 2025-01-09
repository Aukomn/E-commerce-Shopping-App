package cn.walmart.app.base.network.interceptor;


import android.net.Uri;
import android.text.TextUtils;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tencent.bugly.crashreport.CrashReport;

import java.io.IOException;
import java.util.Objects;

import cn.walmart.app.base.App;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.StringUtil;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okio.Buffer;

/**
 * 追加公共参数
 */
public class AppendParamsInterceptor implements Interceptor {

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();

        // 标准接口请求通用参数
        final HttpUrl.Builder builder = request.url().newBuilder()
                .addQueryParameter("companyId", "3000");
        if (request.method().equalsIgnoreCase("GET")) {
            builder.addQueryParameter("sids", ShareInfo.getInstance().getSids());
        }
//        builder.addQueryParameter("positioner", StringUtil.isEmpty(ShareInfo.getInstance().getPositioner()) ? "" : ShareInfo.getInstance().getPositioner());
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

        if (request.method().equalsIgnoreCase("POST") && !String.valueOf(httpUrl).contains("ouser-web/frontapi/common/entryTerms/sign")) {
            RequestBody originalBody = request.body();

            if (AccountHelper.getInstance().isLogin() && !StringUtil.isEmpty(ShareInfo.getInstance().getSids())) {

//                final FormBody.Builder formBodyBuilder = new FormBody.Builder();
//
//                //formBodyBuilder.add("accessToken", token);
//
//                FormBody body = (FormBody) request.body();
//                for (int i = 0; i < body.size(); i++) {
//                    formBodyBuilder.add(body.encodedName(i), body.encodedValue(i));
//                }
//
//                final FormBody formBody = formBodyBuilder.build();
//
//                request = request.newBuilder().post(formBody).build();


                // 读取请求体为字符串
                Buffer buffer = new Buffer();
                assert originalBody != null;
                originalBody.writeTo(buffer);
                String jsonString = buffer.readUtf8();
//                Log.d("===jsonString==","=="+jsonString);
                if (!TextUtils.isEmpty(jsonString)) {
//                    Log.d("===jsonString==","=222="+originalBody.contentType().subtype());
                    if (!originalBody.contentType().subtype().contains("form-data")) {
                        Gson gson = new Gson();
                        // 解析JSON字符串为JsonObject
                        JsonObject jsonObject = JsonParser.parseString(jsonString).getAsJsonObject();

                        // 修改JSON对象（这里只是示例，你可以根据需要进行修改）
                        JsonArray jsonArray = new Gson().toJsonTree(ShareInfo.getInstance().getSids().split(",")).getAsJsonArray();
                        jsonObject.add("sids", jsonArray);
                        // 将修改后的JsonObject转换回字符串
                        String modifiedJsonString = gson.toJson(jsonObject);

                        // 创建新的请求体
                        RequestBody modifiedBody = RequestBody.create(Objects.requireNonNull(originalBody.contentType()), modifiedJsonString);

                        // 创建新的请求（复制原始请求并替换请求体）
                        request = request.newBuilder()
                                .post(modifiedBody)
                                .build();
                    }

                }


            }
        }


        if (ShareInfo.getInstance().getLatLng() != null && ShareInfo.getInstance().getLatLng().longitude != 0.0 && ShareInfo.getInstance().getLatLng().latitude != 0.0) {
            request = request.newBuilder()
                    .addHeader("CLIENTTYPE", "android")
                    .addHeader("longitude", String.valueOf(ShareInfo.getInstance().getLatLng().longitude))
                    .addHeader("latitude", String.valueOf(ShareInfo.getInstance().getLatLng().latitude))
                    .addHeader("device_id", CrashReport.getDeviceID(App.getInstance())).build();
        } else {
            request = request.newBuilder().addHeader("CLIENTTYPE", "android").build();
        }
        return chain.proceed(request);
    }

}
