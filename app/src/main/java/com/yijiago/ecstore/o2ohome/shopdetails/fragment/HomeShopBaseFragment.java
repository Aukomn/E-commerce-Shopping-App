package com.yijiago.ecstore.o2ohome.shopdetails.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.amap.api.maps2d.model.LatLng;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.depositcard.fragment.DepositCardPageFragment;
import com.yijiago.ecstore.globalshop.fragment.GlobalShopHomeSubGoodsFragment;
import com.yijiago.ecstore.location.LocationManager;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.order.o2ohome.fragment.HomeCheckoutFragment;
import com.yijiago.ecstore.order.platform.fragment.PlatformCheckoutFragment;
import com.yijiago.ecstore.order.platform.model.CartMode;
import com.yijiago.ecstore.order.platform.model.Trade;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.adapter.GoodsItemAdapter;
import com.yijiago.ecstore.platform.goods.bean.AttrBean;
import com.yijiago.ecstore.platform.goods.bean.AttrData;
import com.yijiago.ecstore.platform.goods.bean.AttributeProductListAttrData;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGePriceBean;
import com.yijiago.ecstore.platform.goods.event.RefreshCartInfo;
import com.yijiago.ecstore.platform.goods.event.RemoveCartEvent;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.goods.view.CartListPop;
import com.yijiago.ecstore.platform.goods.view.CenterGuiGePop;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.search.helper.IGoodsCallback;
import com.yijiago.ecstore.platform.usercenter.UserCenterFragment;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.popup.QuickNavPopup;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.BadgeValueTextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.jetbrains.annotations.NotNull;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.internal.functions.Functions;
import io.reactivex.plugins.RxJavaPlugins;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 店铺详情页面基类
 */
public abstract class HomeShopBaseFragment extends BaseFragment {
    private TextView confirm, mTvCouponsMoney;
    private ImageView shopcard;
    private BadgeValueTextView count;
    private TextView price;
    private TextView price_before;
    private TextView fee;
    private TextView tv_shop_state;
    private RelativeLayout rl_shop_cart_holder;
    private TextView tv_packprice, tv_clean_cart, tv_packages_title;
    private RecyclerView rc_cart_list;
    private GoodsItemAdapter adapter;
    protected String mShopId;
    private double minPrice;
    //0停用，1营业中，2休息  3超出配送范围
    private static int shopState = 1;
    //购物车列表：当前商品所在店铺的购物车列表
    private List<CartListBean.ProductList> cartList = new ArrayList<>();
    private double distributionPrice;

    public GoodsSearchBean.ProductList productList;

    //是否有促销信息，配送费优先显示促销信息里的
    public boolean hasPromotionTags;
    //是否赋值了购物车的运费值
    private boolean hasCartFee;
    private long tempMpId;

    //是否是新样式
    public boolean isNewUi;
    public boolean isSimple;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventBus.getDefault().register(this);
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        confirm = findViewById(R.id.confirm);
        shopcard = findViewById(R.id.shopcard);
        count = findViewById(R.id.count);
        price = findViewById(R.id.price);
        price_before = findViewById(R.id.price_before);
        fee = findViewById(R.id.fee);
        mTvCouponsMoney = findViewById(R.id.tv_discount);
        mTvCouponsMoney.setVisibility(View.GONE);
        tv_shop_state = findViewById(R.id.tv_out_distance);
        rl_shop_cart_holder = findViewById(R.id.rl_cart_list_holder);
        rl_shop_cart_holder.setBackgroundColor(Color.parseColor("#99000000"));
        rl_shop_cart_holder.setVisibility(View.GONE);
        tv_packprice = findViewById(R.id.tv_packprice);
        tv_clean_cart = findViewById(R.id.tv_clean_cart);
        tv_packages_title = findViewById(R.id.tv_packages_title);
        rc_cart_list = findViewById(R.id.recyclerView);
        rc_cart_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        adapter = new GoodsItemAdapter(null, this);
        rc_cart_list.setAdapter(adapter);
        rl_shop_cart_holder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rl_shop_cart_holder.setVisibility(View.GONE);
            }
        });
        //清空购物车
        tv_clean_cart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                removeCart();
            }
        });
        //显示迷你购物车
        shopcard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (cartList.size() == 0) return;
                rl_shop_cart_holder.setVisibility(View.VISIBLE);
                adapter.setNewData(cartList);
            }
        });
