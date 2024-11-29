package cn.walmart.app.detail;

import android.view.View;
import android.webkit.WebView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

import cn.walmart.app.databinding.ModuleFeatureBinding;

public class ModuleFeature {

    private final ModuleFeatureBinding binding;
    private final AppCompatActivity activity;
    private final GoodsDetailViewModel viewModel;

    public ModuleFeature(AppCompatActivity activity, GoodsDetailViewModel viewModel, ModuleFeatureBinding binding) {
        this.binding = binding;
        this.activity = activity;
        this.viewModel = viewModel;
        initViewModel();
    }

    private void initViewModel() {
        viewModel.goodsFeature.observe(activity, it -> {
            if (it == null || it.isEmpty()) {
                binding.groupGoodsFeature.setVisibility(View.GONE);
                binding.webFeatureLayout.removeAllViews();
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
            WebView webView = new WebView(activity);
            webView.loadDataWithBaseURL(null, builder.toString(), "text/html", "UTF-8", null);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -1);
            webView.setLayoutParams(params);
            webView.setNestedScrollingEnabled(false);
            binding.webFeatureLayout.addView(webView);
        });
    }

}
