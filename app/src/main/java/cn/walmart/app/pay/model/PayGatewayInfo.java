package cn.walmart.app.pay.model;


import android.util.Log;

import cn.walmart.app.order.platform.bean2.PayGatewayListBean;
import cn.walmart.app.platform.membercode.mode.PaymentChannelVO;
import cn.walmart.app.utils.ShareWXHelper;

import java.util.ArrayList;
import java.util.List;

//外部支付方式
public class PayGatewayInfo {

    private static PayGatewayInfo sInstance;

    public static PayGatewayInfo getInstance() {
        if (sInstance == null) {
            synchronized (PayGatewayInfo.class) {
                if (sInstance == null) {
                    sInstance = new PayGatewayInfo();
                }
            }
        }

        return sInstance;
    }

    //isRecharge应该没用了,有用得是!PaymentHelper.getInstance().isRecharge()收银台回调，充值和付款要分开
    public ArrayList<PaymentChannelVO> getPayGatewayList(PayGatewayListBean payGatewayListBean, boolean isRecharge, boolean isPayment) {
        ArrayList paymentChannelOuterItems = new ArrayList<PaymentChannelVO>();
        /*List<PayGatewayListBean.CommonPayGatewayList> commonPayGatewayList = payGatewayListBean.getCommonPayGatewayList();
        for (PayGatewayListBean.CommonPayGatewayList commonPayGatewayItem : commonPayGatewayList) {

            //isRecharge为ture时，是全球购，过滤掉招行
            if ("143".equals(commonPayGatewayItem.getPaymentGateway()) && isRecharge) {
                continue;
            }

            PaymentChannelVO paymentChannelVO = new PaymentChannelVO();
            paymentChannelVO.setApp_id(commonPayGatewayItem.getPaymentGateway());
            paymentChannelVO.setPaymentConfigId(commonPayGatewayItem.getPaymentConfigId());
            paymentChannelVO.setApp_display_name(commonPayGatewayItem.getPaymentThirdparty());
            paymentChannelVO.setImg(commonPayGatewayItem.getPaymentLogoUrl());
            paymentChannelVO.setApp_des(commonPayGatewayItem.getPromotionMsg());
            paymentChannelVO.setPlatformId(commonPayGatewayItem.getPlatformId());
            paymentChannelOuterItems.add(paymentChannelVO);

        }*/

        List<PayGatewayListBean.PayGatewayList> payGatewayList = payGatewayListBean.getPayGatewayList();
        for (PayGatewayListBean.PayGatewayList payGatewayItem : payGatewayList) {

            if ("143".equals(payGatewayItem.getPaymentGateway()) && isRecharge) {
                continue;
            }

            PaymentChannelVO paymentChannelVO = new PaymentChannelVO();
            paymentChannelVO.setApp_id(payGatewayItem.getPaymentGateway());
            paymentChannelVO.setPayChannel(payGatewayItem.getPayChannel());
            paymentChannelVO.setPaymentConfigId(payGatewayItem.getPaymentConfigId());
            paymentChannelVO.setApp_display_name(payGatewayItem.getPaymentThirdparty());
            paymentChannelVO.setImg(payGatewayItem.getPaymentLogoUrl());
            paymentChannelVO.setApp_des(payGatewayItem.getPromotionMsg());
            paymentChannelVO.setPlatformId(payGatewayItem.getPlatformId());
            paymentChannelVO.setMsgDesc(payGatewayItem.getMsgDesc());
            paymentChannelVO.setMsg(payGatewayItem.getMsg());
            paymentChannelVO.setMsgUrl(payGatewayItem.getMsgUrl());
            paymentChannelVO.setWftGiftCardStatus(payGatewayItem.getWftGiftCardStatus());
            paymentChannelVO.setWftGiftCardBalanceTotal(payGatewayItem.getWftGiftCardBalanceTotal());
            paymentChannelOuterItems.add(paymentChannelVO);

        }

        return paymentChannelOuterItems;
    }

    //isRecharge应该没用了,有用得是!PaymentHelper.getInstance().isRecharge()收银台回调，充值和付款要分开
    public ArrayList<PaymentChannelVO> getPayGatewayListNew(List<PayGatewayListBean.PayGatewayList> payGatewayList, boolean isRecharge, boolean isPayment) {
        ArrayList paymentChannelOuterItems = new ArrayList<PaymentChannelVO>();
        for (PayGatewayListBean.PayGatewayList payGatewayItem : payGatewayList) {

            if ("143".equals(payGatewayItem.getPaymentGateway()) && isRecharge) {
                continue;
            }

            PaymentChannelVO paymentChannelVO = new PaymentChannelVO();
            paymentChannelVO.setApp_id(payGatewayItem.getPayChannel());
            paymentChannelVO.setPaymentConfigId(payGatewayItem.getPaymentConfigId());
            paymentChannelVO.setApp_display_name(payGatewayItem.getPaymentThirdparty());
            paymentChannelVO.setImg(payGatewayItem.getPaymentLogoUrl());
            paymentChannelVO.setApp_des(payGatewayItem.getMsg());
            paymentChannelVO.setPlatformId(payGatewayItem.getPlatformId());
            paymentChannelVO.setMsgDesc(payGatewayItem.getMsgDesc());
            paymentChannelVO.setMsgUrl(payGatewayItem.getMsgUrl());
            paymentChannelVO.setMsg(payGatewayItem.getMsg());

            paymentChannelVO.setWftGiftCardStatus(payGatewayItem.getWftGiftCardStatus());
            paymentChannelVO.setWftGiftCardBalanceTotal(payGatewayItem.getWftGiftCardBalanceTotal());
            paymentChannelOuterItems.add(paymentChannelVO);

        }

        return paymentChannelOuterItems;
    }


