package cn.walmart.app.detail.adapter;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import cn.walmart.app.R;
import cn.walmart.app.detail.widget.GoodsControlVideo;

public class BannerVideoHolder extends RecyclerView.ViewHolder {
    public GoodsControlVideo player;

    public BannerVideoHolder(@NonNull View view) {
        super(view);
        player = view.findViewById(R.id.player);
    }
}
