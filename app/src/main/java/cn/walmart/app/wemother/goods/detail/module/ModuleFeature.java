package cn.walmart.app.wemother.goods.detail.module;

import android.text.TextUtils;
import android.view.View;
import android.webkit.WebView;
import android.widget.LinearLayout;

import java.util.List;
import java.util.Locale;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.ModuleFeatureBinding;
import cn.walmart.app.wemother.goods.detail.viewmodel.GoodsDetailViewModel;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.ScreenUtils;

public class ModuleFeature {

    private final ModuleFeatureBinding binding;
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
            showWeb();
        });
        viewModel.productInfoVO.observe(fragment, it -> {
            showWeb();
        });
    }

    private void showWeb() {
        if (fragment.getContext() == null) return;

        binding.webFeatureLayout.removeAllViews();
        List<String> goodsFeature = viewModel.goodsFeature.getValue();
        StringBuilder builder = new StringBuilder("<head><style>img{max-width: 100%; width:auto; height: auto;} div{text-align: center; width: 100%; word-wrap: break-word;}</style></head>");

        if (goodsFeature == null || goodsFeature.isEmpty()) {
            binding.groupGoodsFeature.setVisibility(View.GONE);
        } else {
            binding.groupGoodsFeature.setVisibility(View.VISIBLE);
            for (String content : goodsFeature) {
                if (!content.contains("<p>") && !content.contains("<img>") && (content.contains(".jpg") || content.contains(".png") || content.contains(".jpeg"))) {
                    builder.append(String.format(Locale.getDefault(), "<img src='%s' />", content));
                } else {
                    builder.append(content.replaceAll("<p>", "").replaceAll("</p>", ""));
                }
                builder.append("<br/>");
            }
        }


        if (viewModel.productInfoVO.getValue() != null) {
            if (!TextUtils.isEmpty(viewModel.productInfoVO.getValue().complianceDesc)) {
                builder.append(String.format(Locale.getDefault(), "<img src='%s' />", viewModel.productInfoVO.getValue().complianceDesc));
                binding.groupGoodsFeature.setVisibility(View.VISIBLE);
            }
            if (!TextUtils.isEmpty(viewModel.productInfoVO.getValue().specialProductDescUrl)) {
                builder.append(String.format(Locale.getDefault(), "<div style=\"font-size: "
                        + ScreenUtil.dp2px(6)
                        + "px; color: rgb(136, 142, 145);\"><b>%s</b></div>", viewModel.productInfoVO.getValue().specialProductDescUrl+"?eo-img.format=webp"  + "&eo-img.resize=w/" + ScreenUtils.getScreenWidthNew()));
                binding.groupGoodsFeature.setVisibility(View.VISIBLE);
            }

        }
        if (binding.groupGoodsFeature.getVisibility() == View.VISIBLE) {
            WebView webView = new WebView(fragment.getContext());
            webView.loadDataWithBaseURL(null, builder.toString(), "text/html", "UTF-8", null);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -1);
            webView.setLayoutParams(params);
            webView.setNestedScrollingEnabled(false);
            binding.webFeatureLayout.addView(webView);
        }
    }

}
