package com.yijiago.ecstore.group.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.group.bean.GroupBannerBean;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.group.fragment.PeriodAllGoodsFragment;
import com.yijiago.ecstore.group.fragment.PeriodAllGoodsOldFragment;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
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
public class GroupListBannerLayoutView extends LinearLayout {
    private PeriodAllGoodsFragment mFragment;

    public GroupListBannerLayoutView(@NonNull Context context) {
        super(context);
    }

    public GroupListBannerLayoutView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public GroupListBannerLayoutView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
    }

    public void setMultiItem(Banner mBannerLy, List<GroupGoodsListBean.ProductSubInfoVOSBean> item, PeriodAllGoodsFragment fragment) {
        mFragment = fragment;
        if (item == null || item.size() == 0) {
            mBannerLy.setVisibility(View.GONE);
            this.setVisibility(View.GONE);
            return;
        }

        //单独处理一下,Src为空的情况
        if ("".equals(item.get(0).getProductImg())) {
            this.setVisibility(View.GONE);
            return;
        }

        BannerItemAdapter mBannerAdapter = new BannerItemAdapter(item);
        mBannerAdapter.setOnBannerListener(new OnBannerListener<GroupGoodsListBean.ProductSubInfoVOSBean>() {
            @Override
            public void OnBannerClick(GroupGoodsListBean.ProductSubInfoVOSBean data, int position) {
                mFragment.start(GoodsDetailFragment.newInstance(data.getProductId()));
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

    class BannerItemAdapter extends BannerAdapter<GroupGoodsListBean.ProductSubInfoVOSBean, BaseViewHolderExt> {

        public BannerItemAdapter(List<GroupGoodsListBean.ProductSubInfoVOSBean> datas) {
            super(datas);
            Log.v("acc", "1111");
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(getContext(), R.layout.fragment_new_home_image_item, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);
            Log.v("acc", "22222");
            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder,GroupGoodsListBean.ProductSubInfoVOSBean data, int position, int size) {
            RatioImageView imageView = holder.getView(R.id.iv_banner_picture);
//            imageView.setRatio(0.587f);// 设计稿比例
            //imageView.setRatio(0.443f);
            Log.v("acc", "data.getSrc()==" + data.getProductImg());
            RoundedCorners roundedCorners = new RoundedCorners(20);//圆角为20
            RequestOptions options = RequestOptions.bitmapTransform(roundedCorners);
            Glide.with(mFragment).asBitmap().apply(options).load(data.getProductImg()).into(imageView);
            //holder.loadImage(R.id.iv_banner_picture, getContext(), data.getProductImg());
        }
    }

}
