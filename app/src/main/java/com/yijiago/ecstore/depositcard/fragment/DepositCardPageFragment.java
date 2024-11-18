package com.yijiago.ecstore.depositcard.fragment;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.flyco.tablayout.SlidingTabLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;


import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/12 16:11
 * @description : 通用储值卡 - 容器
 */
public class DepositCardPageFragment extends BaseFragment {

    public static final int TYPE_CAN_USE = 0;//可用
    public static final int TYPE_CANT_USE = 1;//不可用

    @BindView(R.id.ly_tab)
    SlidingTabLayout mTabLy;

    @BindView(R.id.view_pager)
    ViewPager view_pager;

    @Override
    protected int getLayoutId() {
        return R.layout.depositcard_page_fragment;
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

    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    private String[] getTitles() {
        return new String[]{"可用卡（0张）", "已用完卡（过期卡）"};
    }

    private List<Fragment> getFragments(String[] titles) {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < titles.length; i++) {
            int cardType = TYPE_CAN_USE;
            switch (i) {
                case 0:
                    cardType = TYPE_CAN_USE;
                    break;
                case 1:
                    cardType = TYPE_CANT_USE;
                    break;
            }

            Bundle bundle = new Bundle();
            bundle.putInt(DepositCardListFragment.DEPOSIT_CARD_TYPE, cardType);

            DepositCardListFragment fragment = new DepositCardListFragment();
            fragment.setArguments(bundle);

            fragments.add(fragment);
        }
        return fragments;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mTabLy.setTextsize(15);
        mTabLy.setDividerColor(getContext().getResources().getColor(R.color.color_e8e8e8));
        mTabLy.setDividerWidth(0.5f);
        mTabLy.setDividerPadding(12);
        mTabLy.setTabPadding(0);
        mTabLy.setTabWidth(SizeUtil.dipFromPx(SizeUtil.getWindowWidth(getContext()), getContext()) / 2);

        findViewById(R.id.add_card_bottom_layout).setVisibility(View.VISIBLE);

        View bottomView = findViewById(R.id.add_card_bottom);

        bottomView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                start(new DepositBindCardFragment());
            }
        });


        final String[] titles = getTitles();
        view_pager.setOffscreenPageLimit(2);
        view_pager.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments(titles)));

        mTabLy.setViewPager(view_pager, titles);
        mTabLy.setCurrentTab(0);

    }

    public void setTitleNum(int num){
        mTabLy.getTitleView(0).setText(String.format("可用卡（%s张）", num+""));
    }
}
