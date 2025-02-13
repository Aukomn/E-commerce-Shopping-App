package cn.walmart.app.wemother.shop.bean;

import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

public class MerchantProductBean {

    public ProductVODTO productVO;  //主数据
    public ProductInfoVODTO productInfoVO; // 基础数据
    public List<AttributeDTO> mpAttributes;
    public List<DescribeListDTO> describeList;
    public MerchantProdAftersaleInVODTO merchantProdAftersaleInVO;
    public List<MerchantProdMediaListDTO> merchantProdMediaList;
    public List<MerchantProdSecurityListDTO> merchantProdSecurityList;//商品保障信息
    public List<SuperscriptVO> superscriptVO;//商品角标
    public MpRestrictVO mpRestrictVO;
    public ArrayList<GoodsSerial> serialList;

    public static class GoodsSerial {
        public String mpid;
        public String chineseName;
        public String canSale;
        public String isMainSku;
        public String mainSaleAttrId;
        public String mainSaleAttrName;
        public String mainAttrValueId;
        public String mainAttrValueName;
        public String secondarySaleAttrId;
        public String secondarySaleAttrName;
        public String secondaryAttrValueId;
        public String secondaryAttrValueName;
        public SerialMerchantProdMedia merchantProdMedia;
        public Double price;
        public Double marketPrice;
        public Double hermesPrice;
        public Integer stockNum;
        public String spuId;
        public String spuName;



        public String getMpid() {
            return mpid;
        }

        public String getMainAttrValueId() {
            return mainAttrValueId;
        }

        public String getSecondaryAttrValueId() {
            return secondaryAttrValueId;
        }

        public String getSecondaryAttrValueIdMark() {
            return getMainAttrValueId() + "_" + getSecondaryAttrValueId();
        }

        public String getSpuId() {
            return spuId;
        }

        public void setSpuId(String spuId) {
            this.spuId = spuId;
        }

        public String getSpuName() {
            return spuName;
        }

        public void setSpuName(String spuName) {
            this.spuName = spuName;
        }
    }

    public static class SerialMerchantProdMedia {
        public String pictureUrl;
    }

    public static class MpRestrictVO {
        public Integer restrictNum;//限购数量

        public String restrictDesc;//限购说明
        public Integer restrictType;
        public Long expiryDate;
        public Long effectiveDate;
    }

    public static class ProductVODTO {
        public Long id;
        public Long merchantId; //商家id
        public String merchantName;//商家名称
        public Long merchantProductId; //商家商品id
        public String code; //商品编码
        public Long parentId;
        public Integer sourceType;//商品来源类型:1-平台;2-商家
        public Integer status; //审核状态:0-待提交;1-审核中;2-审核通过;3-审核不通过;4-永久下架;
        public String channelCode; //渠道Code
        public Long storeId;
        public Integer dataType; //商品数据类型:1-运营商品;2-商家商品;3-店铺商品;
        public Integer priceLevel; //价格策略:2-店铺;3-商家;4-运营;
        public Long firstShelfTime; //首次上架时间
        public Integer typeOfProduct; //0-普通商品;2-系列子品;3-系列主品;4-组合商品
        public Integer canSale; //上下架状态:0-下架;1-上架
        public String canSaleType; //下架类型:1-商家下架;1-运营强制下架
        public Long refId; //商品引用id(运营商家创建的商品，ref_id的值与id相同，运营创建下发到商家，或运营创建下发到商家，商家下发到店铺ref_id的值为运营创建的商品id,商家创建下发到店铺，ref_id为商家创建的商品id)
        public Integer pricingMethod; //定价方式：1：常规定价，2积分定价
        public Object productVOList;
        public Long createTime;
        public Long updateTime;
        public Integer canTrace;
        public Object subtitle;
        public Object brandId;
        public Object title;
        public Object modelType; //产品类型：默认1表示产品，2表示服务
        public Object productModel; //型号
        public Long categoryId;
        public Double price;
        public Double marketPrice;
        public Double hermesPrice;
        public Double hermesStockNum;
        public Double strikeThroughPrice;
        public String hermesPriceTag;
        public Integer hermesType;
        public Double minPrice;
        public Double stockNum;
        public Integer isWeighted;//是否称重产品0：否 1：是
        public Integer isForceInvoice;//是否强制开发票,0否.1是
        public Integer isVatInvoice;//是否可开增值税发票,0否.1是
        public Integer isInvoice;//是否支持发票,0否.1是
        public String brandName;
        public String categoryName;
        public String barcode; //主计量单位条码
        public String mainUnitId;
        public String mainUnitName; //主计量单位名称
        public String mainUnitCode; //主计量单位code
        public String mainPictureUrl;
        public String deliveryTypes; //配送类型 1:极速达 2:准时达 3:次日达 4:全球购  (用英文逗号隔开)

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
        public String subtitle;
        public Object artNo; //货号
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
        public Long categoryId;//类目外键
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
        public String unit;
        public Object mainUnitId;
        public Object mainUnitName;
        public Object mainUnitCode;
        public Object conversionRate;
        public Object conversionValue;
        public Long createTime;
        public Object updateTime;
        public Integer isInvoice;
        public Integer isForceInvoice;  //是否强制开发票,0否.1是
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
        public Integer purchaseLimitType; //限购类型 0-默认不限购 1-周期限购 2-日期限购
        public Object purchaseLimitIntervalType; //限购周期类型 5-天 2-月 1-年
        public Object purchaseLimitInterval;
        public Object purchaseLimitDateStart;
        public Object purchaseLimitDateEnd;
        public Object purchaseLimitPerUser;
        public Integer isDropShipping;
        public Long merchantId;
        public Integer storeId;
        public Object deliveryType;
        public String specialProductDescUrl;
        public String complianceDesc;
        public Object refundRate;

        public String extField1;//温区(1:常温，2:活鲜，3:冷鲜，4:冰鲜，5:冷藏，6:冷冻)
        public Integer returnPolicy;//保障字段  0：不支持7天无理由退货；1：支持7天无理由退货

        public int getReturnPolicy() {
            if (returnPolicy == null) {
                return 0;
            }
            return returnPolicy;
        }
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
        public String content;
        public Object contentLan2;
        public Object refId; //商品引用id(运营商家创建的商品，ref_id的值与id相同，运营创建下发到商家，或运营创建下发到商家，商家下发到店铺ref_id的值为运营创建的商品id,商家创建下发到店铺，ref_id为商家创建的商品id)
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
        public Long merchantProdId;
        public Integer type;
        public Integer sortValue;
        public Integer isMainPicture;
        public String pictureUrl;
        public String videoUrl;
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

