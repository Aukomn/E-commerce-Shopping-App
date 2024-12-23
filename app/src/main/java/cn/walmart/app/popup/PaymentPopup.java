package cn.walmart.app.popup;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chinapay.mobilepayment.activity.MainActivity;
import com.chinapay.mobilepayment.utils.Utils;
import com.google.gson.JsonObject;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.event.MainTabSelectEvent;
import cn.walmart.app.event.PayEvent;

import cn.walmart.app.order.myorder.fragment.OrderFragment;

import cn.walmart.app.order.platform.bean2.PayGatewayListBean;
import cn.walmart.app.pay.PaymentHelper;
import cn.walmart.app.pay.dialog.PayPassDialog;
import cn.walmart.app.pay.dialog.PayPassView;
import cn.walmart.app.pay.fragment.PaymentResultFragment;
import cn.walmart.app.pay.model.PayGatewayInfo;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.membercode.mode.PaymentChannelVO;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.H5WebPaymentFragment;
import cn.walmart.app.utils.JsonHelper;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.RSAEncryption;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.StateButton;
import cn.walmart.app.widget.dialog.LoadingDialog;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

public class PaymentPopup extends BasePopupWindow {

    StateButton mImmediatelyPaymentBtn;

    TextView mPaymentAmountTV;

    PaymentChannelVO choiceChannel;

    OnPaymentListener onPaymentListener;

    //添加一个隐藏webview来通过链接打开支付宝
    WebView webView;
    BaseFragment mFragment;

    //待支付订单号
    String orderCode;
    boolean mIsRecharge;

    ///最后的点击时间
    private long mLastTouchTime = 0;
    private String sessionId;//省钱卡用于生成订单的id


   RechargeChannelItemAdapter mRechargeChannelItemAdapter;
    String orderAmount;

    View.OnClickListener onClickListener = v -> {
        switch (v.getId()) {
            case R.id.iv_close:

                dismiss();
                break;
            case R.id.btn_immediately_payment:
                //防止点快多次提交
                long time = System.currentTimeMillis();
                if(time - mLastTouchTime < 2000){
                    return;
                }
                mLastTouchTime = time;
                if(mRechargeChannelItemAdapter.getChoiceOuterChannel() == null){
                    mFragment.showToast("请选择支付方式");
                    return;
                }
                if (TextUtils.isEmpty(orderCode)){//没有订单号，目前只有省钱卡模块走这里
                    submitOrder(sessionId);
                }else {
                    sendPay();
                }
                break;
        }
    };

