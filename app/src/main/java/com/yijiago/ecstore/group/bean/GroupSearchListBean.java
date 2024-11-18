package com.yijiago.ecstore.group.bean;

import java.util.List;

/**
 * ClassName: GroupGoodsListBean
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.group.bean
 * @date 2021/7/1 12:52 AM
 */
public class GroupSearchListBean {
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
    public String startDeliveryOrPickUpTime;
    public String endDeliveryOrPickUpTime;
    public long id;
    public List<ViewProductsEntity> mpInfoList;
    public String groupTypeStr;
    public String startTime;
    public String endTime;
    public long startTimeLong;
    public long endTimeLong;
    public String title;
    public int status;
    public long startDeliveryOrPickUpTimeLong;
    public long endDeliveryOrPickUpTimeLong;
    public int type;
    public String extField3;

    public String getExtField3() {
        return extField3;
    }

    public void setExtField3(String extField3) {
        this.extField3 = extField3;
    }

    public static class ViewProductsEntity {
        /**
         * originalPrice : 56.50
         * price : 0.10
         * productImg : https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624170216569_11.812404900207296_5f2f9123-e5e0-41e9-b56d-4116eca4a6b0.jpg
         * productName : 实物类商家测试商品2-单规格
         */
        public long id;
        public String orgPrice;
        public String price;
        public String picUrl;
        public String productName;
        /**
         * 团长分享赚多少钱
         */
        public double captainCommission;
        public int stockNum;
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

        public String getOrgPrice() {
            return orgPrice;
        }

        public void setOrgPrice(String orgPrice) {
            this.orgPrice = orgPrice;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getPicUrl() {
            return picUrl;
        }

        public void setPicUrl(String picUrl) {
            this.picUrl = picUrl;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public double getCaptainCommission() {
            return captainCommission;
        }

        public void setCaptainCommission(double captainCommission) {
            this.captainCommission = captainCommission;
        }
    }

    public int getGroupType() {
        return groupType;
    }

    public void setGroupType(int groupType) {
        this.groupType = groupType;
    }

    public String getStartDeliveryOrPickUpTime() {
        return startDeliveryOrPickUpTime;
    }

    public void setStartDeliveryOrPickUpTime(String startDeliveryOrPickUpTime) {
        this.startDeliveryOrPickUpTime = startDeliveryOrPickUpTime;
    }

    public String getEndDeliveryOrPickUpTime() {
        return endDeliveryOrPickUpTime;
    }

    public void setEndDeliveryOrPickUpTime(String endDeliveryOrPickUpTime) {
        this.endDeliveryOrPickUpTime = endDeliveryOrPickUpTime;
    }

    public long getStartDeliveryOrPickUpTimeLong() {
        return startDeliveryOrPickUpTimeLong;
    }

    public void setStartDeliveryOrPickUpTimeLong(long startDeliveryOrPickUpTimeLong) {
        this.startDeliveryOrPickUpTimeLong = startDeliveryOrPickUpTimeLong;
    }

    public long getEndDeliveryOrPickUpTimeLong() {
        return endDeliveryOrPickUpTimeLong;
    }

    public void setEndDeliveryOrPickUpTimeLong(long endDeliveryOrPickUpTimeLong) {
        this.endDeliveryOrPickUpTimeLong = endDeliveryOrPickUpTimeLong;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public List<ViewProductsEntity> getMpInfoList() {
        return mpInfoList;
    }

    public void setMpInfoList(List<ViewProductsEntity> mpInfoList) {
        this.mpInfoList = mpInfoList;
    }

    public String getGroupTypeStr() {
        return groupTypeStr;
    }

    public void setGroupTypeStr(String groupTypeStr) {
        this.groupTypeStr = groupTypeStr;
    }

//    public long getStartTime() {
//        if (!TextUtils.isEmpty(startTime) && StringUtil.isNumber(startTime)) {
//            return Long.parseLong(startTime);
//        }
//        return 0;
//    }
//
//    public void setStartTime(String startTime) {
//        this.startTime = startTime;
//    }

//    public long getEndTime() {
//        if (!TextUtils.isEmpty(endTime) && StringUtil.isNumber(endTime)) {
//            return Long.parseLong(endTime);
//        }
//        return 0;
//    }

//    public void setEndTime(String endTime) {
//        this.endTime = endTime;
//    }

    public long getStartTimeLong() {
        return startTimeLong;
    }

    public void setStartTimeLong(long startTimeLong) {
        this.startTimeLong = startTimeLong;
    }

    public long getEndTimeLong() {
        return endTimeLong;
    }

    public void setEndTimeLong(long endTimeLong) {
        this.endTimeLong = endTimeLong;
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
