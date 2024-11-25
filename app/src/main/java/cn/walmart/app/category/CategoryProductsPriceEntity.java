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
    public Double marketPrice;
    public Double hermesPrice;
    public Double memberPrice;
    public Long hermesId;
    public Integer hermesType;
    public Integer hermesSubType;
    //TODO
    public Object hermesPriceTag;
    public Double stockNum;
    public Double hermesStockNum;
    public Double hermesTotalStockNum;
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