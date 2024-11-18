package com.yijiago.ecstore.widget.dialog;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.widget.AppBaseContainer;
import com.yijiago.ecstore.widget.drawable.CornerBorderDrawable;
import com.yijiago.ecstore.widget.listener.OnSingleClickListener;

///积分介绍
public class IntegralDialog extends BaseDialog {

    public IntegralDialog(@NonNull Context context) {
        super(context);
    }

    @Override
    public void onConfigure(Window window, AppBaseContainer.LayoutParams contentViewLayoutParams) {

        setCanceledOnTouchOutside(true);
        setCancelable(true);
        window.setWindowAnimations(0);
        WindowManager.LayoutParams layoutParams = window.getAttributes();
        layoutParams.gravity = Gravity.CENTER;
        layoutParams.width = WindowManager.LayoutParams.WRAP_CONTENT;
        layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
        window.setAttributes(layoutParams);
    }

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {
        parent.setBackgroundColor(Color.TRANSPARENT);
        View view = LayoutInflater.from(mContext).inflate(R.layout.integral_dialog, parent,
                false);

        CornerBorderDrawable drawable = new CornerBorderDrawable();
        drawable.setCornerRadius(SizeUtil.pxFormDip(8, mContext));
        drawable.setBackgroundColor(Color.WHITE);
        drawable.attachView(view);

        view.findViewById(R.id.got_it).setOnClickListener(new OnSingleClickListener() {
            @Override
            public void onSingleClick(View v) {
                dismiss();
            }
        });

        return view;
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }
}
