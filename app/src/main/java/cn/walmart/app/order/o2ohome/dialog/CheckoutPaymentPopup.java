package cn.walmart.app.order.o2ohome.dialog;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.webkit.WebView;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chinapay.mobilepayment.activity.MainActivity;
import com.chinapay.mobilepayment.utils.Utils;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.event.PayEvent;
import cn.walmart.app.order.platform.bean2.PayGatewayListBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.pay.PaymentHelper;
import cn.walmart.app.pay.dialog.PayPassDialog;
import cn.walmart.app.pay.dialog.PayPassView;
import cn.walmart.app.pay.model.PayGatewayInfo;
import cn.walmart.app.platform.membercode.mode.PaymentChannelVO;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

public class CheckoutPaymentPopup extends BasePopupWindow {

    RechargeChannelItemAdapter mRechargeChannelItemAdapter;

    OnPaymentListener onPaymentListener;

    BaseFragment mFragment;

    double orderAmount;

    View.OnClickListener onClickListener = v -> {
        switch (v.getId()) {
            case R.id.iv_close:

                dismiss();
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

    public CheckoutPaymentPopup(Context context, WalmartCheckoutBean walmartCheckoutBean, BaseFragment fragment, double orderAmount) {
        super(context);
        mFragment = fragment;
        this.orderAmount = orderAmount;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);

        this.setOnBeforeShowCallback((contentView, anchorView, hasShowAnimate) -> {
            if (!EventBus.getDefault().isRegistered(CheckoutPaymentPopup.this)) {
                EventBus.getDefault().register(CheckoutPaymentPopup.this);
            }
            return true;
        });
        this.setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss() {
                EventBus.getDefault().unregister(CheckoutPaymentPopup.this);
            }
        });

        initViews(walmartCheckoutBean);
    }

    public void setOnPaymentListener(OnPaymentListener onPaymentListener) {
        this.onPaymentListener = onPaymentListener;
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_payment_checkout);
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

        RecyclerView mRechargeChannelRV = findViewById(R.id.rv_channel_list);
        mRechargeChannelItemAdapter = new RechargeChannelItemAdapter(null);
        mRechargeChannelRV = findViewById(R.id.rv_channel_list);
        mRechargeChannelRV.setAdapter(mRechargeChannelItemAdapter);

        List<PayGatewayListBean.PayGatewayList> payGatewayList = walmartCheckoutBean.getPayGatewayList();
        setPaymentChannelVOList(PayGatewayInfo.getInstance().getPayGatewayListNew(payGatewayList, false, false));

    }

    public void setPaymentChannelVOList(List<PaymentChannelVO> paymentChannelVOList) {
        if (paymentChannelVOList == null) {
            return;
        }
        mRechargeChannelItemAdapter.setNewData(paymentChannelVOList);
    }



    public class RechargeChannelItemAdapter extends BaseQuickAdapter<PaymentChannelVO, BaseViewHolderExt> {
        private PaymentChannelVO choiceOuterChannel;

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
                    if(wftGiftCardBalanceTotal >= orderAmount){
                        cb_item_choice.setEnabled(true);
                        cb_item_choice.setClickable(true);
                    } else {
                        cb_item_choice.setEnabled(false);
                        cb_item_choice.setClickable(false);
                    }
                    helper.setText(R.id.tv_gift_card_tips, "当前可用余额（¥"+wftGiftCardBalanceTotal+"）");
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
                    .setOnCheckedChangeListener(R.id.cb_item_choice, (buttonView, isChecked) -> {
                        if (isChecked) {
                            final List<PaymentChannelVO> data = getData();
                            for (PaymentChannelVO channelItem : data) {
                                channelItem.setChoice(false);
                            }
                            item.setChoice(true);
                            choiceOuterChannel = item;
                            notifyDataSetChanged();
                        } else {
                            // 如果是当前选中的CheckBox，则不允许取消选中
                            if (item.equals(choiceOuterChannel)) {
                                cb_item_choice.setChecked(true); // 重新设置为选中状态
                            }
                        }
                    });
        }

        public PaymentChannelVO getChoiceOuterChannel() {
            return choiceOuterChannel;
        }

        public void setChoiceOuterChannelCancel() {
            choiceOuterChannel = null;
        }
    }

    public interface OnPaymentListener {
        void onPaymentSuccess();
    }

}
