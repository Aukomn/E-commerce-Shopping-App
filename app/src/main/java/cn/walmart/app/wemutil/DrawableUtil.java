package cn.walmart.app.wemutil;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;

import androidx.annotation.ColorInt;
import androidx.core.graphics.drawable.DrawableCompat;

/**
 *  drawable 工具类
 */

public class DrawableUtil {

    /**
     * 获取着色的 drawable
     * @param drawable 要着色的
     * @param tintColor 对应颜色
     * @return 着色后的drawable
     */
    public static Drawable getTintDrawable(Drawable drawable, @ColorInt int tintColor){

        Drawable wrapDrawable = DrawableCompat.wrap(drawable);
        DrawableCompat.setTint(wrapDrawable, tintColor);
        return wrapDrawable;
    }

    public static Drawable getTintListDrawable(Drawable drawable, ColorStateList colorStateList){

        Drawable wrapDrawable = DrawableCompat.wrap(drawable);
        DrawableCompat.setTintList(wrapDrawable, colorStateList);
        return wrapDrawable;
    }

    /**
     * 获取 圆角背景图
     */
    public static Drawable setRadiusBackground(String color, float topL, float bottomL, float topR, float bottomR) {
        GradientDrawable shapeDrawable = new GradientDrawable();
        // 设置形状为矩形
        shapeDrawable.setShape(GradientDrawable.RECTANGLE);
        // 设置背景颜色
        shapeDrawable.setColor(Color.parseColor(color));
        // 创建一个圆角数组，分别表示左上、右上、右下和左下的圆角半径
        shapeDrawable.setCornerRadii(new float[]{ScreenUtil.dp2px(topL), ScreenUtil.dp2px(bottomR),
                ScreenUtil.dp2px(topR), ScreenUtil.dp2px(topR),
                ScreenUtil.dp2px(topL),ScreenUtil.dp2px(bottomR),
                ScreenUtil.dp2px(bottomL),ScreenUtil.dp2px(bottomL)});
        return shapeDrawable;
    }
}
