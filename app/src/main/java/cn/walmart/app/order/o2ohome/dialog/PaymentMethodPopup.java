package cn.walmart.app.order.o2ohome.dialog;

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
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chinapay.mobilepayment.activity.MainActivity;
import com.chinapay.mobilepayment.utils.Utils;
import com.chinaums.pppay.unify.UnifyPayPlugin;
import com.chinaums.pppay.unify.UnifyPayRequest;
import com.gnete.upbc.cashier.GnetePayChannel;
import com.gnete.upbc.cashier.GnetePayConfig;
import com.gnete.upbc.cashier.GnetePayPlugin;
import com.gnete.upbc.cashier.GnetePayRequest;
import com.helipay.sdk.minipay.api.MNApi;
import com.helipay.sdk.minipay.api.MNApiFailModel;
import com.helipay.sdk.minipay.api.MNApiSuccessModel;
import com.helipay.sdk.minipay.api.MNCallbackInterface;
import com.helipay.sdk.minipay.api.MNRequestParams;
import com.helipay.zsppay_lib.IPayListener;
import com.helipay.zsppay_lib.ZSPPayApi;
import com.helipay.zsppay_lib.ZSP_Param;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.event.PayEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.order.o2ohome.fragment.HomeCheckoutFragment;
import cn.walmart.app.order.platform.bean2.PayGatewayListBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.pay.PaymentHelper;
import cn.walmart.app.pay.bean.PayFailResult;
import cn.walmart.app.pay.bean.PromotionMsgBean;
import cn.walmart.app.pay.dialog.PayPassDialog;
import cn.walmart.app.pay.dialog.PayPassView;
import cn.walmart.app.pay.fragment.PaymentResultFragment;
import cn.walmart.app.pay.model.PayGatewayInfo;
import cn.walmart.app.platform.membercode.mode.PaymentChannelVO;
import cn.walmart.app.popup.PaymentTipsPopup;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.JsonHelper;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.RSAEncryption;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.StateButton;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

public class PaymentMethodPopup extends BasePopupWindow {

    TextView mImmediatelyPaymentBtn;

    TextView mPaymentAmountTV;

    RechargeChannelItemAdapter mRechargeChannelItemAdapter;

    PaymentChannelVO choiceChannel;

    OnPaymentListener onPaymentListener;

    //添加一个隐藏webview来通过链接打开支付宝
    WebView webView;
    BaseFragment mFragment;

    //待支付金额
    double amount;
    //待支付订单号
    String orderCode;
    boolean mIsRecharge;

    ///最后的点击时间
    private long mLastTouchTime = 0;

    String orderAmount;

