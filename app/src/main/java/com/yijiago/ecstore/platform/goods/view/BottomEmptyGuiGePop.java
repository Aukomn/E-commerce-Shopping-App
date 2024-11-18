package com.yijiago.ecstore.platform.goods.view;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Paint;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.adapter.CenterGuiGeAdapter;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGePriceBean;
import com.yijiago.ecstore.platform.goods.bean.MultipleData;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.business.BuyWidget2;
import com.yijiago.ecstore.widget.business.BuyWidget3;
import com.yijiago.ecstore.widget.recyclerView.itementity.SectionEntityImpl;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import razerdp.basepopup.BasePopupWindow;

public class BottomEmptyGuiGePop extends BasePopupWindow implements CenterGuiGeAdapter.SelectChange, View.OnClickListener {
    private boolean canBuy;
    private int currNum;
    private CartListBean.ProductList cartList;
    private int selectNum;//可选择的纬度
    private int selectedNum;//已选择的纬度
    private int totalNum;//目前已经更新的商品数
    private String goodId;
    private boolean isForPay;

    public BottomEmptyGuiGePop(Context context) {
        super(context);
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
    }

    public BottomEmptyGuiGePop(Context context, int width, int height) {
        super(context, width, height);
    }

    public BottomEmptyGuiGePop(Fragment fragment) {
        super(fragment);
    }

    public BottomEmptyGuiGePop(Fragment fragment, int width, int height) {
        super(fragment, width, height);
    }

    public BottomEmptyGuiGePop(Dialog dialog) {
        super(dialog);
    }

    public BottomEmptyGuiGePop(Dialog dialog, int width, int height) {
        super(dialog, width, height);
    }

    private RecyclerView recyclerView;
    private CenterGuiGeAdapter adapter;
    private RelativeLayout rl_root;
    private TextView tv_title;
    private TextView tv_select;
    private TextView tv_confirm;
    private TextView tv_total_price;
    private ImageView iv_close;
    private BuyWidget3 ly_buy_widget;
    private LinearLayout ll_add;
    private ImageView iv_image;
    private TextView tv_price;
    private TextView tv_origin_price;
    private TextView tv_store_num;
    private IAddOrSubGoods listener;
    Map<String, String> guiGeMap;
    Map<String,Double> priceForMpId;
    private String mpId;

    public BottomEmptyGuiGePop setListener(IAddOrSubGoods listener) {
        this.listener = listener;
        return this;
    }

    @Override
    public View onCreateContentView() {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.bottom_empty_guige_pop, null);
        rl_root = view.findViewById(R.id.rl_root);
        iv_image = view.findViewById(R.id.iv_image);
        tv_price = view.findViewById(R.id.tv_price);
        tv_origin_price = view.findViewById(R.id.tv_origin_price);
        tv_origin_price.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
        tv_store_num = view.findViewById(R.id.tv_store_num);
        tv_title = view.findViewById(R.id.tv_title);
        tv_select = view.findViewById(R.id.tv_select);
        tv_total_price = view.findViewById(R.id.tv_total_price);
        ly_buy_widget = view.findViewById(R.id.ly_buy_widget);
        ll_add = view.findViewById(R.id.ll_add);
        iv_close = view.findViewById(R.id.iv_close);
        tv_confirm = view.findViewById(R.id.tv_confirm);

        ll_add.setOnClickListener(this);
        iv_close.setOnClickListener(this);
        rl_root.setOnClickListener(this);
        tv_confirm.setOnClickListener(this);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new FlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP));
        adapter = new CenterGuiGeAdapter(null);
        adapter.setSelectChange(this);
        recyclerView.setAdapter(adapter);
        recyclerView.setVisibility(View.GONE);
        return view;
    }

    public void setData(String goodId,String goodsName, List<GuiGeBean> data, CartListBean.ProductList cartList, Map<String, String> guiGeMap, Map<String, Double> priceForMpId, double price, double originalPrice, String pictureUrl, int num, int stockNum) {
        ly_buy_widget.setOnChangeValueListener(null);// 重置监听状态，重复提交，必须在所有状态修改之前操作
        ly_buy_widget.setBuyMin(1);
        this.cartList = cartList;
        this.guiGeMap = guiGeMap;
        this.goodId = goodId;
        this.priceForMpId = priceForMpId;
        Glide.with(getContext()).load(pictureUrl).fitCenter().into(iv_image);
        tv_store_num.setText("库存:"+stockNum+"件");
        tv_origin_price.setText("¥"+ StringUtil.getPrice(originalPrice));
        tv_origin_price.setVisibility(originalPrice > price ? View.VISIBLE : View.GONE);
        String s = "¥" + StringUtil.getPrice(price);
        SpannableString spanColor = new SpannableString(s);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(19)),   1, s.contains(".") ? s.indexOf("."): s.length(), 0);
        tv_price.setText(spanColor);
        //设置库存最大值
        //buyWidget.setInventory(item.getLimitCount() > 0 ? item.getLimitCount() : item.getStore());
        //buyWidget.setBuyMax(item.getStore());
        currNum = num;
        ly_buy_widget.setCurrentNumber(1);
        tv_title.setText(goodsName);
