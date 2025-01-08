package cn.walmart.app.wemorder.allorder.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.StyleSpan;
import android.util.ArrayMap;
import android.util.Base64;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.text.HtmlCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.amap.api.maps2d.AMap;
import com.amap.api.maps2d.CameraUpdateFactory;
import com.amap.api.maps2d.MapView;
import com.amap.api.maps2d.UiSettings;
import com.amap.api.maps2d.model.BitmapDescriptorFactory;
import com.amap.api.maps2d.model.LatLng;
import com.amap.api.maps2d.model.Marker;
import com.amap.api.maps2d.model.MarkerOptions;
import com.blankj.utilcode.util.ObjectUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.wanglu.photoviewerlibrary.PhotoViewer;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.HttpObserver;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.databinding.PlatformOrderDetailFragmentBinding;
import cn.walmart.app.wemcart.bean.PlusVipBean;
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemmodel.AddCartReq;
import cn.walmart.app.wemmodel.CartAdSourceBean;
import cn.walmart.app.wemmodel.ShareData;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.ShareInfoBean;
import cn.walmart.app.wemmodel.event.OrderButtonEvent;
import cn.walmart.app.wemmodel.event.OrderEvent;
import cn.walmart.app.wemmodel.event.TabBarEvent;
import cn.walmart.app.wemorder.aftersale.ChooseAfterSalesFragment;
import cn.walmart.app.wemorder.aftersale.NewAfterSalesFragment;
import cn.walmart.app.wemorder.allorder.ToEvaluateShopFragment;
import cn.walmart.app.wemorder.allorder.bean.ExtFieldBean;
import cn.walmart.app.wemorder.allorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.wemorder.allorder.bean.OrderListBean;
import cn.walmart.app.wemorder.allorder.bean.SoVerificationCodeBean;
import cn.walmart.app.wemorder.allorder.fragment.Invoicing.InvoicingNewFragment;
import cn.walmart.app.wemorder.allorder.fragment.Invoicing.LookInvoiceFragment;
import cn.walmart.app.wemorder.order.aftersales.bean.AfterSalesBean;
import cn.walmart.app.wemorder.order.aftersales.fragment.AfterSaleDetailsFragment;
import cn.walmart.app.wemorder.order.aftersales.fragment.ApplyAfterSaleFragment;
import cn.walmart.app.wemorder.order.aftersales.fragment.ApplyRefundFragment;
import cn.walmart.app.wemorder.order.aftersales.fragment.ApplySaleListsFragment;
import cn.walmart.app.wemorder.order.aftersales.fragment.OrderRelationAfterSalesListFragment;
import cn.walmart.app.wemorder.order.aftersales.fragment.RefundDetailFragment;
import cn.walmart.app.wemorder.order.comment.fragment.AddToCommentFragment;
import cn.walmart.app.wemorder.order.o2ohome.model.JiJiBaoBean;
import cn.walmart.app.wemorder.order.platform.bean.CancelOrderReason;
import cn.walmart.app.wemorder.order.platform.bean.ExpressDeliveryInfoBean;
import cn.walmart.app.wemorder.order.platform.bean.PackageInfoBean;
import cn.walmart.app.wemorder.order.platform.bean.ReturnAgainCartDataBean;
import cn.walmart.app.wemorder.order.platform.bean.ShopMessageDataBean;
import cn.walmart.app.wemorder.order.platform.dialog.CancelOrderReasonDialog;
import cn.walmart.app.wemother.floor.bean.LotteryListBean;
import cn.walmart.app.wemother.globalshop.GlobalShopFragment;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.wemother.group.GroupFragment;
import cn.walmart.app.wemother.group.bean.ShareRequestItem;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.bean.UserInfoBean;
import cn.walmart.app.wemother.pay.bean.PaymentResultPopBean;
import cn.walmart.app.wemother.shop.fragment.ArrivalShopCmsFragment;
import cn.walmart.app.wemother.shop.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.wemusercenter.dialog.PromptNewPopup;
import cn.walmart.app.wemutil.AppCommonValueUtils;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.BigDecimalUtils;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.DateUtil;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.GetBitmapUtil;
import cn.walmart.app.wemutil.GlideUtils;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.ShareWXHelper;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.JudgeNestedScrollView;
import cn.walmart.app.wemwidget.NoScrollLayoutManager;
import cn.walmart.app.wemwidget.RatioImageView;
import cn.walmart.app.wemwidget.Round8ImageView;
import cn.walmart.app.wemwidget.StateButton;
import cn.walmart.app.wemwidget.adapter.BaseRVAdapter;
import cn.walmart.app.wemwidget.adapter.holder.BaseViewHolder;
import cn.walmart.app.wemwidget.dialog.PrivacyPolicyDialog;
import cn.walmart.app.wemwidget.popup.ContactPopup;
import cn.walmart.app.wemwidget.popup.LogisticsTracePopup;
import cn.walmart.app.wemwidget.popup.PaymentPopup;
import cn.walmart.app.wemwidget.popup.PromptReceiveRedEnvelopePopup;
import cn.walmart.app.wemwidget.popup.ShareNavPopup;
import cn.walmart.app.wemwidget.popup.TurntablePopup;
import cn.walmart.app.wemwidget.timber.TimerWidget;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import razerdp.widget.QuickPopup;
import timber.log.Timber;

/**
 * 普通全球购订单详情
 */
public class PlatformOrderDetailFragment extends BaseFragment {

    public static final String EXTRA_ORDER_CODE = "orderCode";
    public static final String EXTRA_PACKAGE_CODE_LIST = "packageCode";
    public static final String EXTRA_ORDER_GROUP = "group";
    public static final String EXTRA_JD_STORE = "jdStore";

    private final List<String> shopPhone = new ArrayList<>();
    String orderCode;//订单子code
    String parentOrderCode;//订单父code，区别于子code，用于多店铺订单
    ArrayList<String> codeList;
    @BindView(R.id.title_status)
    TextView title_status;
    @BindView(R.id.tv_goods_list)
    RecyclerView tv_goods_list;
    @BindView(R.id.tv_shop)
    TextView tv_shop;
    @BindView(R.id.tv_integral)
    TextView tv_integral;
    @BindView(R.id.tv_order_code)
    TextView tv_order_code;
    @BindView(R.id.tv_order_code_copy)
    TextView tv_order_code_copy;
    @BindView(R.id.tv_order_time)
    TextView tv_order_time;
    @BindView(R.id.tv_pay_time)
    TextView tv_pay_time;
    @BindView(R.id.ll_pay_time)
    LinearLayout ll_pay_time;
    @BindView(R.id.tv_running_tab)
    TextView tv_running_tab;
    @BindView(R.id.tv_apple_peisong)
    TextView tv_apple_peisong;
    @BindView(R.id.ll_gouwukaView)
    LinearLayout ll_gouwukaView;
    @BindView(R.id.tv_gouwuka)
    TextView tv_gouwuka;
    @BindView(R.id.ly_cuxiao)
    LinearLayout ly_cuxiao;
    @BindView(R.id.tv_cuxiao)
    TextView tv_cuxiao;
    @BindView(R.id.tv_add_comment)
    TextView tv_add_comment;

    @BindView(R.id.tv_remarkNew)
    TextView tv_remarkNew;
    @BindView(R.id.ly_remarkNew)
    LinearLayout ly_remarkNew;

    @BindView(R.id.ll_right)
    LinearLayout ll_right;
    @BindView(R.id.ly_invoice)
    LinearLayout ly_invoice;
    @BindView(R.id.tv_pay_type)
    TextView tv_pay_type;
    @BindView(R.id.tv_invoice)
    TextView tv_invoice;
    @BindView(R.id.ll_all)
    LinearLayout ll_all;
    @BindView(R.id.ll_right_sun)
    LinearLayout groupOrderDetailSun;

    @BindView(R.id.ly_contact_merchant)
    LinearLayout lyContactMerchant;
    @BindView(R.id.order_detail_phone_linear)
    LinearLayout orderDetailPhoneLinear;
    @BindView(R.id.order_detail_wecht_linear)
    LinearLayout orderDetailWechtLinear;
    @BindView(R.id.contact_merchant_line)
    TextView contactMerchantLine;
    @BindView(R.id.tv_stateOrder)
    TextView tv_stateOrder;
    @BindView(R.id.view_lineOrder)
    View view_lineOrder;

    @BindView(R.id.order_detail_red_package_fragment)
    FrameLayout orderDetailRedPackageFragment;

    @BindView(R.id.fr_lucky)
    FrameLayout fr_lucky;

    @BindView(R.id.iv_lucky)
    ImageView iv_lucky;

    @BindView(R.id.rv_logistics_track_item)
    RecyclerView rv_logistics_track_item;

    @BindView(R.id.rv_logistics_track_tab)
    RecyclerView rv_logistics_track_tab;

    @BindView(R.id.ns_info)
    JudgeNestedScrollView ns_info;

    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;

    @BindView(R.id.ll_picking_up_goods_instructions)
    LinearLayout ll_picking_up_goods_instructions;

    @BindView(R.id.ll_ji_ji_bao)
    LinearLayout ll_ji_ji_bao;
    @BindView(R.id.tv_ji_ji_bao)
    TextView tv_ji_ji_bao;
    @BindView(R.id.tv_ji_ji_bao_state)
    TextView tv_ji_ji_bao_state;
    @BindView(R.id.shop_type_points)
    StateButton shop_type_points;

    @BindView(R.id.iv_plus_icon)
    ImageView iv_plus_icon;
    @BindView(R.id.rl_plus_vip_view)
    RelativeLayout rl_plus_vip_view;
    @BindView(R.id.iv_close_vip)
    ImageView iv_close_vip;
    @BindView(R.id.tv_open_plus_vip)
    TextView tv_open_plus_vip;
    @BindView(R.id.ll_RecyViewMore)
    LinearLayout ll_RecyViewMore;
    @BindView(R.id.iv_lookMoreIcon)
    ImageView iv_lookMoreIcon;
    @BindView(R.id.tv_AllShopNum)
    TextView tv_AllShopNum;
    @BindView(R.id.ll_LookMoreShopList)
    LinearLayout ll_LookMoreShopList;
    @BindView(R.id.ll_peisongXQ)
    LinearLayout ll_peisongXQ;
    @BindView(R.id.tv_delivery_details)
    TextView tv_delivery_details;
    @BindView(R.id.recy_StoreView)
    RecyclerView recy_StoreView;
    @BindView(R.id.cardview_more)
    LinearLayout cardview_more;
    @BindView(R.id.tv_ZaiCiOpen)
    StateButton tv_ZaiCiOpen;
    @BindView(R.id.tv_shenqingshou)
    TextView tv_shenqingshou;
    @BindView(R.id.btn_MoreOrBtn)
    StateButton btn_MoreOrBtn;
    @BindView(R.id.btn_GouPingJBtn)
    StateButton btn_GouPingJBtn;
    @BindView(R.id.tv_shanchudingdan)
    TextView tv_shanchudingdan;
    @BindView(R.id.tw_activeNew_timer)
    TimerWidget tw_activeNew_timer;
    @BindView(R.id.map_Newview)
    MapView map_Newview;
    @BindView(R.id.view_topMap)
    View view_topMap;
    @BindView(R.id.ll_ordertiltlems)
    LinearLayout ll_ordertiltlems;
    @BindView(R.id.ll_pay_type)
    LinearLayout ll_pay_type;
    @BindView(R.id.ly_title_bar)
    RelativeLayout ly_title_bar;
    @BindView(R.id.ll_layoutNoData)
    LinearLayout ll_layoutNoData;

    private String shareCardUrl;//分享的卡片

    OrderDetailItemAdapter orderDetailItemAdapter;
    //详情
    OrderListBean.Data detailInfo;
    private String shopKfId;//客服id
    private String orderId;//订单id
    private String captainMobile;//团长电话
    private final int operateType = 0;//订单类型
    private String extField1;//配送方式 1-极速达 2-准时达 3-全城配
    private long storeId;//店铺id

    private int getType;

    private boolean isGroup;

    private String mShareCode;

    private Bitmap shareBitmap;
    long startTime;
    long endTime;

    String activityText;

    private String goodsId;

    private PaymentResultPopBean paymentResultPopBean;
    Bitmap mSharedBitmap = null;
    private final ShareData shareData = new ShareData();
    private ShareNavPopup shareNavPopup;//分享弹窗
    private String extField4 = "0";//订单类型（区分一下普通和联盛团）
    private boolean isJdStore;
    private boolean isLookMore=false;
    @BindView(R.id.recy_imageView)
    RecyclerView recy_imageView;
    @BindView(R.id.ll_jiaoyimend)
    LinearLayout ll_jiaoyimend;
    @BindView(R.id.tv_jiaoyimendian)
    TextView tv_jiaoyimendian;
    @BindView(R.id.iv_MenDianIcon)
    ImageView iv_MenDianIcon;

    private PlatformOrderDetailFragmentBinding binding;

