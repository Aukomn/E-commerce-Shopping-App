package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.MultipleData;
import com.yijiago.ecstore.platform.goods.bean.ProductStatusBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.utils.BigDecimalUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.BadgeValueTextView;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/24 22:28
 * @description : 底部购物车控件
 */
public class ShopCartView extends ICartView {

    RelativeLayout rlShopCartHolder;

    BadgeValueTextView tvRedNum;        // 数量红点
    TextView price;                     // 总金额
    TextView price_before;              // 总金额(优惠前)
    TextView fee;                       // 另需配送费￥5
    TextView tip;                       // 已优惠￥17，另需配送费￥5
    TextView confirm;                   // 右侧按钮 (起送、结算)
    ImageView shopcard;                 // 左侧购物车按钮

    TextView tv_out_distance;           // 本店不在配送范围内
    TextView tvShopState;               // 设置店铺营业状态对应购物车的显示状态，0停用，1营业中，2休息  3超出配送范围
    TextView tv_discount;

    OnPayViewClickListener listener;

    List<GuiGeBean> result = new ArrayList<>();

    private String promotionName;       // 配送费
    private double minPrice;            // 起送价格
    private double totalPrice;          // 当前价格
    private double beforeAmount;          // 当前价格（促销前）
    private double packagingFee;        //包装费
    private boolean outDistance;        // 是否在配送范围 ( 本店不在配送范围内 )
    private int size;                   // 购物数量
    private int stockNum = 10;//库存
    private ShopDetailBean.DataBean data;
    private boolean storeState = true;
    private boolean isXiaJia;
    private boolean isStart;
    private String cannotCheckoutReason;
    public ShopCartView(Context context) {
        super(context);
        init(context);
    }

