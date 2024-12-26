package cn.walmart.app.platform.home.provider;


import android.graphics.Color;
import android.webkit.WebView;
import android.widget.LinearLayout;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

//首页挂件--富文本
public class RichTextProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private final BaseFragment mFragment;

    public RichTextProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }
    @Override
    public int viewType() {
        return CmsHomeAdapter.RICH_TEXT;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_rich_text;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        LinearLayout ly_item = helper.getView(R.id.ly_item);

        WebView webview = helper.getView(R.id.webview);

        if(!StringUtil.isEmpty(templateVariableBean.getBgColor())){
            webview.setBackgroundColor(Color.parseColor(templateVariableBean.getBgColor()));
        }
        if(!StringUtil.isEmpty(templateVariableBean.getContent())) {
            String data = "<style>img{ max-width:100%; height:auto }*{margin:0;padding:0}</style>" + templateVariableBean.getContent();
            webview.loadData(data, "text/html", "UTF-8");
        }

    }

}