    //买券去掉银行
    public ArrayList<PaymentChannelVO> getPayGatewayListCoupon(PayGatewayListBean payGatewayListBean, boolean isRecharge) {
        ArrayList paymentChannelOuterItems = new ArrayList<PaymentChannelVO>();

        List<PayGatewayListBean.CommonPayGatewayList> commonPayGatewayList = payGatewayListBean.getCommonPayGatewayList();
        for (PayGatewayListBean.CommonPayGatewayList commonPayGatewayItem : commonPayGatewayList) {

            if ("143".equals(commonPayGatewayItem.getPaymentGateway())) {
                continue;
            }

            PaymentChannelVO paymentChannelVO = new PaymentChannelVO();
            paymentChannelVO.setApp_id(commonPayGatewayItem.getPaymentGateway());
            paymentChannelVO.setPaymentConfigId(commonPayGatewayItem.getPaymentConfigId());
            paymentChannelVO.setApp_display_name(commonPayGatewayItem.getPaymentThirdparty());
            paymentChannelVO.setImg(commonPayGatewayItem.getPaymentLogoUrl());
            paymentChannelVO.setMsg(commonPayGatewayItem.getMsg());
            paymentChannelVO.setPlatformId(commonPayGatewayItem.getPlatformId());
            paymentChannelOuterItems.add(paymentChannelVO);

        }

        List<PayGatewayListBean.PayGatewayList> payGatewayList = payGatewayListBean.getPayGatewayList();
        for (PayGatewayListBean.PayGatewayList payGatewayItem : payGatewayList) {

            if ("143".equals(payGatewayItem.getPaymentGateway())) {
                continue;
            }

            PaymentChannelVO paymentChannelVO = new PaymentChannelVO();
            paymentChannelVO.setApp_id(payGatewayItem.getPaymentGateway());
            paymentChannelVO.setPaymentConfigId(payGatewayItem.getPaymentConfigId());
            paymentChannelVO.setApp_display_name(payGatewayItem.getPaymentThirdparty());
            paymentChannelVO.setImg(payGatewayItem.getPaymentLogoUrl());
            paymentChannelVO.setPlatformId(payGatewayItem.getPlatformId());
            paymentChannelOuterItems.add(paymentChannelVO);
        }

        return paymentChannelOuterItems;
    }

    //申请合伙人去掉银行
    public ArrayList<PaymentChannelVO> getPayGatewayListPartners(PayGatewayListBean payGatewayListBean) {
        ArrayList paymentChannelOuterItems = new ArrayList<PaymentChannelVO>();

        List<PayGatewayListBean.CommonPayGatewayList> commonPayGatewayList = payGatewayListBean.getCommonPayGatewayList();
        for (PayGatewayListBean.CommonPayGatewayList commonPayGatewayItem : commonPayGatewayList) {

            if ("143".equals(commonPayGatewayItem.getPaymentGateway()) || "208".equals(commonPayGatewayItem.getPaymentGateway())) {
                continue;
            }

            PaymentChannelVO paymentChannelVO = new PaymentChannelVO();
            paymentChannelVO.setApp_id(commonPayGatewayItem.getPaymentGateway());
            paymentChannelVO.setPaymentConfigId(commonPayGatewayItem.getPaymentConfigId());
            paymentChannelVO.setApp_display_name(commonPayGatewayItem.getPaymentThirdparty());
            paymentChannelVO.setImg(commonPayGatewayItem.getPaymentLogoUrl());
            paymentChannelVO.setPlatformId(commonPayGatewayItem.getPlatformId());
            paymentChannelOuterItems.add(paymentChannelVO);

        }

        List<PayGatewayListBean.PayGatewayList> payGatewayList = payGatewayListBean.getPayGatewayList();
        for (PayGatewayListBean.PayGatewayList payGatewayItem : payGatewayList) {

            if ("143".equals(payGatewayItem.getPaymentGateway()) || "208".equals(payGatewayItem.getPaymentGateway())) {
                continue;
            }

            PaymentChannelVO paymentChannelVO = new PaymentChannelVO();
            paymentChannelVO.setApp_id(payGatewayItem.getPaymentGateway());
            paymentChannelVO.setPaymentConfigId(payGatewayItem.getPaymentConfigId());
            paymentChannelVO.setApp_display_name(payGatewayItem.getPaymentThirdparty());
            paymentChannelVO.setImg(payGatewayItem.getPaymentLogoUrl());
            paymentChannelVO.setPlatformId(payGatewayItem.getPlatformId());
            paymentChannelOuterItems.add(paymentChannelVO);

        }

        return paymentChannelOuterItems;
    }

}
