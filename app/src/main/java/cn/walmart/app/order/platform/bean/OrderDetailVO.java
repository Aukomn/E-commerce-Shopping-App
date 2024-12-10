package cn.walmart.app.order.platform.bean;

import android.text.TextUtils;

import androidx.annotation.DrawableRes;

import cn.walmart.app.R;
import cn.walmart.app.pay.bean.OrderVO;
import cn.walmart.app.platform.goods.model.ShopType;

import java.util.List;

/**
 * 服务端数据结构混乱，根据需要从对应实体中获取数据
 */
public class OrderDetailVO {

    private OrderVO tradeInfo;
    private String judge_status;
    private AfterResultBean afterresult;
    private InfoBean info;
    private int restnum;
    private OrderVO trade;
    private boolean logi;
    private String userId;
    private ZiTiVO ziti;
    private OverseaAuthVO oversea_infos;
    private List<String> reason;

    /**
     * @return 统一处理（数据结构太混乱）
     */
    public OrderVO getTrade() {
        if (afterresult != null && trade != null) {
            trade.setAftersales_bn(afterresult.getAftersales_bn());
            trade.setAftersales_num(afterresult.getAftersales_num());
        }
        if (info != null && info.getTrade() != null) {
            trade.setShop_type(info.getTrade().getShop_type());
            trade.setRestnum(restnum);
            trade.setCreated_time(info.getTrade().getCreated_time());
            trade.setCancel_time(info.getTrade().getCancel_time());
            trade.setConsign_time(info.getTrade().getConsign_time());
            trade.setEnd_time(info.getTrade().getEnd_time());
            trade.setPay_time(info.getTrade().getPay_time());
            trade.setIs_paybill(Math.max(trade.getIs_paybill(), info.getTrade().getIs_paybill()));
            trade.setIs_ziti(trade.getIs_ziti());
            trade.setIs_sup(trade.getIs_sup());
            trade.setNational_ornot(Math.max(trade.getNational_ornot(), info.getTrade().getNational_ornot()));
            trade.setIs_shopping(Math.max(trade.getIs_shopping(), info.getTrade().getIs_shopping()));
            trade.setOverdue_time(tradeInfo.isOverdue_time());
            trade.setIs_ser(Math.max(info.getTrade().getIs_ser(), tradeInfo.getIs_ser()));
        }
        return trade;
    }

    public List<String> getReason() {
        return reason;
    }

    public void setReason(List<String> reason) {
        this.reason = reason;
    }

    public void setTrade(OrderVO trade) {
        this.trade = trade;
    }

    public int getRestnum() {
        return restnum;
    }

    public void setRestnum(int restnum) {
        this.restnum = restnum;
    }

    public AfterResultBean getAfterresult() {
        return afterresult;
    }

    public void setAfterresult(AfterResultBean afterresult) {
        this.afterresult = afterresult;
    }

    public OrderVO getTradeInfo() {
        return tradeInfo;
    }

    public void setTradeInfo(OrderVO tradeInfo) {
        this.tradeInfo = tradeInfo;
    }

    public InfoBean getInfo() {
        return info;
    }

    public void setInfo(InfoBean info) {
        this.info = info;
    }

    public ZiTiVO getZiti() {
        return ziti;
    }

    public void setZiti(ZiTiVO ziti) {
        this.ziti = ziti;
    }

    public OverseaAuthVO getOversea_infos() {
        return oversea_infos;
    }

    public void setOversea_infos(OverseaAuthVO oversea_infos) {
        this.oversea_infos = oversea_infos;
    }

    public static class InfoBean {
        private TradeBean trade;

        public TradeBean getTrade() {
            return trade;
        }

        public void setTrade(TradeBean trade) {
            this.trade = trade;
        }

        public static class TradeBean {

            /**
             * @return 订单总金额
             */
            public double getTotalAmount() {
                return payment + smalldeposit + u_voucher + used_generalcard_paymoney + used_point_paymoney;
            }

            /**
             * @return 营业时间
             */
            public String getBusinessHours() {
                if (!TextUtils.isEmpty(operate_time_range)) {
                    return operate_time_range;
                }
                return String.format("%s-%s", operate_start_time, operate_end_time);
            }

