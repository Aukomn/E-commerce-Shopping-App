package cn.walmart.app.base.network;

import android.content.Context;
import android.os.NetworkOnMainThreadException;
import android.text.TextUtils;

import androidx.annotation.CallSuper;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.UnknownServiceException;

import cn.walmart.app.wemutil.ToastUtil;
import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;
import retrofit2.HttpException;
import timber.log.Timber;

public abstract class HttpObserver2<T> implements Observer<HttpResponse<T>> {
    private final String TAG = HttpObserver2.class.getSimpleName();
    private final Context mContext;
    private boolean isShowToastErro = true;
    private boolean isShowLoading = false;
    private final String SUCCESS_CODE = "0";  //999
    private Disposable disposable;

    public HttpObserver2(Context context) {
        this.mContext = context;
    }

    public HttpObserver2 setToastErro(boolean isShow) {
        this.isShowToastErro = isShow;
        return this;
    }

    public HttpObserver2 setLoading(boolean isSHow) {
        this.isShowLoading = isSHow;
        return this;
    }

    @Override
    public void onSubscribe(Disposable disposable) {
        this.disposable = disposable;
    }

    @Override
    public void onNext(HttpResponse<T> response) {
        try {
            if (!disposable.isDisposed()) {
                disposable.dispose();
            }
            if (SUCCESS_CODE.equals(response.code)) {
                onSuccess(response.getData());
                onSuccess(response);
            } else {
//                onFailure(response.code, response.message);
                    onFailure(response.code, response.message, response.getData()==null?"":String.valueOf(response.getData()));
            }
        } finally {
            onComplete();
        }
    }

    @Override
    public final void onError(Throwable throwable) {
        try {
            ErrorMsgBean errorMsgBean = dealWithThrowable(throwable);
            onFailure(errorMsgBean.errorCode, errorMsgBean.errorMsg,"");
        } finally {
            onComplete();
        }
    }

    @CallSuper
    @Override
    public void onComplete() {
    }


    public abstract void onSuccess(T t);

    public void onSuccess(HttpResponse<T> response) {
    }

    @CallSuper
    public void onFailure(String code, String message, String t) {
        try {
            if (mContext == null) {
                return;
            }
            if (!TextUtils.isEmpty(message) && isShowToastErro) {
                ToastUtil.alertCenter(mContext, message);
            }
            Timber.e(code, message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
//
//    @CallSuper
//    public void onFailure(String code, String message) {
//        try {
//            if (mContext == null) {
//                return;
//            }
//            if (!TextUtils.isEmpty(message) && isShowToastErro) {
//                ToastUtil.alertCenter(mContext, message);
//            }
//            Timber.e(code, message);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    public static ErrorMsgBean dealWithThrowable(Throwable throwable) {
        ErrorMsgBean bean = new ErrorMsgBean();
        if (throwable instanceof HttpException) {
            HttpException httpException = (HttpException) throwable;
            bean.errorCode = httpException.code() + "";
            bean.errorMsg = httpException.getMessage();
            bean.errorMsg = "加载失败，请稍后重试";
        } else if (throwable instanceof SocketTimeoutException) {  //VPN open
            bean.errorCode = "1000001";
            bean.errorMsg = "没有连接到网络";
        } else if (throwable instanceof ConnectException) {
            bean.errorCode = "1000002";
            bean.errorMsg = "没有连接到网络";
        } else if (throwable instanceof UnknownHostException) {
            bean.errorCode = "1000003";
            bean.errorMsg = "没有连接到网络";
        } else if (throwable instanceof UnknownServiceException) {
            bean.errorCode = "1000004";
            bean.errorMsg = "没有连接到网络";
        } else if (throwable instanceof IOException) {
            bean.errorCode = "1000005";
            bean.errorMsg = "没有连接到网络";
        } else if (throwable instanceof NetworkOnMainThreadException) {
            bean.errorCode = "1000006";
            bean.errorMsg = "没有连接到网络";
        } else if (throwable instanceof RuntimeException) {
            bean.errorCode = "1000007";
            bean.errorMsg = "没有连接到网络";
        } else {
            bean.errorCode = "1000008";
            bean.errorMsg = "没有连接到网络";
        }
        return bean;
    }
}
