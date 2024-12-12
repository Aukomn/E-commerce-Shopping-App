package cn.walmart.app.base.network;

import cn.walmart.app.BuildConfig;
import cn.walmart.app.base.App;
import cn.walmart.app.base.Constant;
import cn.walmart.app.base.network.interceptor.AppendParamsInterceptor;
import cn.walmart.app.base.network.interceptor.LogInterceptor;
import cn.walmart.app.base.network.interceptor.RetryDelayInterceptor;

import java.util.concurrent.TimeUnit;

import cn.walmart.app.login.AccountHelper;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.fastjson.FastJsonConverterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class RetrofitClient {

    private static RetrofitClient sInstance;

    private OkHttpClient mOkHttpClient;

    private Retrofit mRetrofit;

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
//                .cookieJar(new walmartCookie(App.getInstance()))
                .retryOnConnectionFailure(true)
                .build();

        mRetrofit = new Retrofit.Builder()
                .baseUrl(Constant.getHost())
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(FastJsonConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .client(mOkHttpClient)
                .validateEagerly(BuildConfig.DEBUG)
                .build();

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
        final Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Constant.getHost2())
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(FastJsonConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create())//新加的一行，不加解析错误
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .client(mOkHttpClient)
                .validateEagerly(BuildConfig.DEBUG)
                .build();

        return retrofit.create(ApiService2.class);
    }



    public <T> T getApiService(Class<T> classes) {
        return mRetrofit.create(classes);
    }

}
