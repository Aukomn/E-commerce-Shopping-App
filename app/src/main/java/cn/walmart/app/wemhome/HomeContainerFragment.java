package cn.walmart.app.wemhome;

import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.FragmentTransaction;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.HomeContainerEvent;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;

public class HomeContainerFragment extends BaseFragment {
    private String pageId;

    public static HomeContainerFragment newInstance(String id) {
        HomeContainerFragment fragment = new HomeContainerFragment();
        Bundle args = new Bundle();
        args.putString("id", id);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_common_container;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this)){
            EventBus.getDefault().register(this);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this)){
            EventBus.getDefault().unregister(this);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        assert getArguments() != null;
        pageId = getArguments().getString("id");
        transaction.replace(R.id.fl_container, PlatformHomeFragment.newInstance(getArguments().getString("id")));
        transaction.commit();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onUserInfoSaved(HomeContainerEvent event) {
        pop();
    }

    @Override
    public Path getPath() {
        Path path=super.getPath();
        path.path = BuriedPointConstantPath.decorate;
        path.pageName = "装修活动页";
        path.pageId = pageId;
        path.pageUrl = "cn.walmart.app.wemhome.HomeContainerFragment";
        return path;
    }
}
