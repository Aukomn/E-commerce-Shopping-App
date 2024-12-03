package cn.walmart.app.order.myorder.bean;

import java.util.List;

public class MyreverseordercenterRequest {


    private String type;

    private String orderCode;

    private String soItemId;

    private String shipStatus;

    private String back;

    private String goodsReturnType;

    private List<ItemListDTO> itemList;

    private String returnRemark;

    public List<String> returnPicList;

    private String returnReason;

    private String returnReasonId;

    public String getReturnReasonId() {
        return returnReasonId;
    }

    public void setReturnReasonId(String returnReasonId) {
        this.returnReasonId = returnReasonId;
    }

    public String getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }
    public String getReturnRemark() {
        return returnRemark;
    }

    public void setReturnRemark(String returnRemark) {
        this.returnRemark = returnRemark;
    }

    public List<String> getReturnPicList() {
        return returnPicList;
    }

    public void setReturnPicList(List<String> returnPicList) {
        this.returnPicList = returnPicList;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public String getSoItemId() {
        return soItemId;
    }

    public void setSoItemId(String soItemId) {
        this.soItemId = soItemId;
    }

    public String getShipStatus() {
        return shipStatus;
    }

    public void setShipStatus(String shipStatus) {
        this.shipStatus = shipStatus;
    }

    public String getBack() {
        return back;
    }

    public void setBack(String back) {
        this.back = back;
    }

    public String getGoodsReturnType() {
        return goodsReturnType;
    }

    public void setGoodsReturnType(String goodsReturnType) {
        this.goodsReturnType = goodsReturnType;
    }

    public List<ItemListDTO> getItemList() {
        return itemList;
    }

    public void setItemList(List<ItemListDTO> itemList) {
        this.itemList = itemList;
    }


    public static class ItemListDTO {

        private String applyUnionReturnAmount;

        private Integer goodsStatus;

        private Integer goodsReturnType;

        private String id;

        private String returnId;

        private Integer returnProductItemNum;

        private Long soItemId;

        private Double unitPrice;

        private Integer maxItemNum;

        private Integer index;

        private Boolean isUpdate;

        private Integer sellGift;

        private List<?> picList;

        private List<?> videoList;

        public String proportion;

        public String getProportion() {
            return proportion;
        }

        public void setProportion(String proportion) {
            this.proportion = proportion;
        }

        public String getApplyUnionReturnAmount() {
            return applyUnionReturnAmount;
        }

        public void setApplyUnionReturnAmount(String applyUnionReturnAmount) {
            this.applyUnionReturnAmount = applyUnionReturnAmount;
        }

        public Integer getGoodsStatus() {
            return goodsStatus;
        }

        public void setGoodsStatus(Integer goodsStatus) {
            this.goodsStatus = goodsStatus;
        }

        public Integer getGoodsReturnType() {
            return goodsReturnType;
        }

        public void setGoodsReturnType(Integer goodsReturnType) {
            this.goodsReturnType = goodsReturnType;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getReturnId() {
            return returnId;
        }

        public void setReturnId(String returnId) {
            this.returnId = returnId;
        }

        public Integer getReturnProductItemNum() {
            return returnProductItemNum;
        }

        public void setReturnProductItemNum(Integer returnProductItemNum) {
            this.returnProductItemNum = returnProductItemNum;
        }


        public Long getSoItemId() {
            return soItemId;
        }

        public void setSoItemId(Long soItemId) {
            this.soItemId = soItemId;
        }

        public Double getUnitPrice() {
            return unitPrice;
        }

        public void setUnitPrice(Double unitPrice) {
            this.unitPrice = unitPrice;
        }

        public Integer getMaxItemNum() {
            return maxItemNum;
        }

        public void setMaxItemNum(Integer maxItemNum) {
            this.maxItemNum = maxItemNum;
        }

        public Integer getIndex() {
            return index;
        }

        public void setIndex(Integer index) {
            this.index = index;
        }

        public Boolean isIsUpdate() {
            return isUpdate;
        }

        public void setIsUpdate(Boolean isUpdate) {
            this.isUpdate = isUpdate;
        }

        public Integer getSellGift() {
            return sellGift;
        }

        public void setSellGift(Integer sellGift) {
            this.sellGift = sellGift;
        }

        public List<?> getPicList() {
            return picList;
        }

        public void setPicList(List<?> picList) {
            this.picList = picList;
        }

        public List<?> getVideoList() {
            return videoList;
        }

        public void setVideoList(List<?> videoList) {
            this.videoList = videoList;
        }
    }
}
