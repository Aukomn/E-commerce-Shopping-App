package cn.walmart.app.platform.goods.fragment;

import android.annotation.SuppressLint;
import android.util.ArrayMap;
import android.util.Log;
import android.util.Pair;

import androidx.lifecycle.MutableLiveData;

import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.List;
import java.util.Map;

import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.o2ohome.goods.bean.MerchantProductBean;
import cn.walmart.app.platform.goods.bean.AddCartReq;
import cn.walmart.app.wemother.shop.shopdetails.bean.ShopCommentBean;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

@SuppressLint("CheckResult")
public class GoodsDetailsViewModel extends BaseViewModel {
    public final MutableLiveData<MerchantProductBean> goodsDetails = new MutableLiveData<>();
    public final MutableLiveData<List<ShopCommentBean.DataBean.MpcListBean.ListObjBean>> commonList = new MutableLiveData<>();
    public final MutableLiveData<Integer> totalCount = new MutableLiveData<>();
    public final MutableLiveData<Integer> cartCount = new MutableLiveData<>();
    public final MutableLiveData<Boolean> addCartSuccess = new MutableLiveData<>();
    public final MutableLiveData<Pair<Boolean, AddCartReq.GoodsReq>> addCartGoods = new MutableLiveData<>();




    public void getCommonList(GoodsDetailFragment context, String mpId) {
        Map<String, Object> params = new ArrayMap<>();
        params.put("mainMpId", mpId);
        params.put("page", 1);
        params.put("limit", 10);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCommonList(params)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccess()) {
//                        totalCount.setValue(result.getTotal());
//                        commonList.setValue(result.getData());
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void addCart(BaseFragment context, AddCartReq params) {
//        showLoading(context.requireContext());
        RetrofitClient.getInstance()
                .getNewApiService()
                .addCart2(params)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
//                    hideLoading();

                    if (result.isSuccess()){
                        addCartSuccess.setValue(result.isSuccess());
                        addCartGoods.setValue(new Pair<>(true, params.detail));
                    }else {
                        addCartSuccess.setValue(false);
                        addCartGoods.setValue(new Pair<>(false, params.detail));
                        ToastUtil.alertCenter(context.requireContext(), result.getMessage());
                    }

                }, throwable -> {
//                    hideLoading();
                    addCartSuccess.setValue(false);
                    addCartGoods.setValue(new Pair<>(false, params.detail));
                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                });
    }

    public void getCartCount(BaseFragment context) {
        Map<String, Object> params = new ArrayMap<>();
        params.put("activityPlatform", 2);
        params.put("businessType", 1);
//        params.put("positioner", ShareInfo.getInstance().getPositioner());
        params.put("positioner", "2410170000000004-1-0");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCartCount2(params)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccess()) {
                        cartCount.setValue(result.getData());
                    }
                }, throwable -> {
                    Log.e("goods", "getCartCount--" + throwable.getMessage());
                });
    }
}
