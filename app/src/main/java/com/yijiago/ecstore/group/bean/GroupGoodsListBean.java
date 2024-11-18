package com.yijiago.ecstore.group.bean;

import android.text.TextUtils;

import com.google.gson.annotations.SerializedName;
import com.yijiago.ecstore.utils.StringUtil;

import java.util.List;

/**
 * ClassName: GroupGoodsListBean
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.group.bean
 * @date 2021/7/1 12:52 AM
 */
public class GroupGoodsListBean {
    /**
     * groupType : 0
     * startDeliveryOrPickUpTime : 1626364800000
     * endDeliveryOrPickUpTime : 1626623999000
     * hermesId : 2106300000008821
     * viewProducts : [{"originalPrice":"56.50","price":"0.10","productImg":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624170216569_11.812404900207296_5f2f9123-e5e0-41e9-b56d-4116eca4a6b0.jpg","productName":"实物类商家测试商品2-单规格"}]
     * groupTypeStr : 自提团
     * startTime : 1625037000000
     * endTime : 1626364799000
     * title : 0630自提团
     * status : 4
     */
    /**
     * 0：自提团  1：快递团 2：服务团
     */
    public int groupType;
    public long startDeliveryOrPickUpTime;
    public long endDeliveryOrPickUpTime;
    @SerializedName(value = "hermesId", alternate = {"id"})
    public long hermesId;
    @SerializedName(value = "viewProducts", alternate = {"mpInfoList"})
    public List<ViewProductsEntity> viewProducts;

    public List<ProductSubInfoVOSBean> productSubInfoVOS=null;

    public String groupTypeStr;
    public String presetTitle;
    public String startTime;
    public String endTime;
    public String title;
    public int status;
    public String showCase;
    public boolean categoryNavigation;
    public boolean shopShare;

    public boolean getShopShare() {
        return shopShare;
    }

    public void setShopShare(boolean shopShare) {
        this.shopShare = shopShare;
    }

    public boolean getCategoryNavigation() {
        return categoryNavigation;
    }

    public void setCategoryNavigation(boolean categoryNavigation) {
        this.categoryNavigation = categoryNavigation;
    }

    public String getShowCase() {
        return showCase;
    }

    public void setShowCase(String showCase) {
        this.showCase = showCase;
    }

    public String activityPoster;

    public String getActivityPoster() {
        return activityPoster;
    }

    public void setActivityPoster(String activityPoster) {
        this.activityPoster = activityPoster;
    }

    public static class ViewProductsEntity {
        /**
         * originalPrice : 56.50
         * price : 0.10
         * productImg : https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624170216569_11.812404900207296_5f2f9123-e5e0-41e9-b56d-4116eca4a6b0.jpg
         * productName : 实物类商家测试商品2-单规格
         */
        public long id;
        public long mpId;
        @SerializedName(value = "originalPrice", alternate = {"orgPrice"})
        public String originalPrice;
        public String price;
        @SerializedName(value = "productImg", alternate = {"picUrl"})
        public String productImg;
        public String productName;
        public  int stockNum;
        /**
         * 团长分享赚多少钱
         */
        public String captainCommission;

        public int getStockNum() {
            return stockNum;
        }

        public void setStockNum(int stockNum) {
            this.stockNum = stockNum;
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public long getMpId() {
            return mpId;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }

        public String getOriginalPrice() {
            return originalPrice;
        }

        public void setOriginalPrice(String originalPrice) {
            this.originalPrice = originalPrice;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getProductImg() {
            return productImg;
        }

        public void setProductImg(String productImg) {
            this.productImg = productImg;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public String getCaptainCommission() {
            return captainCommission;
        }

        public void setCaptainCommission(String captainCommission) {
            this.captainCommission = captainCommission;
        }
    }


    public class ProductSubInfoVOSBean {
       private String productId;
        private String productImg;

        public String getProductId() {
            return productId;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public String getProductImg() {
            return productImg;
        }

        public void setProductImg(String productImg) {
            this.productImg = productImg;
        }
    }


    public int getGroupType() {
        return groupType;
    }

    public void setGroupType(int groupType) {
        this.groupType = groupType;
    }

    public long getStartDeliveryOrPickUpTime() {
        return startDeliveryOrPickUpTime;
    }

    public void setStartDeliveryOrPickUpTime(long startDeliveryOrPickUpTime) {
        this.startDeliveryOrPickUpTime = startDeliveryOrPickUpTime;
    }

    public long getEndDeliveryOrPickUpTime() {
        return endDeliveryOrPickUpTime;
    }

    public void setEndDeliveryOrPickUpTime(long endDeliveryOrPickUpTime) {
        this.endDeliveryOrPickUpTime = endDeliveryOrPickUpTime;
    }

    public long getHermesId() {
        return hermesId;
    }

    public void setHermesId(long hermesId) {
        this.hermesId = hermesId;
    }

    public List<ViewProductsEntity> getViewProducts() {
        return viewProducts;
    }

    public void setViewProducts(List<ViewProductsEntity> viewProducts) {
        this.viewProducts = viewProducts;
    }


    public List<ProductSubInfoVOSBean> getProductSubInfoVOS() {
        return productSubInfoVOS;
    }

    public void setProductSubInfoVOS(List<ProductSubInfoVOSBean> productSubInfoVOS) {
        this.productSubInfoVOS = productSubInfoVOS;
    }

    public String getGroupTypeStr() {
        return groupTypeStr;
    }

    public void setGroupTypeStr(String groupTypeStr) {
        this.groupTypeStr = groupTypeStr;
    }

    public String getPresetTitle() {
        return presetTitle;
    }

    public void setPresetTitle(String presetTitle) {
        this.presetTitle = presetTitle;
    }

    public long getStartTime() {
        if (!TextUtils.isEmpty(startTime) && StringUtil.isNumber(startTime)) {
            return Long.parseLong(startTime);
        }
        return 0;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        if (!TextUtils.isEmpty(endTime) && StringUtil.isNumber(endTime)) {
            return Long.parseLong(endTime);
        }
        return 0;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
