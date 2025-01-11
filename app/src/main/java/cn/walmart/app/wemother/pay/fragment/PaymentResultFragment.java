package cn.walmart.app.wemother.pay.fragment;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONException;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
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
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemmodel.PaymentChannelVO;
import cn.walmart.app.wemmodel.ShareData;
import cn.walmart.app.wemmodel.ShareInfoBean;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.MainTabSelectEvent;
import cn.walmart.app.wemmodel.event.PayEvent;
import cn.walmart.app.wemmodel.event.TabBarEvent;
import cn.walmart.app.wemorder.allorder.bean.OrderListBean;
import cn.walmart.app.wemorder.allorder.fragment.OrderFragment;
import cn.walmart.app.wemorder.allorder.fragment.PlatformOrderDetailFragment;
import cn.walmart.app.wemorder.order.o2ohome.dialog.PaymentMethodPopup;
import cn.walmart.app.wemorder.order.paybill.fragment.PayBillOrderDetailFragment;
import cn.walmart.app.wemorder.order.service.fragment.ServiceOrderDetailFragment;
import cn.walmart.app.wemother.checkout.bean.CheckoutBean;
import cn.walmart.app.wemother.checkout.bean.WalmartCheckoutBean;
import cn.walmart.app.wemother.floor.bean.LotteryListBean;
import cn.walmart.app.wemother.group.bean.ShareRequestItem;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.bean.UserInfoBean;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.DateUtil;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.ShareWXHelper;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.wemwidget.StateButton;
import cn.walmart.app.wemwidget.popup.PromptReceiveRedEnvelopePopup;
import cn.walmart.app.wemwidget.popup.ShareNavPopup;
import cn.walmart.app.wemwidget.popup.TurntablePopup;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 支付成功页面
 */
public class PaymentResultFragment extends BaseFragment {

    public static final String EXTRA_ORDER_CODE = "orderCode";
    public static final String EXTRA_ORDER_MERCHANTLIST_INFO = "merchantList";
    public static final String EXTRA_ORDER_ORDERAMOUNT_INFO = "orderAmount";

    public static final String EXTRA_PAY_SUCCESS = "paySuccess";
    public static final String EXTRA_DELIVERY_DESC = "deliveryDesc";
    public static final String EXTRA_CHECKOUT_BEAN = "checkout_bean";
    public static final String EXTRA_PAYMENT_CHECKED = "paymentChecked";
    public static final String EXTRA_FAIL_MESSAGE = "failMessage";

    public static final String EXTRA_TAB_INDEX = "tab_index";

    String orderCode;
    String orderAmount;
    //单店铺的店铺信息，支付成功页面用
    private CheckoutBean.MerchantList mMerchantList;

    Bitmap mSharedBitmap = null;

    boolean paySuccess;

    String deliveryDesc;

    String paymentChecked;
    String failMessage;

    public static PaymentResultFragment newInstance(String orderCode) {
        final PaymentResultFragment fragment = new PaymentResultFragment();

        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        fragment.setArguments(bundle);

        return fragment;
    }

    public static PaymentResultFragment newInstance(String orderCode, CheckoutBean.MerchantList merchantList, String orderAmount) {
        final PaymentResultFragment fragment = new PaymentResultFragment();

        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putParcelable(EXTRA_ORDER_MERCHANTLIST_INFO, merchantList);
        bundle.putString(EXTRA_ORDER_ORDERAMOUNT_INFO, orderAmount);
        fragment.setArguments(bundle);

        return fragment;
    }