        public String compressPictureUrl;
        public String url300;
        public String url600;
        public String url1300;
    }

    public static class AttributeDTO {
        public long id;
        public long createUserid;
        public String createTime;
        public String updateUserid;
        public String updateTime;
        public String createUsername;
        public String updateUsername;
        public Long companyId;
        public int isDeleted;
        public long mpId;
        public long attNameId;
        public String attValue;
        public String attValues;
        public String sortValue;
        public int type;
        public String attType;
        public String level;
        public String selectValues;
        public String addedValues;
        public int isAvailable;
        public long versionNo;

    }

    public static class MerchantProdSecurityListDTO {
        public long id;
        public long securityDate;
        public int type;// 保障类型
        public String title;//  标题
        public String titleLan2; //标题(二语言)
        public String contentPlain;// 商品保障纯文本
        public String contentPlainLan2;//纯文本(二语言)
        public String url;// 保障图片url地址
        public long merchantId;//商家id
        public long merchantProductId;// 商品id
        public long itemId;
    }

    public static class SuperscriptVO {
        public String intervalType; //0未开始 1生效中 2已过期
        public String intervalTime;//查询统计的当前时间
        public String id;
        public String name;// 角标名称
        public String code;//  角标编码
        public String description;//角标备注
        public String displayType; // 显示类型0主图左上,1主图右上,2主图左下，3主图右下
        public String applyType;//应用类型
        public String iconUrl;// 角标图片
        public String iconUrlLan2;// 角标图片（二语言）
        public String validFrom;// 有效期开始时间
        public String validTo;// 有效期结束时间
        public String priority;//优先级
        public String mpNum;//商品数量
    }

    private int currentPage;
    private int itemsPerPage;
    private long id;
    private String isAvailable;
    private String createUsername;
    private long createTime;
    private String updateUsername;
    private long updateTime;
    private long companyId;
    private String authStoreIds;
    private String authMerchantIds;
    private String subTypeOfProduct;//商品子形式，1-自建子品，2-聚合子品
    private long merchantId;
    private String code;
    private String merchantProdVolume;
    private String shelflifeDays;
    private String returnDays;
    private String thirdMerchantProductCode;
    private String englishName;
    private int typeOfProduct;//0-普通商品;2-系列子品;3-系列主品;4-组合商品
    private String merchantCategoryId;
    private long parentId;
    private String grossWeight;
    private String subtitle;//副标题
    private String subtitleLan2;
    private String artNo;
    private String brandId;
    private String replacementDays;
    private String netWeight;
    private String netWeightStart;
    private String remark;
    private String merchantProdLength;
    private String freightTemplateId;//运费模板id
    private String merchantProdHeight;
    private int type;
    private String chineseName;
    private String productId;
    private String sourceType;
    private String guaranteeDays;
    private long categoryId;
    private int status;
    private String merchantProdWidth;
    private long refId;
    private String channelCode;//渠道Code
    private String saleCalcUnitId;
    private long storeId;//店铺id
    private int canSale; //上下架状态:0-下架;1-上架
    private Integer dataType;//商品数据类型:1-运营商品;2-商家商品;3-店铺商品;
    private long merchantProductId;
    private int warehouseType;
    private Integer priceLevel; //价格策略:2-店铺;3-商家;4-运营;
    private int useType;
    private int machiningType;
    private String combineType;
    private String operationAreaCode;//作业区域Code
    private String platformMpId;
    private String placeOriginName;
    private String firstShelfTime;//首次上架时间
    private String mpModel;
    private String categoryFullIdPath;
    private String ids;
    private String childMpId;
    private String mpIds;
    private String itemIds;
    private String codesList;
    private String mainPictureUrl;
    private String mainUnitId;
    private String mainUnitName;
    private String mainUnitCode;
    private String barCode;
    private String brandName;
    private String brandEnglishName;
    private String categoryName;
    private String categoryIds;
    private String salePriceWithTax;
    private String merchantSalePriceWithTax;
    private String purchasePriceWithTax;
    private String priceId;
    private String marketPrice;
    private String operationStrategyId;
    private String canDistribution;
    private String canPurchaseReturn;
    private String canPurchase;
    private String turnoverChannel;
    private String attNameCount;
    private String orderMultipleNum;
    private String orderStartNum;
    private String canBatchCtrl;
    private String canSequenceCtrl;
    private String recycleFlag;
    private String modificationType;
    private String priceStatus;
    private String mpType;
    private String mpTypeOfProduct;
    private String attNameListSize;
    private String pssmIsAvailable;
    private String purchaseSellStockManagementId;
    private long itemId;
    private String mpId;
    private String mainPictureId;
    private String attNameId;
    private String attValueId;
    private String barCodeId;
    private String mpAttNameId;
    private String mpAttValueId;
    private String mpCategoryId;
    private String mpMerchantId;
    private String userId;
    private String mpCategoryFullNamePath;
    private String userName;
    private String fullIdPath;
    private String attName;
    private String attValue;
    private String measurementUnitCode;
    private String measurementUnit;
    private String mpMerchantName;
    private String storeName;
    private String mpChannelBarCode;
    private String mpChannelThirdUnitCode;
    private String mpChannelMeasurementUnit;
    private String thirdProductCode;
    private String mpMainPictureUrl;
    private String mpChineseName;
    private String mpCode;
    private String mpBrandName;
    private String attValuesStr;
    private String merchantCode;
    private String merchantName;
    private String auditMessage;//审核原因
    private String fullNamePath;
    private String salePriceWithoutTax;
    private String saleTaxRate;
    private String realStockNum;
    private String applicationTime;
    private String productLength;
    private String productWidth;
    private String productHeight;
    private String weight;
    private String productVolume; //体积
    private String purchasePriceWithoutTax;
    private String recommendRetailPrice;
    private String virtualStockNum;
    private String startDate;
    private String endDate;
    private String attTypes;
    private String typeOfProducts;
    private String attValueIds;
    private String attNameIds;
    private String brandIds;
    private String parentIds;
    private String refIds;
    private String merchantProductIds;
    private String storeIds;
    private String attNameIdList;
    private String channelCodes;
    private String merchantIds;
    private String productIds;
    private String codes;
    private String pictureUrlList;
    private String attValueIdStrs;
    private String attList;
    private String videoUrlList;
    private String merchantProductAttributeVOS;
    private String mpAttList;
    private String mpSeriesAttList;
    private String merchantSecurityRelationPOS;
    private List<String> attributeList;
    private String mpAttrVoList;
    private String refParentId;
    private String barCodeList;
    private String merchantProductVOList;
    private String parentWarehouseType;
    private boolean warehouseTypeView;
    private String autoUpdate;
    private String frontCanSale;
    private String integralNum;
    private String saleAttribute;
    private String isVoice;
    private String isInvoice; //是否支持发票,0否.1是
    private String isVatInvoice; //是否可开增值税发票,0否.1是
    private String isForceInvoice;
    private String mpChargingGroupList;
    private String mpCombineGroupList;
    private String statusList;
    private String salePriceTax;
    private String expiryDateType;
    private String expiryDateValue;
    private String expiryDateUnit;
    private String faceValue;
    private String bindProductCode;
    private String bindProductName;
    private String bindProductId;
    private String typeStr;
    private String canTrace;
    private String isInnerSupplier;
    private String supplierCode;
    private String supplierId;
    private String supplierName;
    private String taxCode;
    private String batchStrategyId;
    private String outboundStrategy;
    private String autoRefund;
    private String singleChannelStockVO;
    private String extField1;
    private String extField2;
    private String extField3;
    private String extField4;
    private String extField5;
    private String coverFlag;
    private String spuCode;
    private String expiryDateTime;
    private String productCouponVOList;
    private String playTime;
    private ProOver merchantProdOverseasVO;
    private int isPoint;
    private ProductOperateType productOperateType;
    private boolean enterWarehouse;
    private int defaultWarehouseType;
    private int startItem;
    private String serviceProductExpiryValue;
    private int minPurchaserTurn;//起订量开关：0-关，1-开
    private int multiple;//是否倍量：0-否，1-是
    private int minPurchaseQty;//起订量
    private int productSaleTimeLimit;//3为不可售
    private String productSaleTime;

