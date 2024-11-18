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

import com.bumptech.glide.Glide;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.adapter.CenterGuiGeAdapter;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGePriceBean;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.business.BuyWidget2;
import com.yijiago.ecstore.widget.recyclerView.itementity.SectionEntityImpl;
import com.yijiago.ecstore.widget.view.MaxHeightRecyclerView;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

public class BottomGuiGePop extends BasePopupWindow implements CenterGuiGeAdapter.SelectChange, View.OnClickListener {
    private boolean canBuy;
    private int currNum;
    private List<CartListBean.ProductList> cartList = new ArrayList<>();
    private int selectNum;//可选择的纬度
    private int selectedNum;//已选择的纬度
    private int totalNum;//目前已经更新的商品数
    private Map<String, GuiGePriceBean> mpIdMap = new HashMap<>();
    private boolean isForPay;

    public BottomGuiGePop(Context context) {
        super(context);
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
    }

    public BottomGuiGePop(Context context, int width, int height) {
        super(context, width, height);
    }

    public BottomGuiGePop(Fragment fragment) {
        super(fragment);
    }

    public BottomGuiGePop(Fragment fragment, int width, int height) {
        super(fragment, width, height);
    }

    public BottomGuiGePop(Dialog dialog) {
        super(dialog);
    }

    public BottomGuiGePop(Dialog dialog, int width, int height) {
        super(dialog, width, height);
    }

    private MaxHeightRecyclerView recyclerView;
    private CenterGuiGeAdapter adapter;
    private RelativeLayout rl_root;
    private TextView tv_title;
    private TextView tv_select;
    private TextView tv_confirm;
    private TextView tv_total_price;
    private ImageView iv_close;
    private BuyWidget2 ly_buy_widget;
    private LinearLayout ll_add;
    private ImageView iv_image;
    private TextView tv_price;
    private TextView tv_origin_price;
    private TextView tv_store_num;
    private IAddOrSubGoods listener;
    Map<String, String> guiGeMap;
    Map<String,Double> priceForMpId;
    private String mpId;

    public BottomGuiGePop setListener(IAddOrSubGoods listener) {
        this.listener = listener;
        return this;
    }

    @Override
    public View onCreateContentView() {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.bottom_guige_pop, null);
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