    public static PaymentResultFragment newInstance(String orderCode, CheckoutBean.MerchantList merchantList, String orderAmount, boolean success, String deliveryDesc) {
        final PaymentResultFragment fragment = new PaymentResultFragment();

        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putParcelable(EXTRA_ORDER_MERCHANTLIST_INFO, merchantList);
        bundle.putString(EXTRA_ORDER_ORDERAMOUNT_INFO, orderAmount);
        bundle.putBoolean(EXTRA_PAY_SUCCESS, success);
        bundle.putString(EXTRA_DELIVERY_DESC, deliveryDesc);
        fragment.setArguments(bundle);

        return fragment;
    }
    public static PaymentResultFragment newInstance(String orderCode, CheckoutBean.MerchantList merchantList, String orderAmount,
                                                    boolean success, String deliveryDesc,int tabIndex,
                                                    String referPath,String referPageName) {
        final PaymentResultFragment fragment = new PaymentResultFragment();

        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putParcelable(EXTRA_ORDER_MERCHANTLIST_INFO, merchantList);
        bundle.putString(EXTRA_ORDER_ORDERAMOUNT_INFO, orderAmount);
        bundle.putBoolean(EXTRA_PAY_SUCCESS, success);
        bundle.putInt(EXTRA_TAB_INDEX, tabIndex);
        bundle.putString("referPath", referPath);
        bundle.putString("referPageName", referPageName);

        fragment.setArguments(bundle);

        return fragment;
    }

    public static PaymentResultFragment newInstance(String orderCode, CheckoutBean.MerchantList merchantList, String orderAmount,
                                                    boolean success, String deliveryDesc, String referPath,String referPageName) {
        final PaymentResultFragment fragment = new PaymentResultFragment();

        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putParcelable(EXTRA_ORDER_MERCHANTLIST_INFO, merchantList);
        bundle.putString(EXTRA_ORDER_ORDERAMOUNT_INFO, orderAmount);
        bundle.putBoolean(EXTRA_PAY_SUCCESS, success);
        bundle.putString(EXTRA_DELIVERY_DESC, deliveryDesc);
        bundle.putString("referPath", referPath);
        bundle.putString("referPageName", referPageName);
        fragment.setArguments(bundle);

        return fragment;
    }

    public static PaymentResultFragment newInstance(String orderCode, CheckoutBean.MerchantList merchantList, String orderAmount,
                                                    boolean success, String deliveryDesc, WalmartCheckoutBean checkoutBean,
                                                    String paymentChecked, String failMessage,int tabIndex,
                                                    String referPath,String referPageName) {
        final PaymentResultFragment fragment = new PaymentResultFragment();

        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putParcelable(EXTRA_ORDER_MERCHANTLIST_INFO, merchantList);
        bundle.putString(EXTRA_ORDER_ORDERAMOUNT_INFO, orderAmount);
        bundle.putBoolean(EXTRA_PAY_SUCCESS, success);
        bundle.putString(EXTRA_DELIVERY_DESC, deliveryDesc);
        bundle.putParcelable(EXTRA_CHECKOUT_BEAN, checkoutBean);
        bundle.putString(EXTRA_PAYMENT_CHECKED, paymentChecked);
        bundle.putString(EXTRA_FAIL_MESSAGE, failMessage);
        bundle.putInt(EXTRA_TAB_INDEX, tabIndex);
        bundle.putString("referPath", referPath);
        bundle.putString("referPageName", referPageName);
        fragment.setArguments(bundle);

        return fragment;
    }

    @BindView(R.id.tv_pay_money)
    TextView mPayAmountMoneyTV;

    @BindView(R.id.tv_pay_money2)
    TextView mPayAmountMoneyTV2;

    @BindView(R.id.iv_payment_state)
    ImageView mPaymentState;

    @BindView(R.id.tv_payment_desc)
    TextView mPaymentDescTV;

//    @BindView(R.id.btn_go_share_layout)
//    LinearLayout mOrderShareLayout;

    @BindView(R.id.btn_look_at_order)
    StateButton mLookAtOrderBtn;

    @BindView(R.id.btn_go_to_share)
    StateButton mGoToShare;

    @BindView(R.id.ll_pay_success)
    LinearLayout ll_pay_success;

    @BindView(R.id.btn_restart_pay)
    StateButton btn_restart_pay;

    @BindView(R.id.ll_pay_info)
    LinearLayout ll_pay_info;

    @BindView(R.id.tv_pay_fail)
    TextView tv_pay_fail;

    @BindView(R.id.tv_delivery_desc)
    TextView tv_delivery_desc;
    @BindView(R.id.iv_pay_result)
    ImageView iv_pay_result;

    //详情
    OrderListBean.Data detailInfo;
    private String mShareCode;

    private Bitmap shareBitmap;
    long startTime;
    long endTime;