    public void setProductSaleTime(String productSaleTime) {
        this.productSaleTime = productSaleTime;
    }

    public String getProductSaleTime() {
        return productSaleTime;
    }

    public void setProductSaleTimeLimit(int productSaleTimeLimit) {
        this.productSaleTimeLimit = productSaleTimeLimit;
    }

    public int getProductSaleTimeLimit() {
        return productSaleTimeLimit;
    }

    public void setMinPurchaserTurn(int minPurchaserTurn) {
        this.minPurchaserTurn = minPurchaserTurn;
    }

    public int getMinPurchaserTurn() {
        return minPurchaserTurn;
    }

    public void setMultiple(int multiple) {
        this.multiple = multiple;
    }

    public int getMultiple() {
        return multiple;
    }

    public void setMinPurchaseQty(int minPurchaseQty) {
        this.minPurchaseQty = minPurchaseQty;
    }

    public int getMinPurchaseQty() {
        return minPurchaseQty;
    }

    private final List<CommunityGroup> communityGrouponList = new ArrayList<>();

    public boolean isWarehouseTypeView() {
        return warehouseTypeView;
    }


    public ProOver getMerchantProdOverseasVO() {
        return merchantProdOverseasVO;
    }

    public void setMerchantProdOverseasVO(ProOver merchantProdOverseasVO) {
        this.merchantProdOverseasVO = merchantProdOverseasVO;
    }

    public List<CommunityGroup> getCommunityGrouponList() {
        return communityGrouponList;
    }

    public String getServiceProductExpiryValue() {
        if (TextUtils.isEmpty(serviceProductExpiryValue)) return serviceProductExpiryValue;
        String s = serviceProductExpiryValue;
        String time = serviceProductExpiryValue.substring(0, serviceProductExpiryValue.length() - 1);
        if (s.endsWith("天")) {
            return "购买后" + time + "日有效";
        } else if (s.endsWith("年")) {
            return "购买后" + time + "年有效";
        } else if (s.endsWith("月")) {
            return "购买后" + time + "个月内有效";
        }
        if ("永久有效".equals(s) || "永久".equals(s)) {
            return "长期有效";
        }
        return serviceProductExpiryValue;
    }

