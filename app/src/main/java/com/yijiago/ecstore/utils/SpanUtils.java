package com.yijiago.ecstore.utils;

import android.content.Context;
import android.graphics.Color;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.widget.TextView;

import com.yijiago.ecstore.R;

/**
 * 设置商品带标签名称
 * Created by llliao on 2021/7/14 15:25.
 */
public class SpanUtils {

    /**
     * 我的收藏商品收藏列表商品名称带标签
     * @param context
     * @param tv
     * @param goodsName
     */
    public static void setGoodsName(Context context, TextView tv, String lable , String goodsName){
        SpannableStringBuilder stringBuilder = new SpannableStringBuilder();
        int id = 0;
        switch(lable) {
            case "自营":
                id = R.color.color_ff03c4cb;
                break;
            case "到店":
                id = R.color.color_ff22b38c;
                break;
            case "全球购":
                id = R.color.color_ff7242fd;
                break;
            case "到家":
                id = R.color.card_red_color;
                break;
        }
        if(id != 0){
            //第一个Span
            stringBuilder.append(" ");
            IconTextSpan topSpan = new IconTextSpan(context, id, lable,9);
            stringBuilder.setSpan(topSpan, 0, stringBuilder.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            stringBuilder.append(" ");
        }

        stringBuilder.append(goodsName);
        tv.setText(stringBuilder);
    }

    /**
     * 搜索列表商品名称带标签
     * @param context
     * @param tv
     * @param goodsName
     */
    public static void setGoodsName1(Context context, TextView tv, String lable , String color,String textColor,String goodsName){
        SpannableStringBuilder stringBuilder = new SpannableStringBuilder();
//        try {
//            int tc = Color.parseColor(textColor);
//            tv.setTextColor(tc);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
            //第一个Span
            stringBuilder.append(" ");
            IconTextSpan1 topSpan = new IconTextSpan1(context, color, textColor,lable,9);
            stringBuilder.setSpan(topSpan, 0, stringBuilder.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            stringBuilder.append(" ");

        stringBuilder.append(goodsName);
        tv.setText(stringBuilder);
    }

    /**
     * 我的收藏商品收藏列表商品名称带标签  可设置标签背景颜色,字体颜色
     * @param context
     * @param tv
     * @param goodsName
     */
    public static void setGoodsName(Context context, TextView tv, String lable , String lableFontColor,String lablebgColor, String goodsName){
        SpannableStringBuilder stringBuilder = new SpannableStringBuilder();
        int lableFontColorId = Color.parseColor(lableFontColor);
        int lablebgColorId = Color.parseColor(lablebgColor);
        //第一个Span
        stringBuilder.append(" ");
        IconTextSpan topSpan = new IconTextSpan(context, lablebgColorId, lableFontColorId, lable);
        stringBuilder.setSpan(topSpan, 0, stringBuilder.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        stringBuilder.append(" ");

        stringBuilder.append(goodsName);
        tv.setText(stringBuilder);
    }

    /**
     * 我的收藏商品收藏列表商品名称带标签
     * @param context
     * @param tv
     * @param goodsName
     */
    public static void setGoodsName1(Context context, TextView tv, String lable , String goodsName,int textSize){
        SpannableStringBuilder stringBuilder = new SpannableStringBuilder();
        int id = 0;
        switch(lable) {
            case "自营":
                id = R.color.color_ff03c4cb;
                break;
            case "到店":
                id = R.color.color_ff22b38c;
                break;
            case "全球购":
                id = R.color.color_ff7242fd;
                break;
            case "到家":
                id = R.color.card_red_color;
                break;
        }
        if(id != 0){
            //第一个Span
            stringBuilder.append(" ");
            IconTextSpan topSpan = new IconTextSpan(context, id, lable,textSize);
            stringBuilder.setSpan(topSpan, 0, stringBuilder.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            stringBuilder.append(" ");
        }

        stringBuilder.append(goodsName);
        tv.setText(stringBuilder);
    }

    /**
     * cms挂件商品名称
     * @param context
     * @param tv
     * @param goodsName
     */
    public static void setCmsGoodsName(Context context, TextView tv, String lable , String lableFontColor,String lablebgColor, String goodsName){
        SpannableStringBuilder stringBuilder = new SpannableStringBuilder();
        int lableFontColorId = Color.parseColor(lableFontColor);
        int lablebgColorId = Color.parseColor(lablebgColor);
        //第一个Span
        if(!StringUtil.isEmpty(lable)) {
            stringBuilder.append(" ");
            RoundedBackgroundSpan topSpan = new RoundedBackgroundSpan(context, lablebgColorId, lableFontColorId, lable);
            stringBuilder.setSpan(topSpan, 0, stringBuilder.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            stringBuilder.append(" ");
        }

        stringBuilder.append(goodsName);
        tv.setText(stringBuilder);
    }
}
