package com.yijiago.ecstore.group.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.group.bean.GroupBannerBean;
import com.yijiago.ecstore.platform.home.bean.PictureListBean;
import com.yijiago.ecstore.platform.home.bean.PlatformPageSectionMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.RatioImageView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.indicator.CircleIndicator;
import com.youth.banner.listener.OnBannerListener;

import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

/**
 * 活动页 --  联盛团banner
 */
public class GroupBannerLayoutView extends LinearLayout {

    private SupportFragment mFragment;

    public GroupBannerLayoutView(@NonNull Context context) {
        super(context);
    }

    public GroupBannerLayoutView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public GroupBannerLayoutView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
    }


    public void setMultiItem(Banner mBannerLy, List<GroupBannerBean.GroupBannerItem> item, SupportFragment fragment) {
        mFragment = fragment;
        if (item == null || item.size() == 0) {
            mBannerLy.setVisibility(View.GONE);
            this.setVisibility(View.GONE);
            return;
        }

        //单独处理一下,Src为空的情况
        if ("".equals(item.get(0).getImageUrl())) {
            this.setVisibility(View.GONE);
            return;
        }

        BannerItemAdapter mBannerAdapter = new BannerItemAdapter(item);
        mBannerAdapter.setOnBannerListener(new OnBannerListener<GroupBannerBean.GroupBannerItem>() {
            @Override
            public void OnBannerClick(GroupBannerBean.GroupBannerItem data, int position) {
                startWebPage(data.getLinkUrl());
            }
        });

        mBannerLy.setVisibility(View.VISIBLE);
        mBannerLy.setIndicator(new CircleIndicator(getContext()));
        mBannerLy.setAdapter(mBannerAdapter);

    }

    /**
     * banner点击跳转
     */
    private void startWebPage(String url) {
        ToastUtil.alert(getContext(), "此功能还在需求确认" + url);
       //start(new YJGWebFragment.Builder().setUrl(url).build());
    }

    class BannerItemAdapter extends BannerAdapter<GroupBannerBean.GroupBannerItem, BaseViewHolderExt> {

        public BannerItemAdapter(List<GroupBannerBean.GroupBannerItem> datas) {
            super(datas);
            Log.v("acc", "1111");
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(getContext(), R.layout.fragment_group_banner_image_item, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);
            Log.v("acc", "22222");
            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, GroupBannerBean.GroupBannerItem data, int position, int size) {
            RatioImageView imageView = holder.getView(R.id.iv_banner_picture);
//            imageView.setRatio(0.587f);// 设计稿比例
//            imageView.setRatio(0.443f);
            Log.v("acc", "data.getSrc()==" + data.getImageUrl());
            holder.loadImage(R.id.iv_banner_picture, getContext(), data.getImageUrl());
        }
    }

}
