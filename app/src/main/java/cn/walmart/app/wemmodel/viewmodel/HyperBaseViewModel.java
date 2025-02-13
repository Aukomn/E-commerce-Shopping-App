package cn.walmart.app.wemmodel.viewmodel;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import cn.walmart.app.home.decoration.utils.IOThreadUtil;

public class HyperBaseViewModel extends ViewModel {
    public final MutableLiveData<Boolean> loading = new MutableLiveData<>();
    public final MutableLiveData<String> toast = new MutableLiveData<>();

    public void showLoading() {
        loading.setValue(true);
    }

    public void dismissLoading() {
        loading.setValue(false);
    }

    public void showToast(String msg) {
        toast.postValue(msg);
    }

}
