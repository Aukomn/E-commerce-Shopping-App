package cn.walmart.app.wemother.goods.detail.viewmodel;

import android.text.TextUtils;
import android.util.ArrayMap;

import androidx.lifecycle.MutableLiveData;

import com.blankj.utilcode.util.ObjectUtils;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import cn.walmart.app.base.BaseReq;
import cn.walmart.app.base.HyperBaseViewModel;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
<<<<<<< HEAD:app/src/main/java/cn/walmart/app/detail/viewmodel/GoodsDetailViewModel.java
import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.detail.entity.EvaluateTag;
import cn.walmart.app.detail.entity.GoodsDelivery;
import cn.walmart.app.detail.entity.ReceiveCoupon;
import cn.walmart.app.detail.entity.RespCouponTag;
import cn.walmart.app.detail.entity.ReviewsData;
import cn.walmart.app.detail.entity.StandardUI;
import cn.walmart.app.detail.entity.Tuple8;
=======
import cn.walmart.app.category.CategoryProductsPriceEntity;
import cn.walmart.app.wemother.goods.detail.model.EvaluateTag;
import cn.walmart.app.wemother.goods.detail.model.GoodsDelivery;
import cn.walmart.app.wemother.goods.detail.model.ReceiveCoupon;
import cn.walmart.app.wemother.goods.detail.model.RespCouponTag;
import cn.walmart.app.wemother.goods.detail.model.ReviewsData;
import cn.walmart.app.wemother.goods.detail.model.StandardUI;
import cn.walmart.app.wemother.goods.detail.model.Tuple8;
>>>>>>> 34b7069679debb861fcd12bd365d59baff96d0cf:app/src/main/java/cn/walmart/app/wemother/goods/detail/viewmodel/GoodsDetailViewModel.java
import cn.walmart.app.event.AddCartSuccessEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.o2ohome.goods.bean.MerchantProductBean;
import cn.walmart.app.platform.goods.bean.AddCartReq;
import cn.walmart.app.platform.goods.bean.GoodsBannerBean;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class GoodsDetailViewModel extends HyperBaseViewModel {

    public final MutableLiveData<Boolean> init = new MutableLiveData<>();
    public final MutableLiveData<String> refresh = new MutableLiveData<>();

    public final MutableLiveData<StandardUI> standardUI = new MutableLiveData<>();
    public final MutableLiveData<String> standardTitle = new MutableLiveData<>();

    public final MutableLiveData<Integer> cartCount = new MutableLiveData<>();
    public final MutableLiveData<Integer> cartItemCount = new MutableLiveData<>();
    public final MutableLiveData<ArrayList<GoodsBannerBean>> bannerList = new MutableLiveData<>();
    public final MutableLiveData<MerchantProductBean.ProductVODTO> productVO = new MutableLiveData<>();
    public final MutableLiveData<MerchantProductBean.ProductInfoVODTO> productInfoVO = new MutableLiveData<>();
    public final MutableLiveData<List<MerchantProductBean.SuperscriptVO>> superscriptVO = new MutableLiveData<>();
    public final MutableLiveData<MerchantProductBean.MpRestrictVO> mpRestrictVO = new MutableLiveData<>();
    public final MutableLiveData<List<RespCouponTag>> couponTag = new MutableLiveData<>();
    public final MutableLiveData<BaseReq<ArrayList<ReviewsData>>> reviewsList = new MutableLiveData<>();
    public final MutableLiveData<ArrayList<EvaluateTag>> evaluateList = new MutableLiveData<>();
    public final MutableLiveData<List<String>> goodsFeature = new MutableLiveData<>();
    public final MutableLiveData<GoodsDelivery> goodsDelivery = new MutableLiveData<>();

    public final MutableLiveData<Integer> receiveCoupon = new MutableLiveData<>();

    public void fetchProductInfo(String productId) {
        showLoading();
        Disposable subscribe = Observable
                .zip(
                        getProductDetails(productId),
                        getCommonList(productId, 1),
                        getEvaluateTagList(productId),
                        getProductsTagList(Long.parseLong(productId)),
                        getCartCount(),
                        getCartItem(productId),
                        (item1, item2, item3, item4, item5, item6)
                                -> new Tuple8<MerchantProductBean, BaseReq<ArrayList<ReviewsData>>, ArrayList<EvaluateTag>, List<RespCouponTag>, Integer, Integer, GoodsDelivery, StandardUI>
                                (item1.getData(), item2, item3.getData(), item4.getData(), item5, item6, null, null)
                )
                .flatMap(it -> getProductsPrice(String.valueOf(it.getFirst().productVO.id))
                        .flatMap(priceItem -> {
                            if (priceItem.isSuccess() && !ObjectUtils.isEmpty(priceItem.getData())) {
                                List<CategoryProductsPriceEntity> productsPrice = priceItem.getData();
                                for (CategoryProductsPriceEntity priceEntity : productsPrice) {
                                    if (Objects.equals(it.getFirst().productVO.id, priceEntity.mpId)) {
                                        it.getFirst().productVO.price = priceEntity.salePriceWithTax;
                                        it.getFirst().productVO.marketPrice = priceEntity.marketPrice;
                                        it.getFirst().productVO.hermesPrice = priceEntity.hermesPrice;
                                        it.getFirst().productVO.hermesStockNum = priceEntity.hermesStockNum;
                                        it.getFirst().productVO.stockNum = priceEntity.stockNum;
                                        it.getFirst().productVO.hermesType = priceEntity.hermesType;
                                        it.getFirst().productVO.strikeThroughPrice = priceEntity.strikeThroughPrice;
                                    }
                                }
                                return Observable.just(it);
                            }
                            return Observable.error(new RuntimeException(priceItem.getMessage()));
                        })
                )
                .flatMap(it -> getDeliveryTime(String.valueOf(it.getFirst().productVO.storeId))
                        .flatMap(result -> {
                            if (result.isSuccess()) {
                                it.setSeventh(result.getData());
                                return Observable.just(it);
                            } else {
                                return Observable.error(new RuntimeException(result.getMessage()));
                            }
                        })
                ).flatMap(it -> {
                    if (it.getFirst().serialList == null || it.getFirst().serialList.isEmpty() || standardUI.getValue() != null) {
                        return Observable.just(it);
                    } else {
                        return getProductsPrice(String.join(",", it.getFirst().serialList.stream().map(s -> s.mpid).collect(Collectors.toList()))).flatMap(
                                priceItem -> {
                                    if (priceItem.isSuccess() && !ObjectUtils.isEmpty(priceItem.getData())) {
                                        Map<Long, CategoryProductsPriceEntity> idToDetailMap = priceItem.getData().stream()
                                                .collect(Collectors.toMap(CategoryProductsPriceEntity::getMpId, priceItems -> priceItems));
                                        it.getFirst().serialList.forEach(serial -> {
                                            CategoryProductsPriceEntity priceEntity = idToDetailMap.get(Long.parseLong(serial.mpid));
                                            if (priceEntity == null) {
                                                return;
                                            }
                                            serial.price = priceEntity.salePriceWithTax;
                                            serial.marketPrice = priceEntity.marketPrice;
                                            serial.hermesPrice = priceEntity.hermesPrice;
                                            serial.stockNum = priceEntity.stockNum.intValue();
                                        });
                                        try {
                                            StandardUI standardUI = new StandardUI();
                                            standardUI.mpId = String.valueOf(it.getFirst().productVO.id);
                                            standardUI.init(it.getFirst().serialList);
                                            it.setEighth(standardUI);
                                            return Observable.just(it);
                                        } catch (Exception e) {
                                            Timber.e(e);
                                            showToast("存在错误的无法格式化规格数据");
                                            return Observable.just(it);
                                        }
                                    }
                                    return Observable.error(new RuntimeException(priceItem.getMessage()));
                                }
                        );
                    }
                })
                .subscribe(
                        result -> {
                            if (result.getEighth() != null) {
                                standardUI.setValue(result.getEighth());
                                standardTitle.setValue(result.getEighth().getStandardBuild());
                            }
                            bannerList.setValue(mappingBanner(result.getFirst()));
                            productInfoVO.setValue(result.getFirst().productInfoVO);
                            productVO.setValue(result.getFirst().productVO);
                            couponTag.setValue(result.getFourth());
                            superscriptVO.setValue(result.getFirst().superscriptVO);
                            reviewsList.setValue(result.getSecond());
                            evaluateList.setValue(result.getThird());
                            mpRestrictVO.setValue(result.getFirst().mpRestrictVO);
                            goodsFeature.setValue(mappingFeature(result.getFirst()));
                            goodsDelivery.setValue(result.getSeventh());
                            cartCount.setValue(result.getFifth());
                            cartItemCount.setValue(result.getSixth());
                            init.setValue(true);
                            dismissLoading();
                        }, throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                            init.setValue(false);
                            dismissLoading();
                        }
                );
    }

    public void getCouponById(String couponId, int position) {
        showLoading();
        Disposable subscribe = getCouponByIdObservable(couponId)
                .subscribe(
                        result -> {
                            dismissLoading();
                            if (result != null && result.isSuccess()) {
                                showToast("领取成功");
                                if (result.getData().getCanReceive() != null) {
                                    // 已经领取成功的要去显示消费了，不用再判断是否可以领取
                                    if (result.getData().getCanReceive() == 1) {
                                        receiveCoupon.setValue(position);
                                    }

                                } else {
                                    receiveCoupon.setValue(position);
                                }
                            } else {
                                showToast("领取优惠券失败");
                            }
                        }, throwable -> {
                            Timber.e(throwable);
//                            showToast(throwable.getMessage());
                            dismissLoading();
                        }
                );
    }

    public void getCouponList(long id) {
        showLoading();
        Disposable subscribe = getProductsTagList(id).subscribe(
                result -> {
                    dismissLoading();
                    if (result.isSuccess() && result.getData() != null) {
                        couponTag.setValue(result.getData());
                    } else {
                        showToast("获取优惠券列表失败");
                    }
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
        params.put("type", "1,2,3,4,5,6,7,8,9,10");
        params.put("positioner",ShareInfo.getInstance().getPositioner());
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getProductDetails(params)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io()).flatMap(it -> {
                    if (it.isSuccess()) {
                        return Observable.just(it);
                    }
                    return Observable.error(new RuntimeException(it.getMessage()));
                });
    }

    private Observable<BaseReq<List<RespCouponTag>>> getProductsTagList(long id) {
        Map<String, Object> params = new HashMap<>();
        params.put("ids", id);
        params.put("positioner", ShareInfo.getInstance().getPositioner());
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getProductTagList(params)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .flatMap(it -> {
                    if (it.isSuccess()) {
                        return Observable.just(it);
                    }
                    return Observable.error(new RuntimeException(it.getMessage()));
                });
    }

    private Observable<BaseReq<List<CategoryProductsPriceEntity>>> getProductsPrice(String ids) {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getProductPrice(ids, ShareInfo.getInstance().getAreaCode(), ShareInfo.getInstance().getPositioner())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io()).flatMap(it -> {
                    if (it.isSuccess()) {
                        return Observable.just(it);
                    }
                    return Observable.error(new RuntimeException(it.getMessage()));
                });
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

    public Observable<BaseReq<ArrayList<ReviewsData>>> getCommonList(String goodsId, int page) {
        Map<String, Object> params = new ArrayMap<>();
        params.put("mpId", goodsId);
        params.put("commentType", 0);
        params.put("key", 0);
        params.put("page", page);
        params.put("limit", 20);
        params.put("sortBy", 0);
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getCommonList(params)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .onErrorResumeNext(it -> {
                    BaseReq<ArrayList<ReviewsData>> req = new BaseReq<>();
                    req.setCode("0");
                    req.setData(new ArrayList<>());
                    return Observable.just(req);
                })
                .flatMap(it -> {
                    if (it.isSuccess()) {
                        return Observable.just(it);
                    }
                    return Observable.error(new RuntimeException(it.getMessage()));
                });
    }

    public Observable<BaseReq<ArrayList<EvaluateTag>>> getEvaluateTagList(String goodsId) {
        Map<String, Object> params = new ArrayMap<>();
        params.put("merchantProductId", goodsId);
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getStatistics(params)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .onErrorResumeNext(it -> {
                    BaseReq<ArrayList<EvaluateTag>> req = new BaseReq<>();
                    req.setCode("0");
                    req.setData(new ArrayList<>());
                    return Observable.just(req);
                })
                .flatMap(it -> {
                    if (it.isSuccess()) {
                        it.getData().removeIf(data -> data.getCount() <= 0);
                        return Observable.just(it);
                    }
                    return Observable.error(new RuntimeException(it.getMessage()));
                });
    }

    public Observable<BaseReq<GoodsDelivery>> getDeliveryTime(String storeId) {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getDeliveryTimeNew(ShareInfo.getInstance().getPositioner(), storeId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .flatMap(it -> {
                    if (it.isSuccess()) {
                        return Observable.just(it);
                    }
                    return Observable.error(new RuntimeException(it.getMessage()));
                });
    }

    public Observable<BaseReq<ReceiveCoupon>> getCouponByIdObservable(String couponId) {
        Map<String, Object> options = new HashMap<>();
        options.put("id", couponId);
        options.put("activityPlatform", 1);
        return RetrofitClient.getInstance()
                .getNewApiService()
                .receiveCouponByIdNew(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io());
    }


    public void addCart(String goodsId, int num) {
//        showLoading();
        AddCartReq params = AddCartReq.getParams();
        params.detail = new AddCartReq.GoodsReq((productVO.getValue() != null && productVO.getValue().hermesType != null) && productVO.getValue().hermesType == 1400 ? 8 : 0, num, goodsId);
        Disposable subscribe = RetrofitClient.getInstance()
                .getNewApiService()
                .addCart2(params)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .flatMap(it -> {
                    if (it.isSuccess()) {
                        return getCartCount().doOnNext(cartCount::setValue);
                    }
                    return Observable.error(new RuntimeException(it.getMessage()));
                })
                .flatMap(it -> getCartItem(goodsId).doOnNext(cartItemCount::setValue))
                .subscribe(result -> {
                    EventBus.getDefault().post(new AddCartSuccessEvent());
//                    dismissLoading();
                }, throwable -> {
                    showToast(throwable.getMessage());
//                    dismissLoading();
                });
    }

    private ArrayList<GoodsBannerBean> mappingBanner(MerchantProductBean bean) {
        ArrayList<GoodsBannerBean> list = new ArrayList<>();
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

    private Observable<Integer> getCartItem(String id) {
        if (!AccountHelper.getInstance().isLogin()) {
            return Observable.just(0);
        }
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getCartDetail(1, 1, ShareInfo.getInstance().getPositioner(), id)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .flatMap(it -> {
                    if (it.isSuccess() && it.getData() != null && it.getData().containsKey(id) && it.getData().get(id) != null) {
                        return Observable.just(Objects.requireNonNull(it.getData().get(id)));
                    }
                    return Observable.error(new RuntimeException(it.getMessage()));
                });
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
