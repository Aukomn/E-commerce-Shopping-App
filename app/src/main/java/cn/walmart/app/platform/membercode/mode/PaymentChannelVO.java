package cn.walmart.app.platform.membercode.mode;

import android.util.Log;

import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Arrays;

public class PaymentChannelVO {

    //支付方式
    public static final String TYPE_ALI_PAY = "alipay"; //支付宝
    public static final String TYPE_WE_CHAT = "wxpay"; //微信支付
    public static final String TYPE_WFT_GIFT_CARD = "WFT_GIFT_CARD"; //沃尔玛购物卡
    public static final String TYPE_UNION_PAY = "wapupacp"; //银联
    public static final String TYPE_CMB_PAY = "143"; //招行一卡通
    public static final String TYPE_ICBC_PAY = "144"; //工行
    public static final String TYPE_CCB_PAY = "145"; //建行
    public static final String TYPE_CZ_YL_ALI_PAY = "207"; //充值-银联-支付宝
    public static final String TYPE_CZ_YL_WE_CHAT = "206"; //充值-银联-微信
    public static final String TYPE_CZ_YL_YSF = "208"; //充值-银联-云闪付
    public static final String TYPE_DD_YL_ALI_PAY = "203"; //订单-银联-支付宝
    public static final String TYPE_DD_YL_WE_CHAT = "202"; //订单-银联-微信
    public static final String TYPE_DD_YL_YSF = "UNION_CHINA_PAY_UP"; //订单-银联-云闪付
    public static final String TYPE_KJ_YL_ALI_PAY = "303"; //跨境-银联-支付宝
    public static final String TYPE_KJ_YL_WE_CHAT = "302"; //跨境-银联-微信
    public static final String TYPE_KJ_YL_YSF = "304"; //跨境-银联-云闪付

    public static final String TYPE_BFZ_YL_ALI_PAY = "211"; //不分账-银联-支付宝
    public static final String TYPE_BFZ_YL_WE_CHAT = "210"; //不分账-银联-微信
    public static final String TYPE_BFZ_YL_YSF = "212"; //不分账-银联-云闪付
    public static final String TYPE_BFZ_HLB_ZFB = "213"; //不分账-合利宝-支付宝
    public static final String TYPE_BFZ_HLB_WX = "214"; //不分账-合利宝-微信

    public static final String TYPE_DEPOSIT = "deposit"; //预付款

    @StringDef({
            PaymentChannelVO.TYPE_ALI_PAY,
            PaymentChannelVO.TYPE_WE_CHAT,
            PaymentChannelVO.TYPE_CMB_PAY,
            PaymentChannelVO.TYPE_ICBC_PAY,
            PaymentChannelVO.TYPE_CCB_PAY})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Channel {

    }

    private boolean isChoice;// 是否选中
    private boolean isDisable;// 不可用
    private double payAmount;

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

    public double getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(double payAmount) {
        this.payAmount = payAmount;
    }

    public boolean isStorePayDisable() {
        return payAmount <= 0 || isDisable;
    }

    /**
     * app_name : 支付宝支付手机APP支付
     * app_staus : 开启
     * app_version : 1.0
     * app_id : alipayApp
     * app_rpc_id : alipayApp
     * app_class : ectools_payment_plugin_alipayApp
     * app_des : &nbsp;
     * app_pay_type :
     * app_display_name : 支付宝
     * app_pay_brief : null
     * app_order_by : 1
     * app_info : 支付宝（中国）网络技术有限公司是国内领先的独立第三方支付平台，由阿里巴巴集团创办。支付宝致力于为中国电子商务提供“简单、安全、快速”的在线支付解决方案。
     * <a target="_blank" href="https://www.alipay.com/static/utoj/utojindex.htm">如何使用支付宝支付？</a>
     * support_cur :
     * pay_fee : 0
     * supportCurrency : {"CNY":"01"}
     * platform : isapp
     * img : https://dev.yijiago.com/app/ectools/statics/images/alipayApp.gif
     */

