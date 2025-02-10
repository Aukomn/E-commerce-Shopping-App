package cn.walmart.app.wemother.goods.detail.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.shuyu.gsyvideoplayer.listener.GSYMediaPlayerListener;
import com.shuyu.gsyvideoplayer.video.StandardGSYVideoPlayer;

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
        binding.player.setmIfCurrentIsFullscreen(true);
        binding.player.setUp(getVideoUrl(), true, null);
        binding.player.startPlayLogic();
        //视频放大 业务逻辑实现 暂时未写完
//        binding.player.getGSYVideoManager().setListener(new GSYMediaPlayerListener() {
//            @Override
//            public void onPrepared() {
//
//            }
//
//            @Override
//            public void onAutoCompletion() {
//
//            }
//
//            @Override
//            public void onCompletion() {
//
//            }
//
//            @Override
//            public void onBufferingUpdate(int percent) {
//
//            }
//
//            @Override
//            public void onSeekComplete() {
//
//            }
//
//            @Override
//            public void onError(int what, int extra) {
//
//            }
//
//            @Override
//            public void onInfo(int what, int extra) {
//
//            }
//
//            @Override
//            public void onVideoSizeChanged() {
//
//            }
//
//            @Override
//            public void onBackFullscreen() {
//
//            }
//
//            @Override
//            public void onVideoPause() {
//
//            }
//
//            @Override
//            public void onVideoResume() {
//
//            }
//
//            @Override
//            public void onVideoResume(boolean seek) {
//
//            }
//        });

    }

    @Override
    public void onResume() {
        super.onResume();
//        binding.player.start();
        binding.player.startPlayLogic();
    }

    @Override
    public void onPause() {
        super.onPause();
        binding.player.stop();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
