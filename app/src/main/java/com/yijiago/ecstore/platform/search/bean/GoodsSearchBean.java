package com.yijiago.ecstore.platform.search.bean;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.google.gson.annotations.SerializedName;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.goods.bean.TypeOfOperationBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;

import java.util.ArrayList;
import java.util.List;

public class GoodsSearchBean {

    private List<BrandResult> brandResult;
    private int costTime;
    private List<NavCategoryTreeResult> navCategoryTreeResult;
    private List<AttributeData> attributeResult = new ArrayList<>();
    private String sortBy;
    private String cacheInfo;
    private List<SortByList> sortByList;
    private int totalCount;
    private List<ProductList> productList;
    private ArrayList<String> hotwordsRecommended;

    public void setBrandResult(List<BrandResult> brandResult) {
        this.brandResult = brandResult;
    }

    public List<BrandResult> getBrandResult() {
        return brandResult;
    }

    public void setCostTime(int costTime) {
        this.costTime = costTime;
    }

    public int getCostTime() {
        return costTime;
    }

    public void setNavCategoryTreeResult(List<NavCategoryTreeResult> navCategoryTreeResult) {
        this.navCategoryTreeResult = navCategoryTreeResult;
    }

    public List<NavCategoryTreeResult> getNavCategoryTreeResult() {
        return navCategoryTreeResult;
    }

    public void setAttributeResult(List<AttributeData> attributeResult) {
        this.attributeResult = attributeResult;
    }

