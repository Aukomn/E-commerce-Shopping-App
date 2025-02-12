package cn.walmart.app.wemcategory.viewmodel;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.Log;
import android.util.Pair;

import androidx.lifecycle.MutableLiveData;

import com.blankj.utilcode.util.GsonUtils;
import com.blankj.utilcode.util.ObjectUtils;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import cn.walmart.app.base.BaseReq;
import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemcategory.model.CategoryEntity;
import cn.walmart.app.wemcategory.model.CategoryProductEntity;
import cn.walmart.app.wemcategory.data.CategoryProductReq;
import cn.walmart.app.wemcategory.data.CategoryProductResp;
import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.wemcategory.model.SecondaryCategoryEntity;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemutil.LogUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemwidget.GoodsListItemBean;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

@SuppressLint("CheckResult")
public class CategoryViewModel extends BaseViewModel {
    public final MutableLiveData<CategoryEntity> categoryData = new MutableLiveData<>();
    public final MutableLiveData<SecondaryCategoryEntity> secondaryCategory = new MutableLiveData<>();
    public final MutableLiveData<List<CategoryProductEntity>> categoryProduct = new MutableLiveData<>();
    public final MutableLiveData<Boolean> refreshOrLoadMore = new MutableLiveData<>();
    public final MutableLiveData<String> cartCount = new MutableLiveData<String>();
    public final MutableLiveData<Map<String,Integer>> cartGoodsCount = new MutableLiveData();

    // #0无数据  1有数据，可翻页
    public int isHaveNext = 0;
    // #0当前列表   1新的标签
    public int isNewProduct = 0;
    public String sequenceId = "";

    public void getCateList(BaseFragment context) { //获取分类列表
        if (TextUtils.isEmpty(ShareInfo.getInstance().getPositioner())) {
            categoryData.postValue(new CategoryEntity());
            return;
        }
//        showLoading(context.requireContext());
        Map<String, Object> params = new ArrayMap<>();
        params.put("type", 1);
        params.put("pageType", 1);
        params.put("positioner", StringUtil.isEmpty(ShareInfo.getInstance().getPositioner()) ? "" : ShareInfo.getInstance().getPositioner());
//        params.put("deliveryType", Arrays.asList(1,2,3,4)); //1: 极速达 2: 准时达 3: 全城配 4: 全球购
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCategoryList(params)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    categoryData.setValue(result.getData());
                }, throwable -> {
//                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    hideLoading();
                });
    }

    public void getNextLevelCateList(BaseFragment context, Long cateId) {
        Map<String, Object> params = new ArrayMap<>();
        params.put("navCategoryIds", cateId);
        params.put("preview", 1);
        params.put("positioner", StringUtil.isEmpty(ShareInfo.getInstance().getPositioner()) ? "" : ShareInfo.getInstance().getPositioner());
        RetrofitClient.getInstance()
                .getNewApiService()
                .getNextLevelCategoryList(params)//二级目录
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccess() && result.getData() != null
                            || result.getData().containsKey(String.valueOf(cateId))) {

                        String str = result.getData().get(String.valueOf(cateId));
                        SecondaryCategoryEntity entity = GsonUtils.fromJson(str, SecondaryCategoryEntity.class);

                        if (entity != null && entity.getChildren() != null) {
                            for (SecondaryCategoryEntity child : entity.getChildren()) {
                                child.setSelected(false);
                            }
                        } else {
                            entity = new SecondaryCategoryEntity();
                            List<SecondaryCategoryEntity> child = new ArrayList();
                            entity.setChildren(child);
                        }

                        SecondaryCategoryEntity recommend = new SecondaryCategoryEntity();
                        recommend.setSelected(true);
                        recommend.setName("精选推荐");

                        entity.getChildren().add(0, recommend);

                        secondaryCategory.postValue(entity);
                    } else {
                        secondaryCategory.postValue(null);
                    }

                }, throwable -> {
//                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    hideLoading();
                    secondaryCategory.postValue(null);
                });
    }

    public void getProducts(BaseFragment context, CategoryProductReq body) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProducts(body.getParams())
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    if (result.isSuccess()) {
                        if (!ObjectUtils.isEmpty(result) && result.getData().containsKey(body.getNavCategoryIds())) {
                            String str = result.getData().get(body.getNavCategoryIds());
                            CategoryProductResp resp = GsonUtils.fromJson(str, CategoryProductResp.class);

                            if (isNewProduct == 1) {
                                if (resp.dataList != null && resp.dataList.size() > 0) {
                                    getPriceAndCartQuantity(context, null, resp.dataList);
                                } else {
                                    categoryProduct.postValue(null);
                                    refreshOrLoadMore.setValue(true);
                                }
                            } else {
                                if (resp.dataList != null && resp.dataList.size() > 0) {
                                    List<CategoryProductEntity> list = categoryProduct.getValue();
//                                    list.addAll(resp.dataList);
                                    getPriceAndCartQuantity(context, list, resp.dataList);
                                } else {
                                    refreshOrLoadMore.setValue(true);
                                }
                            }
                            isHaveNext = resp.isHaveNext;
                            sequenceId = StringUtil.isEmpty(resp.sequenceId) ? "" : resp.sequenceId.equals("empty") ? "" : resp.sequenceId;

                        } else {
                            if (isNewProduct == 1) {
                                categoryProduct.postValue(null);
                            }
                            refreshOrLoadMore.setValue(true);
                        }
                    } else {
                        if (isNewProduct == 1) {
                            categoryProduct.postValue(null);
                        }
                        refreshOrLoadMore.setValue(true);
                    }

                }, throwable -> {
//                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    hideLoading();
                    categoryProduct.postValue(null);
                });
    }