    String activityText;
    private String orderId;//订单id
    private String goodsId;
    String parentOrderCode;//订单父code，区别于子code，用于多店铺订单
    private final ShareData shareData = new ShareData();
    private ShareNavPopup shareNavPopup;//分享弹窗
    List<OrderListBean.Items> goodsBeanList;
    private String shareCardUrl;//分享的卡片
    private WalmartCheckoutBean checkoutInfo;

    @OnClick({R.id.iv_goback, R.id.btn_go_home, R.id.btn_look_at_order, R.id.btn_go_to_share, R.id.btn_restart_pay})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                if(PayEvent.PAY_CANCEL_MESSAGE.equals(failMessage)){
                    //EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_CART));
                    var tabIndex=getArguments().getInt(EXTRA_TAB_INDEX);
                    startWithPopTo(OrderFragment.newInstance(OrderFragment.TYPE_ALL, false,false,tabIndex), MainFragment.class, false);
                }else{
                    pop();
                }
                break;

            case R.id.btn_go_home:

                popTo(MainFragment.class, false);

                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_HOME));
                break;
            case R.id.btn_look_at_order:
                if (mMerchantList != null) {
                    gotoOrderDetail(mMerchantList);
                } else {
                    //startWithPop(new OrderFragment());
                    var tabIndex=getArguments().getInt(EXTRA_TAB_INDEX);
                    startWithPopTo(OrderFragment.newInstance(OrderFragment.TYPE_ALL, false,false,tabIndex), MainFragment.class, false);
                }
                break;


            case R.id.btn_go_to_share:
                shareOrder();
                break;
            case R.id.btn_restart_pay:
                if(PayEvent.PAY_CANCEL_MESSAGE.equals(failMessage)){
                    //EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_CART));
                    var tabIndex=getArguments().getInt(EXTRA_TAB_INDEX);
                    startWithPopTo(OrderFragment.newInstance(OrderFragment.TYPE_ALL, false,false,tabIndex), MainFragment.class, false);
                }else{
                    showPaymentPopup();
                }
                break;
        }
    }

    PaymentMethodPopup mPaymentPopup;
    private void showPaymentPopup() {
        if(mPaymentPopup == null){
            mPaymentPopup = new PaymentMethodPopup(getContext(), checkoutInfo, this, orderCode, orderAmount, paymentChecked, failMessage);
            mPaymentPopup.setOnPaymentListener(() -> {
                startWithPop(PaymentResultFragment.newInstance(orderCode, mMerchantList, orderAmount, true, deliveryDesc));
            });
        }
        mPaymentPopup.showPopupWindow();
    }

    private void shareOrder() {
        if (shareData != null) {
            goodsId = detailInfo.getOrders().get(0).getSoCommunityGroupon().getId();
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_payment_result;
    }

    @Override
    public boolean onBackPressedSupport() {
        return true;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.transparent)
                .init();
    }

    private String handlerDeliveryDsc(String deliveryDesc){
        if(!TextUtils.isEmpty(deliveryDesc)){
            String day=deliveryDesc.replace("预计最快","").replace("送达","");
            String desc="预计送达时间: "+day;
            if(!deliveryDesc.contains("-")){ //全程配
                if("今天".equals(day)){
                      return desc+"("+DateUtil.getWeek(new Date())+")08:00-21:00";
                }else if("明天".equals(day)){
                      return desc+"("+DateUtil.getWeek(new Date(System.currentTimeMillis()+24*60*60*1000))+")08:00-21:00";
                }else if("后天".equals(day)){
                      return desc+"("+DateUtil.getWeek(new Date(System.currentTimeMillis()+2*24*60*60*1000))+")08:00-21:00";
                }else{
                      return desc+" 08:00-21:00";
                }
            }else{
                return desc;
            }
        }
        return "";
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            orderCode = getArguments().getString(EXTRA_ORDER_CODE);
            //订单金额
            orderAmount = getArguments().getString(EXTRA_ORDER_ORDERAMOUNT_INFO);
            //可能为null
            mMerchantList = getArguments().getParcelable(EXTRA_ORDER_MERCHANTLIST_INFO);
            paySuccess = getArguments().getBoolean(EXTRA_PAY_SUCCESS);
            Log.v("dsassss","www=="+orderAmount);
            //String amount = "<font color=\"#757575\">订单金额： </font><font color=\"#FF2832\">" + orderAmount + "</font>";
            try{
                mPayAmountMoneyTV.setText(getPrice("¥" + PriceUtils.zHuan22(Double.valueOf(orderAmount))));
            }catch (Exception e){
                Log.v("dsassss","error=="+orderAmount);
                mPayAmountMoneyTV.setText("¥0.00");
            }
            mPayAmountMoneyTV.setVisibility(View.VISIBLE);
            deliveryDesc = getArguments().getString(EXTRA_DELIVERY_DESC);
            deliveryDesc=handlerDeliveryDsc(deliveryDesc);
            checkoutInfo = getArguments().getParcelable(EXTRA_CHECKOUT_BEAN);
            paymentChecked = getArguments().getString(EXTRA_PAYMENT_CHECKED);
            failMessage = getArguments().getString(EXTRA_FAIL_MESSAGE);
        }
        error=failMessage;
        payment_method=paymentChecked;

        if (!paySuccess) {
            status="fail";
            if(PayEvent.PAY_CANCEL_MESSAGE.equals(failMessage)){
                error="支付取消";
                ll_pay_success.setVisibility(View.GONE);
                btn_restart_pay.setVisibility(View.VISIBLE);
                btn_restart_pay.setText("查看订单");
                ll_pay_info.setVisibility(View.GONE);
                tv_pay_fail.setVisibility(View.VISIBLE);
                tv_pay_fail.setGravity(Gravity.CENTER);
                tv_pay_fail.setText("支付结果处理中,  如您已完成支付，\n请耐心等待支付结果的获取");
                mPaymentDescTV.setText("支付中");
                mPayAmountMoneyTV2.setVisibility(View.VISIBLE);
                mPayAmountMoneyTV2.setText(getPrice("¥" + PriceUtils.zHuan22(Double.valueOf(orderAmount)),24));
                mPaymentState.setImageResource(R.mipmap.icon_pay_doing);
                iv_pay_result.setVisibility(View.GONE);
            }else{
                error="支付失败";
                ll_pay_success.setVisibility(View.GONE);
                btn_restart_pay.setVisibility(View.VISIBLE);
                ll_pay_info.setVisibility(View.GONE);
                tv_pay_fail.setVisibility(View.VISIBLE);
                mPaymentDescTV.setText("支付失败");
                mPaymentState.setImageResource(R.mipmap.icon_pay_fail_new);
                iv_pay_result.setVisibility(View.GONE);
            }

        }
        if(PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(paymentChecked)){
            if(!StringUtil.isEmpty(failMessage) && failMessage.contains("密码错误")){
                error="礼品卡密码错误";
                tv_pay_fail.setText("礼品卡密码错误，请重试或选择其它支付方式");
            }
        }
        if(paySuccess && !StringUtil.isEmpty(deliveryDesc)){
            status="success";
            tv_delivery_desc.setVisibility(View.VISIBLE);
            tv_delivery_desc.setText(deliveryDesc);
        }
        //getGoodList();
        //getShowPopup();
        //lotteryThemeWrite();
        if(mMerchantList != null){
            int operateType = mMerchantList.getOperateType();
            if(operateType == 0){
                addOrderArrivalWithTx();
            }
        }
        getDetailInfo();
        upStarEventPoint();
        getRootView().setVisibility(View.VISIBLE);
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
    }
    private String status;
    private String payment_method;
    private String error;
    /**
     * 进入页面上报
     */
    private void upStarEventPoint(){
        if(getPreFragment()!=null){
            referPageUrl=getPreFragment().getClass().getName();
        }
        ParamExt paramExt=new ParamExt();
        paramExt.setStatus(status);
        paramExt.setPayment_method(payment_method);
        paramExt.setError(error);
        Path path=new Path();
        path.pageUrl=getClass().getName(); // 页面路径
        path.path= BuriedPointConstantPath.paidStatus; // 页面主路径
        path.pageName="支付结果页"; // 页面名称
        path.pageId=""; // 页面ID
        path.referPageUrl=""+referPageUrl; // 前向页面路径
        path.referPath=""+referPath; // 前向页面主路径
        path.referPageName=""+referPageName; // 前向页面名称
        path.referPageId=""+referPageId; // 前向页面ID
        Log.d("===进入上报传参==",new Gson().toJson(paramExt)+"=="+new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageViewPoint(true,path,paramExt);

    }
    @Override
    public void onStop() {
        super.onStop();
        upEndEventPoint();
    }
    /**
     * 页面离开上报
     */
    private long starTime=System.currentTimeMillis();
    private void upEndEventPoint(){
        ParamExt paramExt=new ParamExt();
        paramExt.setStatus(status);
        paramExt.setPayment_method(payment_method);
        paramExt.setError(error);
        Path path=new Path();
        path.pageUrl=getClass().getName(); // 页面路径
        path.path= BuriedPointConstantPath.paidStatus; // 页面主路径
        path.pageName="支付结果页"; // 页面名称
        path.pageId=""; // 页面ID
        path.referPageUrl=""+referPageUrl; // 前向页面路径
        path.referPath=""+referPath; // 前向页面主路径
        path.referPageName=""+referPageName; // 前向页面名称
        path.referPageId=""+referPageId; // 前向页面ID
        Log.d("===离开上报传参==",new Gson().toJson(paramExt)+"=="+new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageLeavePoint(path,paramExt);
    }

    /**
     * 订单详情接口
     */
    @SuppressLint("CheckResult")
    private void getDetailInfo() {
        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fdpimcsr");
        options.put("orderCode", orderCode);
        options.put("platformId", 3);
        //showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getOrderDetails(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    //hideLoading();
                    if(result!=null&&paySuccess && !StringUtil.isEmpty(result.getExpectArrivalTimeStr())){
                        tv_delivery_desc.setVisibility(View.VISIBLE);
                        tv_delivery_desc.setText(result.getExpectArrivalTimeStr());
                    }
                }, throwable -> {
                    //hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    private void addOrderArrivalWithTx() {
        Map<String, Object> option = new HashMap<>();
        option.put("orderCode", orderCode);
        RetrofitClient.getInstance()
                .getNewApiService()
                .addOrderArrivalWithTx(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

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
        String userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        options.put("orderCode", orderCode);
        options.put("userId", userId);
        RetrofitClient.getInstance().getNewApiService()
                .lotteryThemeWrite(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    luckNum = result.getData().getLuckNum();
                    if(luckNum > 0){
                        themeRefId = result.getData().getThemeRefId();
                        topPoster = result.getData().getTopPoster();
                        List<LotteryListBean.LotteryAwardsPOList> lotteryAwardsPOList = result.getData().getLotteryAwardsPOList();
                        String background = result.getData().getBackground();
                        Glide.with(getContext()).asBitmap().load(background).into(new SimpleTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                bgBitmap = resource;
                            }
                        });
                        for(int i = 0; i<lotteryAwardsPOList.size(); i++){
                            mStrs[i] = lotteryAwardsPOList.get(i).getAwardsRefName();
                            mImgs[i] = lotteryAwardsPOList.get(i).getAwardsPicUrl();
                            prizeId[i] = lotteryAwardsPOList.get(i).getId();
                            int finalI = i;
                            Glide.with(getContext()).asBitmap().load(mImgs[i]).into(new SimpleTarget<Bitmap>() {
                                @Override
                                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                    mImgsBitmap[finalI] = resource;
                                    if(finalI == 5){
                                        TurntablePopup turntablePopup = new TurntablePopup(PaymentResultFragment.this,getContext(),mStrs,mImgsBitmap,bgBitmap,themeRefId,luckNum,prizeId,topPoster);
                                        if (!turntablePopup.isShowing()) {
                                            turntablePopup.showPopupWindow();
                                        }
                                    }
                                }
                            });
                        }
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    /**
     * 跳转订单详情
     */
    private void gotoOrderDetail(CheckoutBean.MerchantList item) {
        int operateType = item.getOperateType();
        //跳转订单详情
        // 0：到家商家1：实物类商家2：跨境购商家3：服务类商家4：全平台
        switch (operateType) {
            case 0:
            case 1:
            case 2:
            case 4:
                //由于订单详情里面那个接口不返回物流信息，这里需要判断一下，如果有，把查物流的code带过去
//                final List<OrderListBean.Orders> ordersBeanList = item.getOrders();
//                OrderListBean.Orders ordersBean = ordersBeanList.get(0);
//                if (ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_LOGISTICS)) {
//                    List<OrderListBean.PackageList> packageCodeList = ordersBean.getPackageList();
//                    ArrayList<String> codeList = new ArrayList<>();
//                    for (OrderListBean.PackageList packageList : packageCodeList) {
//                        codeList.add(packageList.getPackageCode());
//                    }
//                    ((SupportFragment) getParentFragment()).start(PlatformOrderDetailFragment.newInstance(orderCode, codeList));
//                } else {
                startWithPop(PlatformOrderDetailFragment.newInstance(orderCode, false));
//                }
                break;
            case 3:
                if ("买单".equals(item.getIconText())) {
                    startWithPop(PayBillOrderDetailFragment.newInstance(orderCode));
                } else {
                    startWithPop(ServiceOrderDetailFragment.newInstance(orderCode));
                }
                break;
        }
    }


    /**
     * 是否弹出领红包
     * @param result
     */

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
                    hideLoading();
                    if ("0".equals(result.getCode())&"true".equals(result.getData().getShowFlag())) {
                        //弹出领取红包
                        PromptReceiveRedEnvelopePopup promptReceiveRedEnvelopePopup = new PromptReceiveRedEnvelopePopup(getContext());
                        promptReceiveRedEnvelopePopup.showPopupWindow();
                        Glide.with(getContext()).load(result.getData().getSharePicUrl2()).into(promptReceiveRedEnvelopePopup.tvContentShare);
                        promptReceiveRedEnvelopePopup.setGoodsOnClickListener(new PromptReceiveRedEnvelopePopup.GoodsOnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (v.getId() == R.id.tv_content_share) {
                                    showPopShare(orderCode, result.getData().getSharePicUrl1(), promptReceiveRedEnvelopePopup);
                                } else if (v.getId() == R.id.tv_content_close) {
                                    promptReceiveRedEnvelopePopup.dismiss();
                                }
                            }
                        });
                    }
                }, throwable -> {
                    hideLoading();
                    ToastUtil.alert(getContext(), "系统异常！");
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
//                promptReceiveRedEnvelopePopup.dismiss();
            }
        });

