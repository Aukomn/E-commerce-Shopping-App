package com.yijiago.ecstore.popup;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.widget.StateButton;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

public class PromptPopup extends BasePopupWindow {

    TextView mContentTV;

    StateButton mConfirmBtn;

    StateButton mCancelBtn;

    StateButton mKnownBtn;

    FrameLayout mFlContainer;

    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.btn_cancel:
                    dismiss();
                    break;
                case R.id.btn_confirm:
                    break;
            }
        }
    };

    public PromptPopup(Context context) {
        super(context);

        setOutSideDismiss(false);

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_propmt);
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
        mContentTV = findViewById(R.id.tv_content);
        mFlContainer = findViewById(R.id.fl_container);

        mConfirmBtn = findViewById(R.id.btn_confirm);
        mConfirmBtn.setOnClickListener(onClickListener);

        mCancelBtn = findViewById(R.id.btn_cancel);
        mCancelBtn.setOnClickListener(onClickListener);

        mKnownBtn = findViewById(R.id.btn_known);
    }

    public PromptPopup setContent(CharSequence charSequence) {
        mContentTV.setText(charSequence);
        mContentTV.setVisibility(View.VISIBLE);
        mFlContainer.setVisibility(View.GONE);
        return this;
    }

    public PromptPopup setCancelText(CharSequence charSequence) {
        mCancelBtn.setText(charSequence);
        return this;
    }

    public PromptPopup setConfirmText(CharSequence charSequence) {
        mConfirmBtn.setText(charSequence);
        return this;
    }

    public PromptPopup withConfirmClick(View.OnClickListener listener) {
        withConfirmClick(listener, false);
        return this;
    }

    public PromptPopup setCustomView(int layoutId) {
        mContentTV.setVisibility(View.GONE);
        mFlContainer.setVisibility(View.VISIBLE);
        View view = LayoutInflater.from(getContext()).inflate(layoutId, null, false);
        mFlContainer.addView(view);
        return this;
    }

    public PromptPopup withConfirmClick(View.OnClickListener listener, boolean dismissWhenClick) {
        findViewById(R.id.btn_confirm).setOnClickListener(new View.OnClickListener() {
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

    public PromptPopup withKnownClick(View.OnClickListener listener) {

        mCancelBtn.setVisibility(View.GONE);
        mConfirmBtn.setVisibility(View.GONE);
        mKnownBtn.setVisibility(View.VISIBLE);

        findViewById(R.id.btn_known).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onClick(v);
                }
                dismiss();
            }
        });

        return this;
    }

    public PromptPopup withKnownClick(CharSequence text, View.OnClickListener listener) {
        mCancelBtn.setVisibility(View.GONE);
        mConfirmBtn.setVisibility(View.GONE);
        mKnownBtn.setVisibility(View.VISIBLE);
        mKnownBtn.setText(text);
        findViewById(R.id.btn_known).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onClick(v);
                }
                dismiss();
            }
        });

        return this;
    }

}