package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.MultipleData;
import com.yijiago.ecstore.platform.goods.bean.ProductStatusBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.BadgeValueTextView;

import java.util.ArrayList;
import java.util.List;

public class ShopCartView2 extends ICartView {
    LinearLayout ly_home;
    LinearLayout ly_service;
    RelativeLayout ly_cart;
    BadgeValueTextView tv_cart_badge;
    LinearLayout ll_add_and_pay;
    TextView tv_pay1;
    TextView tv_pay;
    TextView tv_add;
    TextView tv_over;
    ImageView iv_home;

    OnPayViewClickListener listener;
    private List<GuiGeBean> result = new ArrayList<>();
    private boolean showNum = false;
    private int goodsNum;
    private int stockNum = 1;
    private boolean isJDStockNum;
    private boolean isXiaJia;
    private boolean addCartFlag;
    private boolean storeState = true;
    private boolean isSatrt = false;
    private ProductStatusBean.Data productStatus;
    private MultipleData multipleData;

    private double economizeMoney;

    private boolean isOutsideScope = false;


    public ShopCartView2(Context context) {
        super(context);
        init(context);
    }

    public ShopCartView2(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ShopCartView2(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.paybar, null);
        ly_home = view.findViewById(R.id.ly_home);
        ly_service = view.findViewById(R.id.ly_service);
        ly_cart = view.findViewById(R.id.ly_cart);
        tv_add = view.findViewById(R.id.tv_add);
        tv_pay = view.findViewById(R.id.tv_pay);

        tv_cart_badge = view.findViewById(R.id.tv_cart_badge);
        ll_add_and_pay = view.findViewById(R.id.ll_add_and_pay);
        tv_pay1 = view.findViewById(R.id.tv_pay1);
        tv_over = view.findViewById(R.id.tv_over);
        iv_home = view.findViewById(R.id.iv_home);
        ly_home.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                // TODO: 2021/7/3 返回首页
                if (listener != null) listener.returnHome();
            }
        });
        ly_service.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                // TODO: 2021/7/3 联系客服
                if (listener != null) listener.connectServer();
            }
        });
        ly_cart.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                // TODO: 2021/7/3 购物车列表
                if (listener != null) listener.showCart();
            }
        });
        tv_pay.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                // TODO: 2021/7/3 立即购买
                if (listener != null) {

                    listener.pay();
//                    if (result.isEmpty()) {
//                        listener.pay();
//                    } else {
//                        listener.choiceGuiGeOrPay(result);
//                    }
                }
            }
        });
        tv_pay1.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                // TODO: 2021/7/3 立即购买
                if (listener != null) {
                    if (addCartFlag) {
                        listener.pay();
                        return;
                    }
                    if (result.isEmpty()) {
                        listener.pay();
                    } else {
                        listener.choiceGuiGeOrPay(result);
                    }
                }
            }
        });
        tv_add.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                // TODO: 2021/7/3 加入购物车
                if (listener != null) {
                    if (result.isEmpty()) {
                        listener.addCart();
                    } else {
                        listener.choiceGuiGe(result);
                    }
                }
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
        goodsNum = cartTotalNum;
        updateNum();
    }

    @Override
    public void setProductStatus(ProductStatusBean.Data productStatus) {
        this.productStatus = productStatus;
        update();
    }

    @Override
    public void setMultipleData(MultipleData data) {
        this.multipleData = data;
        update();
    }

    @Override
    public void setEconomizeMoney(double money) {
        this.economizeMoney = money;
        update();
    }

    @Override
    public void setPackInfo(List<GuiGeBean> result) {
        this.result = result;
    }

    @Override
    public void setPeiSongData(ShopDetailBean.DataBean data) {

    }

    @Override
    public void setTotalPrice(double totalPrice, double beforeAmount, double packagingFee, String cannotCheckoutReason) {

    }

    @Override
    public void setPeiSongPromotion(String promotionName) {

    }

    String goodsType;

    @Override
    public void setType(String type, boolean isCouponGoods, int currType) {
        if (GoodsDetailFragment.LIANSHEN_TYPE.equals(type)) {
            type = getStringType(currType);
        }
        goodsType = type;
//        switch (type) {
//            case GoodsDetailFragment.SERVER_TYPE:
//                ll_add_and_pay.setVisibility(GONE);
//                tv_pay1.setVisibility(VISIBLE);
//                showNum = false;
//                break;
//            case GoodsDetailFragment.GLOBAL_TYPE:
//                showNum = true;
//                tv_add.setBackgroundResource(R.drawable.bg_f0cc8b_l_r100);
//                tv_pay.setBackgroundResource(R.drawable.bg_ff000000_r_r100);
//                tv_add.setTextColor(Color.parseColor("#FF000000"));
//                tv_pay.setTextColor(Color.parseColor("#FFEEC67F"));
//                iv_home.setImageResource(R.mipmap.global_type_icon);
//                break;
//            case GoodsDetailFragment.LIANSHEN_TYPE:
//                showNum = true;
//                break;
//            case GoodsDetailFragment.NORMAL_TYPE:
//                if(isCouponGoods){
//                    ll_add_and_pay.setVisibility(GONE);
//                    tv_pay1.setVisibility(VISIBLE);
//                    showNum = false;
//                }else {
//                    showNum = true;
//                }
//                tv_add.setBackgroundResource(R.drawable.bg_222222_l_r100);
//                tv_pay.setBackgroundResource(R.drawable.bg_ff2942_r_r100);
//                tv_add.setTextColor(Color.parseColor("#FFFFFFFF"));
//                tv_pay.setTextColor(Color.parseColor("#FFFFFFFF"));
//                iv_home.setImageResource(R.mipmap.normal_type_icon);
//                break;
//            case GoodsDetailFragment.TIME_TYPE:
//                showNum = true;
//                break;
//            default:
//                break;
//        }
        updateNum();
    }

    public String getStringType(int type) {
        switch (type) {
            case 1:
                return GoodsDetailFragment.NORMAL_TYPE;
            case 2:
                return GoodsDetailFragment.GLOBAL_TYPE;
            case 3:
                return GoodsDetailFragment.SERVER_TYPE;
        }
        return GoodsDetailFragment.LIANSHEN_TYPE;
    }

    private void updateNum() {
        tv_cart_badge.setText(String.valueOf(goodsNum));
        tv_cart_badge.setVisibility(goodsNum > 0 ? VISIBLE : GONE);
    }

    @Override
    public void setOutDistance(boolean outDistance) {

    }

    @Override
    public void setStatus(boolean isXiaJia) {
        this.isXiaJia = isXiaJia;
        update();
    }


    @Override
    public void setIsStart(boolean isStart) {
        this.isSatrt = isStart;

//        updateTuanIsStart();
    }

    private void update() {
//        if (productStatus != null && "0".equals(productStatus.getProductStatus())) {
//            tv_over.setText(productStatus.getTimeStr()+"开抢");
//            tv_over.setVisibility(VISIBLE);
//            ll_add_and_pay.setVisibility(GONE);
//            tv_pay1.setVisibility(GONE);
//            tv_over.setBackgroundResource(R.drawable.bg_ff4050_r100);
//        } else if(productStatus != null && "2".equals(productStatus.getProductStatus())){
//            tv_over.setText("抢购结束");
//            //tv_over.setTextColor(Color.parseColor("#99222222"));
//            tv_over.setVisibility(VISIBLE);
//            ll_add_and_pay.setVisibility(GONE);
//            tv_pay1.setVisibility(GONE);
//        } else
        if (stockNum <= 0) {
            tv_add.setText("商品补货中");
            tv_add.setBackgroundResource(R.drawable.shape_bg_c9cdcf_co_90);
            tv_add.setEnabled(false);
        } else if (isOutsideScope) {
            tv_add.setText("地址超出商品可配送范围");
            tv_add.setBackgroundResource(R.drawable.shape_bg_c9cdcf_co_90);
            tv_add.setEnabled(false);
        } else if (isXiaJia) {
            tv_add.setText("商品已下架");
            tv_add.setBackgroundResource(R.drawable.shape_bg_c9cdcf_co_90);
            tv_add.setEnabled(false);
        } else {
            tv_add.setText("加入购物车");
            tv_add.setBackgroundResource(R.drawable.shape_bg_c9cdcf_co_90);
        }

//            if (addCartFlag) {
//            tv_over.setVisibility(GONE);
//            ll_add_and_pay.setVisibility(GONE);
//            tv_pay1.setVisibility(VISIBLE);
//        }

//        else {
//            tv_over.setVisibility(GONE);
//            ll_add_and_pay.setVisibility(VISIBLE);
//
//            if (multipleData != null && multipleData.getMinPurchaseQty() > 1 && multipleData.getMinPurchaserTurn() == 1) {
//                tv_pay1.setText(multipleData.getMinPurchaseQty() + "份起购");
//                tv_pay.setText(multipleData.getMinPurchaseQty() + "份起购");
//                if (economizeMoney > 0) {
//                    tv_pay1.setText(multipleData.getMinPurchaseQty() + "份起购" + "\n" + "返￥" + economizeMoney + "/份");
//                    tv_pay.setText(multipleData.getMinPurchaseQty() + "份起购" + "\n" + "返￥" + economizeMoney + "/份");
//                    tv_pay1.setTextSize(12);
//                    tv_pay.setTextSize(12);
//                }
//            } else {
//                if (economizeMoney > 0) {
//                    tv_pay1.setText("下单返" + "\n" + "￥" + economizeMoney);
//                    tv_pay.setText("下单返" + "\n" + "￥" + economizeMoney);
//                    tv_pay1.setTextSize(13);
//                    tv_pay.setTextSize(13);
//                }
//            }
//        }
    }

    private void updateTuanIsStart() {

        if (!isSatrt) {
//            tv_pay.setEnabled(false);
            tv_pay.setBackgroundResource(R.drawable.bg_bababa_r_r100);

//            tv_pay1.setEnabled(false);
            tv_pay1.setBackgroundResource(R.drawable.bg_bababa_r100);
        } else {

//            tv_pay.setEnabled(true);
            if (GoodsDetailFragment.GLOBAL_TYPE.equals(goodsType)) {
                tv_pay.setBackgroundResource(R.drawable.bg_ff000000_r_r100);
            } else if (GoodsDetailFragment.NORMAL_TYPE.equals(goodsType)) {
                tv_pay.setBackgroundResource(R.drawable.bg_ff2942_r_r100);
            } else {
                tv_pay.setBackgroundResource(R.drawable.bg_ff4050_r_r100);
            }


//            tv_pay1.setEnabled(true);
            if (GoodsDetailFragment.SERVER_TYPE.equals(goodsType)) {
                tv_pay1.setBackgroundResource(R.drawable.bg_ff6929_r100);
            } else {
                tv_pay1.setBackgroundResource(R.drawable.bg_ff4050_r100);
            }

        }
    }


    @Override
    public void setDiscount(double discount) {

    }

    @Override
    public void setCartPeiSong(double peiSong) {

    }

    @Override
    public void setStockNum(int stockNum) {
        this.stockNum = stockNum;
        update();
    }

    @Override
    public void setAddCartFlag(boolean addCartFlag) {
        this.addCartFlag = addCartFlag;
        update();
    }

    @Override
    public void setStockNumJD(boolean isJDStockNum) {
        this.isJDStockNum = isJDStockNum;
        update();
    }

    @Override
    public void setGroupType(int groupType) {

    }


    @Override
    public void setStoreState(boolean storeState) {
        this.storeState = storeState;
        update();

    }

}
