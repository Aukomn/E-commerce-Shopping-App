package com.yijiago.ecstore.platform.goods.fragment;

import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.yijiago.ecstore.R;

public class CommentImageAdapter extends BaseQuickAdapter<String, BaseViewHolder> {
    public CommentImageAdapter() {
        super(R.layout.item_comment_image);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, String item) {
        ImageView imageView = holder.getView(R.id.imageView);
        Glide.with(mContext)
                .load(item)
                .into(imageView);

        holder.setGone(R.id.tv_count, holder.getLayoutPosition() == 3);

    }
}
