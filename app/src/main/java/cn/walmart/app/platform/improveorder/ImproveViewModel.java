package cn.walmart.app.platform.improveorder;

import android.annotation.SuppressLint;

import androidx.lifecycle.MutableLiveData;

import com.blankj.utilcode.util.ObjectUtils;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.category.CategoryProductEntity;
import cn.walmart.app.category.CategoryProductReq;
import cn.walmart.app.utils.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

@SuppressLint("CheckResult")
public class ImproveViewModel extends BaseViewModel {

    public final MutableLiveData<List<CategoryProductEntity>> improveItemList = new MutableLiveData<>();

    public void getImproveData(BaseFragment context, CategoryProductReq params, String promotionId, boolean isLoading) {
        if (isLoading) {
            showLoading(context.requireContext());
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .search(params.getImproveParams(promotionId))
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccess()) {
                        if (!ObjectUtils.isEmpty(result.getData().productList)) {
                            return;
                        }
                        if (params.getPageNum() == 1) {
                            ToastUtil.alertCenter(context.requireContext(), "没搜到相关数据");
                        }
                        improveItemList.setValue(new ArrayList<>());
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
                });
    }
}
