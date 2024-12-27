package cn.walmart.app.platform.discover;

import android.os.Bundle;

import androidx.annotation.Nullable;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemother.coupon.fragment.GetCouponFragment;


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
