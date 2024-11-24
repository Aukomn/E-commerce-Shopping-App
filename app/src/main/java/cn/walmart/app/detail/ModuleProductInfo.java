package cn.walmart.app.detail;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.youth.banner.indicator.CircleIndicator;

import cn.walmart.app.databinding.ModuleProductInfoBinding;
import cn.walmart.app.platform.goods.bean.GoodsBannerBean;

public class ModuleProductInfo {

    private final ModuleProductInfoBinding binding;
    private final AppCompatActivity activity;
    private final GoodsDetailViewModel viewModel;

    public ModuleProductInfo(AppCompatActivity activity, GoodsDetailViewModel viewModel, ModuleProductInfoBinding binding) {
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
                    .setIndicator(new CircleIndicator(activity));
        });
    }

    private void initListener() {

    }

}