    public static PlatformOrderDetailFragment newInstance(String orderCode, ArrayList<String> codeList, boolean isGroup) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putStringArrayList(EXTRA_PACKAGE_CODE_LIST, codeList);
        bundle.putBoolean(EXTRA_ORDER_GROUP, isGroup);
        PlatformOrderDetailFragment fragment = new PlatformOrderDetailFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    public static PlatformOrderDetailFragment newInstance(String orderCode, ArrayList<String> codeList, boolean isGroup, boolean isJdStore) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putStringArrayList(EXTRA_PACKAGE_CODE_LIST, codeList);
        bundle.putBoolean(EXTRA_ORDER_GROUP, isGroup);
        bundle.putBoolean(EXTRA_JD_STORE, isJdStore);
        PlatformOrderDetailFragment fragment = new PlatformOrderDetailFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    public static PlatformOrderDetailFragment newInstance(String orderCode, boolean isGroup) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putBoolean(EXTRA_ORDER_GROUP, isGroup);
        PlatformOrderDetailFragment fragment = new PlatformOrderDetailFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    public static PlatformOrderDetailFragment newInstance(String orderCode, boolean isGroup, boolean isJdStore) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putBoolean(EXTRA_ORDER_GROUP, isGroup);
        bundle.putBoolean(EXTRA_JD_STORE, isJdStore);
        PlatformOrderDetailFragment fragment = new PlatformOrderDetailFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = PlatformOrderDetailFragmentBinding.bind(view);
        binding.actionBtns.btnCancelOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!TextUtils.isEmpty(detailInfo.getParentOrderCode())&&!detailInfo.getParentOrderCode().equals("0")){
                    if(detailInfo.getOrderStatus()==1010){
                        getGoodList(detailInfo.getParentOrderCode(),false);//合并取消
                    }else {
                        cancelOrder(detailInfo.getOrderCode(), true);//取消订单
                    }
                }else {
                    cancelOrder(detailInfo.getOrderCode(), true);//取消订单
                }
            }
        });
        binding.actionBtns.btnDeleteOrder.setOnClickListener(v -> doDeleteOrder(detailInfo.getOrderCode()));
    }

    /**
     * 跳转店铺详情
     */
    private void goToShopDetail(int operateType, OrderListBean.Data detailInfo) {
        long storeId = detailInfo.getStoreId();
        boolean isInStore = detailInfo.getInStoreFlag() == 1;
        switch (operateType) {
            case 0: // 到家商家
                if (isInStore) {
                    if (detailInfo.getOrders() != null && !detailInfo.getOrders().isEmpty()) {
                        start(ArrivalShopCmsFragment.getInstance(detailInfo.getOrders().get(0).getMerchantId(), storeId));
                    }
                } else {
                    start(HomeShopDetailsFragment.getInstance(String.valueOf(storeId)));
                }
                break;

            case 1: // 实物类商家
            case 2: // 跨境购商家
            case 4: // 全平台
                start(GlobalShopFragment.newInstance(String.valueOf(storeId)));
                break;
            case 5: // 联盛团
                start(new GroupFragment());
                break;
        }
    }

    @OnClick({R.id.tv_dh, R.id.btn_nav_tz, R.id.iv_goback, R.id.tv_shop, R.id.btn_immediately_payment, R.id.btn_contract_service
            , R.id.btn_apply_refund, R.id.btn_apply_after_sales, R.id.btn_refund_detail, R.id.btn_immediately_rate, R.id.btn_add_rate, R.id.user_protocol,
            R.id.btn_delivery_check, R.id.btn_logistics_track, R.id.btn_confirm_order, R.id.ll_right, R.id.tv_order_code_copy, R.id.ll_right_sun, R.id.order_detail_phone_linear, R.id.order_detail_wecht_linear,
            R.id.order_detail_red_package_fragment, R.id.order_detail_red_package_close, R.id.fr_lucky, R.id.btn_sun_order, R.id.tv_more_details
    ,R.id.btn_buy_again,R.id.ll_LookMoreShopList,R.id.tv_delivery_details,R.id.btn_OpenFP,R.id.btn_LookInvoice,R.id.iv_kefuBtn,R.id.btn_MoreOrBtn
    ,R.id.tv_shanchudingdan,R.id.tv_shenqingshou,R.id.tv_ZaiCiOpen,R.id.btn_GouPingJBtn,R.id.iv_MenDianIcon})
    void onClick(View view) {
        switch (view.getId()) {

            case R.id.btn_nav_tz:
                //联系团长
                doContractService(detailInfo.getOrders().get(0).getSoCommunityGroupon().getCaptainMobile());
                break;
            case R.id.tv_dh:
                //店铺导航
                if (detailInfo.getOrders().get(0).getSoCommunityGroupon().getLat() != null && detailInfo.getOrders().get(0).getSoCommunityGroupon().getLng() != null) {
                    AppUtil.openGaoDeMap(getContext(), 0d, 0d, Double.parseDouble(detailInfo.getOrders().get(0).getSoCommunityGroupon().getLat()), Double.parseDouble(detailInfo.getOrders().get(0).getSoCommunityGroupon().getLng()), detailInfo.getStoreName(), detailInfo.getGoodReceiverCity());
                }

                break;

            case R.id.tv_shop:
                //跳转店铺详情
//                if (detailInfo.getOrderSource() == 6) {
//                    return;
//                }
//                goToShopDetail(operateType, detailInfo);
                break;
            case R.id.btn_confirm_order:
                // 确认收货
                doConfirmOrder(detailInfo.getOrderCode());
                break;
            case R.id.btn_contract_service:
            case R.id.ll_right:
                //联系商家
                if (TextUtils.isEmpty(shopKfId) && shopPhone.size() == 1) {
                    doContractService(shopPhone.get(0));
                    break;
                }

                if (!TextUtils.isEmpty(shopKfId)) {
                    ContactPopup contactPopup = new ContactPopup(getContext(), this, shopKfId, shopPhone);
                    contactPopup.showPopupWindow();
                    break;
                }
                if (shopPhone.size() > 1) {
                    ContactPopup contactPopup = new ContactPopup(getContext(), this, shopKfId, shopPhone);
                    contactPopup.showPopupWindow();
                    break;
                }
                break;
            case R.id.btn_apply_refund:
                //申请退款
                if (isJdStore) {
                    getReturnDetailByOrderCode(true);
                    break;
                }
                start(ApplyRefundFragment.newInstance(detailInfo.getOrderCode()));
//                start(DistributionFragment.newInstance());
                break;
            case R.id.btn_refund_detail:
                //调用接口，跳转退款详情，或者售后列表
                checkRefundNum(orderCode);
                break;
            case R.id.btn_apply_after_sales:
                startWithPop(ApplySaleListsFragment.newInstance(detailInfo.getOrderCode()));
                break;
            case R.id.btn_immediately_rate:
                break;
            case R.id.btn_add_rate:
                //订单追评
                start(AddToCommentFragment.newInstance(detailInfo.getOrderCode()));
                break;
            case R.id.btn_immediately_payment:
                //支付订单
                /*if(ll_picking_up_goods_instructions.getVisibility() == View.VISIBLE && !cb_item_choice.isChecked()){
                    showPrivacyPolicy();
                    return;
                }*/

                // 0：到家商家1：实物类商家2：跨境购商家3：服务类商家4：全平台
//                int operateType = detailInfo.getProductOperateType().getOperateType();
//                //判断是否是全球购，全球购传false支付方式只有微信和支付宝
//                if (operateType == 2) {
//                    showPaymentPopup(detailInfo.getOrderCode(), detailInfo.getNeedPaymentAmount(), true);
//                } else {
//                    showPaymentPopup(detailInfo.getOrderCode(), detailInfo.getNeedPaymentAmount(), false);
//                }
//                if(!TextUtils.isEmpty(detailInfo.getParentOrderCode())&&!detailInfo.getParentOrderCode().equals("0")){
//                    getGoodList(detailInfo.getParentOrderCode(),true);//合并支付
//                }else {
                    showPaymentPopup(detailInfo.getOrderCode(), detailInfo.getPaymentAmount(),true);
//                }
                break;
//            case R.id.btn_nav:
//                if (!TextUtils.isEmpty(captainMobile)) {
//                    doContractService(captainMobile);
//                }
//                break;
            case R.id.btn_delivery_check:
                //查询到家订单，配送详情
                start(DistributionFragment.newInstance(orderId,extField1));
                break;
            case R.id.btn_logistics_track:
            case R.id.tv_more_details:
                //查询物流轨迹
                showLogisticsTrackPopup(detailInfo);
                break;
            case R.id.iv_goback:
                pop();
                if(detailInfo!=null){
                    EventBus.getDefault().post(new OrderEvent(this, OrderEvent.TYPE_UPDATE_DATA, detailInfo.getOrderCode()));
                }
                break;

            case R.id.tv_order_code_copy:
                copy(tv_order_code.getText().toString());
                break;

            case R.id.ll_right_sun:
            case R.id.btn_sun_order:
                if (shareData != null) {
                    goodsId = detailInfo.getOrders().get(0).getSoCommunityGroupon().getId();
                }

                break;


            case R.id.order_detail_phone_linear: //拨打商家电话
                //联系商家
                if (TextUtils.isEmpty(shopKfId) && shopPhone.size() == 1) {
                    doContractService(shopPhone.get(0));
                    break;
                }

                if (!TextUtils.isEmpty(shopKfId)) {
                    ContactPopup contactPopup = new ContactPopup(getContext(), this, shopKfId, shopPhone);
                    contactPopup.showPopupWindow();
                    break;
                }


                if (shopPhone.size() > 1) {
                    ContactPopup contactPopup = new ContactPopup(getContext(), this, shopKfId, shopPhone);
                    contactPopup.showPopupWindow();
                    break;
                }

                break;
            case R.id.order_detail_wecht_linear:  //添加客服微信
                Bitmap bitmap = Rfile2Bitmap();
                showPlaybillPopup(bitmap);
                break;


            case R.id.order_detail_red_package_fragment:
                PromptReceiveRedEnvelopePopup promptReceiveRedEnvelopePopup = new PromptReceiveRedEnvelopePopup(getContext());
                promptReceiveRedEnvelopePopup.showPopupWindow();
                Glide.with(getContext()).load(paymentResultPopBean.getData().getSharePicUrl2()).into(promptReceiveRedEnvelopePopup.tvContentShare);
                promptReceiveRedEnvelopePopup.setGoodsOnClickListener(new PromptReceiveRedEnvelopePopup.GoodsOnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (v.getId() == R.id.tv_content_share) {
                            showPopShare(orderCode, paymentResultPopBean.getData().getSharePicUrl1(), promptReceiveRedEnvelopePopup);
                        } else if (v.getId() == R.id.tv_content_close) {
                            promptReceiveRedEnvelopePopup.dismiss();
                        }
                    }
                });
                break;

            case R.id.order_detail_red_package_close:
                if (orderDetailRedPackageFragment.getVisibility() != View.GONE) {
                    orderDetailRedPackageFragment.setVisibility(View.GONE);
                }

                break;

            case R.id.fr_lucky:
                if (turntablePopup == null) {
                    turntablePopup = new TurntablePopup(this, getContext(), mStrs, mImgsBitmap, bgBitmap, themeRefId, luckNum, prizeId, topPoster);
                }
                if (!turntablePopup.isShowing()) {
                    turntablePopup.showPopupWindow();
                }
                break;

            case R.id.user_protocol:
                showPrivacyPolicy();
                break;
            case R.id.btn_buy_again://再次购买
                getCartAgainPay();
                break;
            case R.id.ll_LookMoreShopList:
                if(isLookMore){
                    isLookMore=false;
                    int heightInPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 300, getResources().getDisplayMetrics());
                    LinearLayout.LayoutParams layoutParams=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,heightInPx);
                    ll_RecyViewMore.setLayoutParams(layoutParams);
                    iv_lookMoreIcon.setImageResource(R.mipmap.jiantou_xiangxia_icon);
                }else {
                    isLookMore=true;
                    LinearLayout.LayoutParams layoutParams=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
                    ll_RecyViewMore.setLayoutParams(layoutParams);
                    iv_lookMoreIcon.setImageResource(R.mipmap.jiantou_xiangshang_icon);

                }
                break;
            case R.id.tv_delivery_details://配送详情
                start(DistributionFragment.newInstance(orderId,extField1));
                break;
            case R.id.btn_OpenFP://开发票
                start(InvoicingNewFragment.newInstance(orderId,"1"));
                break;
            case R.id.btn_LookInvoice://查看发票
                start(LookInvoiceFragment.newInstance(orderId, ""));
                break;
            case R.id.tv_ZaiCiOpen://再次开票
                start(InvoicingNewFragment.newInstance(orderId,"2"));
                break;
            case R.id.btn_MoreOrBtn://更多
                Log.v("--->btn_MoreOrBtn","btn_MoreOrBtn");
                if(cardview_more.getVisibility()==View.GONE){
                    cardview_more.setVisibility(View.VISIBLE);
                }else {
                    cardview_more.setVisibility(View.GONE);
                }
                break;
            case R.id.btn_GouPingJBtn://去评价
                start(ToEvaluateShopFragment.newInstance(orderCode,""+detailInfo.getStoreId()));

                break;
            case R.id.tv_shenqingshou://申请售后
                getmyorderdetailOrderCode(orderId);

                break;
            case R.id.tv_shanchudingdan://删除订单
                doDeleteOrder(detailInfo.getOrderCode());
                break;
            case R.id.iv_kefuBtn://客服
                ShowCallDialog("1","400-830-1366");
                break;
            case R.id.iv_MenDianIcon://省钱卡门店
                getShopData(ordersList.get(0).getStoreId()+"");
                break;

        }
    }
    private final List<ReturnAgainCartDataBean.DataDTO.ItemListDTO> itemListDTOS=new ArrayList<>();
    //再次购买
    private void getCartAgainPay(){
        Map<String, Object> option = new HashMap<>();
        option.put("orderCode", orderCode);
        AddCartReq.AddressReq params = AddCartReq.createAddress();
        option.put("processType", "3");
        option.put("addAddress", params);
        option.put("businessType", "1");
        option.put("activityPlatform", "1");
        option.put("positioner", ShareInfo.getInstance().getPositioner());
        option.put("areaCode", params.cityCode);
        showLoading();

        RetrofitClient.getInstance()
                .getNewApiService()
                .getReturnAgainUpdate(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
//                    Log.d("=====result==","=="+result.data.itemList.size());
                    hideLoading();
                    if (result != null && result.code.equals("0")) {
                        if(result.data.itemList!=null&&result.data.itemList.size()>0){
                            itemListDTOS.clear();
                            itemListDTOS.addAll(result.data.itemList);
                            ShowCarPayDialog(itemListDTOS);
                        }else {
                            ShowDialogShopNull();
                        }
                    }else {
                        ShowDialogShopNull();
                    }
                }, throwable -> {
                    hideLoading();
                    ShowDialogShopNull();
                    Log.e("=====resultgetMessage==","=="+throwable.getMessage());
//                    Timber.e(throwable, throwable.getMessage());
                });
    }
    //门店信息
    private void getShopData(String storeId){
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getShopMessageData(storeId)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    Log.d("=====result==","=="+result.data);
                    hideLoading();
                    if (result != null && result.code.equals("0")) {
                        ShowCenterDialog(result);

                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private PopupWindow popupWindowShop;
    private void ShowCenterDialog(ShopMessageDataBean result){
        if(popupWindowShop!=null){
            if(popupWindowShop.isShowing()){
                return;
            }
        }
        View inflateCard = View.inflate(getActivity(), R.layout.show_centershop_messagelayout, null);
        popupWindowShop = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        popupWindowShop.setFocusable(true);
        popupWindowShop.setOutsideTouchable(true);
        popupWindowShop.setAnimationStyle(R.style.anim_popup_centerbar);
        WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
        lp.alpha = 0.8f;
        getActivity().getWindow().setAttributes(lp);
        TextView tv_mendianMessage=inflateCard.findViewById(R.id.tv_mendianMessage);
        TextView tv_mendianAddress=inflateCard.findViewById(R.id.tv_mendianAddress);
        TextView tv_mendianPhone=inflateCard.findViewById(R.id.tv_mendianPhone);
        tv_mendianMessage.setText(result.data.storeName);
        tv_mendianAddress.setText(result.data.provinceName+result.data.cityName+result.data.regionName+result.data.detailAddress);
        tv_mendianPhone.setText(result.data.contactMobileNo);

        popupWindowShop.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
                lp.alpha = 1f;
                getActivity().getWindow().setAttributes(lp);
            }
        });
        inflateCard.findViewById(R.id.btn_closeBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowShop.dismiss();
            }
        });
        popupWindowShop.showAtLocation(getActivity().findViewById(R.id.all_linyout),
                Gravity.CENTER, 0, 0);
    }
    private PopupWindow popupWindowCall;
    private void ShowCallDialog(String typetitle,String phone){
        if(popupWindowCall!=null){
            if(popupWindowCall.isShowing()){
                return;
            }
        }
        View inflateCard = View.inflate(getActivity(), R.layout.show_bottom_calllayout, null);
        popupWindowCall = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        popupWindowCall.setFocusable(true);
        popupWindowCall.setOutsideTouchable(true);
        popupWindowCall.setAnimationStyle(R.style.anim_menu_bottombar);
        WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
        lp.alpha = 0.8f;
        getActivity().getWindow().setAttributes(lp);
        TextView tv_callPhone=inflateCard.findViewById(R.id.tv_callPhone);
        TextView tv_lianxititle=inflateCard.findViewById(R.id.tv_lianxititle);

        switch (typetitle){
            case "1":
                tv_lianxititle.setText("联系客服");
                break;
            case "2":
                inflateCard.findViewById(R.id.tv_titlevalue).setVisibility(View.GONE);
//                tv_lianxititle.setText("联系骑手");
                tv_lianxititle.setVisibility(View.GONE);
                break;
        }
        tv_callPhone.setText("呼叫 "+phone);
        popupWindowCall.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
                lp.alpha = 1f;
                getActivity().getWindow().setAttributes(lp);
            }
        });
        inflateCard.findViewById(R.id.tv_callPhone).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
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

                                AppUtil.makeSafePhoneCall(getContext(), phone);
                            }
                        }, snackbarOnDeniedPermissionListener))
                        .check();
            }
        });
        inflateCard.findViewById(R.id.tv_cancleBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowCall.dismiss();
            }
        });
        popupWindowCall.showAtLocation(getActivity().findViewById(R.id.all_linyout),
                Gravity.BOTTOM, 0, 0);
    }
    private PopupWindow popupWindowCard;
    private int isxuanzheShop;
    //再次购买
    private void ShowCarPayDialog(List<ReturnAgainCartDataBean.DataDTO.ItemListDTO> itemListDTOS){
        if(popupWindowCard!=null){
            if(popupWindowCard.isShowing()){
                return;
            }
        }
        isxuanzheShop=0;
       View inflateCard = View.inflate(getActivity(), R.layout.show_activity_carlayout, null);
        popupWindowCard = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
//        if(itemListDTOS.size()>=4){
           int heightInPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 520, getResources().getDisplayMetrics());
            popupWindowCard.setHeight(heightInPx);
//       }
//        LinearLayout.LayoutParams layoutParams=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,500);
        popupWindowCard.setFocusable(true);
        popupWindowCard.setOutsideTouchable(true);
        popupWindowCard.setAnimationStyle(R.style.anim_menu_bottombar);
        WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
        lp.alpha = 0.8f;
        getActivity().getWindow().setAttributes(lp);
        popupWindowCard.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
                lp.alpha = 1f;
                getActivity().getWindow().setAttributes(lp);
            }
        });
        inflateCard.findViewById(R.id.btn_close_shop).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowCard.dismiss();
            }
        });
        RecyclerView recyclerView_shop=inflateCard.findViewById(R.id.recyclerView_shop);
        recyclerView_shop.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.VERTICAL,false));
        ImageView checkbox_shopAll=inflateCard.findViewById(R.id.checkbox_shopAll);

        TextView tv_yixuanNum=inflateCard.findViewById(R.id.tv_yixuanNum);

        inflateCard.findViewById(R.id.btn_submit_shop).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int image=0;
                for (int i=0;i<itemListDTOS.size();i++){
                    if(itemListDTOS.get(i).isCheckBox==1) {
                        image++;
                    }
                }
                if(image==0){
                    showToast("请选择加入购物车的商品");
                    return;
                }
                isIntentCat=true;
                addCart();
            }
        });
//        for (int i=0;i<itemListDTOS.size();i++){
//            if(itemListDTOS.get(i).status==1||itemListDTOS.get(i).status==3){
//                isxuanzheShop=isxuanzheShop+itemListDTOS.get(i).num;
////                isxuanzheShop+=isxuanzheShop;
//
//            }
//        }
        BaseRVAdapter baseRVAdapter1= new BaseRVAdapter(getActivity(),itemListDTOS) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.item_item_order_reason;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position2) {
                TextView tv_price_shop=holder.getTextView(R.id.tv_price_shop);
                SpannableString spanprice= StringUtil.changTVsize("￥" + itemListDTOS.get(position2).price, 0.9f);
                tv_price_shop.setText(spanprice);
                ImageView iv_picture_shop=holder.getImageView(R.id.iv_picture_shop);
                TextView tv_title_shop=holder.getTextView(R.id.tv_title_shop);
                TextView tv_count_shop=holder.getTextView(R.id.tv_count_shop);
                Glide.with(mContext)
                        .load(itemListDTOS.get(position2).picUrl)
                        .apply(GlideUtils.circleCrop(8))
                        .into(iv_picture_shop);
                tv_title_shop.setText(itemListDTOS.get(position2).chineseName);
                ImageView checkbox_shop=holder.getView(R.id.checkbox_shop);
                tv_count_shop.setText("x"+itemListDTOS.get(position2).num);
                TextView tv_shopstatus=holder.getTextView(R.id.tv_shopstatus);
                tv_shopstatus.setVisibility(View.VISIBLE);
                View view_mengceng=holder.getView(R.id.view_mengceng);
                switch (itemListDTOS.get(position2).status){//商品状态 1-正常，2-无货，3-库存紧张，4-失效
                    case 1:
                        if(itemListDTOS.get(position2).isCheckBox==-1){
                            itemListDTOS.get(position2).isCheckBox=1;
                        }
                        checkbox_shop.setImageResource(R.drawable.ic_checked);
                        tv_shopstatus.setVisibility(View.GONE);
                        view_mengceng.setVisibility(View.GONE);
                        break;
                    case 2:
                        if(itemListDTOS.get(position2).isCheckBox==-1){
                            itemListDTOS.get(position2).isCheckBox=2;
                        }
                        tv_shopstatus.setText("无货");
                        checkbox_shop.setImageResource(R.mipmap.pay_enabled_icon);
                        view_mengceng.setVisibility(View.VISIBLE);

                        break;
                    case 3:
                        if(itemListDTOS.get(position2).isCheckBox==-1){
                            itemListDTOS.get(position2).isCheckBox=0;
                        }
                        tv_shopstatus.setText("库存紧张");
                        checkbox_shop.setImageResource(R.mipmap.icon_uncheck);
                        view_mengceng.setVisibility(View.GONE);

                        break;
                    case 4:
                        if(itemListDTOS.get(position2).isCheckBox==-1){
                            itemListDTOS.get(position2).isCheckBox=2;
                        }
                        tv_shopstatus.setText("已失效");
                        checkbox_shop.setImageResource(R.mipmap.pay_enabled_icon);
                        view_mengceng.setVisibility(View.VISIBLE);

                        break;
                }
                if(itemListDTOS.get(position2).isCheckBox==1){
                    isxuanzheShop++;
                    checkbox_shop.setImageResource(R.drawable.ic_checked);
                }else  if(itemListDTOS.get(position2).isCheckBox==0){
                    checkbox_shop.setImageResource(R.mipmap.icon_uncheck);
                    isxuanzheShop--;
                }else {
                    checkbox_shop.setImageResource(R.mipmap.pay_enabled_icon);
                }

                if(isxuanzheShop>0){
                    checkbox_shopAll.setSelected(true);
                    tv_yixuanNum.setText("已选"+isxuanzheShop+"件");
                }else {
                    checkbox_shopAll.setSelected(false);
                    tv_yixuanNum.setText("已选0件");
                }

                holder.getView(R.id.ll_itemOnclick).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(itemListDTOS.get(position2).status==4){
                            showToast("商品已失效");
                            itemListDTOS.get(position2).isCheckBox=2;
                            return;
                        }else if(itemListDTOS.get(position2).status==2){
                            showToast("商品库存不足");
                            itemListDTOS.get(position2).isCheckBox=2;
                            return;
                        }

                        if(itemListDTOS.get(position2).isCheckBox==1){
//                            isxuanzheShop=isxuanzheShop-itemListDTOS.get(position2).num;
                            isxuanzheShop=isxuanzheShop-1;
                            checkbox_shop.setImageResource(R.mipmap.icon_uncheck);
                            itemListDTOS.get(position2).isCheckBox=0;
                        }else if(itemListDTOS.get(position2).isCheckBox==0){
//                            isxuanzheShop=isxuanzheShop+itemListDTOS.get(position2).num;
                            isxuanzheShop=isxuanzheShop+1;
                            checkbox_shop.setImageResource(R.drawable.ic_checked);
                            itemListDTOS.get(position2).isCheckBox=1;
                        }
                        if(isxuanzheShop>0){
                            checkbox_shopAll.setSelected(true);
                            tv_yixuanNum.setText("已选"+isxuanzheShop+"件");
                        }else {
                            checkbox_shopAll.setSelected(false);
                            tv_yixuanNum.setText("已选0件");
                        }
                    }
                });
            }

        };
        inflateCard.findViewById(R.id.ll_allXZ).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isxuanzheShop=0;
                if(checkbox_shopAll.isSelected()){
                    checkbox_shopAll.setSelected(false);
                    for (int i=0;i<itemListDTOS.size();i++){
                        if(itemListDTOS.get(i).status==1){
                            itemListDTOS.get(i).isCheckBox=0;
                        }else if(itemListDTOS.get(i).status==3){
                            itemListDTOS.get(i).isCheckBox=0;
                        }else {
                            itemListDTOS.get(i).isCheckBox=2;
                        }
                    }

                }else {
                    checkbox_shopAll.setSelected(true);
                    for (int i=0;i<itemListDTOS.size();i++){
                        if(itemListDTOS.get(i).status==1){
                            itemListDTOS.get(i).isCheckBox=1;
                        }else if(itemListDTOS.get(i).status==3){
                            itemListDTOS.get(i).isCheckBox=0;
                        }else {
                            itemListDTOS.get(i).isCheckBox=2;
                        }
                    }

                }

                baseRVAdapter1.notifyDataSetChanged();
            }
        });

        recyclerView_shop.setAdapter(baseRVAdapter1);
        popupWindowCard.showAtLocation(getActivity().findViewById(R.id.all_linyout),
                Gravity.BOTTOM, 0, 0);

    }

    private PopupWindow popupWindowNull;
    private void ShowDialogShopNull(){
        if(popupWindowNull!=null){
            if(popupWindowNull.isShowing()){
                return;
            }
        }
        View inflateCard = View.inflate(getActivity(), R.layout.show_shopnullcen_carlayout, null);
        popupWindowNull = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        popupWindowNull.setFocusable(true);
        popupWindowNull.setOutsideTouchable(true);
        popupWindowNull.setAnimationStyle(R.style.anim_popup_centerbar);
        WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
        lp.alpha = 0.8f;
        getActivity().getWindow().setAttributes(lp);
        popupWindowNull.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
                lp.alpha = 1f;
                getActivity().getWindow().setAttributes(lp);
            }
        });
        inflateCard.findViewById(R.id.tv_goKuangKuang).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowNull.dismiss();
