package com.yijiago.ecstore.category;

import java.io.Serializable;
import java.util.List;


public class CategoryProductsPriceEntity implements Serializable {

    public Long merchantId;
    public Long storeId;
    public Long mpId;
    public Long skuId;
    public Double salePriceWithTax;
    public Object salePriceWithoutTax;
    public Double marketPrice;
    public Object hermesPrice;
    public Object memberPrice;
    public Object hermesId;
    public Object hermesType;
    public Object hermesSubType;
    public Object hermesPriceTag;
    public Double stockNum;
    public Object hermesStockNum;
    public Object hermesTotalStockNum;
    public Object limitRule;
    public Object memberLimitAvailableQuantity;
    public Object singleTagList;
    public Object optionTagList;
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
    public Double livePrice;
}