//        RxJavaPlugins.setErrorHandler(Functions.emptyConsumer());
    }

    /**
     * 删除购物车
     */
    public void removeCart() {
        List<String> itemId = new ArrayList<>();
        for (CartListBean.ProductList productList : cartList) {
            itemId.add(productList.getItemId());
        }
        deleteGoodsItem(TextUtils.join(",", itemId));
    }

    // 删除商品
    @SuppressLint("CheckResult")
    public void deleteGoodsItem(String itemIds) {
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("itemIds", itemIds);
        RetrofitClient.getInstance()
                .getNewApiService()
                .removeItemBatch(options)
                .compose(HomeShopBaseFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccessful()) {
                        ToastUtil.alertCenter(getContext(), "删除成功");
                        // 刷新整个列表
                        getShopcarInfo();
                        rl_shop_cart_holder.setVisibility(View.GONE);
                        cartList.clear();
                    }
                }, throwable -> {
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }


    /**
     * 刷新购物车
     *
     * @param event
     */
    @Subscribe
    public void refreshCart(RefreshCartInfo event) {
        getShopcarInfo();
    }


    /**
     * 接口请求 - 购物车列表
     */
    @SuppressLint("CheckResult")
    protected void getShopcarInfo() {
        if(confirm != null){
            confirm.setTextColor(Color.parseColor("#ffffff"));
        }
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", "130302");
        options.put("v", "1.2");
        options.put("platformId", "3");
        options.put("companyId", "2100001");
        options.put("receiverId", "");
        if (!isNewUi){
            options.put("storeId", mShopId);
        }
        LatLng latLng = ShareInfo.getInstance().getLatLng();// 当前位置
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        } else {
            options.put("longitude", "0");
            options.put("latitude", "0");
        }
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        if (!TextUtils.isEmpty(sessionId)) {
            options.put("sessionId", sessionId);
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .cartList(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(isNewUi){
                        setCartDataNewUI(result);
                    }else {
                        setCartData(result);
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 设置配送费信息
     *
     * @param data
     */
    protected void setPeiSongInfo(ShopDetailBean.DataBean data) {
        switch (data.getStoreStatus()) {//停业
            case "0":
                shopState = 0;
                setShopState();
                return;
            case "1"://未停业
            case "2":
                getShopcarInfo();
                if(!isNewUi){//云超样式，不再请求营业时间和配送范围
                    checkStoreTime(mShopId);
                }
                break;
        }
        minPrice = data.getMinPrice();
        distributionPrice = data.getDistributionPrice();
        if (0.0d == minPrice) {
            confirm.setText("0元起送");
        } else {
            confirm.setText("¥"+PriceUtils.zHuan2(minPrice) + "起送");
        }
        if (data.getDistributionPrice() > 0) {
            if(!hasPromotionTags) {
                fee.setText("配送费¥" + data.getDistributionPrice());
            }
        } else {
            if(!hasPromotionTags) {
                if(isNewUi){
                    fee.setVisibility(View.GONE);
                }else {
                    fee.setText("免配送费");
                }
            }
        }
    }

    String description;
    /**
     * 优先促销标签设置配送费
     */
    protected void setPeiSongForPromotionTags(String description){
        if(!StringUtil.isEmpty(description)){

            if(description.contains("元")){
                String tempDescription  = description.substring(0,description.indexOf("元"));
                String regEx="[^0-9]";
                Pattern p = Pattern.compile(regEx);
                Matcher m = p.matcher(tempDescription);
                String TempMianYou =  m.replaceAll("").trim();
                mianYou  = Double.parseDouble(TempMianYou);
            }

            if(hasCartFee){
                //免邮金额大于购物车时，显示免邮金额
                if(mianYou > amount){
                    if(isNewUi){
                        fee.setVisibility(View.GONE);
                    }else {
                        fee.setVisibility(View.VISIBLE);
                        fee.setText(description);
                    }
                }
            }else {
                if(isNewUi){
                    fee.setVisibility(View.GONE);
                }else {
                    fee.setVisibility(View.VISIBLE);
                    fee.setText(description);
                }
            }
            this.description = description;
            hasPromotionTags = true;
        }
    }

    /**
     * 检查营业时间
     *
     * @param shopId
     */
    public void checkStoreTime(String shopId) {
        ArrayList<String> storeList = new ArrayList<>();
        Map<String, Object> options = new HashMap<>();
        storeList.add(shopId);
        options.put("storeIds", storeList);

        RetrofitClient.getInstance().getNewApiService()
                .checkStoreTime(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.get(0).getStoreState()) {//在营业时间
                        shopState = 1;
                        checkIsIntersection();
                    } else {
                        shopState = 2;
                        setShopState();
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    double mianYou;//免邮金额
    double amount;//购物车实付金额
    //加载购物车数据
    private void setCartData(CartListBean result) {

        if (result.getMerchantList() == null || result.getMerchantList().size() == 0 || result.getMerchantList().get(0).getSummary() == null) {
            resetCatView();
            onGetCartData(null);
            cartList.clear();
            if (null != centerGuiGePop) {
                centerGuiGePop.setPriceForMpId(cartList, priceForMpId);
            }
        } else {
            count.setText(result.getMerchantList().get(0).getSummary().getTotalNum() + "");
            shopcard.setImageResource(R.mipmap.ic_markets_cart_real_new);
            price.setVisibility(View.VISIBLE);
            fee.setTextSize(10);
            fee.setTextColor(Color.parseColor("#99222222"));
            price.setText(getPrice("¥" + result.getMerchantList().get(0).getSummary().getAmount()));
            if(result.getMerchantList().get(0).getSummary().getBeforeAmount() > result.getMerchantList().get(0).getSummary().getAmount()) {
                price_before.setVisibility(View.VISIBLE);
                price_before.setPaintFlags(price_before.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                price_before.setText("¥" + result.getMerchantList().get(0).getSummary().getBeforeAmount());
            }else {
                price_before.setVisibility(View.GONE);
            }
            if (0 == result.getMerchantList().get(0).getSummary().getPackagingFee()) {
                tv_packages_title.setVisibility(View.GONE);
                tv_packprice.setVisibility(View.GONE);
            } else {
                tv_packages_title.setVisibility(View.VISIBLE);
                tv_packprice.setVisibility(View.VISIBLE);
                tv_packprice.setText("¥" + result.getMerchantList().get(0).getSummary().getPackagingFee());
            }
            if (result.getMerchantList().get(0).getSummary().getDiscount() != 0) {
                mTvCouponsMoney.setVisibility(View.VISIBLE);
                mTvCouponsMoney.setText("优惠￥" + result.getMerchantList().get(0).getSummary().getDiscount());
            }
            /*if (distributionPrice <= 0) {
                if(!hasPromotionTags){
                    fee.setText("免配送费");
                }
            } else {
                if(!hasPromotionTags) {
                    fee.setText("配送费￥" + result.getMerchantList().get(0).getSummary().getTotalDeliveryFee());
                }
            }*/
            //配送费优先级：购物车-》促销标签-》店铺信息
            amount = result.getMerchantList().get(0).getSummary().getAmount();
            if(result.getMerchantList().get(0).getSummary().getTotalDeliveryFee() > 0){
                if(description != null && description.contains("元")){
                    String tempDescription  = description.substring(0,description.indexOf("元"));
                    String regEx="[^0-9]";
                    Pattern p = Pattern.compile(regEx);
                    Matcher m = p.matcher(tempDescription);
                    String TempMianYou =  m.replaceAll("").trim();
                    mianYou  = Double.parseDouble(TempMianYou);
                    //免邮金额大于购物车时，显示免邮金额
                    if(mianYou > amount){
                        if(isNewUi){
                            fee.setVisibility(View.GONE);
                        }else {
                            fee.setVisibility(View.VISIBLE);
                            fee.setText(description);
                        }
                    }else {
                        fee.setText("配送费￥" + result.getMerchantList().get(0).getSummary().getTotalDeliveryFee());
                    }
                }else {
                    hasCartFee = true;
                    fee.setText("配送费￥" + result.getMerchantList().get(0).getSummary().getTotalDeliveryFee());
                }
            }else {
                /*if(hasPromotionTags) {
                    fee.setText(description);
                }else {
                    if (distributionPrice > 0) {
                        fee.setText("配送费¥" + distributionPrice);
                    }else {
                        fee.setText("免配送费");
                    }
                }*/
                hasCartFee = true;
                if(isNewUi){
                    fee.setVisibility(View.GONE);
                }else {
                    if(mianYou > amount){
                        if(isNewUi){
                            fee.setVisibility(View.GONE);
                        }else {
                            fee.setVisibility(View.VISIBLE);
                            fee.setText(description);
                        }
                    }else {
                        fee.setText("免配送费");
                    }
                }
            }
            if (result.getMerchantList().get(0).getSummary().getBeforeAmount() + result.getMerchantList().get(0).getSummary().getPackagingFee() >= minPrice) {
                confirm.setEnabled(true);
                confirm.setText("去结算");
                if(!StringUtil.isEmpty(result.getMerchantList().get(0).getSummary().getCannotCheckoutReason())){
                    if("单品不送".equals(result.getMerchantList().get(0).getSummary().getCannotCheckoutReason())){
                        confirm.setText("单点不配送");
                    } else if("未选必选品".equals(result.getMerchantList().get(0).getSummary().getCannotCheckoutReason())){
                        confirm.setText("未点必选品");
                    }
                }
                confirm.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if(!StringUtil.isEmpty(result.getMerchantList().get(0).getSummary().getCannotCheckoutReason())){
                            if("单品不送".equals(result.getMerchantList().get(0).getSummary().getCannotCheckoutReason())){
                                ToastUtil.alertCenter(getContext(), "该商品单点无法配送");
                                return;
                            } else if("未选必选品".equals(result.getMerchantList().get(0).getSummary().getCannotCheckoutReason())){
                                ToastUtil.alertCenter(getContext(), "需添加【必选品】中的商品 才可以下单~");
                                return;
                            }
                        }
                        goToConfirmOrderFragment(result);
                    }
                });
            } else {
                confirm.setEnabled(false);
                confirm.setText("还差" + PriceUtils.formatPrice(minPrice - result.getMerchantList().get(0).getSummary().getBeforeAmount() - result.getMerchantList().get(0).getSummary().getPackagingFee(), true));
            }
            //清除数据，重新加载
            cartList.clear();
            //设置购物车数据
            int size = result.getMerchantList().get(0).getProductGroups().size();
            for (int i = 0; i < size; i++) {
                cartList.addAll(result.getMerchantList().get(0).getProductGroups().get(i).getProductList());
            }
            if (null != centerGuiGePop) {
                centerGuiGePop.setPriceForMpId(cartList, priceForMpId);
            }
            onGetCartData(cartList);
            if(rl_shop_cart_holder.getVisibility() == View.VISIBLE && adapter != null){
                if (cartList.size() == 0) return;
                adapter.setNewData(cartList);
            }
        }
    }

    private void setCartDataNewUI(CartListBean result) {

        if (result.getMerchantList() == null || result.getMerchantList().size() == 0 || result.getMerchantList().get(0).getSummary() == null) {
            resetCatView();
            onGetCartData(null);
            cartList.clear();
        } else {
            CartListBean.ProductGroups currProductGroups = null;
            for (CartListBean.MerchantList merchantList : result.getMerchantList()) {
                if (merchantList.getProductGroups() != null) {
                    for (CartListBean.ProductGroups productGroup : merchantList.getProductGroups()) {
                        if ((productGroup.getStoreId()+"").equals(mShopId)) {
                            currProductGroups = productGroup;
                        }
                    }
                }
            }
            if(currProductGroups == null){
                resetCatView();
                onGetCartData(null);
                cartList.clear();
                return;
            }
            count.setText(currProductGroups.getSummary().getTotalNum() + "");
            shopcard.setImageResource(R.mipmap.ic_markets_cart_real_new);
            price.setVisibility(View.VISIBLE);
            fee.setTextSize(10);
            fee.setTextColor(Color.parseColor("#99222222"));
            price.setText(getPrice("¥" + currProductGroups.getSummary().getAmount()));
            if(currProductGroups.getSummary().getBeforeAmount() > currProductGroups.getSummary().getAmount()) {
                price_before.setVisibility(View.VISIBLE);
                price_before.setPaintFlags(price_before.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                price_before.setText("¥" + currProductGroups.getSummary().getBeforeAmount());
            }else {
                price_before.setVisibility(View.GONE);
            }
            if (0 == currProductGroups.getSummary().getPackagingFee()) {
                tv_packages_title.setVisibility(View.GONE);
                tv_packprice.setVisibility(View.GONE);
            } else {
                tv_packages_title.setVisibility(View.VISIBLE);
                tv_packprice.setVisibility(View.VISIBLE);
                tv_packprice.setText("¥" + currProductGroups.getSummary().getPackagingFee());
            }
            if (currProductGroups.getSummary().getDiscount() != 0) {
                mTvCouponsMoney.setVisibility(View.VISIBLE);
                mTvCouponsMoney.setText("优惠￥" + currProductGroups.getSummary().getDiscount());
            }
            //配送费优先级：购物车-》促销标签-》店铺信息
            amount = currProductGroups.getSummary().getAmount();
            if(currProductGroups.getSummary().getTotalDeliveryFee() > 0){
                if(description != null && description.contains("元")){
                    String tempDescription  = description.substring(0,description.indexOf("元"));
                    String regEx="[^0-9]";
                    Pattern p = Pattern.compile(regEx);
                    Matcher m = p.matcher(tempDescription);
                    String TempMianYou =  m.replaceAll("").trim();
                    mianYou  = Double.parseDouble(TempMianYou);
                    //免邮金额大于购物车时，显示免邮金额
                    if(mianYou > amount){
                        if(isNewUi){
                            fee.setVisibility(View.GONE);
                        }else {
                            fee.setVisibility(View.VISIBLE);
                            fee.setText(description);
                        }
                    }else {
                        fee.setText("配送费￥" + currProductGroups.getSummary().getTotalDeliveryFee());
                    }
                }else {
                    hasCartFee = true;
                    fee.setText("配送费￥" + currProductGroups.getSummary().getTotalDeliveryFee());
                }
            }else {
                hasCartFee = true;
                if(isNewUi){
                    fee.setVisibility(View.GONE);
                }else {
                    fee.setText("免配送费");
                }
            }
            if (currProductGroups.getSummary().getBeforeAmount() + currProductGroups.getSummary().getPackagingFee() >= minPrice) {
                confirm.setEnabled(true);
                confirm.setText("去结算");
                if(!StringUtil.isEmpty(currProductGroups.getSummary().getCannotCheckoutReason())){
                    if("单品不送".equals(currProductGroups.getSummary().getCannotCheckoutReason())){
                        confirm.setText("单点不配送");
                    } else if("未选必选品".equals(currProductGroups.getSummary().getCannotCheckoutReason())){
                        confirm.setText("未点必选品");
                    }
                }
                CartListBean.ProductGroups finalCurrProductGroups = currProductGroups;
                confirm.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        goToConfirmOrderFragmentNewUI(finalCurrProductGroups);
                    }
                });
            } else {
                confirm.setEnabled(false);
                confirm.setText("还差" + PriceUtils.formatPrice(minPrice - currProductGroups.getSummary().getBeforeAmount() - currProductGroups.getSummary().getPackagingFee(), true));
            }
            //清除数据，重新加载
            cartList.clear();
            //设置购物车数据
            cartList.addAll(currProductGroups.getProductList());
            if (null != centerGuiGePop) {
                centerGuiGePop.setPriceForMpId(cartList, priceForMpId);
            }
            onGetCartData(cartList);
            if(rl_shop_cart_holder.getVisibility() == View.VISIBLE && adapter != null){
                if (cartList.size() == 0) return;
                adapter.setNewData(cartList);
            }
        }
    }

    /**
     * 获取购物车数据
     *
     * @param cartList
     */
    public void onGetCartData(List<CartListBean.ProductList> cartList) {
    }

    /**
     * 设置购物车数据
     */
    private void resetCatView() {
        rl_shop_cart_holder.setVisibility(View.GONE);
        mTvCouponsMoney.setVisibility(View.GONE);
        price.setVisibility(View.GONE);
        fee.setTextSize(14);
        fee.setTextColor(Color.parseColor("#222222"));
        price_before.setVisibility(View.GONE);
        if (0.0d == minPrice) {
            if(isNewUi){
                confirm.setText("去结算");
            }else {
                confirm.setText("0元起送");
            }
        } else {
            confirm.setText("¥"+PriceUtils.zHuan2(minPrice) + "起送");
        }

        if (distributionPrice > 0) {
            if(!hasPromotionTags) {
                fee.setText("配送费¥" + distributionPrice);
            }else {
                if(isNewUi){
                    price.setText("￥0");
                    price.setVisibility(View.VISIBLE);
                    fee.setVisibility(View.GONE);
                    //confirm.setTextColor(Color.parseColor("#666666"));
                }else {
                    fee.setVisibility(View.VISIBLE);
                    fee.setText(description);
                }
            }
        } else {
            if(!hasPromotionTags) {
                if(isNewUi){
                    price.setText("￥0");
                    price.setVisibility(View.VISIBLE);
                    fee.setVisibility(View.GONE);
                    //confirm.setTextColor(Color.parseColor("#666666"));
                }else {
                    fee.setText("免配送费");
                }
            }else {
                if(isNewUi){
                    price.setText("￥0");
                    price.setVisibility(View.VISIBLE);
                    fee.setVisibility(View.GONE);
                    //confirm.setTextColor(Color.parseColor("#666666"));
                }else {
                    fee.setVisibility(View.VISIBLE);
                    fee.setText(description);
                }
            }
        }
        count.setVisibility(View.GONE);
        shopcard.setImageResource(R.mipmap.ic_markets_cart_empty_new);
        confirm.setEnabled(false);
    }

    //提交订单
    private void goToConfirmOrderFragment(CartListBean result) {
        ArrayList<String> itemIds = new ArrayList<>();
        int size = result.getMerchantList().get(0).getProductGroups().size();
        long storeId = 0;
        for (int i = 0; i < size; i++) {
            storeId = result.getMerchantList().get(0).getStoreId();
            List<CartListBean.ProductList> productList = result.getMerchantList().get(0).getProductGroups().get(i).getProductList();
            for (CartListBean.ProductList item : productList) {
                itemIds.add(item.getItemId() + "");
            }
        }
        start(HomeCheckoutFragment.newInstance(itemIds, storeId));
    }

    //提交订单(云超，实物类确认订单页)
    private void goToConfirmOrderFragmentNewUI(CartListBean.ProductGroups currProductGroups) {
        ArrayList<String> itemIds = new ArrayList<>();
        List<CartListBean.ProductList> productList = currProductGroups.getProductList();
        for (CartListBean.ProductList item : productList) {
            itemIds.add(item.getItemId() + "");
        }
        if(getParentFragment() != null){
            ((SupportFragment) getParentFragment()).start(PlatformCheckoutFragment.newInstance(CartMode.MODE_CART, Trade.TYPE_NORMAL, itemIds, false));
        }else {
            start(PlatformCheckoutFragment.newInstance(CartMode.MODE_CART, Trade.TYPE_NORMAL, itemIds, false));
        }
    }

    /**
     * 分享店铺
     *
     * @param shopVO
     */
    protected void shareShop(ShopBean shopVO) {
        ShareNavPopup shareNavPopup = new ShareNavPopup(getContext());

        shareNavPopup.setShareType(ShareNavPopup.TYPE_SHOP);
        shareNavPopup.setSharedTitle(shopVO.getMerchantShopName());
        shareNavPopup.setSharedContent(shopVO.getOperateType());
        shareNavPopup.setSharedURL(Constant.web.URL_SHOP_HOME + mShopId);
        shareNavPopup.setSharedImageURL(shopVO.getSignboardPic());

        shareNavPopup.showPopupWindow();
    }

    /**
     * 加入购物车：
     */
    @SuppressLint("CheckResult")
    public void addCart(BaseFragment fragment, GoodsSearchBean.ProductList item, int num) {
        if (!AccountHelper.getInstance().isLogin()) {
            AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                addCart(fragment, item, num);
            });
            return;
        }
        fragment.showLoading();

        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("num", num);
        options.put("lang", "zh_CN");
        options.put("platformId", "3");
        options.put("describeType", "0");
        if(!StringUtil.isEmpty(productAttrString)){
            options.put("checkProductAttr", productAttrString);
            productAttrString = "";
        }
        options.put("mpId", (!TextUtils.isEmpty(item.getTempMpId())) ? item.getTempMpId() : String.valueOf(item.getMpId()));

        RetrofitClient.getInstance()
                .getNewApiService()
                .addCart(options)
                .compose(fragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    fragment.hideLoading();
                    if (result.getCode() == 0) {
                        //getShopcarInfo();
                        //用EventBus，店铺页和营销页都能刷新
                        EventBus.getDefault().post(new RefreshCartInfo());
                    } else {
                        ToastUtil.alertCenter(getContext(), result.getMessage());
                    }
                }, throwable -> {
                    fragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 加入购物车
     *
     * @param data
     */
    public void addCart(GoodsSearchBean.ProductList data) {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            if (shopState == 0) return;
            if (data != null) {
                if (data.getTypeOfProduct() == 0 && !"30".equals(data.getExtField5())) {
                    // 单规格商品直接加入购物车
                    int num = 0;
                    int currentNum = 0;
                    if(data != null && data.getMinPurchaseQty() > 1 && data.getMinPurchaserTurn() == 1){
                        for (CartListBean.ProductList cartData : cartList) {
                            if (cartData.getMpId() == data.getMpId()) {
                                currentNum = cartData.getNum();
                                break;
                            }
                        }
                        if(currentNum < data.getMinPurchaseQty()){
                            //num = data.getMinPurchaseQty();
                            //补全
                            num = data.getMinPurchaseQty() - currentNum;
                        }else {
                            if(data.getMultiple() == 1){
                                if(currentNum % data.getMinPurchaseQty() != 0){
                                    num = data.getMinPurchaseQty() - currentNum % data.getMinPurchaseQty();
                                }else {
                                    num = data.getMinPurchaseQty();
                                }
                            }else {
                                num = 1;
                            }
                        }
                    }else {
                        num = 1;
                    }
                    addCart(this, data, num);
                } else {
                    getGuiGeMapDaoJiaId(data);
                }
            }
        });
    }

    /**
     * 检查店铺是否超出配送范围
     */
    @SuppressLint("CheckResult")
    protected void checkIsIntersection() {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("companyId", "2100001");
        options.put("paltformId", "4");
        options.put("guid", "t1629096020473");
        LatLng latLng = ShareInfo.getInstance().getLatLng();// 当前位置
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        } else {
            options.put("longitude", "0");
            options.put("latitude", "0");
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getDistance(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if ("false".equals(result)) {
                        shopState = 3;
                    }
                    setShopState();
                }, throwable -> {
                    setShopState();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 设置店铺状态
     */
    private void setShopState() {
        CacheUtil.saveObject(getContext(), Constants.SHOP_STATE + mShopId, shopState + "");
        switch (shopState) {
            case 1:
                tv_shop_state.setVisibility(View.GONE);
                break;
            case 0:
                tv_shop_state.setText("停业");
                tv_shop_state.setVisibility(View.VISIBLE);
                break;
            case 3:
                tv_shop_state.setText("本店不在配送范围内");
                tv_shop_state.setVisibility(View.VISIBLE);
                break;
            case 2:
                tv_shop_state.setText("本店休息中");
                tv_shop_state.setVisibility(View.VISIBLE);
                break;
        }
    }

    /**
     * 拨打商家电话
     *
     * @param mobile
     */
    protected void doContractMerchant(String mobile) {
        if (TextUtils.isEmpty(mobile)) {
            return;
        }

        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打" + mobile);
        promptPopup.setConfirmText("确定");
        promptPopup.withConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                        .with(getView(), "权限被拒绝，请授权后使用")
                        .withOpenSettingsButton(R.string.str_opening)
                        .build();

                Dexter.withActivity(getActivity())
                        .withPermission(Manifest.permission.CALL_PHONE)
                        .withListener(new CompositePermissionListener(new BasePermissionListener() {
                            @Override
                            public void onPermissionGranted(PermissionGrantedResponse response) {
                                super.onPermissionGranted(response);

                                AppUtil.makeSafePhoneCall(getContext(), mobile);
                            }
                        }, snackbarOnDeniedPermissionListener))
                        .check();
            }
        }, true);
        promptPopup.showPopupWindow();
    }

    /**
     * 获取商品的价格
     *
     * @param searchResult
     */
    @SuppressLint("CheckResult")
    protected void getShopPrice(List<GoodsSearchBean.ProductList> searchResult) {
        if (searchResult == null || searchResult.size() == 0) {
            setShopListData(searchResult);
            return;
        }
        StringBuilder stringBuilder = new StringBuilder();
        try {
            int size = searchResult.size();
            for (int i = 0; i < size; i++) {
                stringBuilder.append(searchResult.get(i).getMpId());
                if (i != size - 1) {
                    stringBuilder.append(",");
                }
            }
        } catch (Exception e) {
            setShopListData(searchResult);
            return;
        }
        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList(stringBuilder.toString(), "2100001",SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    int size = result.getPlist().size();
                    for (int i = 0; i < size; i++) {
                        DetailPriceBean.Plist plist1 = result.getPlist().get(i);
                        for (int n = 0; n < size; n++) {
                            GoodsSearchBean.ProductList productList = searchResult.get(n);
                            if (plist1.getMpId() == productList.getMpId()) {
                                productList.setPrice(plist1.getAvailablePrice());
                                productList.setMarketPrice(plist1.getMarketPrice());
                                productList.setOriginalPrice(plist1.getOriginalPrice());
                                productList.setPromotionIcon(plist1.getPromotionIcon());
                                //售罄状态
                                productList.setStockNum(plist1.getStockNum());
                                break;
                            }
                        }
                    }
                    setShopListData(searchResult);
                }, throwable -> {
                    hideLoading();
                    DialogUtil.dismissYJGLoadingDialog();
                    getShopPriceFail();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取价格失败
     */
    protected void getShopPriceFail() {
    }

    ;

    /**
     * 显示更多信息
     */
    protected void showQuickNavPop(View view) {
        QuickNavPopup quickNavPopup = new QuickNavPopup(getContext(), HomeShopBaseFragment.this);
        quickNavPopup.hideView(0);
        quickNavPopup.showPopupWindow(view);
    }

    /**
     * 设置列表数据
     *
     * @param searchResult
     */
    protected void setShopListData(List<GoodsSearchBean.ProductList> searchResult) {
    }

    /**
     * 是否超出范围
     *
     * @return
     */
    protected boolean isOutDistance() {
        return shopState == 2;
    }

    private CenterGuiGePop centerGuiGePop;

    private List<GuiGeBean> guiGeBeans = new ArrayList<>();
    private Map<String, String> guiGeMap = new HashMap<>();//各个规格对应的mapid
    private List<String> mpIdList = new ArrayList<>();//多规格时 所有mpId
    private Map<String, GuiGePriceBean> mpIdMap = new HashMap<>();//多规格时 所有mpId对应的价格和库存

    /**
     * 获取对应规格的id
     */
    @SuppressLint("CheckResult")
    public void getGuiGeMapId(GoodsSearchBean.ProductList productList) {
        productList.setTempMpId("");
        guiGeMap.clear();
        guiGeBeans.clear();
        mpIdList.clear();
        mpIdMap.clear();
        priceForMpId.clear();
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", 2100001);
        options.put("storeId", mShopId);
        options.put("platformId", "1");
        options.put("mpId", productList.getMpId());

        RetrofitClient.getInstance()
                .getNewApiService()
                .getGuiGeMapId(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (AttrData datum : result.getData()) {
                        if (datum != null && datum.serialAttrList != null) {
                            mpIdList.add(String.valueOf(datum.mpid));
                            for (AttrBean attrBean : datum.serialAttrList) {
                                if (!isContaint(attrBean)) {
                                    GuiGeBean guiGeBean = new GuiGeBean();
                                    guiGeBean.attNameId = attrBean.attrid;
                                    guiGeBean.attValueId = attrBean.valueId;
                                    guiGeBean.attName = attrBean.attrName;
                                    guiGeBean.attValue = attrBean.valueName;
                                    guiGeBeans.add(guiGeBean);
                                }
                            }
                        }
                    }
                    Collections.sort(guiGeBeans);
                    for (AttrData datum : result.getData()) {
                        if (datum != null) {
//                            Collections.sort(datum.serialAttrList);
                            List<String> key = new ArrayList<>();
                            for (AttrBean attrBean : datum.serialAttrList) {
                                key.add(attrBean.valueId);
//                                key += attrBean.valueId + ",";
                            }
                            guiGeMap.put(TextUtils.join(",", key), String.valueOf(datum.mpid));
                        }
                    }
                    //getPriceList(productList);
                    getPriceListMore(productList,mpIdList);

                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取对应规格的id
     */
    @SuppressLint("CheckResult")
    public void getGuiGeMapDaoJiaId(GoodsSearchBean.ProductList productList) {
        productList.setTempMpId("");
        guiGeMap.clear();
        guiGeBeans.clear();
        mpIdList.clear();
        mpIdMap.clear();
        priceForMpId.clear();
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", 2100001);
        options.put("storeId", mShopId);
        options.put("platformId", "1");
        options.put("mpId", productList.getMpId());

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSerialAttributeProductByParam(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<GuiGeBean> guiGeAttributeBeans = new ArrayList<>();//商品属性规格实体类
                    List<GuiGeBean> guiGeSaleAttriuteBeans = new ArrayList<>();//销售属性规格实体类
                    //组装规格弹窗里recycleview的数据guiGeBeans（商品属性）
                    if(result.getData().attributeProductList != null){
                        for (AttributeProductListAttrData datum : result.getData().attributeProductList) {
                            if (datum != null && datum.getItems() != null) {
                                //mpIdList.add(String.valueOf(datum.mpid));
                                for (AttributeProductListAttrData.Items attrBean : datum.getItems()) {
                                    if(attrBean.getChecked()) {
                                        GuiGeBean guiGeBean = new GuiGeBean();
                                        guiGeBean.attNameId = 0;
                                        guiGeBean.attValueId = "0";
                                        guiGeBean.attName = datum.getAttName();
                                        guiGeBean.attValue = attrBean.getValue();
                                        guiGeAttributeBeans.add(guiGeBean);
                                    }
                                }
                            }
                        }
                    }

                    //组装规格弹窗里recycleview的数据guiGeBeans（销售属性）
                    if(result.getData().saleAttriuteProductList != null){
                        for (AttrData datum : result.getData().saleAttriuteProductList) {
                            if (datum != null && datum.serialAttrList != null) {
                                mpIdList.add(String.valueOf(datum.mpid));
                                for (AttrBean attrBean : datum.serialAttrList) {
                                    if (!isContaintSale(attrBean,guiGeSaleAttriuteBeans)) {
                                        GuiGeBean guiGeBean = new GuiGeBean();
                                        guiGeBean.attNameId = attrBean.attrid;
                                        guiGeBean.attValueId = attrBean.valueId;
                                        guiGeBean.attName = attrBean.attrName;
                                        guiGeBean.attValue = attrBean.valueName;
                                        guiGeSaleAttriuteBeans.add(guiGeBean);
                                    }
                                }
                            }
                        }
                    }
                    //将销售属性进行排序
                    Collections.sort(guiGeSaleAttriuteBeans);
                    guiGeBeans.addAll(guiGeAttributeBeans);
                    guiGeBeans.addAll(guiGeSaleAttriuteBeans);
                    for (AttrData datum : result.getData().saleAttriuteProductList) {
                        if (datum != null) {
//                            Collections.sort(datum.serialAttrList);
                            List<String> key = new ArrayList<>();
                            for (AttrBean attrBean : datum.serialAttrList) {
                                key.add(attrBean.valueId);
//                                key += attrBean.valueId + ",";
                            }
                            guiGeMap.put(TextUtils.join(",", key), String.valueOf(datum.mpid));
                        }
                    }
                    //getPriceList(productList);
                    getPriceListMore(productList,mpIdList);

                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 通过id获取商品详情价格
     */
    @SuppressLint("CheckResult")
    private void getPriceList(GoodsSearchBean.ProductList productList) {
        String itemIdsString = "";
        if(productList != null){
            itemIdsString = productList.getMpId()+"";
        }
        if(StringUtil.isEmpty(itemIdsString)){
            showMoreGuigePop(productList);
            return;
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPriceStockList2(itemIdsString, "2100001", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                        attributeProductPrice = price.getAvailablePrice();
                    }
                    showMoreGuigePop(productList);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    List<String> surplusMpIdList;//剩余商品ID（超过50个商品，分批查价格）
    private boolean isOnlyAttributeProduct;
    private double attributeProductPrice;
    /**
     * 通过id获取商品详情价格(兼容一下超过50的情况)
     */
    @SuppressLint("CheckResult")
    private void getPriceListMore(GoodsSearchBean.ProductList productList,List<String> mpIdList) {
        if (mpIdList.isEmpty()) {
            hideLoading();
            isOnlyAttributeProduct = true;
            getPriceList(productList);
            return;
        }
        final boolean isMoreThan50;
        int size = mpIdList.size();
        List<String> currentMpIdList = new ArrayList<>();
        if(size > 50){
            currentMpIdList = mpIdList.subList(0,50);
            surplusMpIdList = mpIdList.subList(50,mpIdList.size());
            isMoreThan50 = true;
        }else {
            currentMpIdList = mpIdList;
            isMoreThan50 = false;
        }
        String itemIdsString = TextUtils.join(",", currentMpIdList);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPriceStockList2(itemIdsString, "2100001", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                        mpIdMap.put(String.valueOf(price.getMpId()), new GuiGePriceBean(price.getAvailablePrice(), price.getOriginalPrice(), price.getStockNum()));
                        priceForMpId.put(String.valueOf(price.getMpId()), price.getOriginalPrice());
                    }
                    if(isMoreThan50){
                        getPriceListMore(productList,surplusMpIdList);
                    }else {
                        hideLoading();
                        showMoreGuigePop(productList);
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * guiGeBeans中是否已经包含当前规格
     *
     * @param attrBean
     * @return
     */
    private boolean isContaintSale(AttrBean attrBean,List<GuiGeBean> guiGeSaleAttriuteBeans) {
        for (GuiGeBean guiGeBean : guiGeSaleAttriuteBeans) {
            if ((!TextUtils.isEmpty(attrBean.valueId) && attrBean.valueId.equals(guiGeBean.attValueId)) && guiGeBean.attNameId == attrBean.attrid) {
                return true;
            }
        }
        return false;
    }

    /**
     * 是否包含商品
     *
     * @param attrBean
     * @return
     */
    private boolean isContaint(AttrBean attrBean) {
        for (GuiGeBean guiGeBean : guiGeBeans) {
            if ((!TextUtils.isEmpty(attrBean.valueId) && attrBean.valueId.equals(guiGeBean.attValueId)) && guiGeBean.attNameId == attrBean.attrid) {
                return true;
            }
        }
        return false;
    }


    private Map<String, Double> priceForMpId = new HashMap<>();

    String productAttrString;
    /**
     * 显示多规格弹框
     *
     * @param productList
     */
    public void showMoreGuigePop(GoodsSearchBean.ProductList productList) {
        if(centerGuiGePop != null && productList.getMpId() == tempMpId){
            centerGuiGePop.showPopupWindow();
            return;
        }
        centerGuiGePop = new CenterGuiGePop(getContext());
        centerGuiGePop.setOnlyAttributeProduct(isOnlyAttributeProduct);
        if(isOnlyAttributeProduct){
            centerGuiGePop.setOnlyAttributeMpId(productList.getMpId()+"");
            centerGuiGePop.setStockNum(productList.getStockNum());
        }
        if(attributeProductPrice != 0){
            centerGuiGePop.setAttributeProductPrice(attributeProductPrice);
        }
        centerGuiGePop.setListener(new CenterGuiGePop.IAddOrSubGoods() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void popAddCart(List<GuiGeBean> selectBean) {//添加购物车
                if (guiGeMap.isEmpty() && !isOnlyAttributeProduct) {
                    addCart(HomeShopBaseFragment.this, productList, 1);
                } else {
                    List<String> keys = new ArrayList<>();
                    List<String> saleValues =new ArrayList<>();
                    List<String> checkProductAttr =new ArrayList<>();
                    for (GuiGeBean guiGeBean : selectBean) {
                        keys.add(guiGeBean.attValueId);
                        if(!"0".equals(guiGeBean.attValueId)){
                            saleValues.add(guiGeBean.attValueId);
                        }else {
                            checkProductAttr.add(guiGeBean.attValue);
                        }
                    }
                    if(checkProductAttr.size() > 0) {
                        Collections.sort(checkProductAttr);
                        productAttrString = String.join(",", checkProductAttr);
                    }
                    String mpKey = getMpKey(saleValues);
                    if (guiGeMap.containsKey(mpKey)) {
                        productList.setTempMpId(guiGeMap.get(mpKey));
                        addCart(HomeShopBaseFragment.this, productList, 1);
                    } else {
                        addCart(HomeShopBaseFragment.this, productList, 1);
                    }
                }
            }

            // 删除商品
            @Override
            public void popRemoveCart(List<GuiGeBean> selectBean, String itemIds) {
                deleteGoodsItem(itemIds);
            }

            /**
             * 增加商品数量
             */
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void updateCartNum(List<GuiGeBean> selectBean, CartListBean.ProductList cart, int num) {
                List<String> checkProductAttr =new ArrayList<>();
                for (GuiGeBean guiGeBean : selectBean) {
                    if("0".equals(guiGeBean.attValueId)){
                        checkProductAttr.add(guiGeBean.attValue);
                    }
                }
                if(checkProductAttr.size() > 0) {
                    Collections.sort(checkProductAttr);
                    productAttrString = String.join(",", checkProductAttr);
                }
                updateGoodsCount(cart.getItemId(), cart.getMpId(), num);
            }

            @Override
            public void guigeChange(String key) {
                if (null != centerGuiGePop) centerGuiGePop.updateData(key);
            }
        });
        centerGuiGePop.setData(productList.getName(), guiGeBeans, cartList, guiGeMap, priceForMpId, productList.getPrice(), mpIdMap);
        centerGuiGePop.setGuiGeInfo(mpIdMap);
        centerGuiGePop.showPopupWindow();
        centerGuiGePop.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                HomeShopBaseFragment.this.productList = null;
            }
        });
        tempMpId = productList.getMpId();
    }

    /**
     * 各个规格对应的mapid
     *
     * @param keys
     * @return
     */
    @NotNull
    private String getMpKey(List<String> keys) {
        Iterator<String> iterator = guiGeMap.keySet().iterator();
        String mpKey = "";
        while (iterator.hasNext()) {
            String mapKey = iterator.next();
            String[] split = mapKey.split(",");
            boolean isEqual = true;
            if (split.length == keys.size()) {
                for (String s : split) {
                    if (!keys.contains(s)) {
                        isEqual = false;
                        break;
                    }
                }
            }
            if (isEqual) {
                mpKey = mapKey;
            }
        }
        return mpKey;
    }

    /**
     * 增加商品数量
     */
    @SuppressLint("CheckResult")
    public void updateGoodsCount(String itemId, long mpId, int count) {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("itemId", itemId);
        /*if(!StringUtil.isEmpty(productAttrString)){
            options.put("checkProductAttr", productAttrString);
            productAttrString = "";
        }*/
        options.put("mpId", mpId);
        options.put("num", count);

        RetrofitClient.getInstance()
                .getNewApiService()
                .editItemNum(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(o -> {
                    hideLoading();
                    if (o.getCode() == 0) {
                        if (null == cartList) {//购物车为空，一件商品没有
                            ToastUtil.alertCenter(getContext(), "加入购物车成功");
                        } else {
                            CartListBean.ProductList result = null;
                            for (CartListBean.ProductList item : cartList) {
                                if (item.getMpId() == mpId) {
                                    result = item;
                                    break;
                                }
                            }
                            if (null == result) {//购物车中没有这个商品
                                ToastUtil.alertCenter(getContext(), "加入购物车成功");
                            } else {
                                if (result.getNum() < count) {//购物车中商品数量少
                                    ToastUtil.alertCenter(getContext(), "加入购物车成功");
                                }
                            }
                        }
                        //getShopcarInfo();
                        //用EventBus，店铺页和营销页都能刷新
                        EventBus.getDefault().post(new RefreshCartInfo());
                    } else {
                        ToastUtil.alertCenter(getContext(), o.getMessage());
                        getShopcarInfo();
                    }

                }, throwable -> {
                    hideLoading();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                    // 修改失败重置数据
                });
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
