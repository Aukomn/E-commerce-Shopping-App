package cn.walmart.app.wemwidget;

import androidx.annotation.Nullable;

import androidx.annotation.Nullable;

import java.util.List;

import cn.walmart.app.wemmodel.buriedpoint.RecommendService;

public class GoodsListItemBean {
    private long id;
    private String firstName;
    private String secondName;
    private String pictureUrl;
    private double price;
    private double strikePrice;
    private int deliveryType;//业态类型
    private String iconTL;
    private String iconTR;
    private boolean isMoreStyle;
    private boolean isShowNewCustomer;//是否展示新人价标签
    private int stockNum;
    private String goodsUnit;
    private List<String> priceTags;//价格前标签url
    private List<String> nameTags;//名称前标签url
    private String addBtnColor;//加车按钮颜色
    private List<GoodsCouponItemBean> goodsCoupons;//显示的标签
    private boolean isAddAction;//是否是购物车数量变化，防止大的刷新，闪动

    private int addNum;//加购数量
    private String sellingPoints;
    private int upcType;
    private String spuId;
    private String spuName;
    private RecommendService recommendService;

    public int getUpcType() {
        return upcType;
    }

    public void setUpcType(int upcType) {
        this.upcType = upcType;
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

    public RecommendService getRecommendService() {
        return recommendService;
    }

    public void setRecommendService(RecommendService recommendService) {
        this.recommendService = recommendService;
    }

    public String getSellingPoints() {
        return sellingPoints;
    }

    public void setSellingPoints(String sellingPoints) {
        this.sellingPoints = sellingPoints;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getSecondName() {
        return secondName;
    }

    public void setSecondName(String secondName) {
        this.secondName = secondName;
    }

    public String getPictureUrl() {
        return pictureUrl;
    }

    public void setPictureUrl(String pictureUrl) {
        this.pictureUrl = pictureUrl;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getStrikePrice() {
        return strikePrice;
    }

    public void setStrikePrice(double strikePrice) {
        this.strikePrice = strikePrice;
    }

    public int getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(int deliveryType) {
        this.deliveryType = deliveryType;
    }

    public String getIconTL() {
        return iconTL;
    }

    public void setIconTL(String iconTL) {
        this.iconTL = iconTL;
    }

    public String getIconTR() {
        return iconTR;
    }

    public void setIconTR(String iconTR) {
        this.iconTR = iconTR;
    }

    public boolean isMoreStyle() {
        return isMoreStyle;
    }

    public void setMoreStyle(boolean moreStyle) {
        isMoreStyle = moreStyle;
    }

    public boolean isShowNewCustomer() {
        return isShowNewCustomer;
    }

    public void setShowNewCustomer(boolean showNewCustomer) {
        isShowNewCustomer = showNewCustomer;
    }

    public int getStockNum() {
        return stockNum;
    }

    public void setStockNum(int stockNum) {
        this.stockNum = stockNum;
    }

    public String getGoodsUnit() {
        return goodsUnit;
    }

    public void setGoodsUnit(String goodsUnit) {
        this.goodsUnit = goodsUnit;
    }

    public List<String> getPriceTags() {
        return priceTags;
    }

    public void setPriceTags(List<String> priceTags) {
        this.priceTags = priceTags;
    }

    public List<String> getNameTags() {
        return nameTags;
    }

    public void setNameTags(List<String> nameTags) {
        this.nameTags = nameTags;
    }

    public String getAddBtnColor() {
        return addBtnColor;
    }

    public void setAddBtnColor(String addBtnColor) {
        this.addBtnColor = addBtnColor;
    }

    public List<GoodsCouponItemBean> getGoodsCoupons() {
        return goodsCoupons;
    }

    public void setGoodsCoupons(List<GoodsCouponItemBean> goodsCoupons) {
        this.goodsCoupons = goodsCoupons;
    }

    public int getAddNum() {
        return addNum;
    }

    public void setAddNum(int addNum) {
        this.addNum = addNum;
    }

    public boolean isAddAction() {
        return isAddAction;
    }

    public void setAddAction(boolean addAction) {
        isAddAction = addAction;
    }

    public class GoodsCouponItemBean{
        private long id;
        private int type;
        private String name;
        private String desc;
        private String url;

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }
    public class RecommendService {
        private String requestId;
        private String traceId;
        private String algId;

        public String getRequestId() {
            return requestId;
        }

        public void setRequestId(String requestId) {
            this.requestId = requestId;
        }

        public String getTraceId() {
            return traceId;
        }

        public void setTraceId(String traceId) {
            this.traceId = traceId;
        }

        public String getAlgId() {
            return algId;
        }

        public void setAlgId(String algId) {
            this.algId = algId;
        }
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (obj instanceof GoodsListItemBean) {
            return this.id == ((GoodsListItemBean) obj).id;
        } else {
            return false;
        }

    }
}
