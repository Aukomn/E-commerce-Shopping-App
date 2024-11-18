package com.yijiago.ecstore.platform.usercenter.bean;

import com.yijiago.ecstore.o2ohome.goods.bean.TypeOfOperationBean;

import java.io.Serializable;
import java.util.List;

/**
 * 我的收藏商品收藏bean
 */
public class CollectionGoodBean implements Serializable {

    private String code;
    private Data data;
    private String fullStackTrace;
    private String message;
    private boolean success;
    private String total;
    private String trace;
    private String ut;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public void setFullStackTrace(String fullStackTrace) {
        this.fullStackTrace = fullStackTrace;
    }
    public String getFullStackTrace() {
        return fullStackTrace;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

    public void setTotal(String total) {
        this.total = total;
    }
    public String getTotal() {
        return total;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }
    public String getTrace() {
        return trace;
    }

    public void setUt(String ut) {
        this.ut = ut;
    }
    public String getUt() {
        return ut;
    }

    public static class ListObj implements Serializable{

        private String chineseName;//商品名
        private String createDateStr;//收藏时间
        private int managementState;//上下架状态，0下架，1上架
        private long mpId;//商品ID
        private long merchantId;
        private String picUrl;//商品图片地址
        private String price;
        private String marketPrice ="";
        private String titleIconTexts;
        private int lackOfStock;//库存状态 1 为紧张 0则否
        private int stockNum;
        private ProductOperateTypeBean productOperateType;
        private double originalPrice;
        private int canSale;//可售状态 1可售
        private TypeOfOperationBean typeOfOperation;

        public TypeOfOperationBean getTypeOfOperation() {
            return typeOfOperation;
        }

        public void setTypeOfOperation(TypeOfOperationBean typeOfOperation) {
            this.typeOfOperation = typeOfOperation;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getMarketPrice() {
            return marketPrice;
        }

        public void setMarketPrice(String marketPrice) {
            this.marketPrice = marketPrice;
        }

        public void setChineseName(String chineseName) {
            this.chineseName = chineseName;
        }
        public String getChineseName() {
            return chineseName;
        }

        public void setCreateDateStr(String createDateStr) {
            this.createDateStr = createDateStr;
        }
        public String getCreateDateStr() {
            return createDateStr;
        }

        public void setManagementState(int managementState) {
            this.managementState = managementState;
        }
        public int getManagementState() {
            return managementState;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }
        public long getMpId() {
            return mpId;
        }

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }
        public String getPicUrl() {
            return picUrl;
        }

        public long getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(long merchantId) {
            this.merchantId = merchantId;
        }

        public String getTitleIconTexts() {
            return titleIconTexts;
        }

        public void setTitleIconTexts(String titleIconTexts) {
            this.titleIconTexts = titleIconTexts;
        }

        public void setLackOfStock(int lackOfStock) {
            this.lackOfStock = lackOfStock;
        }

        public int getLackOfStock() {
            return lackOfStock;
        }

        public boolean goodsIsNothing() {
            return "1".equals(lackOfStock);
        }

        public int getStockNum() {
            return stockNum;
        }

        public int getCanSale() {
            return canSale;
        }

        public void setCanSale(int canSale) {
            this.canSale = canSale;
        }

        public void setStockNum(int stockNum) {
            this.stockNum = stockNum;
        }

        public ProductOperateTypeBean getProductOperateType() {
            return productOperateType;
        }

        public void setProductOperateType(ProductOperateTypeBean productOperateType) {
            this.productOperateType = productOperateType;
        }

        public double getOriginalPrice() {
            return originalPrice;
        }

        public void setOriginalPrice(double originalPrice) {
            this.originalPrice = originalPrice;
        }

        public static class ProductOperateTypeBean {
            private String iconText;
            private int operateType;

            public String getIconText() {
                return iconText;
            }

            public void setIconText(String iconText) {
                this.iconText = iconText;
            }

            public int getOperateType() {
                return operateType;
            }

            public void setOperateType(int operateType) {
                this.operateType = operateType;
            }
        }
    }

    public static class Data implements Serializable{

        private List<ListObj> listObj;
        private int total;
        public void setListObj(List<ListObj> listObj) {
            this.listObj = listObj;
        }
        public List<ListObj> getListObj() {
            return listObj;
        }

        public void setTotal(int total) {
            this.total = total;
        }
        public int getTotal() {
            return total;
        }

    }

}