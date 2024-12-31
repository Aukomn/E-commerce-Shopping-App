package cn.walmart.app.wemorder.order.platform.model;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.wemorder.order.o2ohome.model.DeliveryTimeInfo;
import cn.walmart.app.wemorder.order.platform.bean.PaymentBillVO;
import cn.walmart.app.wemutil.JsonHelper;

/**
 * 交易明细
 */
public class Trade implements Parcelable {

    public static final int TYPE_NORMAL = 0;// 普通订单
    public static final int TYPE_MARKETS = 1;// 超市到家订单
    public static final int TYPE_SHOP = 2;// 服务类订单
    public static final int TYPE_PAYMENT_BILL = 3;// 买单类订单
    public static final int TYPE_OVERSEA = 4;// 全球购订单

    private String paymentId;

    public String getShippingParams() {
        final List<Shipping> shippingParams = new ArrayList<>();

        final List<TradeSettlement> tradeSettlementList = getTradeSettlementList();
        if (tradeSettlementList != null && !tradeSettlementList.isEmpty()) {
            for (TradeSettlement tradeSettlement : tradeSettlementList) {
                shippingParams.add(new Shipping(tradeSettlement.getShopId(), tradeSettlement.getShopType(), tradeSettlement.getShippingType()));
            }
        }

        return JsonHelper.parseObj2Json(shippingParams);
    }

    public String getRemarkParams() {
        final List<Remark> remarkParams = new ArrayList<>();

        final List<TradeSettlement> tradeSettlementList = getTradeSettlementList();
        if (tradeSettlementList != null && !tradeSettlementList.isEmpty()) {
            for (TradeSettlement tradeSettlement : tradeSettlementList) {
                if (!TextUtils.isEmpty(tradeSettlement.getRemark())) {
                    remarkParams.add(new Remark(tradeSettlement.getShopId(), tradeSettlement.getRemark()));
                }
            }
        }

        return JsonHelper.parseObj2Json(remarkParams);
    }

    public String getInvoiceParams() {
        return JsonHelper.parseObj2Json(invoice);
    }

    public int isService() {
        return type == TYPE_SHOP ? 1 : 0;
    }

    public int isMarkets() {
        return type == TYPE_MARKETS ? 1 : 0;
    }

    public int isOversea() {
        return type == TYPE_OVERSEA ? 1 : 0;
    }

    private int type;
    private long timeout;
    private double totalAmount;
    private double payAmount;
    private boolean isStorePay = false;
    private double unpaidTotalAmount;

    private PaymentBillVO paymentBillVO;

    private String goodsId;// 服务类商品Id
    private String couponId;
    private String couponCode;
    private double discountFree;

    @CartModeType
    private String mode;
    private String addressId;
    private String cardId;
    private String shopId;
    private String shopName;
    private String md5_cart_info;
    private String paymentType;
    private String mobile;
    private List<TradeSettlement> tradeSettlementList;
    @InvoiceMakeType
    private String makeInvoiceType;
    private InvoiceVat invoice;

    private int isPickup;
    private long deliveryTime;

    public double getDiscountFree() {
        return discountFree;
    }

    public void setDiscountFree(double discountFree) {
        this.discountFree = discountFree;
    }

    public String getCouponId() {
        return couponId;
    }