            @DrawableRes
            public int getShopLabelImageRes() {
//                if (is_paybill == 1) {
//                    return R.mipmap.ic_label_pay_bill;
//                } else if (is_ser == 1) {
//                    return R.mipmap.ic_label_arrive_shop;
//                } else if (ShopType.TYPE_MARKET.equals(getShop_type())) {
//                    if (is_ziti == 1) {
//                        return R.mipmap.ic_label_markets_pickup;
//                    } else {
//                        return R.mipmap.ic_label_markets;
//                    }
//                } else if (ShopType.TYPE_OVERSEAS.equals(getShop_type()) && getNational_ornot() == 1) {
//                    return R.mipmap.ic_label_overseas;
//                } else if (ShopType.TYPE_SELF.equals(getShop_type()) && getNational_ornot() != 1) {
//                    return R.mipmap.ic_label_self_run;
//                } else {
                    return 0;
//                }
            }

            /**
             * tid : 2004210114503400
             * shop_id : 1
             * user_id : 123400
             * dlytmpl_id : 4
             * ziti_addr :
             * status : TRADE_CLOSED_BY_SYSTEM
             * cancel_reason : 订单未在下单60分钟内完成支付,被系统自动关闭。
             * pay_type : online
             * payment : 31.300
             * total_fee : 24.300
             * post_fee : 7.000
             * payed_fee : 0.000
             * seller_rate : 0
             * receiver_name : 测试
             * created_time : 1587402885
             * pay_time : null
             * consign_time : null
             * end_time : 1587406861
             * modified_time : 1587406861
             * timeout_action_time : null
             * send_time : null
             * receiver_state : 黑龙江省
             * receiver_city : 佳木斯市
             * receiver_district : 桦南县
             * receiver_address : 圣诞节老规矩
             * receiver_zip : null
             * receiver_mobile : 15893244328
             * receiver_phone : null
             * title : 订单明细介绍
             * discount_fee : 0.000
             * consume_point_fee : 0
             * buyer_message : null
             * need_invoice : 0
             * invoice_name : null
             * invoice_type : notuse
             * invoice_main :
             * adjust_fee : 0.000
             * trade_from : app
             * itemnum : 2
             * shop_flag : null
             * shop_memo : null
             * buyer_area : 230000/230800/230822
             * area_id : null
             * step_trade_status : null
             * step_paid_fee : null
             * shipping_type : express
             * obtain_point_fee : 11
             * trade_memo :
             * buyer_rate : 0
             * is_part_consign : 0
             * real_point_fee : null
             * ip : 172.16.15.2
             * anony : 0
             * is_clearing : 0
             * disabled : 0
             * ziti_memo : null
             * leehe_status : 0
             * postal_articles_tax : 0.000
             * u_voucher : 0.000
             * shop_discount_fee : 0.000
             * admin_discount_fee : 0.000
             * shop_coupon_fee : 0.000
             * admin_coupon_fee : 0.000
             * shop_voucher_fee : 0.000
             * admin_voucher_fee : 0.000
             * invoice_detail : null
             * identy_id : 0
             * leehe_time : null
             * oversea : 0
             * sys_point : 0
             * contain_tax : 0.000
             * receiver_street : null
             * is_ser : 0
             * smalldeposit : 0.000
             * invalid : 0
             * is_paybill : 0
             * alipay_rate : 0.1
             * wxpay_rate : 0.1
             * unionpay_rate : 0.1
             * redeposit_rate : 0.1
             * smalldeposit_rate : 0.1
             * delivery_time : null
             * delivery_status : null
             * is_sup : 0
             * receiver_lng : null
             * receiver_lat : null
             * customs_status : normal
             * ziti_code :
             * is_ziti : 0
             * pickup_code :
             * is_preshell : 0
             * cancel_time : 1587406485
             * coupon : 0
             * voucher : 0
             * bankruptcy : 31.3
             * refund : 31.3
             * lastcard : 0
             * shop_name : 联盛网上超市
             * shop_type : self
             * national_ornot : 0
             * shop_mobile : 15879232917
             * shop_addr : 江西省九江市浔阳区浔阳东路57号
             * shop_latitude : null
             * shop_longitude : null
             * operate_start_time : 9:00
             * operate_end_time : 20:00
             * phone : [""]
             */

