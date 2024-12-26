package cn.walmart.app.platform.home.provider;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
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
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.utils.ColorUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.WidgetsSkipHelper;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

//首页挂件--标题
public class TitleProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private final BaseFragment mFragment;
    //背景色
    String pageBgColor;
    private boolean showChoice;
    private boolean showYun;

    public TitleProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_TITLE;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_title;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        pageBgColor = item.getModuleListBean().getPageBgColor();
        showChoice = item.getModuleListBean().getShowChoice();
        showYun = item.getModuleListBean().getShowYun();
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        RelativeLayout bulletin_bg = helper.getView(R.id.ly_title);
        RelativeLayout bulletin_bg2 = helper.getView(R.id.ly_title2);
        TemplateVariableBean templateVariable = module.getTemplateVariable();
        if(!StringUtil.isEmpty(pageBgColor)) {
            bulletin_bg.setBackgroundColor(Color.parseColor(pageBgColor));
        }
        //背景
        if (!StringUtil.isEmpty(templateVariable.getBackgroundImg())) {
            Glide.with(mFragment).asBitmap().load(templateVariable.getBackgroundImg()).into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                    Drawable drawable = new BitmapDrawable(resource);
                    bulletin_bg2.setBackground(drawable);
                }
            });
        }else {
            bulletin_bg2.setBackground(null);
        }
        if (!TextUtils.isEmpty(templateVariable.getTitleBgColor())) {
            bulletin_bg.setBackgroundColor(Color.parseColor(templateVariable.getTitleBgColor()));
            //bulletin_bg2.setBackgroundColor(Color.parseColor(templateVariable.getTitleBgColor()));
        }

        //字体颜色
        final int TitleColor = ColorUtil.hex2Int(module.getTemplateVariable().getColor()
                , mContext.getResources().getColor(R.color.color_333333));

        RelativeLayout ly_title = helper.getView(R.id.ly_title);
        //居左，居中，居右
        String titlePosition = templateVariable.getTitlePosition();
        //模板1，模板2
        int titleType = templateVariable.getTitleType();

        //设置图片，如果有的话
        ImageView left_icon = helper.getView(R.id.left_icon);
        if (!StringUtil.isEmpty(templateVariable.getLeftUrl())) {
            helper.loadImage(R.id.left_icon, mContext, module.getTemplateVariable().getLeftUrl());
        }
        ImageView right_icon = helper.getView(R.id.right_icon);
        if (!StringUtil.isEmpty(templateVariable.getRightUrl())) {
            helper.loadImage(R.id.right_icon, mContext, module.getTemplateVariable().getRightUrl());
        }

        //设置标题文字以及颜色,大小
        TextView title_text = helper.getView(R.id.title_text);
        if (!StringUtil.isEmpty(templateVariable.getTitleName())) {
            helper.setText(R.id.title_text, templateVariable.getTitleName())
                    .setTextColor(R.id.title_text, TitleColor);
            title_text.setTextSize(templateVariable.getFontSize());
        }else{
            helper.setText(R.id.title_text, "");
        }

        //设置副标题文字以及颜色
        TextView title_sub = helper.getView(R.id.title_sub);
        if (!StringUtil.isEmpty(templateVariable.getSubtitle())) {
            helper.setText(R.id.title_sub, templateVariable.getSubtitle())
                    .setTextColor(R.id.title_sub, TitleColor);
        }

        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams
                (ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams
                (ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams
                (ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        RelativeLayout.LayoutParams layoutParams4 = new RelativeLayout.LayoutParams
                (ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        //处理模板一
        if (titleType == 1) {
            //图片不显示
            left_icon.setVisibility(View.GONE);
            right_icon.setVisibility(View.GONE);
            if ("left".equals(titlePosition)) {
                layoutParams.addRule(RelativeLayout.CENTER_VERTICAL);
                layoutParams.addRule(RelativeLayout.ALIGN_LEFT);
                title_text.setLayoutParams(layoutParams);
            }
            if ("center".equals(titlePosition)) {
                //默认样式，不用处理
                layoutParams.addRule(RelativeLayout.CENTER_HORIZONTAL);
                layoutParams.addRule(RelativeLayout.CENTER_VERTICAL);
                title_text.setLayoutParams(layoutParams);
                layoutParams2.addRule(RelativeLayout.CENTER_VERTICAL);
                layoutParams2.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                title_sub.setLayoutParams(layoutParams2);
            }
            if ("right".equals(titlePosition)) {
                layoutParams.addRule(RelativeLayout.CENTER_VERTICAL);
                layoutParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                title_text.setLayoutParams(layoutParams);
                layoutParams2.addRule(RelativeLayout.CENTER_VERTICAL);
                layoutParams2.addRule(RelativeLayout.ALIGN_LEFT);
                title_sub.setLayoutParams(layoutParams2);
            }

        }

        //处理模板二
        if (titleType == 2) {
            if ("left".equals(titlePosition)) {
                left_icon.setVisibility(View.VISIBLE);
                right_icon.setVisibility(View.GONE);

                layoutParams.addRule(RelativeLayout.CENTER_VERTICAL);
                layoutParams.addRule(RelativeLayout.ALIGN_LEFT);
                layoutParams.setMargins(0, 0, 20, 0);
                left_icon.setLayoutParams(layoutParams);
                layoutParams2.addRule(RelativeLayout.RIGHT_OF, R.id.left_icon);
                layoutParams2.addRule(RelativeLayout.CENTER_VERTICAL);
                title_text.setLayoutParams(layoutParams2);

            }
            if ("center".equals(titlePosition)) {
                //默认样式，不用处理（需要处理，刷新复用会变）
                left_icon.setVisibility(View.VISIBLE);
                right_icon.setVisibility(View.VISIBLE);

                layoutParams.addRule(RelativeLayout.CENTER_HORIZONTAL);
                layoutParams.addRule(RelativeLayout.CENTER_VERTICAL);
                title_text.setLayoutParams(layoutParams);
                layoutParams2.addRule(RelativeLayout.CENTER_VERTICAL);
                layoutParams2.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                title_sub.setLayoutParams(layoutParams2);
                layoutParams3.addRule(RelativeLayout.LEFT_OF, R.id.title_text);
                layoutParams3.addRule(RelativeLayout.CENTER_VERTICAL);
                layoutParams3.setMargins(0, 0, 20, 0);
                left_icon.setLayoutParams(layoutParams3);
                layoutParams4.addRule(RelativeLayout.RIGHT_OF, R.id.title_text);
                layoutParams4.addRule(RelativeLayout.CENTER_VERTICAL);
                layoutParams4.setMargins(20, 0, 0, 0);
                right_icon.setLayoutParams(layoutParams4);
            }
            if ("right".equals(titlePosition)) {
                left_icon.setVisibility(View.GONE);
                right_icon.setVisibility(View.VISIBLE);

                layoutParams.addRule(RelativeLayout.CENTER_VERTICAL);
                layoutParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                layoutParams.setMargins(20, 0, 0, 0);
                right_icon.setLayoutParams(layoutParams);
                layoutParams2.addRule(RelativeLayout.LEFT_OF, R.id.right_icon);
                layoutParams2.addRule(RelativeLayout.CENTER_VERTICAL);
                title_text.setLayoutParams(layoutParams2);
                layoutParams3.addRule(RelativeLayout.CENTER_VERTICAL);
                layoutParams3.addRule(RelativeLayout.ALIGN_LEFT);
                title_sub.setLayoutParams(layoutParams3);

            }

        }

        //跳转
        helper.setOnClickListener(R.id.ly_title, view -> {
            WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
            LinkBean link = module.getTemplateVariable().getLink();
            /*link.setShowChoice(showChoice);
            link.setShowYun(showYun);
            widgetsSkipHelper.skipFragment(link);*/
            LinkDataUtil.setLinkClick(mFragment,link);
        });

    }
}