    public void setCouponId(String couponId) {
        this.couponId = couponId;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public String getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(String goodsId) {
        this.goodsId = goodsId;
    }

    public String getCardId() {
        return cardId;
    }

    public void setCardId(String cardId) {
        this.cardId = cardId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public int getIsPickup() {
        return isPickup;
    }

    public void setIsPickup(int isPickup) {
        this.isPickup = isPickup;
    }

    public long getDeliveryTime() {
        return deliveryTime;
    }

    public void setDeliveryTime(long deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getMakeInvoiceType() {
        return makeInvoiceType;
    }

    public void setMakeInvoiceType(@InvoiceMakeType String makeInvoiceType) {
        this.makeInvoiceType = makeInvoiceType;
    }

    public InvoiceVat getInvoice() {
        return invoice;
    }

    public void setInvoice(InvoiceVat invoice) {
        this.invoice = invoice;
    }

    private DeliveryTimeInfo deliveryTimeInfo;

    public String getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(@CartModeType String mode) {
        this.mode = mode;
    }

    public String getMd5_cart_info() {
        return md5_cart_info;
    }

    public void setMd5_cart_info(String md5_cart_info) {
        this.md5_cart_info = md5_cart_info;
    }

    public List<TradeSettlement> getTradeSettlementList() {
        return tradeSettlementList;
    }

    public void setTradeSettlementList(List<TradeSettlement> tradeSettlementList) {
        this.tradeSettlementList = tradeSettlementList;
    }

    public Trade() {
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public PaymentBillVO getPaymentBillVO() {
        return paymentBillVO;
    }

    public void setPaymentBillVO(PaymentBillVO paymentBillVO) {
        this.paymentBillVO = paymentBillVO;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
        this.unpaidTotalAmount = totalAmount;
    }

    public double getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(double payAmount) {
        this.payAmount = payAmount;
        this.isStorePay = true;
    }

    public boolean getIsStorePay() {
        return isStorePay;
    }

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public long getTimeout() {
        return timeout;
    }

    public double getUnpaidTotalAmount() {
        return unpaidTotalAmount;
    }

    public void setUnpaidTotalAmount(double unpaidTotalAmount) {
        this.unpaidTotalAmount = unpaidTotalAmount;
    }

    public void setTimeout(long timeout) {
        this.timeout = timeout;
    }

    public String getAddressId() {
        return addressId;
    }

    public void setAddressId(String addressId) {
        this.addressId = addressId;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.type);
        dest.writeLong(this.timeout);
        dest.writeDouble(this.totalAmount);
        dest.writeDouble(this.unpaidTotalAmount);
        dest.writeDouble(this.discountFree);
        dest.writeString(this.mode);
        dest.writeString(this.addressId);
        dest.writeString(this.shopId);
        dest.writeString(this.shopName);
        dest.writeString(this.md5_cart_info);
        dest.writeString(this.paymentType);
        dest.writeString(this.mobile);
        dest.writeString(this.goodsId);
        dest.writeString(this.couponId);
        dest.writeString(this.couponCode);
        dest.writeTypedList(this.tradeSettlementList);
        dest.writeString(this.makeInvoiceType);
        dest.writeString(this.cardId);
        dest.writeParcelable(this.invoice, flags);
        dest.writeParcelable(this.deliveryTimeInfo, flags);
    }

    protected Trade(Parcel in) {
        this.type = in.readInt();
        this.timeout = in.readLong();
        this.totalAmount = in.readDouble();
        this.unpaidTotalAmount = in.readDouble();
        this.discountFree = in.readDouble();
        this.paymentBillVO = in.readParcelable(PaymentBillVO.class.getClassLoader());
        this.mode = in.readString();
        this.addressId = in.readString();
        this.shopId = in.readString();
        this.shopName = in.readString();
        this.md5_cart_info = in.readString();
        this.goodsId = in.readString();
        this.couponId = in.readString();
        this.couponCode = in.readString();
        this.paymentType = in.readString();
        this.mobile = in.readString();
        this.cardId = in.readString();
        this.tradeSettlementList = in.createTypedArrayList(TradeSettlement.CREATOR);
        this.makeInvoiceType = in.readString();
        this.invoice = in.readParcelable(InvoiceVat.class.getClassLoader());
        this.deliveryTimeInfo = in.readParcelable(DeliveryTimeInfo.class.getClassLoader());
    }

    public static final Creator<Trade> CREATOR = new Creator<Trade>() {
        @Override
        public Trade createFromParcel(Parcel source) {
            return new Trade(source);
        }

        @Override
        public Trade[] newArray(int size) {
            return new Trade[size];
        }
    };
}