//                getActivity().getSupportFragmentManager().popBackStack();
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_HOME));
                popTo(MainFragment.class,false);


            }
        });
        popupWindowNull.showAtLocation(getActivity().findViewById(R.id.ly_pull_refresh),
                Gravity.CENTER, 0, 0);
    }
    private boolean isIntentCat;
    public void addCart() {
        showLoading();
        AddCartReq params = AddCartReq.getParams();
        List<AddCartReq.GoodsReq> goodsReqList=new ArrayList<>();
        for (int i=0;i<itemListDTOS.size();i++){
            if(itemListDTOS.get(i).isCheckBox==1){
                AddCartReq.GoodsReq req = new AddCartReq.GoodsReq(
                        0, itemListDTOS.get(i).num, itemListDTOS.get(i).storeMpId+""
                );
                goodsReqList.add(req);
            }
        }
        params.details =goodsReqList;
        params.positioner = ShareInfo.getInstance().getPositioner();
        RetrofitClient.getInstance()
                .getNewApiService()
                .addCart2(params)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if(result.isSuccess()){
                        if(isxuanzheShop>0){
                            showToast("已有"+isxuanzheShop+"件商品加入购物车");

                        }else {
                            showToast("已有"+isxuanzheShopAdd+"件商品加入购物车");

                        }
                        if(isIntentCat){//再次购买 加入购物车时跳转购物车
                            popTo(MainFragment.class, false);
                            EventBus.getDefault().post(new TabBarEvent()
                                    .setPageType(TabBarEvent.PAGE_HOME)
                                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                                    .setIndex(MainFragment.TAB_INDEX_CART));
                        }
                        if(popupWindowCard!=null){
                            popupWindowCard.dismiss();
                        }
                    } else {
                        showToast(result.getMessage());
                    }

                }, throwable -> {
                    hideLoading();
                    showToast("加入购物车失败");
                    ToastUtil.alertCenter(this.requireContext(), throwable.getMessage());
                });
    }
    private void getReturnDetailByOrderCode(boolean isApply) {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getReturnDetailByOrderCode(orderCode)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    if (result != null && result.getData() != null) {
                        int returnType = result.getData().getReturnType();
                        if (returnType == 0) {
                            if (isApply) {
                                // 申请退款
                                start(ApplyRefundFragment.newInstance(detailInfo.getOrderCode()));
                            } else {
                                // 申请售后
                                if (detailInfo.getOrderType() == 104) {
                                    start(ApplyAfterSaleFragment.newInstance(detailInfo.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_RETURN));
                                } else {
//                                    if (detailInfo.getProductOperateType().getOperateType() != 0) {
//                                        if (detailInfo.getOrderSource() == 17 && "24".equals(detailInfo.getOrders().get(0).getOrderDeliveryMethodId())) {
//                                            List<OrderListBean.Items> OrderListItems = detailInfo.getOrders().get(0).getItems();
//                                            boolean hasVerifyNum = false;
//                                            if (OrderListItems != null && !OrderListItems.isEmpty()) {
//                                                for (OrderListBean.Items orderListItem : OrderListItems) {
//                                                    if (orderListItem.getVerifyNum() > 0) {
//                                                        hasVerifyNum = true;
//                                                    }
//                                                }
//                                            }
//                                            if (hasVerifyNum) {
//                                                showApplyAfterSalesPopup(detailInfo.getOrderCode());
//                                            } else {
//                                                start(ApplyAfterSaleFragment.newInstance(detailInfo.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_HOME));
//                                            }
//                                        } else {
//                                            showApplyAfterSalesPopup(detailInfo.getOrderCode());
//                                        }
//
//                                    } else {
//                                        start(ApplyAfterSaleFragment.newInstance(detailInfo.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_HOME));
//                                    }
                                }
                            }
                        } else if (returnType == 1 || returnType == 2) {
                            start(ApplyAfterSaleFragment.newInstance(detailInfo.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_ONLY, true, true));
                        } else if (returnType == 3) {
                            start(ApplyAfterSaleFragment.newInstance(detailInfo.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_ONLY, true, false));
                        }
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    TurntablePopup turntablePopup;
    String[] mStrs = new String[6];
    String[] mImgs = new String[6];
    Long[] prizeId = new Long[6];
    private final Bitmap[] mImgsBitmap = new Bitmap[6];
    private Bitmap bgBitmap;
    long themeRefId;
    int luckNum;
    String topPoster;

    private void lotteryThemeWrite() {
        Map<String, Object> options = new HashMap<>();
        String userId = "";
        if (AccountHelper.getInstance().getUserInfo() != null
                && AccountHelper.getInstance().getUserInfo().getData() != null
                && AccountHelper.getInstance().getUserInfo().getData().getUserInfo() != null) {
            userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        }
        options.put("orderCode", orderCode);
        options.put("userId", userId);
        RetrofitClient.getInstance().getNewApiService()
                .lotteryThemeWrite(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    luckNum = result.getData().getLuckNum();
                    if (luckNum > 0) {
                        fr_lucky.setVisibility(View.VISIBLE);
                        String pendant = result.getData().getPendant();
                        if (StringUtil.isEmpty(pendant)) {
                            Glide.with(getContext()).asGif().load(R.mipmap.lucky_icon).into(iv_lucky);
                        } else {
                            Glide.with(getContext()).load(pendant).into(iv_lucky);
                        }
                        themeRefId = result.getData().getThemeRefId();
                        topPoster = result.getData().getTopPoster();
                        List<LotteryListBean.LotteryAwardsPOList> lotteryAwardsPOList = result.getData().getLotteryAwardsPOList();
                        String background = result.getData().getBackground();
                        for (int i = 0; i < lotteryAwardsPOList.size(); i++) {
                            mStrs[i] = lotteryAwardsPOList.get(i).getAwardsRefName();
                            mImgs[i] = lotteryAwardsPOList.get(i).getAwardsPicUrl();
                            prizeId[i] = lotteryAwardsPOList.get(i).getId();
                            int finalI = i;
                            Glide.with(getContext()).asBitmap().load(mImgs[i]).into(new SimpleTarget<Bitmap>() {
                                @Override
                                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                    mImgsBitmap[finalI] = resource;
                                }
                            });
                        }
                        Glide.with(getContext()).asBitmap().load(background).into(new SimpleTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                bgBitmap = resource;
                            }
                        });
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }


    private void copy(String text) {
        try {
            android.content.ClipboardManager cmb = (android.content.ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", text);
            cmb.setPrimaryClip(mClipData);
            showToast("复制成功");
        } catch (Exception e) {

        }

    }


    /**
     * 支付popupwindow
     *
     * @param orderCode         订单code
     * @param needPaymentAmount 支付金额
     */
    private void showPaymentPopup(String orderCode, double needPaymentAmount, boolean isRecharge) {
        getPayGatewayNew(orderCode,needPaymentAmount);

    }
    public void getPayGatewayNew(String orderCode,double needPaymentAmount) {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPayGatewayWalmart("0", orderCode, "1")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    PaymentPopup  mPaymentPopup = new PaymentPopup(getContext(),result, this,orderCode,needPaymentAmount+"");
                    mPaymentPopup.setOnPaymentListener(() -> {
                        //付款成功，刷新列表
                        getGoodList();
                    });
                    mPaymentPopup.showPopupWindow();
                    if(!result.getCode().equals("0")){
                        showToast(result.getMessage());
                    }
                    hideLoading();
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    /**
     * 退款详情 - 请求 售后列表
     */
    @SuppressLint("CheckResult")
    private void checkRefundNum(String orderNo) {
        Map<String, Object> options = new HashMap<>();
        Map<String, Object> filters = new HashMap<>();
        filters.put("orderCode", orderNo);
        options.put("limit", "99");
        options.put("page", 1);
        options.put("filters", filters);
        options.put("platformId", "3");

        RetrofitClient.getInstance().getNewApiService()
                .soReturnList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.getData().size() == 1) {
                        String returnCode = result.getData().get(0).getReturnCode();
                        AfterSalesBean.Data data = result.getData().get(0);
                        //start(RefundDetailFragment.newInstance(returnCode));
                        start(RefundDetailFragment.newInstance(returnCode, data.getCourierNumber(),
                                data.getLogisticsCompany(), data.getLogisticsCompanyId(), data.getReturnProduct().get(0).getProductPicPath(), data.getSendBackStatusStr()));
                    } else if (result.getData().size() > 1) {
                        start(OrderRelationAfterSalesListFragment.newInstance(orderNo));
                    }
                }, throwable -> {
                    hideLoading();
                    showToast(throwable.getMessage());
                });
    }

    @Override
    protected int getLayoutId() {//详情layout
        return R.layout.platform_order_detail_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f7f7)
                .init();
    }
    private BaseRVAdapter baseRVAdapter;
    private final List<OrderListBean.Orders>ordersList=new ArrayList<>();
    AMap aMap;

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        map_Newview.onCreate(savedInstanceState);
        initMapView();
        orderCode = getArguments().getString(EXTRA_ORDER_CODE);
        codeList = getArguments().getStringArrayList(EXTRA_PACKAGE_CODE_LIST);
        isGroup = getArguments().getBoolean(EXTRA_ORDER_GROUP);
        isJdStore = getArguments().getBoolean(EXTRA_JD_STORE);

        NoScrollLayoutManager layoutManager = new NoScrollLayoutManager(getActivity());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        tv_goods_list.setLayoutManager(layoutManager);
        orderDetailItemAdapter = new OrderDetailItemAdapter(null);
