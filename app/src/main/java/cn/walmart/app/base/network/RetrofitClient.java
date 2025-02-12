package cn.walmart.app.base.network;

import com.google.gson.Gson;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import cn.walmart.app.BuildConfig;
import cn.walmart.app.base.App;
import cn.walmart.app.base.network.interceptor.AppendParamsInterceptor;
import cn.walmart.app.base.network.interceptor.LogInterceptor;
import cn.walmart.app.base.network.interceptor.RetryDelayInterceptor;
import cn.walmart.app.wemutil.constant.Constant;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.fastjson.FastJsonConverterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class RetrofitClient {

    private static RetrofitClient sInstance;

    private final OkHttpClient mOkHttpClient;

    private final Retrofit.Builder mRetrofitBuilder;

    private RetrofitClient() {
        final HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        final AppendParamsInterceptor appendParamsInterceptor = new AppendParamsInterceptor();

        final RetryDelayInterceptor retryDelayInterceptor = new RetryDelayInterceptor();

        mOkHttpClient = new OkHttpClient.Builder()
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .connectTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(new LogInterceptor())
                .addInterceptor(appendParamsInterceptor)
                .addInterceptor(retryDelayInterceptor)
                .addInterceptor(loggingInterceptor)
                .cookieJar(new walmartCookie(App.getInstance()))
                .retryOnConnectionFailure(true)
                .build();

        mRetrofitBuilder = new Retrofit.Builder()
                .baseUrl(Constant.getHost())
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(FastJsonConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .client(mOkHttpClient)
                .validateEagerly(BuildConfig.DEBUG);
    }

    public static RetrofitClient getInstance() {
        if (sInstance == null) {
            synchronized (RetrofitClient.class) {
                if (sInstance == null) {
                    sInstance = new RetrofitClient();
                }
            }
        }

        return sInstance;
    }

    public ApiService2 getNewApiService() {
        return mRetrofitBuilder.baseUrl(Constant.getHost2())
                .build().create(ApiService2.class);
    }



    public void sendBuriedPoint(Map<String, Object> options,Callback responseCallback){

        // String path;
       // if (Constant.Env.QA.equals(BuildConfig.FLAVOR)){
       //      path="https://aloha-qa.walmartmobile.cn/";
       // }else {
       //     path="https://aloha.walmartmobile.cn/";
       // }

       //  MediaType mediaType = MediaType.get("application/json; charset=utf-8");
       //  String json = new Gson().toJson(options);
       //  RequestBody body = RequestBody.create(mediaType, json);
       //  Request request = new Request.Builder()
       //          .url(path+"monitor-service/buriedPoint/v3/saveBuriedPointList")
       //          .post(body)
       //          .build();
       //  mOkHttpClient.newCall(request).enqueue(responseCallback);
    }
}