        tv_confirm.setFocusable(false);
        tv_confirm.setClickable(false);
        tv_confirm.setBackgroundResource(R.drawable.bg_bababa_r100);
        return view;
    }

    public void setData(String goodsName, List<GuiGeBean> data, List<CartListBean.ProductList> cartList, Map<String, String> guiGeMap, Map<String, Double> priceForMpId, double price, double originalPrice, String pictureUrl, int stockNum) {
        ly_buy_widget.setOnChangeValueListener(null);// 重置监听状态，重复提交，必须在所有状态修改之前操作
        ly_buy_widget.setBuyMin(1);
        this.cartList = cartList;
        this.guiGeMap = guiGeMap;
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
        currNum = 0;
        ly_buy_widget.setCurrentNumber(currNum);
        tv_title.setText(goodsName);
//        ll_add.setVisibility(View.VISIBLE);
//        ly_buy_widget.setVisibility(View.GONE);

        ly_buy_widget.setOnChangeValueListener(getOnChangeValueListener());
        ly_buy_widget.setOnWarnListener(new BuyWidget2.OnSimpleWareListener() {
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
            Log.e("szfdzf","guige:"+list.toString());
            adapter.setNewData(list);
        }
    }

    private CartListBean.ProductList getProductList(){
        Log.e("szfdzf","mpId:"+mpId);
        if (TextUtils.isEmpty(mpId))return null;
        CartListBean.ProductList list = null;
        for (CartListBean.ProductList productList : cartList) {
            if (mpId.equals(String.valueOf(productList.getMpId()))) {
                list = productList;
            }
        }
        Log.e("szfdzf","list:"+((list != null) ? list.toString() : "null"));
        return list;
    }

    @NotNull
    private BuyWidget2.OnChangeValueListener getOnChangeValueListener() {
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


    @Override
    public void selectChange(List<GuiGeBean> selectBean, boolean canBuy) {
        String selectValue = "";
        this.canBuy = canBuy;
        boolean isFirst = true;
        List<String> values =new ArrayList<>();
        for (GuiGeBean guiGeBean : selectBean) {
            if (isFirst) {
                isFirst = false;
                selectValue = guiGeBean.attValue;
            } else {
                selectValue += "、" + guiGeBean.attValue;
            }
            values.add(guiGeBean.attValueId);
        }
        tv_select.setText(selectValue);
        Collections.sort(values);
        selectedNum = values.size();
        if (selectNum == values.size()) {
//            String key = "";
//            for (Long value : values) {
//                key += value+",";
//            }
            String mpKey = getMpKey(values);
            updateData(mpKey);


            if (mpIdMap.get(mpId).num!=0){

                tv_confirm.setClickable(true);
                tv_confirm.setFocusable(true);
                tv_confirm.setBackgroundResource(R.drawable.bg_ff4050_r100);
            }else {

                tv_confirm.setClickable(false);
                tv_confirm.setFocusable(false);
                tv_confirm.setBackgroundResource(R.drawable.bg_bababa_r100);
            }



            ly_buy_widget.setEnabled(true);
            if (listener != null){
                listener.guigeChange(mpKey);
            }




        }else {
            if (!TextUtils.isEmpty(mpId)){
                setTotalPrice(mpIdMap.get(mpId) != null ? mpIdMap.get(mpId).price!=null?mpIdMap.get(mpId).price:0 : 0,0);
//                setTotalPrice(mpIdMap.get(mpId).price!=null?mpIdMap.get(mpId).price:0,0);
            }

            tv_confirm.setFocusable(false);
            tv_confirm.setClickable(false);
            tv_confirm.setBackgroundResource(R.drawable.bg_bababa_r100);

//            ll_add.setVisibility(View.VISIBLE);
//            ly_buy_widget.setVisibility(View.GONE);
            ly_buy_widget.setCurrentNumber(1);
            ly_buy_widget.setEnabled(false);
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

    //更新数据
    private void updateData(String key) {
        if (guiGeMap.containsKey(key)) {
            mpId = guiGeMap.get(key);
            if (getProductList() != null) {
                setTotalPrice(mpIdMap.get(mpId) != null ? mpIdMap.get(mpId).price!=null?mpIdMap.get(mpId).price:0 : 0,getProductList().getNum());
            }else {
                setTotalPrice(mpIdMap.get(mpId) != null ? mpIdMap.get(mpId).price!=null?mpIdMap.get(mpId).price:0 : 0,0);
            }
            //更新规格图片
            getBanner(mpId);
        }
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
                if (selectNum == selectedNum ){
//                    if (totalNum != currNum){
                        if (totalNum == 0){
                            if (listener != null && getProductList()  != null) {
                                listener.popRemoveCart(adapter.getSelectBean(), getProductList().getItemId());
                            }
                        }else if (currNum == 0){
                            if (isForPay){
                                listener.forPay(ly_buy_widget.getNumber(),adapter.getSelectBean());
                            }else {
                                if (listener != null)
                                    listener.popAddCart(adapter.getSelectBean(), totalNum);
                            }
                        }else {
                            if (listener != null) {
                                if (isForPay){
                                    listener.forPay(ly_buy_widget.getNumber(),adapter.getSelectBean());
                                }else {
                                    listener.updateCartNum(adapter.getSelectBean(), getProductList(), currNum + ly_buy_widget.getNumber());
                                }
                            }
                        }
//                    }
                    dismiss();
                }else {



                    ToastUtil.alert(getContext(),"请选择规格");
                }

                break;
            case R.id.ll_add:
                if (selectNum == selectedNum ){
//                    if (listener!= null)listener.popAddCart(adapter.getSelectBean());
                }else {
                    ToastUtil.alert(getContext(),"请选择规格");
                }
                break;
        }
    }

    private void setTotalPrice(double totalPrice, int totalNum) {
        if (totalPrice >= 0) {
            tv_origin_price.setText("¥"+ StringUtil.getPrice(mpIdMap.get(mpId).originPrice));
            tv_origin_price.setVisibility(mpIdMap.get(mpId).originPrice > totalPrice ? View.VISIBLE : View.GONE);
            String s = "¥" + StringUtil.getPrice(totalPrice);
            SpannableString spanColor = new SpannableString(s);
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(19)),   1, s.contains(".") ? s.indexOf("."): s.length(), 0);
            tv_price.setText(spanColor);
//            tv_price.setText("¥" + totalPrice);
        }
        ly_buy_widget.setOnChangeValueListener(null);
        Log.e("szfdzf","totalNum:"+totalNum);
        if (!TextUtils.isEmpty(mpId)) {
            tv_store_num.setText("库存:" + mpIdMap.get(mpId).num + "件");
        }
        currNum = totalNum;
        this.totalNum = totalNum;
//        ly_buy_widget.setCurrentNumber(totalNum);
        ly_buy_widget.setCurrentNumber(1);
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

    public void setPriceForMpId(List<CartListBean.ProductList> cartList,Map<String, Double> priceForMpId) {
        this.priceForMpId = priceForMpId;
        this.cartList = cartList;
//        if (getProductList() != null) {
//            setTotalPrice(getProductList().getTotalPrice(),getProductList().getNum());
//        }else {
//            setTotalPrice(0,0);
//        }
    }

    public void setCartList(List<CartListBean.ProductList> cartList) {
        this.cartList = cartList;
    }

    public void setStoreNum(int stockNum) {
        if (!TextUtils.isEmpty(mpId)){
            tv_store_num.setText("库存:"+mpIdMap.get(mpId).num+"件");
        }else {

            tv_store_num.setText("库存:" + stockNum + "件");
        }
    }

    public void setGuiGeInfo(Map<String, GuiGePriceBean> mpIdMap) {
        this.mpIdMap =mpIdMap;
    }

    public void isForPay(boolean isForPay) {
        this.isForPay = isForPay;
    }

    public interface IAddOrSubGoods {
        void popAddCart(List<GuiGeBean> selectBean,int num);

        void popRemoveCart(List<GuiGeBean> selectBean, String itemIds);

        void updateCartNum(List<GuiGeBean> selectBean, CartListBean.ProductList cartList, int num);

        void guigeChange(String key);

        void forPay(int num,List<GuiGeBean> selectBean);
    }

    /**
     * 获取规格图片数据
     *
     * @param goodsId
     */
    public void getBanner(String goodsId) {

        StringBuilder sb = new StringBuilder("{");
        sb.append("\"mpIds\"").append(":").append("[\"" + goodsId + "\"]").append(",");
        sb.append("\"companyId\"").append(":").append("2100001").append(",");
        sb.append("\"platformId\"").append(":").append("3").append(",");
        sb.append("\"type\"").append(":").append("0");
        sb.append("}");

        RequestBody requestBody = MultipartBody.create(MediaType.parse("text/plain"), sb.toString());

        RetrofitClient.getInstance().getNewApiService()
                .getGoodsBanner(requestBody)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result != null && result.get(0) != null && result.get(0).pictureUrl != null){
                        Glide.with(getContext()).load(result.get(0).pictureUrl).fitCenter().into(iv_image);
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }
}