    private String app_name;
    private String app_staus;
    private String app_version;
    private String app_id;
    private String app_rpc_id;
    private String app_class;
    private String app_des;
    private String app_pay_type;
    private String app_display_name;
    private Object app_pay_brief;
    private String app_order_by;
    private String app_info;
    private String support_cur;
    private double pay_fee;
    private SupportCurrencyBean supportCurrency;
    private String platform;
    private String img;
    private long paymentConfigId;
    private int paymentGateway;
    private String payChannel;
    private int platformId;

    private String msgDesc;
    private String msgUrl;
    private int wftGiftCardStatus=-1;
    private double wftGiftCardBalanceTotal;
    private String msg;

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

    public String getPayChannel() {
        return payChannel;
    }

    public void setPayChannel(String payChannel) {
        this.payChannel = payChannel;
    }

    public void setPlatformId(int platformId) {
        this.platformId = platformId;
    }
    public int getPlatformId() {
        return platformId;
    }

    public void setPaymentGateway(int paymentGateway) {
        this.paymentGateway = paymentGateway;
    }
    public int getPaymentGateway() {
        return paymentGateway;
    }

    public long getPaymentConfigId() {
        return paymentConfigId;
    }

    public void setPaymentConfigId(long paymentConfigId) {
        this.paymentConfigId = paymentConfigId;
    }

    public String getApp_name() {
        return app_name;
    }

    public void setApp_name(String app_name) {
        this.app_name = app_name;
    }

    public String getApp_staus() {
        return app_staus;
    }

    public void setApp_staus(String app_staus) {
        this.app_staus = app_staus;
    }

    public String getApp_version() {
        return app_version;
    }

    public void setApp_version(String app_version) {
        this.app_version = app_version;
    }

    public String getApp_id() {
        return app_id;
    }

    public void setApp_id(String app_id) {
        this.app_id = app_id;
    }

    public String getApp_rpc_id() {
        return app_rpc_id;
    }

    public void setApp_rpc_id(String app_rpc_id) {
        this.app_rpc_id = app_rpc_id;
    }

    public String getApp_class() {
        return app_class;
    }

    public void setApp_class(String app_class) {
        this.app_class = app_class;
    }

    public String getApp_des() {
        if (app_des != null) {
            app_des = app_des.replace("&nbsp;", "");
        }
        return app_des;
    }

    public void setApp_des(String app_des) {
        this.app_des = app_des;
    }

    public String getApp_pay_type() {
        return app_pay_type;
    }

    public void setApp_pay_type(String app_pay_type) {
        this.app_pay_type = app_pay_type;
    }

    public String getApp_display_name() {
        return app_display_name;
    }

    public void setApp_display_name(String app_display_name) {
        this.app_display_name = app_display_name;
    }

    public Object getApp_pay_brief() {
        return app_pay_brief;
    }

    public void setApp_pay_brief(Object app_pay_brief) {
        this.app_pay_brief = app_pay_brief;
    }

    public String getApp_order_by() {
        return app_order_by;
    }

    public void setApp_order_by(String app_order_by) {
        this.app_order_by = app_order_by;
    }

    public String getApp_info() {
        return app_info;
    }

    public void setApp_info(String app_info) {
        this.app_info = app_info;
    }

    public String getSupport_cur() {
        return support_cur;
    }

    public void setSupport_cur(String support_cur) {
        this.support_cur = support_cur;
    }

    public double getPay_fee() {
        return pay_fee;
    }

    public void setPay_fee(double pay_fee) {
        this.pay_fee = pay_fee;
    }

    public SupportCurrencyBean getSupportCurrency() {
        return supportCurrency;
    }

    public void setSupportCurrency(SupportCurrencyBean supportCurrency) {
        this.supportCurrency = supportCurrency;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public static class SupportCurrencyBean {
        /**
         * CNY : 01
         */

        private String CNY;

        public String getCNY() {
            return CNY;
        }

        public void setCNY(String CNY) {
            this.CNY = CNY;
        }
    }
}
