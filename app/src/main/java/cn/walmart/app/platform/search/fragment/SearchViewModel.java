package cn.walmart.app.platform.search.fragment;

import android.annotation.SuppressLint;
import android.util.ArrayMap;
import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.blankj.utilcode.util.ObjectUtils;
import com.google.gson.Gson;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.base.BaseReq;
import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryProductEntity;
import cn.walmart.app.category.CategoryProductReq;
import cn.walmart.app.category.CategoryProductsPriceEntity;
import cn.walmart.app.category.FilterEntity;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.platform.search.bean.FuzzySearchEntity;
import cn.walmart.app.utils.ToastUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

@SuppressLint("CheckResult")
public class SearchViewModel extends BaseViewModel {
    public final MutableLiveData<List<FuzzySearchEntity>> fuzzyKeys = new MutableLiveData<>();
    public final MutableLiveData<List<CategoryProductEntity>> searchData = new MutableLiveData<>();
    public final MutableLiveData<List<CategoryProductEntity>> recommendedData = new MutableLiveData<>();
    public final MutableLiveData<List<FilterEntity.DeliveryDTO>> filterData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> cartCountUpdated = new MutableLiveData<>();


    public void fuzzySearch(BaseFragment context, String key) {
        Map<String, Object> params = new ArrayMap<>();
        params.put("keyword", key);
        params.put("pageType", 2);
        params.put("suggestType", 0);
        RetrofitClient.getInstance()
                .getNewApiService()
                .fuzzySearch(params)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccess()) {
                        fuzzyKeys.setValue(result.getData());
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void search(BaseFragment context, CategoryProductReq params, boolean isLoading, boolean isRecommended) {
        if (isLoading) {
            showLoading(context.requireContext());
        }

        Map<String, Object> map;
        if (isRecommended) {
            map = params.getRecommendedParams();
        } else {
            map = params.getSearchParams();
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .search(map)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccess()) {
                        if (!ObjectUtils.isEmpty(result.getData().productList)) {
                            refreshProductsPrice(context, params, result.getData().productList, isLoading, isRecommended);
                            return;
                        }
                        if (params.getPageNum() == 1 && !isRecommended) {
                            ToastUtil.alertCenter(context.requireContext(), "没搜到相关数据");
                        }
                        if (isRecommended) {
                            recommendedData.setValue(new ArrayList<>());
                        } else {
                            searchData.setValue(new ArrayList<>());
                        }
                        if (isLoading) {
                            hideLoading();
                        }
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    if (isLoading) {
                        hideLoading();
                    }
                    params.lastPage();
//                    if (isRecommended) {
//                        recommendedData.setValue(new ArrayList<>());
//                    } else {
//                        searchData.setValue(new ArrayList<>());
//                    }
                });
    }

    private void refreshProductsPrice(BaseFragment context, CategoryProductReq params, List<CategoryProductEntity> list, boolean isLoading, boolean isRecommended) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProductPrice(getParams(list), ShareInfo.getInstance().getAreaCode(), ShareInfo.getInstance().getPositioner())
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
                        List<CategoryProductsPriceEntity> productsPrice = result.getData();
                        for (CategoryProductEntity item : list) {
                            for (CategoryProductsPriceEntity priceEntity : productsPrice) {
                                if (Objects.equals(item.mpId, priceEntity.mpId)) {
                                    item.salePriceWithTax = priceEntity.salePriceWithTax;
                                    item.marketPrice = priceEntity.marketPrice;
//                                    item.minPrice = priceEntity.livePrice;
                                    item.stockNum = priceEntity.stockNum;
                                }
                            }
                        }
                        refreshCartItemsTagCount(context, list, isLoading, isRecommended);
                        return;
                    }
                    refreshCartItemsTagCount(context, list, isLoading, isRecommended);
                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    if (isLoading) {
                        hideLoading();
                    }
                    params.lastPage();
//                    refreshCartItemsTagCount(context, list, isLoading, isRecommended);
                });
    }

    private void refreshCartItemsTagCount(BaseFragment context, List<CategoryProductEntity> list, boolean isLoading, boolean isRecommended) {
        if (!AccountHelper.getInstance().isLogin()) {
            if (isRecommended) {
                recommendedData.setValue(list);
            } else {
                searchData.setValue(list);
            }
            if (isLoading) {
                hideLoading();
            }
            return;
        }
        StringBuilder ids = new StringBuilder();
        for (int i = 0, len = list.size(); i < len; i++) {
            CategoryProductEntity entity = list.get(i);
            if (i != 0) {
                ids.append(",");
            }
            ids.append(entity.mpId);
        }
        String storePositions = ShareInfo.getInstance().getPositioner();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCartDetail(1, 1, storePositions, ids.toString())
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (isLoading) {
                        hideLoading();
                    }
                    Map<String, Integer> cartCountMap = result.getData();
                    if (result.isSuccess() && !cartCountMap.isEmpty()) {
                        for (CategoryProductEntity entity : list) {
                            String key = entity.mpId.toString();
                            if (cartCountMap.containsKey(key)) {
                                entity.quantityInCart = cartCountMap.get(key);
                            }
                        }
                        if (isRecommended) {
                            recommendedData.setValue(list);
                        } else {
                            searchData.setValue(list);
                        }
                        return;
                    }
                    if (isRecommended) {
                        recommendedData.setValue(list);
                    } else {
                        searchData.setValue(list);
                    }
                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    if (isLoading) {
                        hideLoading();
                    }
                    if (isRecommended) {
                        recommendedData.setValue(list);
                    } else {
                        searchData.setValue(list);
                    }
                });
    }

    public void refreshCartItemsTagCount(BaseFragment context, List<CategoryProductEntity> list) {
        if (!AccountHelper.getInstance().isLogin()) {
            return;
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
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCartDetail(1, 1, storePositions, ids.toString())
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    Map<String, Integer> cartCountMap = result.getData();
                    if (result.isSuccess() && !cartCountMap.isEmpty()) {
                        for (CategoryProductEntity entity : list) {
                            if (entity.mpId == null) {
                                continue;
                            }
                            String key = entity.mpId.toString();
                            if (cartCountMap.containsKey(key)) {
                                entity.quantityInCart = cartCountMap.get(key);
                            }
                        }
                        cartCountUpdated.setValue(true);
                    }
                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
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

    public void getFilter(BaseFragment context) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getFilterList()
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccess()) {
                        this.filterData.setValue(result.getData().deliveryFilterCriteria);
                    }

                }, throwable -> {
                    this.filterData.setValue(new ArrayList<>());
                });
    }


}
