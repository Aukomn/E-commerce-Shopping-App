package com.yijiago.ecstore.order.groupbuy.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.bean.AddressInfo;
import com.yijiago.ecstore.address.fragment.AddressEditFragment;
import com.yijiago.ecstore.address.fragment.AddressManagerFragment;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.ErrorCode;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.event.OrderCouponSelectEvent;
import com.yijiago.ecstore.location.LocationManager;
import com.yijiago.ecstore.order.fragment.CheckoutBaseFragment;
import com.yijiago.ecstore.order.groupbuy.bean.MerchantSelfBean;
import com.yijiago.ecstore.order.groupbuy.bean.SearchSelfStationBean;
import com.yijiago.ecstore.order.groupbuy.dialog.SelectShipperPointDialog;
import com.yijiago.ecstore.order.groupbuy.dialog.UpdateShipperInfoDialog;
import com.yijiago.ecstore.order.layout.BottomSubmitLayout;
import com.yijiago.ecstore.order.layout.CouponLayout;
import com.yijiago.ecstore.order.layout.FreightFeeLayout;
import com.yijiago.ecstore.order.layout.FreightFeeTotalLayout;
import com.yijiago.ecstore.order.layout.GoodsTotalLayout;
import com.yijiago.ecstore.order.layout.ImportPersonAgreeLayout;
import com.yijiago.ecstore.order.layout.InvoiceLayout;
import com.yijiago.ecstore.order.layout.NewComersLayout;
import com.yijiago.ecstore.order.layout.PromotionLayout;
import com.yijiago.ecstore.order.layout.ReceiverAddressLayout;
import com.yijiago.ecstore.order.layout.RemarkLayout;
import com.yijiago.ecstore.order.o2ohome.fragment.UserAgreementInfoFragment;
import com.yijiago.ecstore.order.platform.adapter.GoodsListAdapter;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.bean2.OrderCodeBean;
import com.yijiago.ecstore.order.platform.dialog.CouponListDialog;
import com.yijiago.ecstore.order.platform.dialog.IdCardVerifyPopup;
import com.yijiago.ecstore.order.platform.dialog.MakeInvoiceNewDialog;
import com.yijiago.ecstore.order.platform.fragment.PlatformCheckoutFragment;
import com.yijiago.ecstore.order.platform.model.Remark;
import com.yijiago.ecstore.order.platform.model.Trade;
import com.yijiago.ecstore.pay.fragment.PaymentFragment;
import com.yijiago.ecstore.platform.search.helper.LabelHelper;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TagHelper;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.dialog.PrivacyPolicyDialog;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.internal.functions.Functions;
import io.reactivex.plugins.RxJavaPlugins;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : zhuming
 * @version : 1.0
 * @date : 2021/7/26 1:11
 * @description : 联盛团订单确认页
 *
 * 页面接口：
 * 1、初始化掉调用接口：api/checkout/initOrder
 * 2、刷新页面数据接口：api/checkout/showOrder  注意：该接口在处理事件，例如保持，切换等接口后台都需要调用一次刷新数据
 * 3、保存认证用户信息接口：api/checkout/saveReceiver 注意：保存收货地址接口同一个，需要注意的是，参数名不一样
 * 4、保存自提点接口 api/checkout/savePickUpInfo 自提团保存自提地址
 * 5、保存收货地址 api/checkout/saveReceiver 顶部切换收货地址时，需要再次保存收货地址信息
 *
 * 页面方法：
 * 1、onFragmentResult()  处理  1、选择或添加配送地址  2、选择自提地址
 * 2、bindGoods()处理绑定页面数据
 */
@SuppressLint({"SetTextI18n", "CheckResult"})
public class GroupBuyCheckoutFragment extends CheckoutBaseFragment {

    @BindView(R.id.ll_container)
    LinearLayout llContainer;

    @BindView(R.id.ll_pick_info)
    LinearLayout llPickInfo;
    @BindView(R.id.tv_shipper_name)
    TextView tvShipperName;
    @BindView(R.id.tv_shipper_moble)
    TextView tvShipperMoble;
    @BindView(R.id.tv_add_shipper)
    TextView tvAddShipper;
    @BindView(R.id.tv_update_shipper)
    TextView tvUpdateShipper;

    @BindView(R.id.tv_pick_point)
    TextView tvPickPoint;
    @BindView(R.id.tv_pick_point_name)
    TextView tvPickPointName;
    @BindView(R.id.tv_update_pick_point)
    TextView tvUpdatePickPoint;
    @BindView(R.id.tv_pick_point_address)
    TextView tvPickPointAddress;

    //收货地址
    @BindView(R.id.ral_address_info)
    ReceiverAddressLayout ralAddressInfo;

    @BindView(R.id.rv_shop_list)
    RecyclerView rvShopList;

    //商品总额
    @BindView(R.id.gtl_goods_total)
    GoodsTotalLayout gtlGoodsTotal;

