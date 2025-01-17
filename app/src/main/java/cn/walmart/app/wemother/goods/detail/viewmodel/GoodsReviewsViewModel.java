package cn.walmart.app.wemother.goods.detail.viewmodel;

import android.util.ArrayMap;
import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.Map;

import cn.walmart.app.base.BaseReq;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.viewmodel.HyperBaseViewModel;
import cn.walmart.app.wemother.goods.detail.model.ReviewsData;
import cn.walmart.app.wemother.login.AccountHelper;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class GoodsReviewsViewModel extends HyperBaseViewModel {

    public final MutableLiveData<ArrayList<ReviewsData>> reviewsList = new MutableLiveData<>();
    public final MutableLiveData<Integer> cartCount = new MutableLiveData<>();

    public void fetchCommonList(String goodsId, int key, int limit, int page, Long tagId, String tagName, int sortBy) {
        showLoading();
        Disposable subscribe = getCommonList(goodsId, key, limit, page, tagId, tagName, sortBy)
                .subscribe(
                        it -> {
                            dismissLoading();
                            if (it.getData() != null && it.isSuccess()) {
                                reviewsList.setValue(it.getData());
                            } else {
                                reviewsList.setValue(new ArrayList<>());
                            }
                        },
                        throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                            dismissLoading();
                        }
                );
    }

    public void getScreenCartCount(String goodsId) {
        showLoading();
        Disposable subscribe = getCartCount()
                .subscribe(
                        result -> {
                            cartCount.setValue(result);
                            dismissLoading();
                        }, throwable -> {
                            showToast(throwable.getMessage());
                            dismissLoading();
                        }
                );
    }

    private Observable<Integer> getCartCount() {
        if (!AccountHelper.getInstance().isLogin()) {
            return Observable.just(0);
        }
        Map<String, Object> params = new ArrayMap<>();
        params.put("activityPlatform", 1);
        params.put("businessType", 1);
        params.put("positioner", ShareInfo.getInstance().getPositioner());
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getCartCount2(params)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .flatMap(it -> {
                    if (it.isSuccess()) {
                        return Observable.just(it.getData());
                    }
                    return Observable.error(new RuntimeException(it.getMessage()));
                });
    }

    public Observable<BaseReq<ArrayList<ReviewsData>>> getCommonList(String goodsId, int key, int limit, int page, Long tagId, String tagName, int sortBy) {
        Map<String, Object> params = new ArrayMap<>();
        if (tagId != null) params.put("evaluateTagId", tagId);
        if (tagName != null) params.put("evaluateTagName", tagName);
        params.put("mpId", goodsId);
        params.put("commentType", 0);
        params.put("key", key);
        params.put("page", page);
        params.put("limit", limit);
        params.put("sortBy", sortBy);
        Log.d("===评价入参==","=11="+params.toString());
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getCommonList(params)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .flatMap(it -> {
                    if (it.isSuccess()) {
                        return Observable.just(it);
                    }
                    return Observable.error(new RuntimeException(it.getMessage()));
                });
    }

}