            private String tid;
            private String shop_id;
            private String user_id;
            private int dlytmpl_id;
            private String ziti_addr;
            private String status;
            private String cancel_reason;
            private String pay_type;
            private double payment;
            private String total_fee;
            private String post_fee;
            private String payed_fee;
            private int seller_rate;
            private String receiver_name;
            private int created_time;
            private long pay_time;
            private long consign_time;
            private long end_time;
            private long modified_time;
            private Object timeout_action_time;
            private Object send_time;
            private String receiver_state;
            private String receiver_city;
            private String receiver_district;
            private String receiver_address;
            private Object receiver_zip;
            private String receiver_mobile;
            private Object receiver_phone;
            private String title;
            private String discount_fee;
            private int consume_point_fee;
            private Object buyer_message;
            private int need_invoice;
            private Object invoice_name;
            private String invoice_type;
            private String invoice_main;
            private String adjust_fee;
            private String trade_from;
            private int itemnum;
            private Object shop_flag;
            private Object shop_memo;
            private String buyer_area;
            private Object area_id;
            private Object step_trade_status;
            private Object step_paid_fee;
            private String shipping_type;
            private int obtain_point_fee;
            private String trade_memo;
            private int buyer_rate;
            private int is_part_consign;
            private Object real_point_fee;
            private String ip;
            private double shop_latitude;
            private double shop_longitude;
            private int anony;
            private int is_clearing;
            private int disabled;
            private Object ziti_memo;
            private String leehe_status;
            private String postal_articles_tax;
            private double u_voucher;
            private String shop_discount_fee;
            private String admin_discount_fee;
            private String shop_coupon_fee;
            private double admin_coupon_fee;
            private String shop_voucher_fee;
            private String admin_voucher_fee;
            private Object invoice_detail;
            private int identy_id;
            private Object leehe_time;
            private String oversea;
            private int sys_point;
            private String contain_tax;
            private Object receiver_street;
            private int is_ser;
            private double smalldeposit;
            private double used_generalcard_paymoney;
            private double used_point_paymoney;

            private int invalid;
            private int is_paybill;
            private String alipay_rate;
            private String wxpay_rate;
            private String unionpay_rate;
            private String redeposit_rate;
            private String smalldeposit_rate;
            private Object delivery_time;
            private Object delivery_status;
            private int is_sup;
            private Object receiver_lng;
            private Object receiver_lat;
            private String customs_status;
            private String ziti_code;
            private int is_ziti;
            private String pickup_code;
            private int is_preshell;
            private long cancel_time;
            private int coupon;
            private int voucher;
            private double bankruptcy;
            private double refund;
            private double lastcard;
            private String shop_name;
            private String shop_type;
            private int national_ornot;
            private String shop_mobile;
            private String shop_addr;
            private String operate_start_time;
            private String operate_end_time;
            private String operate_time_range;
            private List<String> phone;

            private String ticket;
            private int ticket_status;
            private int is_shopping;

            public int getIs_shopping() {
                return is_shopping;
            }

            public void setIs_shopping(int is_shopping) {
                this.is_shopping = is_shopping;
            }

            public String getOperate_time_range() {
                return operate_time_range;
            }

            public void setOperate_time_range(String operate_time_range) {
                this.operate_time_range = operate_time_range;
            }

            public String getTicket() {
                return ticket;
            }

            public void setTicket(String ticket) {
                this.ticket = ticket;
            }

            public int getTicket_status() {
                return ticket_status;
            }

            public void setTicket_status(int ticket_status) {
                this.ticket_status = ticket_status;
            }

            public String getTid() {
                return tid;
            }

            public void setTid(String tid) {
                this.tid = tid;
            }

            public String getShop_id() {
                return shop_id;
            }

            public void setShop_id(String shop_id) {
                this.shop_id = shop_id;
            }

            public String getUser_id() {
                return user_id;
            }

            public void setUser_id(String user_id) {
                this.user_id = user_id;
            }

            public int getDlytmpl_id() {
                return dlytmpl_id;
            }

            public void setDlytmpl_id(int dlytmpl_id) {
                this.dlytmpl_id = dlytmpl_id;
            }

            public String getZiti_addr() {
                return ziti_addr;
            }

            public void setZiti_addr(String ziti_addr) {
                this.ziti_addr = ziti_addr;
            }

            public String getStatus() {
                return status;
            }

            public void setStatus(String status) {
                this.status = status;
            }

            public String getCancel_reason() {
                return cancel_reason;
            }

            public void setCancel_reason(String cancel_reason) {
                this.cancel_reason = cancel_reason;
            }

            public void setUsed_generalcard_paymoney(double used_generalcard_paymoney) {
                this.used_generalcard_paymoney = used_generalcard_paymoney;
            }

            public double getUsed_generalcard_paymoney() {
                return used_generalcard_paymoney;
            }

            public void setUsed_point_paymoney(double used_point_paymoney) {
                this.used_point_paymoney = used_point_paymoney;
            }

            public double getUsed_point_paymoney() {
                return used_point_paymoney;
            }

            public String getPay_type() {
                return pay_type;
            }

            public void setPay_type(String pay_type) {
                this.pay_type = pay_type;
            }

            public double getPayment() {
                return payment;
            }

            public void setPayment(double payment) {
                this.payment = payment;
            }

            public String getTotal_fee() {
                return total_fee;
            }

            public void setTotal_fee(String total_fee) {
                this.total_fee = total_fee;
            }

