package cn.walmart.app.detail.adapter;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shuyu.gsyvideoplayer.video.StandardGSYVideoPlayer;

import cn.walmart.app.R;

public class BannerVideoHolder extends RecyclerView.ViewHolder {
    public StandardGSYVideoPlayer player;

    public BannerVideoHolder(@NonNull View view) {
        super(view);
        player = view.findViewById(R.id.player);
    }
}
