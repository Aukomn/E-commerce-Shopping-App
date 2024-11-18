package com.yijiago.ecstore.platform.home.provider;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.ImagesBean;
import com.yijiago.ecstore.platform.home.bean.Link;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.ScreenUtils;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.WidgetsSkipHelper;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.view.MaxHeightRecyclerView;

import java.util.List;

//首页挂件--单列多图
public class MultiPicProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    //背景色
    String pageBgColor;
    private boolean showChoice;
    private boolean showYun;

    public MultiPicProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_MULTI_PIC;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_multi_pic;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        MaxHeightRecyclerView mRecyclerView = helper.getView(R.id.rv_recommendation_goods);
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        pageBgColor = module.getPageBgColor();
        showChoice = item.getModuleListBean().getShowChoice();
        showYun = item.getModuleListBean().getShowYun();
        if (!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.ly_multi_pic_bg, Color.parseColor(pageBgColor));
            helper.setBackgroundColor(R.id.rl_lower_spacing, Color.parseColor(pageBgColor));
            helper.setBackgroundColor(R.id.rv_recommendation_goods, Color.parseColor(pageBgColor));
        }
        List<ImagesBean> images = module.getTemplateVariable().getImages();
        int margin = module.getTemplateVariable().getMargin();

        //适配器
        final BaseQuickAdapter mAdapter = new BaseQuickAdapter<ImagesBean, BaseViewHolderExt>(
                R.layout.fragment_new_home_goods_multi_column_item
                , images) {
            @Override
            protected void convert(@NonNull BaseViewHolderExt helper, ImagesBean item) {
                //helper.loadImage(R.id.iv_recommendation_banner, mContext, item.getSrc());


                /*if (item.getSrc().indexOf("gif")!=-1) {
                    helper.loadImage(R.id.iv_recommendation_banner, mContext, item.getSrc());
                } else {*/


                    ImageView imageView = helper.getView(R.id.iv_recommendation_banner);

                    Log.e("liansheng", "=============圖片==============");

                    int screenWidth = ScreenUtils.getScreenWidth();

                    int itemWidth = screenWidth;

                    Glide.with(mFragment).asBitmap().load(item.getSrc()).into(new SimpleTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            int width = resource.getWidth();
                            int height = resource.getHeight();
                            LinearLayout linearLayout = helper.getView(R.id.ly_item);
                            if (linearLayout != null) {
                                ViewGroup.LayoutParams params = linearLayout.getLayoutParams();
                                params.width = LinearLayout.LayoutParams.MATCH_PARENT;
                                ;
                                params.height = itemWidth * height / width;
                                linearLayout.setLayoutParams(params);
                                if (item.getSrc().indexOf("gif")!=-1) {
                                    helper.loadImage(R.id.iv_recommendation_banner, mContext, item.getSrc());
                                }else {
                                    resource = zoomImg(resource, screenWidth, params.height);
                                    imageView.setImageBitmap(resource);
                                }
                            }
                        }
                    });


                //}

                helper.setOnClickListener(R.id.ly_item, new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                        Link link = item.getLink();
                        link.setShowChoice(showChoice);
                        link.setShowYun(showYun);
                        widgetsSkipHelper.skipFragment(link);
                    }
                });


            }
        };
        if (mRecyclerView.getItemDecorationCount() == 0) {
            // recyclerview 回收导致重复添加 ItemDecoration
            mRecyclerView.addItemDecoration(new HorizontalDividerItemDecoration.Builder(mContext)
                    .size((int) (SizeUtil.pxFormDip(margin / 2, mContext)))
                    .colorResId(R.color.color_transparent)
                    .build());
        }

        LinearLayoutManager manager = new LinearLayoutManager(mContext, LinearLayoutManager.VERTICAL,
                false);
        mRecyclerView.setLayoutManager(manager);
        mRecyclerView.setAdapter(mAdapter);
    }

    //改变bitmap尺寸的方法
    public static Bitmap zoomImg(Bitmap bm, int newWidth, int newHeight) {
        // 获得图片的宽高
        int width = bm.getWidth();
        int height = bm.getHeight();
        // 计算缩放比例
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        // 取得想要缩放的matrix参数
        Matrix matrix = new Matrix();
        matrix.postScale(scaleWidth, scaleHeight);
        // 得到新的图片
        Bitmap newbm = Bitmap.createBitmap(bm, 0, 0, width, height, matrix, true);
        return newbm;
    }

}