    public ShopCartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ShopCartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.shop_cart_bottom_view, null);
        tvRedNum = view.findViewById(R.id.count);
        fee = view.findViewById(R.id.fee);
        tv_out_distance = view.findViewById(R.id.tv_out_distance);
        shopcard = view.findViewById(R.id.shopcard);
        price = view.findViewById(R.id.price);
        price_before = view.findViewById(R.id.price_before);
        tv_discount = view.findViewById(R.id.tv_discount);
        confirm = view.findViewById(R.id.confirm);
        tip = view.findViewById(R.id.tip);
        rlShopCartHolder = view.findViewById(R.id.rl_cart_holder);
        tvShopState = view.findViewById(R.id.tv_shop_state);
        confirm.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                // TODO: 2021/7/3  支付
                Log.e("szfdzf", "totalPrice:" + totalPrice + "  minPrice:" + minPrice);
                if (listener != null && beforeAmount + packagingFee >= minPrice) {
                    listener.pay();
                }
            }
        });
        shopcard.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                // TODO: 2021/7/3  显示购物车
                if (listener != null) listener.showCart();
            }
        });
        addView(view);
    }

    @Override
    public void setListener(OnPayViewClickListener listener) {
        this.listener = listener;
    }

    @Override
    public void setCardNum(int cartTotalNum, int size) {
        this.size = size;
        tvRedNum.setText(String.valueOf(size));
        tvRedNum.setVisibility(size == 0 ? GONE : VISIBLE);
        shopcard.setImageResource(size == 0 ? R.mipmap.ic_markets_cart_empty_new : R.mipmap.ic_markets_cart_real_new);
        updatePayBtn(totalPrice);
    }

    @Override
    public void setProductStatus(ProductStatusBean.Data productStatus) {
    }

    @Override
    public void setMultipleData(MultipleData data) {
    }

    @Override
    public void setAddCartFlag(boolean addCartFlag) {
    }

    @Override
    public void setEconomizeMoney(double money) {
    }

    /**
     * 设置购物车数据，例如打开店铺页后拿到店铺的购物车数据，需要显示商品数量 价格总量
     *
     * @param result
     */
    public void setCartData(CartListBean result) {
        setCardNum(0, result.getMerchantList().size());
        //setTotalPrice(result.getSummary().getAmountAll());
    }

    public int getCardNum() {
        String num = tvRedNum.getText().toString();
        if (TextUtils.isEmpty(num)) {
            return 0;
        } else {
            return Integer.parseInt(num);
        }
    }

    @Override
    public void setPackInfo(List<GuiGeBean> result) {
        this.result = result;
    }

    /**
     * 设置店铺营业状态对应购物车的显示状态，0停用，1营业中，2休息  3超出配送范围
     */
    public void setShopDoBussinessState(String state) {
        switch (state) {
            case "0":
                rlShopCartHolder.setVisibility(GONE);
                tvShopState.setVisibility(VISIBLE);
                tvShopState.setText("本店未营业");
                break;
            case "1":
                break;
            case "2":
                rlShopCartHolder.setVisibility(GONE);
                tvShopState.setVisibility(VISIBLE);
                tvShopState.setText("本店休息中");
                break;
            case "3":
                rlShopCartHolder.setVisibility(GONE);
                tvShopState.setVisibility(VISIBLE);
                tvShopState.setText("本店不在配送范围内");
                break;
        }
    }

    @Override
    public void setPeiSongData(ShopDetailBean.DataBean data) {
//        if (outDistance || stockNum <= 0) return;
        this.data = data;
        update();
//        if (data.getBusinessState() == 2) {
//            tv_out_distance.setText("本店休息中");
//            tv_out_distance.setVisibility(VISIBLE);
//            rlShopCartHolder.setVisibility(GONE);
//        } else {
//            tv_out_distance.setVisibility(GONE);
//            rlShopCartHolder.setVisibility(VISIBLE);
//            minPrice = data.getMinPrice();
////        confirm.setText(minPrice +"起送");
//            if (TextUtils.isEmpty(promotionName)) {
//                if (data.getDistributionPrice() > 0) {
//                    fee.setText("配送费¥" + data.getDistributionPrice());
//                } else {
//                    fee.setText("免配送费");
//                }
//            }else {
//                fee.setText(promotionName);
//            }
//            setTotalPrice(0);
//            updatePayBtn(totalPrice);
//            tv_discount.setText("已优惠¥0.0");
//            tv_discount.setVisibility(GONE);
//        }
    }

    @Override
    public void setTotalPrice(double totalPrice,double beforeAmount,double packagingFee,String cannotCheckoutReason) {
        Log.e("szfdzf<<<<<<", "setTotalPrice--------:" + totalPrice);
        this.totalPrice = totalPrice;
        this.beforeAmount = beforeAmount;
        this.packagingFee = packagingFee;
        this.cannotCheckoutReason = cannotCheckoutReason;
        updatePayBtn(totalPrice);
        price.setVisibility(totalPrice > 0 ? VISIBLE : GONE);
        price.setText(getPrice("¥" + totalPrice));
        if(totalPrice > 0){
            fee.setTextSize(10);
            fee.setTextColor(Color.parseColor("#99222222"));
        } else {
            fee.setTextSize(14);
            fee.setTextColor(Color.parseColor("#222222"));
        }
        if(beforeAmount > totalPrice){
            price_before.setVisibility(VISIBLE);
            price_before.setPaintFlags(price_before.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            price_before.setText("¥" + beforeAmount);
        }else {
            price_before.setVisibility(GONE);
        }
    }

    private void updatePayBtn(double totalPrice) {
        Log.e("szfdzf", "totalPrice:" + totalPrice + "  minPrice:" + minPrice);
        if (beforeAmount + packagingFee >= minPrice && size > 0) {
//            confirm.setBackgroundResource(R.drawable.bg_ff4050_r100);
            confirm.setEnabled(true);
            confirm.setText("去结算");
            if(!StringUtil.isEmpty(cannotCheckoutReason)){
                if("单品不送".equals(cannotCheckoutReason)){
                    confirm.setText("单点不配送");
                } else if("未选必选品".equals(cannotCheckoutReason)){
                    confirm.setText("未点必选品");
                }
            }
        } else {
            confirm.setEnabled(false);
            confirm.setBackgroundResource(R.drawable.shape_markets_settlement_new_bg);
            BigDecimal dis = BigDecimalUtils.sub(String.valueOf(minPrice),String.valueOf(beforeAmount+packagingFee));
            Log.e("szfdzf<<<","dis:"+dis);
            if (beforeAmount > 0) {
                confirm.setText("还差¥" + StringUtil.getPrice2(dis.doubleValue()));

            }else {
                confirm.setText("¥" + StringUtil.getPrice2(minPrice) + "起送");
            }
        }
    }

    @Override
    public void setPeiSongPromotion(String promotionName) {
        this.promotionName = promotionName;
        if (!TextUtils.isEmpty(promotionName)) {
            fee.setText(promotionName);
        }
    }

    @Override
    public void setIsStart(boolean isStart) {

        this.isStart=isStart;
        updateTuanIsStart();

    }

    @Override
    public void setType(String globalType, boolean isCouponGoods, int currType) {
    }

    /**
     * 是否在配送范围 ( 本店不在配送范围内 )
     */
    @Override
    public void setOutDistance(boolean outDistance) {
        this.outDistance = outDistance;
        update();
//        if (outDistance) {
//            tv_out_distance.setText("本店不在配送范围内");
//            tv_out_distance.setVisibility(VISIBLE);
//            rlShopCartHolder.setVisibility(GONE);
//        } else {
//            tv_out_distance.setVisibility(GONE);
//            rlShopCartHolder.setVisibility(VISIBLE);
//        }
    }

    public boolean isOutDistance() {
        return outDistance;
    }

    @Override
    public void setStatus(boolean isXiaJia) {
        this.isXiaJia = isXiaJia;
        update();
    }

    //是否赋值了优惠金额
    private boolean hasDiscount;
    @Override
    public void setDiscount(double discount) {
        hasDiscount = true;
        tv_discount.setText("优惠¥"+discount);
        tv_discount.setVisibility(discount > 0 ? VISIBLE : GONE);
    }

    //是否赋值了购物车的运费值
    private boolean hasCartFee;
    @Override
    public void setCartPeiSong(double peiSong) {
        hasCartFee = true;
        if (TextUtils.isEmpty(promotionName)) {
            if (peiSong > 0) {
                fee.setText("配送费¥" + peiSong);
            } else {
                fee.setText("免配送费");
            }
        }else {
            //fee.setText(promotionName);
            if(promotionName.contains("元")){
                String tempDescription  = promotionName.substring(0,promotionName.indexOf("元"));
                String regEx="[^0-9]";
                Pattern p = Pattern.compile(regEx);
                Matcher m = p.matcher(tempDescription);
                String TempMianYou =  m.replaceAll("").trim();
                double mianYou  = Double.parseDouble(TempMianYou);
                //免邮金额大于购物车时，显示免邮金额
                if(mianYou > totalPrice){
                    fee.setText(promotionName);
                }else {
                    if (peiSong > 0) {
                        fee.setText("配送费¥" + peiSong);
                    } else {
                        fee.setText("免配送费");
                    }
                }
            }else {
                if (peiSong > 0) {
                    fee.setText("配送费¥" + peiSong);
                } else {
                    fee.setText("免配送费");
                }
            }
        }
    }

    @Override
    public void setStockNum(int stockNum) {
//        if (outDistance)return;
        this.stockNum = stockNum;
        update();
//        if (stockNum <=0) {
//            tv_out_distance.setText("已售完");
//            tv_out_distance.setVisibility(VISIBLE);
//            rlShopCartHolder.setVisibility(GONE);
//        } else {
//            tv_out_distance.setVisibility(GONE);
//            rlShopCartHolder.setVisibility(VISIBLE);
//        }
    }

    @Override
    public void setStockNumJD(boolean isJDStockNum) {

    }

    public void update(){
        if (outDistance) {
            tv_out_distance.setText("本店不在配送范围内");
            tv_out_distance.setVisibility(VISIBLE);
            rlShopCartHolder.setVisibility(GONE);
        } else if (stockNum <=0) {
            tv_out_distance.setText("已售完");
            tv_out_distance.setVisibility(VISIBLE);
            rlShopCartHolder.setVisibility(GONE);
        } else if (!storeState){

            tv_out_distance.setText("本店休息中");
            tv_out_distance.setVisibility(VISIBLE);
            rlShopCartHolder.setVisibility(GONE);
        }/*else if (isXiaJia){
            tv_out_distance.setText("已下架");
            tv_out_distance.setVisibility(VISIBLE);
            rlShopCartHolder.setVisibility(GONE);
        }*/else {
//            if (data.getBusinessState() == 2) {
//                tv_out_distance.setText("本店休息中");
//                tv_out_distance.setVisibility(VISIBLE);
//                rlShopCartHolder.setVisibility(GONE);
//            } else {
            if (data != null){
                tv_out_distance.setVisibility(GONE);
                rlShopCartHolder.setVisibility(VISIBLE);
                minPrice = data.getMinPrice();
//        confirm.setText(minPrice +"起送");
                if (TextUtils.isEmpty(promotionName)) {
                    if (data.getDistributionPrice() > 0) {
                        fee.setText("配送费¥" + data.getDistributionPrice());
                    } else {
                        fee.setText("免配送费");
                    }
                }else {
                    if(!hasCartFee){
                        fee.setText(promotionName);
                    }
                }
//                setTotalPrice(0);
                updatePayBtn(totalPrice);
                if(!hasDiscount){
                    tv_discount.setText("优惠¥0.0");
                    tv_discount.setVisibility(GONE);
                }
            }
        }

    }

    private void updateTuanIsStart(){

//        if (!isSatrt){
//            tv_pay.setFocusable(false);
//            tv_pay.setBackgroundResource(R.drawable.bg_bababa_r100);
//        }else {
//
//            tv_pay.setFocusable(true);
//            tv_pay.setBackgroundResource(R.drawable.bg_ff4050_r100);
//
//        }



    }


    @Override
    public void setGroupType(int groupType) {

    }

    @Override
    public void setStoreState(boolean storeState) {
        this.storeState = storeState;
        update();
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if(price.contains(".")){
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(20)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(20)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }

}