    public List<AttributeData> getAttributeResult() {
        return attributeResult;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setCacheInfo(String cacheInfo) {
        this.cacheInfo = cacheInfo;
    }

    public String getCacheInfo() {
        return cacheInfo;
    }

    public void setSortByList(List<SortByList> sortByList) {
        this.sortByList = sortByList;
    }

    public List<SortByList> getSortByList() {
        return sortByList;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setProductList(List<ProductList> productList) {
        this.productList = productList;
    }

    public List<ProductList> getProductList() {
        return productList;
    }

    public void setHotwordsRecommended(ArrayList<String> hotwordsRecommended) {
        this.hotwordsRecommended = hotwordsRecommended;
    }

    public ArrayList<String> getHotwordsRecommended() {
        return hotwordsRecommended;
    }

    public static class BrandResult {

        private long id;
        private String name;
        private String englishName;
        private int count;
        private String logo;

        public void setId(long id) {
            this.id = id;
        }

        public long getId() {
            return id;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setEnglishName(String englishName) {
            this.englishName = englishName;
        }

        public String getEnglishName() {
            return englishName;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }

        public void setLogo(String logo) {
            this.logo = logo;
        }

        public String getLogo() {
            return logo;
        }

    }

    public static class Children {
        private long id;
        private String name;
        private String name_lan2;
        private String pictureUrl;
        //        private List<Children2> children;
        private int count;
        private boolean select = false;

        public boolean isSelect() {
            return select;
        }

        public void setSelect(boolean select) {
            this.select = select;
        }

        public void setId(long id) {
            this.id = id;
        }

        public long getId() {
            return id;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setName_lan2(String name_lan2) {
            this.name_lan2 = name_lan2;
        }

        public String getName_lan2() {
            return name_lan2;
        }

        public void setPictureUrl(String pictureUrl) {
            this.pictureUrl = pictureUrl;
        }

        public String getPictureUrl() {
            return pictureUrl;
        }

//        public List<Children2> getChildren() {
//            return children;
//        }
//
//        public void setChildren(List<Children2> children) {
//            this.children = children;
//        }

        public void setCount(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }

    }

    public static class Children2 {

        private long id;
        private String name;
        private String name_lan2;
        private String pictureUrl;
        private int count;
        private boolean select = false;

        public boolean isSelect() {
            return select;
        }

        public void setSelect(boolean select) {
            this.select = select;
        }

        public void setId(long id) {
            this.id = id;
        }

        public long getId() {
            return id;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setName_lan2(String name_lan2) {
            this.name_lan2 = name_lan2;
        }

        public String getName_lan2() {
            return name_lan2;
        }

        public void setPictureUrl(String pictureUrl) {
            this.pictureUrl = pictureUrl;
        }

        public String getPictureUrl() {
            return pictureUrl;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }

    }

    public static class NavCategoryTreeResult implements MultiItemEntity{
        private int itemType;
        private long id;
        private String name;
        private String name_lan2;
        private String pictureUrl;
        private List<Children> children;
        private int count;
        private boolean select = false;
        //是推荐分类
        private boolean isRecommend;
        public void setIsRecommend(boolean isRecommend) {
            this.isRecommend = isRecommend;
        }

        public boolean getIsRecommend() {
            return isRecommend;
        }
        /**
         * 当前类目加载到那个页
         */
        private int mCurPage = 1;
        /*
        记录联网加载商品数量是否完成，大分类中表示所有二级分类均加载完成，二级分类中表示当前二级分类数据加载完成
         */
        private boolean mLoadDataFinish = false;
        /**
         * //后台排序方式 "10","综合","12", "最新发布", "13","价格从低到高","14", "价格从高到低","15", "销量从高到低","16", "评分从高到低","17","评论数量从高到低","23","积分价格从低到高","24", "积分价格从高到低"
         * //0 表示综合 1表示销量 2表示价格升序 3表示价格降序
         */
        private int mSortType = 0;

        public int getSortType() {
            return mSortType;
        }

        public void setmSortType(int mSortType) {
            this.mSortType = mSortType;
        }

        public boolean isLoadDataFinish() {
            return mLoadDataFinish;
        }

        public void setLoadDataFinish(boolean mLoadDataFinish) {
            this.mLoadDataFinish = mLoadDataFinish;
        }

        public int getmCurPage() {
            return mCurPage;
        }

        public void setmCurPage(int mCurPage) {
            this.mCurPage = mCurPage;
        }

        public void addCurPage() {
            this.mCurPage++;
        }

        public boolean isSelect() {
            return select;
        }

        public void setSelect(boolean select) {
            this.select = select;
        }

        public void setId(long id) {
            this.id = id;
        }

        public long getId() {
            return id;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setName_lan2(String name_lan2) {
            this.name_lan2 = name_lan2;
        }

        public String getName_lan2() {
            return name_lan2;
        }

        public void setPictureUrl(String pictureUrl) {
            this.pictureUrl = pictureUrl;
        }

        public String getPictureUrl() {
            return pictureUrl;
        }

        public void setChildren(List<Children> children) {
            this.children = children;
        }

        public List<Children> getChildren() {
            return children;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }

        public void reset() {
            setmCurPage(1);
            setLoadDataFinish(false);
        }

        @Override
        public int getItemType() {
            return itemType;
        }

        public void setItemType(int itemType) {
            this.itemType = itemType;
        }
    }

    public static class SortByList {

        private String sortTypeCode;
        private String sortTypeDesc;
        private String sortTypeShort;

        public void setSortTypeCode(String sortTypeCode) {
            this.sortTypeCode = sortTypeCode;
        }

        public String getSortTypeCode() {
            return sortTypeCode;
        }

        public void setSortTypeDesc(String sortTypeDesc) {
            this.sortTypeDesc = sortTypeDesc;
        }

        public String getSortTypeDesc() {
            return sortTypeDesc;
        }

        public void setSortTypeShort(String sortTypeShort) {
            this.sortTypeShort = sortTypeShort;
        }

        public String getSortTypeShort() {
            return sortTypeShort;
        }

        public SortByList() {
        }

        public SortByList(String sortTypeCode, String sortTypeDesc) {
            this.sortTypeCode = sortTypeCode;
            this.sortTypeDesc = sortTypeDesc;
        }
    }

    public static class CommentInfo implements Parcelable {

        private long mpid;
        private int commentNum;
        private int goodRate;

        public void setMpid(long mpid) {
            this.mpid = mpid;
        }

        public long getMpid() {
            return mpid;
        }

        public void setCommentNum(int commentNum) {
            this.commentNum = commentNum;
        }

        public int getCommentNum() {
            return commentNum;
        }

        public void setGoodRate(int goodRate) {
            this.goodRate = goodRate;
        }

        public int getGoodRate() {
            return goodRate;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeLong(this.mpid);
            dest.writeInt(this.commentNum);
            dest.writeInt(this.goodRate);
        }

        public CommentInfo() {
        }

        protected CommentInfo(Parcel in) {
            this.mpid = in.readLong();
            this.commentNum = in.readInt();
            this.goodRate = in.readInt();
        }

        public static final Parcelable.Creator<CommentInfo> CREATOR = new Parcelable.Creator<CommentInfo>() {
            @Override
            public CommentInfo createFromParcel(Parcel source) {
                return new CommentInfo(source);
            }

            @Override
            public CommentInfo[] newArray(int size) {
                return new CommentInfo[size];
            }
        };
    }

    public static class ProductList implements Parcelable, MultiItemEntity {
        private TypeOfOperationBean mTypeOfOperation;    // 商品类型参数 (从商品价格接口查出来然后添加进来的 , 搜索接口没有)
        private int itemType;
        private int typeOfProduct;  // 规格类型  0单规格 >0多规格
        private String extField5;
        private double availablePrice;
        private long mpId;
        private String code;
        private String name;
        private String subtitle;
        private String mpName;
        private long merchantId;
        private long storeId;
        private String itemId;
        private String storeName;
        private String minPrice;
        private double price;
        private double marketPrice;
        private double originalPrice;
        private int stockNum;
        private int limitNum;
        private int groupLimitNum;//联盛团限购
        private String productStatus;//联盛团时间状态
        private String timeStr;//联盛团开售时间
        private int num;
        private int volume4sale;
        private String picUrl;
        private String videoUrl;
        private String logoUrl;
        private String distance;
        private String url800x800;
        private boolean isLianSheng;
        private List<PromotionIcon> promotionIcon;
        private double sharePrice;
        //佣金
        public double amount;
        private double selfCommissionAmount;//分销商品自购返
        public String operateType;
        public boolean isMiaoSha = false;
        public long startTime;
        public long endTime;
        private String tempMpId;
        private int cartNum;//在购物车中的数量
        private String storeStatus = "1";

        private int inStoreFlag;//为0就是普通模式，为1是进店模式
        //大分类id
        private String fatherCateId;
        //小分类id
        private String cateId;

        //价格库存信息
        private DetailPriceBean.Plist plist;
        private long seriesParentId;    // 多规格商品父id

        private boolean slect = false;


        private boolean allSlectZhu = false;

        private int minPurchaserTurn;//起订量开关：0-关，1-开
        private int multiple;//是否倍量：0-否，1-是
        private int minPurchaseQty;//起订量

        private int type;//40为券商品

        private double commissionAmount;//分销商品分享赚

        private int addCartFlag = 1;//默认为1，可加购

        public void setAddCartFlag(int addCartFlag) {
            this.addCartFlag = addCartFlag;
        }

        public int getAddCartFlag() {
            return addCartFlag;
        }

        public void setCommissionAmount(double commissionAmount) {
            this.commissionAmount = commissionAmount;
        }

        public double getCommissionAmount() {
            return commissionAmount;
        }

        public void setType(int type) {
            this.type = type;
        }

        public int getType() {
            return type;
        }

        //是推荐分类商品类型
        private boolean isRecommend;
        private String recommendTitle;
        public String getRecommendTitle() {
            return recommendTitle;
        }

        public void setRecommendTitle(String recommendTitle) {
            this.recommendTitle = recommendTitle;
        }
        public void setIsRecommend(boolean isRecommend) {
            this.isRecommend = isRecommend;
        }

        public boolean getIsRecommend() {
            return isRecommend;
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

        public String getExtField5() {
            return extField5;
        }

        public void setExtField5(String extField5) {
            this.extField5 = extField5;
        }

        public boolean isSlect() {
            return slect;
        }

        public void setSlect(boolean slect) {
            this.slect = slect;
        }


        public boolean isAllSlect() {
            return allSlectZhu;
        }

        public void setAllSlect(boolean allSlect) {
            this.allSlectZhu = allSlect;
        }

        public void setSeriesParentId(long seriesParentId) {
            this.seriesParentId = seriesParentId;
        }

        public long getSeriesParentId() {
            return seriesParentId;
        }

        public void setPlist(DetailPriceBean.Plist plist) {
            this.plist = plist;
        }

        public DetailPriceBean.Plist getPlist() {
            return plist;
        }

        public String getFatherCateId() {
            return fatherCateId;
        }

        public void setFatherCateId(String fatherCateId) {
            this.fatherCateId = fatherCateId;
        }

        public String getCateId() {
            return cateId;
        }

        public void setCateId(String cateId) {
            this.cateId = cateId;
        }

        public void setInStoreFlag(int inStoreFlag) {
            this.inStoreFlag = inStoreFlag;
        }

        public int getInStoreFlag() {
            return inStoreFlag;
        }

        public String getStoreStatus() {
            return storeStatus;
        }

        public void setStoreStatus(String storeStatus) {
            this.storeStatus = storeStatus;
        }

        public int getCartNum() {
            return cartNum;
        }

        public void setCartNum(int cartNum) {
            this.cartNum = cartNum;
        }

        public String getTempMpId() {
            return tempMpId;
        }

        public void setTempMpId(String tempMpId) {
            this.tempMpId = tempMpId;
        }

        public double getSharePrice() {
            return sharePrice;
        }

        public void setSharePrice(double sharePrice) {
            this.sharePrice = sharePrice;
        }

        public String getLogoUrl() {
            return logoUrl;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }

        public double getAvailablePrice() {
            return availablePrice;
        }

        public void setAvailablePrice(double availablePrice) {
            this.availablePrice = availablePrice;
        }

        public String getVideoUrl() {
            return videoUrl;
        }

        public void setVideoUrl(String videoUrl) {
            this.videoUrl = videoUrl;
        }

        public int getTypeOfProduct() {
            return typeOfProduct;
        }

        public void setTypeOfProduct(int typeOfProduct) {
            this.typeOfProduct = typeOfProduct;
        }

        public TypeOfOperationBean getNewTypeOfOperation() {
            return mTypeOfOperation;
        }

        public void setNewTypeOfOperation(TypeOfOperationBean typeOfOperation) {
            this.mTypeOfOperation = typeOfOperation;
        }

        public List<PromotionIcon> getPromotionIcon() {
            return promotionIcon;
        }

        public void setPromotionIcon(List<PromotionIcon> promotionIcon) {
            this.promotionIcon = promotionIcon;
        }

        public String getDistance() {
            return distance;
        }

        public void setDistance(String distance) {
            this.distance = distance;
        }

        public boolean isLianSheng() {
            return isLianSheng;
        }

        public void setLianSheng(boolean lianSheng) {
            isLianSheng = lianSheng;
        }


        public void setMpId(long mpId) {
            this.mpId = mpId;
        }

        public long getMpId() {
            return mpId;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getCode() {
            return code;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setSubtitle(String subtitle) {
            this.subtitle = subtitle;
        }

        public String getSubtitle() {
            return subtitle;
        }

        public String getMpName() {
            return mpName;
        }

        public void setMpName(String mpName) {
            this.mpName = mpName;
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

        public void setItemId(String itemId) {
            this.itemId = itemId;
        }

        public String getItemId() {
            return itemId;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public String getStoreName() {
            return storeName;
        }

        public String getMinPrice() {
            return minPrice;
        }

        public void setMinPrice(String minPrice) {
            this.minPrice = minPrice;
        }


        public void setPrice(double price) {
            this.price = price;
        }

        public double getPrice() {
            return price;
        }

        public void setMarketPrice(double marketPrice) {
            this.marketPrice = marketPrice;
        }

        public double getMarketPrice() {
            return marketPrice;
        }

        public void setOriginalPrice(double originalPrice) {
            this.originalPrice = originalPrice;
        }

        public double getOriginalPrice() {
            return originalPrice;
        }

        public void setStockNum(int stockNum) {
            this.stockNum = stockNum;
        }

        public int getStockNum() {
            return stockNum;
        }

        public int getLimitNum() {
            return limitNum;
        }

        public void setLimitNum(int limitNum) {
            this.limitNum = limitNum;
        }

        public int getGroupLimitNum() {
            return groupLimitNum;
        }

        public void setGroupLimitNum(int groupLimitNum) {
            this.groupLimitNum = groupLimitNum;
        }

        public String getProductStatus() {
            return productStatus;
        }

        public void setProductStatus(String productStatus) {
            this.productStatus = productStatus;
        }

        public String getTimeStr() {
            return timeStr;
        }

        public void setTimeStr(String timeStr) {
            this.timeStr = timeStr;
        }

        public int getNum() {
            return num;
        }

        public void setNum(int num) {
            this.num = num;
        }


        public void setVolume4sale(int volume4sale) {
            this.volume4sale = volume4sale;
        }

        public int getVolume4sale() {
            return volume4sale;
        }

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }

        public String getPicUrl() {
            return picUrl;
        }


        public String getUrl800x800() {
            return url800x800;
        }

        public void setUrl800x800(String url800x800) {
            this.url800x800 = url800x800;
        }


        public double getAmount() {
            return amount;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }

        public void setSelfCommissionAmount(double selfCommissionAmount) {
            this.selfCommissionAmount = selfCommissionAmount;
        }

        public double getSelfCommissionAmount() {
            return selfCommissionAmount;
        }

        public String getOperateType() {
            return operateType;
        }

        public void setOperateType(String operateType) {
            this.operateType = operateType;
        }

        public boolean isMiaoSha() {
            return isMiaoSha;
        }

        public void setMiaoSha(boolean miaoSha) {
            isMiaoSha = miaoSha;
        }

        public long getStartTime() {
            return startTime;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public long getEndTime() {
            return endTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeParcelable(this.mTypeOfOperation, flags);
            dest.writeInt(this.typeOfProduct);
            dest.writeDouble(this.availablePrice);
            dest.writeLong(this.mpId);
            dest.writeString(this.code);
            dest.writeString(this.name);
            dest.writeString(this.mpName);
            dest.writeLong(this.merchantId);
            dest.writeLong(this.storeId);
            dest.writeString(this.itemId);
            dest.writeString(this.storeName);
            dest.writeString(this.minPrice);
            dest.writeDouble(this.price);
            dest.writeDouble(this.marketPrice);
            dest.writeDouble(this.originalPrice);
            dest.writeInt(this.stockNum);
            dest.writeInt(this.limitNum);
            dest.writeInt(this.num);
            dest.writeInt(this.volume4sale);
            dest.writeString(this.picUrl);
            dest.writeString(this.videoUrl);
            dest.writeString(this.logoUrl);
            dest.writeString(this.distance);
            dest.writeString(this.url800x800);
            dest.writeByte(this.isLianSheng ? (byte) 1 : (byte) 0);
            dest.writeList(this.promotionIcon);
            dest.writeDouble(this.sharePrice);
            dest.writeDouble(this.amount);
            dest.writeString(this.operateType);
            dest.writeByte(this.isMiaoSha ? (byte) 1 : (byte) 0);
            dest.writeLong(this.startTime);
            dest.writeLong(this.endTime);
            dest.writeString(this.tempMpId);
            dest.writeInt(this.cartNum);
            dest.writeString(this.storeStatus);
            dest.writeInt(this.inStoreFlag);
            dest.writeString(this.fatherCateId);
            dest.writeString(this.cateId);
            dest.writeLong(this.seriesParentId);
        }

        public ProductList() {
        }

        protected ProductList(Parcel in) {
            this.mTypeOfOperation = in.readParcelable(TypeOfOperationBean.class.getClassLoader());
            this.typeOfProduct = in.readInt();
            this.availablePrice = in.readDouble();
            this.mpId = in.readLong();
            this.code = in.readString();
            this.name = in.readString();
            this.mpName = in.readString();
            this.merchantId = in.readLong();
            this.storeId = in.readLong();
            this.itemId = in.readString();
            this.storeName = in.readString();
            this.minPrice = in.readString();
            this.price = in.readDouble();
            this.marketPrice = in.readDouble();
            this.originalPrice = in.readDouble();
            this.stockNum = in.readInt();
            this.limitNum = in.readInt();
            this.num = in.readInt();
            this.volume4sale = in.readInt();
            this.picUrl = in.readString();
            this.videoUrl = in.readString();
            this.logoUrl = in.readString();
            this.distance = in.readString();
            this.url800x800 = in.readString();
            this.isLianSheng = in.readByte() != 0;
            this.promotionIcon = new ArrayList<PromotionIcon>();
            in.readList(this.promotionIcon, PromotionIcon.class.getClassLoader());
            this.sharePrice = in.readDouble();
            this.amount = in.readDouble();
            this.operateType = in.readString();
            this.isMiaoSha = in.readByte() != 0;
            this.startTime = in.readLong();
            this.endTime = in.readLong();
            this.tempMpId = in.readString();
            this.cartNum = in.readInt();
            this.storeStatus = in.readString();
            this.inStoreFlag = in.readInt();
            this.fatherCateId = in.readString();
            this.cateId = in.readString();
            this.seriesParentId = in.readLong();
        }

        public static final Parcelable.Creator<ProductList> CREATOR = new Parcelable.Creator<ProductList>() {
            @Override
            public ProductList createFromParcel(Parcel source) {
                return new ProductList(source);
            }

            @Override
            public ProductList[] newArray(int size) {
                return new ProductList[size];
            }
        };

        @Override
        public int getItemType() {
            return itemType;
        }

        public void setItemType(int itemType) {
            this.itemType = itemType;
        }
    }


}