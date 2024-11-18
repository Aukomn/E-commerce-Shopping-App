package com.yijiago.ecstore.platform.goods.fragment;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;

public class CommentAdapter extends BaseQuickAdapter<ShopCommentBean.DataBean.MpcListBean.ListObjBean, BaseViewHolder> {
    public CommentAdapter() {
        super(R.layout.item_good_details_comment);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, ShopCommentBean.DataBean.MpcListBean.ListObjBean item) {
        holder.setText(R.id.tv_username, item.userNickname);
        holder.setText(R.id.tv_release_time, item.getCreateTime());
        holder.setGone(R.id.tv_praise, item.up);
        holder.setText(R.id.tv_content, item.getContent());
        RecyclerView recyclerView = holder.getView(R.id.rv_comment);
        LinearLayoutManager layoutManager = new LinearLayoutManager(mContext);
        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerView.setLayoutManager(layoutManager);
        CommentImageAdapter imageAdapter = new CommentImageAdapter();
        recyclerView.setAdapter(imageAdapter);
        imageAdapter.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                //  查看大图
                preview.onPreview(imageAdapter.getItem(i));
            }
        });
    }

    private OnPicturePreview preview;

    public void setOnPicturePreview(OnPicturePreview preview) {
        this.preview = preview;
    }
    public interface OnPicturePreview {
        void onPreview(String url);
    }
}


