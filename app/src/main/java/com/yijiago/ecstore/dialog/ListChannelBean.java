package com.yijiago.ecstore.dialog;

import android.graphics.drawable.Drawable;
import android.view.View;

/**
 * ClassName: ListChannelBean
 * Description:
 *
 * @author zhuming
 * @date 2021/5/6 6:08 PM
 */
public class ListChannelBean {
    /**
     * 显示的文本
     */
    public String label;
    public String type;
    /**
     * 设置字体颜色
     * 例：#151515
     */
    public String color;

    /**
     * 设置字体大小
     * 例：getResources().getDimension(R.dimen.y22)
     */
    public float size;
    /**
     * 字体加粗
     * Typeface.BOLD //粗体
     * Typeface.BOLD_ITALIC //粗斜体
     * Typeface.ITALIC //斜体
     * Typeface.NORMAL //常规
     * 4: getPaint().setFakeBoldText(true)
     */
    public int textStyle;

    /**
     * 行高
     */
    public float lineHeight;

    /**
     * 设置文本左右两边图片
     * 例：ContextCompat.getDrawable(getContext(), R.drawable.click_icon);
     */
    public Drawable leftDrawable;
    public Drawable rightDrawable;

    /**
     * 设置分割线的左右距离
     * 例：getResources().getDimension(R.dimen.y22)
     */
    public float lineMargin = -1;

    /**
     * 设置文本的点击事件，为null则没有点击事件
     */
    public View.OnClickListener onClickListener;

    public ListChannelBean(String label) {
        this.label = label;
    }

    public ListChannelBean(String label, float size, int textStyle, float lineMargin) {
        this.label = label;
        this.size = size;
        this.textStyle = textStyle;
        this.lineMargin = lineMargin;
    }

    public ListChannelBean(String label, String color, float size, float lineMargin) {
        this(label, color, size);
        this.lineMargin = lineMargin;
    }

    public ListChannelBean(String label, String color, float size) {
        this.label = label;
        this.color = color;
        this.size = size;
    }

    public ListChannelBean(String label, View.OnClickListener onClickListener) {
        this.label = label;
        this.onClickListener = onClickListener;
    }

    public ListChannelBean(String label, String color, View.OnClickListener onClickListener) {
        this.label = label;
        this.color = color;
        this.onClickListener = onClickListener;
    }

    public ListChannelBean(String label, String color, float lineMargin, View.OnClickListener onClickListener) {
        this.label = label;
        this.color = color;
        this.lineMargin = lineMargin;
        this.onClickListener = onClickListener;
    }

    public ListChannelBean(String label, float size, View.OnClickListener onClickListener) {
        this.label = label;
        this.size = size;
        this.onClickListener = onClickListener;
    }


    public ListChannelBean(String label, Drawable leftDrawable, Drawable rightDrawable, View.OnClickListener onClickListener) {
        this.label = label;
        this.leftDrawable = leftDrawable;
        this.rightDrawable = rightDrawable;
        this.onClickListener = onClickListener;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void setSize(float size) {
        this.size = size;
    }

    public ListChannelBean setLineHeight(float lineHeight) {
        this.lineHeight = lineHeight;
        return this;
    }

    public ListChannelBean setTextStyle(int textStyle) {
        this.textStyle = textStyle;
        return this;
    }

    public void setLeftDrawable(Drawable leftDrawable) {
        this.leftDrawable = leftDrawable;
    }

    public void setRightDrawable(Drawable rightDrawable) {
        this.rightDrawable = rightDrawable;
    }

    public void setOnClickListener(View.OnClickListener onClickListener) {
        this.onClickListener = onClickListener;
    }
}
