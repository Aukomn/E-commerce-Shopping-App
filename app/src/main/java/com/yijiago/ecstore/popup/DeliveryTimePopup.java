package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.Color;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;

import com.yijiago.ecstore.R;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

public class DeliveryTimePopup extends BasePopupWindow {

    TextView tvContent;
    TextView tvRight;

    public DeliveryTimePopup(Context context) {
        super(context);
        setOutSideDismiss(false);
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_delivery_time_change);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getDefaultScaleAnimation(true);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getDefaultScaleAnimation(false);
    }

    private void initView() {
        tvContent = findViewById(R.id.tv_delivery_time);
        tvRight = findViewById(R.id.tv_right);
        tvContent.setMovementMethod(ScrollingMovementMethod.getInstance());
        tvRight.setOnClickListener(onClickListener);

        setDismiss(true);
    }

    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            dismiss();
        }
    };

    protected void setDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
    }

    public DeliveryTimePopup setContent(CharSequence charSequence) {
        tvContent.setText(charSequence);
        return this;
    }

    public DeliveryTimePopup setRightText(CharSequence charSequence) {
        tvRight.setVisibility(View.VISIBLE);
        tvRight.setText(charSequence);
        return this;
    }

    public DeliveryTimePopup withRightClick(View.OnClickListener listener, boolean dismissWhenClick) {
        findViewById(R.id.tv_right).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onClick(v);
                if (dismissWhenClick) {
                    dismiss();
                }
            }
        });
        return this;
    }


}