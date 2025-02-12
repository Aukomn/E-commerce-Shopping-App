package cn.walmart.app.wemcategory.adapter;

import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;
import cn.walmart.app.wemcategory.model.CategoryEntity;
import cn.walmart.app.wemutil.AppCommonValueUtils;
import cn.walmart.app.wemutil.GlideUtils;


public class PrimaryCategoryAdapter extends BaseQuickAdapter<CategoryEntity.CategoryList, BaseViewHolder> {

    public PrimaryCategoryAdapter(int layoutResId) {
        super(layoutResId);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, CategoryEntity.CategoryList item) {
        ImageView imageView = holder.getView(R.id.iv_icon);

//        Glide.with(mContext)
//                .load(item.getPictureUrl())
//                .apply(GlideUtils.circleCrop(12))
//                .centerCrop()
//                .into(imageView);

        Glide.with(mContext).load(AppCommonValueUtils.smallWebpImageUrl(item.getPictureUrl()) )
                .apply(new RequestOptions()
                        .apply(GlideUtils.circleCrop(12))
                        .error(R.drawable.wem_image_product_placeholder)
                        .placeholder(R.drawable.wem_image_product_placeholder))
                .into(imageView);

        if (item.isChecked()) {
            imageView.setBackgroundResource(R.mipmap.ic_category_select_bg);
        } else {
            imageView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.transparent));

        }
        holder.setText(R.id.tv_title, item.getName());
        holder.setChecked(R.id.tv_title, item.isChecked());
    }
}
