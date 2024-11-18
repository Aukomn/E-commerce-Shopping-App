package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.group.widget.NoScrollViewPager;
import com.yijiago.ecstore.messagecenter.fragment.MyAfterSalesFragment;
import com.yijiago.ecstore.messagecenter.fragment.MyFollowFragment;
import com.yijiago.ecstore.messagecenter.fragment.MyOrderFragment;
import com.yijiago.ecstore.messagecenter.listener.ServiceGoodsOrderListener;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * 客服商品订单类表弹框
 * 1、自定义菜单栏中点击商品和订单弹出弹框
 * 2、根据类型判断请求多对应的数据
 *
 */
public class ServiceGoodsOrderPopup extends DialogFragment {
    private CommonTabLayout lyTabBar;
    private NoScrollViewPager mViewPager;
    private int height;
    private List<Fragment> fragments;
    private QuickPagerAdapter pagerAdapter;

    /**
     * 当前的position
     */
    private int mCurPosition;

    /**
     * 构造
     * @param context 上下文对象
     * @param curPosition 索引  2：商品   0：订单
     */
    public ServiceGoodsOrderPopup(Context context, int curPosition) {
        this.mCurPosition = curPosition;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle savedInstanceState) {
//        getDialog().requestWindowFeature(Window.FEATURE_NO_TITLE);
        height = (int) (ScreenUtil.getDisplayHeight() * 0.8);
        View view = inflater.inflate(R.layout.popup_service_goods_order, container, false);
        initView(view);
        initViewpager();
        return view;
    }

    /**
     * 初始化view
     */
    private void initView(View view) {
        mViewPager = view.findViewById(R.id.no_view_pager);
        lyTabBar = view.findViewById(R.id.ly_tab_bar);
        //关闭
        view.findViewById(R.id.iv_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        lyTabBar.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                super.onTabSelect(position);
                mViewPager.setCurrentItem(position, true);
            }
        });
    }

    /**
     * 初始化viewpager
     */
    private void initViewpager() {
        lyTabBar.setTabData(getTabEntities());
        fragments = getFragments();

        mViewPager.setOffscreenPageLimit(fragments.size());
        pagerAdapter = new QuickPagerAdapter(getChildFragmentManager(), fragments);
        mViewPager.setAdapter(pagerAdapter);

        mViewPager.setCurrentItem(mCurPosition);
        lyTabBar.setCurrentTab(mCurPosition);
    }


    @Override
    public void onStart() {
        super.onStart();
        Window window = getDialog().getWindow();
        if (window != null) {
            // 一定要设置Background，如果不设置，window属性设置无效
            window.setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.white)));
            DisplayMetrics dm = new DisplayMetrics();
            if (getActivity() != null) {
                WindowManager windowManager = getActivity().getWindowManager();
                if (windowManager != null) {
                    windowManager.getDefaultDisplay().getMetrics(dm);
                    WindowManager.LayoutParams params = window.getAttributes();
                    params.gravity = Gravity.BOTTOM;
                    // 使用ViewGroup.LayoutParams，以便Dialog 宽度充满整个屏幕
//                    params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                    params.width = ScreenUtil.getDisplayWidth();
                    params.height = height;
                    window.setAttributes(params);
                }
            }
        }
    }

    private List<Fragment> getFragments() {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        MyOrderFragment orderFragment = MyOrderFragment.newInstance();
        orderFragment.setOrderListener(getOrderDismissListener());
        fragments.add(orderFragment);

        MyAfterSalesFragment salesFragment = MyAfterSalesFragment.newInstance();
        salesFragment.setOrderListener(getOrderDismissListener());
        fragments.add(salesFragment);

        MyFollowFragment followFragment = MyFollowFragment.newInstance();
        followFragment.setOrderListener(getOrderDismissListener());
        fragments.add(followFragment);
        return fragments;
    }

    /**
     * 点击订单弹框回调
     */
    private ServiceGoodsOrderListener getOrderDismissListener() {
        return new ServiceGoodsOrderListener() {
            @Override
            public void dismiss() {
                ServiceGoodsOrderPopup.this.dismiss();
            }
        };
    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();
        tabEntityList.add(new TabEntity("我的订单"));
        tabEntityList.add(new TabEntity("我的售后"));
        tabEntityList.add(new TabEntity("我的关注"));
        return tabEntityList;
    }

    public void showDialog(@NonNull FragmentManager manager) {
        super.show(manager, "dialog_service_show");
    }

    private PromotionCallBack promotionCallBack;

    public ServiceGoodsOrderPopup setPromotionCallBack(PromotionCallBack listener) {
        this.promotionCallBack = listener;
        return this;
    }

    public interface PromotionCallBack {
        void onCallBack();
    }
}
