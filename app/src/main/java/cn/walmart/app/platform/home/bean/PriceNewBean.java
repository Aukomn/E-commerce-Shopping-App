package cn.walmart.app.platform.home.bean;

import java.util.List;

public class PriceNewBean {

    private String code;
    private String message;
    private List<Data> data;
    private boolean success;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public void setData(List<Data> data) {
        this.data = data;
    }
    public List<Data> getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

    public static class Data {

        private long merchantId;
        private long storeId;
        private long mpId;
        private long skuId;
        private double salePriceWithTax;  // 零售价含税
        private String salePriceWithoutTax;
        private int marketPrice;
        private String hermesPrice;   //  促销价
        private String memberPrice;   //  会员价
        private String hermesId;
        private String hermesType;
        private String hermesSubType;
        private String hermesPriceTag;
        private int stockNum;
        private String hermesStockNum;
        private String hermesTotalStockNum;
        private String limitRule;
        private String memberLimitAvailableQuantity;
        private String singleTagList;
        private String optionTagList;
        private String serialProductVO;
        private int type;
        private boolean canAddCart;
        private String hermesStartTime;
        private String hermesEndTime;
        private String hermesStatus;
        private List<String> checkedCombine;
        private String mpCombineGroup;
        private String pointPriceVO;
        private String totalExchangedNum;
        private String presell;
        private double livePrice;

        private String strikeThroughPrice; // NEW:划线价（null则不展示）

        private List<CouponTag> couponTagList;  // 优惠券list

        private String unit;  //  销售计量单位

        public String getStrikeThroughPrice() {
            return strikeThroughPrice;
        }

        public void setStrikeThroughPrice(String strikeThroughPrice) {
            this.strikeThroughPrice = strikeThroughPrice;
        }

        public List<CouponTag> getCouponTagList() {
            return couponTagList;
        }

        public void setCouponTagList(List<CouponTag> couponTagList) {
            this.couponTagList = couponTagList;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }
        public long getMerchantId() {
            return merchantId;
        }

        public void setStoreId(long storeId) {
            this.storeId = storeId;
        }
        public long getStoreId() {
            return storeId;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }
        public long getMpId() {
            return mpId;
        }

        public void setSkuId(long skuId) {
            this.skuId = skuId;
        }
        public long getSkuId() {
            return skuId;
        }

        public void setSalePriceWithTax(double salePriceWithTax) {
            this.salePriceWithTax = salePriceWithTax;
        }
        public double getSalePriceWithTax() {
            return salePriceWithTax;
        }

        public void setSalePriceWithoutTax(String salePriceWithoutTax) {
            this.salePriceWithoutTax = salePriceWithoutTax;
        }
        public String getSalePriceWithoutTax() {
            return salePriceWithoutTax;
        }

        public void setMarketPrice(int marketPrice) {
            this.marketPrice = marketPrice;
        }
        public int getMarketPrice() {
            return marketPrice;
        }

        public void setHermesPrice(String hermesPrice) {
            this.hermesPrice = hermesPrice;
        }
        public String getHermesPrice() {
            return hermesPrice;
        }

        public void setMemberPrice(String memberPrice) {
            this.memberPrice = memberPrice;
        }
        public String getMemberPrice() {
            return memberPrice;
        }

        public void setHermesId(String hermesId) {
            this.hermesId = hermesId;
        }
        public String getHermesId() {
            return hermesId;
        }

        public void setHermesType(String hermesType) {
            this.hermesType = hermesType;
        }
        public String getHermesType() {
            return hermesType;
        }

        public void setHermesSubType(String hermesSubType) {
            this.hermesSubType = hermesSubType;
        }
        public String getHermesSubType() {
            return hermesSubType;
        }

        public void setHermesPriceTag(String hermesPriceTag) {
            this.hermesPriceTag = hermesPriceTag;
        }
        public String getHermesPriceTag() {
            return hermesPriceTag;
        }

        public void setStockNum(int stockNum) {
            this.stockNum = stockNum;
        }
        public int getStockNum() {
            return stockNum;
        }

        public void setHermesStockNum(String hermesStockNum) {
            this.hermesStockNum = hermesStockNum;
        }
        public String getHermesStockNum() {
            return hermesStockNum;
        }

        public void setHermesTotalStockNum(String hermesTotalStockNum) {
            this.hermesTotalStockNum = hermesTotalStockNum;
        }
        public String getHermesTotalStockNum() {
            return hermesTotalStockNum;
        }

        public void setLimitRule(String limitRule) {
            this.limitRule = limitRule;
        }
        public String getLimitRule() {
            return limitRule;
        }

        public void setMemberLimitAvailableQuantity(String memberLimitAvailableQuantity) {
            this.memberLimitAvailableQuantity = memberLimitAvailableQuantity;
        }
        public String getMemberLimitAvailableQuantity() {
            return memberLimitAvailableQuantity;
        }

