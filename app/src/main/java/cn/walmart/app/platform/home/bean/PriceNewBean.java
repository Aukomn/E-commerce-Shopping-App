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

        private String unit;  //  销售计量单位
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
    }

}
