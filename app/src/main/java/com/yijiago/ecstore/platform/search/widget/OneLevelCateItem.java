package com.yijiago.ecstore.platform.search.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;

//左边分类
public class OneLevelCateItem extends LinearLayout {

    //文字
    private TextView mTextView;


    //是否选中
    private boolean mTick;

    public OneLevelCateItem(@NonNull Context context) {
        super(context);
    }

    public OneLevelCateItem(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public OneLevelCateItem(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setTick(boolean tick) {
        mTick = tick;
    }


    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        mTextView = findViewById(R.id.screen_text);
    }
}
