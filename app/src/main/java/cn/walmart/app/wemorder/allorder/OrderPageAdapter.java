package cn.walmart.app.wemorder.allorder;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.List;

/**
 * @author j0d0pdy
 */
public class OrderPageAdapter extends FragmentStateAdapter {
    private final List<Fragment> mPages;

    public OrderPageAdapter(@NonNull FragmentActivity activity, List<Fragment> pages) {
        super(activity);
        mPages = pages;
    }


    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return mPages.get(position);
    }

    @Override
    public int getItemCount() {
        return mPages.size();
    }
}
