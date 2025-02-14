package cn.walmart.app.wemother.goods.detail.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.ArrayList;

import cn.walmart.app.wemother.goods.detail.fragment.FullImageFragment;
import cn.walmart.app.wemother.goods.detail.fragment.FullVideoFragment;
import me.yokeyword.fragmentation.SupportFragment;

public class GoodsFullAdapter extends FragmentStateAdapter {

    private final String videoUrl;
    private final ArrayList<String> smallImages;

    private final ArrayList<String> images;
    private final int index;

    public GoodsFullAdapter(@NonNull SupportFragment fragmentActivity, String videoUrl, ArrayList<String> smallImages,ArrayList<String> images, int index) {
        super(fragmentActivity);
        this.videoUrl = videoUrl;
        this.smallImages=smallImages;
        this.images = images;
        this.index = index;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 1) {
            return FullImageFragment.newInstance(smallImages,images, index);
        }
        return FullVideoFragment.newInstance(videoUrl);
    }

    @Override
    public int getItemCount() {
        return 2;
    }

}