            public String getPost_fee() {
                return post_fee;
            }

            public void setPost_fee(String post_fee) {
                this.post_fee = post_fee;
            }

            public String getPayed_fee() {
                return payed_fee;
            }

            public void setPayed_fee(String payed_fee) {
                this.payed_fee = payed_fee;
            }

            public int getSeller_rate() {
                return seller_rate;
            }

            public void setSeller_rate(int seller_rate) {
                this.seller_rate = seller_rate;
            }

            public String getReceiver_name() {
                return receiver_name;
            }

            public void setReceiver_name(String receiver_name) {
                this.receiver_name = receiver_name;
            }

            public int getCreated_time() {
                return created_time;
            }

            public void setCreated_time(int created_time) {
                this.created_time = created_time;
            }

            public long getPay_time() {
                return pay_time;
            }

            public void setPay_time(long pay_time) {
                this.pay_time = pay_time;
            }

            public long getConsign_time() {
                return consign_time;
            }

            public void setConsign_time(long consign_time) {
                this.consign_time = consign_time;
            }

            public long getEnd_time() {
                return end_time;
            }

            public void setEnd_time(long end_time) {
                this.end_time = end_time;
            }

            public long getModified_time() {
                return modified_time;
            }

            public void setModified_time(long modified_time) {
                this.modified_time = modified_time;
            }

            public Object getTimeout_action_time() {
                return timeout_action_time;
            }

            public void setTimeout_action_time(Object timeout_action_time) {
                this.timeout_action_time = timeout_action_time;
            }

            public Object getSend_time() {
                return send_time;
            }

            public void setSend_time(Object send_time) {
                this.send_time = send_time;
            }

            public String getReceiver_state() {
                return receiver_state;
            }

            public void setReceiver_state(String receiver_state) {
                this.receiver_state = receiver_state;
            }

            public String getReceiver_city() {
                return receiver_city;
            }

            public void setReceiver_city(String receiver_city) {
                this.receiver_city = receiver_city;
            }

            public String getReceiver_district() {
                return receiver_district;
            }

            public void setReceiver_district(String receiver_district) {
                this.receiver_district = receiver_district;
            }

            public String getReceiver_address() {
                return receiver_address;
            }

            public void setReceiver_address(String receiver_address) {
                this.receiver_address = receiver_address;
            }

            public Object getReceiver_zip() {
                return receiver_zip;
            }

            public void setReceiver_zip(Object receiver_zip) {
                this.receiver_zip = receiver_zip;
            }

            public String getReceiver_mobile() {
                return receiver_mobile;
            }

            public void setReceiver_mobile(String receiver_mobile) {
                this.receiver_mobile = receiver_mobile;
            }

            public Object getReceiver_phone() {
                return receiver_phone;
            }

            public void setReceiver_phone(Object receiver_phone) {
                this.receiver_phone = receiver_phone;
            }

            public String getTitle() {
                return title;
            }

            public void setTitle(String title) {
                this.title = title;
            }

            public String getDiscount_fee() {
                return discount_fee;
            }

            public void setDiscount_fee(String discount_fee) {
                this.discount_fee = discount_fee;
            }

            public int getConsume_point_fee() {
                return consume_point_fee;
            }

            public void setConsume_point_fee(int consume_point_fee) {
                this.consume_point_fee = consume_point_fee;
            }

            public Object getBuyer_message() {
                return buyer_message;
            }

            public void setBuyer_message(Object buyer_message) {
                this.buyer_message = buyer_message;
            }

            public int getNeed_invoice() {
                return need_invoice;
            }

            public void setNeed_invoice(int need_invoice) {
                this.need_invoice = need_invoice;
            }

            public Object getInvoice_name() {
                return invoice_name;
            }

            public void setInvoice_name(Object invoice_name) {
                this.invoice_name = invoice_name;
            }

            public String getInvoice_type() {
                return invoice_type;
            }

            public void setInvoice_type(String invoice_type) {
                this.invoice_type = invoice_type;
            }

            public String getInvoice_main() {
                return invoice_main;
            }

            public void setInvoice_main(String invoice_main) {
                this.invoice_main = invoice_main;
            }

            public String getAdjust_fee() {
                return adjust_fee;
            }

            public void setAdjust_fee(String adjust_fee) {
                this.adjust_fee = adjust_fee;
            }

            public String getTrade_from() {
                return trade_from;
            }

            public void setTrade_from(String trade_from) {
                this.trade_from = trade_from;
            }

            public int getItemnum() {
                return itemnum;
            }

            public void setItemnum(int itemnum) {
                this.itemnum = itemnum;
            }

