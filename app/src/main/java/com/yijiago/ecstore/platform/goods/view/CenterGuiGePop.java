package com.yijiago.ecstore.platform.goods.view;

import android.app.Dialog;
import android.content.Context;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.adapter.CenterGuiGeAdapter;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGePriceBean;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.utils.ContextUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.business.BuyWidget;
import com.yijiago.ecstore.widget.recyclerView.itementity.SectionEntityImpl;
import android.text.SpannableString;
import android.text.Spanned;
import org.jetbrains.annotations.NotNull;
import com.yijiago.ecstore.utils.BigDecimalUtils;
import com.yijiago.ecstore.widget.view.MaxHeightRecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import razerdp.basepopup.BasePopupWindow;

public class CenterGuiGePop extends BasePopupWindow implements CenterGuiGeAdapter.SelectChange, View.OnClickListener {
    private boolean canBuy;
    private int currNum;
    private List<CartListBean.ProductList> cartList = new ArrayList<>();
    private int selectNum;//可选择的纬度
    private int selectedNum;//已选择的纬度
    private double price;
    private Map<String, GuiGePriceBean> mpIdMap = new HashMap<>();

    public CenterGuiGePop(Context context) {
        super(context);
    }

    public CenterGuiGePop(Context context, int width, int height) {
        super(context, width, height);
    }

    public CenterGuiGePop(Fragment fragment) {
        super(fragment);
    }

    public CenterGuiGePop(Fragment fragment, int width, int height) {
        super(fragment, width, height);
    }

    public CenterGuiGePop(Dialog dialog) {
        super(dialog);
    }

    public CenterGuiGePop(Dialog dialog, int width, int height) {
        super(dialog, width, height);
    }

    private MaxHeightRecyclerView recyclerView;
    private CenterGuiGeAdapter adapter;
    private TextView tv_title;
    private TextView tv_select;
    private TextView tv_total_price;
    private TextView tv_total;
    private BuyWidget ly_buy_widget;
    private ImageView iv_close;
    private LinearLayout ll_add;
    private IAddOrSubGoods listener;
    Map<String, String> guiGeMap;
    Map<String,Double> priceForMpId;
    private String mpId;
    private boolean isOnlyAttributeProduct;
    private double attributeProductPrice;
    private String onlyAttributeMpId;
    private int stockNum;

    public CenterGuiGePop setListener(IAddOrSubGoods listener) {
        this.listener = listener;
        return this;
    }

    public void setOnlyAttributeProduct(boolean isOnlyAttributeProduct) {
        this.isOnlyAttributeProduct = isOnlyAttributeProduct;
    }
    public void setAttributeProductPrice(double attributeProductPrice) {
        this.attributeProductPrice = attributeProductPrice;
    }
    public void setOnlyAttributeMpId(String onlyAttributeMpId) {
        this.onlyAttributeMpId = onlyAttributeMpId;
        mpId = onlyAttributeMpId;
    }
    public void setStockNum(int stockNum) {
        this.stockNum = stockNum;
    }

    @Override
    public View onCreateContentView() {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.center_guige_pop, null);

        tv_title = view.findViewById(R.id.tv_title);
        tv_select = view.findViewById(R.id.tv_select);
        tv_total_price = view.findViewById(R.id.tv_total_price);
        tv_total = view.findViewById(R.id.tv_total);
        ly_buy_widget = view.findViewById(R.id.ly_buy_widget);
        iv_close = view.findViewById(R.id.iv_close);
        ll_add = view.findViewById(R.id.ll_add);

        iv_close.setOnClickListener(this);
        ll_add.setOnClickListener(this);

        recyclerView = view.findViewById(R.id.recyclerView);



