package com.yijiago.ecstore.category;

import android.annotation.SuppressLint;
import android.net.Uri;
import android.util.ArrayMap;
import android.util.Log;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.blankj.utilcode.util.GsonUtils;
import com.blankj.utilcode.util.ObjectUtils;
import com.google.gson.reflect.TypeToken;
import com.helipay.sdk.minipay.fastjson.JSON;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.base.BaseReq;
import com.yijiago.ecstore.base.BaseViewModel;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.utils.ToastUtil;

import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import io.reactivex.Observable;
import io.reactivex.ObservableSource;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import retrofit2.http.Url;

@SuppressLint("CheckResult")
public class CategoryViewModel extends BaseViewModel {
    public final MutableLiveData<CategoryEntity> categoryData = new MutableLiveData<>();
    public final MutableLiveData<SecondaryCategoryEntity> secondaryCategory = new MutableLiveData<>();
    public final MutableLiveData<List<CategoryProductEntity>> categoryProduct = new MutableLiveData<>();
    public final MutableLiveData<Boolean> refreshOrLoadMore = new MutableLiveData<>();
    public final MutableLiveData<List<FilterEntity.DeliveryDTO>> filterData = new MutableLiveData<>();

    public void getCateList(BaseFragment context) {
        showLoading(context.requireContext());
        Map<String, Object> params = new ArrayMap<>();
        params.put("type", 1);
        params.put("pageType", 1);
        params.put("deliveryType", 1); //1: 极速达 2: 半日达 3: 全城配 4: 全球购
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCategoryList(params)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    categoryData.setValue(result.getData());

                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    hideLoading();
                });
    }

    public void getNextLevelCateList(BaseFragment context, Long cateId) {
        Map<String, Object> params = new ArrayMap<>();
        params.put("navCategoryIds", cateId);
        params.put("preview", 0);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getNextLevelCategoryList(params)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccess() && result.getData() != null || result.getData().containsKey(String.valueOf(cateId))) {
                        String str = result.getData().get(String.valueOf(cateId));
                        SecondaryCategoryEntity entity = GsonUtils.fromJson(str, SecondaryCategoryEntity.class);
                        secondaryCategory.postValue(entity);
                        return;
                    }
                    secondaryCategory.postValue(null);

                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    hideLoading();
                    secondaryCategory.postValue(null);
                });
    }

    public void getItemCateData(BaseFragment context, CategoryProductReq body) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProducts(body.getParams())
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (!ObjectUtils.isEmpty(result) && result.getData().containsKey(body.getNavCategoryIds())) {
                        String str = result.getData().get(body.getNavCategoryIds());
                        CategoryProductResp resp = GsonUtils.fromJson(str, CategoryProductResp.class);
//                        TODO待替换
//                        List<CategoryProductEntity> list = GsonUtils.fromJson(str, new TypeToken<List<CategoryProductEntity>>() {
//                        }.getType());
                        getProductsPrice(context, resp.dataList);
                    }
                    categoryProduct.postValue(new ArrayList<>());
                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    hideLoading();
                    categoryProduct.postValue(new ArrayList<>());
                });
    }

    private void getProductsPrice(BaseFragment context, List<CategoryProductEntity> list) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProductPrice(getParams(list))
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
                        List<CategoryProductsPriceEntity> productsPrice = result.getData();
                        for (CategoryProductEntity item : list) {
                            for (CategoryProductsPriceEntity priceEntity : productsPrice) {
                                if (Objects.equals(item.mpId, priceEntity.mpId)) {
                                    item.price = priceEntity.salePriceWithTax;
                                    item.marketPrice = priceEntity.marketPrice;
                                    item.minPrice = priceEntity.livePrice;
                                    item.stockNum = priceEntity.stockNum;
                                }
                            }
                        }
                        categoryProduct.setValue(list);
                    }
                    refreshOrLoadMore.setValue(true);
                    hideLoading();
                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    hideLoading();
                    categoryProduct.setValue(list);
                    refreshOrLoadMore.setValue(true);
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
                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
                        this.filterData.setValue(result.getData().deliveryFilterCriteria);
                    }

                }, throwable -> {
                    this.filterData.setValue(new ArrayList<>());
                });
    }
}