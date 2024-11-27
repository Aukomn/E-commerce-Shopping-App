package cn.walmart.app.popup;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import cn.walmart.app.R;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

/**
 * @description : 购物车超重
 */
public class PromptCartWeightPopup extends BasePopupWindow {

    ImageView ivType;
    TextView tvTitle;
    TextView tvContent1, tvName1;
    TextView tvContent2, tvName2;
    TextView tvContent3, tvName3;
    LinearLayout ll_weight1, ll_weight2, ll_weight3;
    TextView tvLeft;
    TextView tvRight;

    public PromptCartWeightPopup(Context context) {
        super(context);

        setOutSideDismiss(false);

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_propmt_cart_weight);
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
        tvContent1 = findViewById(R.id.tv_content1);
        tvContent2 = findViewById(R.id.tv_content2);
        tvContent3 = findViewById(R.id.tv_content3);
        tvName1 = findViewById(R.id.tv_name1);
        tvName2 = findViewById(R.id.tv_name2);
        tvName3 = findViewById(R.id.tv_name3);
        ll_weight1 = findViewById(R.id.ll_weight1);
        ll_weight2 = findViewById(R.id.ll_weight2);
        ll_weight3 = findViewById(R.id.ll_weight3);
        tvLeft = findViewById(R.id.tv_left);
        tvRight = findViewById(R.id.tv_right);

//        tvName.setMovementMethod(ScrollingMovementMethod.getInstance());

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

    public PromptCartWeightPopup setNewDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
        return this;
    }

    public PromptCartWeightPopup setImg() {
        setImg(R.mipmap.ic_del_shopping_cart_goods);
        return this;
    }

    public PromptCartWeightPopup setImg(int resId) {
        ivType.setVisibility(View.VISIBLE);
        ivType.setImageResource(resId);
        return this;
    }

    public PromptCartWeightPopup setTitle(CharSequence charSequence) {
        tvTitle.setVisibility(View.VISIBLE);
        tvTitle.setText(charSequence);

        return this;
    }

    public PromptCartWeightPopup setContent1(CharSequence charSequence, CharSequence charContent) {
        if (!TextUtils.isEmpty(charContent) && !TextUtils.isEmpty(charSequence)) {
            ll_weight1.setVisibility(View.VISIBLE);
        tvContent1.setText(charContent);
        tvName1.setText(charSequence);}

        return this;
    }

    public PromptCartWeightPopup setContent2(CharSequence charSequence, CharSequence charContent) {
        if (!TextUtils.isEmpty(charContent) && !TextUtils.isEmpty(charSequence)) {
            ll_weight2.setVisibility(View.VISIBLE);
            tvContent2.setText(charContent);
            tvName2.setText(charSequence);
        }
        return this;
    }

    public PromptCartWeightPopup setContent3(CharSequence charSequence, CharSequence charContent) {
        if (!TextUtils.isEmpty(charContent) && !TextUtils.isEmpty(charSequence)) {  ll_weight3.setVisibility(View.VISIBLE);
        tvContent3.setText(charContent);
        tvName3.setText(charSequence);}
        return this;
    }

    public PromptCartWeightPopup setLeftText(CharSequence charSequence) {
        tvLeft.setVisibility(View.VISIBLE);
        tvLeft.setText(charSequence);
        return this;
    }

    public PromptCartWeightPopup setRightText(CharSequence charSequence) {
        tvRight.setVisibility(View.VISIBLE);
        tvRight.setText(charSequence);
        return this;
    }

    public PromptCartWeightPopup withLeftClick(View.OnClickListener listener) {
        withLeftClick(listener, true);
        return this;
    }

    public PromptCartWeightPopup withLeftClick(View.OnClickListener listener, boolean dismissWhenClick) {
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

    public PromptCartWeightPopup withRightClick(View.OnClickListener listener) {
        withRightClick(listener, true);
        return this;
    }

    public PromptCartWeightPopup withRightClick(View.OnClickListener listener, boolean dismissWhenClick) {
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

    public PromptCartWeightPopup setRightBg() {
        tvRight.setBackgroundResource(R.drawable.shape_r20_null_gray_999);
        tvRight.setTextColor(Color.parseColor("#333333"));
        return this;
    }

    public PromptCartWeightPopup setImgGone() {
        ivType.setVisibility(View.GONE);
        return this;
    }

}