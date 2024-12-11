package cn.walmart.app.platform.home.provider;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.provider.BaseItemProvider;

import cn.walmart.app.LinkDataUtil;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.Link;
import cn.walmart.app.platform.home.bean.LinkBean;
import cn.walmart.app.platform.home.bean.PictureListBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.SizeUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.WidgetsSkipHelper;
import cn.walmart.app.widget.RatioImageView;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.indicator.CircleIndicator;
import com.youth.banner.listener.OnPageChangeListener;

import java.util.ArrayList;
import java.util.List;

//首页挂件--轮播图
public class BannerProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    //轮播高度
    //int height;
    //风格
    //int manner;
    //样式
    int style;
    //背景色
    String pageBgColor;
    private boolean showChoice;
    private boolean showYun;

    public BannerProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }
    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_BANNER;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_header;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        pageBgColor = module.getPageBgColor();
        showChoice = item.getModuleListBean().getShowChoice();
        showYun = item.getModuleListBean().getShowYun();

        RelativeLayout rl_lower_spacing = helper.getView(R.id.rl_lower_spacing);
        if(!StringUtil.isEmpty(pageBgColor)) {
            rl_lower_spacing.setBackgroundColor(Color.parseColor(pageBgColor));
        }

        TextView indicate = helper.getView(R.id.tv_indicator);
        RelativeLayout rl_num_indicator = helper.getView(R.id.rl_num_indicator);

        Banner mBannerLy = helper.getView(R.id.ly_banner);
        if (module == null
                || module == null
                || module.getTemplateVariable().getPictureList() == null
                || module.getTemplateVariable().getPictureList().size() == 0) {
            mBannerLy.setVisibility(View.GONE);
            return;
        }
        int manner = module.getTemplateVariable().getManner();
        style = module.getTemplateVariable().getStyle();

        int height = module.getTemplateVariable().getHeight();
        RelativeLayout rl_banner = helper.getView(R.id.rl_banner);
        ViewGroup.LayoutParams params=rl_banner.getLayoutParams();
        params.height = SizeUtil.pxFormDip(height/2,mContext);
        rl_banner.setLayoutParams(params);


        final List<PictureListBean> pictureListBean = module.getTemplateVariable().getPictureList();
        setIndicate(1, pictureListBean.size(), indicate);

        BannerItemAdapter mBannerAdapter = new BannerItemAdapter(pictureListBean, manner, height);

        mBannerLy.addOnPageChangeListener(new OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                setIndicate(position + 1, pictureListBean.size(), indicate);
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });

        mBannerLy.setVisibility(View.VISIBLE);
        if(style == 1){
            mBannerLy.setIndicator(new CircleIndicator(mContext));
        }else if(style == 2){
            rl_num_indicator.setVisibility(View.VISIBLE);
        }

        mBannerLy.setAdapter(mBannerAdapter);
    }

    class BannerItemAdapter extends BannerAdapter<PictureListBean, BaseViewHolderExt> {
        int manner;
        int height;
        public BannerItemAdapter(List<PictureListBean> datas, int manner, int height) {
            super(datas);
            this.manner = manner;
            this.height = height;
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(mContext, R.layout.provider_widgets_banner_image_item, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);
            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, PictureListBean data, int position, int size) {

            RelativeLayout rl_banner_item = holder.getView(R.id.rl_banner_item);
            if(!StringUtil.isEmpty(pageBgColor)) {
                rl_banner_item.setBackgroundColor(Color.parseColor(pageBgColor));
            }

            LinearLayout ly_banner_bg = holder.getView(R.id.ly_banner_bg);
            ViewGroup.LayoutParams paramsBg=ly_banner_bg.getLayoutParams();
            paramsBg.height = SizeUtil.pxFormDip(height/2 - 30,mContext);
            ly_banner_bg.setLayoutParams(paramsBg);
            try {
            if(!StringUtil.isEmpty(data.getBackgroundImg())) {
                Glide.with(mFragment).asBitmap().load(data.getBackgroundImg()).into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        Drawable drawable = new BitmapDrawable(resource);
                        ly_banner_bg.setBackground(drawable);
                    }
                });
            }else {
                //因为ly_banner_bg只会创建datas.size()个数的对象，当渐变色这里的ly_banner_bg复用到了设置了背景色的ly_banner_bg时
                //ly_banner_bg.getBackground()得到的对象是BitmapDrawable，转为GradientDrawable会报错
                ly_banner_bg.setBackgroundResource(R.drawable.provider_widgets_banner_bg);
                GradientDrawable gd = (GradientDrawable) ly_banner_bg.getBackground();
                String bgColor = data.getColor();
                String bgEndColor = data.getEndcolor();
                if(data.getColorStyle() == 1){
                    if (!StringUtil.isEmpty(bgColor)) {
                        gd.setColor(Color.parseColor(bgColor));
                    }
                }else if(data.getColorStyle() == 2){
                    List<Integer> bgColorList = new ArrayList<>();
                    if (!StringUtil.isEmpty(bgColor)) {
                        bgColorList.add(Color.parseColor(bgColor));
                    }
                    if (!StringUtil.isEmpty(bgEndColor)) {
                        bgColorList.add(Color.parseColor(bgEndColor));
                    }
                    if(bgColorList.size() == 0){

                    }else if(bgColorList.size() == 1){
                        gd.setColor(bgColorList.get(0));
                    }else if(bgColorList.size() == 2){
                        int[] bgColors = new int[bgColorList.size()];
                        for (int i=0;i<bgColorList.size();i++){
                            bgColors[i] = bgColorList.get(i);
                        }
                        gd.setColors(bgColors);
                    }
                }
            }
            //风格2的时候也返回了背景颜色，但是不要显示
            if(manner == 2){
                ly_banner_bg.setVisibility(View.GONE);
            }

            RatioImageView imageView = holder.getView(R.id.iv_banner_picture);
            //不要这个比例了，下面设置了图片的高度，再加上这个会把图片弄变形
            //imageView.setRatio(0.443f);
            ViewGroup.LayoutParams imageViewParams = imageView.getLayoutParams();
            if(manner == 1){
                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) imageView.getLayoutParams();
                layoutParams.leftMargin = 24;
                layoutParams.rightMargin = 24;
                imageView.setLayoutParams(layoutParams);
            }
            imageViewParams.height = SizeUtil.pxFormDip(height/2,mContext);
            imageView.setLayoutParams(imageViewParams);

            holder.loadImage(R.id.iv_banner_picture, mContext, data.getSrc())
                    .setOnClickListener(R.id.iv_banner_picture,v -> {
                        WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                        LinkBean link = data.getLink();
                       /* link.setShowChoice(showChoice);
                        link.setShowYun(showYun);
                        widgetsSkipHelper.skipFragment(link);*/
                        LinkDataUtil.setLinkClick(mFragment,link);
                    });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void setIndicate(int first, int size, TextView indicate) {
        String string = first + "/" + size;
        SpannableString spanColor = new SpannableString(string);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(12)), 0, string.indexOf("/"), 0);
        indicate.setText(spanColor);
    }

}
