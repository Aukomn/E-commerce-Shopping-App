package com.yijiago.ecstore.category;

import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ImageSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;

import com.blankj.utilcode.util.SizeUtils;
import com.blankj.utilcode.util.StringUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.GlideUtils;
import com.yijiago.ecstore.utils.StringUtil;

import java.util.List;


public class CategoryProductAdapter extends BaseMultiItemQuickAdapter<CategoryProductEntity, BaseViewHolder> {

    public CategoryProductAdapter(List<CategoryProductEntity> data) {
        super(data);
        addItemType(0, R.layout.item_category_product2);
        addItemType(1, R.layout.item_category_product);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, CategoryProductEntity item) {
        if (item.getItemType() == 0) {
            holder.setText(R.id.tv_title, item.categoryName);
            return;
        }
        ImageView imageView = holder.getView(R.id.iv_picture);
        Glide.with(mContext).load(item.picUrl).apply(GlideUtils.circleCrop(4)).into(imageView);

        ImageView ivTemperature = holder.getView(R.id.iv_label_temperature);
//        setTemperatureLabel(ivTemperature, 0);

        TextView tvName = holder.getView(R.id.tv_title);
        setProductName(tvName, item.mpName, 0);

        holder.setText(R.id.tv_dec, "");

        ImageView ivDelivery = holder.getView(R.id.iv_label_delivery);
//        setDeliveryLabel(ivDelivery, 0);

        holder.setGone(R.id.tv_coupon, TextUtils.isEmpty(""));
//        holder.setText(R.id.tv_coupon, "");

        ImageView ivPrice = holder.getView(R.id.iv_label_price);
//        setPriceLabel(ivPrice, 0);

        TextView tvPrice = holder.getView(R.id.tv_price);
        setPrice(tvPrice, item.getPrice());

        TextView tvCrossedPrice = holder.getView(R.id.tv_crossed_price);
//        setCrossedPrice(tvCrossedPrice, "");

        holder.getView(R.id.btn_add).setOnClickListener(view -> {
            if (shoppingListener != null) {
                shoppingListener.onClick(item, holder.getLayoutPosition());
            }
        });

    }

    //iv_label_temperature

    /**
     * 温度标签
     */
    private void setTemperatureLabel(ImageView imageView, int type) {
        switch (type) {
            case 1:
                imageView.setImageResource(R.mipmap.ic_hot_food);
                break;
            case 2:
                imageView.setImageResource(R.mipmap.ic_refrigerate);
                break;
            case 3:
                imageView.setImageResource(R.mipmap.ic_freezing);
                break;
        }
    }

    /**
     * 商品标签及商品名称
     */
    private void setProductName(TextView textView, String name, int label) {
        SpannableString spannableString = new SpannableString(name);
        Drawable drawable = null;
        switch (label) {
            case 1:
                drawable = AppCompatResources.getDrawable(mContext, R.mipmap.ic_new_product);
                break;
            case 2:
                drawable = AppCompatResources.getDrawable(mContext, R.mipmap.ic_presell);
                break;
            case 3:
                drawable = AppCompatResources.getDrawable(mContext, R.mipmap.ic_walmart_exclusive);
                break;
            default:
                break;
        }
        if (drawable == null) {
            textView.setText(name);
            return;
        }
        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_BOTTOM);
        spannableString.setSpan(imageSpan, 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        textView.setText(spannableString);
        textView.setMovementMethod(LinkMovementMethod.getInstance());
    }

    /**
     * 配送方式  eg：极速达、半日达、全城送...
     */
    private void setDeliveryLabel(ImageView imageView, int deliveryType) {
        switch (deliveryType) {
            case 1:
                imageView.setImageResource(R.mipmap.ic_very_fast_access);
                break;
            case 2:
                imageView.setImageResource(R.mipmap.ic_half_day_delivery);
                break;
            case 3:
                imageView.setImageResource(R.mipmap.ic_citywide_distribution);
                break;
            case 4:
                imageView.setImageResource(R.mipmap.ic_wal_purchase);
                break;
            case 5:
                imageView.setImageResource(R.mipmap.ic_global_shopping);
                break;
        }

    }

    /**
     * 满减标签
     */
    private void setMaxOut(LinearLayout layout, TextView textView, String content) {
        if (TextUtils.isEmpty(content)) {
            layout.setVisibility(View.GONE);
            return;
        }
        layout.setVisibility(View.VISIBLE);
        textView.setText(content);
    }

    /**
     * 价格标签
     */
    private void setPriceLabel(ImageView imageView, int type) {
        switch (type) {
            case 1:
                imageView.setImageResource(R.mipmap.ic_new_price);
                break;
            case 2:
                imageView.setImageResource(R.mipmap.ic_instant_price);
                break;
            case 3:
                imageView.setImageResource(R.mipmap.ic_bottom_price);
                break;
        }

    }

    /**
     * 价格
     */
    private void setPrice(TextView textView, double price) {
        SpannableStringBuilder spannableString = new SpannableStringBuilder(mContext.getString(R.string.price_unit));
        spannableString.append(StringUtil.getPrice(price));
        spannableString.setSpan(new AbsoluteSizeSpan(SizeUtils.dp2px(14)), 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        spannableString.setSpan(new AbsoluteSizeSpan(SizeUtils.dp2px(20)), 1, spannableString.toString().indexOf("."), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        textView.setText(spannableString);
        textView.setMovementMethod(LinkMovementMethod.getInstance());
    }

    /**
     * 划线价
     */
    private void setCrossedPrice(TextView textView, String price) {
        textView.getPaint().setFlags(Paint.UNDERLINE_TEXT_FLAG); //下划线
        textView.getPaint().setAntiAlias(true);//抗锯齿
        textView.setText(Html.fromHtml(mContext.getString(R.string.price_unit) + price));
//        textView.getPaint().setFlags(Paint. STRIKE_THRU_TEXT_FLAG); //中划线
//        textView.getPaint().setFlags(Paint. STRIKE_THRU_TEXT_FLAG|Paint.ANTI_ALIAS_FLAG); // 设置中划线并加清晰
    }

    private OnAddShoppingListener shoppingListener;

    public interface OnAddShoppingListener {
        void onClick(CategoryProductEntity item, int position);
    }

    public void setOnAddShoppingListener(OnAddShoppingListener listener) {
        this.shoppingListener = listener;
    }
}
