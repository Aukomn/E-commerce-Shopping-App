package com.yijiago.ecstore.category;

import com.blankj.utilcode.util.StringUtils;
import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.yijiago.ecstore.platform.search.bean.SearchEntity;

import java.io.Serializable;
import java.util.List;

public class CategoryProductEntity implements MultiItemEntity, Serializable {

    @Override
    public int getItemType() {
        return StringUtils.isEmpty(mpName) && StringUtils.isEmpty(picUrl) ? 0 : 1;
    }

    public Long mpId;
    public String code;
    public String mpName;
    public Integer type;
    public Object brandId;
    public Object brandName;
    public Long categoryId;
    public String categoryName;
    public Object merchantSeriesId;
    public Integer typeOfProduct;
    public Object companyId;
    public Long merchantId;
    public String merchantName;
    public Object merchantType;
    public Long storeId;
    public String storeName;
    public Object storeType;
    public Object storeTypeStr;
    public Object storeLogoUrl;
    public Object saleType;
    public Double price;
    public Object distance;
    public Object storeRate;
    public Long distributionPrice;
    public Double minPrice;
    public Object distributionTime;
    public Double marketPrice;
    public Double stockNum;
    public String picUrl;
    public String channelCode;

    public Integer lackOfStock;
    public String titleIconTexts;
    public String titleIconUrls;
    public String mpSalesVolume;
    public Object volume4sale;
    public Object isAreaSale;
    public Object commentInfo;
    public List<ScriptsDTO> scripts;
    public Object attrVOS;
    public Object sellingPoints;
    public Object englishName;
    public Object combineType;
    public Object rank;
    public Object artNo;
    public Object pointVolume4sale;
    public Object liveStatus;
    public Object storeInfo;
    public Object communityGroupSubType;
    public Object communityGroupId;
    public Object cmsmoduleId;

    public static class ScriptsDTO {
        public Integer displayType;
        public String scriptName;
        public String scriptIconUrl;
    }

    public double getPrice() {
        if (price == null) {
            return 0;
        }
        return price.doubleValue();
    }


}
