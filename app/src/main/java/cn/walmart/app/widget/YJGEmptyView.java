package cn.walmart.app.widget;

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

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/27 1:12
 * @description : 空数据状态布局
 */
public class YJGEmptyView extends RelativeLayout {

    public static final EmptyType TYPE_DEFAULT = new EmptyType(R.mipmap.img_empty_not_found, "没有发现内容呀");

    public static final EmptyType TYPE_SHOP_CART = new EmptyType(R.mipmap.cert_null, "购物车空空如也","心仪的都加进来");

    public static final EmptyType TYPE_COUPONS = new EmptyType(R.mipmap.img_empty_no_coupons, "很遗憾", "您暂无可以使用的优惠券");

    public static final EmptyType TYPE_ADDRESS_MANAGER = new EmptyType(R.mipmap.img_empty_no_address, "您还没有收货地址哦！");

    public static final EmptyType TYPE_WITH_DRAWAL_DETAIL = new EmptyType(R.mipmap.img_empty_no_group_sale, "您还没有提现");

    public static final EmptyType TYPE_ADDRESS_LIST = new EmptyType(R.mipmap.icon_no_coupon, "您暂无可以使用的优惠券");

    public static final EmptyType TYPE_ADDRESS_EDIT = new EmptyType(R.mipmap.img_empty_no_coupons, "您暂无可以使用的优惠券");

    public static final EmptyType TYPE_GOODS_DETAIL = new EmptyType(R.mipmap.img_empty_no_coupons, "您暂无可以使用的优惠券");

    public static final EmptyType TYPE_GOODS_COMMENTS = new EmptyType(R.mipmap.img_empty_no_rate, "暂时还没有评论");

    public static final EmptyType TYPE_LOGISTICS = new EmptyType(R.mipmap.img_empty_not_found, "对不起，无法查看物流信息");

    public static final EmptyType TYPE_ORDER = new EmptyType(R.mipmap.img_empty_no_order_zw, "您还没有相关订单");

    public static final EmptyType TYPE_COLLECTION_SHOP = new EmptyType(R.mipmap.img_empty_no_collection, "暂时没有收藏的店铺");

    public static final EmptyType TYPE_COLLECTION_GOOD = new EmptyType(R.mipmap.img_empty_no_collection, "暂时没有收藏的宝贝");

    public static final EmptyType TYPE_GROUP_SALE_ORDER = new EmptyType(R.mipmap.img_empty_no_group_sale, "您还没有分销订单");

    public static final EmptyType TYPE_COMMENT_NO_EVALUATE = new EmptyType(R.mipmap.icon_empty_no_comment, "暂无待评价的商品");

    public static final EmptyType TYPE_COMMENT_EVALUATED = new EmptyType(R.mipmap.icon_empty_no_comment, "暂无已评价商品");

    public static final EmptyType TYPE_USED_COUPONS = new EmptyType(R.mipmap.icon_no_coupon, "暂无已使用的券");

    public static final EmptyType TYPE_EXPARI_COUPONS = new EmptyType(R.mipmap.icon_no_coupon, "暂无已过期的券");

    public static final EmptyType TYPE_NO_NOTIFY = new EmptyType(R.mipmap.icon_empty_no_comment, "暂时没有新的通知");
    public static final EmptyType TYPE_NO_MESSAGE = new EmptyType(R.mipmap.icon_empty_no_comment, "暂时没有新的消息");
    public static final EmptyType TYPE_NO_SHOP = new EmptyType(R.mipmap.img_empty_no_shop, "当前定位暂无服务门店");

