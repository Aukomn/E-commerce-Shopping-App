package cn.walmart.app.detail.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.ArrayList;

import cn.walmart.app.detail.fragment.FullImageFragment;
import cn.walmart.app.detail.fragment.FullVideoFragment;
import me.yokeyword.fragmentation.SupportFragment;

public class GoodsFullAdapter extends FragmentStateAdapter {

    private final ArrayList<String> images;
    private final int index;

    public GoodsFullAdapter(@NonNull SupportFragment fragmentActivity, ArrayList<String> images, int index) {
        super(fragmentActivity);
        this.images = images;
        this.index = index;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 1) {
            return FullImageFragment.newInstance(images, index);
        }
        return new FullVideoFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }

}
