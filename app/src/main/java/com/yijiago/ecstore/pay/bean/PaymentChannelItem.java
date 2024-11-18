package com.yijiago.ecstore.pay.bean;

import com.chad.library.adapter.base.entity.SectionMultiEntity;
import com.yijiago.ecstore.pay.fragment.PaymentFragment;
import com.yijiago.ecstore.pay.model.LiansPaymentChannelVO;
import com.yijiago.ecstore.platform.membercode.mode.PaymentChannelVO;

public class PaymentChannelItem extends SectionMultiEntity<PaymentChannelVO> {

    private int itemType;
    private PaymentChannelVO paymentChannelVO;
    private LiansPaymentChannelVO liansPaymentChannelVO;

    public PaymentChannelItem(boolean isHeader, String header) {
        super(isHeader, header);
    }

    public PaymentChannelItem(PaymentChannelVO paymentChannelVO) {
        super(paymentChannelVO);
        //this.itemType = PaymentFragment.PaymentChannelItemAdapter.ITEM_OUTER;
        this.paymentChannelVO = paymentChannelVO;
    }

    public PaymentChannelItem(LiansPaymentChannelVO liansPaymentChannelVO) {
        super(null);
        //this.itemType = PaymentFragment.PaymentChannelItemAdapter.ITEM_INNER;
        this.liansPaymentChannelVO = liansPaymentChannelVO;
    }

    @Override
    public int getItemType() {
        return itemType;
    }

    public void setItemType(int itemType) {
        this.itemType = itemType;
    }

    public PaymentChannelVO getPaymentChannelVO() {
        return paymentChannelVO;
    }

    public void setPaymentChannelVO(PaymentChannelVO paymentChannelVO) {
        this.paymentChannelVO = paymentChannelVO;
    }

    public LiansPaymentChannelVO getLiansPaymentChannelVO() {
        return liansPaymentChannelVO;
    }

    public void setLiansPaymentChannelVO(LiansPaymentChannelVO liansPaymentChannelVO) {
        this.liansPaymentChannelVO = liansPaymentChannelVO;
    }
}
