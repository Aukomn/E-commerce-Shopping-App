package cn.walmart.app.platform.improveorder;

import android.annotation.SuppressLint;
import android.util.ArrayMap;

import androidx.lifecycle.MutableLiveData;

import com.blankj.utilcode.util.ObjectUtils;
import com.helipay.sdk.minipay.fastjson.JSON;
import com.helipay.sdk.minipay.fastjson.JSONObject;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryProductEntity;
import cn.walmart.app.category.CategoryProductReq;
import cn.walmart.app.category.CategoryProductsPriceEntity;
import cn.walmart.app.search.DataMaker;
import cn.walmart.app.utils.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

@SuppressLint("CheckResult")
public class ImproveViewModel extends BaseViewModel {

    public final MutableLiveData<List<CategoryProductEntity>> improveItemList = new MutableLiveData<>();
    public final MutableLiveData<Boolean> loadDataHasMore = new MutableLiveData<>();
    public final MutableLiveData<Boolean> firstPageSuccess = new MutableLiveData<>();
    public final MutableLiveData<ImproveEntity> improveEntity = new MutableLiveData<>();

    public void getImproveData(BaseFragment context, CategoryProductReq params, boolean isLoading) {
        if (isLoading) {
            showLoading(context.requireContext());
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .search(params.getImproveParams())
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccess()) {
                        if (result.getData().totalCount != null && result.getData().totalCount != 0) {
                            // totalCount计算
                            int showCount = params.getPageNum() * params.getPageSize();
                            if (showCount >= result.getData().totalCount) {
                                result.getData().hasMore = false;
                            } else {
                                result.getData().hasMore = true;
                            }
                        }
                        boolean hasMore = result.getData().hasMore;
                        if (!ObjectUtils.isEmpty(result.getData().productList)) {
                            refreshProductsPrice(context, params, result.getData().productList, isLoading, hasMore);
                            return;
                        }
                        if (isLoading) {
                            hideLoading();
                        }
                        if (params.getPageNum() == 1) {
                            ToastUtil.alertCenter(context.requireContext(), "没搜到相关数据");
                        }
                        improveItemList.setValue(new ArrayList<>());
                        loadDataHasMore.setValue(hasMore);
                    } else {
                        if (params.getPageNum() == 1) {
                            firstPageSuccess.setValue(false);
                        }
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    if (isLoading) {
                        hideLoading();
                    }
                    if (params.getPageNum() == 1) {
                        firstPageSuccess.setValue(false);
                    }
                    params.lastPage();
                });
    }

    public void getImproveEntityPromotion(BaseFragment context, String promotionId, String promotionType, boolean isLoading) {
        if (isLoading) {
            showLoading(context.requireContext());
        }
        Map<String, Object> params = new ArrayMap<>();
        params.put("businessType", 1);// 购物车类型 1-普通购物车，2-社区团购购物车，3-扫码购，4-零售pos，5-进店模式
        params.put("activityPlatform", 1);
        params.put("areaCode", ShareInfo.getInstance().getAreaCode());
        params.put("positioner", ShareInfo.getInstance().getPositioner());
        params.put("promotionId", promotionId);
        params.put("promotionType", promotionType);

        RetrofitClient.getInstance()
                .getNewApiService()
                .getImprovePromotionInfo(params)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccess()) {
                        if (result.getData() != null) {
                            JSONObject jsonObject = JSON.parseObject(result.getData());
                            ImproveEntity entity = new ImproveEntity();
                            entity.tag = jsonObject.getString("tag");
                            entity.tagDesc = jsonObject.getString("tips");
                            improveEntity.setValue(entity);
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
                });
    }

    public void getImproveEntityDeliverFee(BaseFragment context, String storeId, boolean isLoading) {
        if (isLoading) {
            showLoading(context.requireContext());
        }
        Map<String, Object> params = new ArrayMap<>();
        params.put("businessType", 1);// 购物车类型 1-普通购物车，2-社区团购购物车，3-扫码购，4-零售pos，5-进店模式
        params.put("activityPlatform", 1);
        params.put("areaCode", ShareInfo.getInstance().getAreaCode());
        params.put("positioner", ShareInfo.getInstance().getPositioner());
        params.put("storeId", storeId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .getImproveDeliverInfo(params)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccess()) {
                        if (result.getData() != null) {
                            JSONObject jsonObject = JSON.parseObject(result.getData());
                            ImproveEntity entity = new ImproveEntity();
                            entity.tag = jsonObject.getString("freightTag");
                            entity.tagDesc = jsonObject.getString("freightDesc");
                            entity.deliverAmount = jsonObject.getDouble("freight");
                            improveEntity.setValue(entity);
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
                });
    }

    private void refreshProductsPrice(BaseFragment context, CategoryProductReq params, List<CategoryProductEntity> list, boolean isLoading, boolean hasMore) {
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
                                    item.salePriceWithTax = priceEntity.salePriceWithTax;
                                    item.marketPrice = priceEntity.marketPrice;
//                                    item.minPrice = priceEntity.livePrice;
                                    item.stockNum = priceEntity.stockNum;
                                }
                            }
                        }
                        improveItemList.setValue(list);
                        loadDataHasMore.setValue(hasMore);
                        if (params.getPageNum() == 1) {
                            firstPageSuccess.setValue(true);
                        }
                        return;
                    }
                    ToastUtil.alertCenter(context.requireContext(), "刷新价格失败！");
                    if (params.getPageNum() == 1) {
                        firstPageSuccess.setValue(false);
                    }
                    params.lastPage();
                }, throwable -> {
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                    if (isLoading) {
                        hideLoading();
                    }
                    if (params.getPageNum() == 1) {
                        firstPageSuccess.setValue(false);
                    }
                    params.lastPage();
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
}