    /**
     * 省钱卡使用的 发起订单需要的id
     * @param sessionId
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    private void sendPay(){
        if(PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(mRechargeChannelItemAdapter.getChoiceOuterChannel().getPayChannel())){
            payDialog();
            return;
        }
        getItemCateData();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayEvent(PayEvent event) {
        final int eventType = event.getType();

        dismiss();
        switch (eventType) {
            case PayEvent.TYPE_PAY_SUCCESS:
                if (onPaymentListener != null) {
                    onPaymentListener.onPaymentSuccess();
                }
                mFragment.startWithPop(PaymentResultFragment.newInstance(orderCode, null, orderAmount+"", true, null));
                ToastUtil.alert(getContext(), "支付成功");
                break;
            case PayEvent.TYPE_PAY_FAIL:
                mFragment.startWithPop(PaymentResultFragment.newInstance(orderCode, null, orderAmount+"", false, null));

                ToastUtil.alert(getContext(), "支付失败");
                break;
            case PayEvent.TYPE_PAY_CANCEL:
//                EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_MINE));
//                mFragment.startWithPopTo(OrderFragment.newInstance(OrderFragment.TYPE_ALL, false), MainFragment.class, false);
                ToastUtil.alert(getContext(), "支付取消");
                break;
        }
    }
    public PaymentPopup(Context context, BaseFragment fragment, String orderCode, String orderAmount) {
        super(context);
        mFragment = fragment;
        this.orderCode = orderCode;
        this.orderAmount = orderAmount;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);

        this.setOnBeforeShowCallback((contentView, anchorView, hasShowAnimate) -> {
            if (!EventBus.getDefault().isRegistered(PaymentPopup.this)) {
                EventBus.getDefault().register(PaymentPopup.this);
            }
            return true;
        });
        this.setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss() {
                EventBus.getDefault().unregister(PaymentPopup.this);
            }
        });

        initViews(null);
    }
    public PaymentPopup(Context context,PayGatewayListBean paymentChannelVO, BaseFragment fragment, String orderCode, String orderAmount) {
        super(context);
        mFragment = fragment;
        this.orderCode = orderCode;
        this.orderAmount = orderAmount;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);

        this.setOnBeforeShowCallback((contentView, anchorView, hasShowAnimate) -> {
            if (!EventBus.getDefault().isRegistered(PaymentPopup.this)) {
                EventBus.getDefault().register(PaymentPopup.this);
            }
            return true;
        });
        this.setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss() {
                EventBus.getDefault().unregister(PaymentPopup.this);
            }
        });

        initViews(paymentChannelVO);
    }
    public void setOnPaymentListener(OnPaymentListener onPaymentListener) {
        this.onPaymentListener = onPaymentListener;
    }
    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_payment);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
    }
    private void initViews(PayGatewayListBean payGatewayListBean) {
        findViewById(R.id.iv_close).setOnClickListener(onClickListener);
        mPaymentAmountTV = findViewById(R.id.tv_payment_money);
        mPaymentAmountTV.setText(String.format("%s", PriceUtils.formatPrice(orderAmount,false)));

        RecyclerView mChannelListRV = findViewById(R.id.rv_channel_list);
        mChannelListRV.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL,false));
        mRechargeChannelItemAdapter = new RechargeChannelItemAdapter(null);
        /*mChannelListRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_e8e8e8)
                .sizeResId(R.dimen.dp_1_half)
                .build());*/
        mChannelListRV.setAdapter(mRechargeChannelItemAdapter);

        mImmediatelyPaymentBtn = findViewById(R.id.btn_immediately_payment);
        mImmediatelyPaymentBtn.setOnClickListener(onClickListener);
        if(payGatewayListBean!=null){
            mRechargeChannelItemAdapter.setNewData(PayGatewayInfo.getInstance().getPayGatewayList(payGatewayListBean, false, true));
        }

    }

    public void setOrderNoWithPaymentAmount(String orderNo, double paymentAmount) {
        orderAmount = paymentAmount+"";
        orderCode = orderNo;
        mPaymentAmountTV.setText(String.format("%s", PriceUtils.formatPrice(paymentAmount,false)));
        getPayGatewayNew("0",orderNo,"1");
//        getPayGatewayPromotion();
    }


    public void getPayGatewayNew(String isOverseas,String orderCode,String activityPlatform) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPayGatewayWalmart("0", orderCode, "1")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    Log.d("====getMessage==","=="+result.toString());
                    mRechargeChannelItemAdapter.setNewData(PayGatewayInfo.getInstance().getPayGatewayList(result, false, true));
                    if(!result.getCode().equals("0")){
                       mFragment.showToast(""+result.getMessage());
                   }
                }, throwable -> {
//                    mFragment.showToast(""+throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public class RechargeChannelItemAdapter extends BaseQuickAdapter<PaymentChannelVO, BaseViewHolderExt> {
        private PaymentChannelVO choiceOuterChannel;
        public int possion=0;
        public RechargeChannelItemAdapter(@Nullable List<PaymentChannelVO> data) {
            super(R.layout.popup_recharge_channel_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PaymentChannelVO item) {
            Log.v("=====daasaaa","=="+item.getApp_display_name());
            CheckBox cb_item_choice = helper.getView(R.id.cb_item_choice);
            if(PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(item.getPayChannel())){
                if(item.getWftGiftCardStatus() == 0){
                    helper.setText(R.id.tv_gift_card_tips, "无购物卡，可前往沃尔玛卡包小程序绑定");
                    cb_item_choice.setEnabled(false);
                    cb_item_choice.setClickable(false);
                } else if(item.getWftGiftCardStatus() == 1){
                    double wftGiftCardBalanceTotal = item.getWftGiftCardBalanceTotal();
                    if(wftGiftCardBalanceTotal >= Double.parseDouble(orderAmount)){
                        cb_item_choice.setEnabled(true);
                        cb_item_choice.setClickable(true);
                    } else {
                        cb_item_choice.setEnabled(false);
                        cb_item_choice.setClickable(false);
                    }
                    String ye = "当前可用余额（"+"<b><font color=\'#111314\'>" + "¥" + PriceUtils.zHuan22(wftGiftCardBalanceTotal)+ "</font></b>" +"）";
                    helper.setText(R.id.tv_gift_card_tips, Html.fromHtml(ye));
                }
            } else {

                cb_item_choice.setEnabled(true);
                cb_item_choice.setClickable(true);
            }
            cb_item_choice.setChecked(item.isChoice());
            if(possion==helper.getLayoutPosition()){
                choiceOuterChannel = item;
                cb_item_choice.setChecked(true);
                item.setChoice(true);
            }else {
                cb_item_choice.setChecked(false);
                item.setChoice(false);
            }
            helper.getView(R.id.cb_item_choice).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    possion=helper.getLayoutPosition();

                    List<PaymentChannelVO> data = getData();
                    for (PaymentChannelVO channelItem : data) {
                        if(possion==helper.getLayoutPosition()){

                            channelItem.setChoice(true);
                        }else {
                            channelItem.setChoice(false);
                        }
                    }
                    notifyDataSetChanged();
                }
            });
            helper.loadImage(R.id.iv_logo, getContext(), item.getImg())
                    .setText(R.id.tv_promotion_msg, item.getMsg())
                    .setGone(R.id.tv_promotion_msg, !TextUtils.isEmpty(item.getMsg()))
                    .setGone(R.id.tv_gift_card_tips, PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(item.getPayChannel()))
                    .setText(R.id.tv_channel_name, item.getApp_display_name())
                    .setOnClickListener(R.id.tv_promotion_msg, (view) -> {
                        if(StringUtil.isEmpty(item.getMsgDesc()) && StringUtil.isEmpty(item.getMsgUrl())){
                            return;
                        }
                        new PaymentTipsPopup(getContext())
                                .setImg(item.getMsgUrl())
                                .setContent(item.getMsgDesc())
                                .setRightText("我知道了")
                                .showPopupWindow();
                    });
