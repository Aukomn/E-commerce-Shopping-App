package cn.walmart.app.wemother.checkout.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chinapay.mobilepayment.activity.MainActivity;
import com.chinapay.mobilepayment.utils.Utils;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.activity.BaseActivity;
import cn.walmart.app.base.network.HttpObserver;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemmodel.ConnectBean;
import cn.walmart.app.wemmodel.PaymentChannelVO;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.AddressChangeSuccessEvent;
import cn.walmart.app.wemmodel.event.OrderCouponSelectEvent;
import cn.walmart.app.wemmodel.event.PayEvent;
import cn.walmart.app.wemorder.order.groupbuy.bean.MerchantSelfBean;
import cn.walmart.app.wemorder.order.groupbuy.dialog.SelectShipperPointDialog;
import cn.walmart.app.wemorder.order.layout.BottomSubmitLayout;
import cn.walmart.app.wemorder.order.o2ohome.dialog.DeliveryTimeListDialog;
import cn.walmart.app.wemorder.order.o2ohome.fragment.AgreementInfoFragment;
import cn.walmart.app.wemorder.order.o2ohome.fragment.HomeSureMultiDetailFragment;
import cn.walmart.app.wemorder.order.o2ohome.fragment.UserAgreementInfoFragment;
import cn.walmart.app.wemorder.order.o2ohome.model.Ext;
import cn.walmart.app.wemorder.order.o2ohome.model.JiJiBaoBean;
import cn.walmart.app.wemorder.order.platform.bean2.PayGatewayListBean;
import cn.walmart.app.wemorder.order.platform.dialog.CouponListDialog;
import cn.walmart.app.wemother.address.fragment.AddressEditFragment;
import cn.walmart.app.wemother.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.wemother.address.model.AddressInfo;
import cn.walmart.app.wemother.checkout.adapter.MultiFloorOrdersAdapter;
import cn.walmart.app.wemother.checkout.bean.CheckoutBean;
import cn.walmart.app.wemother.checkout.bean.MpListBean;
import cn.walmart.app.wemother.checkout.bean.OutStockBean;
import cn.walmart.app.wemother.checkout.bean.PackingTipBean;
import cn.walmart.app.wemother.checkout.bean.PrescriptionInfoBean;
import cn.walmart.app.wemother.checkout.bean.WalmartCheckoutBean;
import cn.walmart.app.wemother.checkout.dialog.MakeInvoiceNewDialog;
import cn.walmart.app.wemother.checkout.popup.CheckoutPaymentPopup;
import cn.walmart.app.wemother.checkout.popup.DeliveryTimePopup;
import cn.walmart.app.wemother.checkout.popup.FrightTipsPopup;
import cn.walmart.app.wemother.checkout.popup.OutStockPopup;
import cn.walmart.app.wemother.checkout.popup.PackingTipsPopup;
import cn.walmart.app.wemother.checkout.view.CouponLayout;
import cn.walmart.app.wemother.checkout.view.GoodsTotalLayout;
import cn.walmart.app.wemother.checkout.view.InvoiceLayout;
import cn.walmart.app.wemother.checkout.view.NewComersLayout;
import cn.walmart.app.wemother.checkout.view.PromotionLayout;
import cn.walmart.app.wemother.pay.PaymentHelper;
import cn.walmart.app.wemother.pay.dialog.PayPassDialog;
import cn.walmart.app.wemother.pay.dialog.PayPassView;
import cn.walmart.app.wemother.pay.fragment.PaymentResultFragment;
import cn.walmart.app.wemother.pay.model.PayGatewayInfo;
import cn.walmart.app.wemother.shop.widget.ConnectPop;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.KeyboardListener;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.RSAEncryption;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.constant.SysGlobal;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.keyboad.KeyboardVisibleEvent;
import cn.walmart.app.wemwidget.popup.PaymentTipsPopup;
import cn.walmart.app.wemwidget.popup.PromptPopup;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.VerticalDividerItemDecoration;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.internal.functions.Functions;
import io.reactivex.plugins.RxJavaPlugins;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import timber.log.Timber;

/**
 * 到家订单确认页
 * 页面接口：
 * 1、初始化掉调用接口：api/checkout/initOrder
 * 2、刷新页面数据接口：api/checkout/showOrder  注意：该接口在处理事件，例如保持，切换等接口后台都需要调用一次刷新数据
 * 3、保持配送方式接口：api/checkout/saveDeliveryMode 在顶部切换方式时调用
 * 4、获取自提点列表接口：ouser-web/api/store/getMerchantSelfPosition
 * 5、服务类店铺首页接口 ouser-web/api/store/queryStoreInfo.do 判断当前店铺是否在营业时间内，对选择配送时间位置的展示文案区别
 * 6、保存选择时间 api/checkout/saveDeliveryTime 选择了配送是间后保存
 * 7、保存收货地址 api/checkout/saveReceiver 顶部切换收货地址时，需要再次保存收货地址信息
 * <p>
 * 页面方法：
 * 1、onFragmentResult()  处理  1、选择或添加配送地址  2、填写处方药信息
 * 2、bindGoods()处理绑定页面数据
 */
@SuppressLint("CheckResult")
public class HomeCheckoutFragment extends CheckoutBaseFragment {
    public static final int REQUEST_CODE_ADD_ADDRESS = 10;
    public static final int REQUEST_CODE_SELECT_ADDRESS = 13;
    private static final int REQUEST_CODE_PRESCRIPTION = 12;
    public static final String EXTRA_STORE_IDS = "storeIds";
    private final List<CheckoutBean.DeliveryTime> timeList = new ArrayList<>();
    //顶部tab
    @BindView(R.id.ll_top_tab)
    RelativeLayout llTopTab;
    @BindView(R.id.ll_container)
    LinearLayout llContainer;
    //顶部配送上门
    @BindView(R.id.tv_consignee)
    TextView tvConsignee;
    @BindView(R.id.tv_consignee_phone)
    TextView tv_consignee_phone;
    @BindView(R.id.tv_mobile)
    TextView tvMobile;
    @BindView(R.id.tv_distribute_address)
    TextView tvDistributeAddress;
    @BindView(R.id.tv_distribute_num)
    TextView tv_distribute_num;
    @BindView(R.id.tv_distribute_address_bubble)
    TextView tv_distribute_address_bubble;
    @BindView(R.id.rl_distribute_address_info)
    LinearLayout rlDistributeAddressInfo;
    @BindView(R.id.tv_add)
    TextView tvAdd;
    @BindView(R.id.ly_show_bubble)
    LinearLayout ly_show_bubble;
    @BindView(R.id.ly_bubble_bg)
    LinearLayout ly_bubble_bg;
    @BindView(R.id.ll_order_confirm_header)
    FrameLayout llOrderConfirmHeader;
    //顶部到店自提
    @BindView(R.id.tv_ziti_shop_name)
    TextView tvZiTiShopName;
    @BindView(R.id.tv_ziti_address)
    TextView tvZiTiAddress;
    @BindView(R.id.tv_contact_mobile)
    TextView tvContactMobile;
    @BindView(R.id.tv_ziti_reach_time)
    TextView tvZiTiReachTime;
    @BindView(R.id.ll_order_confirm_header_me)
    LinearLayout llOrderConfirmHeaderMe;
    @BindView(R.id.ll_top_info)
    LinearLayout llTopInfo;
    //药品处方信息
    @BindView(R.id.ll_prescription)
    LinearLayout llPrescription;
    @BindView(R.id.tv_prescription_title)
    TextView tvPrescriptionTitle;
    @BindView(R.id.tv_prescription_desc)
    TextView tvPrescriptionDesc;
    @BindView(R.id.tv_add_prescription)
    TextView tvAddPrescription;

    //底部价格
    @BindView(R.id.tv_goods_total_price)
    TextView tvGoodsTotalPrice;

    //包装费
    @BindView(R.id.tv_packer_fee)
    TextView tvPackerFee;
    @BindView(R.id.fl_packer_fee)
    FrameLayout llPackerFee;

    //商品总额
    @BindView(R.id.gtl_goods_total)
    GoodsTotalLayout gtlGoodsTotal;

    //优惠券
    @BindView(R.id.cl_coupon)
    CouponLayout couponLayout;

    @BindView(R.id.tv_coupon_price2)
    TextView tv_coupon_price2;

    @BindView(R.id.ll_coupon)
    LinearLayout llCoupon;

    //新人立减
    @BindView(R.id.ncl_new_comers)
    NewComersLayout nclNewComers;

    //促销优惠
    @BindView(R.id.pl_layout)
    PromotionLayout promotionLayout;

    //发票信息
    @BindView(R.id.il_invoice)
    InvoiceLayout ilInvoice;
    //底部价格和提交
    @BindView(R.id.bsl_submit)
    BottomSubmitLayout bslSubmit;
    @BindView(R.id.empty_view)
    View emptyView;
    //预定
    @BindView(R.id.tv_support_reservation)
    TextView tv_support_reservation;
    //准时宝
    @BindView(R.id.ll_ji_ji_bao)
    LinearLayout ll_ji_ji_bao;
    @BindView(R.id.tv_ji_ji_bao)
    TextView tv_ji_ji_bao;
    @BindView(R.id.rl_go_home)
    TextView rl_go_home;
    @BindView(R.id.rl_let_me)
    TextView rl_let_me;
    @BindView(R.id.ll_buy_coupon_item)
    LinearLayout ll_buy_coupon_item;
    @BindView(R.id.rv_buy_coupon)
    RecyclerView rv_buy_coupon;
    @BindView(R.id.tv_save_money)
    TextView tv_save_money;
    @BindView(R.id.rv_checkout_multi_floor_list)
    RecyclerView rv_checkout_multi_floor_list;
    @BindView(R.id.tv_actual_price)
    TextView tv_actual_price;
    @BindView(R.id.ll_exchange_goods_describe)
    LinearLayout ll_exchange_goods_describe;
    @BindView(R.id.cb_checkbox_exchange_goods)
    CheckBox cb_checkbox_exchange_goods;
    @BindView(R.id.tv_buyer_reading)
    TextView tv_buyer_reading;
    @BindView(R.id.ns_view)
    NestedScrollView ns_view;
    @BindView(R.id.tv_out_stock_tips)
    TextView tv_out_stock_tips;
    @BindView(R.id.rl_pay_tip)
    RelativeLayout rl_pay_tip;
    @BindView(R.id.ll_pay_list)
    LinearLayout ll_pay_list;
    @BindView(R.id.ll_channel_list_popup)
    LinearLayout ll_channel_list_popup;
    @BindView(R.id.ll_package_price_sub)
    LinearLayout ll_package_price_sub;
    @BindView(R.id.tv_package_price)
    TextView tv_package_price;
    @BindView(R.id.dfl_distribute_fee)
    LinearLayout dfl_distribute_fee;
    @BindView(R.id.tv_distribute_fee)
    TextView tv_distribute_fee;
    @BindView(R.id.iv_split_order_tips)
    TextView iv_split_order_tips;
    @BindView(R.id.tv_wechat_icon)
    TextView tv_wechat_icon;
    @BindView(R.id.tv_address_type)
    TextView tv_address_type;
    @BindView(R.id.iv_pay_type_icon)
    ImageView iv_pay_type_icon;
    private List<String> cartIds;
    private DeliveryTimeListDialog timeListDialog;
    /**
     * 切换类型
     * 1 配送上门 2到店自提
     */
    private String switchType = "1";

    /**
     * 联系商家的手机号
     */
    private String storeContactMobile;

    /**
     * 判断是否重新选择配送时间
     */
    private final boolean isResetSelectTime = false;

    /**
     * 选择自提点地址弹框
     */
    private SelectShipperPointDialog shipperPointDialog;

    /**
     * 显示开发票信息弹框
     * 该商户不支持线上开票，如需开票请联系商户
     */
    private MakeInvoiceNewDialog makeInvoicePopup;

    /**
     * 获取页面店铺营业时间
     */
    private final String selectDate = "";
    private final String selectedTimeEndStr = "";
    /**
     * id	标示id	Long	是
     * advanceFlag	是否预订时间 0 否 1 是	Integer	是
     * dateStr	选择的时间	String	如果advanceFlag == 1 必填 如果advanceFlag == 0 否
     * timeStartStr	开始时间	String	如果advanceFlag == 1 必填 如果advanceFlag == 0 否
     * timeEndStr	结束时间	String	如果advanceFlag == 1 必填 如果advanceFlag == 0 否
     */
    @SuppressLint("CheckResult")
    private String merchantId;
    /**
     * 处方单信息
     */
    private PrescriptionInfoBean mInfoBean = new PrescriptionInfoBean();

    /**
     * 店铺id
     */
    private long mStoreId = 0;

    //临时保存一下,用于点击气泡赋值
    //CheckoutBean.Receiver bubbleReceiver;
    //点击过气泡，就不要再出现了（界面信息改变会重新请求，气泡会再出现）
    boolean isClickBubble;

