package cn.walmart.app.wemorder.allorder.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RadioButton;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.amap.api.maps2d.model.LatLng;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.databinding.FragmentOrderBinding;
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.OrderEvent;
import cn.walmart.app.wemmodel.event.RealBackEvent;
import cn.walmart.app.wemmodel.event.TabBarEvent;
import cn.walmart.app.wemmodel.location.LocationAddressInfo;
import cn.walmart.app.wemother.CmsFormatFragment;
import cn.walmart.app.wemother.checkout.fragment.HomeCheckoutFragment;
import cn.walmart.app.wemother.flutter.FlutterConfig;
import cn.walmart.app.wemother.flutter.HyperFlutterActivity;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemusercenter.usercenter.fragment.CancellationAccountFragment;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.adapter.QuickPagerAdapter;
import io.flutter.embedding.android.FlutterActivity;
import me.yokeyword.fragmentation.ISupportFragment;

/**
 * @author : DuZiHao
 * @version : 1.0
 * @date : 2021/7/15 1:47
 * @description : 我的订单 - 容器
 */
public class OrderFragment extends BaseFragment {

    public static final String EXTRA_TYPE = "orderTradeType";
    public static final String EXTRA_IS_TAB = "isTabFragment";
    public static final String EXTRA_IS_GROUP = "isGroup";
    public static final String EXTRA_TAB_INDEX = "tab_index";
    public static final int TYPE_ALL = 0;//全部订单
    public static final int TYPE_WAITE_PAY = 1;//待付款
    public static final int TYPE_WAITE_SHIP = 2;//待收货
    public static final int TYPE_SHIPPING = 3;//待使用
    public static final int TYPE_WAITE_COMMENT = 4;//已完成

    boolean isTab;
    boolean isGroup;

    @BindView(R.id.rbtn_network_order)
    RadioButton rbtn_network_order;
    @BindView(R.id.rbtn_store_order)
    RadioButton rbtn_store_order;
    private FragmentOrderBinding binding;

    public static OrderFragment newInstance(@OrderType int orderType, boolean isTabFragment) {
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_TYPE, orderType);
        bundle.putBoolean(EXTRA_IS_TAB, isTabFragment);
        OrderFragment fragment = new OrderFragment();
        fragment.setArguments(bundle);

