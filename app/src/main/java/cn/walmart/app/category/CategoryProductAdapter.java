package cn.walmart.app.category;

import android.graphics.Paint;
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
import androidx.annotation.Nullable;
import androidx.core.widget.TextViewCompat;

import com.blankj.utilcode.util.CollectionUtils;
import com.blankj.utilcode.util.SizeUtils;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.view.NetworkImageSpan;


public class CategoryProductAdapter extends BaseMultiItemQuickAdapter<CategoryProductEntity, BaseViewHolder> {

    public CategoryProductAdapter(List<CategoryProductEntity> data) {
        super(data);
        initItemType();
    }

    protected void initItemType() {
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
        setTemperatureLabel(ivTemperature, item.scripts);

        TextView tvName = holder.getView(R.id.tv_title);
        setProductName(tvName, item.mpName, item.scripts);

        if (!TextUtils.isEmpty(item.subtitle)) {
            holder.setVisible(R.id.tv_dec, true);
            holder.setText(R.id.tv_dec, item.subtitle);
        } else {
            holder.setVisible(R.id.tv_dec, false);
        }

        TextView ivDelivery = holder.getView(R.id.iv_label_delivery);
        setDeliveryLabel(ivDelivery, item.deliveryTags);

        if (item.optionTagList != null
                && CollectionUtils.isNotEmpty(item.optionTagList.items)) {
            holder.setGone(R.id.tv_coupon, true);
            CategoryProductsPriceEntity.TagItem tagItem = item.optionTagList.items.get(0);
            holder.setText(R.id.tv_coupon, tagItem.tagName);
        } else {
            holder.setGone(R.id.tv_coupon, false);
        }

        holder.setGone(R.id.iv_label_price, item.hermesPriceTag != null);
//        setPriceLabel(ivPrice, 0);

        TextView tvPrice = holder.getView(R.id.tv_price);
        setPrice(tvPrice, item.getPrice());

        TextView tvCrossedPrice = holder.getView(R.id.tv_crossed_price);
//        setCrossedPrice(tvCrossedPrice, "");

        TextView quantityInCart = holder.getView(R.id.tv_count);
        if (item.quantityInCart != null && item.quantityInCart > 0) {
            quantityInCart.setText(item.quantityInCart.toString());
            quantityInCart.setVisibility(View.VISIBLE);
        } else {
            quantityInCart.setText("");
            quantityInCart.setVisibility(View.GONE);
        }

        holder.getView(R.id.btn_add).setOnClickListener(view -> {
            if (shoppingListener != null) {
                shoppingListener.onClick(item, holder.getLayoutPosition());
            }
        });
    }

    /**
     * 温度标签
     */
    private void setTemperatureLabel(ImageView imageView, List<CategoryProductEntity.ScriptsDTO> scriptsDTOList) {
        if (CollectionUtils.isEmpty(scriptsDTOList)) {
            imageView.setVisibility(View.GONE);
            return;
        }

        CategoryProductEntity.ScriptsDTO tag = findTag(scriptsDTOList, 2);

        if (tag == null) {
            return;
        }

        Glide.with(mContext).load(tag.scriptIconUrl).into(imageView);

//        switch (tag.scriptName) {
//            case "热食":
//                imageView.setImageResource(R.mipmap.ic_hot_food);
//                break;
//            case "冷藏":
//                imageView.setImageResource(R.mipmap.ic_refrigerate);
//                break;
//            case "冷冻":
//                imageView.setImageResource(R.mipmap.ic_freezing);
//                break;
//        }
    }

    /**
     * 商品标签及商品名称
     */
    private void setProductName(TextView textView, String name,
                                List<CategoryProductEntity.ScriptsDTO> scriptsDTOList) {
        CategoryProductEntity.ScriptsDTO tag = findTag(scriptsDTOList, 3);

//        Drawable drawable = null;
//        switch (label) {
//            case 1:
//                drawable = AppCompatResources.getDrawable(mContext, R.mipmap.ic_new_product);
//                break;
//            case 2:
//                drawable = AppCompatResources.getDrawable(mContext, R.mipmap.ic_presell);
//                break;
//            case 3:
//                drawable = AppCompatResources.getDrawable(mContext, R.mipmap.ic_walmart_exclusive);
//                break;
//            default:
//                break;
//        }
        if (tag == null || TextUtils.isEmpty(tag.scriptIconUrl)) {
            textView.setText(name);
            return;
        }

        SpannableString spannableString = new SpannableString(name);
//        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        ImageSpan imageSpan = new NetworkImageSpan(mContext, tag.scriptIconUrl);
        spannableString.setSpan(imageSpan, 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        textView.setText(spannableString);
        textView.setMovementMethod(LinkMovementMethod.getInstance());
    }

    @Nullable
    private CategoryProductEntity.ScriptsDTO findTag(List<CategoryProductEntity.ScriptsDTO> scriptsDTOList, int type) {
        if (CollectionUtils.isEmpty(scriptsDTOList)) {
            return null;
        }

        for (CategoryProductEntity.ScriptsDTO scriptsDTO : scriptsDTOList) {
            if (scriptsDTO.displayType == type && !TextUtils.isEmpty(scriptsDTO.scriptName)) {
                return scriptsDTO;
            }
        }

        return null;
    }

    /**
     * 配送方式  eg：极速达、半日达、全城送...
     */
    private void setDeliveryLabel(TextView textView, List<String> deliveryTags) {
        if (CollectionUtils.isEmpty(deliveryTags)) {
            textView.setVisibility(View.GONE);
            return;
        }

        textView.setVisibility(View.VISIBLE);


        switch (deliveryTags.get(0)) {
            case "极速达":
//                imageView.setImageResource(R.mipmap.ic_very_fast_access);
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagFastDelivery);
                break;
            case "半日达":
//                imageView.setImageResource(R.mipmap.ic_half_day_delivery);
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagHalfDayDelivery);
                break;
            case "全城配":
//                imageView.setImageResource(R.mipmap.ic_citywide_distribution);
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagCityWideDelivery);
                break;
            case "沃选购":
//                imageView.setImageResource(R.mipmap.ic_wal_purchase);
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagWalCertificated);
                break;
            case "全球购":
//                imageView.setImageResource(R.mipmap.ic_global_shopping);
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagGlobalPurchasing);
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
        spannableString.setSpan(new AbsoluteSizeSpan(SizeUtils.dp2px(14)), 0, 1,
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        spannableString.setSpan(new AbsoluteSizeSpan(SizeUtils.dp2px(20)), 1,
                spannableString.toString().indexOf("."), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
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
