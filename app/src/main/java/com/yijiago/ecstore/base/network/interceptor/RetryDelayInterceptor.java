package com.yijiago.ecstore.base.network.interceptor;

import android.os.SystemClock;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.SocketException;
import java.net.SocketTimeoutException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import timber.log.Timber;

public class RetryDelayInterceptor implements Interceptor {

    /**
     * 最大重试次数
     */
    private int maxRetry = 3;

    /**
     * 延迟
     */
    private long delay = 3000;

    /**
     * 叠加延迟
     */
    private long increaseDelay = 5000;


    public RetryDelayInterceptor() {
    }

    public RetryDelayInterceptor(int maxRetry) {
        this.maxRetry = maxRetry;
    }

    public RetryDelayInterceptor(int maxRetry, long delay) {
        this.maxRetry = maxRetry;
        this.delay = delay;
    }

    public RetryDelayInterceptor(int maxRetry, long delay, long increaseDelay) {
        this.maxRetry = maxRetry;
        this.delay = delay;
        this.increaseDelay = increaseDelay;
    }

    @NotNull
    @Override
    public Response intercept(@NotNull Chain chain) throws IOException {

        RetryWrapper retryWrapper = proceed(chain);

        while (retryWrapper.isNeedReTry()) {

            retryWrapper.retryNum++;

            SystemClock.sleep(delay + (retryWrapper.retryNum - 1) * increaseDelay);

            proceed(chain, retryWrapper.request, retryWrapper);
        }

        return retryWrapper.response == null ? chain.proceed(chain.request()) : retryWrapper.response;
    }


    private RetryWrapper proceed(Chain chain) throws IOException {
        Request request = chain.request();

        RetryWrapper retryWrapper = new RetryWrapper(request, maxRetry);

        proceed(chain, request, retryWrapper);

        return retryWrapper;
    }

    private void proceed(Chain chain, Request request, RetryWrapper retryWrapper) throws IOException {
        try {
            Response response = chain.proceed(request);
            retryWrapper.setResponse(response);
        } catch (SocketException | SocketTimeoutException e) {
            //e.printStackTrace();
            Timber.e(e);
        }
    }

    static class RetryWrapper {
        volatile int retryNum = 0;
        int maxRetry;
        Request request;
        Response response;

        public RetryWrapper(Request request, int maxRetry) {
            this.request = request;
            this.maxRetry = maxRetry;
        }

        public void setResponse(Response response) {
            this.response = response;
        }

        Response response() {
            return this.response;
        }

        Request request() {
            return this.request;
        }

        public boolean isSuccessful() {
            return response != null && response.isSuccessful();
        }

        public boolean isNeedReTry() {
            return !isSuccessful() && retryNum < maxRetry;
        }

        public void setRetryNum(int retryNum) {
            this.retryNum = retryNum;
        }

        public void setMaxRetry(int maxRetry) {
            this.maxRetry = maxRetry;
        }
    }

}
