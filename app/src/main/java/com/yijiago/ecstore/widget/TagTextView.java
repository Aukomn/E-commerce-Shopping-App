package com.yijiago.ecstore.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatTextView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.ScreenUtil;

import java.util.List;

/**
 * ClassName: TagTextView
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.widget
 * @date 2021/7/9 11:56 PM
 */
public class TagTextView extends AppCompatTextView {
    private View view;//标签布局的最外层布局
    private Context mContext;
    private TextView tv_tag;
    private StringBuffer content_buffer;

    /**
     * 字体大小
     */
    private int mTextSize = getResources().getDimensionPixelSize(R.dimen.sp_9);

    /**
     * 字体字体颜色
     */
    private int mTextColor = Color.parseColor("#ffffff");

    /**
     * 字体间距
     */
    private int mTextPaddingLeft = getResources().getDimensionPixelSize(R.dimen.dp_3);
    private int mTextPaddingRight = getResources().getDimensionPixelSize(R.dimen.dp_4);
    private int mTextPaddingTop = getResources().getDimensionPixelSize(R.dimen.dp_0);
    private int mTextPaddingBottom = getResources().getDimensionPixelSize(R.dimen.dp_1);

    //必须重写所有的构造器，否则可能会出现无法inflate布局的错误！
    public TagTextView(Context context) {
        this(context, null, 0);
        mContext = context;
    }


    public TagTextView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
        mContext = context;
    }

    public TagTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mContext = context;
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.TagTextView);
        mTextSize = typedArray.getDimensionPixelSize(R.styleable.TagTextView_text_size, mTextSize);
        mTextPaddingLeft = typedArray.getDimensionPixelSize(R.styleable.TagTextView_text_padding_left, mTextPaddingLeft);
        mTextPaddingTop = typedArray.getDimensionPixelSize(R.styleable.TagTextView_text_padding_top, mTextPaddingTop);
        mTextPaddingRight = typedArray.getDimensionPixelSize(R.styleable.TagTextView_text_padding_right, mTextPaddingRight);
        mTextPaddingBottom = typedArray.getDimensionPixelSize(R.styleable.TagTextView_text_padding_bottom, mTextPaddingBottom);
        mTextColor = typedArray.getColor(R.styleable.TagTextView_text_color, mTextColor);
    }

    /**
     * 支持多个tab标签
     */
//    public void setContentAndTag(String content, List<String> tags) {
//        content_buffer = new StringBuffer();
//        for (String item : tags) {//将每个tag的内容添加到content后边，之后将用drawable替代这些tag所占的位置
//            content_buffer.append(item);
//        }
//        content_buffer.append(content);
//        SpannableString spannableString = new SpannableString(content_buffer);
//        for (int i = 0; i < tags.size(); i++) {
//            String item = tags.get(i);
//            View view = LayoutInflater.from(mContext).inflate(R.layout.layout_text_tab, null);//R.layout.tag是每个标签的布局
//            tv_tag = view.findViewById(R.id.tv_tag);
//            tv_tag.setText(item);
//            Bitmap bitmap = convertViewToBitmap(view);
//            Drawable d = new BitmapDrawable(bitmap);
//            d.setBounds(0, 0, tv_tag.getWidth(), tv_tag.getHeight());//缺少这句的话，不会报错，但是图片不回显示
//            ImageSpan span = new ImageSpan(d, ImageSpan.ALIGN_BOTTOM);//图片将对齐底部边线
//            int startIndex;
//            int endIndex;
//            startIndex = getLastLength(tags, i);
//            endIndex = startIndex + item.length();
//            Log.e("tag", "the start is" + startIndex + "the end is" + endIndex);
//            spannableString.setSpan(span, startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
//        }
//        setText(spannableString);
//        setGravity(Gravity.CENTER_VERTICAL);
//    }

    /**
     * 支持单个标签
     */
    public void setContentAndTag(String content, String item, int drawableId) {
        content_buffer = new StringBuffer();
        content = TextUtils.isEmpty(content) ? "" : content;
        item = TextUtils.isEmpty(item) ? "" : item;
        content_buffer.append(item);
        content_buffer.append(content);
        SpannableString spannableString = new SpannableString(content_buffer);

        View view = LayoutInflater.from(mContext).inflate(R.layout.layout_text_tab, null);//R.layout.tag是每个标签的布局
        tv_tag = view.findViewById(R.id.tv_tag);
        tv_tag.setText(item);
        tv_tag.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize);
        tv_tag.setBackgroundResource(drawableId);
        tv_tag.setPadding(mTextPaddingLeft, mTextPaddingTop, mTextPaddingRight, mTextPaddingBottom);
        Bitmap bitmap = convertViewToBitmap(view);
        Drawable d = new BitmapDrawable(bitmap);
        d.setBounds(0, 0, tv_tag.getWidth(), tv_tag.getHeight());//缺少这句的话，不会报错，但是图片不回显示
        ImageSpan span = new ImageSpan(d, ImageSpan.ALIGN_BOTTOM);//图片将对齐底部边线
        //Log.e("tag", "the start is" + 0 + "the end is" + item.length());
        spannableString.setSpan(span, 0, item.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        setText(spannableString);
        setGravity(Gravity.CENTER_VERTICAL);
    }

    /**
     * 支持单个标签
     */
    public void setContentAndTag(String content, String item, Drawable drawable) {
        content_buffer = new StringBuffer();
        content = TextUtils.isEmpty(content) ? "" : content;
        item = TextUtils.isEmpty(item) ? "" : item;
        content_buffer.append(item);
        content_buffer.append(content);
        SpannableString spannableString = new SpannableString(content_buffer);

        View view = LayoutInflater.from(mContext).inflate(R.layout.layout_text_tab, null);//R.layout.tag是每个标签的布局
        tv_tag = view.findViewById(R.id.tv_tag);
        tv_tag.setText(item);
        tv_tag.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize);
        tv_tag.setBackground(drawable);
        tv_tag.setPadding(mTextPaddingLeft, mTextPaddingTop, mTextPaddingRight, mTextPaddingBottom);
        Bitmap bitmap = convertViewToBitmap(view);
        Drawable d = new BitmapDrawable(bitmap);
        d.setBounds(0, 0, tv_tag.getWidth(), tv_tag.getHeight());//缺少这句的话，不会报错，但是图片不回显示
        ImageSpan span = new ImageSpan(d, ImageSpan.ALIGN_BOTTOM);//图片将对齐底部边线
        //Log.e("tag", "the start is" + 0 + "the end is" + item.length());
        spannableString.setSpan(span, 0, item.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        setText(spannableString);
        setGravity(Gravity.CENTER_VERTICAL);
    }



    private static Bitmap convertViewToBitmap(View view) {
        view.measure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
        view.buildDrawingCache();
        Bitmap bitmap = view.getDrawingCache();
        return bitmap;
    }


    private int getLastLength(List<String> list, int maxLength) {
        int length = 0;
        for (int i = 0; i < maxLength; i++) {
            length += list.get(i).length();
        }
        return length;
    }
}
