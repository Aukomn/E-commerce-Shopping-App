package cn.walmart.app.activities.adapter;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import cn.walmart.app.platform.goods.fragment.BannerImageFragment;
import cn.walmart.app.platform.goods.fragment.BannerVideoFragment;

public class TwoPageAdapter extends FragmentStateAdapter {
    private final List<String> titles;
    private final List<Fragment> fragments;

    public TwoPageAdapter(@NonNull FragmentActivity fragmentActivity, List<String> titles,
                          List<Fragment> fragments) {
        super(fragmentActivity);
        this.titles = titles;
        this.fragments = fragments;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return fragments.get(position);
    }

    @Override
    public int getItemCount() {
        return titles.size();
    }

    public void notifyPageLoaded(int position) {
        Fragment fragment = fragments.get(position);

        if (fragment instanceof BannerVideoFragment) {
            ((BannerVideoFragment) fragment).onPageLoaded(); // 通知 Fragment 加载数据
        } else {
            ((BannerImageFragment) fragment).onPageLoaded(); // 通知 Fragment 加载数据
        }
    }
}