    //运费总计
    @BindView(R.id.fftl_freight)
    FreightFeeTotalLayout fftlFreight;

    //优惠券
    @BindView(R.id.cl_coupon)
    CouponLayout clCoupons;

    //促销优惠
    @BindView(R.id.pl_promotion)
    PromotionLayout plPromotion;

    //新人立减
    @BindView(R.id.ncl_new_comers)
    NewComersLayout nclNewComers;

    //发票信息
    @BindView(R.id.il_invoice)
    InvoiceLayout ilInvoice;

    //进口协议
    @BindView(R.id.ipal_agree)
    ImportPersonAgreeLayout ipalAgree;

    //底部价格和提交
    @BindView(R.id.bsl_submit)
    BottomSubmitLayout bslSubmit;

    @BindView(R.id.empty_view)
    View emptyView;

    @BindView(R.id.ll_picking_up_goods_instructions)
    LinearLayout ll_picking_up_goods_instructions;

    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;

    public static final int REQUEST_CODE_ADD_ADDRESS = 10;
    public static final int REQUEST_CODE_CHOICE_SELF_ADDRESS = 18;
    public static final int REQUEST_CODE_SELECT_ADDRESS = 20;
    private ShopListAdapter mShopListAdapter;
    private List<String> cartIds;
    private UpdateShipperInfoDialog shipperInfoDialog;
    private static final String EXTRA_GROUPON_TYPE = "extra_groupon_type";
    public static final String EXTRA_ORDER_TYPE = "orderTradeType";// 订单类型
    /**
     * 团类型
     * 0 自提团 1快递团 2服务团
     */
    private String mGroupType;
    private IdCardVerifyPopup verifyPopup;
    private int mOrderType;

    private MakeInvoiceNewDialog makeInvoicePopup;

    public static GroupBuyCheckoutFragment newInstance(ArrayList<String> cartIds, long communityGrouponId, int orderType, String groupType) {
        return newInstance(cartIds, 0, "", communityGrouponId, orderType, groupType);
    }

    public static GroupBuyCheckoutFragment newInstance(ArrayList<String> cartIds, int businessType, String skusVlaue, long communityGrouponId, int orderType, String groupType) {
        GroupBuyCheckoutFragment fragment = new GroupBuyCheckoutFragment();
        Bundle bundle = new Bundle();
        bundle.putLong(EXTRA_GROUPON_ID, communityGrouponId);
        bundle.putStringArrayList(EXTRA_CART_IDS, cartIds);
        bundle.putString(EXTRA_CART_SKUS_VALUE, skusVlaue);
        bundle.putInt(EXTRA_BUSINESS_TYPE, businessType);
        bundle.putString(EXTRA_GROUPON_TYPE, groupType);
        bundle.putInt(EXTRA_ORDER_TYPE, orderType);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.group_buy_checkout_fragment;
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
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        _mActivity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        //注册监听
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        RxJavaPlugins.setErrorHandler(Functions.emptyConsumer());
        if (getArguments() != null) {
            cartIds = getArguments().getStringArrayList(EXTRA_CART_IDS);
            mCommunityGrouponId = getArguments().getLong(EXTRA_GROUPON_ID);
            mSkusVlaue = getArguments().getString(EXTRA_CART_SKUS_VALUE);
            mBusinessType = getArguments().getInt(EXTRA_BUSINESS_TYPE);
            mGroupType = getArguments().getString(EXTRA_GROUPON_TYPE);
            mOrderType = getArguments().getInt(EXTRA_ORDER_TYPE, Trade.TYPE_NORMAL);
        }
        initView();
        initRecyclerView();
        getSettlementWithCheckStore(cartIds);
    }

    /**
     * 初始化view
     */
    private void initView() {
        //发票点击
        ilInvoice.setCallBackListener(new InvoiceLayout.InvoiceCallBack() {
            @Override
            public void onClick() {
                //发票信息
                showMakeInvoicePopup();
            }
        });

        ralAddressInfo.setCallBackListener(new ReceiverAddressLayout.AddressCallBack() {
            @Override
            public void onAddAddressClick() {
                //添加收货地址信息
                startForResult(AddressEditFragment.newInstance(null), REQUEST_CODE_ADD_ADDRESS);
            }

            @Override
            public void onUpdateAddressClick(CheckoutBean.Receiver receiver) {
                //修改收货地址信息
                if (receiver != null) {
                    String receiverId = receiver.getReceiverId() + "";
                    startForResult(AddressManagerFragment.newInstance(receiverId), REQUEST_CODE_SELECT_ADDRESS);
                }
            }
        });

        //1: 实物类商家  2: 跨境商家
        ipalAgree.setAgreeData(mOrderType == SysGlobal.OperateType.TYPE_2);
    }

    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        mShopListAdapter = new ShopListAdapter(null);

