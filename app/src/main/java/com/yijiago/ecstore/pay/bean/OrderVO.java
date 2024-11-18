package com.yijiago.ecstore.pay.bean;

import androidx.annotation.DrawableRes;
import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.platform.bean.DeliveryVO;
import com.yijiago.ecstore.platform.cart.bean.PromiseVO;
import com.yijiago.ecstore.platform.goods.model.ShopType;
import com.yijiago.ecstore.platform.home.bean.PreSaleVO;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TimerHelper;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;

/**
 * 状态过于混乱
 */
public class OrderVO {

    public static final String TYPE_NORMAL = "normal";
    public static final String TYPE_SERVICE = "service";

    public String getTakeDeliveryHours() {
        if (orders != null && !orders.isEmpty()) {
            for (GoodsBean goodsBean : orders) {
                final PreSaleVO preshell_info = goodsBean.getPreshell_info();
                if (preshell_info != null) {
                    return preshell_info.getDelivery_date();
                }
            }
        }
        return null;
    }

    public String getLastOperatorDesc() {

        long lastOperatingTime = 0;
        String lastOperatingAction = "";
        if (TRADE_TYPE_WAIT_BUYER_PAY.equals(status)) {
            lastOperatingAction = "下单时间";
            lastOperatingTime = created_time;
        } else if (TRADE_WAIT_PICKUP.equals(status) || TRADE_TYPE_WAIT_SELLER_SEND_GOODS.equals(status)) {
            lastOperatingAction = "付款时间";
            lastOperatingTime = pay_time;
        } else if (TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS.equals(status)) {
            lastOperatingAction = "发货时间";
            lastOperatingTime = consign_time;
        } else if (TRADE_CLOSED.equals(status) || TRADE_TYPE_TRADE_CLOSED_BY_SYSTEM.equals(status)) {
            lastOperatingAction = "取消时间";
            lastOperatingTime = end_time;
        } else if (TRADE_FINISHED.equals(status)) {
            if (DeliveryVO.TYPE_PICKUP.equals(shipping_type)) {
                lastOperatingAction = "自提时间";
                lastOperatingTime = end_time;
            } else {
                lastOperatingAction = "完成时间";
                lastOperatingTime = end_time;
            }
        }

        return String.format("%s：%s", lastOperatingAction, DateUtil.formatTime(lastOperatingTime, DateUtil.DateFormatYMdHms));
    }

