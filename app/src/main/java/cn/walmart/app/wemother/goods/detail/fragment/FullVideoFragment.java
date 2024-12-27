package cn.walmart.app.wemother.goods.detail.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import cn.walmart.app.databinding.FragmentFullVideoBinding;

public class FullVideoFragment extends Fragment {

    public static Fragment newInstance(String videoUrl) {
        FullVideoFragment fragment = new FullVideoFragment();
        Bundle bundle = new Bundle();
        bundle.putString("videoUrl", videoUrl);
        fragment.setArguments(bundle);
        return fragment;
    }

    private FragmentFullVideoBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFullVideoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    private String getVideoUrl() {
        if (getArguments() == null) return null;
        return getArguments().getString("videoUrl", null);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.player.setUp(getVideoUrl(), true, null);
        binding.player.startPlayLogic();
    }

    @Override
    public void onResume() {
        super.onResume();
        binding.player.start();
    }

    @Override
    public void onPause() {
        super.onPause();
        binding.player.pause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