    private String telPhone1;
    private final List<ConnectBean> connectBeans = new ArrayList<>();

    private MultiFloorOrdersAdapter multiFloorOrdersAdapter;

    RechargeChannelItemAdapter mRechargeChannelItemAdapter;
    RechargeChannelItemPopupAdapter mRechargeChannelItemPopupAdapter;
    RecyclerView mRechargeChannelRV;

    RecyclerView mRechargeChannelPopupRV;

    public static final String EXTRA_USER_ADDRESS_ID = "userAddressId";
    public static final String EXTRA_STORE_MP_NUM = "mpList";
    public static final String EXTRA_CHECKOUT_BEAN = "checkout_bean";

    ArrayList<MpListBean> mpListInfo;
    String userAddressId;
    private String sessionId;
    private WalmartCheckoutBean checkoutInfo;

    //更新配送方式&时间需要的字段
    //需要MultiFloorOrdersAdapter选中的那一个子订单，不能用全局
    private long orderId;
    private String code;
    private String subCode;
    private String estimateDate;
    private String estimateStartTime;
    private String estimateEndTime;
    //选中的存放位置
    WalmartCheckoutBean.PlaceList checkPlaceItem;
    //选中的是否应用于全单
    WalmartCheckoutBean.ScopeList checkScopeItem;

    WalmartCheckoutBean walmartCheckoutBean;

    //预计送达时间
    String deliveryDesc;

    //是否存在 不支持7天无理由的商品 1存在，0 不存在
    int hasNotSupportReturnPolicy;
    //缺货描述
    List<OutStockBean> outStockList = new ArrayList<>();

    //合计价格
    private double finalAmount;

    //传过来的备注信息
    String reMake;
    private EditText reMakeEditText;
    //最佳优惠
    List<String> bestCouponList = new ArrayList<>();
    boolean isBestCoupon;
    //是否拆单
    boolean isSplitOrder;

    private KeyboardListener keyboardListener;

    public static HomeCheckoutFragment newInstance(ArrayList<MpListBean> mpListInfo, String userAddressId) {
        Bundle bundle = new Bundle();
        bundle.putParcelableArrayList(EXTRA_STORE_MP_NUM, mpListInfo);
        bundle.putString(EXTRA_USER_ADDRESS_ID, userAddressId);
        HomeCheckoutFragment fragment = new HomeCheckoutFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    public static HomeCheckoutFragment newInstance(ArrayList<String> cartIds, long storeId) {
        Bundle bundle = new Bundle();
        bundle.putStringArrayList(EXTRA_CART_IDS, cartIds);
        bundle.putLong(EXTRA_STORE_IDS, storeId);
        HomeCheckoutFragment fragment = new HomeCheckoutFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    public static HomeCheckoutFragment newInstance() {
        Bundle bundle = new Bundle();
        HomeCheckoutFragment fragment = new HomeCheckoutFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    public static HomeCheckoutFragment newInstance(CheckoutBean checkoutBean) {
        Bundle bundle = new Bundle();
        Log.i("从购物车加载", "checkoutBean===" + JSONObject.toJSONString(checkoutBean));
        bundle.putParcelable(EXTRA_CHECKOUT_BEAN, checkoutBean);

        HomeCheckoutFragment fragment = new HomeCheckoutFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    public static HomeCheckoutFragment newInstance(WalmartCheckoutBean checkoutBean, String referPath, String referPageName) {
        Bundle bundle = new Bundle();
        Log.i("从购物车加载", "checkoutBean===" + JSONObject.toJSONString(checkoutBean));
        bundle.putParcelable(EXTRA_CHECKOUT_BEAN, checkoutBean);
        bundle.putString("referPath", referPath);
        bundle.putString("referPageName", referPageName);
        HomeCheckoutFragment fragment = new HomeCheckoutFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.home_checkout_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_F3F5F6)
                .init();
        upStarEventPoint();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        _mActivity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        if (_mActivity instanceof BaseActivity) {
            keyboardListener = new KeyboardListener(((BaseActivity) _mActivity).getmRootView());
            keyboardListener.setOnKeyboardListener(new KeyboardListener.OnKeyboardListener() {
                @Override
                public void onKeyboardShown() {

                }

                @Override
                public void onKeyboardHidden() {
                    Log.v("dsaaaaa", "reMake==xxx onKeyboardShown");
                    try {
                        Log.v("dsaaaaa", "reMake==");
                        if (!StringUtil.isEmpty(reMake)) {
                            remarkUpdate();
                        } else {
                            if (reMakeEditText != null && reMakeEditText.getText() != null) {
                                var text = reMakeEditText.getText().toString();
                                if (!TextUtils.isEmpty(text)) {
                                    reMake = text;
                                    remarkUpdate();
                                    return;
                                }
                            }
                            reMake = "";
                            remarkUpdate();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (keyboardListener != null) {
            keyboardListener.release();
        }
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
            mStoreId = getArguments().getLong(EXTRA_STORE_IDS);
            mpListInfo = getArguments().getParcelableArrayList(EXTRA_STORE_MP_NUM);
            userAddressId = getArguments().getString(EXTRA_USER_ADDRESS_ID);
            checkoutInfo = getArguments().getParcelable(EXTRA_CHECKOUT_BEAN);
        }
        initListener();
        //getSettlementWithCheckStore(cartIds);
//        CheckStore();
        //getTimeoutFlag();
        RxJavaPlugins.setErrorHandler(Functions.emptyConsumer());

        multiFloorOrdersAdapter = new MultiFloorOrdersAdapter(null, this);
        rv_checkout_multi_floor_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_8)
                .showLastDivider()
                .build());
        multiFloorOrdersAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.rl_multi_goods_item:
                    //订单多个商品item
                    start(HomeSureMultiDetailFragment.newInstance());
                    break;
            }
        });
        rv_checkout_multi_floor_list.setAdapter(multiFloorOrdersAdapter);
        multiFloorOrdersAdapter.setClickCallBackListener(new MultiFloorOrdersAdapter.ClickCallBackListener() {
            @Override
            public void onItemClick(WalmartCheckoutBean.EstimateTimeList data, WalmartCheckoutBean item) {
                long orderId = item.getOrderId();
                if (item.getDeliveryInfo() != null) {
                    code = item.getDeliveryInfo().getCode();
                    subCode = item.getDeliveryInfo().getSubCode();
                }
                estimateDate = data.getEstimateDate();
                estimateStartTime = data.getBeginTime();
                estimateEndTime = data.getEndTime();
                deliveryUpdate(orderId);
            }

            @Override
            public void onItemPosition(WalmartCheckoutBean item) {
                long orderId = item.getOrderId();
                WalmartCheckoutBean.SpecifyLocation specifyLocation = item.getSpecifyLocation();
                if (specifyLocation != null) {
                    List<WalmartCheckoutBean.PlaceList> placeList = specifyLocation.getPlaceList();
                    List<WalmartCheckoutBean.ScopeList> scopeList = specifyLocation.getScopeList();
                    boolean hasPlace = false;
                    for (WalmartCheckoutBean.PlaceList placeItem : placeList) {
                        if (placeItem.getChecked() == 1) {
                            checkPlaceItem = placeItem;
                            hasPlace = true;
                        }
                    }
                    if (!hasPlace) {
                        checkPlaceItem = null;
                    }
                    boolean hasScope = false;
                    for (WalmartCheckoutBean.ScopeList scopeItem : scopeList) {
                        if (scopeItem.getChecked() == 1) {
                            checkScopeItem = scopeItem;
                            hasScope = true;
                        }
                    }
                    if (!hasScope) {
                        checkScopeItem = null;
                    }
                    specifyLocationUpdate(orderId);
                }
            }

            @Override
            public void onItemRemark(WalmartCheckoutBean item, String remark, EditText editText) {
                orderId = item.getOrderId();
                reMake = remark;
                reMakeEditText = editText;
            }
        });

        mRechargeChannelItemAdapter = new RechargeChannelItemAdapter(null);
        mRechargeChannelItemPopupAdapter = new RechargeChannelItemPopupAdapter(null);
        mRechargeChannelRV = findViewById(R.id.rv_channel_list);
        mRechargeChannelPopupRV = findViewById(R.id.rv_channel_list_popup);
        mRechargeChannelRV.setAdapter(mRechargeChannelItemAdapter);
        mRechargeChannelPopupRV.setAdapter(mRechargeChannelItemPopupAdapter);

        tv_buyer_reading.getPaint().setFlags(Paint.UNDERLINE_TEXT_FLAG); //下划线

        ns_view.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView scrollView, int x, int y, int oldX, int oldY) {

                if (getContext() == null || ll_pay_list == null) {
                    return;
                }
                // 获取ll_pay_list的位置和高度
                int[] location = new int[2];
                ll_pay_list.getLocationOnScreen(location);

                // ll_pay_list的顶部和底部位置
                int llTop = location[1];  // 相对于屏幕顶部的距离
                int llBottom = llTop + ll_pay_list.getHeight();  // 控件底部位置

                // 获取屏幕的高度
                int screenHeight = getResources().getDisplayMetrics().heightPixels;

                // 判断ll_pay_list是否完全进入屏幕内
                if (llTop >= 0 && llBottom <= screenHeight) {
                    // ll_pay_list完全在屏幕内
                    Log.d("Scroll", "ll_pay_list is fully visible.");
                } else if (llTop < screenHeight && llBottom > 0) {
                    // ll_pay_list部分可见
                    rl_pay_tip.setVisibility(View.GONE);
                } else {
                    // ll_pay_list完全不可见
                    rl_pay_tip.setVisibility(View.VISIBLE);
                }
            }
        });


        if (checkoutInfo != null) {
            bindGoodsInfo(checkoutInfo);
        } else {
            CheckStore();
        }
    }

    /**
     * 进入页面上报
     */
    private void upStarEventPoint() {
        if (getPreFragment() != null) {
            referPageUrl = getPreFragment().getClass().getName();
        }
        Path path = getPath();
        Log.d("===进入上报传参==", "==" + new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageViewPoint(true, path, null);
    }


    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        upEndEventPoint();

    }

