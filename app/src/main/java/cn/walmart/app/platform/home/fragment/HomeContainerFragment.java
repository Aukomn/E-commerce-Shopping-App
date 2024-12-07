package cn.walmart.app.platform.home.fragment;

import android.os.Build;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.FragmentTransaction;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;

public class HomeContainerFragment extends BaseFragment {

    public static HomeContainerFragment newInstance(String id, String name) {
        HomeContainerFragment fragment = new HomeContainerFragment();
        Bundle args = new Bundle();
        args.putString("id", id);
        args.putString("name", name);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_common_container;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        assert getArguments() != null;
        transaction.replace(R.id.fl_container, PlatformHomeFragment.newInstance(getArguments().getString("id"), getArguments().getString("name")));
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

}
