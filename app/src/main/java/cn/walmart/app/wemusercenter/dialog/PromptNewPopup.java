package cn.walmart.app.wemusercenter.dialog;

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
public class PromptNewPopup extends BasePopupWindow {

    ImageView ivType;
    TextView tvTitle;
    TextView tvContent;
    TextView tvLeft;
    TextView tvRight;

    public PromptNewPopup(Context context) {
        super(context);

        setOutSideDismiss(false);

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_propmt_new);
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

    public PromptNewPopup setNewDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
        return this;
    }

    public PromptNewPopup setImg() {
        setImg(R.mipmap.ic_del_shopping_cart_goods);
        return this;
    }

    public PromptNewPopup setImg(int resId) {
        ivType.setVisibility(View.VISIBLE);
        ivType.setImageResource(resId);
        return this;
    }

    public PromptNewPopup setTitle(CharSequence charSequence) {
        tvTitle.setVisibility(View.VISIBLE);
        tvTitle.setText(charSequence);
        return this;
    }

    public PromptNewPopup setContent(CharSequence charSequence) {
        tvContent.setVisibility(View.VISIBLE);
        tvContent.setText(charSequence);
        return this;
    }

    public PromptNewPopup setLeftText(CharSequence charSequence) {
        tvLeft.setVisibility(View.VISIBLE);
        tvLeft.setText(charSequence);
        return this;
    }

    public PromptNewPopup setRightText(CharSequence charSequence) {
        tvRight.setVisibility(View.VISIBLE);
        tvRight.setText(charSequence);
        return this;
    }

    public PromptNewPopup withLeftClick(View.OnClickListener listener) {
        withLeftClick(listener, true);
        return this;
    }

    public PromptNewPopup withLeftClick(View.OnClickListener listener, boolean dismissWhenClick) {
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

    public PromptNewPopup withRightClick(View.OnClickListener listener) {
        withRightClick(listener, true);
        return this;
    }
    public PromptNewPopup withCloseClick(View.OnClickListener listener) {
        withCloselick(listener, true);
        return this;
    }

    public PromptNewPopup withCloselick(View.OnClickListener listener, boolean dismissWhenClick) {
        findViewById(R.id.btn_close_add).setVisibility(View.VISIBLE);
        findViewById(R.id.btn_close_add).setOnClickListener(new View.OnClickListener() {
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
    public PromptNewPopup withRightClick(View.OnClickListener listener, boolean dismissWhenClick) {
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

    public PromptNewPopup setRightBg() {
        tvRight.setBackgroundResource(R.drawable.shape_r20_null_gray_999);
        tvRight.setTextColor(Color.parseColor("#333333"));
        return this;
    }

    public PromptNewPopup setImgGone() {
        ivType.setVisibility(View.GONE);
        return this;
    }

}