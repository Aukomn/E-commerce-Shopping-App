package cn.walmart.app.wemusercenter;

import static cn.walmart.app.wemutil.StringUtil.floatToString;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Group;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSONObject;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.launcher.ProtocolDetailActivity;
import cn.walmart.app.base.network.HttpObserver2;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemmodel.EntryTerm;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.ParamExtCoupon;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.MoneyCardEvent;
import cn.walmart.app.wemorder.order.platform.bean2.PayGatewayListBean;
import cn.walmart.app.wemother.checkout.bean.WalmartCheckoutBean;
import cn.walmart.app.wemother.improveorder.ImproveOrderFragment;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.pay.fragment.PaymentResultFragment;
import cn.walmart.app.wemusercenter.dialog.MoneyCardDialogCard;
import cn.walmart.app.wemusercenter.dialog.PaymentMoneyCardPopup;
import cn.walmart.app.wemusercenter.usercenter.bean.MoneyCardItemBean;
import cn.walmart.app.wemusercenter.usercenter.bean.MoneySaveCardBean;
import cn.walmart.app.wemutil.MySpannableString;
import cn.walmart.app.wemutil.OtfUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.dialog.AskDialog;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 省钱卡优惠券
 */
public class MoneyCardFragment extends BaseFragment {
    @BindView(R.id.ivBg)
    ImageView ivBg;
    @BindView(R.id.ivBack)
    ImageView ivBack;
    @BindView(R.id.tvSale)
    TextView tvSale;
    @BindView(R.id.tvSaleBottom)
    TextView tvSaleBottom;
    @BindView(R.id.tvRule)
    TextView tvRule;
    @BindView(R.id.ivCardBg)
    ImageView ivCardBg;
    /*@BindView(R.id.ivHaveBg)
    ImageView ivHaveBg;*/
    @BindView(R.id.groupCardHave)
    Group groupCardHave;
    @BindView(R.id.tvHave1)
    TextView tvHave1;
    @BindView(R.id.tvHaveValue)
    TextView tvHaveValue;
    @BindView(R.id.tvHaveEndTime)
    TextView tvHaveEndTime;
    @BindView(R.id.clBuy)
    ConstraintLayout clBuy;
    @BindView(R.id.tvCardPriceReal)
    TextView tvCardPriceReal;
    @BindView(R.id.tvCardPrice)
    TextView tvCardPrice;
    @BindView(R.id.tvBuy)
    TextView tvBuy;
    @BindView(R.id.clBottomBuy)
    ConstraintLayout clBottomBuy;
    @BindView(R.id.clLogin)
    ConstraintLayout clLogin;
    @BindView(R.id.clLoginBottom)
    ConstraintLayout clLoginBottom;
    @BindView(R.id.llBottom)
    LinearLayout llBottom;
    @BindView(R.id.llLogin)
    LinearLayout llLogin;
    @BindView(R.id.tvLogin)
    TextView tvLogin;
    @BindView(R.id.tvLoginBottom)
    TextView tvLoginBottom;
    @BindView(R.id.tvCardPriceRealBottom)
    TextView tvCardPriceRealBottom;
    @BindView(R.id.tvCardPriceBottom)
    TextView tvCardPriceBottom;
    @BindView(R.id.tvBuyAgain)
    TextView tvBuyAgain;
    @BindView(R.id.tvMoneyCardSlogan)
    TextView tvMoneyCardSlogan;
    @BindView(R.id.rvList)
    RecyclerView rvList;
    @BindView(R.id.nestedScroll)
    NestedScrollView nestedScroll;
    @BindView(R.id.tvTitle)
    TextView tvTitle;
    @BindView(R.id.llTitle)
    LinearLayout llTitle;
    @BindView(R.id.tvTip)
    TextView tvTip;
    @BindView(R.id.tvTipBottom)
    TextView tvTipBottom;
    @BindView(R.id.webDesc)
    WebView webDesc;
    @BindView(R.id.tvLoginTip)
    TextView tvLoginTip;
    @BindView(R.id.tvLoginTipBottom)
    TextView tvLoginTipBottom;

