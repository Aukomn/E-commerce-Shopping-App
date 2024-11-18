package com.yijiago.ecstore.globalshop.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextPaint;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * 全球购店铺首页home
 */
@SuppressLint("CheckResult")
public class GlobalShopHomeTabFragment extends BaseFragment {
    private final static String EXTRA_KEY_STORE_ID = "extra_key_store_id";
    /**
     * 店铺id
     */
    private String mStoreId = "";

    @BindView(R.id.tv_home_page)
    TextView tv_home_page;
    @BindView(R.id.yueya_home_page)
    ImageView yueya_home_page;
    @BindView(R.id.tv_goods)
    TextView tv_goods;
    @BindView(R.id.yueya_goods)
    ImageView yueya_goods;
    @BindView(R.id.vp_page)
    ViewPager vpPage;

    private ArrayList<Fragment> fragments = new ArrayList<>();

    private BaseFragment mFragment;

    public GlobalShopHomeTabFragment setParentFragment(BaseFragment fragment) {
        this.mFragment = fragment;
        return this;
    }


    public static GlobalShopHomeTabFragment newInstance(String mStoreId) {
        GlobalShopHomeTabFragment fragment = new GlobalShopHomeTabFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_STORE_ID, mStoreId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @OnClick({R.id.rl_home_page,R.id.rl_goods})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.rl_home_page:
                checkView(0,true);
                break;
            case R.id.rl_goods:
                checkView(1,true);
                break;
        }
    }

    public void checkView(int item,boolean changePage){
        if(changePage) vpPage.setCurrentItem(item);
        yueya_home_page.setVisibility(item == 0 ? View.VISIBLE : View.GONE);
        tv_home_page.setTextColor(Color.parseColor(item == 0 ? "#FF4050" : "#333333"));
        yueya_goods.setVisibility(item == 1 ? View.VISIBLE : View.GONE);
        tv_goods.setTextColor(Color.parseColor(item == 1 ? "#FF4050" : "#333333"));
        TextPaint tp1 = tv_home_page.getPaint();
        TextPaint tp2 = tv_goods.getPaint();
        tp1.setFakeBoldText(item == 0);
        tp2.setFakeBoldText(item == 1);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.global_shop_tab_fragment;
    }


    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            mStoreId = getArguments().getString(EXTRA_KEY_STORE_ID);
        }
        vpPage.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments()));
        checkView(0,true);
        vpPage.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                checkView(position,false);
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });
    }

    private List<Fragment> getFragments() {
        fragments.add(GlobalShopHomeWidgetFragment.getInstance(mStoreId).setParentFragment(mFragment));
        fragments.add(GlobalShopHomeSubGoodsFragment.newInstance(mStoreId).setParentFragment(mFragment));
        return fragments;
    }

    private String[] getTitles() {
        return new String[]{"首页", "商品"};
    }

}
