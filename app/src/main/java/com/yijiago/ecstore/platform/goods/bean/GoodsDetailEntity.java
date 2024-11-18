package com.yijiago.ecstore.platform.goods.bean;


import com.yijiago.ecstore.o2ohome.goods.bean.MerchantProductBean;

import java.util.List;

public class GoodsDetailEntity {

    public ProductVODTO productVO;
    public ProductInfoVODTO productInfoVO;
    public List<DescribeListDTO> describeList;
    public MerchantProdAftersaleInVODTO merchantProdAftersaleInVO;
    public List<MerchantProdMediaListDTO> merchantProdMediaList;

    public static class ProductVODTO {
        public Long id;
        public Long merchantId;
        public String merchantName;
        public Long merchantProductId;
        public String code;
        public Long parentId;
        public Integer sourceType;
        public Integer status;
        public String channelCode;
        public Long storeId;
        public Integer dataType;
        public Integer priceLevel;
        public Long firstShelfTime;
        public Integer typeOfProduct;
        public Integer canSale;
        public Object canSaleType;
        public Long refId;
        public Integer pricingMethod;
        public Object productVOList;
        public Long createTime;
        public Long updateTime;
        public Integer canTrace;
        public Object subtitle;
        public Object brandId;
        public Object title;
        public Object modelType;
        public Object productModel;
        public Long categoryId;
        public Double price;
        public Double marketPrice;
        public Double minPrice;
        public Double stockNum;

    }


    public static class ProductInfoVODTO {
        public Long id;
        public Object medicalGeneralName;
        public Object medicalAliasName;
        public Object medicalArchiveCode;
        public Object medicalGspType;
        public Object medicalPotionType;
        public Object medicalDrugType;
        public Object medicalInstrumentType;
        public Object medicalStorageType;
        public Object medicalInsuranceCode;
        public Object medicalMaintainType;
        public Object medicalMaintainMethod;
        public Object medicalManufacturer;
        public Object medicalApprovalNumber;
        public Object medicalManufactureApprovalNumber;
        public Object medicalManufactureApprovalExpiration;
        public Object medicalHealthyFoodApprovalCode;
        public Object medicalInstrumentApprovalCode;
        public Object medicalInstrumentManufacturerCode;
        public Object medicalInstrumentManufacturerExpiration;
        public Object medicalMonthExpiration;
        public Object medicalStandard;
        public Object medicalGmpCertificationNumber;
        public Object medicalGmpCertificationExpiration;
        public Object medicalInletNumber;
        public Object medicalInletExpiration;
        public Object medicalIsInlet;
        public Object medicalIsTraditional;
        public Object medicalIsPrescription;
        public Object medicalIsDoubleCheck;
        public Object medicalIsQualityAssurance;
        public Object medicalIsVisualCheck;
        public Object medicalIsPricePreserve;
        public Object medicalIsEphedrine;
        public Object medicalIsAntibiotics;
        public Object medicalIsAbortion;
        public Object merchantProdVolume;
        public Object shelflifeDays;
        public Object returnDays;
        public Object englishName;
        public Object merchantCategoryId;
        public Object grossWeight;
        public Object subtitle;
        public Object artNo;
        public Object replacementDays;
        public Object netWeight;
        public Object netWeightStart;
        public Object remark;
        public Object merchantProdLength;
        public Object merchantProdHeight;
        public Integer type;
        public String chineseName;
        public Object guaranteeDays;
        public Object merchantProdWidth;
        public Long saleCalcUnitId;
        public Long categoryId;
        public Object categoryName;
        public Object brandId;
        public Object brandName;
        public Integer warehouseType;
        public Object subtitleLan2;
        public Integer useType;
        public Integer machiningType;
        public Object combineType;
        public Object placeOriginName;
        public Object fastCode;
        public Object mpModel;
        public String categoryFullIdPath;
        public String categoryFullNamePath;
        public Object mainUnitId;
        public Object mainUnitName;
        public Object mainUnitCode;
        public Object conversionRate;
        public Object conversionValue;
        public Long createTime;
        public Object updateTime;
        public Integer isInvoice;
        public Integer isForceInvoice;
        public Integer isVatInvoice;
        public Integer expiryDateType;
        public Object expiryDateValue;
        public Object expiryDateUnit;
        public Object expiryDateTime;
        public Object faceValue;
        public Object isInnerSupplier;
        public Object supplierCode;
        public Object supplierId;
        public Object supplierName;
        public String taxCode;
        public Object batchStrategyId;
        public Object outboundStrategy;
        public Integer autoRefund;
        public String sellingPoints;
        public Object packageNum;
        public Object packagePrice;
        public Integer isSupportedBatchStrategy;
        public Integer purchaseLimitType;
        public Object purchaseLimitIntervalType;
        public Object purchaseLimitInterval;
        public Object purchaseLimitDateStart;
        public Object purchaseLimitDateEnd;
        public Object purchaseLimitPerUser;
        public Integer isDropShipping;
        public Long merchantId;
        public Integer storeId;
        public Object deliveryType;
        public Object specialProductDescUrl;
        public Object refundRate;
    }


    public static class MerchantProdAftersaleInVODTO {
        public Object content;
        public Object dataType;
        public Long merchantProductId;
    }

    public static class DescribeListDTO {
        public Long id;
        public Integer companyId;
        public Integer isDeleted;
        public Long createUserid;
        public String createUsername;
        public Long createTime;
        public Object updateUserid;
        public Object updateUsername;
        public Object updateTime;
        public Object serverIp;
        public Integer isAvailable;
        public Long merchantProductId;
        public Integer type;
        public Object content;
        public Object contentLan2;
        public Object refId;
    }


    public static class MerchantProdMediaListDTO {
        public Object currentPage;
        public Integer itemsPerPage;
        public Object dataType;
        public Object mpIds;
        public Object merchantId;
        public Object storeId;
        public Object startTime;
        public Object endTime;
        public String code;
        public Object merchantProdId;
        public Integer type;
        public Integer sortValue;
        public Integer isMainPicture;
        public String pictureUrl;
        public Object videoUrl;
        public Long itemId;
        public Integer clientType;
        public Object flag;
        public Object videoUploadType;
        public Object fileName;
        public Object fileSize;
        public Object companyId;
        public Object barCode;
        public Object types;
        public Integer startItem;
    }
}
