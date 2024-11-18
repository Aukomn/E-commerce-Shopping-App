package com.yijiago.ecstore.platform.search.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;

class PayBar extends LinearLayout {
    public PayBar(Context context) {
        super(context);
        init();
    }

    public PayBar(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PayBar(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.paybar,null);
    }


}
