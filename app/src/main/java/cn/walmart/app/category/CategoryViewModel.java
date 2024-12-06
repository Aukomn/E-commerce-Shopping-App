package cn.walmart.app.category;

import android.annotation.SuppressLint;
import android.util.ArrayMap;
import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.blankj.utilcode.util.GsonUtils;
import com.blankj.utilcode.util.ObjectUtils;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.platform.goods.bean.AddCartReq;
import cn.walmart.app.utils.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

@SuppressLint("CheckResult")
public class CategoryViewModel extends BaseViewModel {
    public final MutableLiveData<CategoryEntity> categoryData = new MutableLiveData<>();
    public final MutableLiveData<SecondaryCategoryEntity> secondaryCategory = new MutableLiveData<>();
    public final MutableLiveData<List<CategoryProductEntity>> categoryProduct = new MutableLiveData<>();
    public final MutableLiveData<Boolean> refreshOrLoadMore = new MutableLiveData<>();
    public final MutableLiveData<List<FilterEntity.DeliveryDTO>> filterData = new MutableLiveData<>();

    public final MutableLiveData<Boolean> addCartSuccess = new MutableLiveData<>();
//    public final MutableLiveData<Integer> cartCount = new MutableLiveData<>();

    public void getCateList(BaseFragment context) { //获取分类列表
        showLoading(context.requireContext());
        Map<String, Object> params = new ArrayMap<>();
        params.put("type", 1);
        params.put("pageType", 1);
//        params.put("deliveryType", Arrays.asList(1,2,3,4)); //1: 极速达 2: 准时达 3: 全城配 4: 全球购
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCategoryList(params)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    categoryData.setValue(result.getData());
                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    hideLoading();
                });
    }

    public void getNextLevelCateList(BaseFragment context, Long cateId) {
        Map<String, Object> params = new ArrayMap<>();
        params.put("navCategoryIds", cateId);
        params.put("preview", 1);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getNextLevelCategoryList(params)//二级目录
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccess() && result.getData() != null
                            || result.getData().containsKey(String.valueOf(cateId))) {

                        String str = result.getData().get(String.valueOf(cateId));
                        SecondaryCategoryEntity entity = GsonUtils.fromJson(str, SecondaryCategoryEntity.class);
                        for (SecondaryCategoryEntity child : entity.getChildren()) {
                            child.setSelected(false);
                        }

                        SecondaryCategoryEntity recommend = new SecondaryCategoryEntity();
                        recommend.setSelected(true);
                        recommend.setName("为您推荐");

                        entity.getChildren().add(0, recommend);

                        secondaryCategory.postValue(entity);
                    } else {
                        secondaryCategory.postValue(null);
                    }

                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    hideLoading();
                    secondaryCategory.postValue(null);
                });
    }

    public void getProducts(BaseFragment context, CategoryProductReq body) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProducts(body.getParams())
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccess()) {
                        if (!ObjectUtils.isEmpty(result) && result.getData().containsKey(body.getNavCategoryIds())) {
                            String str = result.getData().get(body.getNavCategoryIds());
                            CategoryProductResp resp = GsonUtils.fromJson(str, CategoryProductResp.class);
                            if (resp.dataList.isEmpty()) {
                                categoryProduct.postValue(Collections.emptyList());
                            } else {
                                getProductsPrice(context, resp.dataList);
                            }
                        } else {
                            categoryProduct.postValue(Collections.emptyList());
                        }
                    } else {
                        categoryProduct.postValue(null);
                    }

                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    hideLoading();
                    categoryProduct.postValue(null);
                });
    }

    private void getProductsPrice(BaseFragment context, List<CategoryProductEntity> list) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProductPrice(getParams(list), ShareInfo.getInstance().getAreaCode(),
                        ShareInfo.getInstance().getPositioner())
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
                        List<CategoryProductsPriceEntity> productsPrice = result.getData();
                        for (CategoryProductEntity item : list) {
                            for (CategoryProductsPriceEntity priceEntity : productsPrice) {
                                if (Objects.equals(item.mpId, priceEntity.mpId)) {
                                    item.salePriceWithoutTax = priceEntity.salePriceWithoutTax;
                                    item.salePriceWithTax = priceEntity.salePriceWithTax;
                                    item.marketPrice = priceEntity.marketPrice;
                                    item.hermesPrice = priceEntity.hermesPrice;
                                    item.memberPrice = priceEntity.memberPrice;
                                    item.unit = priceEntity.unit;

                                    item.stockNum = priceEntity.stockNum;
                                    item.hermesPriceTag = priceEntity.hermesPriceTag;
                                    item.hermesType = priceEntity.hermesType;
                                    item.optionTagList = priceEntity.optionTagList;
                                    item.couponTagList = priceEntity.couponTagList;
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


    public void getFilter(BaseFragment context) {  //筛选列表
        RetrofitClient.getInstance()
                .getNewApiService()
                .getFilterList()
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
                        filterData.setValue(result.getData().deliveryFilterCriteria);
                    }

                }, throwable -> filterData.setValue(new ArrayList<>()));
    }

    public void addCart(BaseFragment context, String goodsId, int num) {
        showLoading(context.requireContext());

        AddCartReq params = AddCartReq.getParams();
        params.detail = new AddCartReq.GoodsReq(0, num, goodsId);
        Disposable subscribe = RetrofitClient.getInstance()
                .getNewApiService()
                .addCart2(params)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    ToastUtil.alertCenter(context.requireContext(), "已添加到购物车");
                    addCartSuccess.setValue(result.isSuccess());
                    hideLoading();
                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    addCartSuccess.setValue(false);
                    hideLoading();
                });
    }
//
//    public void getCartCount(BaseFragment context) {
//        Map<String, Object> params = new ArrayMap<>();
//        params.put("activityPlatform", 2);
//        params.put("businessType", 1);
////        params.put("positioner", ShareInfo.getInstance().getPositioner());
//        params.put("positioner", "2410170000000004-1-0");
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .getCartCount2(params)
//                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    if (result.isSuccess()) {
//                        cartCount.setValue(result.getData());
//                    }
//                }, throwable -> {
//                    Log.e("goods", "getCartCount--" + throwable.getMessage());
//                });
//    }
}