//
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
                        shareData.title = "我刚在联盛团下单啦！\n超实惠！快到团里来";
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

        for (int i = 0; i < goodsBeanList.size(); i++) {
            ShareRequestItem shareRequestItem = new ShareRequestItem();
            shareRequestItem.setTitle(goodsBeanList.get(i).getProductCname());
            shareRequestItem.setImageUrl(goodsBeanList.get(i).getProductPicPath());
            shareRequestItem.setPrice(PriceUtils.zHuan2(goodsBeanList.get(i).getProductPriceSale()));
            shareRequestItem.setOldPrice(PriceUtils.zHuan2(goodsBeanList.get(i).getProductPriceOriginal()));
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
        for (int i = 0; i < goodsBeanList.size(); i++) {
            ShareRequestItem shareRequestItem = new ShareRequestItem();
            shareRequestItem.setTitle(goodsBeanList.get(i).getProductCname());
            shareRequestItem.setImageUrl(goodsBeanList.get(i).getProductPicPath());
            shareRequestItem.setPrice(PriceUtils.zHuan2(goodsBeanList.get(i).getProductPriceSale()));
            shareRequestItem.setOldPrice(PriceUtils.zHuan2(goodsBeanList.get(i).getProductPriceOriginal()));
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

    private SpannableString getPrice(String price) {
       return getPrice(price,18);
    }
    private SpannableString getPrice(String price,int textSize) {
        SpannableString spanColor = new SpannableString(price);
        if(!StringUtil.isEmpty(price) && price.contains(".")){
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(textSize)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        }else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(textSize)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }

}
