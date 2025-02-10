package cn.walmart.app.base.fragment;

import com.trello.rxlifecycle3.LifecycleProvider;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.wemmodel.viewmodel.HyperBaseViewModel;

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
