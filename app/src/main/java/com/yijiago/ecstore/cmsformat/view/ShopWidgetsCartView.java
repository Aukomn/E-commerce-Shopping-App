package com.yijiago.ecstore.cmsformat.view;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Build;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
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
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.ShopCouponsAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.HomeShopCouponsTagsBean;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopAllCateFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopBaseFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.NewHomeShopAllCateFragment;
import com.yijiago.ecstore.order.o2ohome.fragment.HomeCheckoutFragment;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.adapter.GoodsItemAdapter;
import com.yijiago.ecstore.platform.goods.bean.AttrBean;
import com.yijiago.ecstore.platform.goods.bean.AttrData;
import com.yijiago.ecstore.platform.goods.bean.AttributeProductListAttrData;
import com.yijiago.ecstore.platform.goods.bean.ConnectBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGePriceBean;
import com.yijiago.ecstore.platform.goods.event.RefreshCartInfo;
import com.yijiago.ecstore.platform.goods.view.CenterGuiGePop;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.popup.QuickNavPopup;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.BadgeValueTextView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

/**
 * @author : lichao
 * @version : 1.0
 * @date : 2021/9/27
 * @description : 店铺营销页底部购物车
 */
public class ShopWidgetsCartView extends FrameLayout {
    private BaseFragment mFragment;

    private TextView confirm, mTvCouponsMoney;
    private ImageView shopcard;
    private BadgeValueTextView count;
    private TextView price;
    private TextView price_before;              // 总金额(优惠前)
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
    private boolean hasPromotionTags;

    OnBusinessListener onBusinessListener;

    public ShopWidgetsCartView(Context context,BaseFragment mFragment) {
        super(context);
        this.mFragment = mFragment;
        //init(context);
    }

