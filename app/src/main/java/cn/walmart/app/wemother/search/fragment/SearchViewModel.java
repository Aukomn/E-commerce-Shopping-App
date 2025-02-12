package cn.walmart.app.wemother.search.fragment;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.util.ArrayMap;

import androidx.lifecycle.MutableLiveData;

import com.blankj.utilcode.util.ObjectUtils;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemcategory.model.CategoryProductEntity;
import cn.walmart.app.wemcategory.data.CategoryProductReq;
import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.wemcategory.viewmodel.CategoryViewModel;
import cn.walmart.app.wemcategory.model.FilterEntity;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.search.bean.FuzzySearchEntity;
import cn.walmart.app.wemutil.DeviceUtil;
import cn.walmart.app.wemutil.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

@SuppressLint("CheckResult")
public class SearchViewModel extends BaseViewModel {
    public final MutableLiveData<List<FuzzySearchEntity>> fuzzyKeys = new MutableLiveData<>();
    public final MutableLiveData<List<CategoryProductEntity>> searchData = new MutableLiveData<>();
    public final MutableLiveData<List<CategoryProductEntity>> recommendedData = new MutableLiveData<>();
    public final MutableLiveData<FilterEntity.DeliveryDTO> defaultDelivery = new MutableLiveData<>();
    public final MutableLiveData<Boolean> needRefreshAllData = new MutableLiveData<>();
    public final MutableLiveData<Boolean> searchDataHasMore = new MutableLiveData<>();
    public final MutableLiveData<Boolean> recommendDataHasMore = new MutableLiveData<>();
    public final MutableLiveData<Boolean> firstPageSuccess = new MutableLiveData<>();

    // #0无数据  1有数据，可翻页
    public boolean isHaveNext;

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
            String deviceId = DeviceUtil.getDeviceId(context.getContext());
            map = params.getSearchParams(deviceId);
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .search(map)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccess()) {
                        if (result.getData().totalCount != null && result.getData().totalCount != 0) {
                            // totalCount计算
                            int showCount = params.getPageNum() * params.getPageSize();
                            result.getData().hasMore = showCount < result.getData().totalCount;
                        }
                        isHaveNext = result.getData().hasMore;
                        if (!ObjectUtils.isEmpty(result.getData().productList)) {
                            refreshProductsPrice(context, params, result.getData().productList, isLoading, isRecommended, isHaveNext);
                            return;
                        }
                        if (isLoading) {
                            hideLoading();
                        }
                        if (params.getPageNum() == 1 && !isRecommended) {
//                            ToastUtil.alertCenter(context.requireContext(), "没搜到相关数据");
                        }
                        if (isRecommended) {
                            recommendedData.setValue(new ArrayList<>());
                        } else {
                            searchData.setValue(new ArrayList<>());
                        }
                        if (isRecommended) {
                            recommendDataHasMore.setValue(isHaveNext);
                        } else {
                            searchDataHasMore.setValue(isHaveNext);
                        }
                    } else {
                        if (!isRecommended && params.getPageNum() == 1) {
                            firstPageSuccess.setValue(false);
                        }
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    if (isLoading) {
                        hideLoading();
                    }
                    if (!isRecommended && params.getPageNum() == 1) {
                        firstPageSuccess.setValue(false);
                    }
                    params.lastPage();
                });
    }

    private void refreshProductsPrice(BaseFragment context, CategoryProductReq params, List<CategoryProductEntity> list, boolean isLoading, boolean isRecommended, boolean hasMore) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProductPrice(getParams(list), ShareInfo.getInstance().getAreaCode(), ShareInfo.getInstance().getPositioner())
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (isLoading) {
                        hideLoading();
                    }

                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
                        List<CategoryProductsPriceEntity> productsPrice = result.getData();
                        for (CategoryProductEntity item : list) {
                            for (CategoryProductsPriceEntity priceEntity : productsPrice) {
                                if (Objects.equals(item.mpId, priceEntity.mpId)) {
                                    CategoryViewModel.refreshItemInfo(item, priceEntity);
                                }
                            }
                        }

                        if (isRecommended) {
                            for (CategoryProductEntity item : list) {
                                item.isRecommendedType = 1;
                            }
                            recommendedData.setValue(list);
                        } else {
                            for (CategoryProductEntity item : list) {
                                item.isRecommendedType = 0;
                            }
                            searchData.setValue(list);
                        }
                        if (hasMore) {
                            params.nextPage();
                        }
                        if (isRecommended) {
                            recommendDataHasMore.setValue(hasMore);
                        } else {
                            searchDataHasMore.setValue(hasMore);
                        }
                        if (!isRecommended && params.getPageNum() == 1) {
                            firstPageSuccess.setValue(true);
                        }
                        refreshCartItemsTagCount(context, list);
                        return;
                    }
                    ToastUtil.alertCenter(context.requireContext(), "价格更新失败");
                    if (!isRecommended && params.getPageNum() == 1) {
                        firstPageSuccess.setValue(false);
                    }
                    params.lastPage();
                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    if (isLoading) {
                        hideLoading();
                    }
                    if (!isRecommended && params.getPageNum() == 1) {
                        firstPageSuccess.setValue(false);
                    }
                    params.lastPage();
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
                    for (CategoryProductEntity entity : list) {
                        if (entity.mpId == null) {
                            continue;
                        }
                        String key = entity.mpId.toString();
                        if (cartCountMap.containsKey(key)) {
                            entity.quantityInCart = cartCountMap.get(key);
                        } else {
                            entity.quantityInCart = 0;
                        }
                    }
                    needRefreshAllData.setValue(true);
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
        getFilter(context, "");
    }

    private String searchPositionerByStoreId(String storeId) {
        for (String positioner : ShareInfo.getInstance().getPositioner().split(",")) {
            if (positioner.contains(storeId)) {
                return positioner;
            }
        }
        return ShareInfo.getInstance().getPositioner();
    }

    public void getFilter(BaseFragment context, String storeId) {
        String positioner;
        if (!TextUtils.isEmpty(storeId)) {
            positioner = searchPositionerByStoreId(storeId);
        } else {
            positioner = ShareInfo.getInstance().getPositioner();
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .getFilterList(positioner)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccess()) {
                        this.defaultDelivery.setValue(result.getData().defaultDelivery);
                    }

                }, throwable -> {
                    FilterEntity.DeliveryDTO defaultDelivery = new FilterEntity.DeliveryDTO();
                    defaultDelivery.deliveryName = "极速达";
                    defaultDelivery.deliveryCode = 1;
                    defaultDelivery.isSelected = false;
                    this.defaultDelivery.setValue(defaultDelivery);
                });
    }


}