//        tv_goods_list.setAdapter(orderDetailItemAdapter);

        orderDetailItemAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            //用新增字段seriesParentId
            if (detailInfo.getOrderSource() == 6) {
                return;
            }

            if(!TextUtils.isEmpty(ShareInfo.getInstance().getPositioner())){
                long mpid = orderDetailItemAdapter.getData().get(i).getSeriesParentId();
//            start(GoodsDetailFragment.newInstance(String.valueOf(mpid)));
                GoodsDetailFragment.startFragment(this,String.valueOf(mpid));
            }

        });

        mLogisticsStateAdapter = new LogisticsStateAdapter(null);
        mPackageStateAdapter = new PackageStateAdapter(null);
        mPackageStateAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                PackageInfoBean packageInfoBean = mPackageStateAdapter.getItem(i);
                String packageCode = packageInfoBean.getPackageCode();
                switch (view.getId()) {
                    case R.id.ly_express_delivery_tab_item:
                        mPackageStateAdapter.setSelectPos(i);
                        getLogisticsTrackInfo(packageCode);
                        break;
                }
            }
        });

        rv_logistics_track_item.setAdapter(mLogisticsStateAdapter);
        rv_logistics_track_tab.setAdapter(mPackageStateAdapter);
        NoScrollLayoutManager layoutManager2 = new NoScrollLayoutManager(getActivity());
        layoutManager2.setOrientation(LinearLayoutManager.VERTICAL);
        recy_StoreView.setLayoutManager(layoutManager2);
        baseRVAdapter= new BaseRVAdapter(getActivity(),ordersList) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.recy_store_item_layout;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position) {
                LinearLayout ll_ShopView=holder.getView(R.id.ll_ShopView);
                RecyclerView tv_goods_list_New=holder.getView(R.id.tv_goods_list_New);
                NoScrollLayoutManager layoutManager2 = new NoScrollLayoutManager(getActivity());
                layoutManager2.setOrientation(LinearLayoutManager.VERTICAL);
                tv_goods_list_New.setLayoutManager(layoutManager2);
                ImageView iv_delivery_type=holder.getImageView(R.id.iv_delivery_type);
                if(detailInfo.getOrderSource()==19){
                    ll_ShopView.setVisibility(View.GONE);
                }else {
                    ll_ShopView.setVisibility(View.VISIBLE);
                }

                switch (ordersList.get(position).getExtField1()){//1-极速达 2-准时达 3-全城配
                        case "1":
                            iv_delivery_type.setImageResource(R.drawable.ic_order_fast_access);
                            break;
                        case "2":
                            iv_delivery_type.setImageResource(R.mipmap.mine_half_day_delivery);
                            break;
                        case "3":
                            iv_delivery_type.setImageResource(R.drawable.ic_citywide_delivery);
                            break;
                        default:
                            iv_delivery_type.setImageResource(R.drawable.ic_order_fast_access);
                            break;
                }


                OrderDetailItemAdapter   orderDetailItemAdapter2 = new OrderDetailItemAdapter(null);

                orderDetailItemAdapter2.setOnItemClickListener((baseQuickAdapter, view, i) -> {
                    //用新增字段seriesParentId
                    if (detailInfo!=null&&detailInfo.getOrderSource() == 6) {
                        return;
                    }
                    if(detailInfo.getOrderSource()!=19){
                        if(!TextUtils.isEmpty(ShareInfo.getInstance().getPositioner())){
                            long mpid = orderDetailItemAdapter2.getData().get(i).getSeriesParentId();
//                    start(GoodsDetailFragment.newInstance(String.valueOf(mpid)));
                            GoodsDetailFragment.startFragment(PlatformOrderDetailFragment.this,String.valueOf(mpid));
                        }
                    }


                });
                tv_goods_list_New.setAdapter(orderDetailItemAdapter2);
                TextView tv_shop_New=holder.getTextView(R.id.tv_shop_New);
                tv_shop_New.setText(ordersList.get(position).getStoreName());
                LinearLayout ll_LookMoreShopList_New= holder.getView(R.id.ll_LookMoreShopList_New);
                LinearLayout ll_RecyViewMore_New=holder.getView(R.id.ll_RecyViewMore_New);
                TextView tv_AllShopNum_New=holder.getTextView(R.id.tv_AllShopNum_New);
                ImageView iv_lookMoreIcon_New=holder.getImageView(R.id.iv_lookMoreIcon_New);
                if(ordersList.get(position).getItems().size()>3){
                    ll_LookMoreShopList_New.setVisibility(View.VISIBLE);
                    int heightInPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 330, getResources().getDisplayMetrics());
                    LinearLayout.LayoutParams layoutParams=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,heightInPx);
                    ll_RecyViewMore_New.setLayoutParams(layoutParams);
                }
                int num=0;
                for (int i=0;i<ordersList.get(position).getItems().size();i++){
                    num=num+ordersList.get(position).getItems().get(i).getProductItemNum();
                }

                tv_AllShopNum_New.setText("共"+num+"件");
                holder.getView(R.id.iv_MenDianMessage).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        getShopData(ordersList.get(position).getStoreId()+"");
                    }
                });
                ll_LookMoreShopList_New.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(ordersList.get(position).isLookMore2()){
                            ordersList.get(position).setLookMore2(false);
                            int heightInPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 330, getResources().getDisplayMetrics());
                            LinearLayout.LayoutParams layoutParams=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,heightInPx);
                            ll_RecyViewMore_New.setLayoutParams(layoutParams);
                            iv_lookMoreIcon_New.setImageResource(R.mipmap.jiantou_xiangxia_icon);
                        }else {
                            ordersList.get(position).setLookMore2(true);
                            LinearLayout.LayoutParams layoutParams=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
                            ll_RecyViewMore_New.setLayoutParams(layoutParams);
                            iv_lookMoreIcon_New.setImageResource(R.mipmap.jiantou_xiangshang_icon);

                        }
                    }
                });
                orderDetailItemAdapter2.setNewData(ordersList.get(position).getItems());
            }
        };
        recy_StoreView.setAdapter(baseRVAdapter);
        ns_info.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if(detailInfo!=null&&detailInfo.getOrderStatus()==1060){
                    // 这里可以添加你的逻辑代码
                    // 例如，检查scrollY值来判断NestedScrollView是否滑动到顶部或底部
                    if (scrollY <=60) {
                        if(ly_title_bar!=null){
                            StatusTopBar(true);
                            ly_title_bar.setBackgroundColor(Color.parseColor("#00000000"));
                        }
                        // NestedScrollView滑动到了顶部
                    }else {
                        if(ly_title_bar!=null){
                            StatusTopBar(false);
                            ly_title_bar.setBackgroundColor(Color.parseColor("#F3F5F6"));
                        }

                    }

                }else {
                    if(ly_title_bar!=null){
                        StatusTopBar(false);
                        ly_title_bar.setBackgroundColor(Color.parseColor("#F3F5F6"));
                    }
                }

                int totalScrollRange = v.getChildAt(0).getHeight() - v.getHeight();
                if (scrollY >= totalScrollRange) {
                    // NestedScrollView滑动到了底部
                }
            }
        });

        recy_imageView.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.HORIZONTAL,false));
        getGoodList();
        getShowPopup();
        lotteryThemeWrite();
        getAdSource();
    }
    private UiSettings uiSettings;
    private void initMapView(){
        if (aMap == null) {
            aMap = map_Newview.getMap();
//            //地图ui界面设置
            uiSettings = aMap.getUiSettings();
//            //地图比例尺的开启
            uiSettings.setScaleControlsEnabled(false);
//            //关闭地图缩放按钮 就是那个加号 和减号
            uiSettings.setZoomControlsEnabled(false);

//            aMap.setOnMapClickListener(this);
            //对amap添加移动地图事件监听器
//            aMap.setOnCameraChangeListener(this);
//            aMap.setMapType(com.amap.api.maps.AMap.MAP_TYPE_NIGHT);//夜景地图模式

        }

    }

    private void getAdSource() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getCartAdSourceCart("SHOPPING_CART_PAGE", "ShiliOldStreetPlus", "3")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result == null || result.getData() == null) {
                        return;
                    }
                    List<CartAdSourceBean.ShiliOldStreetPlus> ShiliOldStreetPlus = result.getData().getShiliOldStreetPlus();
                    if (ShiliOldStreetPlus != null && ShiliOldStreetPlus.size() > 0) {
                        getMemberInfo();
                        String imageUrl = ShiliOldStreetPlus.get(0).getImageUrl();
                        Glide.with(getContext()).load(imageUrl).into(iv_plus_icon);
                        iv_close_vip.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                rl_plus_vip_view.setVisibility(View.GONE);
                            }
                        });

                    }
                }, throwable -> {
                    Timber.e(throwable.getMessage());
                });
    }

    private void getMemberInfo() {
        Map<String, Object> options = new HashMap<>();
        String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("mobile", mobile);
        options.put("upgradeType", 3);
        RetrofitClient.getInstance().getNewApiService()
                .getMemberInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    boolean isPlus = false;
                    if (result != null && result.getData() != null) {
                        List<PlusVipBean.Tags> tags = result.getData().getTags();
                        if (tags != null && tags.size() > 0) {
                            for (PlusVipBean.Tags tagItem : tags) {
                                List<PlusVipBean.CustTag> custTag = tagItem.getCustTag();
                                if (custTag != null && custTag.size() > 0) {
                                    for (PlusVipBean.CustTag custItem : custTag) {
                                        String key = custItem.getKey();
                                        if ("SVIP".equals(key)) {
                                            isPlus = true;
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (!isPlus) {
                        rl_plus_vip_view.setVisibility(View.VISIBLE);
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    //准时宝信息
    private void getTimeoutFlag() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getTimeoutFlag(storeId + "")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result != null && result.getData() != null && !result.getData().isEmpty()) {
                        ll_ji_ji_bao.setVisibility(View.VISIBLE);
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

    private void orderArrivalTime() {
        Map<String, Object> option = new HashMap<>();
        option.put("orderCode", orderCode);
        RetrofitClient.getInstance()
                .getNewApiService()
                .orderArrivalTime(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result != null && result.getData() != null) {
                        getTimeoutFlag();
                        String statusStr = result.getData().getStatusStr();
                        String timeoutMinutes = result.getData().getTimeoutMinutes();
                        if (!StringUtil.isEmpty(timeoutMinutes) && "1".equals(result.getData().getTimeoutFlag())) {
                            tv_ji_ji_bao_state.setText("超时" + timeoutMinutes + "分钟  " + statusStr);
                        } else {
                            tv_ji_ji_bao_state.setText(statusStr);
                        }
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onOrderEvent(OrderButtonEvent event) {
        if(event.isUpData()){
            getGoodList();
        }
    }
    /**
     * 订单详情接口调用
     */
    @SuppressLint("CheckResult")
    private void getGoodList() {
        Map<String, Object> options = new HashMap<>();
//        options.put("flag", "fdpimcsr");
//        options.put("orderCode", orderCode);
//        options.put("platformId", 3);
        options.put("flag", "fdpimcsro");
        options.put("orderCode", orderCode);
        options.put("platformId", 3);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getOrderDetails(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    parentOrderCode = result.getOrderCode();
                    detailInfo = result;
                    extField4 = result.getExtField4();
                    if (detailInfo.getOrders().get(0).getSoCommunityGroupon() != null && detailInfo.getOrders().get(0).getSoCommunityGroupon().getHermesId() != null) {
                        groupOrderDetailSun.setVisibility(View.VISIBLE);
                        lyContactMerchant.setVisibility(View.VISIBLE);
                        contactMerchantLine.setVisibility(View.VISIBLE);
                    } else {
                        lyContactMerchant.setVisibility(View.GONE);
                        contactMerchantLine.setVisibility(View.GONE);
                    }
                    ordersList.clear();
                    ordersList.addAll(result.getOrders());
                    baseRVAdapter.notifyDataSetChanged();

                    bindData(result);


                    if (!isDestroyed && ll_all != null) {
                        ll_all.setVisibility(View.VISIBLE);
                    }

                }, throwable -> {
                    hideLoading();
                    if (!isDestroyed && ll_all != null) {
                        ll_all.setVisibility(View.GONE);
                        ll_layoutNoData.setVisibility(View.VISIBLE);
                    }

//                    showToast("系统异常");
                });
    }

    private PopupWindow popupWindowOrder;
    private final List<OrderListBean.Orders>  orderList1=new ArrayList<>();
    private final List<OrderListBean.Orders>  orderList2=new ArrayList<>();
    private final List<OrderListBean.Orders>  orderList3=new ArrayList<>();
    private void getGoodList(String orderCode,boolean isPayOrcancle) {
        Map<String, Object> options = new HashMap<>();
//        options.put("flag", "fdpimcsr");
//        options.put("orderCode", orderCode);
//        options.put("platformId", 3);
        options.put("flag", "fdpimcsro");
        options.put("orderCode", orderCode);
        options.put("platformId", 3);
        Log.d("==参数==","=="+ options);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getOrderDetails(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    orderList1.clear();
                    orderList2.clear();
                    orderList3.clear();
                    for (int i=0;i<result.getOrders().size();i++){
                        OrderListBean.Orders orders=result.getOrders().get(i);
                        if(orders.getExtField1().equals("1")){
                            orderList1.add(orders);
                        }
                        if(orders.getExtField1().equals("2")){
                            orderList2.add(orders);
                        }
                        if(orders.getExtField1().equals("3")){
                            orderList3.add(orders);
                        }
                    }
                    orderListShow(result,isPayOrcancle);

                }, throwable -> {
                    hideLoading();
//                    showToast("系统异常");
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //拆单支付Ot 多态取消订单
    private void orderListShow( OrderListBean.Data result, boolean isPayOrcancle){
        if(popupWindowOrder!=null){
            if(popupWindowOrder.isShowing()){
                return;
            }
        }
        View inflateCard = View.inflate(getActivity(), R.layout.show_order_cdan_carlayout, null);
        popupWindowOrder = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        int listitem=orderList1.size()+orderList2.size()+orderList3.size();
        if(listitem>3){
            int heightInPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 540, getResources().getDisplayMetrics());
            popupWindowOrder.setHeight(heightInPx);
        }
        popupWindowOrder.setFocusable(true);
        popupWindowOrder.setOutsideTouchable(true);
        popupWindowOrder.setAnimationStyle(R.style.anim_menu_bottombar);
        WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
        lp.alpha = 0.8f;
        getActivity().getWindow().setAttributes(lp);
        popupWindowOrder.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
                lp.alpha = 1f;
                getActivity().getWindow().setAttributes(lp);
            }
        });
        TextView tv_titleEG=inflateCard.findViewById(R.id.tv_titleEG);
        TextView tv_Title=inflateCard.findViewById(R.id.tv_Title);
        Button btn_cancle_shop=inflateCard.findViewById(R.id.btn_cancle_shop);
        Button btn_GoPai_shop=inflateCard.findViewById(R.id.btn_GoPai_shop);

        if(isPayOrcancle){
            tv_Title.setText("合并支付");
            tv_titleEG.setText("由于以下订单是合并下单的订单，需要一起支付");
            btn_cancle_shop.setText("暂不支付");
            btn_GoPai_shop.setText("继续支付");
        }else {
            tv_Title.setText("合并取消");
            tv_titleEG.setText("由于以下订单是合并下单的订单，需要一起取消");
            btn_cancle_shop.setText("暂不取消");
            btn_GoPai_shop.setText("继续取消");
        }
        RecyclerView recyclerView_CDshop=inflateCard.findViewById(R.id.recyclerView_CDshop);
        RecyclerView recyclerView_CDshop2=inflateCard.findViewById(R.id.recyclerView_CDshop2);
        RecyclerView recyclerView_CDshop3=inflateCard.findViewById(R.id.recyclerView_CDshop3);

        recyclerView_CDshop.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.VERTICAL,false));
        recyclerView_CDshop2.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.VERTICAL,false));
        recyclerView_CDshop3.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.VERTICAL,false));
        if(orderList2.size()>0){
            recyclerView_CDshop2.setVisibility(View.VISIBLE);
        }else {
            recyclerView_CDshop2.setVisibility(View.GONE);
        }
        if(orderList3.size()>0){
            recyclerView_CDshop3.setVisibility(View.VISIBLE);
        }else {
            recyclerView_CDshop3.setVisibility(View.GONE);
        }

        recyclerView_CDshop.setAdapter(setRecyaAdpter(orderList1));
        recyclerView_CDshop2.setAdapter(setRecyaAdpter(orderList2));
        recyclerView_CDshop3.setAdapter(setRecyaAdpter(orderList3));
        btn_cancle_shop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowOrder.dismiss();
            }
        });
        inflateCard.findViewById(R.id.btn_close_shop).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowOrder.dismiss();
            }
        });
        btn_GoPai_shop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowOrder.dismiss();
                if(isPayOrcancle){
                    showPaymentPopup(detailInfo.getParentOrderCode(), result.getPaymentAmount(), true);
                }else {
                    getCancelReason(detailInfo.getOrderCode());

                }

            }
        });
        popupWindowOrder.showAtLocation(getActivity().findViewById(R.id.ly_pull_refresh),
                Gravity.BOTTOM, 0, 0);
    }
    private  BaseRVAdapter setRecyaAdpter(List<OrderListBean.Orders> orders){
        BaseRVAdapter baseRVAdapter=new BaseRVAdapter(getActivity(),orders) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.recy_order_cd_item_layout;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position) {
                ConstraintLayout consrarLayout=holder.getView(R.id.consrarLayout);
                ImageView iv_delivery_type=holder.getImageView(R.id.iv_delivery_type);
                TextView tv_chadanTitle=holder.getTextView(R.id.tv_chadanTitle);
                tv_chadanTitle.setText("配送单"+(position+1));
                RecyclerView rv_pictureView=holder.getView(R.id.rv_pictureView);
                TextView tv_count=holder.getTextView(R.id.tv_count);
                TextView tv_price=holder.getTextView(R.id.tv_price);
                int num=0;
//                double shifu=0;
                for (int i=0;i<orders.get(position).getItems().size();i++){
                    num=num+orders.get(position).getItems().get(i).getProductItemNum();
//                    shifu=shifu+orders.get(position).getItems().get(i).getProductItemAmount();
                }
                if(position==0){
                    iv_delivery_type.setVisibility(View.VISIBLE);
                }else {
                    iv_delivery_type.setVisibility(View.GONE);
                }
//                iv_delivery_type.setVisibility(View.VISIBLE);
                tv_count.setText("共"+num+"件");
                SpannableString span6 = StringUtil.changTVsize("￥" + orders.get(position).getPaymentAmount(), 0.7f);
                tv_price.setText(span6);
                AppCommonValueUtils.setTextPrice(mContext,tv_price,orders.get(position).getPaymentAmount()+"");

                rv_pictureView.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.HORIZONTAL,false));
                rv_pictureView.setAdapter(new BaseRVAdapter(getActivity(),orders.get(position).getItems()) {
                    @Override
                    public int getLayoutId(int viewType) {
                        return R.layout.item_order_image_new;
                    }

                    @Override
                    public void onBind(BaseViewHolder holder2, int position2) {
                        ImageView imageView = holder2.getView(R.id.imageView);
                        Glide.with(mContext)
                                .load(orders.get(position).getItems().get(position2).getProductPicPath())
                                .placeholder(R.drawable.wem_image_product_placeholder).error(R.drawable.wem_image_product_placeholder)
                                .apply(GlideUtils.circleCrop(8))
                                .into(imageView);
                    }

                });
                switch (orders.get(position).getExtField1()){//1-极速达 2-准时达 3-全城配
                    case "1":
                        consrarLayout.setVisibility(View.VISIBLE);
                        iv_delivery_type.setImageResource(R.drawable.ic_order_fast_access);
                        break;
                    case "2":
                        consrarLayout.setVisibility(View.VISIBLE);
                        iv_delivery_type.setImageResource(R.mipmap.mine_half_day_delivery);
                        break;
                    case "3":
                        consrarLayout.setVisibility(View.VISIBLE);
                        iv_delivery_type.setImageResource(R.drawable.ic_citywide_delivery);
                        break;
//                    default:
//                        iv_delivery_type.setImageResource(R.drawable.ic_order_fast_access);
//                        break;
                }


            }
        };
        return baseRVAdapter;
    }

    /**
     * 订单详情接口调用
     */
    @SuppressLint("CheckResult")
    private void getShowPopup() {
        Map<String, Object> options = new HashMap<>();
        options.put("activityCode", "202204141654210021");
        options.put("orderCode", orderCode);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getShowPopup(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    paymentResultPopBean = result;
                    hideLoading();
                    if ("0".equals(paymentResultPopBean.getCode()) & "true".equals(paymentResultPopBean.getData().getShowFlag())) {
                        orderDetailRedPackageFragment.setVisibility(View.VISIBLE);
                    } else {
                        orderDetailRedPackageFragment.setVisibility(View.GONE);
                    }
                }, throwable -> {
//                    orderDetailRedPackageFragment.setVisibility(View.GONE);
                    hideLoading();
//                    ToastUtil.alert(getContext(), "系统异常！");
                    Timber.e(throwable, throwable.getMessage());
                });

    }


    /* 分享弹窗
     */
    private void showPopShare(String getOrderCode, String sharedImageURL, PromptReceiveRedEnvelopePopup promptReceiveRedEnvelopePopup) {
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (userinfo == null) {
            return;
        }
        String title = userinfo.getNickname() + "给你发红包啦，快来领取吧！ 比比谁最大~";
        String mSharedContent = "领红包啦";

        Glide.with(getContext()).asBitmap().load(sharedImageURL).into(new SimpleTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                mSharedBitmap = resource;
                ShareWXHelper.getInstance().shareMimiProgramShopAndRedBackageActive(getContext(), mSharedBitmap, title, mSharedContent, sharedImageURL, getOrderCode);
            }
        });
    }


    /**
     * 订单详情数据绑定
     *
     * @param result 接口数据对象
     */
    private double PaymentAmount;
    private void bindData(OrderListBean.Data result) {

        final BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());
        final List<OrderListBean.Orders> ordersBeanList = result.getOrders();

        binding.titleStatus.setText(result.getOrderStatusStr());
        //  //orderStatus: 1010待支付  1050待发货  1060已发货  1070待评价 1999已完成 9000已取消
        binding.actionBtns.btnCancelOrder.setVisibility(View.GONE);
        binding.actionBtns.btnApplyRefund.setVisibility(View.GONE);
        binding.actionBtns.btnApplyAfterSales.setVisibility(View.GONE);
        binding.actionBtns.btnDeleteOrder.setVisibility(View.GONE);
        binding.actionBtns.btnImmediatelyPayment.setVisibility(View.GONE);
        binding.actionBtns.btnConfirmOrder.setVisibility(View.GONE);
        binding.actionBtns.btnBuyAgain.setVisibility(View.GONE);


//        Log.d("===","=getOrderSource="+result.getOrderSource());

        if(result.operations.canPay.display){//去支付
            binding.actionBtns.btnImmediatelyPayment.setVisibility(View.VISIBLE);
        }else {
            binding.actionBtns.btnImmediatelyPayment.setVisibility(View.GONE);
        }

        if(result.operations.canCancel.display){//取消订单
            binding.actionBtns.btnCancelOrder.setVisibility(View.VISIBLE);
        }else {
            binding.actionBtns.btnCancelOrder.setVisibility(View.GONE);
        }

        if(result.operations.canRecart.display){//再次购买
            binding.actionBtns.btnBuyAgain.setVisibility(View.VISIBLE);
        }else {
            binding.actionBtns.btnBuyAgain.setVisibility(View.GONE);
        }
        if(result.operations.canShowInvoice.display){//查看发票

            binding.actionBtns.btnLookInvoice.setVisibility(View.VISIBLE);
        }else {
            binding.actionBtns.btnLookInvoice.setVisibility(View.GONE);
        }
        if(result.operations.canRequireInvoice.display){//开发票
            binding.actionBtns.btnOpenFP.setVisibility(View.VISIBLE);
        }else {
            binding.actionBtns.btnOpenFP.setVisibility(View.GONE);
        }

        if(result.operations.canAfterSale.display){//申请售后
            binding.actionBtns.btnApplyAfterSales.setVisibility(View.VISIBLE);
        }else {
            binding.actionBtns.btnApplyAfterSales.setVisibility(View.GONE);
        }
//        if(result.operations.canImmediatelyEvaluate.display){//去评价
//            binding.actionBtns.btnImmediatelyRate.setVisibility(View.GONE);
//        }else {
//            binding.actionBtns.btnImmediatelyRate.setVisibility(View.GONE);
//        }

        if(result.operations.canImmediatelyEvaluate.display){//去评价
            btn_GouPingJBtn.setVisibility(View.VISIBLE);
        }else {
            btn_GouPingJBtn.setVisibility(View.GONE);
        }
        if(result.operations.canDelete.display){//删除订单
            binding.actionBtns.btnDeleteOrder.setVisibility(View.VISIBLE);
        }else {
            binding.actionBtns.btnDeleteOrder.setVisibility(View.GONE);
        }

        if(result.operations.canReorderInvoice.display){//再次开票
            tv_ZaiCiOpen.setVisibility(View.VISIBLE);
        }else {
            tv_ZaiCiOpen.setVisibility(View.GONE);

        }

        Log.d("===getExtField7==","=="+result.getExtField7());
        Log.d("===getExtField8==","=="+result.getExtField8());
        //我的  终点
        if (!TextUtils.isEmpty(result.getExtField7())) {
            //文字显示标注，可以设置显示内容，位置，字体大小颜色，背景色旋转角度,Z值等
//            TextOptions textOptions = new TextOptions()
//                    .position(new LatLng(Double.parseDouble(result.getExtField8()), Double.parseDouble(result.getExtField7())))
//                    .text("终点").fontColor(Color.BLUE).fontSize(30).rotate(0).align(Text.ALIGN_CENTER_HORIZONTAL, Text.ALIGN_CENTER_VERTICAL)
//                    .zIndex(1.f).typeface(Typeface.DEFAULT_BOLD)
//                    ;
//            aMap.addText(textOptions);
            Marker marker1 = aMap.addMarker(new MarkerOptions()
                    .anchor(0.5f, 0.5f)
                    .position(new LatLng(Double.parseDouble(result.getExtField8()), Double.parseDouble(result.getExtField7())))
                    .icon(BitmapDescriptorFactory.fromBitmap(BitmapFactory
                            .decodeResource(getResources(), R.mipmap.zhongdian_icond)))
                    .draggable(true));
//            marker1.setTitle("终点");
            marker1.showInfoWindow();
            aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(Double.parseDouble(result.getExtField8()),
                    Double.parseDouble(result.getExtField7())), 15));
        }
