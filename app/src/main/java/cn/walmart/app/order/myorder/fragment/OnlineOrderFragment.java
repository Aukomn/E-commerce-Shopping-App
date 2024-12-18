package cn.walmart.app.order.myorder.fragment;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.amap.api.maps2d.model.LatLng;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.cmsformat.CmsFormatFragment;
import cn.walmart.app.databinding.FragmentOnlineOrderBinding;
import cn.walmart.app.event.OrderEvent;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.flutter.HyperFlutterActivity;
import cn.walmart.app.location.LocationAddressInfo;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.order.o2ohome.fragment.HomeCheckoutFragment;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.usercenter.fragment.CancellationAccountFragment;
import cn.walmart.app.widget.viewpager.adapter.QuickPagerAdapter;
import io.flutter.embedding.android.FlutterActivity;
import me.yokeyword.fragmentation.ISupportFragment;

public class OnlineOrderFragment extends BaseFragment {

    public static final String EXTRA_TYPE = "orderTradeType";
    public static final String EXTRA_IS_TAB = "isTabFragment";
    public static final String EXTRA_IS_GROUP = "isGroup";
    public static final int TYPE_ALL = 0;//全部订单
    public static final int TYPE_WAITE_PAY = 1;//待付款
    public static final int TYPE_WAITE_SHIP = 2;//待收货
    public static final int TYPE_SHIPPING = 3;//待使用
    public static final int TYPE_WAITE_COMMENT = 4;//已完成

    boolean isTab;
    boolean isGroup;

    private FragmentOnlineOrderBinding binding;

    public static OnlineOrderFragment newInstance(@OnlineOrderFragment.OrderType int orderType, boolean isTabFragment) {
        Bundle bundle = new Bundle();
        bundle.putInt(OrderFragment.EXTRA_TYPE, orderType);
        bundle.putBoolean(OrderFragment.EXTRA_IS_TAB, isTabFragment);
        OnlineOrderFragment fragment = new OnlineOrderFragment();
        fragment.setArguments(bundle);

        return fragment;
    }


    public static OnlineOrderFragment newInstance(@OnlineOrderFragment.OrderType int orderType, boolean isGroup, boolean isTabFragment) {
        Bundle bundle = new Bundle();
        bundle.putInt(OrderFragment.EXTRA_TYPE, orderType);
        bundle.putBoolean(OrderFragment.EXTRA_IS_TAB, isTabFragment);
        bundle.putBoolean(OrderFragment.EXTRA_IS_GROUP, isGroup);
        OnlineOrderFragment fragment = new OnlineOrderFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onOrderEvent(OrderEvent event) {
        if (event.getType() == OrderEvent.TYPE_UPDATE_DATA && event.isChangedTab()) {
//            rbtn_store_order.setActivated(false);
//            rbtn_network_order.setActivated(true);
            //mTabLy.setCurrentTab(YJGConsumeOrderFragment.TYPE_ALL);
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_online_order;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentOnlineOrderBinding.bind(view);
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
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            final int orderType = getArguments().getInt(OrderFragment.EXTRA_TYPE, TYPE_ALL);
            isTab = getArguments().getBoolean(OrderFragment.EXTRA_IS_TAB, false);
            isGroup = getArguments().getBoolean(OrderFragment.EXTRA_IS_GROUP, false);

            final String[] titles = getTitles();

            binding.vpOrderList.setOffscreenPageLimit(5);
            binding.vpOrderList.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments(titles)));

            binding.lyTab.setViewPager(binding.vpOrderList, titles);
            binding.lyTab.setCurrentTab(orderType);

        });
    }

    @Override
    public boolean onBackPressedSupport() {
        if (!isTab) {
            autoBack();
            return true;
        } else {
            return super.onBackPressedSupport();
        }
    }

    private void autoBack() {
        final Fragment parentFragment = getParentFragment();
        final ISupportFragment preFragment = getPreFragment();
        if (preFragment != null && preFragment instanceof CancellationAccountFragment) {
            pop();
            return;
        }
        if (parentFragment instanceof MainFragment) {
            pop();
        } else if (parentFragment instanceof CmsFormatFragment) {
            pop();
        } else if (parentFragment instanceof HomeCheckoutFragment) {
            popTo(CmsFormatFragment.class, false);
        } else {
            popTo(MainFragment.class, false);

            EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_HOME)
                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                    .setIndex(MainFragment.TAB_INDEX_MINE)
            );
        }
    }

    private List<Fragment> getFragments(String[] titles) {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < titles.length; i++) {
            String orderType = "";
            switch (i) {
                case 0:
                    orderType = "";
                    break;
                case 1:
                    orderType = "1010"; // 待支付
                    break;
                case 2:
                    orderType = "1050"; //待收货
                    break;
                case 3:
                    orderType = "1060"; //待发货

                    break;
                case 4:
                    orderType = "1999"; //已完成
                    break;
                default:
                    orderType = "9999"; // 已取消
                    break;
            }

            Bundle bundle = new Bundle();
            bundle.putString(OrderListFragment.EXTRA_TRADE_TYPE, orderType);
            bundle.putBoolean(OrderListFragment.EXTRA_IS_GROUP, isGroup);

            OrderListFragment fragment = new OrderListFragment();
            fragment.setArguments(bundle);

            fragments.add(fragment);
        }
        return fragments;
    }

    private String[] getTitles() {
        return new String[]{"全部", "待支付", "待发货", "待收货", "待评价"};
    }

    @IntDef({
            OnlineOrderFragment.TYPE_ALL,
            OnlineOrderFragment.TYPE_WAITE_PAY,
            OnlineOrderFragment.TYPE_WAITE_SHIP,
            OnlineOrderFragment.TYPE_SHIPPING,
            OnlineOrderFragment.TYPE_WAITE_COMMENT
    })
    @Retention(RetentionPolicy.SOURCE)
    @interface OrderType {
    }
}