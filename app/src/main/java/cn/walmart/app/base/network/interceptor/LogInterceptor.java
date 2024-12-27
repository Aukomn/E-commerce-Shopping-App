package cn.walmart.app.base.network.interceptor;

import android.util.Log;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import okio.BufferedSource;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 日志拦截器
 */
public class LogInterceptor implements Interceptor {


    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        long t1 = System.nanoTime();
        String url = request.url().toString();
//        url = request.url().toString().replace("https://api-qa-hyper.walmartmobile.cn", "");
        Log.i("httpLog", "[req     ]" + url + "\n\tparams = " + getRequestParmas(request));
        Response response = chain.proceed(request);
//        long t2 = System.nanoTime();
//        LogUtils.logE("TAG", String.format("Received response for %s in %.1fms%n%s", response.request().url(), (t2 - t1) / 1e6d, response.headers()));
        //获得返回的body，注意此处不要使用responseBody.string()获取返回数据，原因在于这个方法会消耗返回结果的数据(buffer)
        ResponseBody responseBody = response.body();
//        Log.e("TAG", "code-----" + response.code());
        //为了不消耗buffer，我们这里使用source先获得buffer对象，然后clone()后使用
        BufferedSource source = responseBody.source();
        source.request(Long.MAX_VALUE); // Buffer the entire body.
        //获得返回的数据
        Buffer buffer = source.buffer();
        //使用前clone()下，避免直接消耗
        String responseString = buffer.clone().readString(StandardCharsets.UTF_8);
        if (responseString.length() < 4000) {
            Log.i("httpLog", "[response]" + url + "\n\tresponse = " + responseString);
        } else {
            List<String> strings = splitString(responseString, 3000);
            Log.i("httpLog", "[response]" + url);
            for (String string : strings) {
                Log.i("httpLog", "\t" + string);
            }
        }
        return response;
    }

    public List<String> splitString(String string, int cutLength) {
        List<String> splitString = new ArrayList<>();
        int subLength = string.length();
        int size = subLength / cutLength;
        for (int i = 0; i < size; i++) {
            splitString.add(string.substring(i * cutLength, i * cutLength + cutLength));
        }
        splitString.add(string.substring(size * cutLength));
        return splitString;
    }

    public String getRequestParmas(Request request) {

        String str = "";
        if (request == null) {
            return str;
        }
        RequestBody requestBody = request.body();
        if (requestBody == null) {
            return str;
        }
        try {
            Buffer bufferedSink = new Buffer();
            requestBody.writeTo(bufferedSink);
            Charset charset = StandardCharsets.UTF_8;
            MediaType contentType = requestBody.contentType();
            if (contentType != null) {
                charset = contentType.charset(StandardCharsets.UTF_8);
            }
            str = bufferedSink.readString(charset);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return str;
    }
}