//        if (!TextUtils.isEmpty(result.getStoreLat())) {
//            Marker marker = aMap.addMarker(new MarkerOptions()
//                    .position(new LatLng(Double.parseDouble(bean.getStoreLat()), Double.parseDouble(bean.getStoreLng())))
//                    .icon(BitmapDescriptorFactory.fromBitmap(BitmapFactory
//                            .decodeResource(getResources(), R.mipmap.icon_shop_hourse)))
//                    .draggable(true));
//
//            marker.setTitle("商家已接单");
//            marker.showInfoWindow();
//        }
//        Log.d("====getPaymentChannel==","=="+result.getPaymentChannel());
        if(!TextUtils.isEmpty(result.getPaymentChannel())&&result.getPaymentChannel().equals("201")){
            ly_invoice.setVisibility(View.GONE);
        }else {
            if(result.operations.canShowInvoice.display) {//查看发票
                tv_invoice.setText("已开发票");
                ly_invoice.setVisibility(View.VISIBLE);

            }else {
                tv_invoice.setText("未开发票");
                ly_invoice.setVisibility(View.VISIBLE);
            }
        }


        if(result.getOrderStatus()==1999){
           btn_MoreOrBtn.setVisibility(View.VISIBLE);

            if(result.operations.canAfterSale.display){//申请售后
                tv_shenqingshou.setVisibility(View.VISIBLE);
                view_lineOrder.setVisibility(View.VISIBLE);
            }else {
                tv_shenqingshou.setVisibility(View.GONE);
                view_lineOrder.setVisibility(View.GONE);

            }

            binding.actionBtns.btnApplyAfterSales.setVisibility(View.GONE);
            binding.actionBtns.btnDeleteOrder.setVisibility(View.GONE);
            if(result.operations.canDelete.display){//删除订单
                tv_shanchudingdan.setVisibility(View.VISIBLE);
            }else {
                tv_shanchudingdan.setVisibility(View.GONE);
            }
        }else if(result.getOrderStatus()==1050){
            binding.actionBtns.btnOpenFP.setVisibility(View.GONE);
            ll_peisongXQ.setVisibility(View.GONE);

        }else if(result.getOrderStatus()==1060){
            ll_peisongXQ.setVisibility(View.VISIBLE);
            map_Newview.setVisibility(View.VISIBLE);
            view_topMap.setVisibility(View.VISIBLE);
            ll_ordertiltlems.setVisibility(View.GONE);
            title_status.setVisibility(View.GONE);
            btn_MoreOrBtn.setVisibility(View.GONE);
            StatusTopBar(true);

//            if(result.operations.canReorderInvoice.display){
//                tv_ZaiCiOpen.setVisibility(View.VISIBLE);
//            }else {
//                tv_ZaiCiOpen.setVisibility(View.GONE);
//            }
//            binding.actionBtns.btnDeleteOrder.setVisibility(View.GONE);
//            binding.actionBtns.btnApplyAfterSales.setVisibility(View.GONE);
//            if(result.operations.canDelete.display){
//                tv_shanchudingdan.setVisibility(View.VISIBLE);
//            }else {
//                tv_shanchudingdan.setVisibility(View.GONE);
//            }
        }else {

            btn_MoreOrBtn.setVisibility(View.GONE);
        }


//        binding.viewDelivery.tvCreateTime.setText(result.getOrderCreateTimeStr());

        binding.viewAddress.tvUserName.setText(result.getGoodReceiverName());
        binding.viewAddress.tvUserPhone.setText(result.getGoodReceiverMobile());
        Log.d("====tvUserAddress==","=="+result.getFullGoodReceiverAddress());
        binding.viewAddress.tvUserAddress.setText(result.getFullGoodReceiverAddress());
        binding.viewOrderInfo.tvPayType.setText(result.getPaymentChannelStr());
        binding.viewOrderInfo.tvPayTime.setText(result.getOrderPaymentTimeStr());
        if(!TextUtils.isEmpty(result.getParentOrderCode())&&!result.getParentOrderCode().equals("0")){
            binding.viewOrderInfo.tvOrderZDDH.setText(result.getParentOrderCode());
        }else {
            binding.viewOrderInfo.llZDDH.setVisibility(View.GONE);
        }
        if(!TextUtils.isEmpty(result.getOrderCancelDateStr())){
            binding.viewOrderInfo.tvCancleTime.setText(result.getOrderCancelDateStr());
        }else {
            binding.viewOrderInfo.llCanCleTime.setVisibility(View.GONE);
        }
        if(!TextUtils.isEmpty(result.getPayNo())){
            binding.viewOrderInfo.tvOderJYDH.setText(result.getPayNo());
        }else {
            binding.viewOrderInfo.llJYdanhao.setVisibility(View.GONE);
        }
        Log.d("===已完成==","=="+result.getOrderReceiveDateStr());
        if(!TextUtils.isEmpty(result.getOrderReceiveDateStr())){
            binding.viewOrderInfo.tvQRSHTime.setText(result.getOrderReceiveDateStr());

        }else {
            binding.viewOrderInfo.llQeshTime.setVisibility(View.GONE);

        }
        Log.d("===ReceiveDateStr==",result.getOrderStatus()+"=="+result.getOrderReceiveDateStr());

        OrderListBean.Orders ordersBean = ordersBeanList.get(0);
        orderId = result.getOrderCode();
        extField1=result.getExtField1();
//        operateType = result.getProductOperateType().getOperateType();
        storeId = result.getStoreId();
        orderArrivalTime();

        tv_shop.setText(result.getStoreName());

        helper.setGone(R.id.ly_integral, result.getOrderGivePoints() > 0);
        tv_integral.setText(result.getOrderGivePoints() + "");
        tv_order_code.setText(result.getOrderCode());
        tv_order_time.setText(result.getOrderCreateTimeStr());
        tv_pay_time.setText(result.getOrderPaymentTimeStr());
        if(TextUtils.isEmpty(result.getOrderPaymentTimeStr())){
            ll_pay_time.setVisibility(View.GONE);
        }else {
            ll_pay_time.setVisibility(View.VISIBLE);

        }
//        tv_running_tab.setText(result.geti);

        SpannableString span1 = StringUtil.changTVsize("+" + PriceUtils.formatPrice(result.getOrderShareAmount().getAmountShareDeliveryFee()), 0.83f);
        tv_apple_peisong.setText(span1);//配送费
        //ll_gouwukaView.setVisibility(View.VISIBLE);
        //tv_gouwuka.setText("");//购物卡

        if (!TextUtils.isEmpty(result.getOrderShareAmount().getAmountSharePackaging())) {
            SpannableString span3 = StringUtil.changTVsize("+" + PriceUtils.formatPrice(result.getOrderShareAmount().getAmountSharePackaging()), 0.83f);//包装费不显示负号
            helper.setText(R.id.tv_baozhuang, span3);//包装费
            helper.getView(R.id.ll_baozhuang).setVisibility(View.VISIBLE);
        } else {
            helper.getView(R.id.ll_baozhuang).setVisibility(View.VISIBLE);
        }
        if (result.getOrderShareAmount().getAmountShareCoupon() != 0) {
            SpannableString span5 = StringUtil.changTVsize("-" + PriceUtils.formatPrice(result.getOrderShareAmount().getAmountShareCoupon()), 0.83f);
            helper.setText(R.id.tv_shop_coupons, span5);
            helper.setGone(R.id.ly_shop_coupons, true);
        } else {
            helper.setGone(R.id.ly_shop_coupons, false);
        }
        if(result.getOrderShareAmount().getAmountSharePromotion()>0){
            SpannableString span4 = StringUtil.changTVsize("-" + PriceUtils.formatPrice(result.getOrderShareAmount().getAmountSharePromotion()), 0.83f);
            tv_cuxiao.setText(span4);
            ly_cuxiao.setVisibility(View.VISIBLE);
        }else {
            ly_cuxiao.setVisibility(View.GONE);
        }


        SpannableString span6;
        SpannableString span2 = StringUtil.changTVsize("" + PriceUtils.formatPrice(result.getProductAmount()), 0.83f);
        helper.setText(R.id.tv_zonge, span2);

        if (!TextUtils.isEmpty(result.getOrderStatusStr())) {
            //title
            helper.setText(R.id.title_status, result.getOrderStatusStr());
            helper.setGone(R.id.ll_time_remaining, false);
            if (result.getOrderStatusStr().contains("待支付")) {
                span6 = StringUtil.changTVsize("￥" + result.getNeedPaymentAmount(), 0.7f);
                helper.setText(R.id.tv_sfje_tips, "实际支付:");
                helper.setGone(R.id.ll_time_remaining, true);
            } else if (result.getOrderStatusStr().contains("已取消")) {
                if (result.getOrderPaymentStatus() == 0) {
                    span6 = StringUtil.changTVsize("￥" + result.getNeedPaymentAmount(), 0.7f);
                    helper.setText(R.id.tv_sfje_tips, "实际支付:");
                } else {
                    span6 = StringUtil.changTVsize("￥" + result.getPaymentAmount(), 0.7f);
                    helper.setText(R.id.tv_sfje_tips, "实际支付:");
                }
                helper.setGone(R.id.ll_time_remaining, true);
                helper.setText(R.id.time_remaining, "取消时间：" + result.getOrderCancelDateStr());
            } else {
                if (result.getOrderStatusStr().contains("用户已签收")) {
                    helper.setGone(R.id.ll_time_remaining, true);
                    helper.setText(R.id.tv_estimated_delivery_time, "送达时间");
                    helper.setText(R.id.time_remaining, "签收时间：" + result.getReceiveTimeStr());
                } else if (result.getOrderStatusStr().contains("已完成")) {
                    helper.setGone(R.id.ll_time_remaining, true);
                    helper.setText(R.id.tv_estimated_delivery_time, "送达时间");
                    helper.setText(R.id.time_remaining, "完成时间：" + result.getOrderCompleteDateStr());
                }else if (result.getOrderStatusStr().contains("待配送")) {
                    if (!TextUtils.isEmpty(result.getExpectArrivalStartTime())) {
                    }
                }
            }
        }
        PaymentAmount=result.getPaymentAmount();
        span6 = StringUtil.changTVsize("" + PriceUtils.formatPrice(PaymentAmount), 0.7f);
        helper.setText(R.id.tv_sfje_tips, "实际支付:");
        tv_add_comment.setText(span6);
        tv_pay_type.setText(result.getPaymentChannelStr());
        if(TextUtils.isEmpty(result.getPaymentChannelStr())){
            ll_pay_type.setVisibility(View.GONE);
        }else {
            ll_pay_type.setVisibility(View.VISIBLE);
        }

//        shopPhone.addAll(result.getTelPhones());
        shopKfId = result.getCsTekGroupId();



//        if (result.getProductOperateType().getIconText().equals("到家") || result.getProductOperateType().getIconText().equals("外卖")) {
//            helper.setGone(R.id.ll_sd_time, true);
//
//            // 送达时间
//            if (!TextUtils.isEmpty(result.getExpectArrivalStartTime())) {
//                long zitiTime = DateUtil.timestampFromTime(result.getExpectArrivalStartTime(), DateUtil.DateFormatYMdHms);
//                helper.setText(R.id.tv_sd_time, result.getExpectArrivalStartTime());
//            }
//
//            helper.setGone(R.id.ll_peisong, !TextUtils.isEmpty(ordersBean.getOrderDeliveryFee()) && !ordersBean.getOrderDeliveryFee().equals("0.00") && !ordersBean.getOrderDeliveryFee().equals("0.0")
//                    && !ordersBean.getOrderDeliveryFee().equals("0"));
//
//        } else {
//            helper.setGone(R.id.ll_sd_time, false);
//            helper.setGone(R.id.ll_peisong, true);
//        }
        Log.d("==留言==","=="+ordersBean.getOrderRemarkUser());
        if (!TextUtils.isEmpty(result.getOrderRemarkUser())) {
            ly_remarkNew.setVisibility(View.VISIBLE);
            tv_remarkNew.setText(result.getOrderRemarkUser());
        } else {
            ly_remarkNew.setVisibility(View.VISIBLE);
        }
        if(result.getOrderSource()==19){
            ly_remarkNew.setVisibility(View.GONE);
            ly_invoice.setVisibility(View.GONE);
            ll_jiaoyimend.setVisibility(View.VISIBLE);
            tv_jiaoyimendian.setText(ordersBean.getStoreName());
            binding.viewOrderInfo.llJYdanhao.setVisibility(View.GONE);

            //  //orderStatus: 1010待支付  1050待发货  1060已发货  1070待评价 1999已完成 9000已取消
            binding.viewDelivery.rootLayout.setVisibility(View.GONE);
            binding.viewAddress.llAddressView.setVisibility(View.GONE);
            helper.setGone(R.id.ll_peisong,false);
            helper.getView(R.id.ll_baozhuang).setVisibility(View.GONE);
            binding.viewOrderInfo.llQeshTime.setVisibility(View.GONE);
            binding.viewOrderInfo.lyRemarks.setVisibility(View.GONE);
            if(result.getOrderStatus()==1010){//
                binding.actionBtns.btnImmediatelyPayment.setVisibility(View.VISIBLE);
            }else if(result.getOrderStatus()==1999){
//                btn_MoreOrBtn.setVisibility(View.GONE);
                if(result.operations.canDelete.display){
//                    binding.actionBtns.btnDeleteOrder.setVisibility(View.VISIBLE);
                    tv_shanchudingdan.setVisibility(View.VISIBLE);
                }else {
//                    binding.actionBtns.btnDeleteOrder.setVisibility(View.GONE);
                    tv_shanchudingdan.setVisibility(View.GONE);

                }
                if(result.operations.canAfterSale.display){
                    binding.actionBtns.btnApplyAfterSales.setVisibility(View.VISIBLE);
                }else {
                    binding.actionBtns.btnApplyAfterSales.setVisibility(View.GONE);
                }
                if(result.operations.canShowInvoice.display){//查看发票
                    binding.actionBtns.btnLookInvoice.setVisibility(View.VISIBLE);
                }else {
                    binding.actionBtns.btnLookInvoice.setVisibility(View.GONE);
                }

            }

        }else {
            if(result.getOrderStatus()==1050||result.getOrderStatus()==1060||result.getOrderStatus()==1999){
                binding.viewDelivery.tvDeliveryTime.setText(result.getExpectArrivalTimeStr());
                if(result.getOrderStatus()==1999){
                    binding.viewDelivery.tvDeliveryTime.setText("商品已送达："+result.getOrderReceiveDateStr());
                    tv_stateOrder.setText("");

                }else {
                    if(result.getOrderStatus()==1050){
                        tv_stateOrder.setText("商品揽收中");

                    }else if(result.getOrderStatus()==1060){
                        tv_stateOrder.setText("商品准备中");
                    }
                    if(extField1.equals("3")){
                        tv_stateOrder.setText("订单正在处理配送中，请耐心等待");
                    }

                }
                if(extField1.equals("3")){//全城配
                    getNewDataList();
                }else {
                    ordergetLogisticInfo();
                    getetLogisticInfoType();
                }
                binding.viewDelivery.rootLayout.setVisibility(View.VISIBLE);

                if(!TextUtils.isEmpty(result.getOrderReceiveDateStr())){
                    binding.viewDelivery.rootLayout.setVisibility(View.VISIBLE);
                }else {
                    if(result.getOrderStatus()==1999){
                        binding.viewDelivery.rootLayout.setVisibility(View.GONE);
                    }else {
                        binding.viewDelivery.rootLayout.setVisibility(View.VISIBLE);
                    }

                }

            }
        }
        Log.d("====LogisticFlag==","=="+result.getHiddenLogisticFlag());
        if(result.getHiddenLogisticFlag()==1){//是否隐藏物流轨迹  1-是 0-否
            binding.viewDelivery.rootLayout.setVisibility(View.GONE);
        }
