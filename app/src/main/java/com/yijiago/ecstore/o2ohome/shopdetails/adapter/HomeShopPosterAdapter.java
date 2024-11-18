package com.yijiago.ecstore.o2ohome.shopdetails.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PosterListBean;
import com.yijiago.ecstore.widget.RatioImageView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.youth.banner.adapter.BannerAdapter;

import java.util.List;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 店铺海报页
 */
public class HomeShopPosterAdapter extends BannerAdapter<PosterListBean.DataBean.PostersBean, BaseViewHolderExt> {

    private Fragment fragment;
    private View.OnClickListener onClickListener;

    public HomeShopPosterAdapter(Fragment fragment, List<PosterListBean.DataBean.PostersBean> datas, View.OnClickListener onClickListener) {
        super(datas);
        this.fragment = fragment;
        this.onClickListener = onClickListener;
    }

    @Override
    public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
        return new BaseViewHolderExt(LayoutInflater.from(parent.getContext()).inflate(R.layout.fragment_mine_ad_item,parent,false));
    }

    @Override
    public void onBindView(BaseViewHolderExt holder, PosterListBean.DataBean.PostersBean data, int position, int size) {
        ImageView imageView = holder.getView(R.id.iv_iamge);
        holder.loadImage(R.id.iv_iamge, fragment.getContext(), data.getPosterUrl());
        if (onClickListener != null) {
            imageView.setTag(data);
            imageView.setOnClickListener(onClickListener);
        }
    }
}
