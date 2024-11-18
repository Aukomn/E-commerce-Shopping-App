package com.yijiago.ecstore.platform.home.provider;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.Link;
import com.yijiago.ecstore.platform.home.bean.ListBean;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.WidgetsSkipHelper;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

//首页挂件--跑马灯消息
public class BulletinProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    //背景色
    String backgroundColor;
    private boolean showChoice;

    public BulletinProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }
    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_BULLETIN;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_bulletin;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        backgroundColor = module.getTemplateVariable().getBackgroundColor();
        showChoice = item.getModuleListBean().getShowChoice();
        /*if(!StringUtil.isEmpty(backgroundColor)) {
            helper.setBackgroundColor(R.id.ly_item,Color.parseColor(backgroundColor));
            helper.setBackgroundColor(R.id.rl_lower_spacing,Color.parseColor(backgroundColor));
        }*/
        RelativeLayout bulletin_bg = helper.getView(R.id.bulletin_bg);
        TextView bulletin_text = helper.getView(R.id.bulletin_text);

        if(!StringUtil.isEmpty(module.getTemplateVariable().getBackgroundImg())){
            Glide.with(mFragment).asBitmap().load(module.getTemplateVariable().getBackgroundImg()).into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                    Drawable drawable = new BitmapDrawable(resource);
                    bulletin_bg.setBackground(drawable);
                }
            });
        }

        if(!StringUtil.isEmpty(module.getTemplateVariable().getFontColor())){
            bulletin_text.setTextColor(Color.parseColor(module.getTemplateVariable().getFontColor()));
        }
        List<String> listOfStrings = module.getTemplateVariable().getList();
        List<ListBean> listOfBeans = new ArrayList<>();
        if (!listOfStrings.isEmpty()) {
            String jsonString = listOfStrings.get(0); // 获取第一个（也是唯一一个）JSON字符串
            // 直接解析为JSONArray，然后转换为List<ListBean>
            ListBean bean = JSON.parseObject(jsonString, ListBean.class);
            listOfBeans.add(bean);
        }
        if(listOfBeans.size() == 0){
            return;
        }
        if(!StringUtil.isEmpty(listOfBeans.get(0).getIcon())){
            helper.loadImage(R.id.bulletin_icon, mContext, urlSwitch(listOfBeans.get(0).getIcon()));
        }
        helper.setText(R.id.bulletin_text,  listOfBeans.get(0).getText()+"                                                                                               ")
                .setOnClickListener(R.id.bulletin_bg, view -> {
                    /*WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                    Link link = module.getTemplateVariable().getLink();
                    link.setShowChoice(showChoice);
                    widgetsSkipHelper.skipFragment(link);*/
                });
    }

    public String urlSwitch(String url) {
        if (!url.startsWith("https:")) {
            url = "https://" + url;
        }
        return url;
    }
}
