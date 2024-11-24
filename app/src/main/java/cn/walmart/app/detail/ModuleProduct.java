package cn.walmart.app.detail;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import cn.walmart.app.databinding.ModuleProductBinding;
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
                            Glide.with(holder.itemView)
                                    .load(data.pictureUrl)
                                    .centerCrop()
                                    .into(holder.imageView);
                        }
                    })
                    .addBannerLifecycleObserver(activity)
                    .setIndicator(new NumIndicator(activity));
        });
    }

    private void initListener() {

    }

}
