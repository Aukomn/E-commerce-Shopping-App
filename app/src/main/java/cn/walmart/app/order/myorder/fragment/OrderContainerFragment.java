package cn.walmart.app.order.myorder.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentOrderContainerBinding;
import cn.walmart.app.order.myorder.OrderPageAdapter;

/**
 * 订单容器，包含在线和线下订单
 *
 * @author j0d0pdy
 */
public class OrderContainerFragment extends HyperBaseFragment {
    private FragmentOrderContainerBinding mBinding;

    public static OrderContainerFragment newInstance(@OnlineOrderFragment.OrderType int orderType, boolean isGroup, boolean isTabFragment) {
        Bundle bundle = new Bundle();
        bundle.putInt(OrderFragment.EXTRA_TYPE, orderType);
        bundle.putBoolean(OrderFragment.EXTRA_IS_TAB, isTabFragment);
        bundle.putBoolean(OrderFragment.EXTRA_IS_GROUP, isGroup);
        OrderContainerFragment fragment = new OrderContainerFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mBinding = FragmentOrderContainerBinding.inflate(inflater, container, false);
        return mBinding.getRoot();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    protected void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        mBinding.ivGoback.setOnClickListener(v -> pop());

        final List<Fragment> pages = new ArrayList<>();
        pages.add(OnlineOrderFragment.newInstance(OnlineOrderFragment.TYPE_ALL, false, false));
        pages.add(new StoreOrderFragment());
        mBinding.orderPages.setAdapter(new OrderPageAdapter(requireActivity(), pages));
        mBinding.orderPages.setUserInputEnabled(false);

        mBinding.radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbtn_network_order) {
                mBinding.orderPages.setCurrentItem(0);
            } else if (checkedId == R.id.rbtn_store_order) {
                mBinding.orderPages.setCurrentItem(1);
            }
        });
    }
}