            public Object getShop_flag() {
                return shop_flag;
            }

            public void setShop_flag(Object shop_flag) {
                this.shop_flag = shop_flag;
            }

            public Object getShop_memo() {
                return shop_memo;
            }

            public void setShop_memo(Object shop_memo) {
                this.shop_memo = shop_memo;
            }

            public String getBuyer_area() {
                return buyer_area;
            }

            public void setBuyer_area(String buyer_area) {
                this.buyer_area = buyer_area;
            }

            public Object getArea_id() {
                return area_id;
            }

            public void setArea_id(Object area_id) {
                this.area_id = area_id;
            }

            public Object getStep_trade_status() {
                return step_trade_status;
            }

            public void setStep_trade_status(Object step_trade_status) {
                this.step_trade_status = step_trade_status;
            }

            public Object getStep_paid_fee() {
                return step_paid_fee;
            }

            public void setStep_paid_fee(Object step_paid_fee) {
                this.step_paid_fee = step_paid_fee;
            }

            public String getShipping_type() {
                return shipping_type;
            }

            public void setShipping_type(String shipping_type) {
                this.shipping_type = shipping_type;
            }

            public int getObtain_point_fee() {
                return obtain_point_fee;
            }

            public void setObtain_point_fee(int obtain_point_fee) {
                this.obtain_point_fee = obtain_point_fee;
            }

            public String getTrade_memo() {
                return trade_memo;
            }

            public void setTrade_memo(String trade_memo) {
                this.trade_memo = trade_memo;
            }

            public int getBuyer_rate() {
                return buyer_rate;
            }

            public void setBuyer_rate(int buyer_rate) {
                this.buyer_rate = buyer_rate;
            }

            public int getIs_part_consign() {
                return is_part_consign;
            }

            public void setIs_part_consign(int is_part_consign) {
                this.is_part_consign = is_part_consign;
            }

            public Object getReal_point_fee() {
                return real_point_fee;
            }

            public void setReal_point_fee(Object real_point_fee) {
                this.real_point_fee = real_point_fee;
            }

            public String getIp() {
                return ip;
            }

            public void setIp(String ip) {
                this.ip = ip;
            }

            public int getAnony() {
                return anony;
            }

            public void setAnony(int anony) {
                this.anony = anony;
            }

            public int getIs_clearing() {
                return is_clearing;
            }

            public void setIs_clearing(int is_clearing) {
                this.is_clearing = is_clearing;
            }

            public int getDisabled() {
                return disabled;
            }

            public void setDisabled(int disabled) {
                this.disabled = disabled;
            }

            public Object getZiti_memo() {
                return ziti_memo;
            }

            public void setZiti_memo(Object ziti_memo) {
                this.ziti_memo = ziti_memo;
            }

            public String getLeehe_status() {
                return leehe_status;
            }

            public void setLeehe_status(String leehe_status) {
                this.leehe_status = leehe_status;
            }

            public String getPostal_articles_tax() {
                return postal_articles_tax;
            }

            public void setPostal_articles_tax(String postal_articles_tax) {
                this.postal_articles_tax = postal_articles_tax;
            }

            public double getU_voucher() {
                return u_voucher;
            }

            public void setU_voucher(double u_voucher) {
                this.u_voucher = u_voucher;
            }

            public String getShop_discount_fee() {
                return shop_discount_fee;
            }

            public void setShop_discount_fee(String shop_discount_fee) {
                this.shop_discount_fee = shop_discount_fee;
            }

            public String getAdmin_discount_fee() {
                return admin_discount_fee;
            }

            public void setAdmin_discount_fee(String admin_discount_fee) {
                this.admin_discount_fee = admin_discount_fee;
            }

            public String getShop_coupon_fee() {
                return shop_coupon_fee;
            }

            public void setShop_coupon_fee(String shop_coupon_fee) {
                this.shop_coupon_fee = shop_coupon_fee;
            }

            public double getAdmin_coupon_fee() {
                return admin_coupon_fee;
            }

            public void setAdmin_coupon_fee(double admin_coupon_fee) {
                this.admin_coupon_fee = admin_coupon_fee;
            }

            public String getShop_voucher_fee() {
                return shop_voucher_fee;
            }

            public void setShop_voucher_fee(String shop_voucher_fee) {
                this.shop_voucher_fee = shop_voucher_fee;
            }

            public String getAdmin_voucher_fee() {
                return admin_voucher_fee;
            }

            public void setAdmin_voucher_fee(String admin_voucher_fee) {
                this.admin_voucher_fee = admin_voucher_fee;
            }

            public Object getInvoice_detail() {
                return invoice_detail;
            }

