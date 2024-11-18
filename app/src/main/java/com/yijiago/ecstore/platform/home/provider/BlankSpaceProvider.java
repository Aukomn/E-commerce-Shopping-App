package com.yijiago.ecstore.platform.home.provider;


import android.graphics.Color;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.sobot.chat.utils.ScreenUtils;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.TemplateVariableBean;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

//首页挂件--辅助空白
public class BlankSpaceProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;

    public BlankSpaceProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }
    @Override
    public int viewType() {
        return CmsHomeAdapter.BLANK_SPACE;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_blank_space;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        final TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        int height = templateVariableBean.getHeight();
        String bgColor = templateVariableBean.getBgColor();
        RelativeLayout ly_blank_space = helper.getView(R.id.ly_blank_space);

        ViewGroup.LayoutParams params=ly_blank_space.getLayoutParams();
        params.height = SizeUtil.pxFormDip(height,mContext);
        ly_blank_space.setLayoutParams(params);

        if(!StringUtil.isEmpty(bgColor)) {
            ly_blank_space.setBackgroundColor(Color.parseColor(bgColor));
        }
    }
}