//                    .setOnCheckedChangeListener(R.id.cb_item_choice, (buttonView, isChecked) -> {
//                        Log.d("====dianji==","=="+helper.getLayoutPosition()+"=="+isChecked);
//                        if (isChecked) {
//                            final List<PaymentChannelVO> data = getData();
//                            for (PaymentChannelVO channelItem : data) {
//                                channelItem.setChoice(false);
//                            }
//                            item.setChoice(true);
//                            choiceOuterChannel = item;
//                            notifyDataSetChanged();
//                        } else {
//                            // 如果是当前选中的CheckBox，则不允许取消选中
//                            if (item.equals(choiceOuterChannel)) {
//                                cb_item_choice.setChecked(true); // 重新设置为选中状态
//                            }
//                        }
//                    });
        }

        public PaymentChannelVO getChoiceOuterChannel() {
            return choiceOuterChannel;
        }

        public void setChoiceOuterChannelCancel() {
            choiceOuterChannel = null;
        }
    }
    String choiceOuterAppId = "";
    public void getItemCateData() {
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        final PaymentChannelVO choiceOuterChannel = mRechargeChannelItemAdapter.getChoiceOuterChannel();
        if (choiceOuterChannel != null) {
            long paymentConfigId = choiceOuterChannel.getPaymentConfigId();
            options.put("paymentConfigId", paymentConfigId);
//            choiceOuterAppId = choiceOuterChannel.getApp_id();
            choiceOuterAppId = choiceOuterChannel.getPayChannel();
        }
        options.put("activityPlatform", "1");
        options.put("orderCode", orderCode);
        options.put("orderAmount", orderAmount);
        options.put("userAgent", "APP");
        if(!StringUtil.isEmpty(wftGitfCardPwd)){
            options.put("wftGitfCardPwd", RSAEncryption.getRSAEncryption(version, publicKey, wftGitfCardPwd));
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .payAdd(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    JSONObject jsonObresult = JSONObject.parseObject(result);
                    String code=jsonObresult.getString("code");
                    if(!code.equals("0")){
                        String message=jsonObresult.getString("message");
                        if(mFragment!=null){
                            mFragment.showToast(message);
                        }
                    }
                    Log.v("===dsaaaaa==",PaymentChannelVO.TYPE_ALI_PAY+"===daasaaa2=="+choiceOuterAppId);
                    if(PaymentChannelVO.TYPE_ALI_PAY.equals(choiceOuterAppId) ||PaymentChannelVO.TYPE_WE_CHAT.equals(choiceOuterAppId)){
                        PaymentHelper.getInstance().paymentByChannel(choiceOuterAppId, result,getContext(), false);
                    } else if (PaymentChannelVO.TYPE_DD_YL_YSF.equals(choiceOuterAppId)) {
                        Log.v("===dsaaaaa","result=="+result);
                        JSONObject jsonObject = JSONObject.parseObject(result);
                        JSONObject dataJSON = jsonObject.getJSONObject("data");
                        JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                        String od = paymentMessageJSON.getString("mweb_url");
                        String respReserved = paymentMessageJSON.getString("respReserved");
                        if (AppUtil.isUnionPayInstalled(getContext())) {
                            //webView.loadUrl(od);
                            checkoutYSFOrderPay(respReserved);
                        } else {
                            if(mFragment!=null){
                                mFragment.showToast("请先安装云闪付APP");
                            }
                            //start(H5WebPaymentFragment.getInstance(od));
                        }
                    } else if (PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(choiceOuterAppId)) {
                        JSONObject jsonObject = JSONObject.parseObject(result);
                        JSONObject dataJSON = jsonObject.getJSONObject("data");
                        JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                        String payStatus = paymentMessageJSON.getString("payStatus");
                        String payResult = paymentMessageJSON.getString("payResult");
                        if("PAY_SUCCESS".equals(payStatus)){
                            dismiss();
                            if("PAY_SUCCESS".equals(payStatus)){
                                if(mFragment!=null){
                                    mFragment.showToast(payResult);
                                    mFragment.startWithPop(PaymentResultFragment.newInstance(orderCode, null, orderAmount+"", true, null));

                                }
                            } else {
                                if(mFragment!=null) {
                                    mFragment.showToast(payResult);
                                    mFragment.startWithPop(PaymentResultFragment.newInstance(orderCode, null, orderAmount + "", false, null, null));
                                }
                            }
                        } else {
                            if(mFragment!=null){
                                mFragment.showToast(payResult);
                            }
                        }
                    }
                }, throwable -> {
                        DialogUtil.dismissYJGLoadingDialog();
                });
    }


    private void checkoutYSFOrderPay(String appPayRequest){
        Utils.setPackageName(getContext().getPackageName());
        Intent intent = new Intent(getContext(), MainActivity.class);
        intent.putExtra("orderInfo", appPayRequest);
        //mode 01 测试 00 生产
        intent.putExtra("mode", "00");
        // orderInfo 为 Json 字符串。
        getContext().startActivity(intent);
    }

    public interface OnPaymentListener {
        void onPaymentSuccess();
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
    String version;
    String publicKey;

    private void getEncryption() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getEncryption()
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result != null && result.getData() != null) {
                        version = result.getData().getVersion();
                        publicKey = result.getData().getPublicKey();
                        getItemCateData();
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 提交省钱卡订单
     *
     * @param sessionId
     */
    @SuppressLint("CheckResult")
    public void submitOrder(String sessionId) {
        String positioner = ShareInfo.getInstance().getPositioner();
        Map<String, Object> options = new HashMap<>();
        options.put("activityPlatform", "1");
        options.put("sessionId", sessionId);
        options.put("positioner", positioner);
        options.put("businessType", 32);//省钱卡
        RetrofitClient.getInstance()
                .getNewApiService()
                .submitorderPost(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result != null){
                        if (result.getData() != null) {
                            orderCode = result.getData().getOrderCode();
                            //double orderAmount = result.getData().getOrderAmount();
                            sendPay();
                        }else {
                            mFragment.showToast(result.getMessage());
                        }
                    }else {
                        mFragment.showToast("发起订单失败");
                    }
                }, throwable -> {
                    mFragment.showToast("发起订单失败");
                });
    }
}
