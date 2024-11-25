package cn.walmart.app.detail;

import android.text.TextUtils;
import android.util.ArrayMap;

import androidx.core.util.Pair;
import androidx.lifecycle.MutableLiveData;

import com.blankj.utilcode.util.ObjectUtils;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import cn.walmart.app.base.BaseReq;
import cn.walmart.app.base.HyperBaseViewModel;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryProductsPriceEntity;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.o2ohome.goods.bean.MerchantProductBean;
import cn.walmart.app.platform.goods.bean.AddCartReq;
import cn.walmart.app.platform.goods.bean.GoodsBannerBean;
import cn.walmart.app.platform.goods.fragment.GoodsDetailFragment;
import cn.walmart.app.utils.ToastUtil;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.BiFunction;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class GoodsDetailViewModel extends HyperBaseViewModel {

    public final MutableLiveData<Integer> cartCount = new MutableLiveData<>();
    public final MutableLiveData<List<GoodsBannerBean>> bannerList = new MutableLiveData<>();
    public final MutableLiveData<List<String>> goodsFeature = new MutableLiveData<>();

    public void fetchProductInfo(String productId) {
        showLoading();
        Disposable subscribe = Observable
                .zip(getProductDetails(productId), getCartCount(), (item1, item2) -> new Pair<>(item1.getData(), item2.getData()))
                .flatMap(it -> getProductsPrice(it.first.productVO.id)
                        .flatMap(priceItem -> {
                            if (priceItem.isSuccess() && !ObjectUtils.isEmpty(priceItem.getData())) {
                                List<CategoryProductsPriceEntity> productsPrice = priceItem.getData();
                                for (CategoryProductsPriceEntity priceEntity : productsPrice) {
                                    if (Objects.equals(it.first.productVO.id, priceEntity.mpId)) {
                                        it.first.productVO.price = priceEntity.salePriceWithTax;
                                        it.first.productVO.marketPrice = priceEntity.marketPrice;
                                        it.first.productVO.minPrice = priceEntity.livePrice;
                                        it.first.productVO.stockNum = priceEntity.stockNum;
                                    }
                                }
                                return Observable.just(it);
                            }
                            return Observable.error(new RuntimeException("结果返回异常"));
                        })
                )
                .subscribe(
                        result -> {
                            cartCount.setValue(result.second);
                            bannerList.setValue(mappingBanner(result.first));
                            goodsFeature.setValue(mappingFeature(result.first));
                            dismissLoading();
                        }, throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                            dismissLoading();
                        }
                );
    }

    private Observable<BaseReq<MerchantProductBean>> getProductDetails(String productId) {
        Map<String, Object> params = new HashMap<>();
        params.put("mpId", productId);
        params.put("type", "1,2,3,4,5,6,7,8");
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getProductDetails(params)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .doOnNext(it -> mappingBanner(it.getData()))
                .doOnNext(it -> mappingFeature(it.getData()));
    }

    private Observable<BaseReq<List<CategoryProductsPriceEntity>>> getProductsPrice(long id) {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getProductPrice(String.valueOf(id))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io());
    }

    private Observable<BaseReq<Integer>> getCartCount() {
        if (AccountHelper.getInstance().isLogin()) {
            Map<String, Object> params = new ArrayMap<>();
            params.put("activityPlatform", 1);
            params.put("businessType", 1);
            params.put("positioner", ShareInfo.getInstance().getPositioner());
            return RetrofitClient.getInstance()
                    .getNewApiService()
                    .getCartCount2(params)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread());
        } else {
            BaseReq<Integer> objectBaseReq = new BaseReq<>();
            objectBaseReq.setCode("0");
            objectBaseReq.setData(0);
            return Observable.just(objectBaseReq);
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
                .flatMap(it -> {
                    if (it.isSuccess()) {
                        return getCartCount().doOnNext(count -> cartCount.setValue(count.getData()));
                    }
                    return Observable.error(new RuntimeException(it.getMessage()));
                })
                .subscribe(result -> {
                    showToast("已添加到购物车");
                    dismissLoading();
                }, throwable -> {
                    showToast(throwable.getMessage());
                    dismissLoading();
                });
    }


    private List<GoodsBannerBean> mappingBanner(MerchantProductBean bean) {
        List<GoodsBannerBean> list = new ArrayList<>();
        if (!ObjectUtils.isEmpty(bean.merchantProdMediaList)) {
            for (int i = 0; i < bean.merchantProdMediaList.size(); i++) {
                GoodsBannerBean bannerBean = new GoodsBannerBean();
                bannerBean.id = bean.merchantProdMediaList.get(i).itemId;
                bannerBean.pictureUrl = bean.merchantProdMediaList.get(i).pictureUrl;
                bannerBean.type = bean.merchantProdMediaList.get(i).type;
                bannerBean.sortValue = bean.merchantProdMediaList.get(i).sortValue;
                bannerBean.videoUrl = bean.merchantProdMediaList.get(i).videoUrl;
                bannerBean.merchantProductId = bean.merchantProdMediaList.get(i).merchantProdId;
                bannerBean.isMainPicture = bean.merchantProdMediaList.get(i).isMainPicture;
                bannerBean.clientType = bean.merchantProdMediaList.get(i).clientType;
                bannerBean.isVideo = !TextUtils.isEmpty(bean.merchantProdMediaList.get(i).videoUrl);
                list.add(bannerBean);
            }
        }
        return list;
    }

    private List<String> mappingFeature(MerchantProductBean bean) {
        List<String> list = new ArrayList<>();
        if (!ObjectUtils.isEmpty(bean.describeList)) {
            for (int i = 0; i < bean.describeList.size(); i++) {
                if (bean.describeList.get(i).content != null) {
                    list.add(bean.describeList.get(i).content);
                }
            }
        }
        return list;
    }

}
