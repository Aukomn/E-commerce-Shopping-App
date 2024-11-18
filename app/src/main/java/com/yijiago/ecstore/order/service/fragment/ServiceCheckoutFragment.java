package com.yijiago.ecstore.order.service.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.event.OrderCouponSelectEvent;
import com.yijiago.ecstore.order.fragment.CheckoutBaseFragment;
import com.yijiago.ecstore.order.layout.BottomSubmitLayout;
import com.yijiago.ecstore.order.layout.CouponLayout;
import com.yijiago.ecstore.order.layout.GoodsTotalLayout;
import com.yijiago.ecstore.order.layout.NewComersLayout;
import com.yijiago.ecstore.order.layout.PromotionLayout;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.platform.goods.bean.ServiceBean;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TagHelper;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.business.BuyWidget;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.internal.functions.Functions;
import io.reactivex.plugins.RxJavaPlugins;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 服务类订单确认页
 * 页面接口：
 * 1、初始化掉调用接口：api/checkout/initOrder
 * 2、刷新页面数据接口：api/checkout/showOrder  注意：该接口在处理事件，例如保持，切换等接口后台都需要调用一次刷新数据
 * 3、商品保障信息 back-product-web2/extra/merchantProduct/listMerchantProductSecuritiesByMpIds.do
 *
 * 页面方法：
 * 1、bindGoods()处理绑定页面数据
 */
@SuppressLint("CheckResult")
public class ServiceCheckoutFragment extends CheckoutBaseFragment {
    @BindView(R.id.ll_container)
    LinearLayout llContainer;

    @BindView(R.id.rv_shop_list)
    RecyclerView rvShopList;

    //商品总额
    @BindView(R.id.gtl_goods_total)
    GoodsTotalLayout gtlGoodsTotal;

    //优惠券
    @BindView(R.id.cl_coupon)
    CouponLayout clCoupons;

    //新人立减
    @BindView(R.id.ncl_new_comers)
    NewComersLayout nclNewComers;

    //促销优惠
    @BindView(R.id.pl_promotion)
    PromotionLayout plPromotion;

    @BindView(R.id.tv_choice_mobile)
    TextView tvChoiceMobile;

    //底部价格和提交
    @BindView(R.id.bsl_submit)
    BottomSubmitLayout bslSubmit;

    @BindView(R.id.empty_view)
    View emptyView;

    private ShopListAdapter mShopListAdapter;
    private String mobile;
    private List<String> cartIds;

    /**
     * 保存商品规格
     */
    private Map<Long, List<ServiceBean>> serviceBeanMap = new HashMap<>();

    public static ServiceCheckoutFragment newInstance(ArrayList<String> cartIds) {
        return newInstance(cartIds, "", 0);
    }

    public static ServiceCheckoutFragment newInstance(ArrayList<String> cartIds, String skusVlaue) {
        return newInstance(cartIds, skusVlaue, 0);
    }

