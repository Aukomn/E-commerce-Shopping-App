package cn.walmart.app.detail;

import android.text.TextUtils;
import android.util.ArrayMap;

import androidx.lifecycle.MutableLiveData;

import com.blankj.utilcode.util.ObjectUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    public final MutableLiveData<List<String>> goodsFeature = new MutableLiveData<>();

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
                            List<GoodsBannerBean> list = new ArrayList<>();
                            for (int i = 0; i < result.getData().merchantProdMediaList.size(); i++) {
                                GoodsBannerBean bannerBean = new GoodsBannerBean();
                                bannerBean.id = result.getData().merchantProdMediaList.get(i).itemId;
                                bannerBean.pictureUrl = result.getData().merchantProdMediaList.get(i).pictureUrl;
                                bannerBean.type = result.getData().merchantProdMediaList.get(i).type;
                                bannerBean.sortValue = result.getData().merchantProdMediaList.get(i).sortValue;
                                bannerBean.videoUrl = result.getData().merchantProdMediaList.get(i).videoUrl;
                                bannerBean.merchantProductId = result.getData().merchantProdMediaList.get(i).merchantProdId;
                                bannerBean.isMainPicture = result.getData().merchantProdMediaList.get(i).isMainPicture;
                                bannerBean.clientType = result.getData().merchantProdMediaList.get(i).clientType;
                                bannerBean.isVideo = !TextUtils.isEmpty(result.getData().merchantProdMediaList.get(i).videoUrl);
                                list.add(bannerBean);
                            }
                            bannerList.setValue(list);
                        }
                        if (!ObjectUtils.isEmpty(result.getData().describeList)) {
                            List<String> list = new ArrayList<>();
                            for (int i = 0; i < result.getData().describeList.size(); i++) {
                                if (result.getData().describeList.get(i).content != null) {
                                    list.add(result.getData().describeList.get(i).content);
                                }
                            }
                            goodsFeature.setValue(list);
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
