package cn.walmart.app.category;

import android.graphics.Color;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;

import com.blankj.utilcode.util.CollectionUtils;
import com.blankj.utilcode.util.ConvertUtils;
import com.blankj.utilcode.util.SpanUtils;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.widget.view.textview.ImageTextHelper;


public class CategoryProductAdapter extends BaseMultiItemQuickAdapter<CategoryProductEntity, BaseViewHolder> {
    private static final Map<String, Integer> mPriceTagMap = new HashMap<>();

    static {
        mPriceTagMap.put("新人价", R.mipmap.ic_new_price);
        mPriceTagMap.put("秒杀价", R.mipmap.ic_instant_price);
//        mPriceTagMap.put("真香低价", R.mipmap.ic_bottom_price);
    }

    public CategoryProductAdapter(List<CategoryProductEntity> data) {
        super(data);
        addItemType(0, R.layout.item_category_product2);
        addItemType(1, R.layout.item_category_product);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, CategoryProductEntity item) {
        if (item.getItemType() < 0) {
            //拓展功能 itemType<0 时，不set数据，直接展示initItemType的布局，
            return;
        }
        if (item.getItemType() == 0) {
            holder.setText(R.id.tv_title, item.categoryName);
            return;
        }

        setProductImage(holder, item);

        setProductName(holder.getView(R.id.tv_title), item.mpName, item.scripts);

        if (!TextUtils.isEmpty(item.subtitle)) {
            holder.setVisible(R.id.tv_dec, true);
            holder.setText(R.id.tv_dec, item.subtitle);
        } else {
            holder.setVisible(R.id.tv_dec, false);
        }

        TextView ivDelivery = holder.getView(R.id.iv_label_delivery);
        setDeliveryLabel(ivDelivery, item.deliveryTags);

        //TODO 测试数据
//        CategoryProductsPriceEntity.Tags tags = new CategoryProductsPriceEntity.Tags();
//        tags.items = new ArrayList<>();
//        CategoryProductsPriceEntity.TagItem tagItem1 = new CategoryProductsPriceEntity.TagItem();
//        tagItem1.subType = 35678;
//        tagItem1.tagName = "满50减100";
//        tags.items.add(tagItem1);
//        item.optionTagList = tags;

        if (item.optionTagList != null
                && CollectionUtils.isNotEmpty(item.optionTagList.items)) {

            CategoryProductsPriceEntity.TagItem tagItem = item.optionTagList.items.get(0);
//            String subTypeStr = String.valueOf(tagItem.subType);
            holder.setGone(R.id.tv_ticket, true);
            holder.setGone(R.id.tv_coupon, true);
            holder.setText(R.id.tv_coupon, tagItem.tagName);

        } else {
            holder.setGone(R.id.tv_coupon, false);
            holder.setGone(R.id.tv_ticket, false);
        }

        // 价格相关 View
        setPriceViews(holder, item);

        setAddCart(holder, item);
    }

    private void setProductImage(BaseViewHolder holder, CategoryProductEntity item) {
        ImageView imageView = holder.getView(R.id.iv_picture);
        Glide.with(mContext).load(item.picUrl).apply(GlideUtils.circleCrop(4)).into(imageView);

        List<CategoryProductEntity.ScriptsDTO> scripts = item.scripts;
        if (CollectionUtils.isEmpty(scripts)) {
            holder.setGone(R.id.iv_tag_right, false);
            holder.setGone(R.id.iv_tag_left, false);

        } else {
            setProductImageTag(holder, scripts, R.id.iv_tag_left, 1);
            setProductImageTag(holder, scripts, R.id.iv_tag_right, 2);
        }

        holder.setGone(R.id.iv_multi_choice, item.spuFlag);
    }

    private void setProductImageTag(BaseViewHolder holder,
                                    List<CategoryProductEntity.ScriptsDTO> scripts,
                                    @IdRes int imageViewId, int tagType) {
        CategoryProductEntity.ScriptsDTO leftTag = findTag(scripts, tagType);
        ImageView imageView = holder.getView(imageViewId);
        if (leftTag != null && leftTag.scriptIconUrl != null) {
            imageView.setVisibility(View.VISIBLE);

            Glide.with(mContext).load(leftTag.scriptIconUrl).centerInside().into(imageView);
        } else {
            imageView.setVisibility(View.GONE);
        }
    }

