package cn.walmart.app.wemother.goods.detail.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;

import cn.walmart.app.databinding.FragmentFullImageBinding;
import cn.walmart.app.wemother.goods.detail.adapter.ImageAdapter;

public class FullImageFragment extends Fragment {

    public static Fragment newInstance(ArrayList<String> smallImages,ArrayList<String> images, int index) {
        FullImageFragment fragment = new FullImageFragment();
        Bundle bundle = new Bundle();
        bundle.putStringArrayList("smallImages", smallImages);
        bundle.putStringArrayList("images", images);
        bundle.putInt("index", index);
        fragment.setArguments(bundle);
        return fragment;
    }

    private FragmentFullImageBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFullImageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.viewPager.setAdapter(new ImageAdapter(getSmallImages(),getImages()));
        binding.viewPager.setCurrentItem(getIndex(), false);
    }

    private ArrayList<String> getSmallImages() {
        if (getArguments() == null) return null;
        return getArguments().getStringArrayList("smallImages");
    }

    private ArrayList<String> getImages() {
        if (getArguments() == null) return null;
        return getArguments().getStringArrayList("images");
    }

    private int getIndex() {
        if (getArguments() == null) return 0;
        return getArguments().getInt("index", 0);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
