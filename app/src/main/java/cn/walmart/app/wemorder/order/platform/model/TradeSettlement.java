package cn.walmart.app.wemorder.order.platform.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * 交易订单结算
 */
public class TradeSettlement implements Parcelable {

    private String shopId;
    private String shopName;
    private String shopType;
    private String shippingType;
    private String remark;

    public TradeSettlement() {
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String mark) {
        this.remark = mark;
    }

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getShopType() {
        return shopType;
    }

    public void setShopType(String shopType) {
        this.shopType = shopType;
    }

    public String getShippingType() {
        return shippingType;
    }

    public void setShippingType(String shippingType) {
        this.shippingType = shippingType;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.shopId);
        dest.writeString(this.shopName);
        dest.writeString(this.shippingType);
        dest.writeString(this.remark);
    }

    protected TradeSettlement(Parcel in) {
        this.shopId = in.readString();
        this.shopName = in.readString();
        this.shippingType = in.readString();
        this.remark = in.readString();
    }

    public static final Creator<TradeSettlement> CREATOR = new Creator<TradeSettlement>() {
        @Override
        public TradeSettlement createFromParcel(Parcel source) {
            return new TradeSettlement(source);
        }

        @Override
        public TradeSettlement[] newArray(int size) {
            return new TradeSettlement[size];
        }
    };
}