    /**
     * 商品标签及商品名称
     */
    private void setProductName(TextView textView, String name,
                                List<CategoryProductEntity.ScriptsDTO> scriptsDTOList) {
        CategoryProductEntity.ScriptsDTO tag = findTag(scriptsDTOList, 3);

        if (tag == null || TextUtils.isEmpty(tag.scriptIconUrl)) {
            textView.setText(name);

        } else {
            new ImageTextHelper(textView).insertNetworkImage(tag.scriptIconUrl, name);
        }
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
     * 配送方式  eg：极速达、准时达、全城送...
     */
    private void setDeliveryLabel(TextView textView, List<String> deliveryTags) {
        if (CollectionUtils.isEmpty(deliveryTags)) {
            textView.setVisibility(View.INVISIBLE);
            return;
        }

        textView.setVisibility(View.VISIBLE);

        switch (deliveryTags.get(0)) {
            case "极速达":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagFastDelivery);
                textView.setText(R.string.fast_delivery);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7f0071dc_r3));
                break;
            case "准时达":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagHalfDayDelivery);
                textView.setText(R.string.half_day_delivery);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7f54b92a_r3));
                break;
            case "全城配":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagCityWideDelivery);
                textView.setText(R.string.city_wide_delivery);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7f8e360d_r3));
                break;
            case "沃选购":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagWalCertificated);
                textView.setText(R.string.wal_certificated);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7ff16e0d_r3));
                break;
            case "全球购":
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagGlobalPurchasing);
                textView.setText(R.string.global_purchasing);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7f6a00b4_r3));
                break;
        }
    }

    /**
     * 价格标签，秒杀价/新人价格，真香低价
     */
    private void setPriceLabel(ImageView imageView, CategoryProductEntity item) {
        if (item.hermesPriceTag != null && mPriceTagMap.containsKey(item.hermesPriceTag)) {
            final Integer imageRes = mPriceTagMap.get(item.hermesPriceTag);
            if (imageRes != null) {
                imageView.setVisibility(View.VISIBLE);
                imageView.setImageResource(imageRes);
                return;
            }
        } else {
            CategoryProductEntity.ScriptsDTO tag = findTag(item.scripts, 4);
            if (tag != null && tag.scriptIconUrl != null) {
                Glide.with(mContext).load(tag.scriptIconUrl).centerInside().into(imageView);
                imageView.setVisibility(View.VISIBLE);
                return;
            }
        }

        imageView.setVisibility(View.GONE);
    }

    private void setPriceViews(BaseViewHolder holder, CategoryProductEntity item) {
        // 价格标签
        setPriceLabel(holder.getView(R.id.iv_label_price), item);

        // 售价和售卖单元
        TextView tvPrice = holder.getView(R.id.tv_price);
        setPrice(tvPrice, item);
    }

    /**
     * 价格
     */
    private void setPrice(TextView textView, CategoryProductEntity item) {
        SpanUtils spanUtils = SpanUtils.with(textView);

        spanUtils.append(mContext.getString(R.string.price_unit))
                .setFontSize(ConvertUtils.sp2px(12))
                .setForegroundColor(Color.parseColor("#ED220B"))
                .setBold();

        String firstPrice = String.valueOf(item.hermesPrice != null && item.hermesPrice > 0 ? item.hermesPrice : item.salePriceWithTax);
        String[] prices = firstPrice.split("\\.");
        spanUtils.append(prices[0])
                .setFontSize(ConvertUtils.sp2px(14))
                .setForegroundColor(Color.parseColor("#ED220B"))
                .setBold();

        if (prices.length == 2) {
            spanUtils.append(".")
                    .setFontSize(ConvertUtils.sp2px(12))
                    .setForegroundColor(Color.parseColor("#ED220B"))
                    .append(prices[1])
                    .setFontSize(ConvertUtils.sp2px(12))
                    .setForegroundColor(Color.parseColor("#ED220B"));
        }

        if (item.unit != null) {
            spanUtils.appendSpace(ConvertUtils.dp2px(2))
                    .append("/")
                    .setFontSize(ConvertUtils.sp2px(12))
                    .setForegroundColor(Color.parseColor("#AFB4B6"))
                    .appendSpace(ConvertUtils.dp2px(2))
                    .append(item.unit)
                    .setFontSize(ConvertUtils.sp2px(10))
                    .setForegroundColor(Color.parseColor("#AFB4B6"));
        }

        final Double secondPrice = getSecondPrice(item.marketPrice, item.salePriceWithTax, item.hermesPrice);
        if (secondPrice != null) {
            spanUtils.append(String.valueOf(secondPrice))
                    .setFontSize(ConvertUtils.sp2px(12))
                    .setForegroundColor(Color.parseColor("#AFB4B6"))
                    .setStrikethrough();
        }

        spanUtils.create();
    }

    private Double getSecondPrice(Double marketPrice, Double salePriceWithTax, Double hermesPrice) {
        if (hermesPrice != null && hermesPrice > 0) {
            if (salePriceWithTax != null && marketPrice != null) {
                return salePriceWithTax > marketPrice
                        ? salePriceWithTax : marketPrice;
            } else if (salePriceWithTax != null) {
                return salePriceWithTax;
            } else if (marketPrice != null) {
                return marketPrice;
            }

        } else if (salePriceWithTax < marketPrice) {
            return marketPrice;
        }

        return null;
    }

    private void setAddCart(BaseViewHolder holder, CategoryProductEntity item) {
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

    private OnAddShoppingListener shoppingListener;

    public interface OnAddShoppingListener {
        void onClick(CategoryProductEntity item, int position);
    }

    public void setOnAddShoppingListener(OnAddShoppingListener listener) {
        this.shoppingListener = listener;
    }
}
