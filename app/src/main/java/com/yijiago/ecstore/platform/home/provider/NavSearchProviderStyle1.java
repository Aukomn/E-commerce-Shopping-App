package com.yijiago.ecstore.platform.home.provider;



import android.graphics.Color;
import android.widget.LinearLayout;

import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.BackgroundBean;
import com.yijiago.ecstore.platform.home.bean.BtnShowBean;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.TemplateVariableBean;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;


//导航搜索框样式一
public class NavSearchProviderStyle1 extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;

    public NavSearchProviderStyle1(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }
    @Override
    public int viewType() {
        return CmsHomeAdapter.NAV_SEARCH_1;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_nav_search_type1;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        final TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        LinearLayout ly_search_bar = helper.getView(R.id.ly_search_bar);
        //背景图
        BackgroundBean backgroundBean = templateVariableBean.getBackground();
        if(backgroundBean != null){
            String color = backgroundBean.getColor();
            if (!StringUtil.isEmpty(color)){
                ly_search_bar.setBackgroundColor(Color.parseColor(color));
            }
        }
        //搜索按钮
        String searchIcon = templateVariableBean.getSearchIcon();
        if(!StringUtil.isEmpty(searchIcon)){
            helper.loadImage(R.id.tv_search_icon,mContext,searchIcon);
        }
        //扫码按钮
        String scanIcon = templateVariableBean.getScanIcon();
        if(!StringUtil.isEmpty(scanIcon)){
            helper.loadImage(R.id.iv_scan_icon,mContext,scanIcon);
        }
        //搜索提示文字
        String searchTxt = templateVariableBean.getSearchTxt();
        if(!StringUtil.isEmpty(searchTxt)){
            helper.setText(R.id.search_tips,searchTxt);
        }

        BtnShowBean btnShow = templateVariableBean.getBtnShow();
        if(btnShow != null){
            helper.setGone(R.id.iv_scan_icon,btnShow.getDisplayScan())
                    .setGone(R.id.iv_location_icon,btnShow.getDisplayLocation())
                    .setGone(R.id.ly_message,btnShow.getDisplayNews());
        }


    }

}
