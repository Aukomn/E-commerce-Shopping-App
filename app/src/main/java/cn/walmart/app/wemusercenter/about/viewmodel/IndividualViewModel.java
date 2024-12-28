package cn.walmart.app.wemusercenter.about.viewmodel;

import android.annotation.SuppressLint;
import android.util.ArrayMap;

import androidx.lifecycle.MutableLiveData;

import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.bean.UserInfoBean;
import cn.walmart.app.wemutil.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

/**
 * @author j0d0pdy
 */
@SuppressLint("CheckResult")
public class IndividualViewModel extends BaseViewModel {
    public MutableLiveData<String> updateLiveData = new MutableLiveData<>();

    public void updateCustomizeStatus(BaseFragment context, String value) {
        showLoading(context.requireContext());
        Map<String, Object> params = new ArrayMap<>();
        params.put("extField1", value);

        UserInfoBean userInfo = AccountHelper.getInstance().getUserInfo();
        if (userInfo != null && userInfo.getData() != null && userInfo.getData().getUserInfo() != null) {
            params.put("headPicUrl", userInfo.getData().getUserInfo().getHeadPicUrl());
        }

        Disposable subscribe = RetrofitClient.getInstance()
                .getNewApiService()
                .updatePersonInfo(params)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .timeout(5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(stringResultCode -> {
                    hideLoading();
                    if (stringResultCode.isSuccessful()) {
                        updateLiveData.setValue("succeed");
                    } else {
                        ToastUtil.alertCenter(context.requireContext(), stringResultCode.getMsg());
                        updateLiveData.setValue(null);
                    }

                }, throwable -> {
                    hideLoading();
//                    ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                });

    }
}
