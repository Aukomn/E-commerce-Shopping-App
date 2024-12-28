package cn.walmart.app.wemwidget.popup;

import android.content.Context;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.view.animation.Animation;
import android.widget.TextView;

import cn.walmart.app.R;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

public class PermissionExplainPopup extends BasePopupWindow {

    TextView tvContent;

    public PermissionExplainPopup(Context context) {
        super(context);
        setOutSideDismiss(false);
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_permission_explain);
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
        tvContent = findViewById(R.id.tv_explain);
        tvContent.setMovementMethod(ScrollingMovementMethod.getInstance());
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

    public PermissionExplainPopup setContent(CharSequence charSequence) {
        tvContent.setText(charSequence);
        return this;
    }

}