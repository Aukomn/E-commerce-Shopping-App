package cn.walmart.app.detail.viewmodel;

import android.util.ArrayMap;

import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.Map;

import cn.walmart.app.base.BaseReq;
import cn.walmart.app.base.HyperBaseViewModel;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.detail.entity.ReviewsData;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class GoodsReviewsViewModel extends HyperBaseViewModel {

    public final MutableLiveData<ArrayList<ReviewsData>> reviewsList = new MutableLiveData<>();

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
