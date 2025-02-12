package cn.walmart.app.wemcategory.model;

import com.blankj.utilcode.util.StringUtils;
import com.chad.library.adapter.base.entity.MultiItemEntity;

import java.io.Serializable;
import java.util.List;

public class CategoryProductEntity implements MultiItemEntity, Serializable {

    @Override
    public int getItemType() {
        if ("GUESS_LIKE".equals(categoryName)) {
            return -1;
        }
        if ("NO_MORE_DATA".equals(categoryName)) {
            return -2;
        }
        return StringUtils.isEmpty(mpName) && StringUtils.isEmpty(picUrl) ? 0 : 1;
    }

    public Long mpId;
    public String code;
    public String mpName;
    public String subtitle;
    public String picUrl;
    public Integer type;
    public Integer isRecommendedType;
    public Long brandId;
    public String brandName;
    public Long categoryId;
    public String categoryName;

    public Integer typeOfProduct;
    public Integer quantityInCart;

    public Long merchantId;
    public String merchantName;

    public Long storeId;
    public String storeName;

    public List<String> storeTags;
    public Object distance;

    public Double salePriceWithTax;
    public Double salePriceWithoutTax;
    // 市场价
    public Double marketPrice;
    // 促销价
    public Double hermesPrice;
    // 会员价
    public Double memberPrice;
    public Double strikeThroughPrice;

    public Double stockNum;

    // 只有满减
    public List<CategoryProductsPriceEntity.OptionTag> optionTagList;
    public String hermesPriceTag;
    public Integer hermesType;
    // 优惠券和省钱卡, 这个才加券的标记
    public List<CategoryProductsPriceEntity.CouponTag> couponTagList;

    public String unit;
    public int deliveryType;
    public String spuId;
    public String spuName;

    public String url60x60;
    public String url100x100;
    public String url120x120;
    public String url160x160;
    public String url220x220;
    public String url300x300;
    public String url300;
    public String url600;
    public String url1300;
    public String url400x400;
    public String url500x500;
    public String url800x800;

    public List<String> deliveryTags;

    public List<ScriptsDTO> scripts;
    public RecommendServiceBean recommendService;
    public boolean spuFlag;

    public boolean showAddAnimation = false;

    public static class ScriptsDTO {
        // 显示类型0、无 1、主图左上 2、主图右上  3、商品名称前 4、价格区
        public Integer displayType;
        public String scriptName;
        public String scriptIconUrl;
    }
    public static class RecommendServiceBean {
        // 显示类型0、无 1、主图左上 2、主图右上  3、商品名称前 4、价格区
        public String requestId;
        public String traceId;
        public String algId;
    }
}