            public void setInvoice_detail(Object invoice_detail) {
                this.invoice_detail = invoice_detail;
            }

            public int getIdenty_id() {
                return identy_id;
            }

            public void setIdenty_id(int identy_id) {
                this.identy_id = identy_id;
            }

            public Object getLeehe_time() {
                return leehe_time;
            }

            public void setLeehe_time(Object leehe_time) {
                this.leehe_time = leehe_time;
            }

            public String getOversea() {
                return oversea;
            }

            public void setOversea(String oversea) {
                this.oversea = oversea;
            }

            public int getSys_point() {
                return sys_point;
            }

            public void setSys_point(int sys_point) {
                this.sys_point = sys_point;
            }

            public String getContain_tax() {
                return contain_tax;
            }

            public void setContain_tax(String contain_tax) {
                this.contain_tax = contain_tax;
            }

            public Object getReceiver_street() {
                return receiver_street;
            }

            public void setReceiver_street(Object receiver_street) {
                this.receiver_street = receiver_street;
            }

            public int getIs_ser() {
                return is_ser;
            }

            public void setIs_ser(int is_ser) {
                this.is_ser = is_ser;
            }

            public double getSmalldeposit() {
                return smalldeposit;
            }

            public void setSmalldeposit(double smalldeposit) {
                this.smalldeposit = smalldeposit;
            }

            public int getInvalid() {
                return invalid;
            }

            public void setInvalid(int invalid) {
                this.invalid = invalid;
            }

            public int getIs_paybill() {
                return is_paybill;
            }

            public void setIs_paybill(int is_paybill) {
                this.is_paybill = is_paybill;
            }

            public String getAlipay_rate() {
                return alipay_rate;
            }

            public void setAlipay_rate(String alipay_rate) {
                this.alipay_rate = alipay_rate;
            }

            public String getWxpay_rate() {
                return wxpay_rate;
            }

            public void setWxpay_rate(String wxpay_rate) {
                this.wxpay_rate = wxpay_rate;
            }

            public String getUnionpay_rate() {
                return unionpay_rate;
            }

            public void setUnionpay_rate(String unionpay_rate) {
                this.unionpay_rate = unionpay_rate;
            }

            public String getRedeposit_rate() {
                return redeposit_rate;
            }

            public void setRedeposit_rate(String redeposit_rate) {
                this.redeposit_rate = redeposit_rate;
            }

            public String getSmalldeposit_rate() {
                return smalldeposit_rate;
            }

            public void setSmalldeposit_rate(String smalldeposit_rate) {
                this.smalldeposit_rate = smalldeposit_rate;
            }

            public Object getDelivery_time() {
                return delivery_time;
            }

            public void setDelivery_time(Object delivery_time) {
                this.delivery_time = delivery_time;
            }

            public Object getDelivery_status() {
                return delivery_status;
            }

            public void setDelivery_status(Object delivery_status) {
                this.delivery_status = delivery_status;
            }

            public int getIs_sup() {
                return is_sup;
            }

            public void setIs_sup(int is_sup) {
                this.is_sup = is_sup;
            }

            public Object getReceiver_lng() {
                return receiver_lng;
            }

            public void setReceiver_lng(Object receiver_lng) {
                this.receiver_lng = receiver_lng;
            }

            public Object getReceiver_lat() {
                return receiver_lat;
            }

            public void setReceiver_lat(Object receiver_lat) {
                this.receiver_lat = receiver_lat;
            }

            public String getCustoms_status() {
                return customs_status;
            }

            public void setCustoms_status(String customs_status) {
                this.customs_status = customs_status;
            }

            public String getZiti_code() {
                return ziti_code;
            }

            public void setZiti_code(String ziti_code) {
                this.ziti_code = ziti_code;
            }

            public int getIs_ziti() {
                return is_ziti;
            }

            public void setIs_ziti(int is_ziti) {
                this.is_ziti = is_ziti;
            }

            public String getPickup_code() {
                return pickup_code;
            }

            public void setPickup_code(String pickup_code) {
                this.pickup_code = pickup_code;
            }

            public int getIs_preshell() {
                return is_preshell;
            }

            public void setIs_preshell(int is_preshell) {
                this.is_preshell = is_preshell;
            }

            public long getCancel_time() {
                return cancel_time;
            }

            public void setCancel_time(long cancel_time) {
                this.cancel_time = cancel_time;
            }

            public int getCoupon() {
                return coupon;
            }

            public void setCoupon(int coupon) {
                this.coupon = coupon;
            }

            public int getVoucher() {
                return voucher;
            }

            public void setVoucher(int voucher) {
                this.voucher = voucher;
            }

