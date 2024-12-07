package cn.walmart.app.order.platform.bean2;

import cn.walmart.app.platform.membercode.mode.PaymentChannelVO;

import java.util.List;

public class PayGatewayListBean {
    private String message;
    private String code;

    private List<PayGatewayList> payGatewayList;
    private List<CommonPayGatewayList> commonPayGatewayList;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Override
    public String toString() {
        return "PayGatewayListBean{" +
                "payGatewayList=" + payGatewayList +
                ", commonPayGatewayList=" + commonPayGatewayList +
                ", message=" + message +
                ", code=" + code +
                '}';
    }

    public void setPayGatewayList(List<PayGatewayList> payGatewayList) {
        this.payGatewayList = payGatewayList;
    }
    public List<PayGatewayList> getPayGatewayList() {
        return payGatewayList;
    }

    public void setCommonPayGatewayList(List<CommonPayGatewayList> commonPayGatewayList) {
        this.commonPayGatewayList = commonPayGatewayList;
    }
    public List<CommonPayGatewayList> getCommonPayGatewayList() {
        return commonPayGatewayList;
    }

    public static class PayGatewayList {

        private long paymentConfigId;
        private String paymentGateway;
        private String paymentThirdparty;
        private String paymentLogoUrl;

        private boolean isChoice;// 是否选中
        private boolean isDisable;// 不可用
        private double payAmount;
        private String promotionMsg;

        //platformId;  1=微信，2=支付宝，3=云闪付， 招行，微信原生，支付宝原生逻辑不变
        private int platformId;

        private String payChannel;

        private String msg;
        private String msgDesc;
        private String msgUrl;
        private int wftGiftCardStatus;
        private double wftGiftCardBalanceTotal;

        public String getMsg() {
            return msg;
        }

        public void setMsg(String msg) {
            this.msg = msg;
        }

        public String getMsgDesc() {
            return msgDesc;
        }

        public void setMsgDesc(String msgDesc) {
            this.msgDesc = msgDesc;
        }

        public String getMsgUrl() {
            return msgUrl;
        }

        public void setMsgUrl(String msgUrl) {
            this.msgUrl = msgUrl;
        }

        public int getWftGiftCardStatus() {
            return wftGiftCardStatus;
        }

        public void setWftGiftCardStatus(int wftGiftCardStatus) {
            this.wftGiftCardStatus = wftGiftCardStatus;
        }

        public double getWftGiftCardBalanceTotal() {
            return wftGiftCardBalanceTotal;
        }

        public void setWftGiftCardBalanceTotal(double wftGiftCardBalanceTotal) {
            this.wftGiftCardBalanceTotal = wftGiftCardBalanceTotal;
        }

        public void setPayChannel(String payChannel) {
            this.payChannel = payChannel;
        }
        public String getPayChannel() {
            return payChannel;
        }

        public void setPlatformId(int platformId) {
            this.platformId = platformId;
        }
        public int getPlatformId() {
            return platformId;
        }

        public void setPromotionMsg(String promotionMsg) {
            this.promotionMsg = promotionMsg;
        }
        public String getPromotionMsg() {
            return promotionMsg;
        }

        @Override
        public String toString() {
            return "PayGatewayList{" +
                    "paymentConfigId=" + paymentConfigId +
                    ", paymentGateway=" + paymentGateway +
                    ", paymentThirdparty='" + paymentThirdparty + '\'' +
                    ", paymentLogoUrl='" + paymentLogoUrl + '\'' +
                    ", isChoice=" + isChoice +
                    ", isDisable=" + isDisable +
                    ", payAmount=" + payAmount +
                    '}';
        }

        public boolean isChoice() {
            return isChoice;
        }

        public void setChoice(boolean choice) {
            isChoice = choice;
        }

        public boolean isDisable() {
            return isDisable;
        }

        public void setDisable(boolean disable) {
            isDisable = disable;
        }

        public void setPaymentConfigId(long paymentConfigId) {
            this.paymentConfigId = paymentConfigId;
        }
        public long getPaymentConfigId() {
            return paymentConfigId;
        }

        public void setPaymentGateway(String paymentGateway) {
            this.paymentGateway = paymentGateway;
        }
        public String getPaymentGateway() {
            return paymentGateway;
        }

        public void setPaymentThirdparty(String paymentThirdparty) {
            this.paymentThirdparty = paymentThirdparty;
        }
        public String getPaymentThirdparty() {
            return paymentThirdparty;
        }

        public void setPaymentLogoUrl(String paymentLogoUrl) {
            this.paymentLogoUrl = paymentLogoUrl;
        }
        public String getPaymentLogoUrl() {
            return paymentLogoUrl;
        }

    }

    public static class CommonPayGatewayList {

        private String payJumpUrl;
        private long paymentConfigId;
        private String paymentGateway;
        private String paymentLogoUrl;
        private String paymentThirdparty;
        private boolean isChoice;// 是否选中
        private String promotionMsg;

        private int platformId;
        private String msg;

        public String getMsg() {
            return msg;
        }

        public void setMsg(String msg) {
            this.msg = msg;
        }

        public void setPlatformId(int platformId) {
            this.platformId = platformId;
        }
        public int getPlatformId() {
            return platformId;
        }

        public void setPromotionMsg(String promotionMsg) {
            this.promotionMsg = promotionMsg;
        }
        public String getPromotionMsg() {
            return promotionMsg;
        }

        public boolean isChoice() {
            return isChoice;
        }

        public void setChoice(boolean choice) {
            isChoice = choice;
        }
        public void setPayJumpUrl(String payJumpUrl) {
            this.payJumpUrl = payJumpUrl;
        }
        public String getPayJumpUrl() {
            return payJumpUrl;
        }

        public void setPaymentConfigId(long paymentConfigId) {
            this.paymentConfigId = paymentConfigId;
        }
        public long getPaymentConfigId() {
            return paymentConfigId;
        }

        public void setPaymentGateway(String paymentGateway) {
            this.paymentGateway = paymentGateway;
        }
        public String getPaymentGateway() {
            return paymentGateway;
        }

        public void setPaymentLogoUrl(String paymentLogoUrl) {
            this.paymentLogoUrl = paymentLogoUrl;
        }
        public String getPaymentLogoUrl() {
            return paymentLogoUrl;
        }

        public void setPaymentThirdparty(String paymentThirdparty) {
            this.paymentThirdparty = paymentThirdparty;
        }
        public String getPaymentThirdparty() {
            return paymentThirdparty;
        }

    }

}