package com.yijiago.ecstore.platform.usercenter.bean;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.List;

/**
 * 收货管理bean
 */
public class GroupReciverBean implements Parcelable {

    /**
     * code : 0
     * data : [{"deliveryTime":"2021-07-15 14:49:55","orderLogisticsTime":"2021-07-15 14:45:58","packageCode":"P2107151412541150004","packageStatus":3030,"packageStatusStr":"已派件","pictureList":["https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1625822533642_44.18736256088588_e474f0f3-76f9-4144-a191-11fcd0931cf6.png"],"productCname":"自提团测试商品1","singleProduct":1,"totalProductNum":1},{"deliveryTime":"2021-07-15 14:13:43","orderLogisticsTime":"2021-07-15 14:12:56","packageCode":"P2107151412541150000","packageStatus":3030,"packageStatusStr":"已派件","pictureList":["https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1625822533642_44.18736256088588_e474f0f3-76f9-4144-a191-11fcd0931cf6.png"],"productCname":"自提团测试商品1","singleProduct":1,"totalProductNum":2}]
     * message : 成功
     * success : true
     * total : 2
     * totalPages : 0
     */

    private String code;
    private String message;
    private boolean success;
    private int total;
    private int totalPages;
    private List<ItemBean> data;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public List<ItemBean> getData() {
        return data;
    }

    public void setData(List<ItemBean> data) {
        this.data = data;
    }

    public static class ItemBean implements Parcelable {
        /**
         * deliveryTime : 2021-07-15 14:49:55
         * orderLogisticsTime : 2021-07-15 14:45:58
         * packageCode : P2107151412541150004
         * packageStatus : 3030
         * packageStatusStr : 已派件
         * pictureList : ["https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1625822533642_44.18736256088588_e474f0f3-76f9-4144-a191-11fcd0931cf6.png"]
         * productCname : 自提团测试商品1
         * singleProduct : 1
         * totalProductNum : 1.0
         */

        private String deliveryTime;
        private String orderLogisticsTime;
        private String packageCode;
        private int packageStatus;
        private String packageStatusStr;
        private String productCname;
        private int singleProduct;
        private int totalProductNum;
        private List<String> pictureList;

        public String getDeliveryTime() {
            return deliveryTime;
        }

        public void setDeliveryTime(String deliveryTime) {
            this.deliveryTime = deliveryTime;
        }

        public String getOrderLogisticsTime() {
            return orderLogisticsTime;
        }

        public void setOrderLogisticsTime(String orderLogisticsTime) {
            this.orderLogisticsTime = orderLogisticsTime;
        }

        public String getPackageCode() {
            return packageCode;
        }

        public void setPackageCode(String packageCode) {
            this.packageCode = packageCode;
        }

        public int getPackageStatus() {
            return packageStatus;
        }

        public void setPackageStatus(int packageStatus) {
            this.packageStatus = packageStatus;
        }

        public String getPackageStatusStr() {
            return packageStatusStr;
        }

        public void setPackageStatusStr(String packageStatusStr) {
            this.packageStatusStr = packageStatusStr;
        }

        public String getProductCname() {
            return productCname;
        }

        public void setProductCname(String productCname) {
            this.productCname = productCname;
        }

        public int getSingleProduct() {
            return singleProduct;
        }

        public void setSingleProduct(int singleProduct) {
            this.singleProduct = singleProduct;
        }

        public int getTotalProductNum() {
            return totalProductNum;
        }

        public void setTotalProductNum(int totalProductNum) {
            this.totalProductNum = totalProductNum;
        }

        public List<String> getPictureList() {
            return pictureList;
        }

        public void setPictureList(List<String> pictureList) {
            this.pictureList = pictureList;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeString(this.deliveryTime);
            dest.writeString(this.orderLogisticsTime);
            dest.writeString(this.packageCode);
            dest.writeInt(this.packageStatus);
            dest.writeString(this.packageStatusStr);
            dest.writeString(this.productCname);
            dest.writeInt(this.singleProduct);
            dest.writeInt(this.totalProductNum);
            dest.writeStringList(this.pictureList);
        }

        public ItemBean() {
        }

        protected ItemBean(Parcel in) {
            this.deliveryTime = in.readString();
            this.orderLogisticsTime = in.readString();
            this.packageCode = in.readString();
            this.packageStatus = in.readInt();
            this.packageStatusStr = in.readString();
            this.productCname = in.readString();
            this.singleProduct = in.readInt();
            this.totalProductNum = in.readInt();
            this.pictureList = in.createStringArrayList();
        }

        public static final Creator<ItemBean> CREATOR = new Creator<ItemBean>() {
            @Override
            public ItemBean createFromParcel(Parcel source) {
                return new ItemBean(source);
            }

            @Override
            public ItemBean[] newArray(int size) {
                return new ItemBean[size];
            }
        };
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.code);
        dest.writeString(this.message);
        dest.writeByte(this.success ? (byte) 1 : (byte) 0);
        dest.writeInt(this.total);
        dest.writeInt(this.totalPages);
        dest.writeList(this.data);
    }

    public GroupReciverBean() {
    }

    protected GroupReciverBean(Parcel in) {
        this.code = in.readString();
        this.message = in.readString();
        this.success = in.readByte() != 0;
        this.total = in.readInt();
        this.totalPages = in.readInt();
        this.data = new ArrayList<ItemBean>();
        in.readList(this.data, ItemBean.class.getClassLoader());
    }

    public static final Parcelable.Creator<GroupReciverBean> CREATOR = new Parcelable.Creator<GroupReciverBean>() {
        @Override
        public GroupReciverBean createFromParcel(Parcel source) {
            return new GroupReciverBean(source);
        }

        @Override
        public GroupReciverBean[] newArray(int size) {
            return new GroupReciverBean[size];
        }
    };
}
