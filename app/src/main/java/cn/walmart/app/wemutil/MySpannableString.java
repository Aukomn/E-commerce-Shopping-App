package cn.walmart.app.wemutil;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.BulletSpan;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.SubscriptSpan;
import android.text.style.SuperscriptSpan;
import android.text.style.TypefaceSpan;
import android.text.style.UnderlineSpan;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

import kotlin.Pair;

public class MySpannableString extends SpannableString {
    public int spanMode = Spanned.SPAN_EXCLUSIVE_EXCLUSIVE;
    // 初始时，待处理的索引范围为全部字符串
    public ArrayList<Pair<Integer,Integer>> rangeList = new ArrayList<>();
    public int textColor= 0;
    public Context context;
    public MySpannableString(Context context, CharSequence source) {
        super(source);
        this.context = context;
        rangeList.add(new Pair<>(0,source.length()));
    }
    /**
     *  匹配出现的第一个目标子串[target]，并记录开始和结束的index
     */
    public MySpannableString first(String target){
        rangeList.clear();
        int index = toString().indexOf(target);
        Pair range = new Pair(index, index + target.length());
        rangeList.add(range);
        return this;
    }


    /**
     *  匹配出现的最后一个目标子串[target]，并记录开始和结束的index
     */
    public MySpannableString last(String target){
        rangeList.clear();
        int index = toString().lastIndexOf(target);
        Pair range = new Pair(index, index + target.length());
        rangeList.add(range);
        return this;
    }
    /**
     *   匹配出现的所有目标子串[target]，并记录开始和结束的index
     */
    public MySpannableString all(String target){
        rangeList.clear();
        ArrayList<Integer> indexes = indexesOf(toString(), target);
        for (int index : indexes) {
            Pair range = new Pair(index, index + target.length());
            rangeList.add(range);
        }
        return this;
    }

    /**
     *  记录源字符串[src]中目标子串 [target]出现的索引位置
     */
    public ArrayList<Integer> indexesOf(String src,String target){
        ArrayList<Integer> position = new ArrayList<Integer>();
        int index = src.indexOf(target);
        while (index >= 0){
            position.add(index);
            index = src.indexOf(target,index+1);
        }
        return position;
    }
    /**
     * 手动输入一个起点索引[from]和终点索引[to]
     */
    public MySpannableString range(int from,int to){
        rangeList.clear();
        Pair range = new Pair(from, to+1);
        rangeList.add(range);
        return this;
    }
    /**
     * 手动输入所有起点和终点的索引范围[ranges]
     */
    public MySpannableString ranges(ArrayList<Pair<Integer,Integer>> ranges){
        rangeList.clear();
        rangeList.addAll(ranges);
        return this;
    }
    /**
     * 计算两个字符串[startText] 和 [endText]之间的字符串的索引，加入到待处理的集合中，后续的Span设置都是对该索引范围内的字串进行的
     */
    public MySpannableString ranges(String startText,String endText){
        rangeList.clear();
        int startIndex = toString().indexOf(startText) + startText.length() + 1;
        int endIndex = toString().lastIndexOf(endText) - 1;
        Pair range = new Pair(startIndex, endIndex);
        rangeList.add(range);
        return this;
    }
    /**
     * 给target字串设置文字绝对大小为[dp]
     */
    public MySpannableString size(int dp){
        for (Pair<Integer,Integer> range : rangeList) {
            AbsoluteSizeSpan sp = new AbsoluteSizeSpan(dp,true);
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 给target字串设置文字相对大小，指相对于文本设定的大小的相对比例为[proportion]
     */
    public MySpannableString scaleSize(int proportion){
        for (Pair<Integer,Integer> range : rangeList) {
            RelativeSizeSpan sp = new RelativeSizeSpan(proportion);
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 给target字串设置样式（粗体）
     */
    public MySpannableString bold(){
        for (Pair<Integer,Integer> range : rangeList) {
            StyleSpan sp = new StyleSpan(Typeface.BOLD);
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 给target字串设置样式（斜体）
     */
    public MySpannableString italic(){
        for (Pair<Integer,Integer> range : rangeList) {
            StyleSpan sp = new StyleSpan(Typeface.ITALIC);
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 给target字串设置样式（正常）
     */
    public MySpannableString normal(){
        for (Pair<Integer,Integer> range : rangeList) {
            StyleSpan sp = new StyleSpan(Typeface.NORMAL);
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 给target字串设置样式（粗斜体）
     */
    public MySpannableString boldAndItalic(){
        for (Pair<Integer,Integer> range : rangeList) {
            StyleSpan sp = new StyleSpan(Typeface.BOLD_ITALIC);
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 字体样式，可以设置不同的字体，比如系统自带的SANS_SERIF、MONOSPACE和SERIF
     */
    public MySpannableString font(String font){
        for (Pair<Integer,Integer> range : rangeList) {
            TypefaceSpan sp = new TypefaceSpan(font);
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 字体样式，可以设置本地字体库
     */
    public MySpannableString fontLocal(Typeface typeface){
        for (Pair<Integer,Integer> range : rangeList) {
            CustomTypefaceSpan sp = new CustomTypefaceSpan(typeface);
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 给target字串添加删除线
     */
    public MySpannableString strikethrough(){
        for (Pair<Integer,Integer> range : rangeList) {
            StrikethroughSpan sp = new StrikethroughSpan();
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 给target字串添加下划线
     */
    public MySpannableString underline(){
        for (Pair<Integer,Integer> range : rangeList) {
            UnderlineSpan sp = new UnderlineSpan();
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 类似于HTML中的<li>标签的圆点效果,[dp]表示圆点和字体的间距，[colorRes]表示圆点的颜色
     */
    @SuppressLint("ResourceAsColor")
    public MySpannableString bullet(int dp,int colorRes){
        for (Pair<Integer,Integer> range : rangeList) {
            BulletSpan sp = new BulletSpan(dp,colorRes);
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 字体颜色 [colorRes]表示target字串的字体颜色
     */
    public MySpannableString textColor(int colorRes){
        textColor = ContextCompat.getColor(context, colorRes);
        for (Pair<Integer,Integer> range : rangeList) {
            ForegroundColorSpan sp = new ForegroundColorSpan(textColor);
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 将target字串作为下标
     */
    public MySpannableString subscript(){
        for (Pair<Integer,Integer> range : rangeList) {
            SubscriptSpan sp = new SubscriptSpan();
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }

    /**
     * 将target字串作为上标
     */
    public MySpannableString superscript(){
        for (Pair<Integer,Integer> range : rangeList) {
            SuperscriptSpan sp = new SuperscriptSpan();
            setSpan(sp, range.getFirst(), range.getSecond(), spanMode);
        }
        return this;
    }
    /**
     * 给[textView]设置一个点击事件[onTextClickListener]
     */
    public MySpannableString onClick(TextView textView,boolean isHaveLine,MySpanTextClickListener onTextClickListener){
        for (Pair<Integer,Integer> range : rangeList) {
            ClickableSpan span = new ClickableSpan(){
                @Override
                public void onClick(@NonNull View widget) {
                    onTextClickListener.onClick();
                }

                @Override
                public void updateDrawState(@NonNull TextPaint ds) {
                    ds.setUnderlineText(isHaveLine);
                }
            };
            setSpan(span, range.getFirst(), range.getSecond(), spanMode);
        }
        textView.setHighlightColor(Color.TRANSPARENT);
        textView.setMovementMethod(LinkMovementMethod.getInstance()); 
        return this;
    }
    
    interface MySpanTextClickListener{
        void onClick();
    }
    
   
}