    private CouponListAdapter mAdapter;
    private int status;//省钱卡状态
    private String cardNo;//省钱卡编号，用于购买和续费
    private String moneyCardRuleStr;//省钱卡规则Html字符串
    private boolean isRegister = false;//是否注册成功
    private boolean isLoop;//注册是否赠送省钱卡，赠送需要轮询请求接口刷新数据
    private int round = 0;//轮询次数
    private MoneyCardDialogCard dialog;
    private BaseFragment mFragment;
    private boolean isFirst;
    private Path referPath;
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_money_card;
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        ParamExt paramExt = new ParamExt();
        paramExt.setType(String.valueOf(status));
        BuriedPointUtil.getInstance().addPageLeavePoint(getPath(),paramExt);
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mFragment = this;
        isFirst = true;
        ImmersionBar.with(requireActivity())
                .statusBarColor(R.color.transparent)
                .statusBarDarkFont(false)
                .titleBar(llTitle)
                .init();
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        initClickListener();
        nestedScroll.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (llBottom == null) return;
                int[] location = new int[2];
                llLogin.getLocationInWindow(location);
                if (location[1] <= 0) {
                    if (status != 1) {
                        llBottom.setVisibility(View.VISIBLE);
                    }
                    ImmersionBar.with(requireActivity())
                            .statusBarColor(R.color.white)
                            .statusBarDarkFont(true)
                            .titleBar(llTitle)
                            .init();
                    llTitle.setBackgroundColor(Color.parseColor("#ffffff"));
                    tvTitle.setTextColor(Color.parseColor("#111314"));
                    setTint(ivBack, R.mipmap.icon_money_card_back, R.color.color_black);
                } else {
                    llBottom.setVisibility(View.GONE);
                    ImmersionBar.with(requireActivity())
                            .statusBarColor(R.color.transparent)
                            .statusBarDarkFont(false)
                            .titleBar(llTitle)
                            .init();
                    llTitle.setBackgroundResource(R.color.transparent);
                    tvTitle.setTextColor(Color.parseColor("#ffffff"));
                    setTint(ivBack, R.mipmap.icon_money_card_back, R.color.color_white);
                }
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        getMoneySaveCardInfo(true);
    }

    private void initAdapter(List<MoneyCardItemBean> list) {
        LinearLayoutManager lm = null;
        /*if (list.size() > 8){
            lm = new GridLayoutManager(this.requireContext(), 2, RecyclerView.HORIZONTAL, false);
        }else if (list.size() > 4){
            lm = new GridLayoutManager(this.requireContext(), 4);
        }else {
            lm = new LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false);
        }*/
        lm = new GridLayoutManager(this.requireContext(), 4);
        rvList.setLayoutManager(lm);
        if (status == 0 || status == 3 || status == 4) {
            mAdapter = new CouponListAdapter(R.layout.item_money_card_list_no);
        } else {
            mAdapter = new CouponListAdapter(R.layout.item_money_card_list);

        }
        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                if (!AccountHelper.getInstance().isLogin()) {
                    // 登录/注册
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, null);
                } else {
                    //去使用，跳转到优惠券凑单页
                    MoneyCardItemBean bean = mAdapter.getData().get(i);
                    if (bean.getCouponStatus().equals("0")) {
                        List<ParamExtCoupon> paramExtCoupons = new ArrayList<>();
                        ParamExtCoupon paramExtCoupon = new ParamExtCoupon();
                        paramExtCoupon.setStatus("2");
                        paramExtCoupon.setCoupon_id(bean.getHermesId());
                        paramExtCoupon.setCoupon_name(bean.getHermesTitle());
                        paramExtCoupons.add(paramExtCoupon);
                        String strParamExtCoupon = new Gson().toJson(paramExtCoupons);

                        mFragment.start(ImproveOrderFragment.newInstancePromotion(bean.getHermesId(), String.valueOf(bean.getHermesType()),bean.getHermesTitle(), strParamExtCoupon,null));

                    }
                }
            }
        });
        mAdapter.setStatus(status);
        rvList.setAdapter(mAdapter);
        mAdapter.setNewData(list);
    }

    private void initClickListener() {
        ivBack.setOnClickListener(v -> {
            popTo(MainFragment.class, false);
        });
        tvRule.setOnClickListener(v -> {
            if (moneyCardRuleStr != null && !moneyCardRuleStr.isEmpty()) {
                EntryTerm term = new EntryTerm();
                term.setTitle("规则");
                term.setContent(moneyCardRuleStr);
                Intent intent = new Intent(requireContext(), ProtocolDetailActivity.class);
                intent.putExtra("detail", term);
                startActivity(intent);
            }
        });
        tvBuy.setOnClickListener(v -> {
            toBuyOrder();
        });
        tvBuyAgain.setOnClickListener(v -> {
            toBuyOrder();
        });
        tvLogin.setOnClickListener(v -> {
            if (!AccountHelper.getInstance().isLogin()) {
                // 登录/注册
                AccountHelper.getInstance().doLoginIfNeed(this, null);
            }
        });
        tvLoginBottom.setOnClickListener(v -> {
            if (!AccountHelper.getInstance().isLogin()) {
                // 登录/注册
                AccountHelper.getInstance().doLoginIfNeed(this, null);
            }
        });
    }

    /**
     * 注册成功轮询
     */
    Handler mHandler = new Handler() {};

    /**
     * 获取省钱卡信息
     */
    @SuppressLint("CheckResult")
    private void getMoneySaveCardInfo(Boolean isPoint) {
        showLoading();
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null) {
            //positioner = "2410170000000004-1-0,2410180000000029-2-0,2410160000000308-3-7.468023";
            positioner = "";
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMoneySaveCardList(positioner, 1)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (isLoop && isRegister) {
                        if (result.getCurrentDetail() != null) {
                            hideLoading();
                            isRegister = false;
                            setPageView(result);
                            //弹出获得赠送省钱卡信息
                            //showMoneyCardInfoDialog(result);
                        } else {
                            if (round < 5) {
                                mHandler.postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        getMoneySaveCardInfo(false);
                                        round++;
                                    }
                                }, 2000);
                            } else {
                                hideLoading();
                                isRegister = false;
                            }
                        }
                    } else {
                        setPageView(result);
                        hideLoading();
                    }
                    ParamExt paramExt = new ParamExt();
                    paramExt.setType(String.valueOf(status));
                    BuriedPointUtil.getInstance().addPageViewPoint(isFirst,getPath(),paramExt);
                    if (isFirst) isFirst = false;
                }, throwable -> {
                    Log.v("dsfdsdss", "==" + throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                });
    }

    private void showMoneyCardInfoDialog(MoneySaveCardBean bean) {
        if (dialog == null) {
            dialog = new MoneyCardDialogCard(requireActivity()).setData(bean)
                    .withNextClick(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            //跳转个人中心
                            pop();
                        }
                    });
        }
        if (!dialog.isShowing()) {
            dialog.show();
        }
    }

    /**
     * 发起购买
     */
    @SuppressLint("CheckResult")
    private void toBuyOrder() {
        showLoading();
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null) {
            //positioner = "2410170000000004-1-0,2410180000000029-2-0,2410160000000308-3-7.468023";
            positioner = "";
        }
        Map<String, Object> options = new HashMap<>();
        options.put("positioner", positioner);
        options.put("businessType", "32");
        options.put("activityPlatform", "1");
        ArrayList<Map<String, String>> mpList = new ArrayList();
        Map<String, String> mp = new HashMap<>();
        mp.put("num", "1");
        mp.put("interestCardNo", cardNo);
        mpList.add(mp);
        options.put("mpList", mpList);
        HttpObserver2<String> HttpObserver2 = new HttpObserver2<String>(requireContext()) {
            @Override
            public void onSuccess(String result) {
                hideLoading();
                WalmartCheckoutBean bean = JSONObject.parseObject(result, WalmartCheckoutBean.class);
                String sessionId = bean.getSessionId();
                List<PayGatewayListBean.PayGatewayList> payWay = bean.getPayGatewayList();
                showPaymentPopup(payWay,sessionId, "", bean.getOrderAmount());
            }

            @Override
            public void onFailure(String code, String message, String t) {
                super.onFailure(code, message, t);
                hideLoading();
                if (code.equals("130408")) {
                    WalmartCheckoutBean bean = JSONObject.parseObject(t, WalmartCheckoutBean.class);
                    //已有订单，展示弹窗
                    /*JSONObject js = JSONObject.parseObject(t);
                    String orderCode = "";
                    if (js.containsKey("orderCode")) {
                        orderCode = js.getString("orderCode");
                    }
                    Double orderAmount = 0.0;
                    if (js.containsKey("orderAmount")) {
                        orderAmount = js.getDouble("orderAmount");
                    }*/

                    showErrorDialog(bean.getPayGatewayList(),bean.getOrderCode(),bean.getOrderAmount());
                }
                Log.v("dsaassss", "code" + code + "message==" + message);

            }
        };
        //设置网络请求错误不提示toast
        HttpObserver2.setToastErro(false);
        RetrofitClient.getInstance().getNewApiService()
                .initorderMoneyCard(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(HttpObserver2);
    }



    /**
     * 取消订单
     *
     * @param orderNo
     */
    @SuppressLint("CheckResult")
    private void cancelOrder(String orderNo) {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("orderCancelReasonId", "5");
        options.put("orderCsCancelReason", "其他");
        options.put("platformId", 3);
        options.put("orderCode", orderNo);
        RetrofitClient.getInstance().getNewApiService()
                .cancelOrder(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    showToast("取消订单成功");
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private AskDialog cancelOrderDialog;

    /**
     * 存在未支付订单
     *
     * @param orderNo
     */
    private void showErrorDialog(List<PayGatewayListBean.PayGatewayList> payWayList,String orderNo, double amount) {
        if (cancelOrderDialog == null){
            cancelOrderDialog = new AskDialog(getActivity())
                    .setDialogTitle("你有待支付的省钱卡\n" +
                            "若购买新订单，需取消原订单")
                    .setContent("")
                    .setLeftText("取消原订单")
                    .setRightText("支付原订单")
                    .withLeftClick(v -> {
                        cancelOrder(orderNo);
                        v.dismiss();
                    })
                    .withRightClick(v -> {
                        showPaymentPopup(payWayList, "",orderNo, amount);
                        v.dismiss();
                    });
        }
        if (!cancelOrderDialog.isShowing()){
            cancelOrderDialog.show();
        }
    }

    /**
     * 支付弹窗
     *
     * @param needPaymentAmount 需要支付的金钱
     */
    private void showPaymentPopup(List<PayGatewayListBean.PayGatewayList> payWayList, String sessionId,String orderCode,double needPaymentAmount) {
        PayGatewayListBean bean = new PayGatewayListBean();
        bean.setPayGatewayList(payWayList);
        PaymentMoneyCardPopup mPaymentPopup = new PaymentMoneyCardPopup(getContext(), bean,MoneyCardFragment.this, orderCode, needPaymentAmount);
        if (!TextUtils.isEmpty(sessionId)){
            mPaymentPopup.setSessionId(sessionId);
        }
        mPaymentPopup.setOnPaymentListener(() -> {
            start(PaymentResultFragment.newInstance(orderCode, null, needPaymentAmount + "", true, null));
        });
        mPaymentPopup.showPopupWindow();
    }

    /**
     * 设置UI
     */
    private void setPageView(MoneySaveCardBean cardBean) {
        status = cardBean.cardStatus;
        if (!AccountHelper.getInstance().isLogin()) {
            clBottomBuy.setVisibility(View.GONE);
            clBuy.setVisibility(View.GONE);
            clLogin.setVisibility(View.VISIBLE);
            clLoginBottom.setVisibility(View.VISIBLE);
        } else {
            clBottomBuy.setVisibility(View.VISIBLE);
            clBuy.setVisibility(View.VISIBLE);
            clLogin.setVisibility(View.GONE);
            clLoginBottom.setVisibility(View.GONE);
        }
        if (status == 0 || status == 4) {//未开卡,已过期30天以上
            ivBg.setImageResource(R.mipmap.bg_money_card_top_no);
            tvSale.setVisibility(View.VISIBLE);
            if (cardBean.getToApplyDetail() != null && cardBean.getToApplyDetail().getTag() != null) {
                tvSale.setText(cardBean.getToApplyDetail().getTag());
                tvSaleBottom.setText(cardBean.getToApplyDetail().getTag());
            } else {
                tvSale.setText("特惠低价");
                tvSaleBottom.setText("特惠低价");
            }
            tvSaleBottom.setVisibility(View.VISIBLE);
            tvTip.setVisibility(View.GONE);
            tvTipBottom.setVisibility(View.GONE);
            groupCardHave.setVisibility(View.GONE);
            tvBuy.setText("立即开通");
            tvBuyAgain.setText("立即开通");
            tvMoneyCardSlogan.setText("超值券包 多用多省");
        } else {//status 1，2，3
            ivBg.setImageResource(R.mipmap.bg_money_card_top);
            groupCardHave.setVisibility(View.VISIBLE);
            //顶部优惠券总信息
            String totalMoney = floatToString(cardBean.getTotalMoney());
            String orderMoney = floatToString(cardBean.getOrderMoney());
            if (status == 3) {
                tvMoneyCardSlogan.setText("超值券包 多用多省");
                tvHave1.setText("本月最高可省");
                if (totalMoney.contains(".")) {
                    MySpannableString total = new MySpannableString(getContext(), totalMoney).first(totalMoney.substring(totalMoney.indexOf("."))).size(20);
                    tvHaveValue.setText(total);
                } else {
                    tvHaveValue.setText(totalMoney);
                }
            } else {
                tvMoneyCardSlogan.setText("本月还有 " + cardBean.getCanUsedCouponNum() + " 张券可用");
                if (cardBean.getOrderMoney() > 0) {
                    tvHave1.setText("本月累计已省");
                    if (orderMoney.contains(".")) {
                        MySpannableString order = new MySpannableString(getContext(), orderMoney).first(orderMoney.substring(orderMoney.indexOf("."))).size(20);
                        tvHaveValue.setText(order);
                    } else {
                        tvHaveValue.setText(orderMoney);
                    }
                } else {
                    tvHave1.setText("本月最高可省");
                    if (totalMoney.contains(".")) {
                        MySpannableString total = new MySpannableString(getContext(), totalMoney).first(totalMoney.substring(totalMoney.indexOf("."))).size(20);
                        tvHaveValue.setText(total);
                    } else {
                        tvHaveValue.setText(totalMoney);
                    }
                }
            }
            tvHaveValue.setTypeface(OtfUtil.getBogleBold());
            if (cardBean.getCurrentDetail() != null) {
                if (status == 1 || status == 2) {//未过期
                    tvHaveEndTime.setText("有效期至" + cardBean.getCurrentDetail().getRealExpirationTime());
                } else {//已过期
                    tvHaveEndTime.setText("有效期至" + cardBean.getCurrentDetail().getRealExpirationTime() + "(已过期)");
                }
            }

            //中间的购买按钮是否显示
            if (status == 1) {
                llLogin.setVisibility(View.GONE);
                llBottom.setVisibility(View.GONE);
            } else {
                llLogin.setVisibility(View.VISIBLE);
                clBuy.setVisibility(View.VISIBLE);
                clBottomBuy.setVisibility(View.VISIBLE);
                tvSale.setVisibility(View.GONE);
                tvSaleBottom.setVisibility(View.GONE);
                tvTip.setVisibility(View.VISIBLE);
                tvTipBottom.setVisibility(View.VISIBLE);
                if (status == 2) {
                    tvTip.setText(cardBean.getExpirationDays() + "天后到期，请及时续费");
                    tvTipBottom.setText(cardBean.getExpirationDays() + "天后到期，请及时续费");
                } else {
                    tvTip.setText("您已过期，请及时续费");
                    tvTipBottom.setText("您已过期，请及时续费");
                }
            }
            tvBuy.setText("立即续费");
            tvBuyAgain.setText("立即续费");
        }
        MoneySaveCardBean.MoneyCardInfoBean applyInfo = cardBean.getToApplyDetail();
        MoneySaveCardBean.MoneyCardInfoBean currentInfo = cardBean.getCurrentDetail();
        String backgroundUrl = "";//开卡背景图
        String unBackgroundUrl = "";//未开卡背景图
        String desc = "";//省钱卡描述
        List<MoneyCardItemBean> list = new ArrayList<>();//优惠券列表数据
        if (applyInfo != null) {
            if (applyInfo.getBackgroundUrl() != null && !applyInfo.getBackgroundUrl().isEmpty()) {
                backgroundUrl = applyInfo.getBackgroundUrl();
            }
            if (applyInfo.getUnbuyBackgroundUrl() != null && !applyInfo.getUnbuyBackgroundUrl().isEmpty()) {
                unBackgroundUrl = applyInfo.getUnbuyBackgroundUrl();
            }
            list = applyInfo.getInterests();
            if (applyInfo.getDescription() != null && !applyInfo.getDescription().isEmpty()) {
                desc = applyInfo.getDescription();
            }
            cardNo = applyInfo.getNo();
            moneyCardRuleStr = applyInfo.getInformation();
            tvCardPriceRealBottom.setTypeface(OtfUtil.getBogleBold());
            tvCardPriceReal.setTypeface(OtfUtil.getBogleBold());
            String saleValue = floatToString(applyInfo.getReceiveValue());
            if (saleValue.contains(".")) {
                MySpannableString saleValueNew = new MySpannableString(getContext(), saleValue).first(saleValue.substring(saleValue.indexOf("."))).size(20);
                tvCardPriceRealBottom.setText(saleValueNew);
                tvCardPriceReal.setText(saleValueNew);
            } else {
                tvCardPriceRealBottom.setText(saleValue);
                tvCardPriceReal.setText(saleValue);
            }
            if (applyInfo.getCrossedPrice() > 0f) {
                tvCardPriceBottom.setText("¥" + floatToString(applyInfo.getCrossedPrice()));
                tvCardPrice.setText("¥" + floatToString(applyInfo.getCrossedPrice()));
            } else {
                tvCardPriceBottom.setText("");
                tvCardPrice.setText("");
            }
            if (applyInfo.getReceiveType() == 1){
                isLoop = false;
                tvLoginTip.setText("");
                tvLoginTip.setBackground(null);
                tvLoginTipBottom.setText("");
                tvLoginTipBottom.setBackground(null);
            }else {
                isLoop = true;
                tvLoginTip.setText("注册即送省钱卡");
                tvLoginTip.setBackgroundResource(R.drawable.shape_ed220b_r6_lb2);
                tvLoginTipBottom.setText("注册即送省钱卡");
                tvLoginTipBottom.setBackgroundResource(R.drawable.shape_ed220b_r6_lb2);
            }
        }
        if (status != 3 && currentInfo != null) {//已过期状态，不取currentDetail
            if (currentInfo.getBackgroundUrl() != null && !currentInfo.getBackgroundUrl().isEmpty()) {
                backgroundUrl = currentInfo.getBackgroundUrl();
            }
            if (currentInfo.getUnbuyBackgroundUrl() != null && !currentInfo.getUnbuyBackgroundUrl().isEmpty()) {
                unBackgroundUrl = currentInfo.getUnbuyBackgroundUrl();
            }
            list = currentInfo.getInterests();
            moneyCardRuleStr = currentInfo.getInformation();
            if (currentInfo.getDescription() != null && !currentInfo.getDescription().isEmpty()) {
                desc = currentInfo.getDescription();
            }
        }
        if (status == 0 || status == 4) {
            Glide.with(requireContext()).load(unBackgroundUrl).into(ivCardBg);
        } else {
            Glide.with(requireContext()).load(backgroundUrl).into(ivCardBg);
        }
        if (desc != null && !desc.isEmpty()) {
            WebSettings webSettings = webDesc.getSettings();
            webSettings.setLoadWithOverviewMode(true); // 设置WebView的缩放级别为100%
            webSettings.setUseWideViewPort(true); // 让WebView的宽度默认为屏幕宽度
            //webDesc.setInitialScale(1); // 设置初始缩放比例
            //webSettings.setJavaScriptEnabled(true); // 如果需要支持JavaScript，则启用
            // 禁止缩放
            webSettings.setSupportZoom(false);
            webSettings.setBuiltInZoomControls(false);
            if (desc.contains("<p>")){
                desc = desc.replace("<p","<p style=\"text-align: center;\" ");
            }
            if (desc.contains("<img") && !desc.contains("width")){
                desc = desc.replace("<img","<img width=\"1125\" ");
            }
            webDesc.loadData(desc, "text/html", "UTF-8");
        }
        initAdapter(list);
    }

    /**
     * 省钱卡优惠券列表适配器
     */
    private class CouponListAdapter extends BaseQuickAdapter<MoneyCardItemBean, BaseViewHolder> {
        private int status = 0;

        public CouponListAdapter(int layoutId) {
            super(layoutId);
        }

        public void setStatus(int status) {
            this.status = status;
        }

        @Override
        protected void convert(@NonNull BaseViewHolder helper, MoneyCardItemBean item) {
            if (item.getTag() != null && !item.getTag().isEmpty()) {
                helper.setVisible(R.id.ivTag, true);
                helper.setText(R.id.tvTag, item.getTag());
            } else {
                helper.setGone(R.id.ivTag, false);
                helper.setText(R.id.tvTag, "");
            }
            TextView tvCardPrice = helper.getView(R.id.tvCardPrice);
            tvCardPrice.setTypeface(OtfUtil.getBogleBold());
            String faceValue = item.getFaceValue();
            if (faceValue.contains(".")) {
                tvCardPrice.setText(new MySpannableString(mContext, faceValue).first(faceValue.substring(faceValue.indexOf("."))).size(20));
            } else {
                tvCardPrice.setText(faceValue);
            }

            helper.setText(R.id.tvCardNotice, "满" + floatToString(item.getUseLimit()) + "可用");
            String cardType = "";
            if (item.getCouponScope() == 2) {
                cardType = "全场券";
            } else if (item.getCouponScope() == 21) {
                cardType = "商品券";
            }
            TextView tvItemStatus = helper.getView(R.id.tvItemStatus);
            ConstraintLayout clItem = helper.getView(R.id.clItem);
            if (status == 0 || status == 3 || status == 4) {//未开卡
                tvItemStatus.setTextColor(Color.parseColor("#014680"));
                tvItemStatus.setText(cardType);
                clItem.setBackgroundResource(R.mipmap.bg_money_card_item_no);
            } else {
                clItem.setBackgroundResource(R.mipmap.bg_money_card_item);
                helper.setText(R.id.tvCardType, cardType);
                tvItemStatus.setTextColor(Color.parseColor("#ffffff"));
                if (status == 1 || status == 2) {//未过期
                    String couponStatus = item.getCouponStatus();
                    if (couponStatus != null) {
                        if (couponStatus.equals("0")) {
                            tvItemStatus.setText("去使用");
                            tvItemStatus.setBackgroundResource(R.mipmap.btn_money_card_status_use);
                        } else if (couponStatus.equals("1")) {
                            tvItemStatus.setText("已使用");
                            tvItemStatus.setBackgroundResource(R.drawable.shape_money_card_status_old);
                        } else if (couponStatus.equals("2")) {
                            tvItemStatus.setText("作废");
                            tvItemStatus.setBackgroundResource(R.drawable.shape_money_card_status_old);
                        } else if (couponStatus.equals("4")) {
                            tvItemStatus.setText("已过期");
                            tvItemStatus.setBackgroundResource(R.drawable.shape_money_card_status_old);
                        } else {
                            tvItemStatus.setText("去使用");
                            tvItemStatus.setBackgroundResource(R.mipmap.btn_money_card_status_use);
                        }
                    } else {
                        tvItemStatus.setText("去使用");
                        tvItemStatus.setBackgroundResource(R.mipmap.btn_money_card_status_use);
                    }
                } else {//已过期
                    tvItemStatus.setText("已过期");
                    tvItemStatus.setBackgroundResource(R.drawable.shape_money_card_status_old);
                }
            }


        }
    }

    /**
     * 设置顶部吸顶状态图标颜色值
     *
     * @param view
     * @param resId
     * @param color
     */
    public void setTint(ImageView view, int resId, int color) {
        //获得相关的Drawable
        Drawable drawable = ContextCompat.getDrawable(requireContext(), resId);
        view.setImageDrawable(drawable);

        //获得ConstantState状态
        Drawable.ConstantState state = drawable.getConstantState();
        Drawable test_drawable = DrawableCompat.wrap((state == null ? drawable : state.newDrawable()).mutate());

        test_drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());

        //DrawableCompat向下兼容设置tint
        DrawableCompat.setTint(test_drawable, ContextCompat.getColor(requireContext(), color));

        view.setImageDrawable(test_drawable);

    }

    /**
     * 从此页面注册登录，获赠省钱卡
     *
     * @param event
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onRegisterSuccess(MoneyCardEvent event) {
        showLoading();
        Log.e("省钱卡注册赠送流程", "收到注册成功通知");
        //轮询刷新3次，弹出获取弹窗
        isRegister = true;
        round = 0;
        //loopCardInfo();
        getMoneySaveCardInfo(false);
    }

    /**
     * 轮询请求省钱卡信息
     */
    private void loopCardInfo() {
        ScheduledExecutorService service = Executors.newScheduledThreadPool(1);
        service.scheduleAtFixedRate(() -> {
            if (round < 3 && isRegister) {
                round++;
                getMoneySaveCardInfo(false);
            } else {
                service.shutdownNow();
            }
        }, 0, 2, TimeUnit.SECONDS);
        new Thread(new Runnable() {
            @Override
            public void run() {


            }
        }).start();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this)){
            EventBus.getDefault().unregister(this);
        }
    }

    @Override
    public Path getPath() {
        Path path=super.getPath();
        path.path= BuriedPointConstantPath.moneySavingCard; // 页面主路径
        path.pageName="省钱卡详情页"; // 页面名称
        path.pageUrl = "cn.walmart.app.wemusercenter.MoneyCardFragment";
        if (referPath != null){
            path.referPath = referPath.path;
            path.referPageUrl = referPath.pageUrl;
            path.referPageId = referPath.pageId;
            path.referPageName = referPath.pageName;
        }
        return path;
    }

    public void setReferPath(Path path){
        referPath = path;
    }
}