//        helper.setGone(R.id.ll_duct, !TextUtils.isEmpty(result.getDeductType()));
        if (!TextUtils.isEmpty(result.getDeductType())) {
            helper.setText(R.id.tv_duct_type, result.getDeductType());
            helper.setText(R.id.tv_duct_money, "￥" + result.getDeductAmount());
            helper.getView(R.id.ll_duct).setVisibility(View.VISIBLE);
        } else {
            helper.getView(R.id.ll_duct).setVisibility(View.GONE);
        }



        if ("5".equals(extField4)) {
            helper.setGone(R.id.tv_label_pickup, true);
            if ("24".equals(ordersBean.getOrderDeliveryMethodId())) {
                helper.setText(R.id.tv_label_pickup, "自提团");
            } else {
                helper.setText(R.id.tv_label_pickup, "快递团");
            }
        } else {
            helper.setGone(R.id.tv_label_pickup, false);
        }


        if (result.getOrderSource() == 6) {
            shop_type_points.setVisibility(View.VISIBLE);
            shop_type_points.setBackgroundResource(R.mipmap.integrate_label_icon);
        } else {
            shop_type_points.setVisibility(View.GONE);
        }

        helper.setGone(R.id.iv_next_icon, result.getOrderSource() != 6);



        //自提
        if ("24".equals(ordersBean.getOrderDeliveryMethodId())) {
            helper.setGone(R.id.ll_peisong, false);
            if (ordersBean.getSoVerificationCodeList() == null) {

                if (result.getOrderStatusStr().contains("待付款")) {
                    helper.setGone(R.id.ll_yes_code_tips, false);
                    helper.setGone(R.id.ll_yes_code_tips_tiao, false);
                    helper.setGone(R.id.ly_express, false);
                    helper.setGone(R.id.ll_ziti_time, false);
                    helper.setGone(R.id.ll_no_code_tips, false);
                } else if (result.getOrderStatusStr().contains("已取消")) {
                    helper.setGone(R.id.ll_yes_code_tips, false);
                    helper.setGone(R.id.ll_yes_code_tips_tiao, false);
                    helper.setGone(R.id.ly_express, false);
                    helper.setGone(R.id.ll_ziti_time, false);
                    helper.setGone(R.id.ll_no_code_tips, false);
                } else {
                    helper.setGone(R.id.ll_yes_code_tips, false);
                    helper.setGone(R.id.ll_yes_code_tips_tiao, false);
                    helper.setGone(R.id.ly_express, false);
                    helper.setGone(R.id.ll_ziti_time, false);
                    helper.setGone(R.id.ll_no_code_tips, true);
                }

//                helper.setText(R.id.tv_express_title, result.getFullGoodReceiverAddress())
//                        .setText(R.id.tv_username, result.getGoodReceiverName())
//                        .setText(R.id.tv_phone, result.getGoodReceiverMobile());
                if (ordersBean.getSoCommunityGroupon() != null) {
                    if (ordersBean.getSoCommunityGroupon().getSelfPositionName() != null) {
                        helper.setText(R.id.tv_shop_name, ordersBean.getSoCommunityGroupon().getSelfPositionName());
                    }
                    helper.setText(R.id.tv_shop_address, ordersBean.getSoCommunityGroupon().getDetailAddress());
//                    helper.setGone(R.id.ll_tz, !TextUtils.isEmpty(ordersBean.getSoCommunityGroupon().getCaptainName()));
//                    helper.setGone(R.id.ll_tz, true);
                    helper.setText(R.id.tv_tz_name, ordersBean.getSoCommunityGroupon().getCaptainName());
                    if (ordersBean.getSoCommunityGroupon().getEndDeliverGoodTime() != null && ordersBean.getSoCommunityGroupon().getStartDeliverGoodTime() != null) {
                        helper.setGone(R.id.ll_thsj, true);
                        String endTime = DateUtil.formatTime(ordersBean.getSoCommunityGroupon().getEndDeliverGoodTime(), DateUtil.DateFormatMdHm);
                        String startTime = DateUtil.formatTime(ordersBean.getSoCommunityGroupon().getStartDeliverGoodTime(), DateUtil.DateFormatMdHm);
                        helper.setText(R.id.tv_thsj, startTime + " 至 " + endTime);
                    } else {
                        helper.setGone(R.id.ll_thsj, false);
                    }

                } else {
//                    helper.setGone(R.id.ll_tz, true);
                    helper.setGone(R.id.ll_shop, false);
                    helper.setGone(R.id.ll_thsj, false);
                }
            } else {
                SoVerificationCodeBean soVerificationCodeBean = ordersBean.getSoVerificationCodeList().get(0);
                if (result.getOrderStatusStr().contains("已签收")) {
                    //3129
                    helper.setGone(R.id.ll_yes_code_tips, false);
                    helper.setGone(R.id.ll_yes_code_tips_tiao, false);
                    helper.setGone(R.id.ll_ziti_time, result.getExpectArrivalStartTime() != null);

                } else if (result.getOrderStatusStr().contains("已取消")) {
                    helper.setGone(R.id.ll_yes_code_tips, false);
                    helper.setGone(R.id.ll_yes_code_tips_tiao, false);
                    helper.setGone(R.id.ly_express, false);
                    helper.setGone(R.id.ll_ziti_time, result.getExpectArrivalStartTime() != null);
                    helper.setGone(R.id.ll_no_code_tips, false);
                } else {
//                    helper.setGone(R.id.ll_yes_code_tips, true);
                    //自提团订单
                    //if (detailInfo.getOrderSource() == 17) {
                    helper.setGone(R.id.ll_yes_code_tips_tiao, false);
                    helper.setGone(R.id.ll_yes_code_tips, true);
                    TextView marketsCodeLy = helper.getView(R.id.tv_code_number);
                    marketsCodeLy.setText(soVerificationCodeBean.getVerificationCode());
                    helper.setImageBitmap(R.id.im_oneCD_code, GetBitmapUtil.createQrCode(soVerificationCodeBean.getVerificationCode(), ScreenUtil.dp2px(140), ScreenUtil.dp2px(140)));
                    helper.setText(R.id.im_oneCD_code_bar_message, "提货时向店员出示此码");
                    /*if (detailInfo.getOrderSource() == 17) {

                    }else {
                        helper.getView(R.id.ll_top).setBackgroundResource(R.drawable.bg_ff2942_top_r12);
                        ((ImageView)helper.getView(R.id.ic_icon)).setImageResource(R.mipmap.home_detail_icon);
                        helper.setTextColor(R.id.im_oneCD_code_bar_message, Color.parseColor("#FFFFFF"));
                    }*/
//                    if ("0".equals(extField4)) {
//                        helper.getView(R.id.ll_top).setBackgroundResource(R.drawable.bg_ff2942_top_r12);
//                        ((ImageView) helper.getView(R.id.ic_icon)).setImageResource(R.mipmap.home_detail_icon);
//                        helper.setTextColor(R.id.im_oneCD_code_bar_message, Color.parseColor("#FFFFFF"));
//                    } else if ("5".equals(extField4)) {
//                        helper.getView(R.id.ll_top).setBackgroundResource(R.drawable.bg_ffdd66_top_r12);
//                        ((ImageView) helper.getView(R.id.ic_icon)).setImageResource(R.mipmap.group_detail_icon);
//                        helper.setTextColor(R.id.im_oneCD_code_bar_message, Color.parseColor("#222222"));
//                    } else if (result.getOrderSource() == 6) {
//                        helper.getView(R.id.ll_top).setBackgroundResource(R.drawable.bg_ff9b2e_top_r12);
//                        ((ImageView) helper.getView(R.id.ic_icon)).setImageResource(R.mipmap.points_detail_icon);
//                        helper.setTextColor(R.id.im_oneCD_code_bar_message, Color.parseColor("#FFFFFF"));
//                    }
                    /*} else {
                        helper.setGone(R.id.ll_yes_code_tips_tiao, true);
                        helper.setGone(R.id.ll_yes_code_tips, false);
                        WrapTextView marketsCodeLyTiao = helper.getView(R.id.tv_code_number_tiao);
                        marketsCodeLyTiao.setText(soVerificationCodeBean.getVerificationCode());
                        helper.setImageBitmap(R.id.im_oneCD_code_tiao, GetBitmapUtil.CreateOneDCode(soVerificationCodeBean.getVerificationCode()));
                        helper.setText(R.id.im_oneCD_code_bar_message_tiao, "提货时，请向店员出示此码");
                    }*/
//                    if (result.getProductOperateType().getOperateType() == 1) {//  2936
//                        helper.setGone(R.id.ll_ziti_time, false);
//                    } else {
//                        helper.setGone(R.id.ll_ziti_time, result.getExpectArrivalStartTime() != null);
//                    }

                }

                helper.setGone(R.id.ll_no_code_tips, false);
                helper.setGone(R.id.ly_express, false);
                helper.setGone(R.id.ly_pickup, true);

                if (ordersBean.getSoCommunityGroupon() != null) {
                    if (ordersBean.getSoCommunityGroupon().getSelfPositionName() != null) {
                        helper.setText(R.id.tv_shop_name, ordersBean.getSoCommunityGroupon().getSelfPositionName());
                    }
                    helper.setText(R.id.tv_shop_address, ordersBean.getSoCommunityGroupon().getDetailAddress());
//                    helper.setGone(R.id.ll_tz, !TextUtils.isEmpty(ordersBean.getSoCommunityGroupon().getCaptainName()));

//                    helper.setGone(R.id.ll_tz, true);
                    helper.setText(R.id.tv_tz_name, ordersBean.getSoCommunityGroupon().getCaptainName());

                    if (ordersBean.getSoCommunityGroupon().getEndDeliverGoodTime() != null && ordersBean.getSoCommunityGroupon().getStartDeliverGoodTime() != null) {
                        helper.setGone(R.id.ll_thsj, true);
                        String endTime = DateUtil.formatTime(ordersBean.getSoCommunityGroupon().getEndDeliverGoodTime(), DateUtil.DateFormatMdHm);
                        String startTime = DateUtil.formatTime(ordersBean.getSoCommunityGroupon().getStartDeliverGoodTime(), DateUtil.DateFormatMdHm);
                        helper.setText(R.id.tv_thsj, startTime + " 至 " + endTime);
                    } else {
                        helper.setGone(R.id.ll_thsj, false);
                    }
                } else {
//                    helper.setGone(R.id.ll_tz, true);
                    helper.setGone(R.id.ll_shop, false);
                    helper.setGone(R.id.ll_thsj, false);
                }


                if (ordersBean.getSoCommunityGroupon() != null) {
                    if (ordersBean.getSoCommunityGroupon().getCaptainMobile() != null) {
                        captainMobile = ordersBean.getSoCommunityGroupon().getCaptainMobile();
                    }
                }

            }

            helper.setText(R.id.tv_ziti_time, result.getExpectArrivalStartTime());

        } else {

            helper.setGone(R.id.ly_home_info, operateType == 0);
            helper.setGone(R.id.ly_ordinary_info, operateType != 0);
            if (operateType == 0) {
                TextView express_title = helper.getView(R.id.tv_express_title);
                express_title.setTextSize(12);
                express_title.setTextColor(Color.parseColor("#222222"));
            }
            String mobile = result.getGoodReceiverMobile();
            helper.setGone(R.id.ly_pickup, false);
            helper.setText(R.id.tv_express_title, result.getFullGoodReceiverAddress())
                    .setText(R.id.tv_username, result.getGoodReceiverName())
                    .setText(R.id.tv_username_home, result.getGoodReceiverName());


            if (!TextUtils.isEmpty(mobile) && mobile.length() == 11) {
                helper.setText(R.id.tv_phone, mobile.substring(0, 3) + "****" + mobile.substring(7, 11));
                helper.setText(R.id.tv_phone_home, mobile.substring(0, 3) + "****" + mobile.substring(7, 11));
            }
        }
        if (result.getOrderStatus() == 1010) {
            TimerWidget mPaymentTimeoutLy = helper.getView(R.id.tw_active_timer);
//            String endTime = result.getCountDownEndTimeStr();
            String endTime = result.headerVO.countDownEndTimeStr;
            Log.d("====endTime==","=="+endTime);
            binding.tvTips.setText(result.headerVO.statusDescribe);

            if (!TextUtils.isEmpty(endTime)) {
                long longEndTime = DateUtil.timestampFromTime(endTime, DateUtil.DateFormatYMdHms);
                mPaymentTimeoutLy.start(longEndTime - System.currentTimeMillis());
                mPaymentTimeoutLy.setOnCountdownEndListener(cv -> new Handler().postDelayed(() -> {
                    cancelOrder(detailInfo.getOrderCode(), false);
                }, 2000));
                if(longEndTime - System.currentTimeMillis()<=0){
                    tw_activeNew_timer.setVisibility(View.GONE);
                    binding.tvTips.setText(result.headerVO.statusDescribe);
                }else {
                    tw_activeNew_timer.setVisibility(View.VISIBLE);
                    binding.tvTips.setText("后订单关闭,请及时支付");
                }
                tw_activeNew_timer.start(longEndTime - System.currentTimeMillis());
                tw_activeNew_timer.setOnCountdownEndListener(cv -> new Handler().postDelayed(() -> {
                    cancelOrder(detailInfo.getOrderCode(), false);
                }, 2000));
            } else {
                tw_activeNew_timer.setVisibility(View.GONE);
                tw_activeNew_timer.stop();
                tw_activeNew_timer.allShowZero();
                mPaymentTimeoutLy.stop();
                mPaymentTimeoutLy.allShowZero();
            }

        } else {
            tw_activeNew_timer.setVisibility(View.GONE);
            binding.tvTips.setText(result.headerVO.statusDescribe);
        }

        //信息


        //商品信息列表
        List<OrderListBean.Items> goodsBeanList = ordersBean.getItems();
        if (goodsBeanList == null && goodsBeanList.isEmpty()) {
            return;
        }
        for (OrderListBean.Items ordersItems : goodsBeanList) {
            ordersItems.setOrderSource(result.getOrderSource());
        }
        List<SoVerificationCodeBean> soVerificationCodeList = ordersBean.getSoVerificationCodeList();
        if (soVerificationCodeList != null && !soVerificationCodeList.isEmpty()) {
            for (OrderListBean.Items item : goodsBeanList) {
                int getRefundedNumCount = 0;
                int getRefundingNumCount = 0;
                for (SoVerificationCodeBean soVerification : soVerificationCodeList) {
                    if (soVerification.getBusinessId() == item.getSoItemId()) {
                        item.setCanVerifyNum(soVerification.getCanVerifyNum() - soVerification.getRefundingNum());
                        getRefundingNumCount = getRefundingNumCount + soVerification.getRefundingNum();
                        getRefundedNumCount = getRefundedNumCount + soVerification.getRefundedNum();
                        item.setRefundingNum(getRefundingNumCount);
                        item.setRefundedNum(getRefundedNumCount);
                    }
                }
            }
        }
        tv_AllShopNum.setText("共"+detailInfo.getItemsTotalCount()+"件");
        orderDetailItemAdapter.setNewData(goodsBeanList);
        if(goodsBeanList.size()>3){
            ll_LookMoreShopList.setVisibility(View.VISIBLE);
            int heightInPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 300, getResources().getDisplayMetrics());
            LinearLayout.LayoutParams layoutParams=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,heightInPx);
            ll_RecyViewMore.setLayoutParams(layoutParams);

        }

        //按钮