        return fragment;
    }


    public static OrderFragment newInstance(@OrderType int orderType, boolean isGroup, boolean isTabFragment,String referPageName) {
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_TYPE, orderType);
        bundle.putBoolean(EXTRA_IS_TAB, isTabFragment);
        bundle.putBoolean(EXTRA_IS_GROUP, isGroup);
        bundle.putString("referPageName", referPageName);
        OrderFragment fragment = new OrderFragment();
        fragment.setArguments(bundle);

        return fragment;
    }
    public static OrderFragment newInstance(@OrderType int orderType, boolean isGroup, boolean isTabFragment,int tabIndex) {
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_TYPE, orderType);
        bundle.putBoolean(EXTRA_IS_TAB, isTabFragment);
        bundle.putBoolean(EXTRA_IS_GROUP, isGroup);
        bundle.putInt(EXTRA_TAB_INDEX, tabIndex);

        OrderFragment fragment = new OrderFragment();
        fragment.setArguments(bundle);

        return fragment;
    }


    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                autoBack();
                break;
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onOrderEvent(OrderEvent event) {
        if (event.getType() == OrderEvent.TYPE_UPDATE_DATA && event.isChangedTab()) {
//            rbtn_store_order.setActivated(false);
//            rbtn_network_order.setActivated(true);
            //mTabLy.setCurrentTab(YJGConsumeOrderFragment.TYPE_ALL);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onLoginSuccess(RealBackEvent event) {
        pop();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_order;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentOrderBinding.bind(view);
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
            final int orderType = getArguments().getInt(EXTRA_TYPE, TYPE_ALL);
            isTab = getArguments().getBoolean(EXTRA_IS_TAB, false);
            isGroup = getArguments().getBoolean(EXTRA_IS_GROUP, false);
            binding.ivGoback.setVisibility(isTab ? View.GONE : View.VISIBLE);

            final String[] titles = getTitles();

            binding.vpOrderList.setOffscreenPageLimit(5);
            binding.vpOrderList.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments(titles)));

            binding.lyTab.setViewPager(binding.vpOrderList, titles);
            binding.lyTab.setCurrentTab(orderType);

        });

        binding.radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbtn_store_order) {
                rbtn_store_order.setActivated(false);
                rbtn_network_order.setActivated(true);
                try {
                    AccountHelper.getInstance().doLoginIfNeed(OrderFragment.this, (currentFragment) -> {
                        startToShopOrder(
                                AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId(),
                                AccountHelper.getInstance().getToken());

                    });
                    rbtn_network_order.setChecked(true);
                } catch (Exception e) {
                    e.printStackTrace();
                    rbtn_store_order.setActivated(false);
                    rbtn_network_order.setActivated(true);
                    DialogUtil.dismissYJGLoadingDialog();
                }

            } else if (checkedId == R.id.rbtn_network_order) {
                rbtn_store_order.setActivated(false);
                rbtn_network_order.setActivated(true);

            }
        });
    }

    private void startToShopOrder(String uid, String token) {
        if (getContext() == null) return;
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng == null) {
            latLng = LocationAddressInfo.buildDefault().latLng;
        }

        startActivity(new FlutterActivity.NewEngineIntentBuilder(HyperFlutterActivity.class)
                .initialRoute("/sgo/order?uid=" + uid + "&token=" + token + "&latitude=" + latLng.latitude + "&longitude=" + latLng.longitude)
                .dartEntrypointArgs(FlutterConfig.getEntryArgs("order"))
                .build(getContext()));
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
            int tabIndex=MainFragment.TAB_INDEX_MINE;
            if(getArguments()!=null){
                var index=getArguments().getInt(EXTRA_TAB_INDEX,-1);
                if(index>=0){
                    tabIndex=index;
                }
            }
            EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_HOME)
                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                    .setIndex(tabIndex)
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
            upStarEventPoint(i+"");
            Bundle bundle = new Bundle();
            bundle.putString(OrderListFragment.EXTRA_TRADE_TYPE, orderType);
            bundle.putBoolean(OrderListFragment.EXTRA_IS_GROUP, isGroup);
            bundle.putString("referPath", BuriedPointConstantPath.orderList);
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
            OrderFragment.TYPE_ALL,
            OrderFragment.TYPE_WAITE_PAY,
            OrderFragment.TYPE_WAITE_SHIP,
            OrderFragment.TYPE_SHIPPING,
            OrderFragment.TYPE_WAITE_COMMENT
    })
    @Retention(RetentionPolicy.SOURCE)
    @interface OrderType {
    }
    /**
     * 进入页面上报
     */
    private void upStarEventPoint(String orderTradeType){
        if(getPreFragment()!=null){
            referPageUrl=getPreFragment().getClass().getName();
        }
        Path path=new Path();
        path.pageUrl=getClass().getName(); // 页面路径
        path.path= BuriedPointConstantPath.orderList; // 页面主路径
        path.pageName="订单列表"; // 页面名称
        path.pageId=""+orderTradeType; // 页面ID
        path.referPageUrl=""+referPageUrl; // 前向页面路径
        path.referPath=""+referPath; // 前向页面主路径
        path.referPageName=""+referPageName; // 前向页面名称
        path.referPageId=""+referPageId; // 前向页面ID
        Log.d("===进入上报传参==","=="+new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageViewPoint(true,path,null);
    }

    @Override
    public void onStop() {
        super.onStop();
        upEndEventPoint();
    }

    /**
     * 订单列表离开上报
     */
    private void upEndEventPoint(){
        Path path=new Path();
        path.pageUrl=getClass().getName(); // 页面路径
        path.path= BuriedPointConstantPath.orderList; // 页面主路径
        path.pageName="订单列表"; // 页面名称
        path.pageId=""; // 页面ID
        path.referPageUrl=""+referPageUrl; // 前向页面路径
        path.referPath=""+referPath; // 前向页面主路径
        path.referPageName=""+referPageName; // 前向页面名称
        path.referPageId=""+referPageId; // 前向页面ID
        Log.d("===离开上报传参==","=="+new Gson().toJson(path));

        BuriedPointUtil.getInstance().addPageLeavePoint(path,null);
    }

}
