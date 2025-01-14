package cn.walmart.app.wemmodel.viewmodel;

import android.annotation.SuppressLint;
import android.util.Log;
import android.util.Pair;

import androidx.lifecycle.MutableLiveData;

import com.google.gson.Gson;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.List;
import java.util.concurrent.TimeUnit;

import cn.walmart.app.base.App;
import cn.walmart.app.base.BaseViewModel;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemmodel.EntryTerm;
import cn.walmart.app.wemmodel.SignEntry;
import cn.walmart.app.wemutil.CacheUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author j0d0pdy
 */
@SuppressLint("CheckResult")
public class PrivacyViewModel extends BaseViewModel {
    public final MutableLiveData<List<EntryTerm>> termsLiveData = new MutableLiveData<>();
    public final MutableLiveData<Pair<String,List<EntryTerm>>> bigRoundLiveData = new MutableLiveData<>();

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
                         Log.d("====entryTerms==",""+new Gson().toJson(entryTerms));
                            hideLoading();
                            CacheUtil.savePrefs(App.getInstance(), "entry_protocol", new Gson().toJson(entryTerms));
                            termsLiveData.setValue(entryTerms);
                        },
                        throwable -> {
                            Timber.tag("privacy").e(throwable);
                            Log.d("====entryTerms==","==throwable=="+throwable.getMessage());

//                           z ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                            hideLoading();
                            termsLiveData.setValue(null);
                        },
                        () -> Timber.tag("privacy").d("get content of privacy policy finished")
                );
    }

    public void getBigRoundPrivacy(BaseFragment context,String data) {
        showLoading(context.requireContext());

        RetrofitClient.getInstance().getNewApiService()
                .getEntryTermsList(1, 1, new int[]{1008, 1009, 1010})
                .map(new ResultCodeTransformFunction<>())
                .timeout(5, TimeUnit.SECONDS)
                .compose(context.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(entryTerms -> {
                            hideLoading();
                            CacheUtil.savePrefs(App.getInstance(), "big_round_entry_protocol", new Gson().toJson(entryTerms));
                            bigRoundLiveData.setValue(new Pair<>(data,entryTerms));
                        },
                        throwable -> {
                            Timber.tag("privacy").e(throwable);
//                            ToastUtil.alertCenter(context.requireContext(), throwable.getMessage());
                            hideLoading();
                            bigRoundLiveData.setValue(new Pair<>(data,null));
                        },
                        () -> Timber.tag("privacy").d("get content of privacy policy finished")
                );
    }

    public void signEntry(BaseFragment fragment, List<SignEntry> signEntries) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .signEntryTerms(signEntries)
                .compose(fragment.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                            Log.e("result", result.toString());
                        }, throwable -> {
                            Log.e("result", throwable.getMessage());
                        }
                );
    }
}