    public static ServiceCheckoutFragment newInstance(ArrayList<String> cartIds, String skusVlaue, long communityGrouponId) {
        Bundle bundle = new Bundle();
        bundle.putStringArrayList(EXTRA_CART_IDS, cartIds);
        bundle.putString(EXTRA_CART_SKUS_VALUE, skusVlaue);
        bundle.putLong(EXTRA_GROUPON_ID, communityGrouponId);
        ServiceCheckoutFragment fragment = new ServiceCheckoutFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.service_checkout_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        //注册监听
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        if (getArguments() != null) {
            cartIds = getArguments().getStringArrayList(EXTRA_CART_IDS);
            mSkusVlaue = getArguments().getString(EXTRA_CART_SKUS_VALUE);
            mCommunityGrouponId = getArguments().getLong(EXTRA_GROUPON_ID);
        }

        mShopListAdapter = new ShopListAdapter(null);

        rvShopList.setLayoutManager(new LinearLayoutManager(getContext()));
        rvShopList.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_8)
                .showLastDivider()
                .build());
        rvShopList.setAdapter(mShopListAdapter);

        getServiceStoreInfo(cartIds);
        RxJavaPlugins.setErrorHandler(Functions.emptyConsumer());
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
    }

    @OnClick({R.id.iv_goback, R.id.tv_commit, R.id.ll_choice_coupons, R.id.tv_choice_mobile})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                //返回
                confirmCancelSettlement();
                break;

            case R.id.tv_commit:
                //提交订单
                startPaymentPage();
                break;

            case R.id.ll_choice_coupons:
                //优惠券
                showCouponsListPopup();
                break;

            case R.id.tv_choice_mobile:
                //选择手机号
                startForResult(new ChangeMobileFragment(), 0);
                break;
        }
    }

    /**
     * 获取店铺信息
     * {"itemIds":[],"platformId":3,"areaCode":"360403",
     * "skus":"[{\"mpId\":2107090000004127,\"num\":1,\"isMain\":0}]",
     * "businessType":7,"latitude":29.70548,"longitude":116.00146,"companyId":2100001}
     */
    private void getServiceStoreInfo(List<String> cartIdsList) {
        showLoading();
        Map<String, Object> options = getOptions();
        options.put("itemIds", cartIdsList);
        options.put("businessType", 7);
        options.put("companyId", 2100001);

        //详情页立即购买
        if (!TextUtils.isEmpty(mSkusVlaue)) {
            options.put("skus", mSkusVlaue);
        }

        //联盛团活动促销id
        if (mCommunityGrouponId > 0) {
            options.put("communityGrouponId", mCommunityGrouponId);
        }

        //是否是团长身份
        String captainId = getCaptainId();
        if (!TextUtils.isEmpty(captainId)) {
            options.put("captainId", captainId);
        }

        HttpObserver<CheckoutBean> httpObserver = new HttpObserver<CheckoutBean>(_mActivity) {
            @Override
            public void onSuccess(CheckoutBean checkoutBean) {
                hideLoading();
                bindGoodsInfo(checkoutBean);
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                hideLoading();
                llContainer.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
                confirmCancelCatDialog(code, message);
            }
        };
        //设置网络请求错误不提示toast
        httpObserver.setToastErro(false);
        RetrofitClient.getInstance().getNewApiService()
                .initOrderNew(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(httpObserver);
    }

    /**
     * 刷新订单确认页成功信息
     */
    @Override
    public void refreshOrderSuccess(CheckoutBean checkoutBean) {
        bindGoodsInfo(checkoutBean);
    }

    @Override
    public void setCommitButton(boolean enabled) {
    }

    /**
     * 绑定页面数据
     */
    @SuppressLint("SetTextI18n")
    private void bindGoodsInfo(CheckoutBean checkoutBean) {
        if (checkoutBean == null) {
            return;
        }
        try {
            llContainer.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            this.mCurrentBean = checkoutBean;

            //商品总额
            //gtlGoodsTotal.setGoodsTotalData(checkoutBean);

            //优惠券
            clCoupons.setData(checkoutBean.getAllCoupon());

            //新人立减
            nclNewComers.setNewComersData(checkoutBean.getExpenseList());

            //促销优惠
            plPromotion.setData(checkoutBean);

            //商品列表数据
            mShopListAdapter.setNewData(checkoutBean.getMerchantList());

            //单店铺时把店铺信息传递到支付成功页面
            if (checkoutBean.getMerchantList() != null && checkoutBean.getMerchantList().size() == 1) {
                mMerchantList = checkoutBean.getMerchantList().get(0);
            }

            //底部价格和优惠
            //bslSubmit.setBottomPriceData(checkoutBean);
        } catch (Exception e) {
            e.printStackTrace();
            llContainer.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        }
    }

    /**
     * 物理返回键
     */
    @Override
    public boolean onBackPressedSupport() {
        confirmCancelSettlement();
        return true;
    }

    //优惠券弹框点击确认按钮监听
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onDepositBindSuccessEvent(OrderCouponSelectEvent event) {
        if (event != null) {
            if (couponListDialog != null) {
                couponListDialog.dismiss();
            }
            clCoupons.setSelectCouponStatus(!TextUtils.isEmpty(event.getCouponCode()));
            refreshOrderSureInfo();
        }
    }

    /**
     * 店铺类表的适配器
     */
    class ShopListAdapter extends BaseQuickAdapter<CheckoutBean.MerchantList, BaseViewHolderExt> {

        public ShopListAdapter(@Nullable List<CheckoutBean.MerchantList> data) {
            super(R.layout.service_checkout_shop_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CheckoutBean.MerchantList item) {
            //标签
            if (!TextUtils.isEmpty(item.getIconText())) {
                helper.setText(R.id.tv_icon_text, item.getIconText());
                helper.setGone(R.id.tv_icon_text, true);
                helper.getView(R.id.tv_icon_text).setBackground(TagHelper.getDrawable(item.getBgColor()));
            } else {
                helper.setGone(R.id.tv_icon_text, false);
            }

            //店铺名
            helper.setText(R.id.tv_shop_name, item.getStoreName());

            //金额
            helper.setText(R.id.tv_shop_money_sum, "￥" + item.getAmount());

            //商品数量
            helper.setText(R.id.tv_goods_count, "共" + item.getTotalNum() + "件商品");

            // 处理是否折叠展示
            final GoodsListAdapter goodsListAdapter = new GoodsListAdapter(item.getProductList(), item.getStoreId());
            RecyclerView mGoodsList = helper.getView(R.id.rv_goods_list);
            mGoodsList.setLayoutManager(new LinearLayoutManager(getContext()));
            if (mGoodsList.getItemDecorationCount() == 0) {
                final HorizontalDividerItemDecoration dividerItemDecoration = new HorizontalDividerItemDecoration.Builder(getContext())
                        .sizeResId(R.dimen.dp_1_half)
                        .colorResId(R.color.color_e8e8e8)
                        .build();
                mGoodsList.addItemDecoration(dividerItemDecoration);
            }
            mGoodsList.setAdapter(goodsListAdapter);
        }
    }

    /**
     * 商品列表
     */
    class GoodsListAdapter extends BaseQuickAdapter<CheckoutBean.ProductList, BaseViewHolderExt> {
        private String mStoreId;

        public GoodsListAdapter(@Nullable List<CheckoutBean.ProductList> data, String storeId) {
            super(R.layout.service_checkout_goods_item, data);
            this.mStoreId = storeId;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CheckoutBean.ProductList item) {
            //商品标题
            helper.setText(R.id.tv_goods_title, item.getName());

            //商品图片
            helper.loadImage(R.id.iv_goods_picture, getContext(), item.getPicUrl());

            //商品价格
            helper.setTextFormatPrice(R.id.tv_price, item.getPrice());
            helper.setVisible(R.id.tv_price2, false);

            //商品都买数量
            BuyWidget buyWidget = helper.getView(R.id.ly_buy_widget);

            if(item.getMinPurchaseQty() > 1 && item.getMinPurchaserTurn() == 1){
                buyWidget.setMinPurchaseQty(item.getMinPurchaseQty());
                if(item.getMultiple() == 1){
                    buyWidget.setStep(item.getMinPurchaseQty());
                }
                buyWidget.setBuyMin(item.getMinPurchaseQty());
            }

            buyWidget.setOnChangeValueListener(null);
            if (item.getLimitNum() > 0) {
                buyWidget.setBuyMax(item.getLimitNum());
            } else {
                buyWidget.setBuyMax(item.getStock());
            }
            buyWidget.setCurrentNumber(item.getNum());
            buyWidget.setOnChangeValueListener((value, position) -> {
                String goodsId = "";
                int isMain = 0;
                if (!TextUtils.isEmpty(mSkusVlaue)) {
                    try {
                        JSONArray array = new JSONArray(mSkusVlaue);
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject jsonObject = array.getJSONObject(i);
                            goodsId = jsonObject.getString("mpId");
                            isMain = jsonObject.getInt("isMain");
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
                mSkusVlaue = "[{\"mpId\":" + goodsId + ",\"num\":" + (value <= 0 ? 1 : value) + ",\"isMain\":" + isMain + "}]";
                getServiceStoreInfo(cartIds);
            });
            buyWidget.setOnWarnListener(new BuyWidget.OnSimpleWareListener() {
                @Override
                public void onWarningForInventory(int inventory) {
                    super.onWarningForInventory(inventory);
                    showToast("不能购买更多了");
                }

                @Override
                public void onWarningForBuyMax(int max) {
                    super.onWarningForBuyMax(max);
                    if (item.getLimitNum() > 0) {
                        ToastUtil.alertCenter(mContext, "商品每用户限购" + item.getLimitNum() + "件");
                    } else {
                        ToastUtil.alertCenter(mContext, "商品每用户限购" + item.getStock() + "件");
                    }
                }
            });

            //商品规格
            RecyclerView spRecyclerView = helper.getView(R.id.tv_ser_promise_list);
            SerPromiseItemAdapter adapter = new SerPromiseItemAdapter(null);
            spRecyclerView.setAdapter(adapter);
            if (serviceBeanMap.size() > 0) {
                for (Map.Entry<Long, List<ServiceBean>> entry : serviceBeanMap.entrySet()) {
                    if (entry.getKey() > 0 && entry.getKey() == item.getMpId()) {
                        adapter.setNewData(entry.getValue());
                    }
                }
            } else {
                getGoodsService(adapter, item.getMpId(), mStoreId);
            }
        }

        //获取服务详情
        public void getGoodsService(SerPromiseItemAdapter adapter, long goodsId, String storeId) {
            Map<String, Object> options = new HashMap<>();
            options.put("storeId", storeId);
            options.put("modeType", "1");
            options.put("platformId", "3");
            options.put("companyId", "2100001");
            List<String> goodsList = new ArrayList<>();
            goodsList.add(goodsId + "");
            options.put("mpIds", goodsList);

            RetrofitClient.getInstance().getNewApiService()
                    .getGoodService(options)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        serviceBeanMap.put(goodsId, result.getData());
                        adapter.setNewData(result.getData());
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        }
    }

    /**
     * 商品规格适配器
     */
    class SerPromiseItemAdapter extends BaseQuickAdapter<ServiceBean, BaseViewHolderExt> {
        public SerPromiseItemAdapter(@Nullable List<ServiceBean> data) {
            super(R.layout.service_checkout_promise_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ServiceBean item) {
            helper.loadImage(R.id.iv_promise_logo, getContext(), item.url);
            helper.setText(R.id.tv_promise_desc, item.title);
        }
    }

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        switch (resultCode) {
            case ChangeMobileFragment.RESULT_CODE_CHANGED:
                if (data != null) {
                    mobile = data.getString(ChangeMobileFragment.EXTRA_MOBILE);
                    tvChoiceMobile.setText(StringUtil.getHideMobile(mobile));
                }
                break;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }
}
