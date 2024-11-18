package com.yijiago.ecstore.platform.search.helper;

import com.trello.rxlifecycle3.LifecycleTransformer;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;

import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class SearchHelper {
//    public static <T> void getGoodsList(Map<String, Object> map, Consumer<? super T> onNext , Consumer<? super Throwable> onError, LifecycleTransformer<Object> transformer){
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .getSearchList(map)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(transformer)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(searchResult->{
//
//                }, onError);
//    }
}
