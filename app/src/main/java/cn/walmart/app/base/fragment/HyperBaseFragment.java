package cn.walmart.app.base.fragment;

import android.content.Context;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.CheckResult;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.trello.rxlifecycle3.LifecycleProvider;
import com.trello.rxlifecycle3.LifecycleTransformer;
import com.trello.rxlifecycle3.RxLifecycle;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.trello.rxlifecycle3.android.RxLifecycleAndroid;

import cn.walmart.app.wemmodel.viewmodel.HyperBaseViewModel;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.ToastUtil;
import io.reactivex.Observable;
import io.reactivex.subjects.BehaviorSubject;

public abstract class HyperBaseFragment extends BaseFragment implements LifecycleProvider<FragmentEvent> {

    @Override
    protected int getLayoutId() {
        return 0;
    }

    protected void initBaseViewModel(HyperBaseViewModel model) {
        model.loading.observe(this, it -> {
            if (it) showLoading();
            else hideLoading();
        });
        model.toast.observe(this, this::showToast);
    }

}