        recyclerView.setLayoutManager(new FlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP));
        adapter = new CenterGuiGeAdapter(null);
        adapter.setSelectChange(this);
        recyclerView.setAdapter(adapter);




        BigDecimalUtils.format(tv_total_price,  "0", 12);
        return view;
    }

    public void setData(String goodsName, List<GuiGeBean> data, List<CartListBean.ProductList> cartList, Map<String, String> guiGeMap, Map<String, Double> priceForMpId, double price) {
        ly_buy_widget.setOnChangeValueListener(null);// 重置监听状态，重复提交，必须在所有状态修改之前操作
        ly_buy_widget.setBuyMin(0);
        this.cartList = cartList;
        this.guiGeMap = guiGeMap;
        this.price = price;
        this.priceForMpId = priceForMpId;
        //设置库存最大值
        //buyWidget.setInventory(item.getLimitCount() > 0 ? item.getLimitCount() : item.getStore());
        //buyWidget.setBuyMax(item.getStore());
        currNum = 0;
        ly_buy_widget.setCurrentNumber(currNum);
        tv_title.setText(goodsName);
        ll_add.setVisibility(View.VISIBLE);
        ly_buy_widget.setVisibility(View.GONE);


        ly_buy_widget.setOnChangeValueListener(getOnChangeValueListener());
        ly_buy_widget.setOnWarnListener(new BuyWidget.OnSimpleWareListener() {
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

        if (adapter != null) {
            List<SectionEntityImpl<GuiGeBean>> list = new ArrayList<>();
            for (int i = 0; i < data.size(); i++) {
                GuiGeBean guiGeBean = data.get(i);
                if (guiGeBean == null || TextUtils.isEmpty(guiGeBean.attName)) continue;
                if (list.isEmpty()) {
                    guiGeBean.isHead = true;
                    guiGeBean.isSelect = false;
                    selectNum ++;
                    list.add(new SectionEntityImpl<GuiGeBean>(true, guiGeBean.attName, guiGeBean));
                    GuiGeBean cBean = new GuiGeBean(guiGeBean);
                    cBean.isHead = false;
                    cBean.isSelect = false;
                    list.add(new SectionEntityImpl<GuiGeBean>(cBean));
                } else {
                    SectionEntityImpl<GuiGeBean> sectionEntity = list.get(list.size() - 1);
                    GuiGeBean bean = sectionEntity.t;
                    if (bean.attName.equals(guiGeBean.attName)) {
                        guiGeBean.isHead = false;
                        guiGeBean.isSelect = false;
                        list.add(new SectionEntityImpl<GuiGeBean>(guiGeBean));
                    } else {
                        guiGeBean.isHead = true;
                        guiGeBean.isSelect = false;
                        selectNum ++;
                        list.add(new SectionEntityImpl<GuiGeBean>(true, guiGeBean.attName, guiGeBean));
                        GuiGeBean cBean = new GuiGeBean(guiGeBean);
                        cBean.isHead = false;
                        cBean.isSelect = false;
                        list.add(new SectionEntityImpl<GuiGeBean>(cBean));
                    }
                }
            }
            adapter.setNewData(list);
        }
        BigDecimalUtils.format(tv_total_price, price + "", 12);
        if(isOnlyAttributeProduct){
            BigDecimalUtils.format(tv_total_price, attributeProductPrice + "", 12);
        }
    }

    public void setData(String goodsName, List<GuiGeBean> data, List<CartListBean.ProductList> cartList, Map<String, String> guiGeMap, Map<String, Double> priceForMpId, double price, Map<String, GuiGePriceBean> mpIdMap) {
        ly_buy_widget.setOnChangeValueListener(null);// 重置监听状态，重复提交，必须在所有状态修改之前操作
        ly_buy_widget.setBuyMin(0);
        this.cartList = cartList;
        this.guiGeMap = guiGeMap;
        this.price = price;
        this.priceForMpId = priceForMpId;
        //设置库存最大值
        //buyWidget.setInventory(item.getLimitCount() > 0 ? item.getLimitCount() : item.getStore());
        //buyWidget.setBuyMax(item.getStore());
        currNum = 0;
        ly_buy_widget.setCurrentNumber(currNum);
        tv_title.setText(goodsName);
        ll_add.setVisibility(View.VISIBLE);
        ly_buy_widget.setVisibility(View.GONE);


        ly_buy_widget.setOnChangeValueListener(getOnChangeValueListener());
        ly_buy_widget.setOnWarnListener(new BuyWidget.OnSimpleWareListener() {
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

        if (adapter != null) {
            List<SectionEntityImpl<GuiGeBean>> list = new ArrayList<>();
            for (int i = 0; i < data.size(); i++) {
                GuiGeBean guiGeBean = data.get(i);
                if (guiGeBean == null || TextUtils.isEmpty(guiGeBean.attName)) continue;
                if (list.isEmpty()) {
                    guiGeBean.isHead = true;
                    guiGeBean.isSelect = false;
                    selectNum ++;
                    list.add(new SectionEntityImpl<GuiGeBean>(true, guiGeBean.attName, guiGeBean));
                    GuiGeBean cBean = new GuiGeBean(guiGeBean);
                    cBean.isHead = false;
                    cBean.isSelect = false;
                    list.add(new SectionEntityImpl<GuiGeBean>(cBean));
                } else {
                    SectionEntityImpl<GuiGeBean> sectionEntity = list.get(list.size() - 1);
                    GuiGeBean bean = sectionEntity.t;
                    if (bean.attName.equals(guiGeBean.attName)) {
                        guiGeBean.isHead = false;
                        guiGeBean.isSelect = false;
                        list.add(new SectionEntityImpl<GuiGeBean>(guiGeBean));
                    } else {
                        guiGeBean.isHead = true;
                        guiGeBean.isSelect = false;
                        selectNum ++;
                        list.add(new SectionEntityImpl<GuiGeBean>(true, guiGeBean.attName, guiGeBean));
                        GuiGeBean cBean = new GuiGeBean(guiGeBean);
                        cBean.isHead = false;
                        cBean.isSelect = false;
                        list.add(new SectionEntityImpl<GuiGeBean>(cBean));
                    }
                }
            }
            adapter.setMpIdMap(mpIdMap);
            adapter.setGuiGeMap(guiGeMap);
            adapter.setNewData(list);
        }
        BigDecimalUtils.format(tv_total_price, price + "", 12);
        if(isOnlyAttributeProduct){
            BigDecimalUtils.format(tv_total_price, attributeProductPrice + "", 12);
        }
    }

    private CartListBean.ProductList getProductList(){
        Log.e("szfdzf","mpId:"+mpId);
        if (TextUtils.isEmpty(mpId))return null;
        CartListBean.ProductList list = null;
        for (CartListBean.ProductList productList : cartList) {
            if (mpId.equals(String.valueOf(productList.getMpId()))) {
                //除了mpid一致，还要商品属性一致，才算同一个商品
                if ((StringUtil.isEmpty(productAttrString) && StringUtil.isEmpty(productList.getCheckProductAttr())) || (!StringUtil.isEmpty(productAttrString) && productAttrString.equals(productList.getCheckProductAttr()))) {
                    list = productList;
                }
            }
        }
        Log.e("szfdzf","list:"+((list != null) ? list.toString() : "null"));
        return list;
    }

    private boolean checkOnlyAttributeStockNum(){
        if (TextUtils.isEmpty(mpId)) return false;
        CartListBean.ProductList list = null;
        int cartNmu = 0;
        for (CartListBean.ProductList productList : cartList) {
            if (mpId.equals(String.valueOf(productList.getMpId()))) {
                cartNmu += productList.getNum();
            }
        }
        return stockNum <= cartNmu;
    }

    @NotNull
    private BuyWidget.OnChangeValueListener getOnChangeValueListener() {
        return (value, position) -> {
            if (getProductList() != null) {
                if(isOnlyAttributeProduct && checkOnlyAttributeStockNum() && ly_buy_widget.getIsAdd()){
                    ToastUtil.alert(getContext(),"商品库存不足");
                    return;
                }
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
            }
        };
    }


    //全选的商品属性
    String productAttrString;
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void selectChange(List<GuiGeBean> selectBean, boolean canBuy) {
        String selectValue = "";
        this.canBuy = canBuy;
        boolean isFirst = true;
        List<String> values =new ArrayList<>();
        List<String> saleValues =new ArrayList<>();
        List<String> checkProductAttr =new ArrayList<>();
        for (GuiGeBean guiGeBean : selectBean) {
            if (isFirst) {
                isFirst = false;
                selectValue = guiGeBean.attValue;
            } else {
                selectValue += "、" + guiGeBean.attValue;
            }
            values.add(guiGeBean.attValueId);
            if(!"0".equals(guiGeBean.attValueId)){
                saleValues.add(guiGeBean.attValueId);
            }else {
                checkProductAttr.add(guiGeBean.attValue);
            }
        }
        tv_select.setText(selectValue);
//        Collections.sort(values);
        selectedNum = values.size();
        if (selectNum == values.size()) {
//            ll_add.setVisibility(View.VISIBLE);
//            ly_buy_widget.setVisibility(View.GONE);
//            String key = "";
//            for (Long value : values) {
//                key += value+",";
//            }
            if(checkProductAttr.size() > 0){
                Collections.sort(checkProductAttr);
                productAttrString = String.join(",", checkProductAttr);
            }
            String mpKey = getMpKey(saleValues);
            updateData(mpKey);
            if (listener != null){
                listener.guigeChange(mpKey);
            }
        }else {
            setTotalPrice(0,0);
            ll_add.setVisibility(View.VISIBLE);
            ly_buy_widget.setVisibility(View.GONE);
        }

    }

    public void updateData(String key) {
        Log.e("szfdzf","key:"+key+"   guiGeMap:"+guiGeMap.toString());
        if (guiGeMap.containsKey(key)) {
            mpId = guiGeMap.get(key);
//            Log.e("szfdzf","updateData mpId:"+mpId+"  price:"+mpIdMap.get(mpId).price);
            if (getProductList() != null) {
                setTotalPrice(mpIdMap.get(mpId) !=null ? mpIdMap.get(mpId).price!=null?mpIdMap.get(mpId).price:0 : 0, getProductList().getNum());
            }else {
                setTotalPrice(mpIdMap.get(mpId) != null ? mpIdMap.get(mpId).price!=null?mpIdMap.get(mpId).price:0 : 0, 0);
            }
        } else {
            if(isOnlyAttributeProduct){
                if (getProductList() != null) {
                    setTotalPrice(mpIdMap.get(mpId) !=null ? mpIdMap.get(mpId).price!=null?mpIdMap.get(mpId).price:0 : 0, getProductList().getNum());
                }else {
                    setTotalPrice(mpIdMap.get(mpId) != null ? mpIdMap.get(mpId).price!=null?mpIdMap.get(mpId).price:0 : 0, 0);
                }
            }
        }
    }

    @NotNull
    private String getMpKey(List<String> keys) {
        Iterator<String> iterator = guiGeMap.keySet().iterator();
        String mpKey = "";
        while (iterator.hasNext()) {
            String mapKey = iterator.next();
            String[] split = mapKey.split(",");
            boolean isEqual = true;
            if (split.length == keys.size()){
                for (String s : split) {
                    if (!keys.contains(s)) {
                        isEqual = false;
                        break;
                    }
                }
            }
            if (isEqual){
                mpKey = mapKey;
            }
        }
        return mpKey;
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
            case R.id.iv_close:
                dismiss();
                break;
            case R.id.ll_add:
                if (selectNum == selectedNum ){
                    if(isOnlyAttributeProduct && checkOnlyAttributeStockNum()){
                        ToastUtil.alert(getContext(),"商品库存不足");
                        return;
                    }
                    if (listener!= null)listener.popAddCart(adapter.getSelectBean());
                }else {
                    ToastUtil.alert(getContext(),"请选择规格");
                }
                break;
        }
    }

    private void setTotalPrice(double totalPrice, int totalNum) {
        if(isOnlyAttributeProduct){
            BigDecimalUtils.format(tv_total_price, attributeProductPrice + "", 12);
        }else {
            BigDecimalUtils.format(tv_total_price, totalPrice + "", 12);
        }
        ly_buy_widget.setOnChangeValueListener(null);
        Log.e("szfdzf","totalNum:"+totalNum);
        currNum = totalNum;
        ly_buy_widget.setCurrentNumber(totalNum);
        ly_buy_widget.setOnChangeValueListener(getOnChangeValueListener());
        if (totalNum == 0){
            ly_buy_widget.setVisibility(View.GONE);
            ll_add.setVisibility(View.VISIBLE);
        }else {
            ly_buy_widget.setVisibility(View.VISIBLE);
            ll_add.setVisibility(View.GONE);
        }
    }

    public void setPriceForMpId(List<CartListBean.ProductList> cartList,Map<String, Double> priceForMpId) {
        this.priceForMpId = priceForMpId;
        this.cartList = cartList;
//        if (getProductList() != null) {
//            setTotalPrice(getProductList().getTotalPrice(),getProductList().getNum());
//        }else {
//            setTotalPrice(0,0);
//        }
        if (!TextUtils.isEmpty(mpId)) {
            if (getProductList() != null) {

                setTotalPrice(mpIdMap.get(mpId) !=null ? mpIdMap.get(mpId).price!=null?mpIdMap.get(mpId).price:0 : 0, getProductList().getNum());
            } else {

                setTotalPrice(mpIdMap.get(mpId) != null ? mpIdMap.get(mpId).price!=null?mpIdMap.get(mpId).price:0 : 0, 0);
            }
        }
    }

    public void setGuiGeInfo(Map<String, GuiGePriceBean> mpIdMap) {
        this.mpIdMap = mpIdMap;
    }

    public interface IAddOrSubGoods {
        void popAddCart(List<GuiGeBean> selectBean);

        void popRemoveCart(List<GuiGeBean> selectBean, String itemIds);

        void updateCartNum(List<GuiGeBean> selectBean, CartListBean.ProductList cartList, int num);

        void guigeChange(String key);
    }
}
