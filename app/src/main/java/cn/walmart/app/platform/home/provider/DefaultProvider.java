package cn.walmart.app.platform.home.provider;


import com.chad.library.adapter.base.provider.BaseItemProvider;
import cn.walmart.app.R;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

//首页挂件--默认挂件
public class DefaultProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    @Override
    public int viewType() {
        return CmsHomeAdapter.DEFAULT_TYPE;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_default;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {

    }

}
