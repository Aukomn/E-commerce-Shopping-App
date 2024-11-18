package com.yijiago.ecstore.widget.recyclerView.viewholder;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.View;
import android.webkit.WebView;
import android.widget.Checkable;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.chad.library.adapter.base.BaseViewHolder;
import com.willy.ratingbar.ScaleRatingBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.PriceUtils;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.IdRes;
import androidx.annotation.IntDef;

/**
 * 扩展 API 有限调用
 */
public class BaseViewHolderExt extends BaseViewHolder {

    public static final int TOP = 0;
    public static final int RIGHT = 1;
    public static final int BOTTOM = 2;
    public static final int LEFT = 3;

    @IntDef({TOP, RIGHT, BOTTOM, LEFT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Position {
    }

    public BaseViewHolderExt(View view) {
        super(view);
    }

    public BaseViewHolderExt setTextFormatPrice(@IdRes int viewId, double value) {
        TextView textView = getView(viewId);
        textView.setText(PriceUtils.formatPrice(value));
        return this;
    }

    public BaseViewHolderExt setTextFormatPrice(@IdRes int viewId, double value, boolean unit) {
        TextView textView = getView(viewId);
        textView.setText(PriceUtils.formatPrice(value, unit));
        return this;
    }

    public BaseViewHolderExt setTextFormatPrice(@IdRes int viewId, CharSequence value) {
        TextView textView = getView(viewId);
        textView.setText(PriceUtils.formatPrice(value + ""));
        return this;
    }

    public BaseViewHolderExt setTextFormatPrice(@IdRes int viewId, CharSequence value, boolean unit) {
        TextView textView = getView(viewId);
        textView.setText(PriceUtils.formatPrice(value + "", unit));
        return this;
    }

    public BaseViewHolderExt setTextFormatPriceWithSymbol(@IdRes int viewId, double value, String prefix) {
        TextView textView = getView(viewId);
        textView.setText(PriceUtils.formatPriceWithSymbol(value, prefix));
        return this;
    }

    public BaseViewHolderExt setTextFormatPriceStrickout(@IdRes int viewId, double value) {
        TextView textView = getView(viewId);
        textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        textView.setText(PriceUtils.formatPrice(value));
        return this;
    }

    public BaseViewHolderExt setTextFormatPriceStrickout(@IdRes int viewId, CharSequence value) {
        TextView textView = getView(viewId);
        textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        textView.setText(PriceUtils.formatPrice(value + ""));
        return this;
    }

    public BaseViewHolderExt setTextFormatPriceStrickout2(@IdRes int viewId, CharSequence value) {
        TextView textView = getView(viewId);
        textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        textView.setText(value);
        return this;
    }

    public BaseViewHolderExt setTextStrickout(@IdRes int viewId, CharSequence value) {
        TextView textView = getView(viewId);
        textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        textView.setText(value);
        return this;
    }

    public BaseViewHolderExt setTextExt(@IdRes int viewId, CharSequence value, Object... args) {
        TextView view = getView(viewId);
        view.setText(String.format(value + "", args));
        return this;
    }

    public BaseViewHolderExt setTextColorRes(@IdRes int viewId, @ColorRes int resId) {
        TextView view = getView(viewId);
        view.setTextColor(view.getResources().getColor(resId));
        return this;
    }

    public BaseViewHolderExt setGoneWithParent(int viewId, boolean visible) {
        final View view = (View) getView(viewId).getParent();
        view.setVisibility(visible ? View.VISIBLE : View.GONE);
        return this;
    }

    public BaseViewHolderExt setSelected(@IdRes int viewId, boolean selected) {
        View view = getView(viewId);
        view.setSelected(selected);
        return this;
    }

    public boolean isChecked(@IdRes int viewId) {
        View view = getView(viewId);
        // View unable cast to Checkable
        if (view instanceof Checkable) {
            return ((Checkable) view).isChecked();
        }
        return false;
    }

    public BaseViewHolderExt loadImage(@IdRes int viewId, Context context, String url) {
        ImageView imageView = getView(viewId);
        if (context != null && imageView != null && !TextUtils.isEmpty(url)) {
            Glide.with(context).load(url).fitCenter().into(imageView);
        }
        return this;
    }

    public BaseViewHolderExt loadGoodsImageWithDefault(@IdRes int viewId, Context context, String url) {
        ImageView imageView = getView(viewId);
        Glide.with(context).load(url).fitCenter().placeholder(R.mipmap.iv_goods_default_image).into(imageView);
        return this;
    }

    public BaseViewHolderExt loadImage(@IdRes int viewId, Context context, String url, int radius) {
        ImageView imageView = getView(viewId);
        Glide.with(context).load(url).apply(new RequestOptions()
                .optionalTransform(new RoundedCorners(radius)
                )).into(imageView);
        return this;
    }

    public BaseViewHolderExt setRatingExt(@IdRes int viewId, float rating) {
        ScaleRatingBar scaleRatingBar = getView(viewId);
        scaleRatingBar.setRating(rating);
        return this;
    }

    public BaseViewHolderExt loadImageWithPlaceHolder(@IdRes int viewId, Context context, String url) {
        ImageView imageView = getView(viewId);
        //Glide.with(context).load(url).fitCenter().placeholder(R.drawable.image_placeholder).into(imageView);
        return this;
    }

    public BaseViewHolderExt loadWeb(@IdRes int viewId, String url) {
        WebView webView = getView(viewId);
        webView.loadUrl(url);
        return this;
    }

    public BaseViewHolderExt loadWebData(@IdRes int viewId, String data) {
        WebView webView = getView(viewId);
        // 处理图片详情没有适配信息，脑壳疼
        data = "<style>img{ max-width:100%; height:auto }*{margin:0;padding:0}</style>" + data;
        webView.loadData(data, "text/html", "UTF-8");
        return this;
    }

    public BaseViewHolderExt setTextDrawable(@IdRes int viewId, @DrawableRes int iconRes, @Position int position) {
        TextView view = getView(viewId);
        Drawable drawable = null;
        if (iconRes != 0) {
            drawable = view.getContext().getResources().getDrawable(iconRes);
        }

        final Drawable[] compoundDrawables = view.getCompoundDrawables();
        switch (position) {
            case TOP:
                view.setCompoundDrawablesWithIntrinsicBounds(compoundDrawables[0], drawable, compoundDrawables[2], compoundDrawables[3]);
                break;
            case RIGHT:
                view.setCompoundDrawablesWithIntrinsicBounds(compoundDrawables[0], compoundDrawables[1], drawable, compoundDrawables[3]);
                break;
            case BOTTOM:
                view.setCompoundDrawablesWithIntrinsicBounds(compoundDrawables[0], compoundDrawables[1], compoundDrawables[2], drawable);
                break;
            case LEFT:
                view.setCompoundDrawablesWithIntrinsicBounds(drawable, compoundDrawables[1], compoundDrawables[2], compoundDrawables[3]);
                break;
        }
        return this;
    }

    public BaseViewHolderExt setTextBoundsDrawable(@IdRes int viewId, @DrawableRes int iconRes, int width, int height, @Position int position) {
        TextView view = getView(viewId);

        Drawable drawable = view.getResources().getDrawable(iconRes);
        drawable.setBounds(0, 0, width, height);
        switch (position) {
            case TOP:
                view.setCompoundDrawablesWithIntrinsicBounds(0, iconRes, 0, 0);
                break;
            case RIGHT:
                view.setCompoundDrawablesWithIntrinsicBounds(0, 0, iconRes, 0);
                break;
            case BOTTOM:
                view.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, iconRes);
                break;
            case LEFT:
                view.setCompoundDrawablesWithIntrinsicBounds(iconRes, 0, 0, 0);
                break;
        }
        return this;
    }

}
