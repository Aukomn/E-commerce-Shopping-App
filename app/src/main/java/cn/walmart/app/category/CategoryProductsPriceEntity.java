package cn.walmart.app.category;

import java.io.Serializable;
import java.util.List;

public class CategoryProductsPriceEntity implements Serializable {

    public Long merchantId;
    public Long storeId;
    public Long mpId;
    public Long skuId;
    public Double salePriceWithTax;
    public Double salePriceWithoutTax;

    // 市场价
    public Double marketPrice;
    // 促销价
    public Double hermesPrice;
    // 会员价
    public Double memberPrice;

    public Long hermesId;
    public Integer hermesType;
    public Integer hermesSubType;

    public String hermesPriceTag;
    public Double stockNum;
    public Double hermesStockNum;
    public Double hermesTotalStockNum;
    public Object limitRule;
    public Object memberLimitAvailableQuantity;
    public Tags singleTagList;
    public Tags optionTagList;
    public Object serialProductVO;
    public Integer type;
    public Boolean canAddCart;
    public Object hermesStartTime;
    public Object hermesEndTime;
    public Object hermesStatus;
    public List<?> checkedCombine;
    public Object mpCombineGroup;
    public Object pointPriceVO;
    public Object totalExchangedNum;
    public Object presell;

    public String unit;

    public Long getMpId() {
        return mpId;
    }

    public static class Tags {
        public List<TagItem> items;
    }

    public static class TagItem {
        public int id;
        public String tagName;
        public String tagDesc;
        public int subTypeSort;
        public int subType;
    }
}