    String paymentChecked;
    String failMessage;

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
                if(PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(mRechargeChannelItemAdapter.getChoiceOuterChannel().getApp_id())){
                    payDialog();
                    return;
                }
                getItemCateData();
                break;
        }
    };

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayEvent(PayEvent event) {
        final int eventType = event.getType();
        switch (eventType) {
            case PayEvent.TYPE_PAY_SUCCESS:
                dismiss();
                if (onPaymentListener != null) {
                    onPaymentListener.onPaymentSuccess();
                }
                ToastUtil.alert(getContext(), "支付成功");
                break;
            case PayEvent.TYPE_PAY_FAIL:

                ToastUtil.alert(getContext(), "支付失败");
                break;
            case PayEvent.TYPE_PAY_CANCEL:

                ToastUtil.alert(getContext(), "支付取消");
                break;
        }
    }

    public PaymentMethodPopup(Context context, WalmartCheckoutBean walmartCheckoutBean, BaseFragment fragment, String orderCode, String orderAmount, String paymentChecked, String failMessage) {
        super(context);
        mFragment = fragment;
        this.orderCode = orderCode;
        this.orderAmount = orderAmount;
        this.failMessage = failMessage;
        this.paymentChecked = paymentChecked;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);

        this.setOnBeforeShowCallback((contentView, anchorView, hasShowAnimate) -> {
            if (!EventBus.getDefault().isRegistered(PaymentMethodPopup.this)) {
                EventBus.getDefault().register(PaymentMethodPopup.this);
            }
            return true;
        });
        this.setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss() {
                EventBus.getDefault().unregister(PaymentMethodPopup.this);
            }
        });

        initViews(walmartCheckoutBean);
    }

    public void setOnPaymentListener(OnPaymentListener onPaymentListener) {
        this.onPaymentListener = onPaymentListener;
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_payment_method);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
    }

    private void initViews(WalmartCheckoutBean walmartCheckoutBean) {

        findViewById(R.id.iv_close).setOnClickListener(onClickListener);

        mPaymentAmountTV = findViewById(R.id.tv_payment_money);
        mPaymentAmountTV.setText("¥"+orderAmount);
        RecyclerView mRechargeChannelRV = findViewById(R.id.rv_channel_list);
        mRechargeChannelItemAdapter = new RechargeChannelItemAdapter(null);
        mRechargeChannelRV = findViewById(R.id.rv_channel_list);
        mRechargeChannelRV.setAdapter(mRechargeChannelItemAdapter);

        mImmediatelyPaymentBtn = findViewById(R.id.btn_immediately_payment);
        mImmediatelyPaymentBtn.setOnClickListener(onClickListener);
        if(walmartCheckoutBean!=null){
            List<PayGatewayListBean.PayGatewayList> payGatewayList = walmartCheckoutBean.getPayGatewayList();
            setPaymentChannelVOList(PayGatewayInfo.getInstance().getPayGatewayListNew(payGatewayList, false, false));
        }else {
            getPayGatewayNew("0",orderCode,"1");
        }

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

    int checkedPossion = 0;
    public void setPaymentChannelVOList(List<PaymentChannelVO> paymentChannelVOList) {
        if (paymentChannelVOList == null) {
            return;
        }
        for (int i = 0; i < paymentChannelVOList.size(); i++) {
            if(paymentChecked != null){
                if(paymentChecked.equals(paymentChannelVOList.get(i).getApp_id())){
                    checkedPossion = i;
                }
            }
        }
        mRechargeChannelItemAdapter.setPossion(checkedPossion);
        mRechargeChannelItemAdapter.setNewData(paymentChannelVOList);
    }



    public class RechargeChannelItemAdapter extends BaseQuickAdapter<PaymentChannelVO, BaseViewHolderExt> {
        private PaymentChannelVO choiceOuterChannel;
        public int possion=0;

        public void setPossion(int checkedPossion){
            possion = checkedPossion;
        }

        public RechargeChannelItemAdapter(@Nullable List<PaymentChannelVO> data) {
            super(R.layout.popup_recharge_channel_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PaymentChannelVO item) {
            Log.v("daasaaa","2=="+item.getApp_display_name());
            CheckBox cb_item_choice = helper.getView(R.id.cb_item_choice);
            if(PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(item.getApp_id())){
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
                    .setText(R.id.tv_promotion_msg, item.getApp_des())
                    .setGone(R.id.tv_promotion_msg, !TextUtils.isEmpty(item.getApp_des()))
                    .setGone(R.id.tv_gift_card_tips, PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(item.getApp_id()))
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
        mFragment.showLoading();
        Map<String, Object> options = new HashMap<>();
        final PaymentChannelVO choiceOuterChannel = mRechargeChannelItemAdapter.getChoiceOuterChannel();
        if (choiceOuterChannel != null) {
            long paymentConfigId = choiceOuterChannel.getPaymentConfigId();
            //options.put("paymentConfigId", "24100814354639");
            options.put("paymentConfigId", paymentConfigId);
            choiceOuterAppId = choiceOuterChannel.getApp_id();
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
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    Log.v("===dsaaaaa==",PaymentChannelVO.TYPE_ALI_PAY+"===daasaaa2=="+choiceOuterAppId);
                    if(PaymentChannelVO.TYPE_ALI_PAY.equals(choiceOuterAppId) ||PaymentChannelVO.TYPE_WE_CHAT.equals(choiceOuterAppId)){
                        PaymentHelper.getInstance().paymentByChannel(choiceOuterAppId, result, mFragment.getActivity(), false);
                    } else if (PaymentChannelVO.TYPE_DD_YL_YSF.equals(choiceOuterAppId)) {
                        Log.v("dsaaaaa","result=="+result);
                        JSONObject jsonObject = JSONObject.parseObject(result);
                        JSONObject dataJSON = jsonObject.getJSONObject("data");
                        JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                        String od = paymentMessageJSON.getString("mweb_url");
                        String respReserved = paymentMessageJSON.getString("respReserved");
                        if (AppUtil.isUnionPayInstalled(getContext())) {
                            //webView.loadUrl(od);
                            checkoutYSFOrderPay(respReserved);
                        } else {
                            mFragment.showToast("请先安装云闪付APP");
                            //start(H5WebPaymentFragment.getInstance(od));
                        }
                    } else if (PaymentChannelVO.TYPE_WFT_GIFT_CARD.equals(choiceOuterAppId)) {
                        JSONObject jsonObject = JSONObject.parseObject(result);
                        JSONObject dataJSON = jsonObject.getJSONObject("data");
                        String payStatus = "";
                        String payResult = "";
                        if(dataJSON != null){
                            JSONObject paymentMessageJSON = dataJSON.getJSONObject("paymentMessage");
                            payStatus = paymentMessageJSON.getString("payStatus");
                            payResult = paymentMessageJSON.getString("payResult");
                        }
                        String message = jsonObject.getString("message");
                        if("PAY_SUCCESS".equals(payStatus)){
                            dismiss();
                            if (onPaymentListener != null) {
                                onPaymentListener.onPaymentSuccess();
                            }
                        } else {
                            mFragment.showToast(message);
                        }
                    }
                }, throwable -> {
                    mFragment.hideLoading();
                });
    }

    private void checkoutYSFOrderPay(String appPayRequest){
        Utils.setPackageName(getContext().getPackageName());
        Intent intent = new Intent(getContext(), MainActivity.class);
        intent.putExtra("orderInfo", appPayRequest);
        //mode 01 测试 00 生产
        intent.putExtra("mode", "00");
        // orderInfo 为 Json 字符串。
        mFragment.startActivity(intent);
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
                    //getItemCateData();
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

}
