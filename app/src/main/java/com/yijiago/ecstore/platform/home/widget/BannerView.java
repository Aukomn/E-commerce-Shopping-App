package com.yijiago.ecstore.platform.home.widget;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.home.bean.PictureListBean;
import com.yijiago.ecstore.platform.home.bean.PlatformPageSectionMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.fragment.PlatformHomeFragment;
import com.yijiago.ecstore.widget.RatioImageView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.indicator.CircleIndicator;

import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

//首页banner
public class BannerView extends LinearLayout {

    private SupportFragment mFragment;

    public BannerView(@NonNull Context context) {
        super(context);
    }

    public BannerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public BannerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
    }


    public void setMultiItem(BaseViewHolderExt helper, PlatformPageSectionMultiItem item, SupportFragment fragment) {
        mFragment = fragment;
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        LinearLayout linearLayout = helper.getView(R.id.ly_banner_bg);
        Banner mBannerLy = helper.getView(R.id.ly_banner);
        if (module == null
                || module == null
                || module.getTemplateVariable().getPictureList() == null
                || module.getTemplateVariable().getPictureList().size() == 0) {
            mBannerLy.setVisibility(View.GONE);
            return;
        }

        //单独处理一下,Src为空的情况
        if("".equals(module.getTemplateVariable().getPictureList().get(0).getSrc())){
            linearLayout.setVisibility(View.GONE);
            return;
        }
        Log.v("acc2","data.getSrc()=="+module.getTemplateVariable().getPictureList().get(0).getSrc()+"==");
        final List<PictureListBean> pictureListBean = module.getTemplateVariable().getPictureList();

        BannerItemAdapter mBannerAdapter = new BannerItemAdapter(pictureListBean);
        /*mBannerAdapter.setOnBannerListener((OnBannerListener<NewWidgets.ParamsBean.PicBean>) (data, position) -> {
            startWebPage(data.getLinktarget());
        });*/

        mBannerLy.setVisibility(View.VISIBLE);
        mBannerLy.setIndicator(new CircleIndicator(getContext()));
        mBannerLy.setAdapter(mBannerAdapter);

    }

    class BannerItemAdapter extends BannerAdapter<PictureListBean, BaseViewHolderExt> {

        public BannerItemAdapter(List<PictureListBean> datas) {
            super(datas);
            Log.v("acc","1111");
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(getContext(), R.layout.fragment_new_home_image_item, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);
            Log.v("acc","22222");
            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, PictureListBean data, int position, int size) {
            RatioImageView imageView = holder.getView(R.id.iv_banner_picture);
//            imageView.setRatio(0.587f);// 设计稿比例
            imageView.setRatio(0.443f);
            Log.v("acc","data.getSrc()=="+data.getSrc());
            holder.loadImage(R.id.iv_banner_picture, getContext(), data.getSrc());
        }
    }

}
