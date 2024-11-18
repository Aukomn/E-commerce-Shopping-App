package com.yijiago.ecstore.platform.usercenter.bean;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.List;

public class InvoicingListBean {

    private List<ListObj> listObj;
    private int total;
    public void setListObj(List<ListObj> listObj) {
        this.listObj = listObj;
    }
    public List<ListObj> getListObj() {
        return listObj;
    }

    public void setTotal(int total) {
        this.total = total;
    }
    public int getTotal() {
        return total;
    }

    public static class ListObj implements Parcelable {

        public ListObj() {

        }

        private String buyerAccount;
        private String buyerAddress;
        private String buyerName;
        private String buyerPhone;
        private String buyerTaxNum;
        private String buyerTel;
        private String callBackUrl;
        private String checker;
        private String clerk;
        private String companyId;
        private String createTime;
        private String email;
        private int headerType;
        private long id;
        private long invoiceDate;
        private String invoiceLine;
        private String invoiceSerialNum;
        private String invoiceType;
        private String isDeleted;
        private String listFlag;
        private String orderNo;
        private String payee;
        private double price;
        private String proxyInvoiceFlag;
        private int pushMode;
        private String remark;
        private String specificFactor;
        private String updateTime;
        private long userId;
        public void setBuyerAccount(String buyerAccount) {
            this.buyerAccount = buyerAccount;
        }
        public String getBuyerAccount() {
            return buyerAccount;
        }

        public void setBuyerAddress(String buyerAddress) {
            this.buyerAddress = buyerAddress;
        }
        public String getBuyerAddress() {
            return buyerAddress;
        }

        public void setBuyerName(String buyerName) {
            this.buyerName = buyerName;
        }
        public String getBuyerName() {
            return buyerName;
        }

        public void setBuyerPhone(String buyerPhone) {
            this.buyerPhone = buyerPhone;
        }
        public String getBuyerPhone() {
            return buyerPhone;
        }

        public void setBuyerTaxNum(String buyerTaxNum) {
            this.buyerTaxNum = buyerTaxNum;
        }
        public String getBuyerTaxNum() {
            return buyerTaxNum;
        }

        public void setBuyerTel(String buyerTel) {
            this.buyerTel = buyerTel;
        }
        public String getBuyerTel() {
            return buyerTel;
        }

        public void setCallBackUrl(String callBackUrl) {
            this.callBackUrl = callBackUrl;
        }
        public String getCallBackUrl() {
            return callBackUrl;
        }

        public void setChecker(String checker) {
            this.checker = checker;
        }
        public String getChecker() {
            return checker;
        }

        public void setClerk(String clerk) {
            this.clerk = clerk;
        }
        public String getClerk() {
            return clerk;
        }

        public void setCompanyId(String companyId) {
            this.companyId = companyId;
        }
        public String getCompanyId() {
            return companyId;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }
        public String getCreateTime() {
            return createTime;
        }

        public void setEmail(String email) {
            this.email = email;
        }
        public String getEmail() {
            return email;
        }

        public void setHeaderType(int headerType) {
            this.headerType = headerType;
        }
        public int getHeaderType() {
            return headerType;
        }

        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setInvoiceDate(long invoiceDate) {
            this.invoiceDate = invoiceDate;
        }
        public long getInvoiceDate() {
            return invoiceDate;
        }

        public void setInvoiceLine(String invoiceLine) {
            this.invoiceLine = invoiceLine;
        }
        public String getInvoiceLine() {
            return invoiceLine;
        }

        public void setInvoiceSerialNum(String invoiceSerialNum) {
            this.invoiceSerialNum = invoiceSerialNum;
        }
        public String getInvoiceSerialNum() {
            return invoiceSerialNum;
        }

        public void setInvoiceType(String invoiceType) {
            this.invoiceType = invoiceType;
        }
        public String getInvoiceType() {
            return invoiceType;
        }

        public void setIsDeleted(String isDeleted) {
            this.isDeleted = isDeleted;
        }
        public String getIsDeleted() {
            return isDeleted;
        }

        public void setListFlag(String listFlag) {
            this.listFlag = listFlag;
        }
        public String getListFlag() {
            return listFlag;
        }

        public void setOrderNo(String orderNo) {
            this.orderNo = orderNo;
        }
        public String getOrderNo() {
            return orderNo;
        }

        public void setPayee(String payee) {
            this.payee = payee;
        }
        public String getPayee() {
            return payee;
        }

        public void setPrice(double price) {
            this.price = price;
        }
        public double getPrice() {
            return price;
        }

        public void setProxyInvoiceFlag(String proxyInvoiceFlag) {
            this.proxyInvoiceFlag = proxyInvoiceFlag;
        }
        public String getProxyInvoiceFlag() {
            return proxyInvoiceFlag;
        }

        public void setPushMode(int pushMode) {
            this.pushMode = pushMode;
        }
        public int getPushMode() {
            return pushMode;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }
        public String getRemark() {
            return remark;
        }

        public void setSpecificFactor(String specificFactor) {
            this.specificFactor = specificFactor;
        }
        public String getSpecificFactor() {
            return specificFactor;
        }

        public void setUpdateTime(String updateTime) {
            this.updateTime = updateTime;
        }
        public String getUpdateTime() {
            return updateTime;
        }

        public void setUserId(long userId) {
            this.userId = userId;
        }
        public long getUserId() {
            return userId;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeString(this.buyerAccount);
            dest.writeString(this.buyerAddress);
            dest.writeString(this.buyerName);
            dest.writeString(this.buyerPhone);
            dest.writeString(this.buyerTaxNum);
            dest.writeString(this.buyerTel);
            dest.writeString(this.createTime);
            dest.writeString(this.email);
            dest.writeString(this.remark);
            dest.writeString(this.orderNo);
            dest.writeInt(this.headerType);
            dest.writeInt(this.pushMode);
        }

        protected ListObj(Parcel in) {
            this.buyerAccount = in.readString();
            this.buyerAddress = in.readString();
            this.buyerName = in.readString();
            this.buyerPhone = in.readString();
            this.buyerTaxNum = in.readString();
            this.buyerTel = in.readString();
            this.createTime = in.readString();
            this.email = in.readString();
            this.remark = in.readString();
            this.orderNo = in.readString();
            this.headerType = in.readInt();
            this.pushMode = in.readInt();
        }

        @Override
        public int describeContents() {
            return 0;
        }

        public static final Creator<ListObj> CREATOR = new Creator<ListObj>() {
            @Override
            public ListObj createFromParcel(Parcel in) {
                return new ListObj(in);
            }

            @Override
            public ListObj[] newArray(int size) {
                return new ListObj[size];
            }
        };

    }

}
