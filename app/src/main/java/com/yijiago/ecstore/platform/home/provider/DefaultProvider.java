package com.yijiago.ecstore.platform.home.provider;


import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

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
