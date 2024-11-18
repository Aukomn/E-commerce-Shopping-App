package com.yijiago.ecstore.order.platform.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.bean.AddressInfo;
import com.yijiago.ecstore.address.bean.AddressListItem;
import com.yijiago.ecstore.address.fragment.AddressEditFragment;
import com.yijiago.ecstore.address.fragment.AddressManagerFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.event.OrderCouponSelectEvent;
import com.yijiago.ecstore.group.fragment.PeriodAllGoodsFragment;
import com.yijiago.ecstore.order.fragment.CheckoutBaseFragment;
import com.yijiago.ecstore.order.groupbuy.bean.MerchantSelfBean;
import com.yijiago.ecstore.order.groupbuy.dialog.SelectShipperPointDialog;
import com.yijiago.ecstore.order.layout.BottomSubmitLayout;
import com.yijiago.ecstore.order.layout.CouponLayout;
import com.yijiago.ecstore.order.layout.FreightFeeLayout;
import com.yijiago.ecstore.order.layout.FreightFeeTotalLayout;
import com.yijiago.ecstore.order.layout.GoodsTotalLayout;
import com.yijiago.ecstore.order.layout.ImportPersonAgreeLayout;
import com.yijiago.ecstore.order.layout.InvoiceLayout;
import com.yijiago.ecstore.order.layout.NewComersLayout;
import com.yijiago.ecstore.order.layout.PromotionLayout;
import com.yijiago.ecstore.order.layout.RemarkLayout;
import com.yijiago.ecstore.order.platform.adapter.GoodsListAdapter;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.dialog.CouponUseExplainDialog;
import com.yijiago.ecstore.order.platform.dialog.IdCardVerifyPopup;
import com.yijiago.ecstore.order.platform.dialog.MakeInvoiceNewDialog;
import com.yijiago.ecstore.order.platform.model.CartModeType;
import com.yijiago.ecstore.order.platform.model.Trade;
import com.yijiago.ecstore.platform.search.helper.LabelHelper;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TagHelper;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;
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
 * @author : ZhuMing
 * @version : 1.0
 * @date : 2021/6/24 0:59
 * @description : 我的订单 ( 订单确认页 ) - 实物 | 跨境购 | 全平台
 *
 * * 页面接口：
 * * 1、初始化掉调用接口：api/checkout/initOrder
 * * 2、刷新页面数据接口：api/checkout/showOrder  注意：该接口在处理事件，例如保持，切换等接口后台都需要调用一次刷新数据
 * * 3、保存认证用户信息接口：api/checkout/saveReceiver 注意：保存收货地址接口同一个
 * * 4、保持配送方式接口：api/checkout/saveDeliveryMode
 * * 5、保存自提点接口 api/checkout/savePickUpInfo 自提团保存自提地址
 * * 6、保存收货地址 api/checkout/saveReceiver 顶部切换收货地址时，需要再次保存收货地址信息
 * *
 * * 页面方法：
 * * 1、onFragmentResult()  处理  1、选择或添加配送地址
 * * 2、bindGoods()处理绑定页面数据
 */
@SuppressLint("CheckResult")
public class PlatformCheckoutFragment extends CheckoutBaseFragment {
    public static final int REQUEST_CODE_ADD_ADDRESS = 10;
    public static final int REQUEST_CODE_SELECT_ADDRESS = 12;
    public static final String EXTRA_CART_MODE = "mode";
    public static final String EXTRA_ORDER_TYPE = "orderTradeType";// 订单类型

    @BindView(R.id.ll_container)
    LinearLayout llContainer;
    @BindView(R.id.ly_address)
    View mAddressLy;
    @BindView(R.id.ly_no_address)
    View mNoAddressLy;
    @BindView(R.id.tv_delivery_name)
    TextView mDeliveryNameTV;
    @BindView(R.id.tv_delivery_mobile)
    TextView mDeliveryMobileTV;
    @BindView(R.id.tv_delivery_address)
    TextView mDeliveryAddressTV;
    @BindView(R.id.rv_shop_list)
    RecyclerView mShopListRV;

    @BindView(R.id.tv_total_amount)
    TextView tvTotalAmount;

    //商品总额
    @BindView(R.id.gtl_goods_total)
    GoodsTotalLayout gtlGoodsTotal;

    //运费总计
    @BindView(R.id.fftl_freight)
    FreightFeeTotalLayout fftlFreight;

    //优惠券
    @BindView(R.id.cl_coupon)
    CouponLayout clCoupon;