//        ll_add.setVisibility(View.VISIBLE);
//        ly_buy_widget.setVisibility(View.GONE);

        ly_buy_widget.setOnChangeValueListener(getOnChangeValueListener());
        ly_buy_widget.setOnWarnListener(new BuyWidget3.OnSimpleWareListener() {
            @Override
            public void onWarningForInventory(int inventory) {
                super.onWarningForInventory(inventory);
//                ToastUtil.alertCenter(fragment.getContext(), "您当前所购买的商品，已超出活动档期内可购买数量");
            }

            @Override
            public void onWarningForBuyMax(int max) {
                super.onWarningForBuyMax(max);
//                ToastUtil.alertCenter(fragment.getContext(), "已超过最大库存数量");
            }

            @Override
            public void onWarningForBuyMin(int min) {
                super.onWarningForBuyMin(min);
//                removeClassesItemIfNeed( cartList);
            }
        });
        Log.e("szfdzf","guige11:"+data.toString());
    }


    @NotNull
    private BuyWidget3.OnChangeValueListener getOnChangeValueListener() {
        return (value, position) -> {
            /*if (getProductList() != null) {
                if (currNum == 0) {
                    if (listener != null) listener.popAddCart(adapter.getSelectBean());
                } else {
//                updateGoodNum(item, buyWidget.getNumber());
                    if (ly_buy_widget.getNumber() == 0) {
                        if (listener != null)
                            if (listener != null)
                                listener.popRemoveCart(adapter.getSelectBean(), getProductList().getItemId());
                    } else {
                        if (listener != null)
                            listener.updateCartNum(adapter.getSelectBean(), getProductList(), ly_buy_widget.getNumber());
                    }
                }
            }*/
            totalNum = ly_buy_widget.getNumber();


        };
    }



    // 确定删除商品弹窗
    public void removeClassesItemIfNeed(CartListBean.ProductList goodsVO) {
        new PromptNewPopup(getContext())
                .setImg()
                .setContent("确定要删除此商品？")
                .setLeftText("取消")
                .setRightText("确定")
                .withRightClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String itemIds = goodsVO.getItemId();
                        if (listener != null)
                            listener.popRemoveCart(adapter.getSelectBean(), itemIds);
//                        deleteGoodsItem(itemIds);
                    }
                })
                .showPopupWindow();

    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.rl_root:
            case R.id.iv_close:
                dismiss();
                break;
            case R.id.tv_confirm:
                if (ly_buy_widget.getNumber() == 0){
                    if (currNum >=0 ) {
                        if (listener != null)
                            listener.popRemoveCart(adapter.getSelectBean(), cartList.getItemId());
                    }
                }else {
                    if (currNum == 0){
                        if (isForPay){
                            listener.forPay(ly_buy_widget.getNumber());
                        }else {
                            if (listener != null)
                                listener.popAddCart(adapter.getSelectBean(), ly_buy_widget.getNumber());
                        }
                    }else {
                        if (listener != null) {
                            if (isForPay){
                                listener.forPay(ly_buy_widget.getNumber());
                            }else {
                                listener.updateCartNum(adapter.getSelectBean(), cartList, currNum + ly_buy_widget.getNumber());
                            }
                        }
                    }

                }// if (listener != null)

                dismiss();
                break;
            case R.id.ll_add:
                break;
        }
    }

    private void setTotalPrice(double totalPrice, int totalNum) {
        tv_total_price.setText("¥"+totalPrice);
        ly_buy_widget.setOnChangeValueListener(null);
        Log.e("szfdzf","totalNum:"+totalNum);
        currNum = totalNum;
        this.totalNum = totalNum;
        ly_buy_widget.setCurrentNumber(totalNum);
        ly_buy_widget.setOnChangeValueListener(getOnChangeValueListener());
        if (totalNum == 0){
//            ly_buy_widget.setVisibility(View.GONE);
//            ll_add.setVisibility(View.VISIBLE);
            ly_buy_widget.setCurrentNumber(1);
        }else {
            ly_buy_widget.setVisibility(View.VISIBLE);
//            ll_add.setVisibility(View.GONE);
        }
    }


    public void setStoreNum(int stockNum) {
        tv_store_num.setText("库存:"+stockNum+"件");
    }

    public void setMultipleData(MultipleData data) {
        int crrNum = 0;
        if(cartList != null && cartList.getNum() > 0){
            crrNum = cartList.getNum();
        }
        if(data != null && data.getMinPurchaseQty() > 1 && data.getMinPurchaserTurn() == 1){
            ly_buy_widget.setMinPurchaseQty(data.getMinPurchaseQty());
            ly_buy_widget.setBuyMin(data.getMinPurchaseQty());
            ly_buy_widget.setCurrentNumber(data.getMinPurchaseQty());
            if(!isForPay && crrNum > 0 && crrNum < data.getMinPurchaseQty()){
                ly_buy_widget.setBuyMin(data.getMinPurchaseQty() - crrNum);
                ly_buy_widget.setCurrentNumber(data.getMinPurchaseQty() - crrNum);
            }
            if(data.getMultiple() == 1){
                if(!isForPay && crrNum > data.getMinPurchaseQty()){
                    ly_buy_widget.setBuyMin(data.getMinPurchaseQty() - crrNum % data.getMinPurchaseQty());
                    ly_buy_widget.setCurrentNumber(data.getMinPurchaseQty() - crrNum % data.getMinPurchaseQty());
                }
                ly_buy_widget.setStep(data.getMinPurchaseQty());
            }
        }
    }

    public void setGuiGeInfo(Map<String, GuiGePriceBean> mpIdMap) {

    }

    @Override
    public void selectChange(List<GuiGeBean> selectBean, boolean canBuy) {

    }

    public void isForPay(boolean isForPay) {
        this.isForPay = isForPay;
    }

    public interface IAddOrSubGoods {
        void popAddCart(List<GuiGeBean> selectBean,int num);

        void popRemoveCart(List<GuiGeBean> selectBean, String itemIds);

        void updateCartNum(List<GuiGeBean> selectBean, CartListBean.ProductList cartList, int num);

        void guigeChange(String key);

        void forPay(int num);
    }
}
