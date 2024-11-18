package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.Color;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.view.animation.Animation;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.yijiago.ecstore.R;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

public class CommonPopup extends BasePopupWindow {

    TextView tvTitle;
    TextView tvContent;
    TextView tvBottom;
    TextView tvTop;
    ImageView close;

    public CommonPopup(Context context) {
        super(context);

        setOutSideDismiss(false);

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_common);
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
        tvTitle = findViewById(R.id.tv_title);
        tvContent = findViewById(R.id.tv_content);
        tvBottom = findViewById(R.id.tv_bottom);
        tvTop = findViewById(R.id.tv_top);
        close = findViewById(R.id.close);

        tvContent.setMovementMethod(ScrollingMovementMethod.getInstance());

        tvBottom.setOnClickListener(onClickListener);
        tvTop.setOnClickListener(onClickListener);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onClosListener.close();
                dismiss();
            }
        });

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

    public CommonPopup setNewDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
        return this;
    }

    public CommonPopup setTitle(CharSequence charSequence) {
        tvTitle.setVisibility(View.VISIBLE);
        tvTitle.setText(charSequence);
        return this;
    }

    public CommonPopup setContent(CharSequence charSequence) {
        tvContent.setVisibility(View.VISIBLE);
        tvContent.setText(charSequence);
        return this;
    }

    public CommonPopup setBottomText(CharSequence charSequence) {
        tvBottom.setVisibility(View.VISIBLE);
        tvBottom.setText(charSequence);
        return this;
    }

    public CommonPopup setTopText(CharSequence charSequence) {
        tvTop.setVisibility(View.VISIBLE);
        tvTop.setText(charSequence);
        return this;
    }

    public CommonPopup withLeftClick(View.OnClickListener listener) {
        withLeftClick(listener, true);
        return this;
    }

    public CommonPopup withLeftClick(View.OnClickListener listener, boolean dismissWhenClick) {
        findViewById(R.id.tv_left).setOnClickListener(new View.OnClickListener() {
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

    public CommonPopup withTopClick(View.OnClickListener listener) {
        withTopClick(listener, true);
        return this;
    }

    public CommonPopup withTopClick(View.OnClickListener listener, boolean dismissWhenClick) {
        findViewById(R.id.tv_top).setOnClickListener(new View.OnClickListener() {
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

    public CommonPopup withBottomClick(View.OnClickListener listener) {
        withBottomClick(listener, true);
        return this;
    }

    public CommonPopup withBottomClick(View.OnClickListener listener, boolean dismissWhenClick) {
        findViewById(R.id.tv_bottom).setOnClickListener(new View.OnClickListener() {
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

    public CommonPopup setRightBg() {
        tvBottom.setBackgroundResource(R.drawable.shape_r20_null_gray_999);
        tvBottom.setTextColor(Color.parseColor("#333333"));
        return this;
    }

    OnCloseListener onClosListener;

    public void setCloseListener(OnCloseListener onSuccessListener) {
        this.onClosListener = onSuccessListener;
    }

    public interface OnCloseListener {
        void close();
    }

}