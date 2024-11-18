package com.yijiago.ecstore.widget.loading;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.widget.drawable.CornerBorderDrawable;
import com.yijiago.ecstore.widget.drawable.LoadingDrawable;

//加载中视图
public class DefaultLoadingView extends LoadingView {

    //菊花
    protected ImageView mImageView;
    protected LoadingDrawable mLoadingDrawable;

    //文字
    protected TextView mTextView;

    //容器
    protected FrameLayout mContainer;

    public DefaultLoadingView(@NonNull Context context) {
        super(context);
    }

    public DefaultLoadingView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public DefaultLoadingView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        mImageView = findViewById(R.id.loading);
        mLoadingDrawable = new LoadingDrawable(getContext());
        mImageView.setImageDrawable(mLoadingDrawable);

        mTextView = findViewById(R.id.text_view);
        mContainer = findViewById(R.id.container);

        CornerBorderDrawable.setDrawable(mContainer, 15, Color.parseColor("#4c4c4c"));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        mLoadingDrawable.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        mLoadingDrawable.stop();
    }

    public TextView getTextView() {
        return mTextView;
    }

    @NonNull
    @Override
    public View getContentView() {
        return mContainer;
    }
}