//    private void getProductsPrice(BaseFragment context, List<CategoryProductEntity> list) {
//        Disposable subscribe = RetrofitClient.getInstance()
//                .getNewApiService()
//                .getProductPrice(getParams(list), ShareInfo.getInstance().getAreaCode(),
//                        ShareInfo.getInstance().getPositioner())
//                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .timeout(5, TimeUnit.SECONDS)
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribeOn(Schedulers.io())
//                .subscribe(result -> {
//                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
//                        List<CategoryProductsPriceEntity> productsPrice = result.getData();
//                        for (CategoryProductEntity item : list) {
//                            for (CategoryProductsPriceEntity priceEntity : productsPrice) {
//                                if (Objects.equals(item.mpId, priceEntity.mpId)) {
//                                    item.salePriceWithoutTax = priceEntity.salePriceWithoutTax;
//                                    item.salePriceWithTax = priceEntity.salePriceWithTax;
//                                    item.marketPrice = priceEntity.marketPrice;
//                                    item.hermesPrice = priceEntity.hermesPrice;
//                                    item.memberPrice = priceEntity.memberPrice;
//                                    item.unit = priceEntity.unit;
//
//                                    item.stockNum = priceEntity.stockNum;
//                                    item.hermesPriceTag = priceEntity.hermesPriceTag;
//                                    item.hermesType = priceEntity.hermesType;
//                                    item.optionTagList = priceEntity.optionTagList;
//                                    item.couponTagList = priceEntity.couponTagList;
//                                }
//                            }
//                        }
//                        categoryProduct.setValue(list);
//                    }
//                    refreshOrLoadMore.setValue(true);
//                    hideLoading();
//                }, throwable -> {
//                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
//                    hideLoading();
//                    categoryProduct.setValue(list);
//                    refreshOrLoadMore.setValue(true);
//                });
//    }

    private void getPriceAndCartQuantity(BaseFragment context, List<CategoryProductEntity> oldlist, List<CategoryProductEntity> list) {
        Disposable subscribe = Observable.zip(
                getPrices(context, list), getCartItemQuantity(context, list),
                (pricesResponse, quantityResponse) -> new Pair<>(pricesResponse.getData(), quantityResponse.getData())
        ).subscribe(it -> {
            List<CategoryProductsPriceEntity> prices = it.first;
            if (ObjectUtils.isNotEmpty(prices)) {
                for (CategoryProductEntity item : list) {
                    for (CategoryProductsPriceEntity priceEntity : prices) {
                        if (Objects.equals(item.mpId, priceEntity.mpId)) {
                            refreshItemInfo(item, priceEntity);
                        }
                    }
                }
            }

            Map<String, Integer> quantityMap = it.second;
            for (CategoryProductEntity entity : list) {
                if (entity.mpId == null) {
                    continue;
                }
                String key = entity.mpId.toString();
                if (quantityMap.containsKey(key)) {
                    entity.quantityInCart = quantityMap.get(key);
                } else {
                    entity.quantityInCart = 0;
                }
            }
            if (oldlist != null && oldlist.size() >= 0) {
                oldlist.addAll(list);
                categoryProduct.setValue(oldlist);
            } else {
                categoryProduct.setValue(list);
            }
            refreshOrLoadMore.setValue(true);
            hideLoading();

        }, throwable -> {
//            ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
            hideLoading();
            categoryProduct.setValue(list);
            refreshOrLoadMore.setValue(true);
        });
    }

    public static void refreshItemInfo(CategoryProductEntity item, CategoryProductsPriceEntity priceEntity) {
        item.salePriceWithoutTax = priceEntity.salePriceWithoutTax;
        item.salePriceWithTax = priceEntity.salePriceWithTax;
        item.marketPrice = priceEntity.marketPrice;
        item.hermesPrice = priceEntity.hermesPrice;
        item.memberPrice = priceEntity.memberPrice;
        item.strikeThroughPrice = priceEntity.strikeThroughPrice;
        item.unit = priceEntity.unit;

        item.stockNum = priceEntity.stockNum;
        item.hermesPriceTag = priceEntity.hermesPriceTag;
        item.hermesType = priceEntity.hermesType;
        item.optionTagList = priceEntity.optionTagList;
        item.couponTagList = priceEntity.couponTagList;
    }

    private Observable<BaseReq<List<CategoryProductsPriceEntity>>> getPrices(BaseFragment context, List<CategoryProductEntity> list) {
        return RetrofitClient.getInstance()
                .getNewApiService()
                .getProductPrice(getParams(list), ShareInfo.getInstance().getAreaCode(),
                        ShareInfo.getInstance().getPositioner())
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .flatMap(it -> {
                    if (it.isSuccess()) {
                        return Observable.just(it);
                    }
                    return Observable.error(new RuntimeException(it.getMessage()));
                });
    }

    private Observable<BaseReq<Map<String, Integer>>> getCartItemQuantity(BaseFragment context, List<CategoryProductEntity> list) {
        if (!AccountHelper.getInstance().isLogin()) {
            BaseReq<Map<String, Integer>> response = new BaseReq<>();
            response.setSuccess(true);
            response.setData(new HashMap<>());
            return Observable.just(response);
        }

        StringBuilder ids = new StringBuilder();
        for (int i = 0, len = list.size(); i < len; i++) {
            CategoryProductEntity entity = list.get(i);
            if (entity.mpId == null) {
                continue;
            }
            if (i != 0) {
                ids.append(",");
            }
            ids.append(entity.mpId);
        }

        String storePositions = ShareInfo.getInstance().getPositioner();

        return RetrofitClient.getInstance()
                .getNewApiService()
                .getCartDetail(1, 1, storePositions, ids.toString())
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .flatMap(it -> {
                    if (it.isSuccess()) {
                        return Observable.just(it);
                    }

                    return Observable.error(new RuntimeException(it.getMessage()));
                });
    }

    private String getParams(List<CategoryProductEntity> list) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i == 0) {
                builder.append(list.get(i).mpId);
            } else {
                builder.append("ids").append("=").append(list.get(i).mpId);
            }
            if (i < list.size() - 1) {
                builder.append("&");
            }
        }

        return builder.toString();
    }

