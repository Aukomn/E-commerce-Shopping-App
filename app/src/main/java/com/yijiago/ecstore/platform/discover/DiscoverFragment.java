package com.yijiago.ecstore.platform.discover;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.coupon.fragment.GetCouponFragment;


public class DiscoverFragment extends BaseFragment {

    @Override
    protected int getLayoutId() {
        return R.layout.discover_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
    }

    @Override
    public void onLazyInitView(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        GetCouponFragment fragment = new GetCouponFragment();
        loadRootFragment(R.id.fl_container, fragment);
    }

}
