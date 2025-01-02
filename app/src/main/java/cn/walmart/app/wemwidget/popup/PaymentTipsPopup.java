package cn.walmart.app.wemwidget.popup;

import android.content.Context;
import android.graphics.Color;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import cn.walmart.app.R;
import cn.walmart.app.wemutil.StringUtil;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/25 0:40
 * @description : 提示弹窗 - 可带顶部图标
 */
public class PaymentTipsPopup extends BasePopupWindow {

    ImageView ivType;
    TextView tvContent;
    TextView tvRight;

    public PaymentTipsPopup(Context context) {
        super(context);

        setOutSideDismiss(false);

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_payment_tips);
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
        tvContent = findViewById(R.id.tv_content);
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

    public PaymentTipsPopup setNewDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
        return this;
    }

    public PaymentTipsPopup setImg(String msgUrl) {
        if(!StringUtil.isEmpty(msgUrl)){
            ivType.setVisibility(View.VISIBLE);
            Glide.with(getContext()).load(msgUrl).fitCenter().into(ivType);
        }
        return this;
    }

    public PaymentTipsPopup setContent(CharSequence charSequence) {
        tvContent.setVisibility(View.VISIBLE);
        tvContent.setText(charSequence);
        return this;
    }

    public PaymentTipsPopup setRightText(CharSequence charSequence) {
        tvRight.setVisibility(View.VISIBLE);
        tvRight.setText(charSequence);
        return this;
    }

    public PaymentTipsPopup withRightClick(View.OnClickListener listener) {
        withRightClick(listener, true);
        return this;
    }

    public PaymentTipsPopup withRightClick(View.OnClickListener listener, boolean dismissWhenClick) {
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

    public PaymentTipsPopup setRightBg() {
        tvRight.setBackgroundResource(R.drawable.shape_r20_null_gray_999);
        tvRight.setTextColor(Color.parseColor("#333333"));
        return this;
    }

    public PaymentTipsPopup setImgGone() {
        ivType.setVisibility(View.GONE);
        return this;
    }

}