package cn.walmart.app.launcher;

import android.annotation.SuppressLint;

import androidx.lifecycle.MutableLiveData;

import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.List;
import java.util.concurrent.TimeUnit;

import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.launcher.bean.EntryTerm;
import cn.walmart.app.utils.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author j0d0pdy
 */
@SuppressLint("CheckResult")
public class PrivacyViewModel extends BaseViewModel {
    public final MutableLiveData<List<EntryTerm>> termsLiveData = new MutableLiveData<>();
    public final MutableLiveData<Void> failedLiveData = new MutableLiveData<>();

    public void getPrivacy(BaseFragment context) {
        showLoading(context.requireContext());

        RetrofitClient.getInstance().getNewApiService()
                .getEntryTermsList(1, 1, new int[]{1001, 1002, 1003, 1004})
                .map(new ResultCodeTransformFunction<>())
                .timeout(5, TimeUnit.SECONDS)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(entryTerms -> {
                            hideLoading();
                            termsLiveData.setValue(entryTerms);
                        },
                        throwable -> {
                            Timber.tag("privacy").e(throwable);
                            ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                            hideLoading();
                            failedLiveData.setValue(null);
                        },
                        () -> Timber.tag("privacy").d("get content of privacy policy finished")
                );
    }
}