    /**
     * 页面离开上报
     */
    private void upEndEventPoint() {

        Path path = getPath();
        Log.d("===离开上报传参==", "==" + new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageLeavePoint(path, null);
    }

    /**
     * 初始化监听
     */
    private void initListener() {

        //发票点击
        ilInvoice.setCallBackListener(new InvoiceLayout.InvoiceCallBack() {
            @Override
            public void onClick() {
                //发票信息
                showMakeInvoicePopup();
            }
        });
    }

    private void scrollToBottom() {
        // 获取NestedScrollView中第一个子视图的总高度
        int totalHeight = ns_view.getChildAt(0).getMeasuredHeight();
        // 获取NestedScrollView自身的高度
        int scrollViewHeight = ns_view.getHeight();
        // 计算需要滚动的距离
        int scrollY = totalHeight - scrollViewHeight;
        // 使用smoothScrollTo方法平滑滚动到底部
        ns_view.smoothScrollTo(0, scrollY);
    }

    /// 最后的点击时间
    private long mLastTouchTime = 0;

    @OnClick({R.id.iv_goback, R.id.rl_go_home, R.id.rl_let_me, R.id.tv_add, R.id.ll_order_confirm_header,
            R.id.rl_ziti_address_info, R.id.iv_ziti_address_arrow, R.id.tv_contact_mobile, R.id.tv_ziti_reach_time, R.id.ll_prescription,
            R.id.ll_choice_coupons, R.id.tv_commit, R.id.iv_dismiss_bubble, R.id.ly_show_bubble, R.id.tv_show_bubble,
            R.id.user_protocol, R.id.iv_rule, R.id.iv_explain, R.id.tv_buyer_reading, R.id.tv_out_stock_tips
            , R.id.rl_pay_tip, R.id.iv_close_popup, R.id.bg_view, R.id.tv_distribute_fee_title, R.id.tv_package_price_title})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                //返回
                confirmCancelSettlement();
                break;

            case R.id.rl_go_home:
                //切换配送上门
                if ("1".equals(switchType)) {
                    //判断当前已经在该类型下
                    return;
                }
                switchType = "1";
                //llTopInfo.setBackgroundResource(R.mipmap.ps_to_home_right);
                rl_go_home.setBackgroundResource(R.drawable.shape_4270ff_bg);
                rl_go_home.setTextColor(Color.parseColor("#ffffff"));
                rl_let_me.setBackgroundResource(R.drawable.bg_f5f8ff_r17);
                rl_let_me.setTextColor(Color.parseColor("#222222"));
                llOrderConfirmHeader.setVisibility(View.VISIBLE);
                llOrderConfirmHeaderMe.setVisibility(View.GONE);
                saveDeliveryMode(0);
                if (isShowJiJiBao && ll_ji_ji_bao.getVisibility() == View.GONE) {
                    //ll_ji_ji_bao.setVisibility(View.VISIBLE);
                }
                break;

            case R.id.rl_let_me:
                //切换到店自提
                if ("2".equals(switchType)) {
                    //判断当前已经在该类型下
                    return;
                }
                switchType = "2";
                //llTopInfo.setBackgroundResource(R.mipmap.ps_to_home_left);
                rl_let_me.setBackgroundResource(R.drawable.shape_4270ff_bg);
                rl_let_me.setTextColor(Color.parseColor("#ffffff"));
                rl_go_home.setBackgroundResource(R.drawable.bg_f5f8ff_r17);
                rl_go_home.setTextColor(Color.parseColor("#222222"));
                llOrderConfirmHeader.setVisibility(View.GONE);
                llOrderConfirmHeaderMe.setVisibility(View.VISIBLE);
                saveDeliveryMode(1);
                if (isShowJiJiBao && ll_ji_ji_bao.getVisibility() == View.VISIBLE) {
                    //ll_ji_ji_bao.setVisibility(View.GONE);
                }
                break;

            case R.id.tv_add:
                //新建收货地址
                if (mCurrentBean != null) {
                    String storeId = mCurrentBean.getMerchantList().get(0).getStoreId();
                    startForResult(AddressEditFragment.newInstance(storeId, true), REQUEST_CODE_ADD_ADDRESS);
                }
                break;

            case R.id.ll_order_confirm_header:
            case R.id.tv_show_bubble:
                //选择收货选择地址
                start(ShopAddressSelectFragment.newInstance(ShopAddressSelectFragment.FROM_CHECKOUT));
                if (walmartCheckoutBean != null) {
                    //start(CheckoutAddressFragment.newInstance(walmartCheckoutBean.getReceiveAddress()));
                    /*String receiverId = mCurrentBean.getReceiver().getReceiverId() + "";
                    String storeId = mCurrentBean.getMerchantList().get(0).getStoreId();
                    startForResult(AddressManagerFragment.newInstance(receiverId, storeId), REQUEST_CODE_SELECT_ADDRESS);*/
                }
                break;
            case R.id.rl_ziti_address_info:
            case R.id.iv_ziti_address_arrow:
                //选择自提地址
                showShipperPoint();
                break;

            case R.id.tv_contact_mobile:
                //联系商家
                //doContractMerchant(storeContactMobile);
                doContactCustomerService();
                break;

            case R.id.tv_ziti_reach_time:
                //自提时间
                showDeliveryTime(true);
                break;

            case R.id.ll_prescription:
                //添加处方信息 查看处方信息
                if (mCurrentBean != null) {
                    mInfoBean.presUrls = mCurrentBean.getPresUrls();
                }
                startForResult(HomePrescriptionInfoFragment.newInstance(mInfoBean), REQUEST_CODE_PRESCRIPTION);
                break;

            case R.id.ll_choice_coupons:
                //选择店铺优惠券
                showCouponsListPopup();
                break;

            case R.id.tv_commit:
                //防止点快多次提交订单
                long time = System.currentTimeMillis();
                if (time - mLastTouchTime < 1000) {
                    return;
                }
                mLastTouchTime = time;
                //提交订单
                /*if (isVerifyCommit()) {
                    startPaymentPage();
                }*/
                if (mRechargeChannelItemAdapter.getChoiceOuterChannel() == null && mRechargeChannelItemPopupAdapter.getChoiceOuterChannel() == null) {
                    showToast("请选择支付方式");
                    return;
                }
                if (ll_exchange_goods_describe.getVisibility() == View.VISIBLE && !cb_checkbox_exchange_goods.isChecked()) {
                    hideSelectPayModePopup();
                    // ns_view.smoothScrollTo(0, ns_view.getBottom());
                    scrollToBottom();
                    // 延时300毫秒后显示弹窗
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            var popup = showPopupAboveView(cb_checkbox_exchange_goods);
                            ll_channel_list_popup.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    popup.dismiss();
                                }
                            }, 2000);
                        }
                    }, 300); // 延时300毫秒
                    return;
                }
                PaymentChannelVO choiceOuterChannel = null;
                if (mRechargeChannelItemAdapter.getChoiceOuterChannel() != null) {
                    choiceOuterChannel = mRechargeChannelItemAdapter.getChoiceOuterChannel();
                } else if (mRechargeChannelItemPopupAdapter.getChoiceOuterChannel() != null) {
                    choiceOuterChannel = mRechargeChannelItemPopupAdapter.getChoiceOuterChannel();
                }
                if (PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(choiceOuterChannel.getApp_id())) {
                    payDialog();
                    return;
                }
                if (PaymentChannelVO.TYPE_WE_CHAT.equals(choiceOuterChannel.getApp_id())) {
                    if (!AppUtil.isWeChatInstalled(getContext())) {
                        showToast("请先安装微信，或选择其它支付方式");
                        return;
                    }
                }
                if (PaymentChannelVO.TYPE_DD_YL_YSF.equals(choiceOuterChannel.getApp_id())) {
                    if (!AppUtil.isUnionPayInstalled(getContext())) {
                        showToast("请先安装云闪付APP");
                        return;
                    }
                }
                submitorderPost();
                //getItemCateData();
                break;
            case R.id.iv_dismiss_bubble:
                //气泡消失
                ly_bubble_bg.setVisibility(View.GONE);
                break;
            case R.id.ly_show_bubble:
                //气泡地址赋值
                isClickBubble = true;
                //setReceiverAddressInfo(bubbleReceiver);
                break;
            case R.id.user_protocol:
                start(UserAgreementInfoFragment.newInstance(SysGlobal.EntryType.TYPE_28));
                break;
            case R.id.iv_rule:
            case R.id.iv_explain:
                start(UserAgreementInfoFragment.newInstance(SysGlobal.EntryType.TYPE_26));
                break;
            case R.id.tv_buyer_reading:
                start(AgreementInfoFragment.newInstance("1011"));
                break;
            case R.id.tv_out_stock_tips:
                if (outStockPopup == null) {
                    outStockPopup = new OutStockPopup(getContext(), this, outStockList);
                    outStockPopup.mCallBack = new OutStockPopup.CallBack() {
                        @Override
                        public void callBack(String selectLeakGoodsCode, String selectLeakGoodsInfo) {
                            tv_out_stock_tips.setText(selectLeakGoodsInfo);
                            selectLeakGoodsString = selectLeakGoodsInfo;
                            leakGoodUpdate(selectLeakGoodsCode);
                        }
                    };
                }
                outStockPopup.setSelectLeakGoodsInfo(selectLeakGoodsString);
                outStockPopup.showPopupWindow();
                break;
            case R.id.rl_pay_tip:
                showSelectPayModePopup();
                break;
            case R.id.iv_close_popup:
            case R.id.bg_view:
                hideSelectPayModePopup();
                break;
            case R.id.tv_distribute_fee_title:
                WalmartCheckoutBean.FrightSummary frightSummary = walmartCheckoutBean.getFrightSummary();
                if (frightSummary == null) {
                    return;
                }
                ArrayList<WalmartCheckoutBean.FrightSummary.FrightDa> frightDas = new ArrayList<>();
                frightDas.clear();
                if (frightSummary.极速达 != null) {
                    frightSummary.极速达.frightName = "极速达运费";
                    frightDas.add(frightSummary.极速达);
                }
                if (frightSummary.准时达 != null) {
                    frightSummary.准时达.frightName = "准时达运费";
                    frightDas.add(frightSummary.准时达);
                }
                if (frightSummary.全城配 != null) {
                    frightSummary.全城配.frightName = "全城配运费";
                    frightDas.add(frightSummary.全城配);
                }
                FrightTipsPopup frightTipsPopup = new FrightTipsPopup(getContext(), frightDas);
                frightTipsPopup.showPopupWindow();
                break;
            case R.id.tv_package_price_title:
                WalmartCheckoutBean.PackageFeeSummary packageFeeSummary = walmartCheckoutBean.getPackageFeeSummary();
                if (packageFeeSummary == null) {
                    return;
                }
                ArrayList<PackingTipBean> packingTipList = new ArrayList<>();
                packingTipList.clear();
                if (packageFeeSummary.极速达 != null) {
                    PackingTipBean packingTipJiSu = new PackingTipBean();
                    packingTipJiSu.setFee(packageFeeSummary.极速达.packageFee + "");
                    packingTipJiSu.setInfo(packageFeeSummary.极速达.descList);
                    packingTipJiSu.setPackingName("极速达包装费");
                    packingTipList.add(packingTipJiSu);
                }
                if (packageFeeSummary.全城配 != null) {
                    PackingTipBean packingTipQuanChen = new PackingTipBean();
                    packingTipQuanChen.setFee(packageFeeSummary.全城配.packageFee + "");
                    packingTipQuanChen.setInfo(packageFeeSummary.全城配.descList);
                    packingTipQuanChen.setPackingName("全城配包装费");
                    packingTipList.add(packingTipQuanChen);
                }
                if (packageFeeSummary.准时达 != null) {
                    PackingTipBean packingTipBanRi = new PackingTipBean();
                    packingTipBanRi.setFee(packageFeeSummary.准时达.packageFee + "");
                    packingTipBanRi.setInfo(packageFeeSummary.准时达.descList);
                    packingTipBanRi.setPackingName("准时达包装费");
                    packingTipList.add(packingTipBanRi);
                }
                PackingTipsPopup packingTipsPopup = new PackingTipsPopup(getContext(), packingTipList);
                packingTipsPopup.showPopupWindow();
                break;
        }
    }

    CheckoutPaymentPopup mPaymentPopup;

    private void showPaymentPopup() {
        if (mPaymentPopup == null) {
            mPaymentPopup = new CheckoutPaymentPopup(getContext(), checkoutInfo, this, orderAmount);
            mPaymentPopup.setOnPaymentListener(() -> {
            });
        }
        mPaymentPopup.showPopupWindow();
    }

    OutStockPopup outStockPopup;
    String selectLeakGoodsString;

    private void showSelectPayModePopup() {
        ll_channel_list_popup.setVisibility(View.VISIBLE);
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_03000000)
                .init();
        ImmersionBar.hideStatusBar(_mActivity.getWindow());
    }

    private void hideSelectPayModePopup() {
        ll_channel_list_popup.setVisibility(View.GONE);
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_F3F5F6)
                .init();
        ImmersionBar.showStatusBar(_mActivity.getWindow());
    }

    private void CheckStore() {
        DialogUtil.showYJGLoadingDialog(getContext());
        String positioner = ShareInfo.getInstance().getPositioner();
        Map<String, Object> options = new HashMap<>();
        options.put("positioner", positioner);
        options.put("businessType", "1");
        options.put("activityPlatform", "1");
        String userAddressId = ShareInfo.getInstance().getAddressId();
        options.put("userAddressId", userAddressId);
        HttpObserver<WalmartCheckoutBean> httpObserver = new HttpObserver<WalmartCheckoutBean>(_mActivity) {
            @Override
            public void onSuccess(WalmartCheckoutBean walmartCheckoutBean) {
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("dsaassss", "onSuccess==");
                bindGoodsInfo(walmartCheckoutBean);
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("dsaassss", "message==" + message);
                //llContainer.setVisibility(View.GONE);
                //emptyView.setVisibility(View.VISIBLE);
                confirmCancelCatDialog(code, message);
                //llContainer.setVisibility(View.VISIBLE);
            }
        };
        //设置网络请求错误不提示toast
        httpObserver.setToastErro(false);
        RetrofitClient.getInstance().getNewApiService()
                .initorder(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(httpObserver);
    }

    /**
     * {
     * "itemIds": ["2d7d71ba8dc977956c8ddd084f7ed1c4", "4a89d760929f08e0a9b5830e8c5b29cf"],
     * "platformId": 3,
     * "areaCode": "110114",
     * "latitude": 40.16513780381945,
     * "longitude": 116.25866644965278,
     * "companyId": 3000
     * }
     */
    private void getSettlementWithCheckStore(List<String> cartIdsList) {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> options = getOptions();
        options.put("itemIds", cartIdsList);
        if (mStoreId > 0) {
            options.put("storeId", mStoreId);
        }
        options.put("deliveryType", "1");

        HttpObserver<CheckoutBean> httpObserver = new HttpObserver<CheckoutBean>(_mActivity) {
            @Override
            public void onSuccess(CheckoutBean checkoutBean) {
                DialogUtil.dismissYJGLoadingDialog();
                //bindGoodsInfo(checkoutBean);
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                DialogUtil.dismissYJGLoadingDialog();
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
        //bindGoodsInfo(checkoutBean);
    }

    @Override
    public void setCommitButton(boolean enabled) {
    }

    /**
     * 保存送货模式
     * {
     * "areaCode": "110114",
     * "platformId": 3,
     * "id": 0,
     * "deliveryModeCodeChecked": "24_0",
     * "storeId": 2106150000012475,
     * "companyId": 3000
     * }
     */
    private void saveDeliveryMode(int position) {
        if (mCurrentBean == null) {
            return;
        }
        List<CheckoutBean.DeliveryModeListBean> deliveryModeList = mCurrentBean.getMerchantDeliveryModeList();
        if (deliveryModeList == null || deliveryModeList.isEmpty()) {
            return;
        }
        CheckoutBean.DeliveryModeListBean modeBean = deliveryModeList.get(0);
        if (modeBean == null) {
            return;
        }
        if (modeBean.getDeliveryModeList() == null || modeBean.getDeliveryModeList().isEmpty()) {
            return;
        }
        if (position < 0 || position > modeBean.getDeliveryModeList().size()) {
            return;
        }
        String code = modeBean.getDeliveryModeList().get(position).getCode();
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("id", modeBean.getId());
        options.put("deliveryModeCodeChecked", code);
        options.put("storeId", modeBean.getStoreId());
        RetrofitClient.getInstance().getNewApiService()
                .saveDeliveryMode(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(jsonObject -> {
                    refreshOrderSureInfo();
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

    boolean isShowJiJiBao;

    //准时宝信息
    private void getTimeoutFlag() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getTimeoutFlag(mStoreId + "")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result != null && result.getData() != null && !result.getData().isEmpty()) {
                        //ll_ji_ji_bao.setVisibility(View.VISIBLE);
                        isShowJiJiBao = true;
                        String content = "";
                        for (JiJiBaoBean.Data data : result.getData()) {
                            content = content + "超时" + PriceUtils.zHuan2String(data.getPeriod()) + "分钟赔" + "<font color=\"#FF2942\">" + PriceUtils.zHuan2String(data.getFaceValue()) + "元优惠券" + "</font>" + "，";
                        }
                        tv_ji_ji_bao.setText(Html.fromHtml(content.substring(0, content.length() - 1)));
                    } else {
                        ll_ji_ji_bao.setVisibility(View.GONE);
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 验证提交
     */
    private boolean isVerifyCommit() {
        if ("1".equals(switchType)) {
            //配送上门
            String address = tvDistributeAddress.getText().toString().trim();
            if (TextUtils.isEmpty(address) || tvAdd.getVisibility() == View.VISIBLE) {
                ToastUtil.alertCenter(getContext(), "请选择收货地址");
                return false;
            }
        }

        String ziti_reach_time = tvZiTiReachTime.getText().toString().trim();
        if ("2".equals(switchType)
                && llOrderConfirmHeaderMe.getVisibility() == View.VISIBLE
                && TextUtils.isEmpty(ziti_reach_time)) {
            ToastUtil.alertCenter(getContext(), "请选择自提时间");
            return false;
        }

        return true;
    }

    /**
     * 获取自提点地址
     */
//    private void getSettlementWithCheckStore(String storeId) {
//        if (TextUtils.isEmpty(storeId)) {
//            return;
//        }
//        Map<String, Object> options = new HashMap<>();
//        options.put("storeId", storeId);
//        RetrofitClient.getInstance().getNewApiService()
//                .getMerchantSelfPosition(options)
//                .map(new ResultCodeTransformFunction<>())
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(selfBeanList -> {
//                    if (selfBeanList != null) {
//                        tvZiTiShopName.setText(selfBeanList.get(0).getPositionName());
//                        tvZiTiAddress.setText(selfBeanList.get(0).getPositionAddress());
//                    } else {
//                        ToastUtil.alert(getContext(), "查询不到当前的自提点");
//                    }
//                }, throwable -> {
//                });
//    }

    /**
     * 判断是否营业
     */
    private final int flag = 0;

    /**
     * 保存配送时间
     */
    private void saveDeliveryTime() {
        if (timeList.isEmpty()) {
            return;
        }
        CheckoutBean.DeliveryTime deliveryTime = timeList.get(0);
        if (deliveryTime == null) {
            return;
        }
        merchantId = deliveryTime.getId();
        List<CheckoutBean.OptionalListBean> optionalList = deliveryTime.getOptionalList();
        if (optionalList.isEmpty()) {
            return;
        }
        CheckoutBean.OptionalListBean optionalListBean = optionalList.get(0);
        if (optionalListBean == null) {
            return;
        }
        String labelName = optionalListBean.getLabelName();
        if (optionalListBean.getList().isEmpty()) {
            return;
        }
        CheckoutBean.OptionalBean optionalBean = optionalListBean.getList().get(0);
        if (optionalBean == null) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        options.put("id", merchantId);
        options.put("advanceFlag", optionalBean.getAdvanceFlag());
        options.put("dateStr", optionalBean.getDateStr());
        options.put("timeStartStr", StringUtil.isEmpty(optionalBean.getTimeStartNewStr()) ? optionalBean.getTimeStartStr() : optionalBean.getTimeStartNewStr());
        options.put("timeEndStr", StringUtil.isEmpty(optionalBean.getTimeEndNewStr()) ? optionalBean.getTimeEndStr() : optionalBean.getTimeEndNewStr());
        options.put("labelName", labelName);
        RetrofitClient.getInstance().getNewApiService()
                .saveDeliveryTime(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(dataBean -> {

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    List<PayGatewayListBean.PayGatewayList> payGatewayList;
    boolean ignoreChildrenOnSummary;

    //当前选择的优惠组合
    private final ArrayList<String> currentCouponList = new ArrayList<>();

    /**
     * 绑定商品信息
     */
    @SuppressLint("SetTextI18n")
    private void bindGoodsInfo(WalmartCheckoutBean walmartCheckoutBean) {
//        Log.v("dsaassss","checkoutBean=="+JSONObject.toJSONString(checkoutBean));
        Log.v("结算页", "e==" + JSONObject.toJSONString(walmartCheckoutBean));
        if (walmartCheckoutBean == null) {
            return;
        }
        try {
            //mCurrentBean = checkoutBean;
            this.walmartCheckoutBean = walmartCheckoutBean;
            hasNotSupportReturnPolicy = walmartCheckoutBean.getHasNotSupportReturnPolicy();
            if (hasNotSupportReturnPolicy == 1) {
                ll_exchange_goods_describe.setVisibility(View.VISIBLE);
            }
            WalmartCheckoutBean.UserCoupon userCoupon = walmartCheckoutBean.getUserCoupon();
            if (userCoupon != null) {
                couponList = walmartCheckoutBean.getUserCoupon().getCouponList();
                if (bestCouponList.size() == 0) {//说明第一次请求，couponList是最佳选择
                    if (couponList != null && couponList.size() > 0) {
                        for (WalmartCheckoutBean.CouponList couponItem : couponList) {
                            if (couponItem.getChecked() == 1) {
                                bestCouponList.add(couponItem.getId());
                            }
                        }
                    }
                    isBestCoupon = bestCouponList.size() > 0;
                    HomeCheckoutFragment.this.currentCouponList.clear();
                    HomeCheckoutFragment.this.currentCouponList.addAll(bestCouponList);
                } else {
                    //当前选择的优惠组合
                    List<String> currentCouponList = new ArrayList<>();
                    for (WalmartCheckoutBean.CouponList couponItem : couponList) {
                        if (couponItem.getChecked() == 1) {
                            currentCouponList.add(couponItem.getId());
                        }
                    }
                    // 排序然后比较是否还是最佳优惠
                    Collections.sort(currentCouponList);
                    Collections.sort(bestCouponList);
                    isBestCoupon = bestCouponList.equals(currentCouponList);
                    HomeCheckoutFragment.this.currentCouponList.clear();
                    HomeCheckoutFragment.this.currentCouponList.addAll(currentCouponList);
                }
                discountAmount = userCoupon.getDiscountAmount();
                //discountAmount = walmartCheckoutBean.getCouponShare();
                //优惠券：
                couponLayout.setData(discountAmount, isBestCoupon, bestCouponList.size());
            }
            if (walmartCheckoutBean.getCouponShare() > 0) {
                llCoupon.setVisibility(View.VISIBLE);
                tv_coupon_price2.setText("-￥" + PriceUtils.zHuan22(walmartCheckoutBean.getCouponShare()));
            } else {
                llCoupon.setVisibility(View.GONE);
            }
            llContainer.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            sessionId = walmartCheckoutBean.getSessionId();
            payGatewayList = walmartCheckoutBean.getPayGatewayList();
            String leakGoodsMapString = walmartCheckoutBean.getLeakGoodsMap();
            if (!StringUtil.isEmpty(leakGoodsMapString) && outStockList.size() == 0) {
                Map<String, String> leakGoodsMap = JSON.parseObject(leakGoodsMapString, Map.class);
                // 遍历Map并将条目转换成KeyValue对象添加到List中
                for (Map.Entry<String, String> entry : leakGoodsMap.entrySet()) {
                    outStockList.add(new OutStockBean(entry.getKey(), entry.getValue()));
                }
                if (outStockList != null && outStockList.size() > 0) {
                    if (StringUtil.isEmpty(selectLeakGoodsString)) {
                        tv_out_stock_tips.setText(outStockList.get(0).getLeakGoodInfo());
                        selectLeakGoodsString = outStockList.get(0).getLeakGoodInfo();
                    }
                }
            }
            double packageAmount = walmartCheckoutBean.getPackageAmount();
            if (packageAmount > 0) {
                ll_package_price_sub.setVisibility(View.VISIBLE);
                tv_package_price.setText("+￥" + PriceUtils.zHuan22(packageAmount));
            } else {
                ll_package_price_sub.setVisibility(View.VISIBLE);
                tv_package_price.setText("+￥0.00");
            }
            double freightAmount = walmartCheckoutBean.getFreightAmount();
            if (freightAmount > 0) {
                dfl_distribute_fee.setVisibility(View.VISIBLE);
                tv_distribute_fee.setText("+￥" + PriceUtils.zHuan22(freightAmount));
            } else {
                dfl_distribute_fee.setVisibility(View.VISIBLE);
                //tv_distribute_fee.setText("免运费");
                tv_distribute_fee.setText("+￥0.00");
            }
            setPaymentChannelVOList(PayGatewayInfo.getInstance().getPayGatewayListNew(payGatewayList, false, false));
            List<WalmartCheckoutBean> checkoutBeanList = new ArrayList<>();
            List<WalmartCheckoutBean> children = walmartCheckoutBean.getChildren();
            ignoreChildrenOnSummary = walmartCheckoutBean.getIgnoreChildrenOnSummary();
            if (ignoreChildrenOnSummary) {
                isSplitOrder = true;
                List<WalmartCheckoutBean.SplitOrderInformation> mpListSplitOrder = new ArrayList<>();
                if (children != null && children.size() > 0) {
                    for (WalmartCheckoutBean checkoutItem : children) {
                        WalmartCheckoutBean.SplitOrderInformation splitOrderInformation = new WalmartCheckoutBean.SplitOrderInformation();
                        List<WalmartCheckoutBean.MpList> mpList = checkoutItem.getMpList();
                        splitOrderInformation.mpList = mpList;
                        splitOrderInformation.hasNotSupportReturnPolicy = checkoutItem.getHasNotSupportReturnPolicy();
                        splitOrderInformation.orderWeight = checkoutItem.getOrderWeight();
                        splitOrderInformation.productOriginalAmount = checkoutItem.getProductOriginalAmount();
                        splitOrderInformation.num = checkoutItem.getNum();
                        splitOrderInformation.isSplit = true;
                        mpListSplitOrder.add(splitOrderInformation);
                    }
                    walmartCheckoutBean.setMpListSplitOrder(mpListSplitOrder);
                }
                checkoutBeanList.add(walmartCheckoutBean);
            } else {
                if (children != null && children.size() > 0) {
                    for (WalmartCheckoutBean checkoutItem : children) {
                        ignoreChildrenOnSummary = checkoutItem.getIgnoreChildrenOnSummary();
                        if (ignoreChildrenOnSummary) {
                            isSplitOrder = true;
                            List<WalmartCheckoutBean.SplitOrderInformation> mpListSplitOrder = new ArrayList<>();
                            List<WalmartCheckoutBean> childrenItemList = checkoutItem.getChildren();
                            if (childrenItemList != null && childrenItemList.size() > 0) {
                                for (WalmartCheckoutBean checkoutListItem : childrenItemList) {
                                    WalmartCheckoutBean.SplitOrderInformation splitOrderInformation = new WalmartCheckoutBean.SplitOrderInformation();
                                    List<WalmartCheckoutBean.MpList> mpList = checkoutListItem.getMpList();
                                    splitOrderInformation.mpList = mpList;
                                    splitOrderInformation.hasNotSupportReturnPolicy = checkoutListItem.getHasNotSupportReturnPolicy();
                                    splitOrderInformation.orderWeight = checkoutListItem.getOrderWeight();
                                    splitOrderInformation.productOriginalAmount = checkoutListItem.getProductOriginalAmount();
                                    splitOrderInformation.num = checkoutListItem.getNum();
                                    splitOrderInformation.isSplit = true;
                                    mpListSplitOrder.add(splitOrderInformation);
                                }
                                checkoutItem.setMpListSplitOrder(mpListSplitOrder);
                            }
                        }
                    }
                    checkoutBeanList.addAll(children);
                } else {
                    checkoutBeanList.add(walmartCheckoutBean);
                }
            }
            if (isSplitOrder/* || checkoutBeanList.size() > 1*/) {
                iv_split_order_tips.setVisibility(View.VISIBLE);
            }
            if (checkoutBeanList.size() == 1) {
                //单业态时，显示预计时间
                WalmartCheckoutBean.DeliveryInfo deliveryInfo = checkoutBeanList.get(0).getDeliveryInfo();
                deliveryDesc = deliveryInfo.getDeliveryDesc();
            }
            multiFloorOrdersAdapter.setNewData(checkoutBeanList);
            //设置地址
            WalmartCheckoutBean.ReceiveAddress receiver = walmartCheckoutBean.getReceiveAddress();
            setReceiverAddressInfo(receiver);

            //判断是否是多个商品，展示UI不同
            //List<CheckoutBean.MpList> mpList = checkoutBean.getMpList();
            //handlerGoodsInfo(mpList);
            //商品总额
            gtlGoodsTotal.setGoodsTotalData(walmartCheckoutBean);
            //满折满减
            promotionLayout.setData(walmartCheckoutBean);
            finalAmount = walmartCheckoutBean.getFinalAmount();
            tv_actual_price.setText(getPrice("¥" + PriceUtils.zHuan22(walmartCheckoutBean.getFinalAmount())));
            //底部价格和优惠
            bslSubmit.setBottomPriceData(walmartCheckoutBean);

            /*if (timeList.size() > 0) {
                timeList.clear();
            }
            timeList.addAll(checkoutBean.getDeliveryTimeList());

            List<CheckoutBean.MerchantList> merchantList = checkoutBean.getMerchantList();
            if (merchantList != null && merchantList.size() > 0) {
                CheckoutBean.MerchantList merchantBean = merchantList.get(0);
                if(distanceHour != -1 && distanceHour != merchantBean.geDistanceHour()){
                    distanceHourPopup(merchantBean.geDistanceHour());
                }
                distanceHour = merchantBean.geDistanceHour();
                rlRemark.setRemarkData(merchantBean);
                //联系商家电话
                storeContactMobile = merchantBean.getStoreContactMobile();

                //自提地址信息
                CheckoutBean.SelfStation selfStation = merchantBean.getSelfStation();
                if (selfStation != null) {
                    tvZiTiShopName.setText(selfStation.getOrgName());
                    tvZiTiAddress.setText(selfStation.getDetailAddress());
                }

                //类型
                *//*if (!TextUtils.isEmpty(merchantBean.getIconText())) {
                    tvShopType.setText(merchantBean.getIconText());
                    tvShopType.setVisibility(View.VISIBLE);
                    tvShopType.setBackground(TagHelper.getDrawable(merchantBean.getBgColor()));
                } else {
                    tvShopType.setVisibility(View.GONE);
                }*//*

                //商品总数
                tvMultiCount.setText("共" + merchantBean.getTotalNum() + "件商品");

                //商品金额
                tvGoodsTotalPrice.setText(PriceUtils.formatPrice(merchantBean.getAmount()));

                //判断是否是多个商品，展示UI不同
                List<CheckoutBean.ProductList> productList = merchantBean.getProductList();

                //判断是否添加处方信息
                addPrescriptionInfo(productList);

                handlerGoodsInfo(productList);

                //单店铺时把店铺信息传递到支付成功页面
                mMerchantList = merchantBean;
            }


            //设置费用信息
            setExpenseInfo(checkoutBean);

            //配送费
            dflDistributeFee.setDistributeData(checkoutBean);

            //商品总额
            gtlGoodsTotal.setGoodsTotalData(checkoutBean);

            //优惠券：
            couponLayout.setData(checkoutBean.getAllCoupon());

            //新人立减
            nclNewComers.setNewComersData(checkoutBean.getExpenseList());

            //促销金额
            promotionLayout.setData(checkoutBean);

            //发票信息
            ilInvoice.setInvoiceData(checkoutBean, SysGlobal.OperateType.TYPE_0);

            //底部价格和优惠
            bslSubmit.setBottomPriceData(checkoutBean);

            //设置省钱包
            if(!refreshExt){
                setExt(checkoutBean.getExt());
            }*/
        } catch (Exception e) {
            e.printStackTrace();
            Log.v("结算页", "e==" + e.getMessage());
            llContainer.setVisibility(View.GONE);
            //emptyView.setVisibility(View.VISIBLE);
        }
    }

    double distanceHour = -1;
    /**
     * 绑定商品信息
     */
    /*@SuppressLint("SetTextI18n")
    private void bindGoodsInfo(CheckoutBean checkoutBean) {
        if (checkoutBean == null) {
            return;
        }
        try {
            mCurrentBean = checkoutBean;
            llContainer.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            if (timeList.size() > 0) {
                timeList.clear();
            }
            timeList.addAll(checkoutBean.getDeliveryTimeList());

            //判断头部显示是否支持自提
            setHeaderStatus(checkoutBean);

            //设置地址
            CheckoutBean.Receiver receiver = checkoutBean.getReceiver();
            setReceiverAddressInfo(receiver);

            List<CheckoutBean.MerchantList> merchantList = checkoutBean.getMerchantList();
            if (merchantList != null && merchantList.size() > 0) {
                CheckoutBean.MerchantList merchantBean = merchantList.get(0);
                if(distanceHour != -1 && distanceHour != merchantBean.geDistanceHour()){
                    distanceHourPopup(merchantBean.geDistanceHour());
                }
                distanceHour = merchantBean.geDistanceHour();
                rlRemark.setRemarkData(merchantBean);
                //联系商家电话
                storeContactMobile = merchantBean.getStoreContactMobile();

                //自提地址信息
                CheckoutBean.SelfStation selfStation = merchantBean.getSelfStation();
                if (selfStation != null) {
                    tvZiTiShopName.setText(selfStation.getOrgName());
                    tvZiTiAddress.setText(selfStation.getDetailAddress());
                }

                //类型
                *//*if (!TextUtils.isEmpty(merchantBean.getIconText())) {
                    tvShopType.setText(merchantBean.getIconText());
                    tvShopType.setVisibility(View.VISIBLE);
                    tvShopType.setBackground(TagHelper.getDrawable(merchantBean.getBgColor()));
                } else {
                    tvShopType.setVisibility(View.GONE);
                }*//*
                //店铺名称
                if (!TextUtils.isEmpty(merchantBean.getStoreName())) {
                    tvShopName.setText(merchantBean.getStoreName());
                    tvShopName.setVisibility(View.VISIBLE);
                } else {
                    tvShopName.setVisibility(View.GONE);
                }

                //商品总数
                tvMultiCount.setText("共" + merchantBean.getTotalNum() + "件商品");

                //商品金额
                tvGoodsTotalPrice.setText(PriceUtils.formatPrice(merchantBean.getAmount()));

                //判断是否是多个商品，展示UI不同
                List<CheckoutBean.ProductList> productList = merchantBean.getProductList();

                //判断是否添加处方信息
                addPrescriptionInfo(productList);

                handlerGoodsInfo(productList);

                //单店铺时把店铺信息传递到支付成功页面
                mMerchantList = merchantBean;
            }


            //设置费用信息
            setExpenseInfo(checkoutBean);

            //配送费
            dflDistributeFee.setDistributeData(checkoutBean);

            //商品总额
            gtlGoodsTotal.setGoodsTotalData(checkoutBean);

            //优惠券：
            couponLayout.setData(checkoutBean.getAllCoupon());

            //新人立减
            nclNewComers.setNewComersData(checkoutBean.getExpenseList());

            //促销金额
            promotionLayout.setData(checkoutBean);

            //发票信息
            ilInvoice.setInvoiceData(checkoutBean, SysGlobal.OperateType.TYPE_0);

            //底部价格和优惠
            bslSubmit.setBottomPriceData(checkoutBean);

            //设置省钱包
            if(!refreshExt){
                setExt(checkoutBean.getExt());
            }
        } catch (Exception e) {
            e.printStackTrace();
            llContainer.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        }
    }*/

    /**
     * 设置省钱包
     */
    private void setExt(CheckoutBean.Ext ext) {
        if (ext == null || ext.getWcActivity() == null || ext.getWcActivity().isEmpty()) {
            return;
        }
        ll_buy_coupon_item.setVisibility(View.VISIBLE);
        bindBuyCoupon(ext.getWcActivity());
    }

    CouponItemAdapter couponItemAdapter;

    private void bindBuyCoupon(List<CheckoutBean.WcActivity> wcActivity) {
        if (wcActivity.size() > 0) {
            tv_save_money.setText(PriceUtils.zHuan2(wcActivity.get(0).getDeductAmount()));
        }
        couponItemAdapter = new CouponItemAdapter((ArrayList<CheckoutBean.WcActivity>) wcActivity);
        couponItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.cb_item_choice:
                    CheckoutBean.WcActivity dataItem = couponItemAdapter.getItem(position);
                    if (dataItem.getLastSelected() == 1) {
                        dataItem.setLastSelected(0);
                        activateWalletSavings("");
                        couponItemAdapter.notifyDataSetChanged();
                        return;
                    }
                    ArrayList<CheckoutBean.WcActivity> wcActivities = (ArrayList<CheckoutBean.WcActivity>) couponItemAdapter.getData();
                    for (CheckoutBean.WcActivity wcActivity1 : wcActivities) {
                        wcActivity1.setLastSelected(0);
                    }
                    dataItem.setLastSelected(1);
                    couponItemAdapter.notifyDataSetChanged();
                    break;
            }
        });
        rv_buy_coupon.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.white)
                .sizeResId(R.dimen.dp_8)
                .showLastDivider()
                .build());
        rv_buy_coupon.setAdapter(couponItemAdapter);
    }

    class CouponItemAdapter extends BaseQuickAdapter<CheckoutBean.WcActivity, BaseViewHolderExt> {
        public CouponItemAdapter(@Nullable ArrayList<CheckoutBean.WcActivity> data) {
            super(R.layout.include_checkout_save_money_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CheckoutBean.WcActivity item) {

            int screenWidth = ScreenUtils.getScreenWidth();
            int itemWidth = screenWidth / 2 - ScreenUtils.dp2px(26);
            ImageView imageView = helper.getView(R.id.iv_coupon_picture);
            Glide.with(HomeCheckoutFragment.this).asBitmap().load(item.getActivityImg()).into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                    LinearLayout ll_buy_coupon_item_item = helper.getView(R.id.ll_buy_coupon_item_item);
                    if (ll_buy_coupon_item_item != null) {
                        ViewGroup.LayoutParams params = ll_buy_coupon_item_item.getLayoutParams();
                        params.width = itemWidth;
                        ll_buy_coupon_item_item.setLayoutParams(params);
                        imageView.setImageBitmap(resource);
                    }
                }
            });

            if (item.getLastSelected() == 1) {
                tv_save_money.setText(PriceUtils.zHuan2(item.getDeductAmount()));
                activateWalletSavings(item.getActivityCode());
            }
            TextView cb_item_choice = helper.getView(R.id.cb_item_choice);
            cb_item_choice.setSelected(item.getLastSelected() == 1);

            helper.setText(R.id.tv_price, getPrice2("¥" + PriceUtils.zHuan2(item.getThreshold())))
                    .addOnClickListener(R.id.cb_item_choice);
        }
    }

    private void activateWalletSavings(String activityCode) {
        Map<String, Object> options = getOptions();
        Ext ext = new Ext();
        ext.setActivityCode(activityCode);
        options.put("ext", ext);
        RetrofitClient.getInstance()
                .getNewApiService()
                .activateWalletSavings(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if ("0".equals(result.getCode())) {
                        refreshOrderSureInfo(true, true);
                    } else {
                        showToast(result.getMessage());
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private SpannableString getPrice2(String price) {
        SpannableString spanColor = new SpannableString(price);
        if (price.contains(".")) {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }

    /**
     * 设置费用信息
     */
    private void setExpenseInfo(CheckoutBean checkoutBean) {
        List<CheckoutBean.ExpenseList> expenseList = checkoutBean.getExpenseList();
        for (CheckoutBean.ExpenseList list : expenseList) {
            if ("包装费".equals(list.getLabel())) {
                if (!TextUtils.isEmpty(list.getValue()) && Double.parseDouble(list.getValue()) <= 0) {
                    llPackerFee.setVisibility(View.GONE);
                } else {
                    llPackerFee.setVisibility(View.VISIBLE);
                }
                tvPackerFee.setText(list.getOperator() + PriceUtils.formatPrice(list.getValue()));
            }
        }
    }

    /**
     * 设置收货地址信息
     */
    private void setReceiverAddressInfo(WalmartCheckoutBean.ReceiveAddress receiver) {
        if (receiver != null) {
            tvAdd.setVisibility(View.GONE);
            /*if (receiver.getBubble() && !isClickBubble) {
                rlDistributeAddressInfo.setVisibility(View.GONE);
                ly_show_bubble.setVisibility(View.VISIBLE);
                bubbleReceiver = receiver;
                setShopPopover(receiver);
                return;
            }*/
            ly_show_bubble.setVisibility(View.GONE);
            rlDistributeAddressInfo.setVisibility(View.VISIBLE);
            tvMobile.setText(receiver.getMobile());
            tvConsignee.setText(receiver.getUserName());
            String detailAddress = receiver.getDetailAddress();
            if (!TextUtils.isEmpty(receiver.getAddressLabel())) {
                tv_address_type.setVisibility(View.VISIBLE);
                tv_address_type.setText(receiver.getAddressLabel());
            } else {
                tv_address_type.setVisibility(View.GONE);
            }
            tv_distribute_num.setText(receiver.getProvinceName() + " " + receiver.getCityName() + " " + receiver.getRegionName());
            String detail = detailAddress;
            if (detailAddress != null) {
                String[] arrs = detailAddress.split(" ");
                if (arrs != null && arrs.length >= 3) {
                    detail = arrs[1] + arrs[2];
                }
            }
            tvDistributeAddress.setText(detail);
        } else {
            tvAdd.setVisibility(View.VISIBLE);
            rlDistributeAddressInfo.setVisibility(View.GONE);
            ly_show_bubble.setVisibility(View.GONE);
        }
    }

    //设置气泡信息
    private void setShopPopover(CheckoutBean.Receiver receiver) {
        String detailAddress = receiver.getDetailAddress();
        tv_distribute_address_bubble.setText(detailAddress);
        tv_consignee_phone.setText(receiver.getName() + " " + receiver.getMobile());
    }

    /**
     * 处理商品信息
     */
    /*private void handlerGoodsInfo(List<CheckoutBean.MpList> productList) {
        if (productList != null && productList.size() > 1) {
            //多商品类表信息
            DataHolder.getInstance().setProductList(productList);

            //多个商品
            for (ImageView multiCover : ivMultiCovers) {
                multiCover.setVisibility(View.GONE);
            }
            for (int i = 0; i < productList.size(); i++) {
                if (i >= 3) {
                    break;
                }
                CheckoutBean.MpList productBen = productList.get(i);
            }
        } else if (productList != null && productList.size() > 0) {
            //单个商品信息
            CheckoutBean.MpList productBean = productList.get(0);

            Glide.with(getContext()).load(productBean.getPicUrl()).fitCenter().into(ivGoodsCover);
            tvGoodsName.setText(productBean.getMpName());

            //规格
            StringBuilder builderTag = new StringBuilder();
            *//*for (CheckoutBean.PropertyTagBean tag : productBean.getPropertyTags()) {
                builderTag.append(tag.getName()).append(":").append(tag.getValue()).append(" ");
            }*//*
     *//*if (TextUtils.isEmpty(builderTag.toString())) {
                tvGoodsSpecs.setVisibility(View.GONE);
            } else {
                if (!TextUtils.isEmpty(productBean.getCheckProductAttr())) {
                    tvGoodsSpecs.setText(builderTag.toString() + "," + productBean.getCheckProductAttr());
                } else {
                    tvGoodsSpecs.setText(builderTag.toString());
                }

                tvGoodsSpecs.setVisibility(View.VISIBLE);
            }*//*
            //商品价格
            tvGoodsPrice.setText(PriceUtils.formatPrice(productBean.getFinalPrice()));

            //划线价
            if (productBean.getSalePrice() > productBean.getFinalPrice()) {
                tvGoodsMarketPrice.setVisibility(View.VISIBLE);
                tvGoodsMarketPrice.setText(PriceUtils.formatPrice(productBean.getSalePrice()));
                tvGoodsMarketPrice.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                tvGoodsMarketPrice.setVisibility(View.GONE);
                tvGoodsCount.setText("x" + productBean.getNum());
            }
            //商品数量
            tvGoodsCount.setText("x" + productBean.getNum());
        }
    }*/
    @Override
    public boolean onBackPressedSupport() {
        confirmCancelSettlement();
        return true;
    }

    /**
     * 显示提货地址弹框
     */
    private void showShipperPoint() {
        //店铺id
        String storeId = "";
        //自提地址id
        int selfPositionId = 0;
        //订单id
        int id = 0;
        if (mCurrentBean != null) {
            List<CheckoutBean.DeliveryModeListBean> deliveryModeList = mCurrentBean.getMerchantDeliveryModeList();
            if (deliveryModeList != null && !deliveryModeList.isEmpty()) {
                CheckoutBean.DeliveryModeListBean modeBean = deliveryModeList.get(0);
                storeId = modeBean != null ? modeBean.getStoreId() + "" : "";
            }

            List<CheckoutBean.MerchantList> merchantList = mCurrentBean.getMerchantList();
            if (merchantList != null && !merchantList.isEmpty()) {
                id = merchantList.get(0).getId();
                CheckoutBean.SelfStation selfStation = merchantList.get(0).getSelfStation();
                selfPositionId = selfStation != null ? (int) selfStation.getId() : 0;
            }
        }
        shipperPointDialog = new SelectShipperPointDialog(getContext(), storeId, selfPositionId);
        shipperPointDialog.setOrderId(id);

        shipperPointDialog.setUpdateCallBack(new SelectShipperPointDialog.UpdateCallBack() {
            @Override
            public void onCallBack(MerchantSelfBean selfStation) {
                refreshOrderSureInfo(false, true);
            }
        });
        if (!shipperPointDialog.isShowing()) {
            shipperPointDialog.show();
        }
    }

    /**
     * 显示配送时间选择
     * 1 配送上门 2 到店自提
     */
    private void showDeliveryTime(boolean isZiTi) {
        /*timeListDialog = new DeliveryTimeListDialog(getContext());
        timeListDialog.setTimeData(timeList);
        timeListDialog.setZiTiStr(isZiTi);
        timeListDialog.setUpdateTimeCallBack(new DeliveryTimeListDialog.UpdateTimeCallBack() {
            @Override
            public void onCallBack(CheckoutBean.OptionalBean data) {
                //advanceFlag == 0  一小时送达
                if (data == null) {
                    return;
                }
                if ("1".equals(switchType)) {
                    isResetSelectTime = true;
                    //配送上门
                    tvReachTime.setText(*//*data.getAdvanceFlag() == 0 ? "一小时送达" : *//*data.getDateName() + data.getTimeEndStr());
                    tvReachTimeTitle.setText("期望送达时间");
                    tv_support_reservation.setVisibility(View.GONE);
                } else if ("2".equals(switchType)) {
                    isResetSelectTime = false;
                    //到店自提
                    tvZiTiReachTime.setText(*//*data.getAdvanceFlag() == 0 ? "一小时送达" : *//*data.getDateName() + data.getTimeEndStr());
                }
                refreshOrderSureInfo();
            }
        });
        if (!timeListDialog.isShowing()) {
            timeListDialog.show();
        }*/
    }

    private void doContactCustomerService() {
        //联系商家tab点击
        if (connectBeans.size() == 1 && !TextUtils.isEmpty(telPhone1)) {
            doContractMerchant(telPhone1);
        } else if (connectBeans.size() > 1) {
            ConnectPop connectPop = new ConnectPop(this);
            connectPop.setData(connectBeans);
            connectPop.showPopupWindow();
        }
    }

    /**
     * 联系商家 拨打商家电话
     *
     * @param mobile 手机号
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

    //优惠券弹框点击确认按钮监听
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onDepositBindSuccessEvent(OrderCouponSelectEvent event) {
        if (event != null) {
            if (couponListDialog != null) {
                couponListDialog.dismiss();
            }
            couponLayout.setSelectCouponStatus(!TextUtils.isEmpty(event.getCouponCode()));
            refreshOrderSureInfo();
        }
    }

    /**
     * 显示开发票弹框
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
                    refreshOrderSureInfo();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            try {
                switch (requestCode) {
                    case REQUEST_CODE_ADD_ADDRESS:
                        if ("1".equals(switchType)) {
                            //配送地址
                            AddressInfo addressInfo = data.getParcelable(AddressEditFragment.EDIT_ADDRESS_INFO);
                            if (addressInfo != null) {
                                saveReceiveAddress(addressInfo.receiverId);
                            }
                        }
                        break;

                    case REQUEST_CODE_PRESCRIPTION:
                        //增加药品处方信息回调
                        PrescriptionInfoBean infoBean = data.getParcelable(HomePrescriptionInfoFragment.EDIT_PRESCRIPTION_INFO);
                        if (infoBean != null) {
                            mInfoBean = infoBean;
                        }
                        tvPrescriptionTitle.setText("已提交处方信息");
                        tvPrescriptionDesc.setText("医生会根据您的问诊信息，开具相应电子处方");
                        tvAddPrescription.setText("查看");
                        //刷新页面数据
                        refreshOrderSureInfo();

                        break;

                    case REQUEST_CODE_SELECT_ADDRESS:
                        //刷新数据 配送地址
                        refreshOrderSureInfo();
                        break;
                    default:
                        throw new IllegalStateException("Unexpected value: " + requestCode);
                }
            } catch (Exception e) {
                e.printStackTrace();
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

    public void distanceHourPopup(double distanceHour) {
        new DeliveryTimePopup(getContext())
                .setContent(PriceUtils.zHuan2(distanceHour) + "小时")
                .showPopupWindow();
    }

    private List<PaymentChannelVO> paymentChannelList;

    public void setPaymentChannelVOList(List<PaymentChannelVO> paymentChannelVOList) {
        paymentChannelList = paymentChannelVOList;
        Log.v("daasaaa", "==" + paymentChannelVOList);
        Log.v("daasaaa", "==" + paymentChannelVOList.size());
        if (paymentChannelVOList == null) {
            return;
        }
        PaymentChannelVO choiceOuterChannel = null;
        if (mRechargeChannelItemAdapter.getChoiceOuterChannel() != null) {
            choiceOuterChannel = getChoiceOuterChannel(mRechargeChannelItemAdapter.getChoiceOuterChannel());
        } else if (mRechargeChannelItemPopupAdapter.getChoiceOuterChannel() != null) {
            choiceOuterChannel = getChoiceOuterChannel(mRechargeChannelItemPopupAdapter.getChoiceOuterChannel());
        }

        if (choiceOuterChannel == null) {
            //默认勾选第一个
            if (paymentChannelList.size() > 0) {
                paymentChannelList.get(0).setChoice(true);
                refreshSelectedPayment(paymentChannelList.get(0));
                refreshSelectedPopupPayment(paymentChannelList.get(0));
            }
        }

        /*mRechargeChannelItemAdapter.setNewData(paymentChannelList);
        mRechargeChannelItemPopupAdapter.setNewData(paymentChannelList);*/
    }

    private PaymentChannelVO getChoiceOuterChannel(PaymentChannelVO choiceOuterChannel) {
        for (PaymentChannelVO item : paymentChannelList) {
            if (choiceOuterChannel.getApp_display_name().equals(item.getApp_display_name())) {

                return item;
            }
        }

        return null;
    }

    public class RechargeChannelItemAdapter extends BaseQuickAdapter<PaymentChannelVO, BaseViewHolderExt> {
        private PaymentChannelVO choiceOuterChannel;
        private final boolean isUserTriggered = true; // 默认是用户触发的

        public RechargeChannelItemAdapter(@Nullable List<PaymentChannelVO> data) {
            super(R.layout.popup_recharge_channel_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PaymentChannelVO item) {
            Log.v("daasaaa", "2==" + item.getApp_display_name());
            CheckBox cb_item_choice = helper.getView(R.id.cb_item_choice);
            if (PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(item.getApp_id())) {
                if (item.getWftGiftCardStatus() == 0) {
                    helper.setText(R.id.tv_gift_card_tips, "无购物卡，可前往沃尔玛卡包小程序绑定");
                    cb_item_choice.setEnabled(false);
                    cb_item_choice.setClickable(false);
                } else if (item.getWftGiftCardStatus() == 1) {
                    double wftGiftCardBalanceTotal = item.getWftGiftCardBalanceTotal();
                    if (wftGiftCardBalanceTotal >= finalAmount) {
                        cb_item_choice.setEnabled(true);
                        cb_item_choice.setClickable(true);
                    } else {
                        cb_item_choice.setEnabled(false);
                        cb_item_choice.setClickable(false);
                    }
                    String ye = "当前可用余额（" + "<b><font color='#111314'>" + "¥" + PriceUtils.zHuan22(wftGiftCardBalanceTotal) + "</font></b>" + "）";
                    helper.setText(R.id.tv_gift_card_tips, Html.fromHtml(ye));
                }
            } else {
                cb_item_choice.setEnabled(true);
                cb_item_choice.setClickable(true);
            }
            cb_item_choice.setChecked(item.isChoice());
            helper.loadImage(R.id.iv_logo, getContext(), item.getImg())
                    .setText(R.id.tv_promotion_msg, item.getApp_des())
                    .setGone(R.id.tv_promotion_msg, !TextUtils.isEmpty(item.getApp_des()))
                    .setGone(R.id.tv_gift_card_tips, PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(item.getApp_id()))
                    .setText(R.id.tv_channel_name, item.getApp_display_name())
                    .setOnClickListener(R.id.cb_item_choice, (view) -> {

                        if (item.equals(choiceOuterChannel)) {
                            cb_item_choice.setChecked(true); // 重新设置为选中状态
                        } else {
                            final List<PaymentChannelVO> data = getData();
                            for (PaymentChannelVO channelItem : data) {
                                channelItem.setChoice(false);
                            }
                            item.setChoice(true);
                            choiceOuterChannel = item;
                            notifyDataSetChanged();
                        }
                        refreshSelectedPopupPayment(choiceOuterChannel);
                    }).setOnClickListener(R.id.tv_promotion_msg, (view) -> {
                        if (StringUtil.isEmpty(item.getMsgDesc()) && StringUtil.isEmpty(item.getMsgUrl())) {
                            return;
                        }
                        new PaymentTipsPopup(getContext())
                                .setImg(item.getMsgUrl())
                                .setContent(item.getMsgDesc())
                                .setRightText("我知道了")
                                .showPopupWindow();
                    });
            View line = helper.getView(R.id.v_line);
            if (helper.getAbsoluteAdapterPosition() == payGatewayList.size() - 1) {
                line.setVisibility(View.GONE);
            } else {
                line.setVisibility(View.VISIBLE);
            }
        }

        public PaymentChannelVO getChoiceOuterChannel() {
            return choiceOuterChannel;
        }

        public void setChoiceOuterChannelCancel(PaymentChannelVO choiceOuter) {
            choiceOuterChannel = choiceOuter;
        }
    }

    public class RechargeChannelItemPopupAdapter extends BaseQuickAdapter<PaymentChannelVO, BaseViewHolderExt> {
        private PaymentChannelVO choiceOuterChannel;

        public RechargeChannelItemPopupAdapter(@Nullable List<PaymentChannelVO> data) {
            super(R.layout.popup_recharge_channel_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PaymentChannelVO item) {
            Log.v("daasaaa", "2==" + item.getApp_display_name());
            CheckBox cb_item_choice = helper.getView(R.id.cb_item_choice);
            if (PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(item.getApp_id())) {
                if (item.getWftGiftCardStatus() == 0) {
                    helper.setText(R.id.tv_gift_card_tips, "无购物卡，可前往沃尔玛卡包小程序绑定");
                    cb_item_choice.setEnabled(false);
                    cb_item_choice.setClickable(false);
                } else if (item.getWftGiftCardStatus() == 1) {
                    double wftGiftCardBalanceTotal = item.getWftGiftCardBalanceTotal();
                    if (wftGiftCardBalanceTotal >= finalAmount) {
                        cb_item_choice.setEnabled(true);
                        cb_item_choice.setClickable(true);
                    } else {
                        cb_item_choice.setEnabled(false);
                        cb_item_choice.setClickable(false);
                    }
                    String ye = "当前可用余额（" + "<b><font color='#111314'>" + "¥" + PriceUtils.zHuan22(wftGiftCardBalanceTotal) + "</font></b>" + "）";
                    helper.setText(R.id.tv_gift_card_tips, Html.fromHtml(ye));
                }
            } else {
                cb_item_choice.setEnabled(true);
                cb_item_choice.setClickable(true);
            }
            cb_item_choice.setChecked(item.isChoice());
            helper.loadImage(R.id.iv_logo, getContext(), item.getImg())
                    .setText(R.id.tv_promotion_msg, item.getApp_des())
                    .setGone(R.id.tv_promotion_msg, !TextUtils.isEmpty(item.getApp_des()))
                    .setGone(R.id.tv_gift_card_tips, PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(item.getApp_id()))
                    .setText(R.id.tv_channel_name, item.getApp_display_name())
                    .setOnClickListener(R.id.cb_item_choice, (view) -> {

                        if (item.equals(choiceOuterChannel)) {
                            cb_item_choice.setChecked(true); // 重新设置为选中状态
                        } else {
                            final List<PaymentChannelVO> data = getData();
                            for (PaymentChannelVO channelItem : data) {
                                channelItem.setChoice(false);
                            }
                            item.setChoice(true);
                            choiceOuterChannel = item;
                            notifyDataSetChanged();
                        }
                        refreshSelectedPayment(choiceOuterChannel);
                    }).setOnClickListener(R.id.tv_promotion_msg, (view) -> {
                        if (StringUtil.isEmpty(item.getMsgDesc()) && StringUtil.isEmpty(item.getMsgUrl())) {
                            return;
                        }
                        new PaymentTipsPopup(getContext())
                                .setImg(item.getMsgUrl())
                                .setContent(item.getMsgDesc())
                                .setRightText("我知道了")
                                .showPopupWindow();
                    });
            helper.setGone(R.id.v_line, helper.getAbsoluteAdapterPosition() != (mData.size() - 1));
        }

        public PaymentChannelVO getChoiceOuterChannel() {
            return choiceOuterChannel;
        }

        public void setChoiceOuterChannelCancel(PaymentChannelVO choiceOuter) {
            choiceOuterChannel = choiceOuter;
        }
    }

    //刷新选中的支付方式
    public void refreshSelectedPayment(PaymentChannelVO choiceOuterChannel) {
        String paymentString = choiceOuterChannel.getApp_display_name();
        tv_wechat_icon.setText(paymentString);
        String iconUrl = choiceOuterChannel.getImg();
        if (!StringUtil.isEmpty(iconUrl)) {
            iv_pay_type_icon.setVisibility(View.VISIBLE);
            Glide.with(getContext()).load(iconUrl).into(iv_pay_type_icon);
        }
        mRechargeChannelItemAdapter.setChoiceOuterChannelCancel(choiceOuterChannel);
        mRechargeChannelItemAdapter.setNewData(paymentChannelList);
    }

    //刷新弹窗选中的支付方式
    public void refreshSelectedPopupPayment(PaymentChannelVO choiceOuterChannel) {
        String paymentString = choiceOuterChannel.getApp_display_name();
        tv_wechat_icon.setText(paymentString);
        String iconUrl = choiceOuterChannel.getImg();
        if (!StringUtil.isEmpty(iconUrl)) {
            iv_pay_type_icon.setVisibility(View.VISIBLE);
            Glide.with(getContext()).load(iconUrl).into(iv_pay_type_icon);
        }
        mRechargeChannelItemPopupAdapter.setChoiceOuterChannelCancel(choiceOuterChannel);
        mRechargeChannelItemPopupAdapter.setNewData(paymentChannelList);
    }

    String choiceOuterAppId = "";

    public void getItemCateData() {
        Map<String, Object> options = new HashMap<>();
        final PaymentChannelVO choiceOuterChannel = mRechargeChannelItemAdapter.getChoiceOuterChannel();
        final PaymentChannelVO choiceOuterChannelPopup = mRechargeChannelItemPopupAdapter.getChoiceOuterChannel();
        if (choiceOuterChannel != null) {
            long paymentConfigId = choiceOuterChannel.getPaymentConfigId();
            options.put("paymentConfigId", paymentConfigId);
            choiceOuterAppId = choiceOuterChannel.getApp_id();
        } else if (choiceOuterChannelPopup != null) {
            long paymentConfigId = choiceOuterChannelPopup.getPaymentConfigId();
            options.put("paymentConfigId", paymentConfigId);
            choiceOuterAppId = choiceOuterChannelPopup.getApp_id();
        }
        options.put("activityPlatform", "1");
        options.put("orderCode", orderCode);
        options.put("orderAmount", orderAmount);
        options.put("userAgent", "APP");
        if (!StringUtil.isEmpty(wftGitfCardPwd)) {
            options.put("wftGitfCardPwd", RSAEncryption.getRSAEncryption(version, publicKey, wftGitfCardPwd));
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .payAdd(options)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    Log.v("===dsaaaaa==", PaymentChannelVO.TYPE_ALI_PAY + "===daasaaa2==" + choiceOuterAppId);
                    if (PaymentChannelVO.TYPE_ALI_PAY.equals(choiceOuterAppId) || PaymentChannelVO.TYPE_WE_CHAT.equals(choiceOuterAppId)) {
                        PaymentHelper.getInstance().paymentByChannel(choiceOuterAppId, result, getActivity(), false);
                    } else if (PaymentChannelVO.TYPE_DD_YL_YSF.equals(choiceOuterAppId)) {
                        Log.v("dsaaaaa", "result==" + result);
                        JSONObject jsonObject = JSONObject.parseObject(result);
                        JSONObject dataJSON = jsonObject.getJSONObject("data");
                        JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                        String od = paymentMessageJSON.getString("mweb_url");
                        String respReserved = paymentMessageJSON.getString("respReserved");
                        if (AppUtil.isUnionPayInstalled(getContext())) {
                            checkoutYSFOrderPay(respReserved);
                        } else {
                            showToast("未安装云闪付APP");
                            startWithPop(PaymentResultFragment.newInstance(orderCode, mMerchantList, orderAmount + "",
                                    false, deliveryDesc, walmartCheckoutBean, choiceOuterAppId, "", MainFragment.TAB_INDEX_CART,
                                    BuriedPointConstantPath.orderCreate, "结算页"));
                        }
                    } else if (PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(choiceOuterAppId)) {
                        JSONObject jsonObject = JSONObject.parseObject(result);
                        JSONObject dataJSON = jsonObject.getJSONObject("data");
                        String payStatus = "";
                        String payResult = "";
                        if (dataJSON != null) {
                            JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                            payStatus = paymentMessageJSON.getString("payStatus");
                            payResult = paymentMessageJSON.getString("payResult");
                        }
                        String message = jsonObject.getString("message");
                        if ("PAY_SUCCESS".equals(payStatus)) {
                            showToast(payResult);
                            startWithPop(PaymentResultFragment.newInstance(orderCode, mMerchantList, orderAmount + "",
                                    true, deliveryDesc, walmartCheckoutBean, choiceOuterAppId, message, MainFragment.TAB_INDEX_CART,
                                    BuriedPointConstantPath.orderCreate, "结算页"));
                        } else {
                            showToast(message);
                            startWithPop(PaymentResultFragment.newInstance(orderCode, mMerchantList, orderAmount + "",
                                    false, deliveryDesc, walmartCheckoutBean, choiceOuterAppId, message, MainFragment.TAB_INDEX_CART,
                                    BuriedPointConstantPath.orderCreate, "结算页"));
                        }
                    }
                }, throwable -> {
                    hideLoading();
                    EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_FAIL));
                });
    }

    private void checkoutYSFOrderPay(String appPayRequest) {
        Utils.setPackageName(getContext().getPackageName());
        Intent intent = new Intent(getContext(), MainActivity.class);
        intent.putExtra("orderInfo", appPayRequest);
        //mode 01 测试 00 生产
        intent.putExtra("mode", "00");
        // orderInfo 为 Json 字符串。
        startActivity(intent);
    }

    String version;
    String publicKey;

    private void getEncryption() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getEncryption()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result != null && result.getData() != null) {
                        version = result.getData().getVersion();
                        publicKey = result.getData().getPublicKey();
                        submitorderPost();
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    String orderCode = "";
    double orderAmount;

    public void submitorderPost() {
        showLoading();
        String positioner = ShareInfo.getInstance().getPositioner();
        Map<String, Object> options = new HashMap<>();
        options.put("activityPlatform", "1");
        options.put("sessionId", sessionId);
        options.put("positioner", positioner);
        if (checkoutInfo != null) {
            options.put("businessType", 1);//普通购物车结算
        } else {
            options.put("businessType", 10);//快速购买
        }
        options.put("checkedNotSupportReturnPolicy", 1);
        RetrofitClient.getInstance()
                .getNewApiService()
                .submitorderPost(options)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result == null) {
                        hideLoading();
                        return;
                    }
                    if (result.getData() != null) {
                        orderCode = result.getData().getOrderCode();
                        orderAmount = result.getData().getOrderAmount();
                        getItemCateData();
                    } else {
                        confirmCancelCatDialog(code, result.getMessage());
                        hideLoading();
                    }

                }, throwable -> {
                    hideLoading();
                });
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayEvent(PayEvent event) {
        if (!PaymentHelper.getInstance().isRecharge()) {
            switch (event.getType()) {
                case PayEvent.TYPE_PAY_SUCCESS:
                    showToast("支付成功");
                    startWithPop(PaymentResultFragment.newInstance(orderCode, mMerchantList, orderAmount + "",
                            true, deliveryDesc, walmartCheckoutBean, choiceOuterAppId, "", MainFragment.TAB_INDEX_CART,
                            BuriedPointConstantPath.orderCreate, "结算页"));
                    break;
                case PayEvent.TYPE_PAY_FAIL:
                    //cancelOrder();
                    showToast("支付失败");
                    startWithPop(PaymentResultFragment.newInstance(orderCode, mMerchantList, orderAmount + "",
                            false, deliveryDesc, walmartCheckoutBean, choiceOuterAppId, "", MainFragment.TAB_INDEX_CART,
                            BuriedPointConstantPath.orderCreate, "结算页"));
                    break;
                case PayEvent.TYPE_PAY_CANCEL:
//                    EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_MINE));
//                    startWithPopTo(OrderFragment.newInstance(OrderFragment.TYPE_ALL, false), MainFragment.class, false);
                    startWithPop(PaymentResultFragment.newInstance(orderCode, mMerchantList, orderAmount + "",
                            false, deliveryDesc, walmartCheckoutBean, choiceOuterAppId, PayEvent.PAY_CANCEL_MESSAGE, MainFragment.TAB_INDEX_CART,
                            BuriedPointConstantPath.orderCreate, "结算页"));
                    showToast("支付取消");
                    break;
            }
        }
    }

    private void deliveryUpdate(long orderId) {
        DialogUtil.showYJGLoadingDialog(getContext());
        String positioner = ShareInfo.getInstance().getPositioner();
        Map<String, Object> options = getOptions();
        options.put("positioner", positioner);
        options.put("orderId", orderId);
        options.put("code", code);
        options.put("subCode", subCode);
        options.put("estimateDate", estimateDate);
        options.put("estimateStartTime", estimateStartTime);
        options.put("estimateEndTime", estimateEndTime);
        options.put("sessionId", sessionId);
        options.put("activityPlatform", 1);
        options.put("businessType", 1);//普通购物车结算
        HttpObserver<WalmartCheckoutBean> httpObserver = new HttpObserver<WalmartCheckoutBean>(_mActivity) {
            @Override
            public void onSuccess(WalmartCheckoutBean walmartCheckoutBean) {
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("dsaassss", "onSuccess==");
                bindGoodsInfo(walmartCheckoutBean);
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("dsaassss", "message==" + message);
                //llContainer.setVisibility(View.GONE);
                //emptyView.setVisibility(View.VISIBLE);
                confirmCancelCatDialog(code, message);
                //llContainer.setVisibility(View.VISIBLE);
            }
        };
        //设置网络请求错误不提示toast
        httpObserver.setToastErro(false);
        RetrofitClient.getInstance().getNewApiService()
                .deliveryUpdate(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(httpObserver);
    }

    private void specifyLocationUpdate(long orderId) {
        DialogUtil.showYJGLoadingDialog(getContext());
        String positioner = ShareInfo.getInstance().getPositioner();
        Map<String, Object> options = getOptions();
        options.put("positioner", positioner);
        options.put("orderId", orderId);
        options.put("sessionId", sessionId);
        if (checkPlaceItem == null && checkScopeItem == null) {
            options.put("enable", false);
        } else {
            options.put("enable", true);
        }
        if (checkPlaceItem != null && checkScopeItem == null) {
            options.put("placeCode", checkPlaceItem.getCode());
            options.put("scopeCode", "2");
        }
        if (checkPlaceItem != null && checkScopeItem != null) {
            options.put("placeCode", checkPlaceItem.getCode());
            options.put("scopeCode", checkScopeItem.getCode());
        }
        options.put("activityPlatform", 1);
        options.put("businessType", 1);//普通购物车结算
        HttpObserver<WalmartCheckoutBean> httpObserver = new HttpObserver<WalmartCheckoutBean>(_mActivity) {
            @Override
            public void onSuccess(WalmartCheckoutBean walmartCheckoutBean) {
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("dsaassss", "onSuccess==");
                bindGoodsInfo(walmartCheckoutBean);
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("dsaassss", "message==" + message);
                //llContainer.setVisibility(View.GONE);
                //emptyView.setVisibility(View.VISIBLE);
                confirmCancelCatDialog(code, message);
                //llContainer.setVisibility(View.VISIBLE);
            }
        };
        //设置网络请求错误不提示toast
        httpObserver.setToastErro(false);
        RetrofitClient.getInstance().getNewApiService()
                .specifylocationUpdate(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(httpObserver);
    }

    private void leakGoodUpdate(String leakGoodCode) {
        DialogUtil.showYJGLoadingDialog(getContext());
        String positioner = ShareInfo.getInstance().getPositioner();
        Map<String, Object> options = getOptions();
        options.put("positioner", positioner);
        options.put("leakGoodCode", leakGoodCode);
        options.put("sessionId", sessionId);
        options.put("activityPlatform", 1);
        options.put("businessType", 1);//普通购物车结算

        HttpObserver<WalmartCheckoutBean> httpObserver = new HttpObserver<WalmartCheckoutBean>(_mActivity) {
            @Override
            public void onSuccess(WalmartCheckoutBean walmartCheckoutBean) {
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("dsaassss", "onSuccess==");
                bindGoodsInfo(walmartCheckoutBean);
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("dsaassss", "message==" + message);
                //llContainer.setVisibility(View.GONE);
                //emptyView.setVisibility(View.VISIBLE);
                confirmCancelCatDialog(code, message);
                //llContainer.setVisibility(View.VISIBLE);
            }
        };
        //设置网络请求错误不提示toast
        httpObserver.setToastErro(false);
        RetrofitClient.getInstance().getNewApiService()
                .leakGoodUpdate(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(httpObserver);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onLoginSuccess(AddressChangeSuccessEvent event) {
        switch (event.getType()) {
            case AddressChangeSuccessEvent.TYPE_CHANGE_SUCCESS:
                //修改地址成功
                Log.v("结算页", "修改地址成功");
                ISupportFragment fragment = getTopFragment();
                if (fragment instanceof ShopAddressSelectFragment) {
                    CheckStore();
                }
                break;
        }
    }

    // 假设这是你的Activity或Fragment中的方法
    private PopupWindow showPopupAboveView(View anchorView) {
        // 加载自定义布局
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View popupView = inflater.inflate(R.layout.check_the_prompt, null);

        // 创建PopupWindow
        PopupWindow popupWindow = new PopupWindow(popupView, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        popupWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT)); // 设置背景透明
        popupWindow.setFocusable(true); // 获取焦点
        popupWindow.setOutsideTouchable(true); // 允许外部触摸以关闭弹窗

        // 获取锚点视图的位置和尺寸
        int[] location = new int[2];
        anchorView.getLocationOnScreen(location);
        Rect anchorRect = new Rect();
        anchorView.getGlobalVisibleRect(anchorRect);

        // 计算弹窗的宽度（这里假设你希望弹窗宽度与锚点视图相同）
        int popupWidth = anchorRect.width(); // 或者使用WRAP_CONTENT

        // 计算弹窗的高度（这里需要预先知道弹窗布局的高度，或者使用测量方法来获取）
        // 假设你已经知道弹窗的高度，或者通过某种方式获取了它
        int popupHeight = 80;// ...（设置为具体高度或通过测量获取）

        // 如果使用WRAP_CONTENT，你需要先测量popupView的高度
        // ViewTreeObserver.OnPreDrawListener可以帮助你在布局完成前获取高度
        // 但这通常更复杂，所以这里我们假设你已经有了高度值

        // 计算弹窗的显示位置
        int popupX = location[0]; // 或者 location[0] + (anchorRect.width() - popupWidth) / 2 来水平居中
        int popupY = location[1] - popupHeight - (int) (getResources().getDisplayMetrics().density * 16); // 留出一些间距

        // 如果不希望水平居中，而是希望弹窗的某个边缘与锚点视图的某个边缘对齐
        // 可以调整popupX的值，例如：popupX = location[0]; 将弹窗的左边缘与锚点视图的左边缘对齐

        // 显示PopupWindow
        popupWindow.showAtLocation(anchorView.getRootView(), 0, popupX, popupY);

        // 设置PopupWindow的触摸事件监听器（可选）
        // ...
        return popupWindow;
    }

    private PayPassDialog dialog;
    private PayPassView payViewPass;
    private String wftGitfCardPwd;

    private void payDialog() {
        dialog = new PayPassDialog(getContext());
        payViewPass = dialog.getPayViewPass();
        if (payViewPass != null) {
            payViewPass.setPayClickListener(new PayPassView.OnPayClickListener() {
                @Override
                public void onPassFinish(String password) {
                    //6位输入完成回调
                    wftGitfCardPwd = password;
                    dialog.dismiss();
                    //submitorderPost();
                    //加密
                    getEncryption();
                }

                @Override
                public void onPayClose() {
                    dialog.dismiss();
                    //关闭回调
                }

                @Override
                public void onPayForget() {
                    dialog.dismiss();
                }
            });
        }
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if (!StringUtil.isEmpty(price) && price.contains(".")) {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEventMainThread(KeyboardVisibleEvent event) {
        //Toast.makeText(getContext(), event.isVisible ? "键盘弹起" : "键盘收起", Toast.LENGTH_SHORT).show();
//        Log.v("dsaaaaa", "reMake==xxx" + event.isVisible);
//        if (event.isVisible) {
//            return;
//        }
//        try {
//            Log.v("dsaaaaa", "reMake==");
//            if (!StringUtil.isEmpty(reMake)) {
//                remarkUpdate();
//            } else {
//                if(reMakeEditText!=null&&reMakeEditText.getText()!=null){
//                    var text=reMakeEditText.getText().toString();
//                    if(!TextUtils.isEmpty(text)) {
//                        reMake=text;
//                        remarkUpdate();
//                        return;
//                    }
//                }
//                reMake = "";
//                remarkUpdate();
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }

    private void remarkUpdate() {
        if (orderId == 0) {
            return;
        }
        DialogUtil.showYJGLoadingDialog(getContext());
        String positioner = ShareInfo.getInstance().getPositioner();
        Map<String, Object> options = getOptions();
        options.put("positioner", positioner);
        options.put("orderId", orderId);
        options.put("sessionId", sessionId);
        options.put("note", reMake);
        options.put("enable", true);
        options.put("activityPlatform", 1);
        options.put("businessType", 1);//普通购物车结算
        HttpObserver<WalmartCheckoutBean> httpObserver = new HttpObserver<WalmartCheckoutBean>(_mActivity) {
            @Override
            public void onSuccess(WalmartCheckoutBean walmartCheckoutBean) {
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("dsaassss", "onSuccess==");
                reMake = "";
                bindGoodsInfo(walmartCheckoutBean);
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                DialogUtil.dismissYJGLoadingDialog();
                reMake = "";
                Log.v("dsaassss", "message==" + message);
                //llContainer.setVisibility(View.GONE);
                //emptyView.setVisibility(View.VISIBLE);
                confirmCancelCatDialog(code, message);
                //llContainer.setVisibility(View.VISIBLE);
            }
        };
        //设置网络请求错误不提示toast
        httpObserver.setToastErro(false);
        RetrofitClient.getInstance().getNewApiService()
                .remarkUpdate(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(httpObserver);
    }

    private double discountAmount;
    private List<WalmartCheckoutBean.CouponList> couponList;

    public void showCouponsListPopup() {
        couponListDialog = new CouponListDialog(getContext(), this, couponList, bestCouponList, currentCouponList, discountAmount);
        couponListDialog.setOnKeyLister(new CouponListDialog.OnKeyLister() {
            @Override
            public void onCallBack(List<String> couponId) {
                couponUpdate(couponId);
            }
        });
        if (!couponListDialog.isVisible()) {
            couponListDialog.showDialog(getChildFragmentManager());
        }
    }

    private void couponUpdate(List<String> couponId) {
        DialogUtil.showYJGLoadingDialog(getContext());
        String positioner = ShareInfo.getInstance().getPositioner();
        Map<String, Object> options = getOptions();
        options.put("userCouponIdList", couponId);
        options.put("positioner", positioner);
        options.put("sessionId", sessionId);
        options.put("activityPlatform", 1);
        options.put("businessType", 1);//普通购物车结算

        HttpObserver<WalmartCheckoutBean> httpObserver = new HttpObserver<WalmartCheckoutBean>(_mActivity) {
            @Override
            public void onSuccess(WalmartCheckoutBean walmartCheckoutBean) {
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("dsaassss", "onSuccess==");
                bindGoodsInfo(walmartCheckoutBean);
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("dsaassss", "message==" + message);
                //llContainer.setVisibility(View.GONE);
                //emptyView.setVisibility(View.VISIBLE);
                confirmCancelCatDialog(code, message);
                //llContainer.setVisibility(View.VISIBLE);
            }
        };
        //设置网络请求错误不提示toast
        httpObserver.setToastErro(false);
        RetrofitClient.getInstance().getNewApiService()
                .couponUpdate(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(httpObserver);
    }

    @Override
    public Path getPath() {
        Path path = super.getPath();
        path.pageUrl = getClass().getName(); // 页面路径
        path.path = BuriedPointConstantPath.orderCreate; // 页面主路径
        path.pageName = "结算页"; // 页面名称
        path.pageId = ""; // 页面ID
        path.referPageUrl = "" + referPageUrl; // 前向页面路径
        path.referPath = "" + referPath; // 前向页面主路径
        path.referPageName = "" + referPageName; // 前向页面名称
        path.referPageId = "" + referPageId; // 前向页面ID
        return path;
    }
}