    public void setServiceProductExpiryValue(String serviceProductExpiryValue) {
        this.serviceProductExpiryValue = serviceProductExpiryValue;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setItemsPerPage(int itemsPerPage) {
        this.itemsPerPage = itemsPerPage;
    }

    public int getItemsPerPage() {
        return itemsPerPage;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public void setIsAvailable(String isAvailable) {
        this.isAvailable = isAvailable;
    }

    public String getIsAvailable() {
        return isAvailable;
    }

    public void setCreateUsername(String createUsername) {
        this.createUsername = createUsername;
    }

    public String getCreateUsername() {
        return createUsername;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setUpdateUsername(String updateUsername) {
        this.updateUsername = updateUsername;
    }

    public String getUpdateUsername() {
        return updateUsername;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setCompanyId(long companyId) {
        this.companyId = companyId;
    }

    public long getCompanyId() {
        return companyId;
    }

    public void setAuthStoreIds(String authStoreIds) {
        this.authStoreIds = authStoreIds;
    }

    public String getAuthStoreIds() {
        return authStoreIds;
    }

    public void setAuthMerchantIds(String authMerchantIds) {
        this.authMerchantIds = authMerchantIds;
    }

    public String getAuthMerchantIds() {
        return authMerchantIds;
    }

    public void setSubTypeOfProduct(String subTypeOfProduct) {
        this.subTypeOfProduct = subTypeOfProduct;
    }

    public String getSubTypeOfProduct() {
        return subTypeOfProduct;
    }

    public void setMerchantId(long merchantId) {
        this.merchantId = merchantId;
    }

    public long getMerchantId() {
        return merchantId;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setMerchantProdVolume(String merchantProdVolume) {
        this.merchantProdVolume = merchantProdVolume;
    }

    public String getMerchantProdVolume() {
        return merchantProdVolume;
    }

    public void setShelflifeDays(String shelflifeDays) {
        this.shelflifeDays = shelflifeDays;
    }

    public String getShelflifeDays() {
        return shelflifeDays;
    }

    public void setReturnDays(String returnDays) {
        this.returnDays = returnDays;
    }

    public String getReturnDays() {
        return returnDays;
    }

    public void setThirdMerchantProductCode(String thirdMerchantProductCode) {
        this.thirdMerchantProductCode = thirdMerchantProductCode;
    }

    public String getThirdMerchantProductCode() {
        return thirdMerchantProductCode;
    }

    public void setEnglishName(String englishName) {
        this.englishName = englishName;
    }

    public String getEnglishName() {
        return englishName;
    }

    public void setTypeOfProduct(int typeOfProduct) {
        this.typeOfProduct = typeOfProduct;
    }

    public int getTypeOfProduct() {
        return typeOfProduct;
    }

    public void setMerchantCategoryId(String merchantCategoryId) {
        this.merchantCategoryId = merchantCategoryId;
    }

    public String getMerchantCategoryId() {
        return merchantCategoryId;
    }

    public void setParentId(long parentId) {
        this.parentId = parentId;
    }

    public long getParentId() {
        return parentId;
    }

    public void setGrossWeight(String grossWeight) {
        this.grossWeight = grossWeight;
    }

    public String getGrossWeight() {
        return grossWeight;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitleLan2(String subtitleLan2) {
        this.subtitleLan2 = subtitleLan2;
    }

    public String getSubtitleLan2() {
        return subtitleLan2;
    }

    public void setArtNo(String artNo) {
        this.artNo = artNo;
    }

    public String getArtNo() {
        return artNo;
    }

    public void setBrandId(String brandId) {
        this.brandId = brandId;
    }

    public String getBrandId() {
        return brandId;
    }

    public void setReplacementDays(String replacementDays) {
        this.replacementDays = replacementDays;
    }

    public String getReplacementDays() {
        return replacementDays;
    }

    public void setNetWeight(String netWeight) {
        this.netWeight = netWeight;
    }

    public String getNetWeight() {
        return netWeight;
    }

    public void setNetWeightStart(String netWeightStart) {
        this.netWeightStart = netWeightStart;
    }

    public String getNetWeightStart() {
        return netWeightStart;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getRemark() {
        return remark;
    }

    public void setMerchantProdLength(String merchantProdLength) {
        this.merchantProdLength = merchantProdLength;
    }

    public String getMerchantProdLength() {
        return merchantProdLength;
    }

    public void setFreightTemplateId(String freightTemplateId) {
        this.freightTemplateId = freightTemplateId;
    }

    public String getFreightTemplateId() {
        return freightTemplateId;
    }

    public void setMerchantProdHeight(String merchantProdHeight) {
        this.merchantProdHeight = merchantProdHeight;
    }

    public String getMerchantProdHeight() {
        return merchantProdHeight;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }

    public void setChineseName(String chineseName) {
        this.chineseName = chineseName;
    }

    public String getChineseName() {
        return chineseName;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductId() {
        return productId;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setGuaranteeDays(String guaranteeDays) {
        this.guaranteeDays = guaranteeDays;
    }

    public String getGuaranteeDays() {
        return guaranteeDays;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getStatus() {
        return status;
    }

    public void setMerchantProdWidth(String merchantProdWidth) {
        this.merchantProdWidth = merchantProdWidth;
    }

    public String getMerchantProdWidth() {
        return merchantProdWidth;
    }

    public void setRefId(long refId) {
        this.refId = refId;
    }

    public long getRefId() {
        return refId;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public String getChannelCode() {
        return channelCode;
    }

    public void setSaleCalcUnitId(String saleCalcUnitId) {
        this.saleCalcUnitId = saleCalcUnitId;
    }

    public String getSaleCalcUnitId() {
        return saleCalcUnitId;
    }

    public void setStoreId(long storeId) {
        this.storeId = storeId;
    }

    public long getStoreId() {
        return storeId;
    }

    public void setCanSale(int canSale) {
        this.canSale = canSale;
    }

    public int getCanSale() {
        return canSale;
    }

    public void setDataType(Integer dataType) {
        this.dataType = dataType;
    }

    public Integer getDataType() {
        return dataType;
    }

    public void setMerchantProductId(long merchantProductId) {
        this.merchantProductId = merchantProductId;
    }

    public long getMerchantProductId() {
        return merchantProductId;
    }

    public void setWarehouseType(int warehouseType) {
        this.warehouseType = warehouseType;
    }

    public int getWarehouseType() {
        return warehouseType;
    }

    public void setPriceLevel(Integer priceLevel) {
        this.priceLevel = priceLevel;
    }

    public Integer getPriceLevel() {
        return priceLevel;
    }

    public void setUseType(int useType) {
        this.useType = useType;
    }

    public int getUseType() {
        return useType;
    }

    public void setMachiningType(int machiningType) {
        this.machiningType = machiningType;
    }

    public int getMachiningType() {
        return machiningType;
    }

    public void setCombineType(String combineType) {
        this.combineType = combineType;
    }

    public String getCombineType() {
        return combineType;
    }

    public void setOperationAreaCode(String operationAreaCode) {
        this.operationAreaCode = operationAreaCode;
    }

    public String getOperationAreaCode() {
        return operationAreaCode;
    }

    public void setPlatformMpId(String platformMpId) {
        this.platformMpId = platformMpId;
    }

    public String getPlatformMpId() {
        return platformMpId;
    }

    public void setPlaceOriginName(String placeOriginName) {
        this.placeOriginName = placeOriginName;
    }

    public String getPlaceOriginName() {
        return placeOriginName;
    }

    public void setFirstShelfTime(String firstShelfTime) {
        this.firstShelfTime = firstShelfTime;
    }

    public String getFirstShelfTime() {
        return firstShelfTime;
    }

    public void setMpModel(String mpModel) {
        this.mpModel = mpModel;
    }

    public String getMpModel() {
        return mpModel;
    }

    public void setCategoryFullIdPath(String categoryFullIdPath) {
        this.categoryFullIdPath = categoryFullIdPath;
    }

    public String getCategoryFullIdPath() {
        return categoryFullIdPath;
    }

    public void setIds(String ids) {
        this.ids = ids;
    }

    public String getIds() {
        return ids;
    }

    public void setChildMpId(String childMpId) {
        this.childMpId = childMpId;
    }

    public String getChildMpId() {
        return childMpId;
    }

    public void setMpIds(String mpIds) {
        this.mpIds = mpIds;
    }

    public String getMpIds() {
        return mpIds;
    }

    public void setItemIds(String itemIds) {
        this.itemIds = itemIds;
    }

    public String getItemIds() {
        return itemIds;
    }

    public void setCodesList(String codesList) {
        this.codesList = codesList;
    }

    public String getCodesList() {
        return codesList;
    }

    public void setMainPictureUrl(String mainPictureUrl) {
        this.mainPictureUrl = mainPictureUrl;
    }

    public String getMainPictureUrl() {
        return mainPictureUrl;
    }

    public void setMainUnitId(String mainUnitId) {
        this.mainUnitId = mainUnitId;
    }

    public String getMainUnitId() {
        return mainUnitId;
    }

    public void setMainUnitName(String mainUnitName) {
        this.mainUnitName = mainUnitName;
    }

    public String getMainUnitName() {
        return mainUnitName;
    }

    public void setMainUnitCode(String mainUnitCode) {
        this.mainUnitCode = mainUnitCode;
    }

    public String getMainUnitCode() {
        return mainUnitCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandEnglishName(String brandEnglishName) {
        this.brandEnglishName = brandEnglishName;
    }

    public String getBrandEnglishName() {
        return brandEnglishName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryIds(String categoryIds) {
        this.categoryIds = categoryIds;
    }

    public String getCategoryIds() {
        return categoryIds;
    }

    public void setSalePriceWithTax(String salePriceWithTax) {
        this.salePriceWithTax = salePriceWithTax;
    }

    public String getSalePriceWithTax() {
        return salePriceWithTax;
    }

    public void setMerchantSalePriceWithTax(String merchantSalePriceWithTax) {
        this.merchantSalePriceWithTax = merchantSalePriceWithTax;
    }

    public String getMerchantSalePriceWithTax() {
        return merchantSalePriceWithTax;
    }

    public void setPurchasePriceWithTax(String purchasePriceWithTax) {
        this.purchasePriceWithTax = purchasePriceWithTax;
    }

    public String getPurchasePriceWithTax() {
        return purchasePriceWithTax;
    }

    public void setPriceId(String priceId) {
        this.priceId = priceId;
    }

    public String getPriceId() {
        return priceId;
    }

    public void setMarketPrice(String marketPrice) {
        this.marketPrice = marketPrice;
    }

    public String getMarketPrice() {
        return marketPrice;
    }

    public void setOperationStrategyId(String operationStrategyId) {
        this.operationStrategyId = operationStrategyId;
    }

    public String getOperationStrategyId() {
        return operationStrategyId;
    }

    public void setCanDistribution(String canDistribution) {
        this.canDistribution = canDistribution;
    }

    public String getCanDistribution() {
        return canDistribution;
    }

    public void setCanPurchaseReturn(String canPurchaseReturn) {
        this.canPurchaseReturn = canPurchaseReturn;
    }

    public String getCanPurchaseReturn() {
        return canPurchaseReturn;
    }

    public void setCanPurchase(String canPurchase) {
        this.canPurchase = canPurchase;
    }

    public String getCanPurchase() {
        return canPurchase;
    }

    public void setTurnoverChannel(String turnoverChannel) {
        this.turnoverChannel = turnoverChannel;
    }

    public String getTurnoverChannel() {
        return turnoverChannel;
    }

    public void setAttNameCount(String attNameCount) {
        this.attNameCount = attNameCount;
    }

    public String getAttNameCount() {
        return attNameCount;
    }

    public void setOrderMultipleNum(String orderMultipleNum) {
        this.orderMultipleNum = orderMultipleNum;
    }

    public String getOrderMultipleNum() {
        return orderMultipleNum;
    }

    public void setOrderStartNum(String orderStartNum) {
        this.orderStartNum = orderStartNum;
    }

    public String getOrderStartNum() {
        return orderStartNum;
    }

    public void setCanBatchCtrl(String canBatchCtrl) {
        this.canBatchCtrl = canBatchCtrl;
    }

    public String getCanBatchCtrl() {
        return canBatchCtrl;
    }

    public void setCanSequenceCtrl(String canSequenceCtrl) {
        this.canSequenceCtrl = canSequenceCtrl;
    }

    public String getCanSequenceCtrl() {
        return canSequenceCtrl;
    }

    public void setRecycleFlag(String recycleFlag) {
        this.recycleFlag = recycleFlag;
    }

    public String getRecycleFlag() {
        return recycleFlag;
    }

    public void setModificationType(String modificationType) {
        this.modificationType = modificationType;
    }

    public String getModificationType() {
        return modificationType;
    }

    public void setPriceStatus(String priceStatus) {
        this.priceStatus = priceStatus;
    }

    public String getPriceStatus() {
        return priceStatus;
    }

    public void setMpType(String mpType) {
        this.mpType = mpType;
    }

    public String getMpType() {
        return mpType;
    }

    public void setMpTypeOfProduct(String mpTypeOfProduct) {
        this.mpTypeOfProduct = mpTypeOfProduct;
    }

    public String getMpTypeOfProduct() {
        return mpTypeOfProduct;
    }

    public void setAttNameListSize(String attNameListSize) {
        this.attNameListSize = attNameListSize;
    }

    public String getAttNameListSize() {
        return attNameListSize;
    }

    public void setPssmIsAvailable(String pssmIsAvailable) {
        this.pssmIsAvailable = pssmIsAvailable;
    }

    public String getPssmIsAvailable() {
        return pssmIsAvailable;
    }

    public void setPurchaseSellStockManagementId(String purchaseSellStockManagementId) {
        this.purchaseSellStockManagementId = purchaseSellStockManagementId;
    }

    public String getPurchaseSellStockManagementId() {
        return purchaseSellStockManagementId;
    }

    public void setItemId(long itemId) {
        this.itemId = itemId;
    }

    public long getItemId() {
        return itemId;
    }

    public void setMpId(String mpId) {
        this.mpId = mpId;
    }

    public String getMpId() {
        return mpId;
    }

    public void setMainPictureId(String mainPictureId) {
        this.mainPictureId = mainPictureId;
    }

    public String getMainPictureId() {
        return mainPictureId;
    }

    public void setAttNameId(String attNameId) {
        this.attNameId = attNameId;
    }

    public String getAttNameId() {
        return attNameId;
    }

    public void setAttValueId(String attValueId) {
        this.attValueId = attValueId;
    }

    public String getAttValueId() {
        return attValueId;
    }

    public void setBarCodeId(String barCodeId) {
        this.barCodeId = barCodeId;
    }

    public String getBarCodeId() {
        return barCodeId;
    }

    public void setMpAttNameId(String mpAttNameId) {
        this.mpAttNameId = mpAttNameId;
    }

    public String getMpAttNameId() {
        return mpAttNameId;
    }

    public void setMpAttValueId(String mpAttValueId) {
        this.mpAttValueId = mpAttValueId;
    }

    public String getMpAttValueId() {
        return mpAttValueId;
    }

    public void setMpCategoryId(String mpCategoryId) {
        this.mpCategoryId = mpCategoryId;
    }

    public String getMpCategoryId() {
        return mpCategoryId;
    }

    public void setMpMerchantId(String mpMerchantId) {
        this.mpMerchantId = mpMerchantId;
    }

    public String getMpMerchantId() {
        return mpMerchantId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserId() {
        return userId;
    }

    public void setMpCategoryFullNamePath(String mpCategoryFullNamePath) {
        this.mpCategoryFullNamePath = mpCategoryFullNamePath;
    }

    public String getMpCategoryFullNamePath() {
        return mpCategoryFullNamePath;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserName() {
        return userName;
    }

    public void setFullIdPath(String fullIdPath) {
        this.fullIdPath = fullIdPath;
    }

    public String getFullIdPath() {
        return fullIdPath;
    }

    public void setAttName(String attName) {
        this.attName = attName;
    }

    public String getAttName() {
        return attName;
    }

    public void setAttValue(String attValue) {
        this.attValue = attValue;
    }

    public String getAttValue() {
        return attValue;
    }

    public void setMeasurementUnitCode(String measurementUnitCode) {
        this.measurementUnitCode = measurementUnitCode;
    }

    public String getMeasurementUnitCode() {
        return measurementUnitCode;
    }

    public void setMeasurementUnit(String measurementUnit) {
        this.measurementUnit = measurementUnit;
    }

    public String getMeasurementUnit() {
        return measurementUnit;
    }

    public void setMpMerchantName(String mpMerchantName) {
        this.mpMerchantName = mpMerchantName;
    }

    public String getMpMerchantName() {
        return mpMerchantName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public String getStoreName() {
        return storeName;
    }

    public void setMpChannelBarCode(String mpChannelBarCode) {
        this.mpChannelBarCode = mpChannelBarCode;
    }

    public String getMpChannelBarCode() {
        return mpChannelBarCode;
    }

    public void setMpChannelThirdUnitCode(String mpChannelThirdUnitCode) {
        this.mpChannelThirdUnitCode = mpChannelThirdUnitCode;
    }

    public String getMpChannelThirdUnitCode() {
        return mpChannelThirdUnitCode;
    }

    public void setMpChannelMeasurementUnit(String mpChannelMeasurementUnit) {
        this.mpChannelMeasurementUnit = mpChannelMeasurementUnit;
    }

    public String getMpChannelMeasurementUnit() {
        return mpChannelMeasurementUnit;
    }

    public void setThirdProductCode(String thirdProductCode) {
        this.thirdProductCode = thirdProductCode;
    }

    public String getThirdProductCode() {
        return thirdProductCode;
    }

    public void setMpMainPictureUrl(String mpMainPictureUrl) {
        this.mpMainPictureUrl = mpMainPictureUrl;
    }

    public String getMpMainPictureUrl() {
        return mpMainPictureUrl;
    }

    public void setMpChineseName(String mpChineseName) {
        this.mpChineseName = mpChineseName;
    }

    public String getMpChineseName() {
        return mpChineseName;
    }

    public void setMpCode(String mpCode) {
        this.mpCode = mpCode;
    }

    public String getMpCode() {
        return mpCode;
    }

    public void setMpBrandName(String mpBrandName) {
        this.mpBrandName = mpBrandName;
    }

    public String getMpBrandName() {
        return mpBrandName;
    }

    public void setAttValuesStr(String attValuesStr) {
        this.attValuesStr = attValuesStr;
    }

    public String getAttValuesStr() {
        return attValuesStr;
    }

    public void setMerchantCode(String merchantCode) {
        this.merchantCode = merchantCode;
    }

    public String getMerchantCode() {
        return merchantCode;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public void setAuditMessage(String auditMessage) {
        this.auditMessage = auditMessage;
    }

    public String getAuditMessage() {
        return auditMessage;
    }

    public void setFullNamePath(String fullNamePath) {
        this.fullNamePath = fullNamePath;
    }

    public String getFullNamePath() {
        return fullNamePath;
    }

    public void setSalePriceWithoutTax(String salePriceWithoutTax) {
        this.salePriceWithoutTax = salePriceWithoutTax;
    }

    public String getSalePriceWithoutTax() {
        return salePriceWithoutTax;
    }

    public void setSaleTaxRate(String saleTaxRate) {
        this.saleTaxRate = saleTaxRate;
    }

    public String getSaleTaxRate() {
        return saleTaxRate;
    }

    public void setRealStockNum(String realStockNum) {
        this.realStockNum = realStockNum;
    }

    public String getRealStockNum() {
        return realStockNum;
    }

    public void setApplicationTime(String applicationTime) {
        this.applicationTime = applicationTime;
    }

    public String getApplicationTime() {
        return applicationTime;
    }

    public void setProductLength(String productLength) {
        this.productLength = productLength;
    }

    public String getProductLength() {
        return productLength;
    }

    public void setProductWidth(String productWidth) {
        this.productWidth = productWidth;
    }

    public String getProductWidth() {
        return productWidth;
    }

    public void setProductHeight(String productHeight) {
        this.productHeight = productHeight;
    }

    public String getProductHeight() {
        return productHeight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public String getWeight() {
        return weight;
    }

    public void setProductVolume(String productVolume) {
        this.productVolume = productVolume;
    }

    public String getProductVolume() {
        return productVolume;
    }

    public void setPurchasePriceWithoutTax(String purchasePriceWithoutTax) {
        this.purchasePriceWithoutTax = purchasePriceWithoutTax;
    }

    public String getPurchasePriceWithoutTax() {
        return purchasePriceWithoutTax;
    }

    public void setRecommendRetailPrice(String recommendRetailPrice) {
        this.recommendRetailPrice = recommendRetailPrice;
    }

    public String getRecommendRetailPrice() {
        return recommendRetailPrice;
    }

    public void setVirtualStockNum(String virtualStockNum) {
        this.virtualStockNum = virtualStockNum;
    }

    public String getVirtualStockNum() {
        return virtualStockNum;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setAttTypes(String attTypes) {
        this.attTypes = attTypes;
    }

    public String getAttTypes() {
        return attTypes;
    }

    public void setTypeOfProducts(String typeOfProducts) {
        this.typeOfProducts = typeOfProducts;
    }

    public String getTypeOfProducts() {
        return typeOfProducts;
    }

    public void setAttValueIds(String attValueIds) {
        this.attValueIds = attValueIds;
    }

    public String getAttValueIds() {
        return attValueIds;
    }

    public void setAttNameIds(String attNameIds) {
        this.attNameIds = attNameIds;
    }

    public String getAttNameIds() {
        return attNameIds;
    }

    public void setBrandIds(String brandIds) {
        this.brandIds = brandIds;
    }

    public String getBrandIds() {
        return brandIds;
    }

    public void setParentIds(String parentIds) {
        this.parentIds = parentIds;
    }

    public String getParentIds() {
        return parentIds;
    }

    public void setRefIds(String refIds) {
        this.refIds = refIds;
    }

    public String getRefIds() {
        return refIds;
    }

    public void setMerchantProductIds(String merchantProductIds) {
        this.merchantProductIds = merchantProductIds;
    }

    public String getMerchantProductIds() {
        return merchantProductIds;
    }

    public void setStoreIds(String storeIds) {
        this.storeIds = storeIds;
    }

    public String getStoreIds() {
        return storeIds;
    }

    public void setAttNameIdList(String attNameIdList) {
        this.attNameIdList = attNameIdList;
    }

    public String getAttNameIdList() {
        return attNameIdList;
    }

    public void setChannelCodes(String channelCodes) {
        this.channelCodes = channelCodes;
    }

    public String getChannelCodes() {
        return channelCodes;
    }

    public void setMerchantIds(String merchantIds) {
        this.merchantIds = merchantIds;
    }

    public String getMerchantIds() {
        return merchantIds;
    }

    public void setProductIds(String productIds) {
        this.productIds = productIds;
    }

    public String getProductIds() {
        return productIds;
    }

    public void setCodes(String codes) {
        this.codes = codes;
    }

    public String getCodes() {
        return codes;
    }

    public void setPictureUrlList(String pictureUrlList) {
        this.pictureUrlList = pictureUrlList;
    }

    public String getPictureUrlList() {
        return pictureUrlList;
    }

    public void setAttValueIdStrs(String attValueIdStrs) {
        this.attValueIdStrs = attValueIdStrs;
    }

    public String getAttValueIdStrs() {
        return attValueIdStrs;
    }

    public void setAttList(String attList) {
        this.attList = attList;
    }

    public String getAttList() {
        return attList;
    }

    public void setVideoUrlList(String videoUrlList) {
        this.videoUrlList = videoUrlList;
    }

    public String getVideoUrlList() {
        return videoUrlList;
    }

    public void setMerchantProductAttributeVOS(String merchantProductAttributeVOS) {
        this.merchantProductAttributeVOS = merchantProductAttributeVOS;
    }

    public String getMerchantProductAttributeVOS() {
        return merchantProductAttributeVOS;
    }

    public void setMpAttList(String mpAttList) {
        this.mpAttList = mpAttList;
    }

    public String getMpAttList() {
        return mpAttList;
    }

    public void setMpSeriesAttList(String mpSeriesAttList) {
        this.mpSeriesAttList = mpSeriesAttList;
    }

    public String getMpSeriesAttList() {
        return mpSeriesAttList;
    }

    public void setMerchantSecurityRelationPOS(String merchantSecurityRelationPOS) {
        this.merchantSecurityRelationPOS = merchantSecurityRelationPOS;
    }

    public String getMerchantSecurityRelationPOS() {
        return merchantSecurityRelationPOS;
    }

    public void setAttributeList(List<String> attributeList) {
        this.attributeList = attributeList;
    }

    public List<String> getAttributeList() {
        return attributeList;
    }

    public void setMpAttrVoList(String mpAttrVoList) {
        this.mpAttrVoList = mpAttrVoList;
    }

    public String getMpAttrVoList() {
        return mpAttrVoList;
    }

    public void setRefParentId(String refParentId) {
        this.refParentId = refParentId;
    }

    public String getRefParentId() {
        return refParentId;
    }

    public void setBarCodeList(String barCodeList) {
        this.barCodeList = barCodeList;
    }

    public String getBarCodeList() {
        return barCodeList;
    }

    public void setMerchantProductVOList(String merchantProductVOList) {
        this.merchantProductVOList = merchantProductVOList;
    }

    public String getMerchantProductVOList() {
        return merchantProductVOList;
    }

    public void setParentWarehouseType(String parentWarehouseType) {
        this.parentWarehouseType = parentWarehouseType;
    }

    public String getParentWarehouseType() {
        return parentWarehouseType;
    }

    public void setWarehouseTypeView(boolean warehouseTypeView) {
        this.warehouseTypeView = warehouseTypeView;
    }

    public boolean getWarehouseTypeView() {
        return warehouseTypeView;
    }

    public void setAutoUpdate(String autoUpdate) {
        this.autoUpdate = autoUpdate;
    }

    public String getAutoUpdate() {
        return autoUpdate;
    }

    public void setFrontCanSale(String frontCanSale) {
        this.frontCanSale = frontCanSale;
    }

    public String getFrontCanSale() {
        return frontCanSale;
    }

    public void setIntegralNum(String integralNum) {
        this.integralNum = integralNum;
    }

    public String getIntegralNum() {
        return integralNum;
    }

    public void setSaleAttribute(String saleAttribute) {
        this.saleAttribute = saleAttribute;
    }

    public String getSaleAttribute() {
        return saleAttribute;
    }

    public void setIsVoice(String isVoice) {
        this.isVoice = isVoice;
    }

    public String getIsVoice() {
        return isVoice;
    }

    public void setIsInvoice(String isInvoice) {
        this.isInvoice = isInvoice;
    }

    public String getIsInvoice() {
        return isInvoice;
    }

    public void setIsVatInvoice(String isVatInvoice) {
        this.isVatInvoice = isVatInvoice;
    }

    public String getIsVatInvoice() {
        return isVatInvoice;
    }

    public void setIsForceInvoice(String isForceInvoice) {
        this.isForceInvoice = isForceInvoice;
    }

    public String getIsForceInvoice() {
        return isForceInvoice;
    }

    public void setMpChargingGroupList(String mpChargingGroupList) {
        this.mpChargingGroupList = mpChargingGroupList;
    }

    public String getMpChargingGroupList() {
        return mpChargingGroupList;
    }

    public void setMpCombineGroupList(String mpCombineGroupList) {
        this.mpCombineGroupList = mpCombineGroupList;
    }

    public String getMpCombineGroupList() {
        return mpCombineGroupList;
    }

    public void setStatusList(String statusList) {
        this.statusList = statusList;
    }

    public String getStatusList() {
        return statusList;
    }

    public void setSalePriceTax(String salePriceTax) {
        this.salePriceTax = salePriceTax;
    }

    public String getSalePriceTax() {
        return salePriceTax;
    }

    public void setExpiryDateType(String expiryDateType) {
        this.expiryDateType = expiryDateType;
    }

    public String getExpiryDateType() {
        return expiryDateType;
    }

    public void setExpiryDateValue(String expiryDateValue) {
        this.expiryDateValue = expiryDateValue;
    }

    public String getExpiryDateValue() {
        return expiryDateValue;
    }

    public void setExpiryDateUnit(String expiryDateUnit) {
        this.expiryDateUnit = expiryDateUnit;
    }

    public String getExpiryDateUnit() {
        return expiryDateUnit;
    }

    public void setFaceValue(String faceValue) {
        this.faceValue = faceValue;
    }

    public String getFaceValue() {
        return faceValue;
    }

    public void setBindProductCode(String bindProductCode) {
        this.bindProductCode = bindProductCode;
    }

    public String getBindProductCode() {
        return bindProductCode;
    }

    public void setBindProductName(String bindProductName) {
        this.bindProductName = bindProductName;
    }

    public String getBindProductName() {
        return bindProductName;
    }

    public void setBindProductId(String bindProductId) {
        this.bindProductId = bindProductId;
    }

    public String getBindProductId() {
        return bindProductId;
    }

    public void setTypeStr(String typeStr) {
        this.typeStr = typeStr;
    }

    public String getTypeStr() {
        return typeStr;
    }

    public void setCanTrace(String canTrace) {
        this.canTrace = canTrace;
    }

    public String getCanTrace() {
        return canTrace;
    }

    public void setIsInnerSupplier(String isInnerSupplier) {
        this.isInnerSupplier = isInnerSupplier;
    }

    public String getIsInnerSupplier() {
        return isInnerSupplier;
    }

    public void setSupplierCode(String supplierCode) {
        this.supplierCode = supplierCode;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setTaxCode(String taxCode) {
        this.taxCode = taxCode;
    }

    public String getTaxCode() {
        return taxCode;
    }

    public void setBatchStrategyId(String batchStrategyId) {
        this.batchStrategyId = batchStrategyId;
    }

    public String getBatchStrategyId() {
        return batchStrategyId;
    }

    public void setOutboundStrategy(String outboundStrategy) {
        this.outboundStrategy = outboundStrategy;
    }

    public String getOutboundStrategy() {
        return outboundStrategy;
    }

    public void setAutoRefund(String autoRefund) {
        this.autoRefund = autoRefund;
    }

    public String getAutoRefund() {
        return autoRefund;
    }

    public void setSingleChannelStockVO(String singleChannelStockVO) {
        this.singleChannelStockVO = singleChannelStockVO;
    }

    public String getSingleChannelStockVO() {
        return singleChannelStockVO;
    }

    public void setExtField1(String extField1) {
        this.extField1 = extField1;
    }

    public String getExtField1() {
        return extField1;
    }

    public void setExtField2(String extField2) {
        this.extField2 = extField2;
    }

    public String getExtField2() {
        return extField2;
    }

    public void setExtField3(String extField3) {
        this.extField3 = extField3;
    }

    public String getExtField3() {
        return extField3;
    }

    public void setExtField4(String extField4) {
        this.extField4 = extField4;
    }

    public String getExtField4() {
        return extField4;
    }

    public void setExtField5(String extField5) {
        this.extField5 = extField5;
    }

    public String getExtField5() {
        return extField5;
    }

    public void setCoverFlag(String coverFlag) {
        this.coverFlag = coverFlag;
    }

    public String getCoverFlag() {
        return coverFlag;
    }

    public void setSpuCode(String spuCode) {
        this.spuCode = spuCode;
    }

    public String getSpuCode() {
        return spuCode;
    }

    public void setExpiryDateTime(String expiryDateTime) {
        this.expiryDateTime = expiryDateTime;
    }

    public String getExpiryDateTime() {
        return expiryDateTime;
    }

    public void setProductCouponVOList(String productCouponVOList) {
        this.productCouponVOList = productCouponVOList;
    }

    public String getProductCouponVOList() {
        return productCouponVOList;
    }

    public void setPlayTime(String playTime) {
        this.playTime = playTime;
    }

    public String getPlayTime() {
        return playTime;
    }

    public void setIsPoint(int isPoint) {
        this.isPoint = isPoint;
    }

    public int getIsPoint() {
        return isPoint;
    }

    public void setProductOperateType(ProductOperateType productOperateType) {
        this.productOperateType = productOperateType;
    }

    public ProductOperateType getProductOperateType() {
        return productOperateType;
    }

    public void setEnterWarehouse(boolean enterWarehouse) {
        this.enterWarehouse = enterWarehouse;
    }

    public boolean getEnterWarehouse() {
        return enterWarehouse;
    }

    public void setDefaultWarehouseType(int defaultWarehouseType) {
        this.defaultWarehouseType = defaultWarehouseType;
    }

    public int getDefaultWarehouseType() {
        return defaultWarehouseType;
    }

    public void setStartItem(int startItem) {
        this.startItem = startItem;
    }

    public int getStartItem() {
        return startItem;
    }

    public static class ProductOperateType {

        private String priceStrategy;
        private String merchantCode;
        private long merchantId;
        private String merchantTypeName;
        private String merchantOrgId;
        private String merchantType;
        private String merchantName;
        private int operateType;
        private String bgColor;
        private String fontColor;
        private String iconText;

        public void setPriceStrategy(String priceStrategy) {
            this.priceStrategy = priceStrategy;
        }

        public String getPriceStrategy() {
            return priceStrategy;
        }

        public void setMerchantCode(String merchantCode) {
            this.merchantCode = merchantCode;
        }

        public String getMerchantCode() {
            return merchantCode;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantTypeName(String merchantTypeName) {
            this.merchantTypeName = merchantTypeName;
        }

        public String getMerchantTypeName() {
            return merchantTypeName;
        }

        public void setMerchantOrgId(String merchantOrgId) {
            this.merchantOrgId = merchantOrgId;
        }

        public String getMerchantOrgId() {
            return merchantOrgId;
        }

        public void setMerchantType(String merchantType) {
            this.merchantType = merchantType;
        }

        public String getMerchantType() {
            return merchantType;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public void setOperateType(int operateType) {
            this.operateType = operateType;
        }

        public int getOperateType() {
            return operateType;
        }

        public void setBgColor(String bgColor) {
            this.bgColor = bgColor;
        }

        public String getBgColor() {
            return bgColor;
        }

        public void setFontColor(String fontColor) {
            this.fontColor = fontColor;
        }

        public String getFontColor() {
            return fontColor;
        }

        public void setIconText(String iconText) {
            this.iconText = iconText;
        }

        public String getIconText() {
            return iconText;
        }

    }

    public class ProOver {
        public String country;
        public String warehouseName;
        public String expiration;
    }
}