            public double getBankruptcy() {
                return bankruptcy;
            }

            public void setBankruptcy(double bankruptcy) {
                this.bankruptcy = bankruptcy;
            }

            public double getRefund() {
                return refund;
            }

            public void setRefund(double refund) {
                this.refund = refund;
            }

            public double getLastcard() {
                return lastcard;
            }

            public void setLastcard(double lastcard) {
                this.lastcard = lastcard;
            }

            public String getShop_name() {
                return shop_name;
            }

            public void setShop_name(String shop_name) {
                this.shop_name = shop_name;
            }

            public String getShop_type() {
                return shop_type;
            }

            public void setShop_type(String shop_type) {
                this.shop_type = shop_type;
            }

            public int getNational_ornot() {
                return national_ornot;
            }

            public void setNational_ornot(int national_ornot) {
                this.national_ornot = national_ornot;
            }

            public String getShop_mobile() {
                return shop_mobile;
            }

            public void setShop_mobile(String shop_mobile) {
                this.shop_mobile = shop_mobile;
            }

            public String getShop_addr() {
                return shop_addr;
            }

            public void setShop_addr(String shop_addr) {
                this.shop_addr = shop_addr;
            }

            public double getShop_latitude() {
                return shop_latitude;
            }

            public void setShop_latitude(double shop_latitude) {
                this.shop_latitude = shop_latitude;
            }

            public double getShop_longitude() {
                return shop_longitude;
            }

            public void setShop_longitude(double shop_longitude) {
                this.shop_longitude = shop_longitude;
            }

            public String getOperate_start_time() {
                return operate_start_time;
            }

            public void setOperate_start_time(String operate_start_time) {
                this.operate_start_time = operate_start_time;
            }

            public String getOperate_end_time() {
                return operate_end_time;
            }

            public void setOperate_end_time(String operate_end_time) {
                this.operate_end_time = operate_end_time;
            }

            public List<String> getPhone() {
                return phone;
            }

            public void setPhone(List<String> phone) {
                this.phone = phone;
            }
        }
    }

    public static class AfterResultBean {

        /**
         * aftersales_bn : 2004210201060100
         * user_id : 123400
         * shop_id : 1
         * aftersales_type : ONLY_REFUND
         * progress : 0
         * status : 0
         * tid : 2004210113323400
         * oid : 2004210113443400
         * title : 青岛啤酒 清爽8度 500ml*12 箱装 会员价
         * num : 1
         * reason : 不想要了
         * description :
         * evidence_pic : null
         * shop_explanation : null
         * admin_explanation : null
         * sendback_data : null
         * sendconfirm_data : null
         * created_time : 1587405709
         * modified_time : 1587405709
         * user_name : 18820200201
         * apply_params : [{"oid":"2004210113443400","applynum":1},{"oid":"2004210113433400","applynum":1},{"oid":"2004210113423400","applynum":2},{"oid":"2004210113413400","applynum":1},{"oid":"2004210113403400","applynum":1},{"oid":"2004210113393400","applynum":1},{"oid":"2004210113383400","applynum":1},{"oid":"2004210113373400","applynum":1},{"oid":"2004210113363400","applynum":1},{"oid":"2004210113353400","applynum":1},{"oid":"2004210113343400","applynum":1},{"oid":"2004210113333400","applynum":1}]
         * second_time : null
         * third_time : null
         * fourth_time : null
         * last_time : null
         * sendback_ornot : 1
         * apply_amount : 712.200
         * firstmoney : 252.000
         * secondmoney : 0.000
         * smalldeposit : 460.200
         * is_clearing : 0
         * obtain_point_fee : null
         * sheetno :
         * lastrefunds : null
         * aftersales_num : 1
         */

        private String aftersales_bn;
        private int user_id;
        private int shop_id;
        private String aftersales_type;
        private String progress;
        private String status;
        private long tid;
        private long oid;
        private String title;
        private int num;
        private String reason;
        private String description;
        private Object evidence_pic;
        private Object shop_explanation;
        private Object admin_explanation;
        private Object sendback_data;
        private Object sendconfirm_data;
        private int created_time;
        private int modified_time;
        private String user_name;
        private String apply_params;
        private Object second_time;
        private Object third_time;
        private Object fourth_time;
        private Object last_time;
        private String sendback_ornot;
        private String apply_amount;
        private String firstmoney;
        private String secondmoney;
        private String smalldeposit;
        private int is_clearing;
        private Object obtain_point_fee;
        private String sheetno;
        private Object lastrefunds;
        private int aftersales_num;

        public String getAftersales_bn() {
            return aftersales_bn;
        }

        public void setAftersales_bn(String aftersales_bn) {
            this.aftersales_bn = aftersales_bn;
        }