//    public void addCart(BaseFragment context, String goodsId, int num) {
//        AddCartReq params = AddCartReq.getParams();
//        params.detail = new AddCartReq.GoodsReq(0, num, goodsId);
//        Disposable subscribe = RetrofitClient.getInstance()
//                .getNewApiService()
//                .addCart2(params)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    addCartSuccess.setValue(result.isSuccess());
//                }, throwable -> {
//                    addCartSuccess.setValue(false);
//                });
//    }

    /**
     * 更新底部导航栏购物车数量角标
     */
    public void updateCartCount() {

        Log.v("dsaaaaa", "updateCartCount==");
        Map<String, Object> params = new ArrayMap<>();
        params.put("activityPlatform", 1);
        params.put("businessType", 1);
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null || positioner.isEmpty()) {
            positioner = "";
        }
        params.put("positioner", positioner);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCartCount2(params)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    Log.v("dsaaaaa", "updateCartCount11==");
                    if (result.isSuccess()) {
                        int count = result.getData();
                        cartCount.setValue(String.valueOf(count));
                        AccountHelper.getInstance().getShopcart().setCount(count);
                    }
                }, throwable -> {
                    Log.v("dsaaaaa", "updateCartCount222==");
                    Log.v("url", "/frontier-trade-web/frontapi/cart/count/get");
                    Log.e("goods", "getCartCount--" + throwable.getMessage());
                });

    }
    @SuppressLint("CheckResult")
    public void getGoodsCount(BaseFragment context,String ids) {
        if (!AccountHelper.getInstance().isLogin()){
            return;
        }
        String storePositions = ShareInfo.getInstance().getPositioner();
        try {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .getCartDetail(1, 1, storePositions, ids)
                    .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        if (result == null || result.getData() == null) {
                            LogUtils.d("分类页", "getGoodsCount empty");
                            return;
                        }
                        if (result.isSuccess()){
                            Map<String, Integer> cartCountMap = result.getData();
                            cartGoodsCount.postValue(cartCountMap);
                        }
                    }, throwable -> {
                        Log.e("分类页", "获取购物车加购数量失败");
                    });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}