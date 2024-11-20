package cn.walmart.app.platform.home.provider;


import android.graphics.Color;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.sobot.chat.utils.ScreenUtils;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.utils.SizeUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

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