    public ShopWidgetsCartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        //init(context);
    }

    public ShopWidgetsCartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        //init(context);
    }

    public void setFragment(BaseFragment fragment) {
        mFragment = fragment;
        adapter.setFragment(fragment);
    }

    public void setShopId(String mShopId) {
        this.mShopId = mShopId;
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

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
        adapter = new GoodsItemAdapter(null, mFragment);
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
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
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
     * 接口请求 - 购物车列表
     */
    @SuppressLint("CheckResult")
    public void getShopcarInfo() {
        if(StringUtil.isEmpty(mShopId)){
            return;
        }
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", "130302");
        options.put("v", "1.2");
        options.put("platformId", "3");
        options.put("companyId", "2100001");
        options.put("receiverId", "");
        options.put("storeId", mShopId);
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
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    setCartData(result);
                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取页面数据
     */
    public void getShopInfo() {
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mShopId);
        RetrofitClient.getInstance().getNewApiService()
                .getStoreHome(option)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    setPeiSongInfo(restut.getData());
                    onBusinessListener.onBusinessReturn(restut.getData());
                }, throwable -> {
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
                checkStoreTime(mShopId);
                break;
        }
        minPrice = data.getMinPrice();
        distributionPrice = data.getDistributionPrice();
        if (0.0d == minPrice) {
            confirm.setText("0元起送");
        } else {
            confirm.setText(minPrice + "起送");
        }
        if (data.getDistributionPrice() > 0) {
            if(!hasPromotionTags) {
                fee.setText("配送费¥" + data.getDistributionPrice());
            }
        } else {
            if(!hasPromotionTags) {
                fee.setText("免配送费");
            }
        }
    }

    /**
     * 查询店铺营销标签
     */
    public void queryStorePromotionTags() {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryStorePromotionTags(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    setStorePromotionTags(result.getData());
                }, throwable -> {
                });
    }

    /**
     * 设置店铺活动标签
     *
     * @param data
     */
    private void setStorePromotionTags(ArrayList<HomeShopCouponsTagsBean.DataBean> data) {
        if (null != data && data.size() > 0) {
            for(HomeShopCouponsTagsBean.DataBean dataBean : data){
                if(dataBean.getPromType() == 9){
                    setPeiSongForPromotionTags(dataBean.getDescription());
                }
            }
        }
    }

    /**
     * 优先促销标签设置配送费
     */
    protected void setPeiSongForPromotionTags(String description){
        if(!StringUtil.isEmpty(description)){
            fee.setText(description);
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
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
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

    //加载购物车数据
    private void setCartData(CartListBean result) {

        if (result.getMerchantList() == null || result.getMerchantList().size() == 0 || result.getMerchantList().get(0).getSummary() == null) {
            resetCatView();
            if(mFragment instanceof NewHomeShopAllCateFragment){
                ((NewHomeShopAllCateFragment)mFragment).onRestGoodData(null);
            }
            //清除数据，重新加载
            cartList.clear();
            adapter.setNewData(null);
            //onGetCartData(null);
        } else {
            count.setText(result.getMerchantList().get(0).getSummary().getTotalNum() + "");
            price.setVisibility(View.VISIBLE);
            price.setText("¥" + result.getMerchantList().get(0).getSummary().getAmount());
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
                mTvCouponsMoney.setText("已优惠￥" + result.getMerchantList().get(0).getSummary().getDiscount());
            }
            if (distributionPrice <= 0) {
                if(!hasPromotionTags){
                    fee.setText("免配送费");
                }
            } else {
                if(!hasPromotionTags) {
                    fee.setText("配送费￥" + result.getMerchantList().get(0).getSummary().getTotalDeliveryFee());
                }
            }
            if (result.getMerchantList().get(0).getSummary().getBeforeAmount() + result.getMerchantList().get(0).getSummary().getPackagingFee() >= minPrice) {
                confirm.setEnabled(true);
                confirm.setText("去结算");
                confirm.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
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
            if(mFragment instanceof NewHomeShopAllCateFragment){
                ((NewHomeShopAllCateFragment)mFragment).onRestGoodData(cartList);
            }
            //onGetCartData(cartList);
            if(rl_shop_cart_holder.getVisibility() == VISIBLE && adapter != null){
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
        price_before.setVisibility(View.GONE);
        if (0.0d == minPrice) {
            confirm.setText("0元起送");
        } else {
            confirm.setText(minPrice + "起送");
        }

        if (distributionPrice > 0) {
            if(!hasPromotionTags) {
                fee.setText("配送费¥" + distributionPrice);
            }
        } else {
            if(!hasPromotionTags) {
                fee.setText("免配送费");
            }
        }
        count.setVisibility(View.GONE);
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
        mFragment.start(HomeCheckoutFragment.newInstance(itemIds, storeId));
    }

    /**
     * 加入购物车：
     */
    @SuppressLint("CheckResult")
    public void addCart(BaseFragment fragment, GoodsSearchBean.ProductList item) {
        if (!AccountHelper.getInstance().isLogin()) {
            AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                addCart(fragment, item);
            });
            return;
        }
        fragment.showLoading();

        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("num", "1");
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
                        ToastUtil.alert(getContext(), result.getMessage());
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
        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
            if (shopState == 0) return;
            if (data != null) {
                if (data.getTypeOfProduct() == 0) {
                    // 单规格商品直接加入购物车
                    addCart(mFragment, data);
                } else {
                    //getGuiGeMapId(data);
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
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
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

    private CenterGuiGePop centerGuiGePop;

    private List<GuiGeBean> guiGeBeans = new ArrayList<>();
    private Map<String, String> guiGeMap = new HashMap<>();//各个规格对应的mapid
    private List<String> mpIdList = new ArrayList<>();//多规格时 所有mpId
    private Map<String, GuiGePriceBean> mpIdMap = new HashMap<>();//多规格时 所有mpId对应的价格和库存

    private Map<String, Double> priceForMpId = new HashMap<>();

    public void setCenterGuiGePop (CenterGuiGePop centerGuiGePop){
        this.centerGuiGePop = centerGuiGePop;
    }

    /**
     * 多规格加入购物车
     *
     * @param data
     */
    public void addCartGuiGe(GoodsSearchBean.ProductList data) {
        //getGuiGeMapId(data);
        getGuiGeMapDaoJiaId(data);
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
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", 2100001);
        options.put("storeId", mShopId);
        options.put("platformId", "1");
        options.put("mpId", productList.getMpId());

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSerialAttributeProductByParam(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<GuiGeBean> guiGeAttributeBeans = new ArrayList<>();//商品属性规格实体类
                    List<GuiGeBean> guiGeSaleAttriuteBeans = new ArrayList<>();//销售属性规格实体类
                    //组装规格弹窗里recycleview的数据guiGeBeans（商品属性）
                    for (AttributeProductListAttrData datum : result.getData().attributeProductList) {
                        if (datum != null && datum.getItems() != null) {
                            //mpIdList.add(String.valueOf(datum.mpid));
                            for (AttributeProductListAttrData.Items attrBean : datum.getItems()) {
                                GuiGeBean guiGeBean = new GuiGeBean();
                                guiGeBean.attNameId = 0;
                                guiGeBean.attValueId = "0";
                                guiGeBean.attName = datum.getAttName();
                                guiGeBean.attValue = attrBean.getValue();
                                guiGeAttributeBeans.add(guiGeBean);
                            }
                        }
                    }

                    //组装规格弹窗里recycleview的数据guiGeBeans（销售属性）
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
                    getPriceList(productList);

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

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
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", 2100001);
        options.put("storeId", mShopId);
        options.put("platformId", "1");
        options.put("mpId", productList.getMpId());

        RetrofitClient.getInstance()
                .getNewApiService()
                .getGuiGeMapId(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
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
                    getPriceList(productList);

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 通过id获取商品详情价格
     */
    @SuppressLint("CheckResult")
    private void getPriceList(GoodsSearchBean.ProductList productList) {
        if (mpIdList.isEmpty()) return;
        String itemIdsString = TextUtils.join(",", mpIdList);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPriceStockList2(itemIdsString, "2100001", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                        mpIdMap.put(String.valueOf(price.getMpId()), new GuiGePriceBean(price.getAvailablePrice(), price.getOriginalPrice(), price.getStockNum()));
                        priceForMpId.put(String.valueOf(price.getMpId()), price.getOriginalPrice());
                    }
                    showMoreGuigePop(productList);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    String productAttrString;
    /**
     * 显示多规格弹框
     *
     * @param productList
     */
    public void showMoreGuigePop(GoodsSearchBean.ProductList productList) {
        centerGuiGePop = new CenterGuiGePop(getContext());
        centerGuiGePop.setListener(new CenterGuiGePop.IAddOrSubGoods() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void popAddCart(List<GuiGeBean> selectBean) {//添加购物车
                if (guiGeMap.isEmpty()) {
                    addCart(mFragment, productList);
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
                        addCart(mFragment, productList);
                    } else {
                        addCart(mFragment, productList);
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
        centerGuiGePop.setData(productList.getName(), guiGeBeans, cartList, guiGeMap, priceForMpId, productList.getAvailablePrice());
        centerGuiGePop.setGuiGeInfo(mpIdMap);
        centerGuiGePop.showPopupWindow();
        centerGuiGePop.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                //HomeShopBaseFragment.this.productList = null;
            }
        });
    }

    /**
     * 增加商品数量
     */
    @SuppressLint("CheckResult")
    public void updateGoodsCount(String itemId, long mpId, int count) {
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("itemId", itemId);
        options.put("mpId", mpId);
        options.put("num", count);

        RetrofitClient.getInstance()
                .getNewApiService()
                .editItemNum(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(o -> {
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
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                    // 修改失败重置数据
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

    public void setOnOnBusinessListener(OnBusinessListener onBusinessListener) {
        this.onBusinessListener = onBusinessListener;
    }

    public interface OnBusinessListener {
        void onBusinessReturn(ShopDetailBean.DataBean data);
    }

}
