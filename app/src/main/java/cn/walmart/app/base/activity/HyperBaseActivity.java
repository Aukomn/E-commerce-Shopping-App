package cn.walmart.app.base.activity;

import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;

import androidx.annotation.CheckResult;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.trello.rxlifecycle3.LifecycleProvider;
import com.trello.rxlifecycle3.LifecycleTransformer;
import com.trello.rxlifecycle3.RxLifecycle;
import com.trello.rxlifecycle3.android.ActivityEvent;
import com.trello.rxlifecycle3.android.RxLifecycleAndroid;

import java.util.List;

import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.PathBaseFragment;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.viewmodel.HyperBaseViewModel;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.ToastUtil;
import io.reactivex.Observable;
import io.reactivex.subjects.BehaviorSubject;
import me.yokeyword.fragmentation.SupportActivity;
import me.yokeyword.fragmentation.anim.DefaultHorizontalAnimator;

public abstract class HyperBaseActivity extends SupportActivity implements LifecycleProvider<ActivityEvent> {

    private final BehaviorSubject<ActivityEvent> lifecycleSubject = BehaviorSubject.create();

    @Override
    @NonNull
    @CheckResult
    public final Observable<ActivityEvent> lifecycle() {
        return lifecycleSubject.hide();
    }

    @Override
    @NonNull
    @CheckResult
    public final <T> LifecycleTransformer<T> bindUntilEvent(@NonNull ActivityEvent event) {
        return RxLifecycle.bindUntilEvent(lifecycleSubject, event);
    }

    @Override
    @NonNull
    @CheckResult
    public final <T> LifecycleTransformer<T> bindToLifecycle() {
        return RxLifecycleAndroid.bindActivity(lifecycleSubject);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        lifecycleSubject.onNext(ActivityEvent.CREATE);
        setFragmentAnimator(new DefaultHorizontalAnimator());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
    }

    @Override
    protected void onStart() {
        super.onStart();

        lifecycleSubject.onNext(ActivityEvent.START);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        lifecycleSubject.onNext(ActivityEvent.RESUME);
    }

    @Override
    protected void onPause() {
        lifecycleSubject.onNext(ActivityEvent.PAUSE);
        super.onPause();
    }

    @Override
    protected void onStop() {
        lifecycleSubject.onNext(ActivityEvent.STOP);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        lifecycleSubject.onNext(ActivityEvent.DESTROY);
        super.onDestroy();
    }

    protected void initBaseViewModel(HyperBaseViewModel model) {
        model.loading.observe(this, it -> {
            if (it) showLoading();
            else hideLoading();
        });
        model.toast.observe(this, this::showToast);
    }

    public void showToast(CharSequence charSequence) {
        ToastUtil.alertCenter(this, charSequence);
    }

    public void showLoading() {
        DialogUtil.showYJGLoadingDialog(this);
    }

    public void hideLoading() {
        DialogUtil.dismissYJGLoadingDialog();
    }

    @Override
    public Resources getResources() {
        Resources resources = super.getResources();
        if (resources.getConfiguration().fontScale != 1) {
            Configuration configuration = new Configuration();
            configuration.setToDefaults();
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        }
        return resources;
    }


    public Path getPath() {
        if (!App.getInstance().getActivityStack().isEmpty()) {
            FragmentManager fragmentManager = ((SupportActivity) App.getInstance().getActivityStack().get(0)).getSupportFragmentManager();

            if (fragmentManager != null) {

                int last = fragmentManager.getFragments().size();

                Fragment fragment = fragmentManager.getFragments().get(last - 1);

                if (fragment instanceof PathBaseFragment) {
                    Path path=new Path();

                    PathBaseFragment pathBaseFragment = (PathBaseFragment) fragment;
                    FragmentManager childFragmentManager = pathBaseFragment.getChildFragmentManager();
                    List<Fragment> childFragments = childFragmentManager.getFragments();
                    for (Fragment childFragment : childFragments) {
                        if (childFragment.isVisible()) {
                            if (childFragment instanceof PathBaseFragment){
                                pathBaseFragment= (PathBaseFragment) childFragment;
                            }
                            break;
                        }
                    }
                    path.referPath = pathBaseFragment.getPath().path;
                    path.referPageUrl = pathBaseFragment.getPath().pageUrl;
                    path.referPageId = pathBaseFragment.getPath().pageId;
                    path.referPageName = pathBaseFragment.getPath().pageName;
                    return path;
                }
            }

        }
        return null;

    }

}
