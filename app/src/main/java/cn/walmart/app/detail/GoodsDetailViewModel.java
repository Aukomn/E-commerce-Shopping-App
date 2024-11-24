package cn.walmart.app.detail;

import android.content.Context;
import android.text.TextUtils;

import androidx.lifecycle.MutableLiveData;

import com.blankj.utilcode.util.ObjectUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.platform.goods.bean.GoodsBannerBean;
import cn.walmart.app.utils.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

public class GoodsDetailViewModel extends BaseViewModel {

    public final MutableLiveData<List<GoodsBannerBean>> bannerList = new MutableLiveData<>();

    public void getProductDetails(Context context, String productId) {
        Map<String, Object> params = new HashMap<>();
        params.put("mpId", productId);
        params.put("type", "1,2,3,4,5,6,7,8");
        showLoading(context);
        Disposable subscribe = RetrofitClient.getInstance()
                .getNewApiService()
                .getProductDetails(params)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
                        if (!ObjectUtils.isEmpty(result.getData().merchantProdMediaList)) {
                            bannerList.setValue(
                                    result.getData().merchantProdMediaList.stream().map(it -> {
                                        GoodsBannerBean bannerBean = new GoodsBannerBean();
                                        bannerBean.id = it.itemId;
                                        bannerBean.pictureUrl = it.pictureUrl;
                                        bannerBean.type = it.type;
                                        bannerBean.sortValue = it.sortValue;
                                        bannerBean.videoUrl = it.videoUrl;
                                        bannerBean.merchantProductId = it.merchantProdId;
                                        bannerBean.isMainPicture = it.isMainPicture;
                                        bannerBean.clientType = it.clientType;
                                        bannerBean.isVideo = !TextUtils.isEmpty(it.videoUrl);
                                        return bannerBean;
                                    }).collect(Collectors.toList())
                            );
                        }
                    }
                }, throwable -> {
                    ToastUtil.alertCenter(context, throwable.getMessage());
                }, this::hideLoading);
    }


}