        public void setSingleTagList(String singleTagList) {
            this.singleTagList = singleTagList;
        }
        public String getSingleTagList() {
            return singleTagList;
        }

        public void setOptionTagList(String optionTagList) {
            this.optionTagList = optionTagList;
        }
        public String getOptionTagList() {
            return optionTagList;
        }

        public void setSerialProductVO(String serialProductVO) {
            this.serialProductVO = serialProductVO;
        }
        public String getSerialProductVO() {
            return serialProductVO;
        }

        public void setType(int type) {
            this.type = type;
        }
        public int getType() {
            return type;
        }

        public void setCanAddCart(boolean canAddCart) {
            this.canAddCart = canAddCart;
        }
        public boolean getCanAddCart() {
            return canAddCart;
        }

        public void setHermesStartTime(String hermesStartTime) {
            this.hermesStartTime = hermesStartTime;
        }
        public String getHermesStartTime() {
            return hermesStartTime;
        }

        public void setHermesEndTime(String hermesEndTime) {
            this.hermesEndTime = hermesEndTime;
        }
        public String getHermesEndTime() {
            return hermesEndTime;
        }

        public void setHermesStatus(String hermesStatus) {
            this.hermesStatus = hermesStatus;
        }
        public String getHermesStatus() {
            return hermesStatus;
        }

        public void setCheckedCombine(List<String> checkedCombine) {
            this.checkedCombine = checkedCombine;
        }
        public List<String> getCheckedCombine() {
            return checkedCombine;
        }

        public void setMpCombineGroup(String mpCombineGroup) {
            this.mpCombineGroup = mpCombineGroup;
        }
        public String getMpCombineGroup() {
            return mpCombineGroup;
        }

        public void setPointPriceVO(String pointPriceVO) {
            this.pointPriceVO = pointPriceVO;
        }
        public String getPointPriceVO() {
            return pointPriceVO;
        }

        public void setTotalExchangedNum(String totalExchangedNum) {
            this.totalExchangedNum = totalExchangedNum;
        }
        public String getTotalExchangedNum() {
            return totalExchangedNum;
        }

        public void setPresell(String presell) {
            this.presell = presell;
        }
        public String getPresell() {
            return presell;
        }

        public void setLivePrice(double livePrice) {
            this.livePrice = livePrice;
        }
        public double getLivePrice() {
            return livePrice;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public class CouponTag{
            private int appCanUse; // APP可用
            private int couponScope;
            private int hasCoupon; // 用户是否有券：(0-没有券，1-有券)
            private String id;  // 促销ID
            private String interestCardTag; // 省钱卡标签
            private int isInterestCard; //是否省钱卡：0否，1是
            private int receivable;  //用户是否可领取：(0-否，1-是)
            private String stackingCouponTypeList;  //可叠加的优惠券类型列表：2全场券，21商品券
            private int storeCanUse; //门店可用
            private int subType; //促销子类型
            private String tagDesc; //标签描述
            private String tagName; //标签
            private int type; //促销类型

            public int getAppCanUse() {
                return appCanUse;
            }

            public void setAppCanUse(int appCanUse) {
                this.appCanUse = appCanUse;
            }

            public int getCouponScope() {
                return couponScope;
            }

            public void setCouponScope(int couponScope) {
                this.couponScope = couponScope;
            }

            public int getHasCoupon() {
                return hasCoupon;
            }

            public void setHasCoupon(int hasCoupon) {
                this.hasCoupon = hasCoupon;
            }

            public String getId() {
                return id;
            }

            public void setId(String id) {
                this.id = id;
            }

            public String getInterestCardTag() {
                return interestCardTag;
            }

            public void setInterestCardTag(String interestCardTag) {
                this.interestCardTag = interestCardTag;
            }

            public int getIsInterestCard() {
                return isInterestCard;
            }

            public void setIsInterestCard(int isInterestCard) {
                this.isInterestCard = isInterestCard;
            }

            public int getReceivable() {
                return receivable;
            }

            public void setReceivable(int receivable) {
                this.receivable = receivable;
            }

            public String getStackingCouponTypeList() {
                return stackingCouponTypeList;
            }

            public void setStackingCouponTypeList(String stackingCouponTypeList) {
                this.stackingCouponTypeList = stackingCouponTypeList;
            }

            public int getStoreCanUse() {
                return storeCanUse;
            }

            public void setStoreCanUse(int storeCanUse) {
                this.storeCanUse = storeCanUse;
            }

            public int getSubType() {
                return subType;
            }

            public void setSubType(int subType) {
                this.subType = subType;
            }

            public String getTagDesc() {
                return tagDesc;
            }

            public void setTagDesc(String tagDesc) {
                this.tagDesc = tagDesc;
            }

            public String getTagName() {
                return tagName;
            }

            public void setTagName(String tagName) {
                this.tagName = tagName;
            }

            public int getType() {
                return type;
            }

            public void setType(int type) {
                this.type = type;
            }
        }
    }

}
