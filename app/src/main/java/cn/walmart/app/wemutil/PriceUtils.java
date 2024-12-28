package cn.walmart.app.wemutil;

import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Locale;

//价格工具类
public class PriceUtils {

    public static CharSequence formatPrice(double price) {
        return formatPrice(price, true);
    }

    public static CharSequence formatPrice(double price, boolean unit) {
        String priceStr;
        if (unit) {
            priceStr = String.format("￥%.2f", price);
        } else {
            priceStr = String.format("%.2f", price);
        }

        return priceStr;
    }

    public static CharSequence formatPriceWithSymbol(double price, String prefix) {
        return String.format("%s ￥%.2f", prefix, price);
    }

    public static CharSequence formatPrice(String price) {
        return formatPrice(price, true);
    }

    public static CharSequence formatPriceFalse(String price) {
        return formatPrice(price, false);
    }

    public static CharSequence formatPriceWithSymbol(String price, String prefix) {
        final float aFloat = StringUtil.parseFloat(price);
        if (aFloat >= 0) {
            price = String.format(Locale.getDefault(), "%s ￥%.2f", prefix, aFloat);
        } else {
            price = String.format(Locale.getDefault(), "%s ￥%.2f", prefix, aFloat);
        }

        return price;
    }

    /**
     * 格式化价格
     *
     * @param price   要格式化的价格
     * @param useUnit 是否使用单位
     * @return 价格富文本
     */
    public static CharSequence formatPrice(String price, boolean useUnit) {

        if (StringUtil.isEmpty(price))
            return "";

        price = String.format(Locale.getDefault(), "%.2f", StringUtil.parseFloat(price));

        int index = 0;
        if (useUnit) {
            String first = price.substring(0, 1);
            if (!TextUtils.isDigitsOnly(first)) {
                index = 1;
            }
        }
        if (index == 0 && useUnit) {
            price = "￥" + price;
            index = 1;
        }


        SpannableStringBuilder builder = new SpannableStringBuilder(price);

        return builder;
    }

    //格式化价格 跳转字体大小
    public static CharSequence sFormatPrice(String price, boolean useUnit) {

        if (StringUtil.isEmpty(price))
            return "0";

        price = String.format(Locale.getDefault(), "%.2f", StringUtil.parseFloat(price));

        int index = 0;
        if (useUnit) {
            String first = price.substring(0, 1);
            if (!TextUtils.isDigitsOnly(first)) {
                index = 1;
            }
        }
        if (index == 0 && useUnit) {
            price = "￥" + price;
            index = 1;
        }


        SpannableStringBuilder builder = new SpannableStringBuilder(price);

        if (index > 0) {
            builder.setSpan(new RelativeSizeSpan(0.85f), 0, 1,
                    Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        }
        index = price.lastIndexOf('.');
        if (index < price.length()) {
            builder.setSpan(new RelativeSizeSpan(0.85f), index, builder.length(),
                    Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        }

        return builder;
    }

    public static CharSequence formatMarketPrice(String marketPrice) {
        return formatMarketPrice(marketPrice, true);
    }

    /**
     * 格式化价格
     *
     * @param marketPrice 要格式化的价格
     * @param useUnit     是否使用单位
     * @return 价格富文本
     */
    public static CharSequence formatMarketPrice(String marketPrice,
                                                 boolean useUnit) {

        CharSequence value = formatPrice(marketPrice, useUnit);
        if (value instanceof SpannableStringBuilder) {
            SpannableStringBuilder builder = (SpannableStringBuilder) value;
            builder.setSpan(new StrikethroughSpan(), 1, builder.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        }

        return value;
    }

    //保留两位，末尾0不要
    public static String zHuan2(double f) {
        DecimalFormat df = new DecimalFormat("#,###.##");
        return df.format(f);
    }

    //保留两位，末尾0要
    public static String zHuan22(double f) {
        DecimalFormat df = new DecimalFormat("#,###.00");
        String r=df.format(f);
        if(r.startsWith(".")){
            return "0"+r;
        }
        return r;
    }

    //保留两位，末尾0不要
    public static String zHuan2String(String f) {
        if (!TextUtils.isEmpty(f)) {
            DecimalFormat format = new DecimalFormat("#,###.##");
            String a = format.format(new BigDecimal(f));
            if(a.startsWith(".")){
                return "0"+a;
            }
            return a;
        }
        return "";
    }

    //保留两位，末尾0要
    public static String zHuan2String2(String f) {
        if (!TextUtils.isEmpty(f)) {
            DecimalFormat format = new DecimalFormat("#,###.00");
            String a = format.format(new BigDecimal(f));
            if(a.startsWith(".")){
                return "0"+a;
            }
            return a;
        }
        return "";
    }

    //保留一位，末尾0不要
    public static String zHuan1(double f) {
        DecimalFormat df = new DecimalFormat("#,###.#");
        return df.format(f);
    }

    /**
     * 商品列表 价格span展示方法
     * @param price
     * @return
     */
    public static SpannableString getPrice(String price) {
        SpannableString spanStr = new SpannableString(price);
        if(!StringUtil.isEmpty(price) && price.contains("¥")){
            spanStr.setSpan(new RelativeSizeSpan(0.67f), price.indexOf("¥") ,price.indexOf("¥")+1 , Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if(!StringUtil.isEmpty(price) && price.contains(".")){
            spanStr.setSpan(new RelativeSizeSpan(0.67f), price.indexOf(".") , price.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return spanStr;
    }
}