        rvShopList.setLayoutManager(new LinearLayoutManager(getContext()));
        rvShopList.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_8)
                .showLastDivider()
                .build());
        rvShopList.setAdapter(mShopListAdapter);
    }

    @OnClick({R.id.iv_goback, R.id.tv_add_shipper, R.id.tv_update_shipper, R.id.tv_update_pick_point,
            R.id.ll_choice_coupons, R.id.tv_commit, R.id.user_protocol})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                //返回
                confirmCancelSettlement();
                break;
            case R.id.tv_add_shipper:
                //添加提货人
                showUpdateShipperInfo("", "");
                break;
            case R.id.tv_update_shipper:
                //修改提货人信息
                showUpdateShipperInfo(tvShipperName.getText().toString().trim(), tvShipperMoble.getText().toString().trim());
                break;
            case R.id.tv_update_pick_point:
                //修改自提点信息
                String pid = "";
                if (mCurrentBean != null) {
                    List<CheckoutBean.MerchantList> merchantList = mCurrentBean.getMerchantList();
                    if (merchantList != null && !merchantList.isEmpty()) {
                        List<CheckoutBean.ProductList> productList = merchantList.get(0).getProductList();
                        if (productList != null && !productList.isEmpty()) {
                            pid = productList.get(0).getMpId() + "";
                        }
                    }
                }
                startForResult(SearchSelfStationFragment.newInstance(mCommunityGrouponId+""), REQUEST_CODE_CHOICE_SELF_ADDRESS);
                break;
            case R.id.ll_choice_coupons:
                //选择优惠券
                showCouponsListPopup();
                break;
            case R.id.tv_commit:
                //提交订单
                if(ll_picking_up_goods_instructions.getVisibility() == View.VISIBLE && !cb_item_choice.isChecked()){
                    showPrivacyPolicy();
                    return;
                }
                if (isVerifyCommit()) {
                    startPaymentPage();
                }
                break;
            case R.id.user_protocol:
                start(UserAgreementInfoFragment.newInstance(SysGlobal.EntryType.TYPE_25));
                break;
        }
    }

    /**
     * 验证提交
     */
    private boolean isVerifyCommit() {
        if ("0".equals(mGroupType)) {
            //自提团
            String pickPointName = tvPickPointName.getText().toString().trim();
            String pickPointAddress = tvPickPointAddress.getText().toString().trim();
            if (TextUtils.isEmpty(pickPointName) || TextUtils.isEmpty(pickPointAddress)) {
                ToastUtil.alertCenter(getContext(), "请选择自提地址");
                return false;
            }
            String shipperName = tvShipperName.getText().toString().trim();
            if (TextUtils.isEmpty(shipperName)) {
                ToastUtil.alertCenter(getContext(), "请填写提货人");
                return false;
            }
            String shipperMoble = tvShipperMoble.getText().toString().trim();
            if (TextUtils.isEmpty(shipperMoble)) {
                ToastUtil.alertCenter(getContext(), "请填写手机号");
                return false;
            }
        } else {
            //其他团
            if (ralAddressInfo != null && TextUtils.isEmpty(ralAddressInfo.getReceiverAddress())) {
                ToastUtil.alertCenter(getContext(), "请选择收货地址");
                return false;
            }
        }

        // 判断是否进行身份认证了 >0 表示已认证
        int mIsIdCardVerifyRequired = -1;
        if (mCurrentBean != null && mCurrentBean.getReceiver() != null) {
            String isRealNameAuth = mCurrentBean.getReceiver().getIsRealNameAuth();
            if (!TextUtils.isEmpty(isRealNameAuth) && StringUtil.isNumber(isRealNameAuth)) {
                mIsIdCardVerifyRequired = Integer.parseInt(isRealNameAuth);
            }
        }
        if (mOrderType == SysGlobal.OperateType.TYPE_2 && mIsIdCardVerifyRequired <= 0) {
            //全平台 未认证
            showIdCardVerifyDialog();
            return false;
        }
        return true;
    }

    /**
     * 购物车_结算
     */
    private void getSettlementWithCheckStore(List<String> cartIdsList) {
        showLoading();
        Map<String, Object> options = getOptions();
        options.put("companyId", 2100001);
        options.put("itemIds", cartIdsList);
        //立即购买的标识
        if (mBusinessType > 0) {
            options.put("businessType", mBusinessType);
        }

        //详情页理解购买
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
                bindGoodsInfo(checkoutBean, false);
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                llContainer.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
                hideLoading();
                confirmCancelCatDialog(code, message);
            }
        };
        //设置网络请求错误不提示toast
        httpObserver.setToastErro(false);
        RetrofitClient.getInstance()
                .getNewApiService()
                .initOrderNew(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(httpObserver);
    }

    /**
     * 刷新订单确认页成功信息
     */
    @Override
    public void refreshOrderSuccess(CheckoutBean checkoutBean) {
        bindGoodsInfo(checkoutBean, true);
    }

    @Override
    public void setCommitButton(boolean enabled) {
    }

    /**
     * 绑定商品信息
     */
    private void bindGoodsInfo(CheckoutBean checkoutBean, boolean showOrder) {
        if (checkoutBean == null) {
            return;
        }
        try {
            llContainer.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            mCurrentBean = checkoutBean;

            //mOrderType类型（从购物车进来时，没有这个值，需要重新赋值）
            if (mCurrentBean != null) {
                List<CheckoutBean.MerchantList> merchantList = mCurrentBean.getMerchantList();
                if (merchantList != null && !merchantList.isEmpty()) {
                    CheckoutBean.MerchantList merchant = merchantList.get(0);
                    if (merchant != null) {
                        mOrderType = merchant.getOperateType();
                    }
                }
            }
            //1: 实物类商家  2: 跨境商家
            ipalAgree.setAgreeData(mOrderType == SysGlobal.OperateType.TYPE_2);

            //提货人 和 提货点
            CheckoutBean.Receiver receiver = checkoutBean.getReceiver();
            if (receiver != null) {
                tvAddShipper.setVisibility(View.GONE);
                tvUpdateShipper.setVisibility(View.VISIBLE);
                tvShipperName.setText(receiver.getName());
                tvShipperMoble.setText(receiver.getMobile());
            } else {
                tvAddShipper.setVisibility(View.VISIBLE);
                tvUpdateShipper.setVisibility(View.GONE);
            }

            //统计多少个支持自提
            allShipCount = 0;
            allExpressCount = 0;
            onlyShipCount = 0;
            if (checkoutBean.getMerchantDeliveryModeList() != null && !checkoutBean.getMerchantDeliveryModeList().isEmpty()) {
                List<CheckoutBean.DeliveryModeListBean> merchantDeliveryModeList = checkoutBean.getMerchantDeliveryModeList();
                allExpressCount = merchantDeliveryModeList.size();
                for (CheckoutBean.DeliveryModeListBean modeListBean : merchantDeliveryModeList) {
                    List<CheckoutBean.DeliveryModeListEntity> deliveryModeListEntity = modeListBean.getDeliveryModeList();
                    if (deliveryModeListEntity.size() > 1) {
                        allShipCount++;
                    }
                    if (deliveryModeListEntity.size() == 1) {
                        for (CheckoutBean.DeliveryModeListEntity modeListEntity : deliveryModeListEntity) {
                            if (!TextUtils.isEmpty(modeListEntity.getCode()) && modeListEntity.getCode().contains("24")) {
                                onlyShipCount++;
                            }
                        }
                    }
                    /*for (CheckoutBean.DeliveryModeListEntity modeListEntity : deliveryModeListEntity) {
                        if (!TextUtils.isEmpty(modeListEntity.getCode()) && modeListEntity.getCode().contains("10")) {
                            allExpressCount++;
                        }
                    }*/
                }
            }

            ll_picking_up_goods_instructions.setVisibility("0".equals(mGroupType) ? View.VISIBLE : View.GONE);

            //自提地址信息
            if (checkoutBean.getMerchantList() != null && !checkoutBean.getMerchantList().isEmpty()) {
                CheckoutBean.SelfStation selfStation = checkoutBean.getMerchantList().get(0).getSelfStation();
                StringBuilder builder = new StringBuilder();
                if ("0".equals(mGroupType)) {
                    //自提团
                    llPickInfo.setVisibility(View.VISIBLE);
                    ralAddressInfo.setVisibility(View.GONE);
                    if (selfStation != null && showOrder) {
                        tvPickPointName.setText(selfStation.getOrgName());
                        builder.append(selfStation.getProvince())
                                .append(selfStation.getCity())
                                .append(selfStation.getRegion())
                                .append(selfStation.getDetailAddress());
                    }else {
                        String selfPositionId = CacheUtil.loadPrefsString(App.getInstance(), "self_position_id", "");
                        if(!TextUtils.isEmpty(selfPositionId)){
                            savePickUpInfo(selfPositionId,false);
                        }else {
                            //没有记录的时候，不要取最近的
                            //getSelfStationList();
                        }
                    }
                } else {
                    llPickInfo.setVisibility(View.GONE);
                    if (allExpressCount == selectShipCount + onlyShipCount) {
                        ralAddressInfo.setVisibility(View.GONE);
                    }else {
                        ralAddressInfo.setVisibility(View.VISIBLE);
                    }
                    if (selfStation != null) {
                        tvPickPointName.setText(selfStation.getOrgName());
                        builder.append(selfStation.getProvince())
                                .append(selfStation.getCity())
                                .append(selfStation.getRegion())
                                .append(selfStation.getDetailAddress());
                    }
                }
                if (!TextUtils.isEmpty(builder.toString())) {
                    tvPickPointAddress.setText(builder.toString());
                    tvPickPointAddress.setVisibility(View.VISIBLE);
                } else {
                    tvPickPointAddress.setVisibility(View.GONE);
                }
            }

            //收货地址信息
            ralAddressInfo.setReceiveAddressData(checkoutBean);

            //商品总额
            //gtlGoodsTotal.setGoodsTotalData(checkoutBean);

            //运费总计
            fftlFreight.setFreightTotalData(checkoutBean);

            //优惠券
            clCoupons.setData(checkoutBean.getAllCoupon());

            //优惠劵
            mShopListAdapter.setDeliveryModeList(checkoutBean.getMerchantDeliveryModeList());
            mShopListAdapter.setNewData(checkoutBean.getMerchantList());
            //单店铺时把店铺信息传递到支付成功页面
            if (checkoutBean.getMerchantList() != null && checkoutBean.getMerchantList().size() == 1) {
                mMerchantList = checkoutBean.getMerchantList().get(0);
            }

            //促销优惠
            plPromotion.setData(checkoutBean);

            //新人立减
            nclNewComers.setNewComersData(checkoutBean.getExpenseList());

            //发票信息
            ilInvoice.setInvoiceData(checkoutBean, SysGlobal.OperateType.TYPE_5);

            //底部价格和优惠
            //bslSubmit.setBottomPriceData(checkoutBean);
        } catch (Exception e) {
            e.printStackTrace();
            llContainer.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        }
    }

    private void getSelfStationList() {
        Map<String, Object> map = new HashMap<>();
        map.put("pageNo", 1);
        map.put("pageSize", 11);
        map.put("promotionId", mCommunityGrouponId+"");
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }
        RetrofitClient.getInstance().getNewApiService()
                .getSearchSelfPosition(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    hideLoading();
                    if(searchResult.getSelfStationList() != null && searchResult.getSelfStationList().size() > 0){
                        savePickUpInfo(searchResult.getSelfStationList().get(0).getId()+"",false);
                    }
                }, throwable -> {
                    hideLoading();
                    showToast(throwable.getMessage());
                });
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
     * 显示身份认证弹框
     */
    private void showIdCardVerifyDialog() {
        String name = "";
        if (mCurrentBean != null && mCurrentBean.getReceiver() != null) {
            name = mCurrentBean.getReceiver().getName();
        }
        if (verifyPopup == null) {
            verifyPopup = new IdCardVerifyPopup(this.getActivity());
        }
        if(verifyPopup != null && !StringUtil.isEmpty(name)){
            verifyPopup.setUserName(name);
        }
        verifyPopup.setOnSelectCallBack(new IdCardVerifyPopup.OnSelectCallBack() {
            @Override
            public void onTakePhoto(Uri photoFile) {
                doTakePhoto(photoFile);
            }

            @Override
            public void onChoicePhoto() {
                doChoicePhoto();
            }

            @Override
            public void onVerifySuccess() {
                ToastUtil.alertCenter(_mActivity, "完成实名认证成功");
                //认证成功
                if (mCurrentBean != null && mCurrentBean.getReceiver() != null) {
                    long receiverId = mCurrentBean.getReceiver().getReceiverId();
                    saveReceiveAddress(receiverId);
                }
            }
        });

        if (!verifyPopup.isShowing()) {
            //显示窗口 设置layout在PopupWindow中显示的位置
            verifyPopup.showAtLocation(llContainer, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
        }
    }

    /**
     * 调起相机开始拍照
     */
    private void doTakePhoto(Uri photoUri) {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getContext().getPackageManager()) != null) {
            if (photoUri == null) {
                return;
            }
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
            startActivityForResult(takePictureIntent, IdCardVerifyPopup.REQUEST_CODE_TAKE_PHOTO);
        }
    }

    /**
     * 开始选择图片
     */
    private void doChoicePhoto() {
        final Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, IdCardVerifyPopup.REQUEST_CODE_CHOICE_PHOTO);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (verifyPopup != null) {
            verifyPopup.onActivityResult(requestCode, resultCode, data);
        }
    }

    /**
     * 显示修改提货人信息
     */
    private void showUpdateShipperInfo(String name, String mobile) {
        if (shipperInfoDialog == null) {
            shipperInfoDialog = new UpdateShipperInfoDialog(getContext());
        }
        shipperInfoDialog.setData(name, mobile);
        shipperInfoDialog.setUpdateCallBack(new UpdateShipperInfoDialog.UpdateCallBack() {
            @Override
            public void onCallBack(String name, String mobile) {
                if (!TextUtils.isEmpty(name)) {
                    tvShipperName.setText(name);
                }
                if (!TextUtils.isEmpty(mobile)) {
                    tvShipperMoble.setText(mobile);
                }
                refreshOrderSureInfo();
            }
        });
        if (!shipperInfoDialog.isShowing()) {
            shipperInfoDialog.show();
        }
    }

    /**
     * 显示开发票信息弹框
     */
    private void showMakeInvoicePopup() {
        if (makeInvoicePopup == null) {
            if (mCurrentBean == null) {
                return;
            }
            makeInvoicePopup = new MakeInvoiceNewDialog(getContext(), this, mCurrentBean.getOrderInvoice());
            makeInvoicePopup.setWithConfirmClick(new MakeInvoiceNewDialog.WithConfirmClick() {
                @Override
                public void onCallBack() {
                    refreshOrderSureInfo();
                }
            });
            _mActivity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
        if (makeInvoicePopup != null && !makeInvoicePopup.isShowing()) {
            makeInvoicePopup.show();
        }
    }

    /**
     * 选择自提的数量
     */
    private int selectShipCount = 0;
    /**
     * 全部快递的数量
     */
    private int allExpressCount = 0;
    /**
     * 全部支持自提的数量
     */
    private int allShipCount = 0;
    /**
     * 仅自提
     */
    private int onlyShipCount = 0;
    /**
     * 自提地址id
     */
    private HashMap<Integer, Integer> selfPositionIdMap = new HashMap<>();

    class ShopListAdapter extends BaseQuickAdapter<CheckoutBean.MerchantList, BaseViewHolderExt> {

        //配送方式
        private List<CheckoutBean.DeliveryModeListBean> deliveryModeList;
        /**
         * 选择自提点地址弹框
         */
        private SelectShipperPointDialog shipperPointDialog;

        public ShopListAdapter(@Nullable List<CheckoutBean.MerchantList> data) {
            super(R.layout.group_buy_checkout_list_item, data);
        }

        public void setDeliveryModeList(List<CheckoutBean.DeliveryModeListBean> deliveryModeList) {
            this.deliveryModeList = deliveryModeList;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CheckoutBean.MerchantList item) {
            int position = helper.getLayoutPosition();
            if (deliveryModeList != null) {
                for (CheckoutBean.DeliveryModeListBean modeListBean : deliveryModeList) {
                    if (Integer.parseInt(modeListBean.getId()) == item.getId()) {
                        List<CheckoutBean.DeliveryModeListEntity> deliveryModeList = modeListBean.getDeliveryModeList();
                        if (deliveryModeList != null && deliveryModeList.size() > 1) {
                            helper.setVisible(R.id.rg_delivery_choice, true);
                            helper.setGone(R.id.tv_delivery, false);

                        } else if (deliveryModeList != null && deliveryModeList.size() > 0) {
                            helper.setVisible(R.id.rg_delivery_choice, false);
                            if (!TextUtils.isEmpty(deliveryModeList.get(0).getCode()) && deliveryModeList.get(0).getCode().contains("24")) {
                                helper.setGone(R.id.ly_delivery, false);
                            }else {
                                helper.setText(R.id.tv_delivery, deliveryModeList.get(0).getName());
                                helper.setVisible(R.id.tv_delivery, true);
                            }
                            if("快递物流".equals(deliveryModeList.get(0).getName())){
                            }else if("到店自提".equals(deliveryModeList.get(0).getName())){
                                helper.setGone(R.id.ly_shop_address, true);
                                helper.setGone(R.id.ffl_freight, false);
                                if (item.getSelfStation() != null) {
                                    helper.setText(R.id.tv_ziti_point, "自提点：" + item.getSelfStation().getOrgName());
                                    helper.setText(R.id.tv_ziti_shop_address, "自提地址：" + item.getSelfStation().getDetailAddress());
                                }
                            }
                        }
                    }
                }
            }

            //配送方式
            RadioGroup mExpressChoiceRG = helper.getView(R.id.rg_delivery_choice);
            mExpressChoiceRG.setOnCheckedChangeListener((group, checkedId) -> {
                //更改配送方式
                switch (checkedId) {
                    case R.id.rb_delivery_express:
                        selectShipCount--;
                        //普通快递
                        saveDeliveryMode(item.getId(), 0);
                        helper.setGone(R.id.ly_shop_address, false);
                        helper.setGone(R.id.ll_freight, true);
                        if (mOrderType == Trade.TYPE_NORMAL || mOrderType == Trade.TYPE_MARKETS) {
                            //判断是否有未选择自提时，显示顶部的提货地址
                            if (allExpressCount > allShipCount) {
                                ralAddressInfo.setVisibility(View.VISIBLE);
                                return;
                            }
                            if (allShipCount > 0 && selectShipCount >= 0 && allShipCount != selectShipCount) {
                                ralAddressInfo.setVisibility(View.VISIBLE);
                            }
                        }
                        break;
                    case R.id.rb_delivery_freedom:
                        selectShipCount++;
                        //到店自提
                        saveDeliveryMode(item.getId(), 1);
                        helper.setGone(R.id.ly_shop_address, true);
                        helper.setGone(R.id.ll_freight, false);
                        getSettlementWithCheckStore(item.getId(), item.getStoreId(), helper.getView(R.id.tv_ziti_point), helper.getView(R.id.tv_ziti_shop_address), position);
                        if (mOrderType == Trade.TYPE_NORMAL || mOrderType == Trade.TYPE_MARKETS) {
                            //判断都选择了自提时，隐藏顶部的提货地址
                            if (allExpressCount > allShipCount) {
                                ralAddressInfo.setVisibility(View.VISIBLE);
                                return;
                            }
                            if (allShipCount > 0 && selectShipCount > 0 && allShipCount == selectShipCount) {
                                ralAddressInfo.setVisibility(View.GONE);
                            }
                        }
                        break;
                }
            });

            //切换自提地址
            helper.setOnClickListener(R.id.tv_ziti_point_switch, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    showShipperPoint(helper, item.getId(), item.getStoreId(), position);
                }
            });



            //标签
            if (!TextUtils.isEmpty(item.getIconText())) {
                TextView view = helper.getView(R.id.tv_store_type);
                view.setBackground(TagHelper.getDrawable(item.getBgColor()));
                helper.setText(R.id.tv_store_type, item.getIconText());
                helper.setGone(R.id.tv_store_type, true);
            } else {
                helper.setGone(R.id.tv_store_type, false);
            }

            //店铺名
            if (!TextUtils.isEmpty(item.getMerchantName())) {
                helper.setText(R.id.tv_shop_name, item.getStoreName());
                helper.setVisible(R.id.tv_shop_name, true);
            } else {
                helper.setVisible(R.id.tv_shop_name, false);
            }

            //商品列表
            final GoodsListAdapter goodsListAdapter = new GoodsListAdapter(GroupBuyCheckoutFragment.this.getContext(), item.getProductList());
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

            //运费

            //自提团运费隐藏
            if ("0".equals(mGroupType)) {
                FreightFeeLayout freightFeeLayout = helper.getView(R.id.ffl_freight);
                freightFeeLayout.setFreightData(item);
                freightFeeLayout.setVisibility(View.GONE);
            }else {
                FreightFeeLayout freightFeeLayout = helper.getView(R.id.ffl_freight);
                freightFeeLayout.setFreightData(item);

            }


            //订单备注
            RemarkLayout remarkLayout = helper.getView(R.id.rl_remark);
            remarkLayout.setRemarkData(item);
            remarkLayout.setCallBackListener(new RemarkLayout.RemarkCallBack() {
                @Override
                public void onCallBack() {
                    refreshOrderSureInfo();
                }
            });
        }

        /**
         * 显示选择字体地址弹框
         */
        private void showShipperPoint(BaseViewHolderExt helper, int id, String storeId, int position) {
            int selfPositionId = 0;
            if (selfPositionIdMap != null && selfPositionIdMap.containsKey(position)) {
                Integer integer = selfPositionIdMap.get(position);
                selfPositionId = integer != null ? integer.intValue() : 0;
            }
            shipperPointDialog = new SelectShipperPointDialog(getContext(), storeId, selfPositionId);
            shipperPointDialog.setOrderId(id);
            shipperPointDialog.setUpdateCallBack(new SelectShipperPointDialog.UpdateCallBack() {
                @Override
                public void onCallBack(MerchantSelfBean selfStation) {
                    selfPositionIdMap.put(position, selfStation.getSelfPositionId());
                    if (selfStation != null) {
                        helper.setText(R.id.tv_ziti_point, "自提点：" + selfStation.getPositionName());
                        helper.setText(R.id.tv_ziti_shop_address, "自提地址：" + selfStation.getPositionAddress());
                    }
                }
            });
            if (!shipperPointDialog.isShowing()) {
                shipperPointDialog.show();
            }
        }

        /**
         * 保存送货模式
         */
        private void saveDeliveryMode(long itemId, int position) {
            String code = "";
            String id = "";
            long storeId = 0;
            if (deliveryModeList != null) {
                for (CheckoutBean.DeliveryModeListBean modeListBean : deliveryModeList) {
                    if (Integer.parseInt(modeListBean.getId()) == itemId) {
                        id = modeListBean.getId();
                        storeId = modeListBean.getStoreId();
                        List<CheckoutBean.DeliveryModeListEntity> deliveryModeList = modeListBean.getDeliveryModeList();
                        if (deliveryModeList != null && position < deliveryModeList.size()) {
                            code = deliveryModeList.get(position).getCode();
                        }
                        break;
                    }
                }
            }
            Map<String, Object> options = new HashMap<>();
            ShareInfo info = ShareInfo.getInstance();
            options.put("areaCode", info.getAreaCode());
            options.put("platformId", "3");
            if (!TextUtils.isEmpty(id)) {
                options.put("id", id);
            }
            if (!TextUtils.isEmpty(code)) {
                options.put("deliveryModeCodeChecked", code);
            }
            if (storeId > 0) {
                options.put("storeId", storeId);
            }
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .saveDeliveryMode(options)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(jsonObject -> {
                        refreshOrderSureInfo(false);
                    }, throwable -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        Timber.e(throwable, throwable.getMessage());
                        ToastUtil.alertCenter(getContext(), throwable.getMessage());
                    });
        }

        /**
         * 获取自提点列表
         */
        private void getSettlementWithCheckStore(int id, String storeId, TextView view, TextView helperView, int position) {
            if (TextUtils.isEmpty(storeId)) {
                return;
            }
            DialogUtil.showLoadingDialog(getContext());
            Map<String, Object> options = new HashMap<>();
            options.put("storeId", storeId);
            RetrofitClient.getInstance().getNewApiService()
                    .getMerchantSelfPosition(options)
                    .map(new ResultCodeTransformFunction<>())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(selfBeanList -> {
                        if (selfBeanList != null && selfBeanList.size() > 0) {
                            MerchantSelfBean merchantSelfBean = selfBeanList.get(0);
                            if (merchantSelfBean != null) {
                                selfPositionIdMap.put(position, merchantSelfBean.getSelfPositionId());
                                view.setText("自提点：" + merchantSelfBean.getPositionName());
                                helperView.setText("自提地址：" + merchantSelfBean.getPositionAddress());
                                savePickUpInfo(id, merchantSelfBean.getSelfPositionId());
                            }
                        } else {
                            ToastUtil.alert(getContext(), "查询不到当前的自提点");
                        }
                    }, throwable -> {
                    });
        }
    }

    @Override
    public boolean onBackPressedSupport() {
        confirmCancelSettlement();
        return true;
    }

    /**
     * 保存自提点信息
     */
    @SuppressLint("SuspiciousIndentation")
    private void savePickUpInfo(String selfPositionId,boolean isSave) {
        if(isSave)
        CacheUtil.savePrefs(App.getInstance(), "self_position_id", selfPositionId);
        Map<String, Object> options = new HashMap<>();
        options.put("pickupAddressId", selfPositionId);
        RetrofitClient.getInstance().getNewApiService()
                .savePickUpInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(selfBeanList -> {
                    if(selfBeanList.getCode() == 0){
                        refreshOrderSureInfo();
                    }else {
                        //CacheUtil.removePrefs(App.getInstance(), "self_position_id");
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 快递团保存自提点信息
     */
    private void savePickUpInfo(int id, int selfPositionId) {
        Map<String, Object> options = new HashMap<>();
        options.put("pickupAddressId", selfPositionId+"");
        options.put("id", id);
        RetrofitClient.getInstance().getNewApiService()
                .savePickUpInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(selfBeanList -> {
                    if(selfBeanList.getCode() == 0){
                        refreshOrderSureInfo();
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 保存收货地址 和 保存用户认证信息
     */
    @SuppressLint("CheckResult")
    private void saveReceiveAddress(long receiverId) {
        Map<String, Object> options = new HashMap<>();
        options.put("platformId", SysGlobal.PLATFORM_3);
        options.put("receiverId", receiverId);
        RetrofitClient.getInstance().getNewApiService()
                .saveReceiveAddressTime(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(selfBeanList -> {
                    //刷新页面数据  没有给收货地址数据
                    refreshOrderSureInfo();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CODE_SELECT_ADDRESS:
                    //选择收货地址信息
                    refreshOrderSureInfo();
                    break;

                case REQUEST_CODE_ADD_ADDRESS:
                    //添加收货地址信息
                    AddressInfo addressInfo = data.getParcelable(AddressEditFragment.EDIT_ADDRESS_INFO);
                    if (addressInfo != null) {
                        saveReceiveAddress(addressInfo.receiverId);
                    }
                    break;

                case REQUEST_CODE_CHOICE_SELF_ADDRESS:
                    //修改自提地址
                    if (data == null) {
                        return;
                    }
                    //保持自提地址信息
                    SearchSelfStationBean.SelfStationItem item = data.getParcelable(SearchSelfStationFragment.EDIT_SELF_ADDRESS_INFO);
                    if (item != null) {
                        savePickUpInfo(item.getId() + "",true);
                    }
                    break;
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    public void showPrivacyPolicy(){
        PrivacyPolicyDialog dialog = new PrivacyPolicyDialog(_mActivity, R.layout.ziti_privacy_dialog);
        dialog.setTitle("为了更好的使用服务，下单前请阅读并同意以下协议");
        dialog.setMessage("《沃尔玛自提团用户服务协议》");
        dialog.setPositive("同意并继续");
        dialog.setNegtive("不同意");
        dialog.setOnClickBottomListener(new PrivacyPolicyDialog.OnClickBottomListener() {
            @Override
            public void onPositiveClick() {
                dialog.dismiss();
                cb_item_choice.setChecked(true);
                if (isVerifyCommit()) {
                    startPaymentPage();
                }
            }

            @Override
            public void onNegtiveClick() {
                dialog.dismiss();
            }

            @Override
            public void onCounterClick() {
                dialog.dismiss();
                start(UserAgreementInfoFragment.newInstance(SysGlobal.EntryType.TYPE_25));
            }
        });
        dialog.show();
    }
}
