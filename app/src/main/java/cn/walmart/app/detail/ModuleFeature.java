package cn.walmart.app.detail;

import android.view.View;
import android.webkit.WebView;
import android.widget.LinearLayout;

import java.util.Locale;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.ModuleFeatureBinding;

public class ModuleFeature {

    private ModuleFeatureBinding binding;
    private final HyperBaseFragment fragment;
    private final GoodsDetailViewModel viewModel;

    public ModuleFeature(HyperBaseFragment fragment, GoodsDetailViewModel viewModel, ModuleFeatureBinding binding) {
        this.binding = binding;
        this.fragment = fragment;
        this.viewModel = viewModel;
        initViewModel();
    }

    private void initViewModel() {

        viewModel.goodsFeature.observe(fragment, it -> {

            if (fragment.getContext() == null) return;

            binding.webFeatureLayout.removeAllViews();
            if (it == null || it.isEmpty()) {
                binding.groupGoodsFeature.setVisibility(View.GONE);
                return;
            }
            binding.groupGoodsFeature.setVisibility(View.VISIBLE);
            StringBuilder builder = new StringBuilder("<head><style>img{max-width: 100%; width:auto; height: auto;}</style></head>");
            for (String content : it) {
                if (!content.contains("<p>") && !content.contains("<img>") && (content.contains(".jpg") || content.contains(".png") || content.contains(".jpeg"))) {
                    builder.append(String.format(Locale.getDefault(), "<img src='%s' />", content));
                } else {
                    builder.append(content.replaceAll("<p>", "").replaceAll("</p>", ""));
                }
                builder.append("<br/>");
            }
            WebView webView = new WebView(fragment.getContext());
            webView.loadDataWithBaseURL(null, builder.toString(), "text/html", "UTF-8", null);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -1);
            webView.setLayoutParams(params);
            webView.setNestedScrollingEnabled(false);
            binding.webFeatureLayout.addView(webView);

        });
    }

    public void onDestroyView() {
        binding = null;
    }

}