    @StringDef({
            OrderVO.TYPE_NORMAL,
            OrderVO.TYPE_SERVICE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface OrderType {
    }

    public static final String TRADE_TYPE_TOTAL = "TOTAL"; // TOTAL（全部）
    public static final String TRADE_TYPE_WAIT_BUYER_PAY = "WAIT_BUYER_PAY"; // WAIT_BUYER_PAY（待付款）
    public static final String TRADE_TYPE_WAIT_SELLER_SEND_GOODS = "WAIT_SELLER_SEND_GOODS"; // WAIT_SELLER_SEND_GOODS（待发货）
    public static final String TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS = "WAIT_BUYER_CONFIRM_GOODS"; // WAIT_BUYER_CONFIRM_GOODS（待收货|待消费）
    public static final String TRADE_TYPE_WAIT_RATE = "WAIT_RATE"; // WAIT_RATE（待评价）
    public static final String TRADE_TYPE_WAIT_BUYER_CONFIRM_FF = "WAIT_BUYER_CONFIRM_FF"; // WAIT_BUYER_CONFIRM_FF（待消费）
    public static final String TRADE_TYPE_TRADE_CLOSED_BY_SYSTEM = "TRADE_CLOSED_BY_SYSTEM"; // TRADE_CLOSED_BY_SYSTEM（已取消|已过期）

    public static final String TRADE_FINISHED = "TRADE_FINISHED"; //（已完成）
    public static final String TRADE_CLOSED = "TRADE_CLOSED"; // （已取消）
    public static final String TRADE_EXPIRED = "TRADE_EXPIRED"; //（已过期）
    public static final String TRADE_WAIT_PICKUP = "WAIT_BUYER_PICKUP"; //（待自提）

    @StringDef({
            OrderVO.TRADE_TYPE_TOTAL,
            OrderVO.TRADE_TYPE_WAIT_BUYER_PAY,
            OrderVO.TRADE_TYPE_WAIT_SELLER_SEND_GOODS,
            OrderVO.TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS,
            OrderVO.TRADE_TYPE_WAIT_RATE,
            OrderVO.TRADE_TYPE_WAIT_BUYER_CONFIRM_FF,
            OrderVO.TRADE_TYPE_TRADE_CLOSED_BY_SYSTEM
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface OrderTradeType {
    }

    //超市到家订单配送状态
    public static final String DELIVERY_STATUS_SHOP_RECEIVED = "TRADE_RECEIVE_SHOP"; //店铺已接单
    public static final String DELIVERY_STATUS_RIDER_RECEIVED = "TRADE_RECEIVE_RIDER"; //骑手已接单
    public static final String DELIVERY_STATUS_RIDER_ARRIVED = "RIDER_ARRIVE_SHOP"; //骑手已到店
    public static final String DELIVERY_STATUS_SHOP_STOCK_UP = "TRADE_CHENDED"; //门店已备货
    public static final String DELIVERY_STATUS_RIDER_PICKED = "RIDER_PICK_GOODS"; //骑手已取货

    public String getOrderStateDesc(@OrderType String orderType) {
        final String status = getStatus();
        final String delivery_status = getDelivery_status();

        switch (status) {
            case OrderVO.TRADE_TYPE_WAIT_BUYER_PAY:
                return "等待支付";
            case OrderVO.TRADE_TYPE_WAIT_SELLER_SEND_GOODS:
                if (isMarkets()) {
                    if (DELIVERY_STATUS_SHOP_RECEIVED.equals(delivery_status)) {
                        return "门店已接单，正在备货中";
                    } else if (DELIVERY_STATUS_RIDER_RECEIVED.equals(delivery_status)) {
                        return "骑手已接单，正赶往门店";
                    } else if (DELIVERY_STATUS_RIDER_ARRIVED.equals(delivery_status)) {
                        return "骑手已到店，正在取货中";
                    } else if (DELIVERY_STATUS_SHOP_STOCK_UP.equals(delivery_status)) {
                        return "门店已接单，正在备货中";
                    } else if (DELIVERY_STATUS_RIDER_PICKED.equals(delivery_status)) {
                        return "骑手已取货，正在送货中";
                    }
                }
                if (is_paybill == 1) {
                    return "已完成";
                } else if (is_sup == 1) {
                    return "订单已支付";
                } else {
                    return TYPE_NORMAL.equals(orderType) ? "待发货" : "已付款";
                }
            case OrderVO.TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS:
                if (isMarkets()) {
                    if (DELIVERY_STATUS_SHOP_RECEIVED.equals(delivery_status)) {
                        return "门店已接单，正在备货中";
                    } else if (DELIVERY_STATUS_RIDER_RECEIVED.equals(delivery_status)) {
                        return "骑手已接单，正赶往门店";
                    } else if (DELIVERY_STATUS_RIDER_ARRIVED.equals(delivery_status)) {
                        return "骑手已到店，正在取货中";
                    } else if (DELIVERY_STATUS_SHOP_STOCK_UP.equals(delivery_status)) {
                        return "门店已接单，正在备货中";
                    } else if (DELIVERY_STATUS_RIDER_PICKED.equals(delivery_status)) {
                        return "骑手已取货，正在送货中";
                    } else {
                        return TYPE_NORMAL.equals(orderType) ? "待发货" : "已付款";
                    }
                }

                if (isService() && is_paybill == 1) {
                    return "已完成";
                }

                return TYPE_NORMAL.equals(orderType) ? "待收货" : "已付款";
            case OrderVO.TRADE_WAIT_PICKUP:
                return "待自提";
            case OrderVO.TRADE_CLOSED:
                if (isMarkets()) {
                    return "订单已取消";
                }
                if (isService() && is_expire != 1) {
                    return "已完成";
                }
                return "已取消";
            case OrderVO.TRADE_TYPE_TRADE_CLOSED_BY_SYSTEM:
                if (isMarkets()) {
                    return "订单已取消";
                }
                return TYPE_NORMAL.equals(orderType) ? "已取消" : "已取消";
            case OrderVO.TRADE_EXPIRED:
                return "已过期";
            case OrderVO.TRADE_FINISHED:
                if (isMarkets()) {
                    return "订单已签收";
                } else {
                    return "已完成";
                }
            default:
                return "unknown";
        }
    }

    public String getOrderDetailStateDesc(@OrderType String orderType) {
        final String status = getStatus();
        final String delivery_status = getDelivery_status();

        switch (status) {
            case OrderVO.TRADE_TYPE_WAIT_BUYER_PAY:
                return "等待支付";
            case OrderVO.TRADE_TYPE_WAIT_SELLER_SEND_GOODS:
                if (isMarkets()) {
                    if (DELIVERY_STATUS_SHOP_RECEIVED.equals(delivery_status)) {
                        return "门店已接单，正在备货中";
                    } else if (DELIVERY_STATUS_RIDER_RECEIVED.equals(delivery_status)) {
                        return "骑手已接单，正赶往门店";
                    } else if (DELIVERY_STATUS_RIDER_ARRIVED.equals(delivery_status)) {
                        return "骑手已到店，正在取货中";
                    } else if (DELIVERY_STATUS_SHOP_STOCK_UP.equals(delivery_status)) {
                        return "门店已接单，正在备货中";
                    } else if (DELIVERY_STATUS_RIDER_PICKED.equals(delivery_status)) {
                        return "骑手已取货，正在送货中";
                    }
                }

                return TYPE_NORMAL.equals(orderType) ? "待发货" : "已付款";
            case OrderVO.TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS:
                if (isMarkets()) {
                    if (DELIVERY_STATUS_SHOP_RECEIVED.equals(delivery_status)) {
                        return "门店已接单，正在备货中";
                    } else if (DELIVERY_STATUS_RIDER_RECEIVED.equals(delivery_status)) {
                        return "骑手已接单，正赶往门店";
                    } else if (DELIVERY_STATUS_RIDER_ARRIVED.equals(delivery_status)) {
                        return "骑手已到店，正在取货中";
                    } else if (DELIVERY_STATUS_SHOP_STOCK_UP.equals(delivery_status)) {
                        return "门店已接单，正在备货中";
                    } else if (DELIVERY_STATUS_RIDER_PICKED.equals(delivery_status)) {
                        return "骑手已取货，正在送货中";
                    } else {
                        return TYPE_NORMAL.equals(orderType) ? "待发货" : "已付款";
                    }
                }

                return TYPE_NORMAL.equals(orderType) ? "待收货" : "待消费";
            case OrderVO.TRADE_WAIT_PICKUP:
                return "待自提";
            case OrderVO.TRADE_CLOSED:
                return "已取消";
            case OrderVO.TRADE_TYPE_TRADE_CLOSED_BY_SYSTEM:
                return TYPE_NORMAL.equals(orderType) ? "已取消" : "已取消";
            case OrderVO.TRADE_EXPIRED:
                return "已过期";
            case OrderVO.TRADE_FINISHED:
                if (isMarkets()) {
                    return "订单已签收";
                } else {
                    return "已完成";
                }

            default:
                return "unknown";
        }
    }

    @DrawableRes
    public int getShopShippingLabel() {
        if (is_shopping == 1 && !ShopType.TYPE_MARKET.equals(shop_type)) {
            return R.mipmap.ic_arrow_right_big;
        } else {
            return 0;
        }
    }

    @DrawableRes
    public int getShopLabelImageRes() {
        if (is_paybill == 1) {
            return R.mipmap.ic_label_pay_bill;
        } else if (is_ser == 1) {
            return R.mipmap.ic_label_arrive_shop;
        } else if (ShopType.TYPE_MARKET.equals(getShop_type())) {
            if (is_ziti == 1) {
                return R.mipmap.ic_label_markets_pickup;
            } else {
                return R.mipmap.ic_label_markets;
            }
        } else if (ShopType.TYPE_OVERSEAS.equals(getShop_type()) && (national_ornot == 1 || oversea == 1)) {// national_ornot 快递
            return R.mipmap.ic_label_overseas;
        } else if (ShopType.TYPE_SELF.equals(getShop_type())) {
            return R.mipmap.ic_label_self_run;
        } else {
            return 0;
        }
    }

    @DrawableRes
    public int getOrderStateImageRes() {
        final String status = getStatus();
        switch (status) {
            case OrderVO.TRADE_TYPE_WAIT_BUYER_PAY:
                return R.mipmap.order_detail_waite_pay;
            case OrderVO.TRADE_TYPE_WAIT_SELLER_SEND_GOODS:
                return R.mipmap.order_detail_shipping;
            case OrderVO.TRADE_WAIT_PICKUP:
                return R.mipmap.order_detail_shipping;
            case OrderVO.TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS:
                return R.mipmap.order_detail_stock_up;
            case OrderVO.TRADE_CLOSED:
            case OrderVO.TRADE_TYPE_TRADE_CLOSED_BY_SYSTEM:
                return R.mipmap.order_detail_cancel;
            case OrderVO.TRADE_FINISHED:
                return R.mipmap.order_detail_confirm;
            default:
                return R.mipmap.order_detail_confirm;
        }
    }

    public static final int OPERATIONS_GONE = -1; // 隐藏操作按钮状态栏
    public static final int OPERATIONS_PAY = 0; // 立即支付
    public static final int OPERATIONS_CANCEL = 1; // 取消订单
    public static final int OPERATIONS_CONFIRM = 2; // 确认收货
    public static final int OPERATIONS_COMMENT = 3; // 评价
    public static final int OPERATIONS_ADDITIONAL_COMMENT = 4; // 追加评价
    public static final int OPERATIONS_AFTER_SALES_DETAIL = 5; // 退款详情
    public static final int OPERATIONS_DELIVERY_QUERY = 6; // 配送查询
    public static final int OPERATIONS_LOGISTICS = 7; // 查看物流
    public static final int OPERATIONS_APPLY_REFUND = 8; // 申请退款
    public static final int OPERATIONS_APPLY_AFTER_SALES = 9; // 申请售后
    public static final int OPERATIONS_APPLY_AFTER_CANCEL = 10; // 取消申请
    public static final int OPERATIONS_DELETE = 11; // 删除订单
    public static final int OPERATIONS_CONTRACT_SERVICE = 12; // 联系客服

    @IntDef({
            OrderVO.OPERATIONS_GONE,
            OrderVO.OPERATIONS_PAY,
            OrderVO.OPERATIONS_CANCEL,
            OrderVO.OPERATIONS_CONFIRM,
            OrderVO.OPERATIONS_COMMENT,
            OrderVO.OPERATIONS_ADDITIONAL_COMMENT,
            OrderVO.OPERATIONS_AFTER_SALES_DETAIL,
            OrderVO.OPERATIONS_DELIVERY_QUERY,
            OrderVO.OPERATIONS_LOGISTICS,
            OrderVO.OPERATIONS_APPLY_REFUND,
            OrderVO.OPERATIONS_APPLY_AFTER_SALES,
            OrderVO.OPERATIONS_APPLY_AFTER_CANCEL,
            OrderVO.OPERATIONS_CONTRACT_SERVICE,
            OrderVO.OPERATIONS_DELETE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Operations {
    }

    public boolean isOperationEnable(@Operations int operations) {
        String status = getStatus();
        switch (operations) {
            case OPERATIONS_CANCEL:
            case OPERATIONS_PAY:

                return TRADE_TYPE_WAIT_BUYER_PAY.equals(status);
            case OPERATIONS_CONFIRM:

                return TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS.equals(status)
                        && !isMarkets()
                        && !isService();
            case OPERATIONS_COMMENT:

                return TRADE_FINISHED.equals(status) && is_buyer_rate && is_paybill == 0;
            case OPERATIONS_ADDITIONAL_COMMENT:

                return TRADE_FINISHED.equals(status) && buyer_rate == 1 && hasRateBtn == 1 && !ShopType.TYPE_MARKET.equals(shop_type);
            case OPERATIONS_DELIVERY_QUERY:

                return deliveryCheckEnable();
            case OPERATIONS_LOGISTICS:

                return logisticsCheckEnable();
            case OPERATIONS_APPLY_REFUND:

                return refundEnable();
            case OPERATIONS_APPLY_AFTER_SALES:

                return afterSalesEnable();
            case OPERATIONS_AFTER_SALES_DETAIL:

                return hasAfterSales();
            case OPERATIONS_APPLY_AFTER_CANCEL:

                return true;
            case OPERATIONS_DELETE:

                return (TRADE_CLOSED.equals(status) && !isService())
                        || TRADE_TYPE_TRADE_CLOSED_BY_SYSTEM.equals(status);
            case OPERATIONS_CONTRACT_SERVICE:
                if (!isService()) {
                    return false;
                }

                return TRADE_TYPE_TRADE_CLOSED_BY_SYSTEM.equals(status)
                        || (TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS.equals(status) && isService())
                        || (TRADE_CLOSED.equals(status) && isService());
            case OPERATIONS_GONE:
                if ((is_paybill == 1 && (TRADE_FINISHED.equals(status) || TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS.equals(status)))) {
                    return false;
                }
                if (isService() && (TRADE_FINISHED.equals(status) && buyer_rate >= 1 && hasRateBtn == 0)) {
                    return false;
                }
                return true;
        }

        return false;
    }

    //订单退款售后状态
    public static final String AFTER_SALES_STATUS_NONE = "NONE"; //没有售后退款
    public static final String AFTER_SALES_STATUS_WAITE_AGREE = "WAIT_SELLER_AGREE"; //买家已申请退款，等待卖家同意
    public static final String AFTER_SALES_STATUS_WAITE_RETURN = "WAIT_BUYER_RETURN_GOODS"; //卖家已同意退款，等待买家退货
    public static final String AFTER_SALES_STATUS_WAITE_CONFIRM = "WAIT_SELLER_CONFIRM_GOODS"; //买家已退货，等待卖家收货
    public static final String AFTER_SALES_STATUS_SUCCESS = "SUCCESS"; //退款成功
    public static final String AFTER_SALES_STATUS_CLOSED = "CLOSED"; //退款关闭
    public static final String AFTER_SALES_STATUS_RETURNING = "REFUNDING"; //退款中
    public static final String AFTER_SALES_STATUS_REFUSED = "SELLER_REFUSE_BUYER"; //卖家拒绝退款
    public static final String AFTER_SALES_STATUS_SHIPPING = "SELLER_SEND_GOODS"; //卖家已发货

    //是否可以申请售后
    public boolean afterSalesEnable() {
        String status = getStatus();
        if (!isService()) {
            switch (status) {
                case TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS:
                    return restnum > 0;
                case TRADE_FINISHED:
                    return restnum > 0 && overdue_time;
            }
        }
        return false;
    }

    //是否已申请过售后
    public boolean hasAfterSales() {
        String status = getStatus();
        if (!TRADE_TYPE_WAIT_BUYER_PAY.equals(status)) {
            if (!StringUtil.isEmpty(aftersales_bn)) {
                for (GoodsBean info : getOrder()) {
                    if (!AFTER_SALES_STATUS_NONE.equals(info.aftersales_status)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    //是否可以已申请退款
    public boolean refundEnable() {
        if (TRADE_TYPE_WAIT_SELLER_SEND_GOODS.equals(getStatus())
                || (TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS.equals(getStatus()) && isService())
                || TRADE_WAIT_PICKUP.equals(getStatus())) {

            if (restnum > 0) {
                if (ShopType.TYPE_MARKET.equals(shop_type)) {
                    //超市到家
                    final String delivery_status = getDelivery_status();
                    if (DELIVERY_STATUS_SHOP_RECEIVED.equals(delivery_status)
                            || DELIVERY_STATUS_SHOP_STOCK_UP.equals(delivery_status)
                            || DELIVERY_STATUS_RIDER_ARRIVED.equals(delivery_status)
                            || DELIVERY_STATUS_RIDER_PICKED.equals(delivery_status)
                            || DELIVERY_STATUS_RIDER_RECEIVED.equals(delivery_status)) {
                        return true;
                    } else {
                        return false;
                    }
                }

                if (is_paybill == 1) {
                    return false;
                }
                return true;
            }
        }

        return false;
    }

    public boolean deliveryCheckEnable() {
        if (!ShopType.TYPE_MARKET.equals(shop_type)) {
            return false;
        }
        if (TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS.equals(status) || TRADE_FINISHED.equals(status)) {
            return true;
        }

        final String delivery_status = getDelivery_status();
        if (DELIVERY_STATUS_SHOP_RECEIVED.equals(delivery_status)
                || DELIVERY_STATUS_SHOP_STOCK_UP.equals(delivery_status)
                || DELIVERY_STATUS_RIDER_ARRIVED.equals(delivery_status)
                || DELIVERY_STATUS_RIDER_PICKED.equals(delivery_status)
                || DELIVERY_STATUS_RIDER_RECEIVED.equals(delivery_status)) {
            return true;
        }

        return false;
    }

    public boolean logisticsCheckEnable() {
        if (isService() || isMarkets() || DeliveryVO.TYPE_PICKUP.equals(shipping_type)) {
            return false;
        }
        return TRADE_TYPE_WAIT_BUYER_CONFIRM_GOODS.equals(status) || TRADE_FINISHED.equals(status);
    }

    /**
     * @return 是否全球购
     */
    public int isOversea() {
        return national_ornot;
    }

    public boolean isService() {
        return ShopType.TYPE_SERVICE.equals(shop_type) || is_ser == 1;
    }

    public boolean isMarkets() {
        return ShopType.TYPE_MARKET.equals(shop_type);
    }

    private String tid;
    private String status;
    private String shop_id;
    private String shop_name;
    private String shop_mobile;
    private String phone;
    private String shop_type;

    private double payment;
    private double u_voucher;
    private double smalldeposit;
    private double post_fee;
    private double used_generalcard_paymoney;
    private double used_point_paymoney;

    private int is_ser;
    private int is_paybill;
    private int is_sup;
    private int is_ziti;
    private int is_oversea;
    private int is_preshell;
    private int oversea;
    private int is_expire;
    private int national_ornot;

    private boolean is_buyer_rate;
    private int buyer_rate;
    private int hasRateBtn;

    private double total_fee;
    private double discount_fee;
    private int obtain_point_fee;

    private String invoice;
    private String invoice_main;
    private String invoice_type;
    private String invoice_name;
    private int invoice_detail;

    private String pay_type;
    private String pay_name;

    private long created_time;
    private long pay_time;
    private long consign_time;
    private long end_time;
    private long pay_remaining_time;
    private long cancel_time;
    private boolean overdue_time;// 订单是否已超出时间

    private String aftersales_bn;
    private int aftersales_num;
    private int restnum;

    private String delivery_status;
    private long delivery_time;
    private long vrt_begin_time;

    private String receiver_name;
    private String receiver_mobile;

    private String trade_memo;
    private String shipping_type;
    private String pickup_code;
    private int is_shopping;

    private List<GoodsBean> order;
    private List<GoodsBean> orders;

    private PickupVO pickup_info;

    public double getUsed_point_paymoney() {
        return used_point_paymoney;
    }

    public void setUsed_point_paymoney(double used_point_paymoney) {
        this.used_point_paymoney = used_point_paymoney;
    }

    public double getUsed_generalcard_paymoney() {
        return used_generalcard_paymoney;
    }



    public void setUsed_generalcard_paymoney(double used_generalcard_paymoney) {
        this.used_generalcard_paymoney = used_generalcard_paymoney;
    }

    public double getU_voucher() {
        return u_voucher;
    }

    public void setU_voucher(double u_voucher) {
        this.u_voucher = u_voucher;
    }

    public double getSmalldeposit() {
        return smalldeposit;
    }

    public void setSmalldeposit(double smalldeposit) {
        this.smalldeposit = smalldeposit;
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

    public int getIs_preshell() {
        return is_preshell;
    }

    public void setIs_preshell(int is_preshell) {
        this.is_preshell = is_preshell;
    }

    public int getOversea() {
        return oversea;
    }

    public void setOversea(int oversea) {
        this.oversea = oversea;
    }

    public PickupVO getPickup_info() {
        return pickup_info;
    }

    public void setPickup_info(PickupVO pickup_info) {
        this.pickup_info = pickup_info;
    }

    public int getNational_ornot() {
        return national_ornot;
    }

    public void setNational_ornot(int national_ornot) {
        this.national_ornot = national_ornot;
    }

    public int getIs_shopping() {
        return is_shopping;
    }

    public void setIs_shopping(int is_shopping) {
        this.is_shopping = is_shopping;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getHasRateBtn() {
        return hasRateBtn;
    }

    public void setHasRateBtn(int hasRateBtn) {
        this.hasRateBtn = hasRateBtn;
    }

    public String getShipping_type() {
        return shipping_type;
    }

    public void setShipping_type(String shipping_type) {
        this.shipping_type = shipping_type;
    }

    public long getPay_time() {
        return pay_time;
    }

    public void setPay_time(long pay_time) {
        this.pay_time = pay_time;
    }

    public String getPickup_code() {
        return pickup_code;
    }

    public void setPickup_code(String pickup_code) {
        this.pickup_code = pickup_code;
    }

    public List<GoodsBean> getOrders() {
        return orders;
    }

    public int getIs_expire() {
        return is_expire;
    }

    public void setIs_expire(int is_expire) {
        this.is_expire = is_expire;
    }

    public String getTrade_memo() {
        return trade_memo;
    }

    public void setTrade_memo(String trade_memo) {
        this.trade_memo = trade_memo;
    }

    public String getReceiver_name() {
        return receiver_name;
    }

    public void setReceiver_name(String receiver_name) {
        this.receiver_name = receiver_name;
    }

    public long getVrt_begin_time() {
        return vrt_begin_time;
    }

    public void setVrt_begin_time(long vrt_begin_time) {
        this.vrt_begin_time = vrt_begin_time;
    }

    public String getReceiver_mobile() {
        return receiver_mobile;
    }

    public void setReceiver_mobile(String receiver_mobile) {
        this.receiver_mobile = receiver_mobile;
    }

    public void setOrders(List<GoodsBean> orders) {
        this.orders = orders;
    }

    public double getPost_fee() {
        return post_fee;
    }

    public void setPost_fee(double post_fee) {
        this.post_fee = post_fee;
    }

    public String getPay_name() {
        return pay_name;
    }

    public void setPay_name(String pay_name) {
        this.pay_name = pay_name;
    }

    public String getPay_type() {
        return pay_type;
    }

    public void setPay_type(String pay_type) {
        this.pay_type = pay_type;
    }

    public String getInvoice_main() {
        return invoice_main;
    }

    public void setInvoice_main(String invoice_main) {
        this.invoice_main = invoice_main;
    }

    public String getInvoice_type() {
        return invoice_type;
    }

    public void setInvoice_type(String invoice_type) {
        this.invoice_type = invoice_type;
    }

    public String getInvoice_name() {
        return invoice_name;
    }

    public void setInvoice_name(String invoice_name) {
        this.invoice_name = invoice_name;
    }

    public int getInvoice_detail() {
        return invoice_detail;
    }

    public void setInvoice_detail(int invoice_detail) {
        this.invoice_detail = invoice_detail;
    }

    public long getCreated_time() {
        return created_time;
    }

    public void setCreated_time(long created_time) {
        this.created_time = created_time;
    }

    public String getInvoice() {
        return invoice;
    }

    public void setInvoice(String invoice) {
        this.invoice = invoice;
    }

    public double getDiscount_fee() {
        return discount_fee;
    }

    public void setDiscount_fee(double discount_fee) {
        this.discount_fee = discount_fee;
    }

    public int getObtain_point_fee() {
        return obtain_point_fee;
    }

    public void setObtain_point_fee(int obtain_point_fee) {
        this.obtain_point_fee = obtain_point_fee;
    }

    public boolean isOverdue_time() {
        return overdue_time;
    }

    public void setOverdue_time(boolean overdue_time) {
        this.overdue_time = overdue_time;
    }

    public int getRestnum() {
        return restnum;
    }

    public void setRestnum(int restnum) {
        this.restnum = restnum;
    }

    public int getIs_oversea() {
        return is_oversea;
    }

    public void setIs_oversea(int is_oversea) {
        this.is_oversea = is_oversea;
    }

    public String getShop_type() {
        return shop_type;
    }

    public void setShop_type(String shop_type) {
        this.shop_type = shop_type;
    }

    public int getIs_sup() {
        return is_sup;
    }

    public void setIs_sup(int is_sup) {
        this.is_sup = is_sup;
    }

    public int getIs_ziti() {
        return is_ziti;
    }

    public void setIs_ziti(int is_ziti) {
        this.is_ziti = is_ziti;
    }

    public String getDelivery_status() {
        return delivery_status;
    }

    public void setDelivery_status(String delivery_status) {
        this.delivery_status = delivery_status;
    }

    public long getDelivery_time() {
        return delivery_time;
    }

    public void setDelivery_time(long delivery_time) {
        this.delivery_time = delivery_time;
    }

    public String getAftersales_bn() {
        return aftersales_bn;
    }

    public void setAftersales_bn(String aftersales_bn) {
        this.aftersales_bn = aftersales_bn;
    }

    public int getAftersales_num() {
        return aftersales_num;
    }

    public void setAftersales_num(int aftersales_num) {
        this.aftersales_num = aftersales_num;
    }

    public double getPayment() {
        return payment;
    }

    public void setPayment(double payment) {
        this.payment = payment;
    }

    public String getShop_id() {
        return shop_id;
    }

    public void setShop_id(String shop_id) {
        this.shop_id = shop_id;
    }

    public double getPay_remaining_time() {
        return pay_remaining_time;
    }

    public void setPay_remaining_time(long pay_remaining_time) {
        this.pay_remaining_time = pay_remaining_time;
    }

    public long getCancel_time() {
        return cancel_time;
    }

    public void setCancel_time(long cancel_time) {
        this.cancel_time = cancel_time;
    }

    public double getTotal_fee() {
        return total_fee;
    }

    public void setTotal_fee(double total_fee) {
        this.total_fee = total_fee;
    }

    public int getIs_paybill() {
        return is_paybill;
    }

    public void setIs_paybill(int is_paybill) {
        this.is_paybill = is_paybill;
    }

    public int getBuyer_rate() {
        return buyer_rate;
    }

    public void setBuyer_rate(int buyer_rate) {
        this.buyer_rate = buyer_rate;
    }

    public boolean isIs_buyer_rate() {
        return is_buyer_rate;
    }

    public void setIs_buyer_rate(boolean is_buyer_rate) {
        this.is_buyer_rate = is_buyer_rate;
    }

    public String getShop_mobile() {
        return shop_mobile;
    }

    public void setShop_mobile(String shop_mobile) {
        this.shop_mobile = shop_mobile;
    }

    public String getTid() {
        return tid;
    }

    public void setTid(String tid) {
        this.tid = tid;
    }

    public String getStatus() {
        final long timeout = DateUtil.getMicroTimestamp(cancel_time);
        final long currentTimestamp = TimerHelper.getInstance().getCurrentTimestamp();
        final long countdownTimestamp = timeout - currentTimestamp;

        if (TRADE_TYPE_WAIT_BUYER_PAY.equalsIgnoreCase(status) && countdownTimestamp <= 0) {
            return TRADE_TYPE_TRADE_CLOSED_BY_SYSTEM;
        }

        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getShop_name() {
        return shop_name;
    }

    public void setShop_name(String shop_name) {
        this.shop_name = shop_name;
    }

    public int getIs_ser() {
        return is_ser;
    }

    public void setIs_ser(int is_ser) {
        this.is_ser = is_ser;
    }

    public List<GoodsBean> getOrder() {
        if (order == null) {
            return orders;
        }
        return order;
    }

    public void setOrder(List<GoodsBean> order) {
        this.order = order;
    }

    public static class GoodsBean {

        public static final int TICKET_STATE_NORMAL = 0;
        public static final int TICKET_STATE_USED = 1;
        public static final int TICKET_STATE_EXPIRED = -1;

        private String oid;
        private String item_id;
        private String spec_nature_info;
        private int num;
        private String title;
        private String pic_path;
        private double price;
        private String ticket;
        private int ticket_status;
        private String status;
        private String aftersales_status;
        private List<PromiseVO> promise_info;
        private PreSaleVO preshell_info;

        public PreSaleVO getPreshell_info() {
            return preshell_info;
        }

        public void setPreshell_info(PreSaleVO preshell_info) {
            this.preshell_info = preshell_info;
        }

        public String getItem_id() {
            return item_id;
        }

        public void setItem_id(String item_id) {
            this.item_id = item_id;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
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

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public String getOid() {
            return oid;
        }

        public void setOid(String oid) {
            this.oid = oid;
        }

        public String getSpec_nature_info() {
            return spec_nature_info;
        }

        public void setSpec_nature_info(String spec_nature_info) {
            this.spec_nature_info = spec_nature_info;
        }

        public int getNum() {
            return num;
        }

        public void setNum(int num) {
            this.num = num;
        }

        public String getAftersales_status() {
            return aftersales_status;
        }

        public void setAftersales_status(String aftersales_status) {
            this.aftersales_status = aftersales_status;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getPic_path() {
            return pic_path;
        }

        public void setPic_path(String pic_path) {
            this.pic_path = pic_path;
        }

        public List<PromiseVO> getPromise_info() {
            return promise_info;
        }

        public void setPromise_info(List<PromiseVO> promise_info) {
            this.promise_info = promise_info;
        }
    }

}
