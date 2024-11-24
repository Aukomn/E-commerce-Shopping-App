package cn.walmart.app.detail;

import android.text.TextUtils;
import android.util.ArrayMap;

import androidx.lifecycle.MutableLiveData;

import com.blankj.utilcode.util.ObjectUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.walmart.app.base.HyperBaseViewModel;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.platform.goods.bean.AddCartReq;
import cn.walmart.app.platform.goods.bean.GoodsBannerBean;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

public class GoodsDetailViewModel extends HyperBaseViewModel {

    public final MutableLiveData<List<GoodsBannerBean>> bannerList = new MutableLiveData<>();
    public final MutableLiveData<Integer> cartCount = new MutableLiveData<>();

    public void getProductDetails(String productId) {
        Map<String, Object> params = new HashMap<>();
        params.put("mpId", productId);
        params.put("type", "1,2,3,4,5,6,7,8");
        showLoading();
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
                    showToast(throwable.getMessage());
                }, this::dismissLoading);
    }


    public void getCartCount() {
        if (AccountHelper.getInstance().isLogin()) {
            Map<String, Object> params = new ArrayMap<>();
            params.put("activityPlatform", 1);
            params.put("businessType", 1);
            params.put("positioner", ShareInfo.getInstance().getPositioner());
            Disposable subscribe = RetrofitClient.getInstance()
                    .getNewApiService()
                    .getCartCount2(params)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        if (result.isSuccess()) {
                            cartCount.setValue(result.getData() == null ? 0 : result.getData());
                        }
                    }, throwable -> {
                        showToast(throwable.getMessage());
                    }, this::dismissLoading);
        } else {
            cartCount.setValue(0);
        }
    }

    public void addCart(String goodsId, int num) {
        showLoading();
        AddCartReq params = AddCartReq.getParams();
        params.detail = new AddCartReq.GoodsReq(0, num, goodsId);
        Disposable subscribe = RetrofitClient.getInstance()
                .getNewApiService()
                .addCart2(params)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    showToast("已添加到购物车");
                    getCartCount();
                }, throwable -> {
                    showToast(throwable.getMessage());
                }, this::dismissLoading);
    }

}
