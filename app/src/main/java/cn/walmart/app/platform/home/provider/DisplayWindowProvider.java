package cn.walmart.app.platform.home.provider;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.provider.BaseItemProvider;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

/**
 * 首页橱窗组件
 */
public class DisplayWindowProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private final BaseFragment mFragment;

    @Override
    public int viewType() {
        return CmsHomeAdapter.DISPLAY_WINDOW;
    }

    @Override
    public int layout() {
        return R.layout.provider_home_display_window2;
    }

    public DisplayWindowProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public void convert(@NonNull BaseViewHolderExt holder, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean moduleListBean = item.getModuleListBean();
        TemplateVariableBean templateVariableBean = moduleListBean.getTemplateVariable();

    }
}
