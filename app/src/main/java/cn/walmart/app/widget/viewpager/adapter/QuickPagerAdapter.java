package cn.walmart.app.widget.viewpager.adapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import java.util.List;

public class QuickPagerAdapter extends FragmentPagerAdapter {

    private final List<Fragment> fragments;
    private final String[] titles;

    public QuickPagerAdapter(@NonNull FragmentManager fm, List<Fragment> fragments) {
        super(fm);
        this.fragments = fragments;
        titles = getTitles();
    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        return fragments.get(position);
    }

    @Override
    public int getCount() {
        return fragments.size();
    }

    @Nullable
    @Override
    public CharSequence getPageTitle(int position) {
        return titles[position];
    }

    private String[] getTitles() {
        return new String[]{"全部订单", "待发货/提货", "待使用", "已完成", "已退款"};
    }
}