//        helper
////                .setGone(R.id.btn_cancel_order, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_CANCEL))
//                .setGone(R.id.btn_sun_order, detailInfo.getOrders().get(0).getSoCommunityGroupon() != null && detailInfo.getOrders().get(0).getSoCommunityGroupon().getHermesId() != null)
////                .setGone(R.id.btn_immediately_payment, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_PAY))
////                .setGone(R.id.btn_delete_order, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_DELETE))
//                .setGone(R.id.btn_contract_service, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_CONTRACT_SERVICE))
//                .setGone(R.id.btn_apply_refund, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_APPLY_REFUND))
//                .setGone(R.id.btn_apply_after_sales, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_APPLY_AFTER_SALES))
//                .setGone(R.id.btn_refund_detail, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_AFTER_SALES_DETAIL))
//                .setGone(R.id.btn_immediately_rate, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_COMMENT))
//                .setGone(R.id.btn_add_rate, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_ADDITIONAL_COMMENT))
//                .setGone(R.id.btn_delivery_check, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_DELIVERY_QUERY))
//                //.setGone(R.id.btn_logistics_track, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_LOGISTICS))
//                .setGone(R.id.btn_confirm_order, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_CONFIRM));

        //券商品不显示查询物流，隐藏收货人信息和配送费
        if (ordersBean.getItems() != null && !ordersBean.getItems().isEmpty()) {
            getType = ordersBean.getItems().get(0).getType();
            helper.setGone(R.id.btn_logistics_track, ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_LOGISTICS) && !(ordersBean.getItems().get(0).getType() == 40));
            if (ordersBean.getItems().get(0).getType() == 40) {
                helper.setGone(R.id.ly_express, false);
                helper.setGone(R.id.ll_peisong, false);
            }
        }

        StateButton btn_apply_refund = helper.getView(R.id.btn_apply_refund);
        if (isJdStore) {
            btn_apply_refund.setText("申请售后");
        }

        StateButton btn_logistics_track = helper.getView(R.id.btn_logistics_track);
        helper.setGone(R.id.ly_express_delivery_tab, btn_logistics_track.getVisibility() == View.VISIBLE && codeList.size() > 1);
        LinearLayout ly_express_delivery_tab = helper.getView(R.id.ly_express_delivery_tab);
        if (btn_logistics_track.getVisibility() == View.VISIBLE) {
            helper.setGone(R.id.ly_express_delivery, true);
            getLogisticsTrackInfo(codeList.get(0));
        }
        if (ly_express_delivery_tab.getVisibility() == View.VISIBLE) {
            List<PackageInfoBean> trackList = new ArrayList<>();
            for (String str : codeList) {
                getLogisticsTrackInfo(str, trackList, codeList.size());
            }
        }
        if(result.getOrderStatus()==1060){
            rl_buttomView.setVisibility(View.GONE);
        }else {
            helper.setGone(R.id.all_state_button, ordersBean.getExtField1() != null);
        }
        helper.setGone(R.id.all_state_button, ordersBean.getExtField1() != null);

        helper.setGone(R.id.ll_yyhje, (result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon()) != 0);
        helper.setText(R.id.tv_yyhje, "￥" + zHuan(String.valueOf(result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon())));

        ll_lianxiPhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ShowCallDialog("2", phonePS);
            }
        });
    }
    @BindView(R.id.rl_buttomView)
    RelativeLayout rl_buttomView;
    @BindView(R.id.tv_peisongren_desc)
    TextView tv_peisongren_desc;
    @BindView(R.id.ll_lianxiPhone)
    TextView ll_lianxiPhone;

    @BindView(R.id.tv_create_time)
    TextView tv_create_time;
    @BindView(R.id.ll_user_info_PS)
    RelativeLayout ll_user_info_PS;
    private String phonePS;
    private void getetLogisticInfoType() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode", orderId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .transportGetType(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    Log.d("====极速达=2=", result.toString());

                    if (result != null && result.code.equals("0")) {
                        if(!TextUtils.isEmpty(result.data.courierName)){
                            tv_peisongren_desc.setText("配送员："+result.data.courierName);
                            ll_user_info_PS.setVisibility(View.VISIBLE);

                        }else {
                            ll_user_info_PS.setVisibility(View.GONE);

                        }
                        phonePS=result.data.courierPhone;
                        if(!TextUtils.isEmpty(phonePS)){
                            ll_lianxiPhone.setVisibility(View.VISIBLE);
                        }else {
                            ll_lianxiPhone.setVisibility(View.GONE);
                        }
                        if(ll_lianxiPhone.getVisibility()==View.GONE&&ll_user_info_PS.getVisibility()==View.GONE){
                            ll_peisongXQ.setVisibility(View.GONE);
                        }
                        if(result.data.longitude>0){
                            Marker marker1 = aMap.addMarker(new MarkerOptions()
                                    .anchor(0.5f, 0.5f)
                                    .position(new LatLng(result.data.latitude, result.data.longitude))
                                    .icon(BitmapDescriptorFactory.fromBitmap(BitmapFactory
                                            .decodeResource(getResources(), R.mipmap.qishou_iconse_ss)))
                                    .draggable(true));
//            marker1.setTitle("终点");
                            marker1.showInfoWindow();
                            aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(result.data.latitude,
                                    result.data.longitude), 15));
                        }


                        if(!TextUtils.isEmpty(result.data.latestUpdateTime)){
                            tv_create_time.setVisibility(View.VISIBLE);
                            tv_create_time.setText(result.data.latestUpdateTime);
                        }else {
                            tv_create_time.setVisibility(View.GONE);
                        }
                        if(!TextUtils.isEmpty(result.data.remark)){
                            tv_stateOrder.setText(result.data.remark);
                            tv_stateOrder.setVisibility(View.VISIBLE);
                        }else {
                            tv_stateOrder.setText("");
                            tv_stateOrder.setVisibility(View.GONE);

                        }
                        if(result.data.receiveFinishImgList.size()>0){
                            recy_imageView.setVisibility(View.VISIBLE);
                        }else {
                            recy_imageView.setVisibility(View.GONE);
                        }
                        recy_imageView.setAdapter(new BaseRVAdapter(getActivity(),result.data.receiveFinishImgList) {
                            @Override
                            public int getLayoutId(int viewType) {
                                return R.layout.recy_wuliu_layout_image;
                            }

                            @Override
                            public void onBind(BaseViewHolder holder, int position) {
                                Round8ImageView image_show=holder.getView(R.id.image_show);
                                Glide.with(mContext)
                                        .load(result.data.receiveFinishImgList.get(position))
                                        .apply(GlideUtils.circleCrop(8))
                                        .into(image_show);
                                image_show.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        PhotoViewer.INSTANCE
                                                //设置图片数据
                                                .setData((ArrayList<String>)  result.data.receiveFinishImgList)
                                                //设置当前位置
                                                .setCurrentPage(position)
                                                .setIndicatorType("INDICATOR_TYPE_TEXT")
                                                //设置图片控件容器
                                                //他需要容器的目的是
                                                //显示缩放动画
                                                .setImgContainer(recy_imageView)
                                                //设置图片加载回调
                                                .setShowImageViewInterface((imageView, url) -> {
                                                    Glide.with(getActivity())
                                                            .load(url)
                                                            .into(imageView);
                                                })
                                                //启动界面
                                                .start(PlatformOrderDetailFragment.this);
                                    }
                                });
                            }

                        });

                    }
                }, throwable -> {
                    hideLoading();
//                    showToast(throwable.getMessage());
                });
    }
    private void ordergetLogisticInfo() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode",orderId);
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .ordergetLogisticInfo(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    Log.d("==极速达===","444=="+result.data.deliveryCompanyName);
                    if (result != null && result.code.equals("0")) {
                        if(result.data.detailVOList.size()>0){
//                            if(detailInfo.getOrderStatus()==1999){
//                                ll_peisongXQ.setVisibility(View.GONE);
//
//                            }else {
                                tv_delivery_details.setVisibility(View.VISIBLE);
//                            }
                        }else {
                            tv_delivery_details.setVisibility(View.GONE);
                        }
                    }
                }, throwable -> {

                    hideLoading();
                });

    }

    private void getNewDataList() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode", orderId);
        map.put("type", "2");
        RetrofitClient.getInstance()
                .getNewApiService()
                .deliveryNewSelectList(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    Log.d("====物流信息=2=",""+result);
                    if (result != null && result.code.equals("0")) {
                        tv_peisongren_desc.setText("快递公司："+result.data.orderInfoDelivery.deliverySheetCompanyName);
                        if(result.data.logisticsStatusLogs.size()>0){
//                            if(detailInfo.getOrderStatus()==1999){
//                                tv_delivery_details.setVisibility(View.GONE);
//                            }else {
                                tv_delivery_details.setVisibility(View.VISIBLE);

//                            }
                            if(!TextUtils.isEmpty(result.data.orderInfoDelivery.deliverySheetCompanyName)){
                                ll_user_info_PS.setVisibility(View.VISIBLE);
                            }
                        }else {
                            ll_user_info_PS.setVisibility(View.GONE);
                            tv_delivery_details.setVisibility(View.GONE);
                        }

//                        if(!TextUtils.isEmpty(phonePS)){
//                            ll_lianxiPhone.setVisibility(View.VISIBLE);
//                        }else {
                            ll_lianxiPhone.setVisibility(View.GONE);
//                        }
                        if(!TextUtils.isEmpty(result.data.latestUpdateTime)){
                            tv_create_time.setVisibility(View.VISIBLE);
                            tv_create_time.setText(result.data.latestUpdateTime);
                        }else {
                            tv_create_time.setVisibility(View.GONE);
                        }

                        if(!TextUtils.isEmpty(result.data.remark)){
                            tv_stateOrder.setText(result.data.remark);
                            tv_stateOrder.setVisibility(View.VISIBLE);
                        }else {
                            tv_stateOrder.setVisibility(View.GONE);
                        }
                    } else {
                        ToastUtil.alert(getContext(), result.message);
                    }

                }, throwable -> {
                    hideLoading();
                    Log.d("====物流信息=getMessage=", throwable.getMessage());
                });
    }

    private void getLogisticsTrackInfo(String codePackage) {
        DialogUtil.showLoadingDialog(getContext());

        RetrofitClient.getInstance()
                .getNewApiService()
                .queryLastOrderInfo(orderCode, codePackage)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    bindDeliveryInfo(result);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getLogisticsTrackInfo(String codePackage, List<PackageInfoBean> trackList, int size) {
        DialogUtil.showLoadingDialog(getContext());

        RetrofitClient.getInstance()
                .getNewApiService()
                .queryLastOrderInfo(orderCode, codePackage)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    String orderStatusStr = result.getData().getOrderStatusStr();
                    PackageInfoBean packageInfoBean = new PackageInfoBean();
                    packageInfoBean.setPackageCode(codePackage);
                    packageInfoBean.setStatus(orderStatusStr);
                    trackList.add(packageInfoBean);
                    if (size == trackList.size()) {
                        mPackageStateAdapter.setNewData(trackList);
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 删除订单
     *
     * @param orderNo 订单id
     */
    @SuppressLint("CheckResult")
    private void doDeleteOrder(String orderNo) {
        new PromptNewPopup(getContext())
                .setTitle("提示")
                .setContent("确认删除此订单？")
                .setLeftText("暂不删除")
                .setRightText("确认删除")
                .withRightClick(v -> {
                    showLoading();
                    Map<String, Object> body = new ArrayMap<>();
                    body.put("orderCode", orderNo);
                    RetrofitClient.getInstance()
                            .getNewApiService()
                            .orderDelete(orderNo)
                            .compose(PlatformOrderDetailFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribeOn(Schedulers.io())
                            .subscribe(result -> {
                                hideLoading();

                                if (result.getCode() == 0) {
                                    pop();
                                    EventBus.getDefault().post(new OrderEvent(this, OrderEvent.TYPE_UPDATE_DATA, orderNo));
                                    showToast("删除订单成功");
                                }
                            }, throwable -> {
                                hideLoading();

                                showToast(throwable.getMessage());

                                Timber.e(throwable, throwable.getMessage());
                            });
                })
                .showPopupWindow();
    }

    /**
     * 取消订单
     *
     * @param orderNo     订单id
     * @param isShowToast 是否展示取消订单的toast
     */
    @SuppressLint("CheckResult")
    private void cancelOrder(String orderNo, boolean isShowToast) {
        getCancelReason(orderNo);
    }

    @SuppressLint("CheckResult")
    private void getCancelReason(String orderNo) {
        List<String> list = new ArrayList<>();
        list.add("ORDER_CANCEL_REASON_NEW");
        Map<String, Object> params = new ArrayMap<>();
        params.put("categorys", list);
        params.put("platformId", 3);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getCancelReason(params)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
//                    Log.d("===取消原因==","=="+new Gson().toJson(result.getData()));
                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
//                        Log.d("===取消原因==","=="+new Gson().toJson(result.getData().getCancelReasonList()));
                        showCancelDialog(orderNo, result.getData().getCancelReasonList(),detailInfo.getOrderSource());
                    }else {
                        showToast(result.getMessage());
                    }
                }, throwable -> {
                    hideLoading();
                    showToast("系统异常");
                    Timber.e(throwable, throwable.getMessage());
                });
    }
    private int isxuanzheShopAdd;
    private void getCartAgainPayNew(){
        Map<String, Object> option = new HashMap<>();
        option.put("orderCode", orderId);
        AddCartReq.AddressReq params = AddCartReq.createAddress();
        option.put("processType", "3");
        option.put("addAddress", params);
        option.put("businessType", "1");
        option.put("activityPlatform", "1");
        option.put("positioner", ShareInfo.getInstance().getPositioner());
        option.put("areaCode", params.cityCode);
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getReturnAgainUpdate(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    Log.d("=====result==","=="+result.data.itemList.size());
                    hideLoading();
                    if (result != null && result.code.equals("0")) {
                        if(result.data.itemList!=null&&result.data.itemList.size()>0){
                            itemListDTOS.clear();
                            itemListDTOS.addAll(result.data.itemList);
                            isxuanzheShopAdd=0;
                            for (int i=0;i<itemListDTOS.size();i++){
                                itemListDTOS.get(i).isCheckBox=1;
//                                isxuanzheShopAdd=isxuanzheShopAdd+itemListDTOS.get(i).num;
                                isxuanzheShopAdd=isxuanzheShopAdd+1;

                            }
                            addCart();
                        }
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private boolean isCheckedAdd=true;
    @SuppressLint("CheckResult")
    private void showCancelDialog(String orderNo, List<CancelOrderReason> list,int getOrderSource) {
        orderCode=orderNo;
        CancelOrderReasonDialog.newInstance(requireContext(), list,getOrderSource)
                .setOnCheckListener(new CancelOrderReasonDialog.OnCheckListener() {
                    @Override
                    public void onCheck(CancelOrderReason item) {
                        if(getOrderSource!=19){//省钱卡订单 不加购物车
                            if(isCheckedAdd){
                                getCartAgainPayNew();
                            }
                        }
                        Map<String, Object> options = new HashMap<>();
                        options.put("orderCancelReasonId", item.code);
                        options.put("orderCsCancelReason", item.value);
                        options.put("platformId", 3);
                        options.put("orderCode", orderNo);
                        showLoading();
                        RetrofitClient.getInstance().getNewApiService()
                                .cancelOrder(options)
                                .compose(PlatformOrderDetailFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                                .subscribeOn(Schedulers.io())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe(result -> {
                                    Log.d("====","==取消=="+result.getMessage()+"=="+result.getData());
                                    hideLoading();
                                    if(!isCheckedAdd){
//                                        showToast(result.getMessage());
                                        showToast("订单已取消");

                                    }
                                    getGoodList();
                                }, throwable -> {
                                    hideLoading();
                                    Timber.e(throwable, throwable.getMessage());
                                });
                    }

                    @Override
                    public void onISAddCheck(boolean isAddCheck) {
                        isCheckedAdd=isAddCheck;

                    }
                }).show();
    }

    /**
     * 拨打电话
     *
     * @param tel 电话号码
     */
    private void doContractService(String tel) {
        if (TextUtils.isEmpty(tel)) {
            showToast("未发现商家联系方式");
            return;
        }

        new PromptNewPopup(getContext())
                .setContent("是否拨打 " + tel)
                .setLeftText("取消")
                .setRightText("拨打")
                .withRightClick(new View.OnClickListener() {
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

                                        AppUtil.makeSafePhoneCall(getContext(), tel);
                                    }
                                }, snackbarOnDeniedPermissionListener))
                                .check();
                    }
                })
                .showPopupWindow();
    }


    /**
     * 确认收货
     *
     * @param orderNo 订单id
     */
    @SuppressLint("CheckResult")
    private void doConfirmOrder(String orderNo) {
        new PromptNewPopup(getContext())
                .setImg()
                .setContent("确定是否已收到货？")
                .setLeftText("取消")
                .setRightText("确定")
                .withRightClick(v -> {
                    showLoading();

                    RetrofitClient.getInstance()
                            .getNewApiService()
                            .confirmReceived(orderNo, "3")
                            .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribeOn(Schedulers.io())
                            .subscribe(result -> {
                                hideLoading();
                                showToast("确认收货成功");
                                getGoodList();
                                EventBus.getDefault().post(new OrderEvent(this, OrderEvent.TYPE_UPDATE_DATA, orderNo));
                            }, throwable -> {
                                hideLoading();
                                Timber.e(throwable, throwable.getMessage());
                            });

                }, true)
                .showPopupWindow();
    }




    String consigneeInformation;

    /**
     * 查询物流
     *
     * @param item
     */
    private void showLogisticsTrackPopup(OrderListBean.Data item) {
        //不知道为啥要有一个orders数组，取第一个吧
        OrderListBean.Orders ordersBean = item.getOrders().get(0);
        String orderCode = ordersBean.getOrderCode();
        consigneeInformation = item.getGoodReceiverName() + "," + item.getGoodReceiverMobile() + "," + item.getGoodReceiverAddress();
        LogisticsTracePopup logisticsTracePopup = new LogisticsTracePopup(getContext(), this, orderCode, codeList, consigneeInformation);
        logisticsTracePopup.showPopupWindow();
    }

    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("#.00");
        return df.format(f);

    }

    public String zHuan(String f) {
        DecimalFormat format = new DecimalFormat("0.00");
        String a = format.format(new BigDecimal(f));
        return a;
    }

    public String zHuan2(String f) {
        DecimalFormat format = new DecimalFormat("0.##");
        String a = format.format(new BigDecimal(f));
        return a;
    }

    /**
     * 订单详情 商品列表adapter
     */
    class OrderDetailItemAdapter extends BaseQuickAdapter<OrderListBean.Items, BaseViewHolderExt> {

        List<ExtFieldBean> tipsList = new ArrayList<>();
        private String tips;

        public OrderDetailItemAdapter(@Nullable List<OrderListBean.Items> data) {
            super(R.layout.platform_order_detail_goods_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, OrderListBean.Items item) {

            SpannableString span7 = StringUtil.changTVsize("￥" + item.getProductPriceOriginal(), 0.73f);
            TextView tv_ShouHouShop=helper.getView(R.id.tv_ShouHouShop);

            RatioImageView iv_picture=helper.getView(R.id.iv_picture);
            TextView tv_qiqtianwuliyou=helper.getView(R.id.tv_qiqtianwuliyou);
            ImageView iv_newpeopleicon=helper.getView(R.id.iv_newpeopleicon);

            if(item.getNewPriceFlag()==1){
                iv_newpeopleicon.setVisibility(View.VISIBLE);
            }else {
                iv_newpeopleicon.setVisibility(View.GONE);

            }
            Log.d("====","ReturnPolicy=="+item.getReturnPolicy());
            if(!TextUtils.isEmpty(item.getReturnPolicy())){
                tv_qiqtianwuliyou.setVisibility(View.VISIBLE);
                if(item.getReturnPolicy().equals("0")){
                    tv_qiqtianwuliyou.setText("不支持7天无理由退货");
                }else  if(item.getReturnPolicy().equals("1")){
                    tv_qiqtianwuliyou.setText("支持7天无理由退货");
                }
            }else {
                tv_qiqtianwuliyou.setVisibility(View.GONE);
            }
            TextView tv_quehuoMS=helper.getView(R.id.tv_quehuoMS);
            Log.d("==getLeakGoodsStr=","=="+item.getLeakGoodsStr());
            if(!TextUtils.isEmpty(item.getLeakGoodsStr())){
                tv_quehuoMS.setVisibility(View.VISIBLE);
                String textcon[]=item.getLeakGoodsStr().split("￥");
                SpannableString spannableString = new SpannableString(item.getLeakGoodsStr());
                spannableString.setSpan(new AbsoluteSizeSpan(14,true),  textcon[0].length(),  item.getLeakGoodsStr().length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannableString.setSpan(new StyleSpan(Typeface.BOLD),  textcon[0].length(),  item.getLeakGoodsStr().length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                tv_quehuoMS.setText( spannableString);
            }else {
                tv_quehuoMS.setVisibility(View.GONE);
            }
            if(detailInfo.getOrderSource()==19){
                iv_picture.setImageResource(R.mipmap.shengqianka_image);
                helper.setText(R.id.tv_count,"x"+item.getProductItemNum());
            }else {
                helper.setText(R.id.tv_title, item.getProductCname())
                        .setText(R.id.tv_count, "x" + item.getProductItemNum());

                Glide.with(mContext).load(item.getProductPicPath())
                        .placeholder(R.drawable.wem_image_product_placeholder).error(R.drawable.wem_image_product_placeholder)
                        .apply(GlideUtils.circleCrop(20)).into(iv_picture);
            }

            helper.setText(R.id.tv_price, span7);

            if (item.getProductPriceOriginal() > 0 && item.getProductPriceOriginal() > item.getProductPriceSale()) {
                helper.setTextFormatPriceStrickout(R.id.tv_price2, item.getProductPriceOriginal());
            }

            helper.setText(R.id.tv_sale_price, "￥" + PriceUtils.zHuan2(item.getProductPriceSale()));

            RecyclerView rv_consume_promise_list = helper.getView(R.id.rv_consume_promise_list);
            helper.setVisible(R.id.tv_standards_desc, item.getStandard() != null);


            if (TextUtils.isEmpty(item.getCheckProductAttr())) {
                helper.setText(R.id.tv_standards_desc, item.getStandard());
            } else {
                helper.setVisible(R.id.tv_standards_desc, true);
                helper.setText(R.id.tv_standards_desc, item.getStandard() != null ? item.getStandard() + "," + item.getCheckProductAttr() : item.getCheckProductAttr());
            }


            if (0 == item.getVerifyNum()) {
                helper.setGone(R.id.ly_ziti, false);
            } else {
                helper.setGone(R.id.ly_ziti, true)
                        .setText(R.id.tv_ziti_num, " " + item.getVerifyNum() + "件");
            }
            String tmvalue = "";

//            Log.d("==333=",item.getReturnIngItemNum()+"=="+item.getReturnSuccessItemNum());
            if(item.getReturnOrderNum()>1){
                if(item.getReturnSuccessItemNum()>0){
                    if(item.getReturnSuccessItemNum()==item.getProductItemNum()){
                        tmvalue = "<font color='#5C6163'>" + "已全部售后" + "</font>";
                    }else {
                        tmvalue = "<font color='#5C6163'>" + "已售后" + "</font>"+item.getReturnSuccessItemNum()+"件";
                    }
                }
                if(item.getReturnIngItemNum()>0){
                    if(!TextUtils.isEmpty(tmvalue)){
                        tmvalue=tmvalue+",";
                    }
                    tmvalue = tmvalue+ "<font color='#5C6163'>" + "售后中" + "</font>"+item.getReturnIngItemNum()+"件";
                }
                if(item.getReturnFailItemNum()>0){
                    if(!TextUtils.isEmpty(tmvalue)){
                        tmvalue=tmvalue+",";
                    }
                    tmvalue = tmvalue+ "<font color='#ED220B'>"+"售后失败 " +item.getReturnFailItemNum() +"件"+  "</font>";
                }
                if(!TextUtils.isEmpty(tmvalue)){
                    if(!TextUtils.isEmpty(tmvalue)){
                        tmvalue=tmvalue+",";
                    }
                    tmvalue= tmvalue+"共"+ item.getReturnOrderNum()+"笔售后订单";
                }
            }else {
                if(item.getReturnSuccessItemNum()>0){
                    if(item.getReturnSuccessItemNum()==item.getProductItemNum()){
                        tmvalue = "<font color='#5C6163'>" + "已全部售后" + "</font>";
                    }else {
                        tmvalue = "<font color='#5C6163'>" + "已售后" + "</font>"+item.getReturnSuccessItemNum()+"件";
                    }
                }
                if(item.getReturnIngItemNum()>0){
                    if(!TextUtils.isEmpty(tmvalue)){
                        tmvalue=tmvalue+",";
                    }
                    tmvalue = tmvalue+ "<font color='#5C6163'>" + "售后中" + "</font>"+item.getReturnIngItemNum()+"件";
                }
                if(item.getReturnFailItemNum()>0){
                    if(!TextUtils.isEmpty(tmvalue)){
                        tmvalue=tmvalue+",";
                    }
                    tmvalue = tmvalue+" "+ "<font color='#ED220B'>"+"售后失败" +item.getReturnFailItemNum() +"件"+  "</font>";
                }
            }


            if(TextUtils.isEmpty(tmvalue)){
                tv_ShouHouShop.setVisibility(View.GONE);
            }else {
                tv_ShouHouShop.setVisibility(View.VISIBLE);
            }
            tv_ShouHouShop.setText(Html.fromHtml(tmvalue));
            tv_ShouHouShop.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                   String merchantCode="";
                    for (int i=0;i<item.getReturnIds().size();i++){
                        if(TextUtils.isEmpty(merchantCode)){
                            merchantCode= item.getReturnIds().get(i);
                        }else {
                            merchantCode +=","+item.getReturnIds().get(i);
                        }
                    }
                    Log.d("==merchantCode==",item.getReturnIds().size()+"==="+detailInfo.getOrderCode()+"==="+merchantCode);
                    if(item.getReturnOrderNum()>1){//售后详情
//                        start(ApplySaleListsFragment.newInstance(detailInfo.getOrderCode()));
                        start(NewAfterSalesFragment.newInstance(merchantCode));
                    }else {
                        start(AfterSaleDetailsFragment.newInstance(item.getReturnIds().get(0)));
                    }


                }
            });

//            if (item.getRefundingNum() > 0) {
//                helper.setText(R.id.tv_refunding, "售后中：" + item.getRefundingNum())
//                        .setGone(R.id.tv_refunding, true);
//            } else {
//                helper.setGone(R.id.tv_refunding, false);
//            }
//            if (item.getRefundedNum() > 0) {
//                helper.setText(R.id.tv_refunded, "已售后：" + item.getRefundedNum())
//                        .setGone(R.id.tv_refunded, true);
//            } else {
//                helper.setGone(R.id.tv_refunded, false);
//
//            }

            if (getType == 40) {
                if (!TextUtils.isEmpty(item.getExtField2())) {
                    try {
                        tipsList = new Gson().fromJson(item.getExtField2(), new TypeToken<List<ExtFieldBean>>() {
                        }.getType());
                        rv_consume_promise_list.setVisibility(View.VISIBLE);
                    } catch (Exception e) {
                        tipsList = new ArrayList<>();
                        rv_consume_promise_list.setVisibility(View.GONE);
                    }

                    rv_consume_promise_list.setVisibility(View.VISIBLE);
                    rv_consume_promise_list.setAdapter(new TipsItemAdapter(tipsList));
                } else {
                    rv_consume_promise_list.setVisibility(View.GONE);
                }
            } else {
                rv_consume_promise_list.setVisibility(View.GONE);
            }

            if (item.getOrderSource() == 6) {
                helper.setGone(R.id.tv_count, false);
                helper.setText(R.id.tv_price, String.format("数量：%d", item.getProductItemNum()));
                helper.setText(R.id.tv_sale_price, PriceUtils.zHuan2(detailInfo.getPmUsedPoints()) + "积分" + (detailInfo.getNeedPaymentAmount() != 0 ? "+" + detailInfo.getNeedPaymentAmount() + "元" : ""));
            }

//

        }
    }
    public void getmyorderdetailOrderCode(String orderdetailCode) {
        List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> itemsDTOList=new ArrayList<>();
        List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> salefinshList=new ArrayList<>();
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getmyorderdetailOrderCode(orderdetailCode, "fdpimcsro")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    try {
                        hideLoading();
                        String results = result.string();

                        MyorderdetailOrderBean myorderdetailOrderBean = JSON.parseObject(results, MyorderdetailOrderBean.class);
                        if (myorderdetailOrderBean.getCode().equals("0")) {
                            String storeId=myorderdetailOrderBean.getData().getStoreId();
                            List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO>  ordersDTOItems = myorderdetailOrderBean.getData().getOrders().get(0).getItems();
                            for(int index=0;index<ordersDTOItems.size();index++){
                                if(ordersDTOItems.get(index).getSupportedReturnTypes().isEmpty()){
                                    salefinshList.add(ordersDTOItems.get(index));
                                }else {
                                    List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.SupportedReturnTypesDTO> supportedReturnTypes = ordersDTOItems.get(index).getSupportedReturnTypes();
                                    for(int kkk=0;kkk<supportedReturnTypes.size();kkk++){
                                        if(supportedReturnTypes.get(kkk).getType().equals("2")){
                                            itemsDTOList.add(ordersDTOItems.get(index));
                                            if(BigDecimalUtils.compareBig1(supportedReturnTypes.get(kkk).getReturnedReturnProductItemNum(),"0")){
                                                ordersDTOItems.get(index).setApplynum(supportedReturnTypes.get(kkk).getReturnedReturnProductItemNum());
                                                salefinshList.add(ordersDTOItems.get(index));
                                            }
                                        }
                                    }
                                }
                            }
                            for(int index=0;index<itemsDTOList.size();index++){
                                List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.SupportedReturnTypesDTO> supportedReturnTypes = itemsDTOList.get(index).getSupportedReturnTypes();
                                for(int kkk=0;kkk<supportedReturnTypes.size();kkk++){
                                    BigDecimal bigDecimal = new BigDecimal(supportedReturnTypes.get(kkk).getAvailableReturnProductItemNum()).setScale(0, RoundingMode.DOWN);
                                    itemsDTOList.get(index).setApplynum(bigDecimal.toString());
                                }
                            }
                            if(itemsDTOList.size()==1){
                                if(BigDecimalUtils.compareBig2(itemsDTOList.get(0).getSupportedReturnTypes().get(0).getAvailableReturnProductItemNum(),"1")==0){
                                    Log.d("====申请售后===","===订单列表=="+myorderdetailOrderBean.getData().getOrders().get(0).getExtField1());
                                    if(salefinshList.size()==0){
                                        start(ChooseAfterSalesFragment.newInstance(orderdetailCode, new Gson().toJson(itemsDTOList),storeId,"1",myorderdetailOrderBean.getData().getOrders().get(0).getExtField1()));
                                    }else {
                                       start(ApplySaleListsFragment.newInstance(orderdetailCode));
                                    }
                                }else {
                                    start(ApplySaleListsFragment.newInstance(orderdetailCode));
                                }
                            }else {
                                start(ApplySaleListsFragment.newInstance(orderdetailCode));
                            }

                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Log.v("--->Exception","getMessage="+e.getMessage());
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());

                });
    }

    class TipsItemAdapter extends BaseQuickAdapter<ExtFieldBean, BaseViewHolderExt> {
        public TipsItemAdapter(@Nullable List<ExtFieldBean> data) {
            super(R.layout.service_order_detail_goods_promise_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ExtFieldBean item) {
            helper.setText(R.id.tv_promise_desc, item.title);
            helper.loadImage(R.id.iv_promise_logo, getContext(), item.url);
        }
    }


    /**
     * 获取分享数据--shareCode
     * 分联盛团和非联盛团两种
     */
    private void getShareImg(OrderListBean.Data result) {
//        Log.e("ssss", "shareBitmap:" + shareBitmap);
        final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        Map<String, Object> options = new HashMap<>();
        options.put("type", "52");
        options.put("platformId", "3");
        options.put("companyId", "3000");
        options.put("guid", userId);
        options.put("bizValue", result.getOrders().get(0).getSoCommunityGroupon().getHermesId());
        if (!TextUtils.isEmpty(result.getOrders().get(0).getSoCommunityGroupon().getCaptainId())) {
            options.put("paramId", result.getOrders().get(0).getSoCommunityGroupon().getCaptainId());
        }
        RetrofitClient.getInstance().getNewApiService()
                .getShareDataNew(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<ShareInfoBean>(_mActivity) {
                    @Override
                    public void onSuccess(ShareInfoBean shareInfoBean) {
                        mShareCode = shareInfoBean != null ? shareInfoBean.shareCode : "";
                        shareData.title = "我刚在联盛团下单啦\n超实惠！快到团里来";
                        shareData.content = shareInfoBean.content;
                        shareData.sharePicUrl = shareInfoBean.sharePicUrl;
                        shareData.linkUrl = shareInfoBean.linkUrl;


                        getShareImgReal(shareInfoBean, result);
                        getShareImgCardReal(shareInfoBean, result);

                    }
                });

        if (shareBitmap != null) {
        }

    }


    //联盛团分享图片
    private void getShareImgReal(ShareInfoBean shareInfoBean, OrderListBean.Data result) {
        if (TextUtils.isEmpty(activityText)) return;
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (userinfo == null) {
            return;
        }
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        Map<String, Object> options = new HashMap<>();
        String scene = "";
        if (!TextUtils.isEmpty(shareInfoBean.shareCode)) {
            scene = shareInfoBean.shareCode + "," + result.getOrders().get(0).getSoCommunityGroupon().getId();
        } else {
            scene = result.getOrders().get(0).getSoCommunityGroupon().getId();
        }
        options.put("scene", shareInfoBean.shareCode);//mpid=123456&code=xxxxxx
        options.put("name", userinfo.getNickname());
        options.put("path", Constant.web.URL_GROUP_INDEX_PAGE);
        options.put("userHead", userinfo.getHeadPicUrl());
        options.put("activityTimeStart", startTime);
        options.put("activityTimeEnd", endTime);
        options.put("savePrice", zHuan2(String.valueOf(result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon())));
        options.put("itemNum", result.getOrders().get(0).getTotalProductNum());
        ArrayList<ShareRequestItem> items = new ArrayList<>();
        for (int i = 0; i < orderDetailItemAdapter.getData().size(); i++) {
            ShareRequestItem shareRequestItem = new ShareRequestItem();
            shareRequestItem.setTitle(orderDetailItemAdapter.getData().get(i).getProductCname());
            shareRequestItem.setImageUrl(orderDetailItemAdapter.getData().get(i).getProductPicPath());
            shareRequestItem.setPrice(PriceUtils.zHuan2(orderDetailItemAdapter.getData().get(i).getProductPriceSale()));
            shareRequestItem.setOldPrice(PriceUtils.zHuan2(orderDetailItemAdapter.getData().get(i).getProductPriceOriginal()));
            shareRequestItem.setTop(0);
            items.add(shareRequestItem);
        }
        options.put("items", items);
        RetrofitClient.getInstance().getNewApiService()
                .getOrderPosterShare(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    getPicUrl(share.getData());
                    showShare();
                }, throwable -> {
                    hideLoading();
                    Log.e("szfdzf", "share ：" + throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    /**
     * 将后台返回的base64格式的数据转为bitmap格式
     */
    public void getCardPicUrl(String url) {
        shareCardUrl = url;
    }


    //联盛团分享卡片
    private void getShareImgCardReal(ShareInfoBean shareInfoBean, OrderListBean.Data result) {

        if (TextUtils.isEmpty(activityText)) return;
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (userinfo == null) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        String scene = "";
//        if (!TextUtils.isEmpty(shareInfoBean.shareCode)) {
//            scene = shareInfoBean.shareCode + "," + goodsId;
//        } else {
//            scene = goodsId;
//        }
        options.put("scene", shareInfoBean.shareCode);//mpid=123456&code=xxxxxx
        options.put("name", userinfo.getNickname());
        options.put("userHead", userinfo.getHeadPicUrl());
        options.put("activityTimeStart", startTime);
        options.put("activityTimeEnd", endTime);
        options.put("path", Constant.web.URL_GROUP_INDEX_PAGE);
        options.put("savePrice", zHuan2(String.valueOf(result.getOrderPromotionDiscount() + result.getOrderPaidByCoupon())));
        options.put("itemNum", result.getOrders().get(0).getTotalProductNum());

        ArrayList<ShareRequestItem> items = new ArrayList<>();
        for (int i = 0; i < orderDetailItemAdapter.getData().size(); i++) {
            ShareRequestItem shareRequestItem = new ShareRequestItem();
            shareRequestItem.setTitle(orderDetailItemAdapter.getData().get(i).getProductCname());
            shareRequestItem.setImageUrl(orderDetailItemAdapter.getData().get(i).getProductPicPath());
            shareRequestItem.setPrice(PriceUtils.zHuan2(orderDetailItemAdapter.getData().get(i).getProductPriceSale()));
            shareRequestItem.setOldPrice(PriceUtils.zHuan2(orderDetailItemAdapter.getData().get(i).getProductPriceOriginal()));
            shareRequestItem.setTop(0);
            items.add(shareRequestItem);
        }
        options.put("items", items);

        RetrofitClient.getInstance().getNewApiService()
                .getOrderCardShare(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    getCardPicUrl(share.getData());
                    showShare();
                }, throwable -> {
                    hideLoading();
                    Log.e("szfdzf", "share ：" + throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    /**
     * 分享弹窗
     */
    private void showShare() {
        hideLoading();
        if (shareBitmap == null) return;
        if (shareData != null) {
            if (shareNavPopup == null) {
                shareNavPopup = new ShareNavPopup(getContext());
            }
            shareNavPopup.setShareType(ShareNavPopup.TYPE_ORDER);
            shareNavPopup.setGoodId(goodsId);
            shareNavPopup.setPlaybillBitmap(shareBitmap);
            shareNavPopup.setSharedTitle(shareData.title);
            shareNavPopup.setSharedContent(shareData.content);
            shareNavPopup.setSharedImageURL(shareCardUrl);
//            shareNavPopup.setSharedCardImage(shareCardBitmap);
            shareNavPopup.setSharedURL(String.format(Constant.web.URL_GROUP_ACTIVE, detailInfo.getOrders().get(0).getSoCommunityGroupon().getHermesId(), mShareCode));
            shareNavPopup.setShareCode(mShareCode);
            shareNavPopup.showPopupWindow();
        }
    }


    /**
     * 将后台返回的base64格式的数据转为bitmap格式
     *
     * @param base64
     */
    public void getPicUrl(String base64) {
        String s = base64.replace("data:image/png;base64,", "");
        byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
        Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        shareBitmap = decodedByte;
        if (shareNavPopup != null) {
            shareNavPopup.setPlaybillBitmap(shareBitmap);
        }
    }

    public Bitmap Rfile2Bitmap() {
        //修改R.drawable.pic为你自己的文件即可
        if (operateType == 0) {
            return BitmapFactory.decodeResource(getResources(), R.mipmap.loading_logo);//此处实现文件类型的转换
        } else {
            return BitmapFactory.decodeResource(getResources(), R.mipmap.loading_more_icon);//此处实现文件类型的转换
        }
    }


    //分享图片/分享店铺（需要自己设置对应的图片内容）
    public void showPlaybillPopup(Bitmap bitmap) {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_share_order_customer_service)
                .config(new QuickPopupConfig()
                        .withClick(R.id.ly_wechat_friend, v -> {

                            if (bitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneSession, bitmap);
                            }
                        }, true)
                        .withClick(R.id.ly_wechat_moments, v -> {
                            if (bitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, bitmap);
                            }

                        }, true)
                        .withClick(R.id.ll_customer_service_bg, null, true)
                        .withDismissAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(false))
                        .withShowAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(true))
                        .dismissOnOutSideTouch(true)
                )
                .show();


        //设置海报图片内容
        ImageView billPic = quickPopup.findViewById(R.id.iv_playbill_image);
        if (bitmap != null) {
            billPic.setImageBitmap(bitmap);
        }
        //赋值海报bitmap
        //playbillBitmap = “xxx”;

        // 保存图片
        quickPopup.findViewById(R.id.ly_save_playbill).setOnClickListener(v -> {

            final View playbillLy = quickPopup.findViewById(R.id.iv_playbill_image);

            playbillLy.setDrawingCacheEnabled(true);
            playbillLy.buildDrawingCache();

            Bitmap getBitmap = Bitmap.createBitmap(playbillLy.getDrawingCache());
            playbillLy.setDrawingCacheEnabled(false);

            GetBitmapUtil.saveImageToGallery(getBitmap);

            ToastUtil.alert(getContext(), "保存到相册成功");

            quickPopup.dismiss();
        });
    }

    LogisticsStateAdapter mLogisticsStateAdapter;
    PackageStateAdapter mPackageStateAdapter;

    private void bindDeliveryInfo(ExpressDeliveryInfoBean logisticsTrackVO) {

        String orderStatusStr = logisticsTrackVO.getData().getOrderStatusStr();
        String createTime = logisticsTrackVO.getData().getCreateTime();
        String goodReceiverAddress = logisticsTrackVO.getData().getGoodReceiverAddress();
        String goodReceiverMobile = logisticsTrackVO.getData().getGoodReceiverMobile();
        String goodReceiverUserName = logisticsTrackVO.getData().getGoodReceiverUserName();

        List<ExpressDeliveryInfoBean.ExpressDeliveryList> trackList = new ArrayList<>();
        ExpressDeliveryInfoBean.ExpressDeliveryList orderMessageList1 = new ExpressDeliveryInfoBean.ExpressDeliveryList();
        String statusTime = orderStatusStr + (StringUtil.isEmpty(createTime) ? " " : createTime);
        orderMessageList1.setCreateTime(statusTime);
        orderMessageList1.setMessage(logisticsTrackVO.getData().getMessage());
        trackList.add(orderMessageList1);
        ExpressDeliveryInfoBean.ExpressDeliveryList orderMessageList2 = new ExpressDeliveryInfoBean.ExpressDeliveryList();
        orderMessageList2.setCreateTime("送至" + "  " + goodReceiverAddress);
        orderMessageList2.setMessage(goodReceiverUserName + "   " + goodReceiverMobile);
        trackList.add(orderMessageList2);
        if (trackList != null && trackList.size() > 0) {
            mLogisticsStateAdapter.setNewData(trackList);
        }
    }

    class LogisticsStateAdapter extends BaseQuickAdapter<ExpressDeliveryInfoBean.ExpressDeliveryList, BaseViewHolderExt> {

        public LogisticsStateAdapter(@Nullable List<ExpressDeliveryInfoBean.ExpressDeliveryList> data) {
            super(R.layout.popup_logistics_track_list_item_detail, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ExpressDeliveryInfoBean.ExpressDeliveryList item) {
            final int layoutPosition = helper.getLayoutPosition();
            final boolean isFirsItem = layoutPosition == 0;
            final boolean isLastItem = layoutPosition == getItemCount() - 1;
            final int textColorResId = isFirsItem ? R.color.color_ff101b : R.color.black;
            final int textColor = getContext().getResources().getColor(textColorResId);
            final int stateResId = isFirsItem ? R.drawable.bg_ff2942_r8 : R.drawable.bg_ff2942_r8_round;

            helper.setImageResource(R.id.iv_state, stateResId)
                    .setText(R.id.tv_delivery_status, item.getCreateTime())
                    .setTextColor(R.id.tv_delivery_status, textColor)
                    .setText(R.id.tv_state_desc, StringUtil.isEmpty(item.getMessage()) ? " " : item.getMessage())
                    .setVisible(R.id.ly_top_line, !isFirsItem)
                    .setVisible(R.id.ly_bottom_line, !isLastItem);
        }
    }

    class PackageStateAdapter extends BaseQuickAdapter<PackageInfoBean, BaseViewHolderExt> {
        private int mKeyWorkPos = 0;

        public PackageStateAdapter(@Nullable List<PackageInfoBean> data) {
            super(R.layout.detail_order_express_delivery_tab_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PackageInfoBean item) {
            final boolean isSelect = (mKeyWorkPos == helper.getAdapterPosition());
            int src = R.mipmap.express_delivery_icon_1;
            final int textColorResId = isSelect ? R.color.white : R.color.black;
            final int textColor = getContext().getResources().getColor(textColorResId);
            String status = item.getStatus();
            if ("待收货".equals(status) || "已发货".equals(status)) {
                src = isSelect ? R.mipmap.express_delivery_icon_1 : R.mipmap.express_delivery_icon_2;
            } else if ("运输中".equals(status)) {
                src = isSelect ? R.mipmap.express_delivery_icon_3 : R.mipmap.express_delivery_icon_4;
            } else if ("已签收".equals(status)) {
                src = isSelect ? R.mipmap.express_delivery_icon_5 : R.mipmap.express_delivery_icon_6;
            }

            if (mKeyWorkPos == helper.getAdapterPosition()) {

            }

            helper.setImageResource(R.id.iv_express_delivery, src)
                    .setText(R.id.tv_package_state, item.getStatus())
                    .setText(R.id.tv_package, "包裹" + getNum(helper.getLayoutPosition()))
                    .setTextColor(R.id.tv_package_state, textColor)
                    .setTextColor(R.id.tv_package, textColor)
                    .addOnClickListener(R.id.ly_express_delivery_tab_item)
                    .setBackgroundRes(R.id.ly_express_delivery_tab_item, isSelect ? R.drawable.bg_ff2942_r12 : R.drawable.wem_bg_ffffff_r12);
        }

        public void setSelectPos(int pos) {
            this.mKeyWorkPos = pos;
            notifyDataSetChanged();
        }
    }

    public String getNum(int num) {
        if (num == 0) {
            return "一";
        } else if (num == 1) {
            return "二";
        } else if (num == 2) {
            return "三";
        } else if (num == 3) {
            return "四";
        }
        return "五";
    }

    public void showPrivacyPolicy() {
        PrivacyPolicyDialog dialog = new PrivacyPolicyDialog(_mActivity, R.layout.ziti_privacy_dialog);
        dialog.setTitle("为了更好的使用服务，下单前请阅读并同意以下协议");
        dialog.setMessage("《沃尔玛自提团用户服务协议》");
        dialog.setPositive("同意并继续");
        dialog.setNegtive("不同意");
        dialog.setOnClickBottomListener(new PrivacyPolicyDialog.OnClickBottomListener() {
            @Override
            public void onPositiveClick() {
                dialog.dismiss();
// 0：到家商家1：实物类商家2：跨境购商家3：服务类商家4：全平台
//                int operateType = detailInfo.getProductOperateType().getOperateType();
                //判断是否是全球购，全球购传false支付方式只有微信和支付宝
                showPaymentPopup(detailInfo.getOrderCode(), detailInfo.getNeedPaymentAmount(), operateType == 2);
//                showPaymentPopup(detailInfo.getOrderCode(), detailInfo.getNeedPaymentAmount());
            }

            @Override
            public void onNegtiveClick() {
                dialog.dismiss();
            }

            @Override
            public void onCounterClick() {

            }
        });
        dialog.show();
    }

}
