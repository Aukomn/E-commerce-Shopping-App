package com.yijiago.ecstore.platform.usercenter.adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.group.bean.GroupBannerBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PosterListBean;
import com.yijiago.ecstore.platform.usercenter.bean.UserCenterHomePageAdPager;
import com.yijiago.ecstore.widget.RatioImageView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.youth.banner.adapter.BannerAdapter;

import java.util.List;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 个人中心 - banner适配器
 */
public class RecommendationItemAdapter extends BannerAdapter<UserCenterHomePageAdPager.DataBean.PERSIONALHOMEPAGEBean, BaseViewHolderExt> {

    private Fragment fragment;
    private View.OnClickListener onClickListener;

    public RecommendationItemAdapter(Fragment fragment, List<UserCenterHomePageAdPager.DataBean.PERSIONALHOMEPAGEBean> datas, View.OnClickListener onClickListener) {
        super(datas);
        this.fragment = fragment;
        this.onClickListener = onClickListener;
    }

    @Override
    public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
        return new BaseViewHolderExt(LayoutInflater.from(parent.getContext()).inflate(R.layout.fragment_mine_ad_item,parent,false));
    }

    @Override
    public void onBindView(BaseViewHolderExt holder, UserCenterHomePageAdPager.DataBean.PERSIONALHOMEPAGEBean data, int position, int size) {
        ImageView imageView = holder.getView(R.id.iv_iamge);
        holder.loadImage(R.id.iv_iamge, fragment.getContext(), data.getImageUrl());
        if (onClickListener != null) {
            imageView.setTag(data);
            imageView.setOnClickListener(onClickListener);
        }
    }
}

