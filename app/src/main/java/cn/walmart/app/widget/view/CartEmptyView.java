package cn.walmart.app.widget.view;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;

import cn.walmart.app.R;
import cn.walmart.app.widget.StateButton;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/27 1:12
 * @description : 空数据状态布局
 */
public class CartEmptyView extends RelativeLayout {

    public static final EmptyType TYPE_DEFAULT = new EmptyType(R.mipmap.img_empty_not_found, "没有发现内容呀");

    public static final EmptyType TYPE_SHOP_CART = new EmptyType(R.mipmap.cert_null, "购物车空空如也","心仪的都加进来");


    public static final EmptyType TYPE_ORDER = new EmptyType(R.mipmap.img_empty_no_order_zw, "您还没有相关订单");

    ImageView mEmptyImageIV;

    TextView mRegretTV;

    TextView mEmptyDescriptionTV;

    TextView mEmptyAction;

    EmptyType mEmptyType;

    LinearLayout ll_global_empty;

    String bgColor;

    public CartEmptyView(Context context) {
        this(context, CartEmptyView.TYPE_DEFAULT);
    }

    public CartEmptyView(Context context, EmptyType emptyType) {
        super(context);
        this.mEmptyType = emptyType;
        initViews();
    }

    public CartEmptyView(Context context, EmptyType emptyType, String bgColor) {
        super(context);
        this.mEmptyType = emptyType;
        this.bgColor = bgColor;
        initViews();
    }

    private void initViews() {
        View.inflate(getContext(), R.layout.layout_cart_empty, this);

        ll_global_empty = findViewById(R.id.ll_global_empty);
        mEmptyImageIV = findViewById(R.id.iv_empty_image);
        mRegretTV = findViewById(R.id.tv_regret);
        mEmptyDescriptionTV = findViewById(R.id.tv_empty_description);
        mEmptyAction = findViewById(R.id.btn_empty_action);

        if (mEmptyType != null) {
            mEmptyImageIV.setImageResource(mEmptyType.getImageRes());

            mRegretTV.setVisibility(TextUtils.isEmpty(mEmptyType.getRegret()) ? View.GONE : View.VISIBLE);
            mRegretTV.setText(mEmptyType.getRegret());

            mEmptyDescriptionTV.setVisibility(TextUtils.isEmpty(mEmptyType.getDescription()) ? View.GONE : View.VISIBLE);
            mEmptyDescriptionTV.setText(mEmptyType.getDescription());
        }

        if (bgColor != null) {
            ll_global_empty.setBackgroundColor(Color.parseColor(bgColor));
        }
    }

    public CartEmptyView setEmptyImage(@DrawableRes int resId) {
        mEmptyImageIV.setImageResource(resId);
        return this;
    }

    public CartEmptyView setEmptyDescription(CharSequence text) {
        mEmptyDescriptionTV.setText(text);
        return this;
    }

    public CartEmptyView setEmptyActionEnable(boolean enable) {
        mEmptyAction.setVisibility(enable ? View.VISIBLE : View.GONE);
        return this;
    }

    public CartEmptyView setEmptyActionText(CharSequence text) {
        mEmptyAction.setText(text);
        return this;
    }

    public CartEmptyView setEmptyActionListener(OnClickListener onClickListener) {
        mEmptyAction.setOnClickListener(onClickListener);
        mEmptyAction.setVisibility(View.VISIBLE);
        return this;
    }

    public CartEmptyView setEmptyActionBg(int color) {
//        mEmptyAction.setNormalBackgroundColor(color);
        return this;
    }
    public CartEmptyView setEmptyActionStroke(int color) {
//        mEmptyAction.setNormalStrokeColor(color);
        return this;
    }
    public CartEmptyView setEmptyActionTextColor(int color) {
//        mEmptyAction.setNormalTextColor(color);
        return this;
    }

    public CartEmptyView setEmptyActionBgSe(int color) {
//        mEmptyAction.setPressedBackgroundColor(color);
        return this;
    }
    public CartEmptyView setEmptyActionStrokeSe(int color) {
//        mEmptyAction.setPressedStrokeColor(color);
        return this;
    }
    public CartEmptyView setEmptyActionTextColorSe(int color) {
//        mEmptyAction.setPressedTextColor(color);
        return this;
    }

    private static class EmptyType {

        private int imageRes;
        private String regret;
        private String description;

        public EmptyType(@DrawableRes int imageRes, String description) {
            this.imageRes = imageRes;
            this.description = description;
        }

        public EmptyType(@DrawableRes int imageRes, String regret, String description) {
            this.imageRes = imageRes;
            this.regret = regret;
            this.description = description;
        }

        public int getImageRes() {
            return imageRes;
        }

        public void setImageRes(int imageRes) {
            this.imageRes = imageRes;
        }

        public String getRegret() {
            return regret;
        }

        public void setRegret(String regret) {
            this.regret = regret;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }

}
