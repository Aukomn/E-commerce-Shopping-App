package cn.walmart.app.detail;

import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import cn.walmart.app.databinding.ModuleProductBinding;
import cn.walmart.app.o2ohome.goods.bean.MerchantProductBean;
import cn.walmart.app.platform.goods.bean.GoodsBannerBean;

public class ModuleProduct {

    private final ModuleProductBinding binding;
    private final AppCompatActivity activity;
    private final GoodsDetailViewModel viewModel;

    public ModuleProduct(AppCompatActivity activity, GoodsDetailViewModel viewModel, ModuleProductBinding binding) {
        this.binding = binding;
        this.activity = activity;
        this.viewModel = viewModel;
        initViewModel();
        initListener();
    }

    public void initViewModel() {
        viewModel.bannerList.observe(activity, list -> {
            binding.banner.setAdapter(new BannerImageAdapter<GoodsBannerBean>(list) {
                @Override
                public void onBindView(BannerImageHolder holder, GoodsBannerBean data, int position, int size) {
                    Glide.with(holder.itemView).load(data.pictureUrl).centerCrop().into(holder.imageView);
                }
            }).addBannerLifecycleObserver(activity).setIndicator(new NumIndicator(activity));
        });
        viewModel.productInfoVO.observe(activity, it -> {
            binding.tvGoodsName.setText(it.chineseName);
            binding.tvGoodsDesc.setText(it.subtitle == null ? "" : it.subtitle);
            binding.tvGoodsDesc.setVisibility(it.subtitle == null ? View.GONE : View.VISIBLE);
            binding.tvGoodsUnit.setText(it.unit == null ? "" : "/" + it.unit);
            binding.tvGoodsUnit.setVisibility(it.unit == null ? View.GONE : View.VISIBLE);
        });
        viewModel.productVO.observe(activity, it -> {
            AmountUtil.formatAmount(binding.tvGoodsPrice, it.price);
        });
        viewModel.superscriptVO.observe(activity, it -> {
            if (it != null && !it.isEmpty()) {
                for (MerchantProductBean.SuperscriptVO superscriptVO : it) {
                    if ("1".equals(superscriptVO.intervalType) && "4".equals(superscriptVO.displayType)) {
                        binding.ivGoodsGoodFlag.setVisibility(View.VISIBLE);
                        Glide.with(binding.ivGoodsGoodFlag).load(superscriptVO.iconUrl).into(binding.ivGoodsGoodFlag);
                    }
                    if ("1".equals(superscriptVO.intervalType) && "3".equals(superscriptVO.displayType)) {
                        binding.tvGoodsNameFlag.setVisibility(View.VISIBLE);
                        Glide.with(binding.tvGoodsNameFlag).load(superscriptVO.iconUrl).into(binding.tvGoodsNameFlag);
                    }
                }
            } else {
                binding.ivGoodsGoodFlag.setVisibility(View.GONE);
                binding.tvGoodsNameFlag.setVisibility(View.GONE);
            }
        });
    }

    private void initListener() {

    }

}