    public static final EmptyType TYPE_COLLECTION_GOODS = new EmptyType(R.mipmap.img_empty_no_collection, "对不起，没有找到相应的商品");
    public static final EmptyType TYPE_BUTION_DETAILS_DETAIL = new EmptyType(R.mipmap.img_empty_no_group_sale, "暂无发放明细");
    public static final EmptyType TYPE_INTEGRAL_DETAIL = new EmptyType(R.mipmap.img_empty_no_group_sale, "暂无积分明细");
    public static final EmptyType TYPE_REBATE_DETAIL = new EmptyType(R.mipmap.img_empty_no_group_sale, "暂无收支明细");
    public static final EmptyType TYPE_PRIZE_CENTER = new EmptyType(R.mipmap.img_empty_not_found, "你暂未获得奖品");
    public static final EmptyType TYPE_NO_STORE = new EmptyType(R.mipmap.icon_no_store, "附近商家还在努力开拓中…");
    public static final EmptyType TYPE_GROW_UP_DETAIL = new EmptyType(R.mipmap.img_empty_no_group_sale, "暂无成长值明细");
    public static final EmptyType TYPE_SHOP_NO_GOODS = new EmptyType(R.mipmap.img_empty_no_collection, "店铺还没上架商品哦～");
    public static final EmptyType TYPE_USAGE = new EmptyType(R.mipmap.img_empty_no_order, "暂无使用明细");
    public static final EmptyType TYPE_NO_COUPON = new EmptyType(R.mipmap.img_empty_no_order, "当前暂无购买记录");
    public static final EmptyType TYPE_MY_COUPONS = new EmptyType(R.mipmap.img_empty_my_coupon, "暂无优惠券", "优惠券一发，我们马上通知你");

    public static final EmptyType TYPE_HOME_NO_STORE = new EmptyType(R.mipmap.img_empty_not_found, "当前地址无法服务","换个地址看看");
    ImageView mEmptyImageIV;

    TextView mRegretTV;

    TextView mEmptyDescriptionTV;

    StateButton mEmptyAction;

    EmptyType mEmptyType;

    LinearLayout ll_global_empty;

    String bgColor;

    public YJGEmptyView(Context context) {
        this(context, YJGEmptyView.TYPE_DEFAULT);
    }

    public YJGEmptyView(Context context, EmptyType emptyType) {
        super(context);
        this.mEmptyType = emptyType;
        initViews();
    }

    public YJGEmptyView(Context context, EmptyType emptyType, String bgColor) {
        super(context);
        this.mEmptyType = emptyType;
        this.bgColor = bgColor;
        initViews();
    }

    private void initViews() {
        View.inflate(getContext(), R.layout.layout_global_empty, this);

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

    public YJGEmptyView setEmptyImage(@DrawableRes int resId) {
        mEmptyImageIV.setImageResource(resId);
        return this;
    }

    public YJGEmptyView setEmptyDescription(CharSequence text) {
        mEmptyDescriptionTV.setText(text);
        return this;
    }

    public YJGEmptyView setEmptyActionEnable(boolean enable) {
        mEmptyAction.setVisibility(enable ? View.VISIBLE : View.GONE);
        return this;
    }

    public YJGEmptyView setEmptyActionText(CharSequence text) {
        mEmptyAction.setText(text);
        return this;
    }

    public YJGEmptyView setEmptyActionListener(View.OnClickListener onClickListener) {
        mEmptyAction.setOnClickListener(onClickListener);
        mEmptyAction.setVisibility(View.VISIBLE);
        return this;
    }

    public YJGEmptyView setEmptyActionBg(int color) {
        mEmptyAction.setNormalBackgroundColor(color);
        return this;
    }
    public YJGEmptyView setEmptyActionStroke(int color) {
        mEmptyAction.setNormalStrokeColor(color);
        return this;
    }
    public YJGEmptyView setEmptyActionTextColor(int color) {
        mEmptyAction.setNormalTextColor(color);
        return this;
    }

    public YJGEmptyView setEmptyActionBgSe(int color) {
        mEmptyAction.setPressedBackgroundColor(color);
        return this;
    }
    public YJGEmptyView setEmptyActionStrokeSe(int color) {
        mEmptyAction.setPressedStrokeColor(color);
        return this;
    }
    public YJGEmptyView setEmptyActionTextColorSe(int color) {
        mEmptyAction.setPressedTextColor(color);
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
