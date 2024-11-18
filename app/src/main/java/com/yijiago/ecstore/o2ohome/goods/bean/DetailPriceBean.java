package com.yijiago.ecstore.o2ohome.goods.bean;

import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;

import java.util.List;

public class DetailPriceBean {

    private List<Plist> plist;
    private long timestamp;

    public void setPlist(List<Plist> plist) {
        this.plist = plist;
    }

    public List<Plist> getPlist() {
        return plist;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public long getTimestamp() {
        return timestamp;
    }


    public class Plist {

        private long mpId;
        private String price;
        private String membershipPrice;
        private double marketPrice;//市场价==吊牌价,划线价
        private int tax;
        private double originalPrice;
        private int stockNum;//商品库存
        private String stockText;//商品库存显示文字
        private String packagePrice;
        private int lackOfStock;//库存状态 1 为紧张 0则否
        private String promotionType;
        private double promotionPrice;
        private int preferentialPrice;//优惠价格(原价-促销价)
        private String promotionId;
        private List<PromotionIcon> promotionIcon;
        private List<String> promotionIconUrls;
        private List<String> promotionIconTexts;
        private String promotionStartTime;
        private String promotionEndTime;
        private int isSeckill;
        private int individualLimitNum;
        private int totalLimitNum;
        private double memberPrice;
        private String availablePriceText;
        private String managementState;
        private int isPresell;
        private String presellDownPrice;
        private String presellOffsetPrice;
        private String presellTotalPrice;
        private String balancePayment;
        private String presellBookedNum;
        private double highestPrice;
        private int volume4sale;//销量
        private String groupId;
        private String ingredients;
        private String childProducts;
        private String subAddPrice;
        private int ingredientFloatPrice;
        private String type;
        private int orderStartNum;
        private int orderMultiple;
        private double availablePrice;
        private String pointPrice;
        private TypeOfOperationBean typeOfOperation;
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

        public TypeOfOperationBean getTypeOfOperation() {
            return typeOfOperation;
        }

        public void setTypeOfOperation(TypeOfOperationBean typeOfOperation) {
            this.typeOfOperation = typeOfOperation;
        }

        public String getPackagePrice() {
            return packagePrice;
        }

        public Plist setPackagePrice(String packagePrice) {
            this.packagePrice = packagePrice;
            return this;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }

        public long getMpId() {
            return mpId;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getPrice() {
            return price;
        }

        public void setMembershipPrice(String membershipPrice) {
            this.membershipPrice = membershipPrice;
        }

        public String getMembershipPrice() {
            return membershipPrice;
        }

        public void setMarketPrice(double marketPrice) {
            this.marketPrice = marketPrice;
        }

        public double getMarketPrice() {
            return marketPrice;
        }

        public void setTax(int tax) {
            this.tax = tax;
        }

        public int getTax() {
            return tax;
        }

        public void setOriginalPrice(double originalPrice) {
            this.originalPrice = originalPrice;
        }

        public double getOriginalPrice() {
            return originalPrice;
        }

        public void setStockNum(int stockNum) {
            this.stockNum = stockNum;
        }

        public int getStockNum() {
            return stockNum;
        }

        public void setStockText(String stockText) {
            this.stockText = stockText;
        }

        public String getStockText() {
            return stockText;
        }

        public void setLackOfStock(int lackOfStock) {
            this.lackOfStock = lackOfStock;
        }

        public int getLackOfStock() {
            return lackOfStock;
        }

        public void setPromotionType(String promotionType) {
            this.promotionType = promotionType;
        }

        public String getPromotionType() {
            return promotionType;
        }

        public void setPromotionPrice(double promotionPrice) {
            this.promotionPrice = promotionPrice;
        }

        public double getPromotionPrice() {
            return promotionPrice;
        }

        public void setPreferentialPrice(int preferentialPrice) {
            this.preferentialPrice = preferentialPrice;
        }

        public int getPreferentialPrice() {
            return preferentialPrice;
        }

        public void setPromotionId(String promotionId) {
            this.promotionId = promotionId;
        }

        public String getPromotionId() {
            return promotionId;
        }

        public void setPromotionIcon(List<PromotionIcon> promotionIcon) {
            this.promotionIcon = promotionIcon;
        }

        public List<PromotionIcon> getPromotionIcon() {
            return promotionIcon;
        }

        public void setPromotionIconUrls(List<String> promotionIconUrls) {
            this.promotionIconUrls = promotionIconUrls;
        }

        public List<String> getPromotionIconUrls() {
            return promotionIconUrls;
        }

        public void setPromotionIconTexts(List<String> promotionIconTexts) {
            this.promotionIconTexts = promotionIconTexts;
        }

        public List<String> getPromotionIconTexts() {
            return promotionIconTexts;
        }

        public void setPromotionStartTime(String promotionStartTime) {
            this.promotionStartTime = promotionStartTime;
        }

        public String getPromotionStartTime() {
            return promotionStartTime;
        }

        public void setPromotionEndTime(String promotionEndTime) {
            this.promotionEndTime = promotionEndTime;
        }

        public String getPromotionEndTime() {
            return promotionEndTime;
        }

        public void setIsSeckill(int isSeckill) {
            this.isSeckill = isSeckill;
        }

        public int getIsSeckill() {
            return isSeckill;
        }

        public void setIndividualLimitNum(int individualLimitNum) {
            this.individualLimitNum = individualLimitNum;
        }

        public int getIndividualLimitNum() {
            return individualLimitNum;
        }

        public void setTotalLimitNum(int totalLimitNum) {
            this.totalLimitNum = totalLimitNum;
        }

        public int getTotalLimitNum() {
            return totalLimitNum;
        }

        public void setMemberPrice(double memberPrice) {
            this.memberPrice = memberPrice;
        }

        public double getMemberPrice() {
            return memberPrice;
        }

        public void setAvailablePriceText(String availablePriceText) {
            this.availablePriceText = availablePriceText;
        }

        public String getAvailablePriceText() {
            return availablePriceText;
        }

        public void setManagementState(String managementState) {
            this.managementState = managementState;
        }

        public String getManagementState() {
            return managementState;
        }

        public void setIsPresell(int isPresell) {
            this.isPresell = isPresell;
        }

        public int getIsPresell() {
            return isPresell;
        }

        public void setPresellDownPrice(String presellDownPrice) {
            this.presellDownPrice = presellDownPrice;
        }

        public String getPresellDownPrice() {
            return presellDownPrice;
        }

        public void setPresellOffsetPrice(String presellOffsetPrice) {
            this.presellOffsetPrice = presellOffsetPrice;
        }

        public String getPresellOffsetPrice() {
            return presellOffsetPrice;
        }

        public void setPresellTotalPrice(String presellTotalPrice) {
            this.presellTotalPrice = presellTotalPrice;
        }

        public String getPresellTotalPrice() {
            return presellTotalPrice;
        }

        public void setBalancePayment(String balancePayment) {
            this.balancePayment = balancePayment;
        }

        public String getBalancePayment() {
            return balancePayment;
        }

        public void setPresellBookedNum(String presellBookedNum) {
            this.presellBookedNum = presellBookedNum;
        }

        public String getPresellBookedNum() {
            return presellBookedNum;
        }

        public void setHighestPrice(double highestPrice) {
            this.highestPrice = highestPrice;
        }

        public double getHighestPrice() {
            return highestPrice;
        }

        public void setVolume4sale(int volume4sale) {
            this.volume4sale = volume4sale;
        }

        public int getVolume4sale() {
            return volume4sale;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }

        public String getGroupId() {
            return groupId;
        }

        public void setIngredients(String ingredients) {
            this.ingredients = ingredients;
        }

        public String getIngredients() {
            return ingredients;
        }

        public void setChildProducts(String childProducts) {
            this.childProducts = childProducts;
        }

        public String getChildProducts() {
            return childProducts;
        }

        public void setSubAddPrice(String subAddPrice) {
            this.subAddPrice = subAddPrice;
        }

        public String getSubAddPrice() {
            return subAddPrice;
        }

        public void setIngredientFloatPrice(int ingredientFloatPrice) {
            this.ingredientFloatPrice = ingredientFloatPrice;
        }

        public int getIngredientFloatPrice() {
            return ingredientFloatPrice;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getType() {
            return type;
        }

        public void setOrderStartNum(int orderStartNum) {
            this.orderStartNum = orderStartNum;
        }

        public int getOrderStartNum() {
            return orderStartNum;
        }

        public void setOrderMultiple(int orderMultiple) {
            this.orderMultiple = orderMultiple;
        }

        public int getOrderMultiple() {
            return orderMultiple;
        }

        public void setAvailablePrice(double availablePrice) {
            this.availablePrice = availablePrice;
        }

        public double getAvailablePrice() {
            return availablePrice;
        }

        public void setPointPrice(String pointPrice) {
            this.pointPrice = pointPrice;
        }

        public String getPointPrice() {
            return pointPrice;
        }

    }

}
