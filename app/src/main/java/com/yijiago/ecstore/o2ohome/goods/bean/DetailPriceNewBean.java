package com.yijiago.ecstore.o2ohome.goods.bean;

import com.google.gson.annotations.SerializedName;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;

import java.util.List;

public class DetailPriceNewBean {

    private List<PlistBean> plist;

    public List<PlistBean> getPlist() {
        return plist;
    }

    public void setPlist(List<PlistBean> plist) {
        this.plist = plist;
    }

    public static class PlistBean {

        private TypeOfOperationBean typeOfOperation;

        private long mpId;

        private double originalPrice;
        private double marketPrice;
//        @SerializedName("availablePrice")
        private double price;
        private double availablePrice;
        private int stockNum;
        private String packagePrice;
        private double commissionAmount;//分销商品分享赚

        private double selfCommissionAmount;//分销商品自购返

        public void setSelfCommissionAmount(double selfCommissionAmount) {
            this.selfCommissionAmount = selfCommissionAmount;
        }

        public double getSelfCommissionAmount() {
            return selfCommissionAmount;
        }

        public void setCommissionAmount(double commissionAmount) {
            this.commissionAmount = commissionAmount;
        }

        public double getCommissionAmount() {
            return commissionAmount;
        }

        public String getPackagePrice() {
            return packagePrice;
        }

        public void setPackagePrice(String packagePrice) {
            this.packagePrice = packagePrice;
        }

        private List<PromotionIcon> promotionIcon;

        public TypeOfOperationBean getTypeOfOperation() {
            return typeOfOperation;
        }

        public void setTypeOfOperation(TypeOfOperationBean typeOfOperation) {
            this.typeOfOperation = typeOfOperation;
        }

        public double getAvailablePrice() {
            return availablePrice;
        }

        public void setAvailablePrice(double availablePrice) {
            this.availablePrice = availablePrice;
        }

        public long getMpId() {
            return mpId;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }

        public double getOriginalPrice() {
            return originalPrice;
        }

        public void setOriginalPrice(double originalPrice) {
            this.originalPrice = originalPrice;
        }

        public double getMarketPrice() {
            return marketPrice;
        }

        public void setMarketPrice(double marketPrice) {
            this.marketPrice = marketPrice;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public List<PromotionIcon> getPromotionIcon() {
            return promotionIcon;
        }

        public void setPromotionIcon(List<PromotionIcon> promotionIcon) {
            this.promotionIcon = promotionIcon;
        }

        public int getStockNum() {
            return stockNum;
        }

        public void setStockNum(int stockNum) {
            this.stockNum = stockNum;
        }
    }

}