        public int getUser_id() {
            return user_id;
        }

        public void setUser_id(int user_id) {
            this.user_id = user_id;
        }

        public int getShop_id() {
            return shop_id;
        }

        public void setShop_id(int shop_id) {
            this.shop_id = shop_id;
        }

        public String getAftersales_type() {
            return aftersales_type;
        }

        public void setAftersales_type(String aftersales_type) {
            this.aftersales_type = aftersales_type;
        }

        public String getProgress() {
            return progress;
        }

        public void setProgress(String progress) {
            this.progress = progress;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public long getTid() {
            return tid;
        }

        public void setTid(long tid) {
            this.tid = tid;
        }

        public long getOid() {
            return oid;
        }

        public void setOid(long oid) {
            this.oid = oid;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public int getNum() {
            return num;
        }

        public void setNum(int num) {
            this.num = num;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Object getEvidence_pic() {
            return evidence_pic;
        }

        public void setEvidence_pic(Object evidence_pic) {
            this.evidence_pic = evidence_pic;
        }

        public Object getShop_explanation() {
            return shop_explanation;
        }

        public void setShop_explanation(Object shop_explanation) {
            this.shop_explanation = shop_explanation;
        }

        public Object getAdmin_explanation() {
            return admin_explanation;
        }

        public void setAdmin_explanation(Object admin_explanation) {
            this.admin_explanation = admin_explanation;
        }

        public Object getSendback_data() {
            return sendback_data;
        }

        public void setSendback_data(Object sendback_data) {
            this.sendback_data = sendback_data;
        }

        public Object getSendconfirm_data() {
            return sendconfirm_data;
        }

        public void setSendconfirm_data(Object sendconfirm_data) {
            this.sendconfirm_data = sendconfirm_data;
        }

        public int getCreated_time() {
            return created_time;
        }

        public void setCreated_time(int created_time) {
            this.created_time = created_time;
        }

        public int getModified_time() {
            return modified_time;
        }

        public void setModified_time(int modified_time) {
            this.modified_time = modified_time;
        }

        public String getUser_name() {
            return user_name;
        }

        public void setUser_name(String user_name) {
            this.user_name = user_name;
        }

        public String getApply_params() {
            return apply_params;
        }

        public void setApply_params(String apply_params) {
            this.apply_params = apply_params;
        }

        public Object getSecond_time() {
            return second_time;
        }

        public void setSecond_time(Object second_time) {
            this.second_time = second_time;
        }

        public Object getThird_time() {
            return third_time;
        }

        public void setThird_time(Object third_time) {
            this.third_time = third_time;
        }

        public Object getFourth_time() {
            return fourth_time;
        }

        public void setFourth_time(Object fourth_time) {
            this.fourth_time = fourth_time;
        }

        public Object getLast_time() {
            return last_time;
        }

        public void setLast_time(Object last_time) {
            this.last_time = last_time;
        }

        public String getSendback_ornot() {
            return sendback_ornot;
        }

        public void setSendback_ornot(String sendback_ornot) {
            this.sendback_ornot = sendback_ornot;
        }

        public String getApply_amount() {
            return apply_amount;
        }

        public void setApply_amount(String apply_amount) {
            this.apply_amount = apply_amount;
        }

        public String getFirstmoney() {
            return firstmoney;
        }

        public void setFirstmoney(String firstmoney) {
            this.firstmoney = firstmoney;
        }

        public String getSecondmoney() {
            return secondmoney;
        }

        public void setSecondmoney(String secondmoney) {
            this.secondmoney = secondmoney;
        }

        public String getSmalldeposit() {
            return smalldeposit;
        }

        public void setSmalldeposit(String smalldeposit) {
            this.smalldeposit = smalldeposit;
        }

        public int getIs_clearing() {
            return is_clearing;
        }

        public void setIs_clearing(int is_clearing) {
            this.is_clearing = is_clearing;
        }

        public Object getObtain_point_fee() {
            return obtain_point_fee;
        }

        public void setObtain_point_fee(Object obtain_point_fee) {
            this.obtain_point_fee = obtain_point_fee;
        }

        public String getSheetno() {
            return sheetno;
        }

        public void setSheetno(String sheetno) {
            this.sheetno = sheetno;
        }

        public Object getLastrefunds() {
            return lastrefunds;
        }

        public void setLastrefunds(Object lastrefunds) {
            this.lastrefunds = lastrefunds;
        }

        public int getAftersales_num() {
            return aftersales_num;
        }

        public void setAftersales_num(int aftersales_num) {
            this.aftersales_num = aftersales_num;
        }
    }

}
