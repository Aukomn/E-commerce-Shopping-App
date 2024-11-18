package com.yijiago.ecstore.platform.home.provider;


import android.content.Context;
import android.graphics.Color;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.Link;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.SlideShowBean;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.WidgetsSkipHelper;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

//首页挂件--单行多图
public class SlideProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    //背景色
    String pageBgColor;
    private boolean showChoice;
    private boolean showYun;

    public SlideProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_SLIDE_SHOW;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_slide_show;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        RecyclerView mRecyclerView = helper.getView(R.id.rv_recommendation_goods);
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        pageBgColor = module.getPageBgColor();
        showChoice = module.getShowChoice();
        showYun = module.getShowYun();
        if(!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.ly_slide_bg, Color.parseColor(pageBgColor));
            helper.setBackgroundColor(R.id.rl_lower_spacing,Color.parseColor(pageBgColor));
            helper.setBackgroundColor(R.id.rv_recommendation_goods,Color.parseColor(pageBgColor));
        }
        List<SlideShowBean> images = module.getTemplateVariable().getItems();
        int imgWidth = module.getTemplateVariable().getImgWidth();

        //适配器
        final BaseQuickAdapter mAdapter = new BaseQuickAdapter<SlideShowBean, BaseViewHolderExt>(
                R.layout.fragment_new_home_goods_multi_line_item, images) {
            @Override
            protected void convert(@NonNull BaseViewHolderExt helper, SlideShowBean item) {
                if(!StringUtil.isEmpty(pageBgColor)) {
                    helper.setBackgroundColor(R.id.ly_item, Color.parseColor(pageBgColor));
                }
                helper.loadImage(R.id.iv_recommendation_banner, mContext, item.getSrc())
                        .setOnClickListener(R.id.ly_item, v -> {
                            WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                            Link link = item.getLink();
                            link.setShowChoice(showChoice);
                            link.setShowYun(showYun);
                            widgetsSkipHelper.skipFragment(link);
                        });
                //宽度按比例设置，高度自动自适应了
                ImageView imageView = helper.getView(R.id.iv_recommendation_banner);
                int mItemWidth = getScreenWidth(mContext) * imgWidth / 100;
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(mItemWidth, LinearLayout.LayoutParams.WRAP_CONTENT);
                imageView.setLayoutParams(params);


            }
        };

        LinearLayoutManager manager = new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL,
                false);
        mRecyclerView.setLayoutManager(manager);
        mRecyclerView.setAdapter(mAdapter);
    }

    /**
     * 获取屏幕宽度；
     */
    public static int getScreenWidth(Context context) {
        return context.getApplicationContext().getResources()
                .getDisplayMetrics().widthPixels;
    }
}