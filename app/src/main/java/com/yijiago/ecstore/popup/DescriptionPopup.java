package com.yijiago.ecstore.popup;

import android.content.Context;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.view.animation.Animation;
import android.widget.TextView;

import com.yijiago.ecstore.R;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

public class DescriptionPopup extends BasePopupWindow {

    TextView tvContent;
    TextView title;
    TextView tvRight;

    public DescriptionPopup(Context context) {
        super(context);
        setOutSideDismiss(false);
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_description);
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
        tvContent = findViewById(R.id.content);
        tvRight = findViewById(R.id.tv_right);
        title = findViewById(R.id.title);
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

    public DescriptionPopup setTitle(CharSequence charSequence) {
        title.setText(charSequence);
        return this;
    }

    public DescriptionPopup setContent(CharSequence charSequence) {
        tvContent.setText(charSequence);
        return this;
    }

    public DescriptionPopup setRightText(CharSequence charSequence) {
        tvRight.setVisibility(View.VISIBLE);
        tvRight.setText(charSequence);
        return this;
    }


}