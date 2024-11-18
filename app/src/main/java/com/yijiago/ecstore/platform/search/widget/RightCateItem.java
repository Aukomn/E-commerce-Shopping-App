package com.yijiago.ecstore.platform.search.widget;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.widget.drawable.CornerBorderDrawable;

//右边分类item
public class RightCateItem extends FrameLayout {

    //是否选中
    private boolean mTick;

    //标题
    private TextView mTextView;

    //背景
    private CornerBorderDrawable mDrawable;

    public RightCateItem(@NonNull Context context) {
        super(context);
    }

    public RightCateItem(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public RightCateItem(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        mTextView = findViewById(R.id.text);
        mDrawable = new CornerBorderDrawable();
        mDrawable.setCornerRadius(SizeUtil.pxFormDip(3, getContext()));
        mDrawable.setBorderWidth(SizeUtil.pxFormDip(0.5f, getContext()));
        mDrawable.setBorderColor(Color.parseColor("#666666"));
        mDrawable.attachView(mTextView);
    }

    public TextView getTextView() {
        return mTextView;
    }

    public void setTick(boolean tick) {
        if(mTick != tick){
            mTick = tick;
            mTextView.setTextColor(mTick ? ContextCompat.getColor(getContext(), R.color.color_ff101b) :
                    ContextCompat.getColor(getContext(), R.color.color_333333));
            mDrawable.setBorderColor(mTick ? ContextCompat.getColor(getContext(), R.color.color_ff101b) : Color
                    .parseColor("#666666"));
        }
    }
}
