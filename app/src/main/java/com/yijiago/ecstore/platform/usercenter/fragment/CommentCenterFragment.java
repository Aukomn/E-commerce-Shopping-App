package com.yijiago.ecstore.platform.usercenter.fragment;

import android.os.Bundle;
import android.view.View;

import com.flyco.tablayout.SlidingTabLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import butterknife.BindView;
import butterknife.OnClick;
import me.yokeyword.fragmentation.SupportFragment;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/14 10:22
 * @description : 评价中心 - 容器
 */
public class CommentCenterFragment extends BaseFragment {

    public static final int TYPE_TO_BE_COMMENT = 0;//待评价
    public static final int TYPE_COMMENTED = 1;//已评价/追评
    public static final String EXTRA_IS_GROUP = "isGroup";
    @BindView(R.id.ly_tab)
    SlidingTabLayout mTabLy;

    @BindView(R.id.view_pager)
    ViewPager view_pager;

    boolean isGroup;

    public static SupportFragment newInstance(Boolean isGroup) {
        CommentCenterFragment fragment = new CommentCenterFragment();
        Bundle bundle = new Bundle();
        bundle.putBoolean(EXTRA_IS_GROUP, isGroup);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.comment_center_fragment;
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
        return new String[]{"待评价", "已评价/追评"};
    }

    private List<Fragment> getFragments(String[] titles) {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < titles.length; i++) {
            int commentType = TYPE_TO_BE_COMMENT;
            switch (i) {
                case 0:
                    commentType = TYPE_TO_BE_COMMENT;
                    break;
                case 1:
                    commentType = TYPE_COMMENTED;
                    break;
            }

            Bundle bundle = new Bundle();
            bundle.putInt(CommentCenterListFragment.COMMENT_TYPE, commentType);
            bundle.putBoolean(CommentCenterListFragment.EXTRA_IS_GROUP, isGroup);

            CommentCenterListFragment fragment = new CommentCenterListFragment();
            fragment.setArguments(bundle);

            fragments.add(fragment);
        }
        return fragments;
    }


    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        isGroup = getArguments().getBoolean(EXTRA_IS_GROUP, false);
        mTabLy.setTextsize(15);
        mTabLy.setDividerColor(getContext().getResources().getColor(R.color.color_e8e8e8));
        mTabLy.setDividerWidth(0.5f);
        mTabLy.setDividerPadding(12);
        mTabLy.setTabPadding(0);
        mTabLy.setTabWidth(SizeUtil.dipFromPx(SizeUtil.getWindowWidth(getContext()), getContext()) / 2);


        final String[] titles = getTitles();
        view_pager.setOffscreenPageLimit(2);
        view_pager.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments(titles)));

        mTabLy.setViewPager(view_pager, titles);
        mTabLy.setCurrentTab(0);
    }

    /**
     * 设置tab标题文字
     *
     * @param index
     * @param size
     */
    public void setTabText(int index, int size) {
        String tabText = "";
        if (size == 0) {
            tabText = "待评价";
        } else {
            tabText = "待评价(" + size + ")";
        }
        mTabLy.getTitleView(index).setText(tabText);
    }
}