    //新人立减
    @BindView(R.id.ncl_new_comers)
    NewComersLayout nclNewComers;

    //促销优惠
    @BindView(R.id.pl_promotion)
    PromotionLayout plPromotion;

    //发票信息
    @BindView(R.id.il_invoice)
    InvoiceLayout ilInvoice;

    //底部价格和提交
    @BindView(R.id.bsl_submit)
    BottomSubmitLayout bslSubmit;

    //空布局
    @BindView(R.id.empty_view)
    View emptyView;

    //进口协议
    @BindView(R.id.ipal_agree)
    ImportPersonAgreeLayout ipalAgree;

    @BindView(R.id.tv_commit)
    TextView tv_commit;

    private ShopListAdapter mShopListAdapter;
    private MakeInvoiceNewDialog makeInvoicePopup;
    private IdCardVerifyPopup verifyPopup;

    private String mMode;
    private int mOrderType;
    private List<String> cartIds;

    /**
     * 选择自提的数量
     */
    private int selectShipCount = 0;
    /**
     * 全部支持自提的数量
     */
    private int allShipCount = 0;

    /**
     * 全部快递的数量
     */
    private int allExpressCount = 0;
    /**
     * 仅自提
     */
    private int onlyShipCount = 0;

    /**
     * 只刷新地址信息
     */
    private boolean isRefreshAddress = false;

    /**
     * 自提地址id
     */
    private HashMap<Integer, Integer> selfPositionIdMap = new HashMap<>();

    private boolean isCouponGoods;//券商品
    public static final String EXTRA_IS_COUPON_GOODS = "is_coupon_goods";
    String receiverId = "";

    public static PlatformCheckoutFragment newInstance(@CartModeType String mode, int orderType, ArrayList<String> cartIds, boolean isCouponGoods) {
        return newInstance(mode, orderType, cartIds, 0, "", 0, isCouponGoods, "");
    }

    public static PlatformCheckoutFragment newInstance(@CartModeType String mode, int orderType, ArrayList<String> cartIds, int businessType, String skusVlaue, boolean isCouponGoods, String receiverId) {
        return newInstance(mode, orderType, cartIds, businessType, skusVlaue, 0, isCouponGoods, receiverId);
    }

    public static PlatformCheckoutFragment newInstance(@CartModeType String mode, int orderType, ArrayList<String> cartIds, int businessType, String skusVlaue, long communityGrouponId, boolean isCouponGoods, String receiverId) {
        PlatformCheckoutFragment fragment = new PlatformCheckoutFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_CART_MODE, mode);
        bundle.putInt(EXTRA_ORDER_TYPE, orderType);
        bundle.putString(EXTRA_CART_SKUS_VALUE, skusVlaue);
        bundle.putString(EXTRA_RECEIVER_ID_TYPE, receiverId);
        bundle.putStringArrayList(EXTRA_CART_IDS, cartIds);
        bundle.putLong(EXTRA_GROUPON_ID, communityGrouponId);
        bundle.putInt(EXTRA_BUSINESS_TYPE, businessType);
        bundle.putBoolean(EXTRA_IS_COUPON_GOODS, isCouponGoods);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.platform_checkout;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .keyboardEnable(true)
                .keyboardMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
                .init();

        if(isShowPopupWindow && !checkAddress()){
            noAddressTips();
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            mMode = getArguments().getString(EXTRA_CART_MODE);
            mOrderType = getArguments().getInt(EXTRA_ORDER_TYPE, Trade.TYPE_NORMAL);
            cartIds = getArguments().getStringArrayList(EXTRA_CART_IDS);
            mCommunityGrouponId = getArguments().getLong(EXTRA_GROUPON_ID);
            mSkusVlaue = getArguments().getString(EXTRA_CART_SKUS_VALUE);
            mBusinessType = getArguments().getInt(EXTRA_BUSINESS_TYPE);
            isCouponGoods = getArguments().getBoolean(EXTRA_IS_COUPON_GOODS);
            receiverId = getArguments().getString(EXTRA_RECEIVER_ID_TYPE);
        }

        //注册监听
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

