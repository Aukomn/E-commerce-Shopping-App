package cn.walmart.app.wemcategory.model;

import java.io.Serializable;
import java.util.List;

import cn.walmart.app.wemmodel.GoodModuleDataBean;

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
    // 划线价
    public Double strikeThroughPrice;

    public Long hermesId;
    public Integer hermesType;// 1400 新人价。1500秒杀价
    public Integer hermesSubType;

    public String hermesPriceTag;
    public Double stockNum;
    public Double hermesStockNum;
    public Double hermesTotalStockNum;
    public Object limitRule;
    public Object memberLimitAvailableQuantity;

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
    private List<GoodModuleDataBean.ListObj.ScriptBean> scripts;  // 角标

    // 售卖单位
    public String unit;

    // 优惠券和省钱卡, 这个才加券的标记
    public List<CouponTag> couponTagList;
    // 只有满减
    public List<OptionTag> optionTagList;

    public String spuId;
    public String spuName;

    public List<GoodModuleDataBean.ListObj.ScriptBean> getScripts() {
        return scripts;
    }

    public void setScripts(List<GoodModuleDataBean.ListObj.ScriptBean> scripts) {
        this.scripts = scripts;
    }

    public Long getMpId() {
        return mpId;
    }

    public static class OptionTag {
        public long id;
        public int subType;
        public String tagDesc;
        public String tagName;
        public String firstLevelTagDesc;
        public int type;
    }

    public static class CouponTag {
        public long id;
        // 是否省钱卡：0否，1是
        public Integer isInterestCard;
        // 用户是否可领取：(0-否，1-是)
        public int receivable;
        // 用户是否有券：(0-没有券，1-有券)
        public int hasCoupon;
        // 门店可用
        public int storeCanUse;

        public int subType;
        //标签
        public String tagName;
        // 标签描述
        public String tagDesc;
        public String firstLevelTagDesc;
        // 促销类型
        public int type;
    }
}