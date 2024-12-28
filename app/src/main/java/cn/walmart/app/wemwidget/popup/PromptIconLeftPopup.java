package cn.walmart.app.wemwidget.popup;

import android.content.Context;
import android.graphics.Color;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;

import cn.walmart.app.R;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/25 0:40
 * @description : 提示弹窗 - 可带顶部图标
 */
public class PromptIconLeftPopup extends BasePopupWindow {

    ImageView ivType;
    TextView tvTitle;
    TextView tvContent;
    TextView tvLeft;
    TextView tvRight;

    public PromptIconLeftPopup(Context context) {
        super(context);

        setOutSideDismiss(false);

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_propmt_pic_left);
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
        ivType = findViewById(R.id.iv_type);
        tvTitle = findViewById(R.id.tv_title);
        tvContent = findViewById(R.id.tv_content);
        tvLeft = findViewById(R.id.tv_left);
        tvRight = findViewById(R.id.tv_right);

        tvContent.setMovementMethod(ScrollingMovementMethod.getInstance());

        tvLeft.setOnClickListener(onClickListener);
        tvRight.setOnClickListener(onClickListener);

        setDismiss(false);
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

    public PromptIconLeftPopup setNewDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
        return this;
    }

    public PromptIconLeftPopup setImg() {
        setImg(R.mipmap.warning_popup_icon);
        return this;
    }

    public PromptIconLeftPopup setImg(int resId) {
        ivType.setVisibility(View.VISIBLE);
        ivType.setImageResource(resId);
        return this;
    }

    public PromptIconLeftPopup setTitle(CharSequence charSequence) {
        tvTitle.setVisibility(View.VISIBLE);
        tvTitle.setText(charSequence);
        return this;
    }

    public PromptIconLeftPopup setContent(CharSequence charSequence) {
        tvContent.setVisibility(View.VISIBLE);
        tvContent.setText(charSequence);
        return this;
    }

    public PromptIconLeftPopup setLeftText(CharSequence charSequence) {
        tvLeft.setVisibility(View.VISIBLE);
        tvLeft.setText(charSequence);
        return this;
    }

    public PromptIconLeftPopup setRightText(CharSequence charSequence) {
        tvRight.setVisibility(View.VISIBLE);
        tvRight.setText(charSequence);
        return this;
    }

    public PromptIconLeftPopup withLeftClick(View.OnClickListener listener) {
        withLeftClick(listener, true);
        return this;
    }

    public PromptIconLeftPopup withLeftClick(View.OnClickListener listener, boolean dismissWhenClick) {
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

    public PromptIconLeftPopup withRightClick(View.OnClickListener listener) {
        withRightClick(listener, true);
        return this;
    }

    public PromptIconLeftPopup withRightClick(View.OnClickListener listener, boolean dismissWhenClick) {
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

    public PromptIconLeftPopup setRightBg() {
        tvRight.setBackgroundResource(R.drawable.shape_r20_null_gray_999);
        tvRight.setTextColor(Color.parseColor("#333333"));
        return this;
    }

    public PromptIconLeftPopup setImgGone() {
        ivType.setVisibility(View.GONE);
        return this;
    }

}