        initView();
        initRecyclerView();
        RxJavaPlugins.setErrorHandler(Functions.emptyConsumer());
        getSettlementWithCheckStore(cartIds);
    }

    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        mShopListAdapter = new ShopListAdapter(null);

        mShopListRV.setLayoutManager(new LinearLayoutManager(getContext()));
        mShopListRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_8)
                .showFirstDivider()
                .showLastDivider()
                .build());
        mShopListRV.setAdapter(mShopListAdapter);
    }

    /**
     * 初始化view
     */
    private void initView() {
        if (isCouponGoods){
            mAddressLy.setVisibility(View.GONE);
        }
        //发票点击
        ilInvoice.setCallBackListener(new InvoiceLayout.InvoiceCallBack() {
            @Override
            public void onClick() {
                //发票信息
                showMakeInvoicePopup();
            }
        });

        //1: 实物类商家     4: 全平台
        ipalAgree.setAgreeData(mOrderType == Trade.TYPE_OVERSEA);
    }

    @OnClick({R.id.iv_goback, R.id.ly_change_address, R.id.ly_no_address, R.id.tv_commit, R.id.ll_choice_coupons})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                //返回
                confirmCancelSettlement();
                break;
            case R.id.ly_change_address:
                // 选择地址信息  地址管理
                if (mCurrentBean != null) {
                    String receiverId = mCurrentBean.getReceiver().getReceiverId() + "";
                    startForResult(AddressManagerFragment.newInstance(receiverId), REQUEST_CODE_SELECT_ADDRESS);
                }
                break;

            case R.id.ly_no_address:
                //添加收货地址信息
                startForResult(AddressEditFragment.newInstance(null), REQUEST_CODE_ADD_ADDRESS);
                break;

            case R.id.ll_choice_coupons:
                // 优惠券弹框
                showCouponsListPopup();
                break;

            case R.id.tv_commit:
                // 提交订单
                if (!getCommitVerify()) {
                    return;
                }
                startPaymentPage();
                break;
        }
    }

    /**
     * 获取商品信息
     */
    private void getSettlementWithCheckStore(List<String> cartIdsList) {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> options = getOptions();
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
        if (!TextUtils.isEmpty(receiverId)) {
            options.put("receiverId", receiverId);
        }

        HttpObserver<CheckoutBean> httpObserver = new HttpObserver<CheckoutBean>(_mActivity) {
            @Override
            public void onSuccess(CheckoutBean checkoutBean) {
                DialogUtil.dismissYJGLoadingDialog();
                bindGoodsInfo(checkoutBean);
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                emptyView.setVisibility(View.VISIBLE);
                DialogUtil.dismissYJGLoadingDialog();
                confirmCancelCatDialog(code, message);
            }
        };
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
        bindGoodsInfo(checkoutBean);
    }

    @Override
    public void setCommitButton(boolean enabled) {
        tv_commit.setEnabled(enabled);
        tv_commit.setBackgroundResource(enabled ? R.drawable.shape_submit_order : R.drawable.bg_bababa_r20);
    }

    /**
     * 绑定商品信息
     */
    private void bindGoodsInfo(CheckoutBean checkoutBean) {
        if (checkoutBean == null) {
            return;
        }
        try {
            mCurrentBean = checkoutBean;
            llContainer.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);

            //设置地址
            setDeliveryAddress(checkoutBean.getReceiver());
            if (isRefreshAddress) {
                return;
            }
            isRefreshAddress = false;

            //商品总额
            //gtlGoodsTotal.setGoodsTotalData(checkoutBean);

            tvTotalAmount.setText(PriceUtils.formatPrice(checkoutBean.getAmount()));

            //运费总计：
            fftlFreight.setFreightTotalData(checkoutBean);
            fftlFreight.setVisibility(isCouponGoods ? View.GONE : View.VISIBLE);

            //优惠券
            clCoupon.setData(checkoutBean.getAllCoupon());

            //发票信息
            ilInvoice.setInvoiceData(checkoutBean, mOrderType);
            ilInvoice.setVisibility(isCouponGoods ? View.GONE : View.VISIBLE);

            //促销优惠
            if (checkoutBean.getPromotionSavedAmount() > 0) {
                plPromotion.setData(checkoutBean);
                plPromotion.setVisibility(View.VISIBLE);
            } else {
                plPromotion.setVisibility(View.GONE);
            }

            //新人立减
            nclNewComers.setNewComersData(checkoutBean.getExpenseList());

            //底部价格和优惠
            //bslSubmit.setBottomPriceData(checkoutBean);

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

            if (allExpressCount == selectShipCount + onlyShipCount) {
                mAddressLy.setVisibility(View.GONE);
            }else {
                mAddressLy.setVisibility(View.VISIBLE);
            }

            //设置商品列表
            mShopListAdapter.setDeliveryModeList(checkoutBean.getMerchantDeliveryModeList());
            mShopListAdapter.setNewData(checkoutBean.getMerchantList());

            //单店铺时把店铺信息传递到支付成功页面
            if (checkoutBean.getMerchantList() != null && checkoutBean.getMerchantList().size() == 1) {
                mMerchantList = checkoutBean.getMerchantList().get(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
            llContainer.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        }
    }

    /**
     * 设置收货地址信息
     */
    private void setDeliveryAddress(CheckoutBean.Receiver addressVO) {
        if (addressVO == null) {
            noAddressTips();
            return;
        }
        isShowPopupWindow = false;
        if(promptNewPopup != null && promptNewPopup.isShowing()){
            promptNewPopup.dismiss();
        }
        mNoAddressLy.setVisibility(View.GONE);
        mDeliveryNameTV.setText(addressVO.getName());
        mDeliveryAddressTV.setText(addressVO.getDetailAddress());
        mDeliveryMobileTV.setText(addressVO.getMobile());
    }

    PromptNewPopup promptNewPopup;
    private void noAddressTips() {
        isShowPopupWindow = true;
        if(promptNewPopup == null){
            promptNewPopup = new PromptNewPopup(getContext()).setTitle("温馨提示")
                    .setContent("您还没有收货地址，立即前往设置")
                    .setLeftText("取消")
                    .setRightText("去设置")
                    .withLeftClick(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            pop();
                        }
                    })
                    .withRightClick(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            //添加收货地址信息
                            startForResult(AddressEditFragment.newInstance(null), REQUEST_CODE_ADD_ADDRESS);
                        }
                    })
                    .setNewDismiss(false);
        }

        if(!promptNewPopup.isShowing()){
            promptNewPopup.showPopupWindow();
        }
    }

    boolean isShowPopupWindow;
    public boolean checkAddress(){
        if (mAddressLy.getVisibility() == View.VISIBLE) {
            if (mCurrentBean != null && mCurrentBean.getReceiver() != null) {
                CheckoutBean.Receiver receiver = mCurrentBean.getReceiver();
                String address = receiver.getCityName() + "" + receiver.getDetailAddress();
                if (TextUtils.isEmpty(address)) {
                    return false;
                }
            } else {
                return false;
            }
        }
        return true;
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
            clCoupon.setSelectCouponStatus(!TextUtils.isEmpty(event.getCouponCode()));
            refreshOrderSureInfo(true);
        }
    }

    /**
     * 发票信息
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
                    refreshOrderSureInfo(true);
                }
            });
        }
        if (makeInvoicePopup != null && !makeInvoicePopup.isShowing()) {
            makeInvoicePopup.show();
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
                    saveReceiveAddress2(receiverId);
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
        // Ensure that there's a camera activity to handle the intent
        if (takePictureIntent.resolveActivity(getContext().getPackageManager()) != null) {
            // Create the File where the photo should go
            // Continue only if the File was successfully created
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

    /**
     * activity回调
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (verifyPopup != null) {
            verifyPopup.onActivityResult(requestCode, resultCode, data);
        }
    }

    /**
     * 提交前验证
     */
    private boolean getCommitVerify() {
        //验证收货地址
        if (mAddressLy.getVisibility() == View.VISIBLE) {
            if (mCurrentBean != null && mCurrentBean.getReceiver() != null) {
                CheckoutBean.Receiver receiver = mCurrentBean.getReceiver();
                String address = receiver.getCityName() + "" + receiver.getDetailAddress();
                if (TextUtils.isEmpty(address)) {
                    ToastUtil.alertCenter(getContext(), "请新增收货地址");
                    return false;
                }
            } else {
                ToastUtil.alertCenter(getContext(), "请新增收货地址");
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
        if (mOrderType == Trade.TYPE_OVERSEA && mIsIdCardVerifyRequired <= 0) {
            //全平台 未认证
            showIdCardVerifyDialog();
            return false;
        }
        return true;
    }

    /**
     * 保存收货地址
     */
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
                    //isRefreshAddress = true;
                    refreshOrderSureInfo(true);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 保存用户认证信息
     */
    private void saveReceiveAddress2(long receiverId) {
        Map<String, Object> options = new HashMap<>();
        options.put("platformId", SysGlobal.PLATFORM_3);
        options.put("receiverId", receiverId);
        RetrofitClient.getInstance().getNewApiService()
                .saveReceiveAddressTime(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(selfBeanList -> {
                    refreshOrderSureInfo(true);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CODE_ADD_ADDRESS:
                    //添加收货地址信息
                    AddressInfo addressInfo = data.getParcelable(AddressEditFragment.EDIT_ADDRESS_INFO);
                    if (addressInfo != null) {
                        saveReceiveAddress(addressInfo.receiverId);
                    }
                    break;

                case REQUEST_CODE_SELECT_ADDRESS:
                    //选择收货地址信息
                    //isRefreshAddress = true;
                    refreshOrderSureInfo( true);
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

    /**
     * 保存自提点信息
     */
    private void savePickUpInfo(int id, int item) {
        if (item <= 0) {
            return;
        }
        DialogUtil.showLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        options.put("pickupAddressId", item + "");
        options.put("id", id);
        options.put("companyId", "2100001");
        RetrofitClient.getInstance().getNewApiService()
                .savePickUpInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(selfBeanList -> {
                    if(selfBeanList.getCode() == 0){
                        refreshOrderSureInfo();
                    }
                }, throwable -> {
                    ToastUtil.alert(getContext(), throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 商品类表适配器
     */
    class ShopListAdapter extends BaseQuickAdapter<CheckoutBean.MerchantList, BaseViewHolderExt> {

        //配送方式
        private List<CheckoutBean.DeliveryModeListBean> deliveryModeList;
        /**
         * 选择自提点地址弹框
         */
        private SelectShipperPointDialog shipperPointDialog;

        public ShopListAdapter(@Nullable List<CheckoutBean.MerchantList> data) {
            super(R.layout.platform_checkout_shop_item, data);
        }

        public void setDeliveryModeList(List<CheckoutBean.DeliveryModeListBean> deliveryModeList) {
            this.deliveryModeList = deliveryModeList;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CheckoutBean.MerchantList item) {
            //配送方式
            helper.setGone(R.id.ly_delivery_invoice, !isCouponGoods);
            helper.setGone(R.id.rl_division, !isCouponGoods);
            int position = helper.getLayoutPosition();
            if (deliveryModeList != null) {
                for (CheckoutBean.DeliveryModeListBean modeListBean : deliveryModeList) {
                    if (Integer.parseInt(modeListBean.getId()) == item.getId()) {
                        List<CheckoutBean.DeliveryModeListEntity> deliveryModeList = modeListBean.getDeliveryModeList();
                        if (deliveryModeList != null && deliveryModeList.size() > 1) {
                            helper.setVisible(R.id.rg_delivery_choice, true);
                            helper.setGone(R.id.tv_delivery, false);

                        } else if (deliveryModeList != null && deliveryModeList.size() > 0) {
                            helper.setText(R.id.tv_delivery, deliveryModeList.get(0).getName());
                            helper.setVisible(R.id.tv_delivery, true);
                            helper.setVisible(R.id.rg_delivery_choice, false);
                            if("快递物流".equals(deliveryModeList.get(0).getName())){
                            }else if("到店自提".equals(deliveryModeList.get(0).getName())){
                                helper.setGone(R.id.ly_shop_address, true);
                                helper.setGone(R.id.ffl_freight, false);
                                if (item.getSelfStation() != null) {
                                    helper.setText(R.id.tv_ziti_point, "自提点：" + item.getSelfStation().getOrgName());
                                    helper.setText(R.id.tv_ziti_shop_address, "自提地址：" + item.getSelfStation().getDetailAddress());
                                }else {
                                    getSettlementWithCheckStore(item.getId(), item.getStoreId(), helper.getView(R.id.tv_ziti_point), helper.getView(R.id.tv_ziti_shop_address), position);
                                }
                            }
                        }
                    }
                }
            }

            //运费
            FreightFeeLayout feeLayout = helper.getView(R.id.ffl_freight);
            feeLayout.setFreightData(item);

            //配送方式
            //RadioGroup mExpressChoiceRG = helper.getView(R.id.rg_delivery_choice);
            StateButton rb_delivery_express = helper.getView(R.id.rb_delivery_express);
            StateButton rb_delivery_freedom = helper.getView(R.id.rb_delivery_freedom);
            rb_delivery_express.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    rb_delivery_express.setNormalTextColor(Color.parseColor("#FF2942"));
                    rb_delivery_express.setNormalStrokeColor(Color.parseColor("#FF2942"));
                    rb_delivery_freedom.setNormalTextColor(Color.parseColor("#222222"));
                    rb_delivery_freedom.setNormalStrokeColor(Color.parseColor("#66222222"));
                    selectShipCount--;
                    //普通快递
                    saveDeliveryMode(item.getId(), 0);
                    helper.setGone(R.id.ly_shop_address, false);
                    helper.setGone(R.id.ll_freight, true);
                    if (mOrderType == Trade.TYPE_NORMAL || mOrderType == Trade.TYPE_MARKETS) {
                        //判断是否有未选择自提时，显示顶部的提货地址
                        if (allExpressCount > allShipCount) {
                            mAddressLy.setVisibility(View.VISIBLE);
                            return;
                        }
                        if (allShipCount > 0 && selectShipCount >= 0 && allShipCount != selectShipCount) {
                            mAddressLy.setVisibility(View.VISIBLE);
                        }
                    }
                }
            });
            rb_delivery_freedom.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    rb_delivery_freedom.setNormalTextColor(Color.parseColor("#FF2942"));
                    rb_delivery_freedom.setNormalStrokeColor(Color.parseColor("#FF2942"));
                    rb_delivery_express.setNormalTextColor(Color.parseColor("#222222"));
                    rb_delivery_express.setNormalStrokeColor(Color.parseColor("#66222222"));
                    selectShipCount++;
                    //到店自提
                    saveDeliveryMode(item.getId(), 1);
                    helper.setGone(R.id.ly_shop_address, true);
                    helper.setGone(R.id.ll_freight, false);
                    getSettlementWithCheckStore(item.getId(), item.getStoreId(), helper.getView(R.id.tv_ziti_point), helper.getView(R.id.tv_ziti_shop_address), position);
                    if (mOrderType == Trade.TYPE_NORMAL || mOrderType == Trade.TYPE_MARKETS) {
                        //判断都选择了自提时，隐藏顶部的提货地址
                        if (allExpressCount > allShipCount) {
                            mAddressLy.setVisibility(View.VISIBLE);
                            return;
                        }
                        if (allShipCount > 0 && selectShipCount > 0 && allShipCount == selectShipCount) {
                            mAddressLy.setVisibility(View.GONE);
                        }
                    }
                }
            });
            /*mExpressChoiceRG.setOnCheckedChangeListener((group, checkedId) -> {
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
                                mAddressLy.setVisibility(View.VISIBLE);
                                return;
                            }
                            if (allShipCount > 0 && selectShipCount >= 0 && allShipCount != selectShipCount) {
                                mAddressLy.setVisibility(View.VISIBLE);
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
                                mAddressLy.setVisibility(View.VISIBLE);
                                return;
                            }
                            if (allShipCount > 0 && selectShipCount > 0 && allShipCount == selectShipCount) {
                                mAddressLy.setVisibility(View.GONE);
                            }
                        }
                        break;
                }
            });*/

            //店铺类型
            if (!TextUtils.isEmpty(item.getIconText())) {
                helper.setGone(R.id.tv_shop_type, true);
                helper.setText(R.id.tv_shop_type, item.getIconText());
                helper.getView(R.id.tv_shop_type).setBackground(TagHelper.getDrawable(item.getBgColor()));
            } else {
                helper.setGone(R.id.tv_shop_type, false);
            }

            //店铺名
            helper.setTextDrawable(R.id.tv_shop_name, item.getShopLabelImageRes(), BaseViewHolderExt.LEFT);
            helper.setText(R.id.tv_shop_name, item.getStoreName());

            //店铺商品金额
            helper.setText(R.id.tv_shop_money_sum, "￥" + item.getAmount());

            //商品列表
            final GoodsListAdapter goodsListAdapter = new GoodsListAdapter(PlatformCheckoutFragment.this.getContext(), item.getProductList());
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

            //切换自提地址
            helper.setOnClickListener(R.id.tv_ziti_point_switch, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    showShipperPoint(helper, item.getId(), item.getStoreId(), position);
                }
            });

            //商家是否支持开发票
            if (mOrderType != Trade.TYPE_OVERSEA) {
                //非全球购
                helper.setGone(R.id.tv_support_invoice_tip, item.getSupportInvoice() == 0);
            }

            //订单备注
            RemarkLayout view = helper.getView(R.id.rl_remark);
            view.setRemarkData(item);
            view.setCallBackListener(new RemarkLayout.RemarkCallBack() {
                @Override
                public void onCallBack() {
                    refreshOrderSureInfo(false);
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
                        hideLoading();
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
                        hideLoading();
                    });
        }
    }
}
