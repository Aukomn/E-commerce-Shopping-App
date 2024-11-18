package com.yijiago.ecstore.o2ohome.goods.bean;

import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;

import java.util.List;

/**
 * ClassName: PromotionInfo
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.o2ohome.goods.bean
 * @date 2021/7/4 3:26 PM
 */
public class PromotionInfoBean {

    public List<PromotionInfo> promotionInfo;

    public List<PromotionInfo> getPromotionInfo() {
        return promotionInfo;
    }

    public void setPromotionInfo(List<PromotionInfo> promotionInfo) {
        this.promotionInfo = promotionInfo;
    }

    public static class PromotionInfo {
        /**
         * iconText : null
         * promotions : [{"iconText":null,"deliveryTime":null,"presellDownPrice":null,"description":null,"promotionId":2107040000009046,"presellFinalStartTime":null,"totalLimitNum":-1,"captainCommission":null,"promotionName":"0629满额促销(满额减)","bgColor":"#f23030","startTime":1625382060000,"isJumpPage":1,"id":null,"iconUrl":"https://cdn.oudianyun.com/dev/back-promotion-web/1541055231723_20.829040092310393_7839ad9a-aca4-4d7c-af9e-c729b71a29a7.png","contentType":null,"frontPromotionType":null,"promotionType":2,"individualLimitNum":-1,"weight":null,"giftType":null,"url":null,"jumpPageUrl":null,"canReturnPremoney":null,"presellTotalPrice":null,"promotionRemark":"","presellOffsetPrice":null,"promotionRuleList":[{"promotionRuleId":null,"iconText":"满额减","flag":true,"level":1,"presellAmount":null,"description":"满100元减30元","promotionId":2107040000009046,"merchantName":null,"mpList":null,"conditionEndTime":null,"conditionEndTimeStr":null,"giftShowType":null,"conditionStartTime":null,"bgColor":null,"conditionValueUnit":null,"contentValue":3000,"merchantId":null,"conditionValue":10000,"conditionType":1,"iconUrl":null,"contentType":3,"fontColor":null},{"promotionRuleId":null,"iconText":"免邮","flag":true,"level":1,"presellAmount":null,"description":"免邮","promotionId":2106290000019223,"merchantName":null,"mpList":null,"conditionEndTime":null,"conditionEndTimeStr":null,"giftShowType":null,"conditionStartTime":null,"bgColor":null,"conditionValueUnit":null,"contentValue":2,"merchantId":null,"conditionValue":1000,"conditionType":1,"iconUrl":null,"contentType":11,"fontColor":null}],"promotionGiftDetailList":null,"presellFinalEndTime":null,"endTime":1626796800000,"presellPriceMode":null,"fontColor":"#ffffff"},{"iconText":null,"deliveryTime":null,"presellDownPrice":null,"description":null,"promotionId":2106290000019223,"presellFinalStartTime":null,"totalLimitNum":-1,"captainCommission":null,"promotionName":"0629包邮促销(单品包邮)","bgColor":"#f23030","startTime":1624979520000,"isJumpPage":1,"id":null,"iconUrl":"https://cdn.oudianyun.com/dev/back-promotion-web/1541055464966_54.31352241038871_6e8c45f1-b00c-4b81-99db-c8824ca72cd8.png","contentType":null,"frontPromotionType":null,"promotionType":9,"individualLimitNum":-1,"weight":null,"giftType":null,"url":null,"jumpPageUrl":null,"canReturnPremoney":null,"presellTotalPrice":null,"promotionRemark":"mmp","presellOffsetPrice":null,"promotionRuleList":[{"promotionRuleId":null,"iconText":"满额减","flag":true,"level":1,"presellAmount":null,"description":"满100元减30元","promotionId":2107040000009046,"merchantName":null,"mpList":null,"conditionEndTime":null,"conditionEndTimeStr":null,"giftShowType":null,"conditionStartTime":null,"bgColor":null,"conditionValueUnit":null,"contentValue":3000,"merchantId":null,"conditionValue":10000,"conditionType":1,"iconUrl":null,"contentType":3,"fontColor":null},{"promotionRuleId":null,"iconText":"免邮","flag":true,"level":1,"presellAmount":null,"description":"免邮","promotionId":2106290000019223,"merchantName":null,"mpList":null,"conditionEndTime":null,"conditionEndTimeStr":null,"giftShowType":null,"conditionStartTime":null,"bgColor":null,"conditionValueUnit":null,"contentValue":2,"merchantId":null,"conditionValue":1000,"conditionType":1,"iconUrl":null,"contentType":11,"fontColor":null}],"promotionGiftDetailList":null,"presellFinalEndTime":null,"endTime":1626278400000,"presellPriceMode":null,"fontColor":"#ffffff"}]
         * promotionName : null
         * bgColor : null
         * promotionRemark : null
         * iconUrl : null
         * mpId : 2106200000004759
         * fontColor : null
         * preheadPromotions : null
         */
        public String iconText;
        public List<PromotionsEntity> promotions;
        public String promotionName;
        public String bgColor;
        public String promotionRemark;
        public String iconUrl;
        public long mpId;
        public String fontColor;
        public String preheadPromotions;

        public String getIconText() {
            return iconText;
        }

        public void setIconText(String iconText) {
            this.iconText = iconText;
        }

        public List<PromotionsEntity> getPromotions() {
            return promotions;
        }

        public void setPromotions(List<PromotionsEntity> promotions) {
            this.promotions = promotions;
        }

        public String getPromotionName() {
            return promotionName;
        }

        public void setPromotionName(String promotionName) {
            this.promotionName = promotionName;
        }

        public String getBgColor() {
            return bgColor;
        }

        public void setBgColor(String bgColor) {
            this.bgColor = bgColor;
        }

        public String getPromotionRemark() {
            return promotionRemark;
        }

        public void setPromotionRemark(String promotionRemark) {
            this.promotionRemark = promotionRemark;
        }

        public String getIconUrl() {
            return iconUrl;
        }

        public void setIconUrl(String iconUrl) {
            this.iconUrl = iconUrl;
        }

        public long getMpId() {
            return mpId;
        }

        public void setMpId(long mpId) {
            this.mpId = mpId;
        }

        public String getFontColor() {
            return fontColor;
        }

        public void setFontColor(String fontColor) {
            this.fontColor = fontColor;
        }

        public String getPreheadPromotions() {
            return preheadPromotions;
        }

        public void setPreheadPromotions(String preheadPromotions) {
            this.preheadPromotions = preheadPromotions;
        }
    }

    public static class PromotionsEntity {
        /**
         * iconText : null
         * deliveryTime : null
         * presellDownPrice : null
         * description : null
         * promotionId : 2107040000009046
         * presellFinalStartTime : null
         * totalLimitNum : -1
         * captainCommission : null
         * promotionName : 0629满额促销(满额减)
         * bgColor : #f23030
         * startTime : 1625382060000
         * isJumpPage : 1
         * id : null
         * iconUrl : https://cdn.oudianyun.com/dev/back-promotion-web/1541055231723_20.829040092310393_7839ad9a-aca4-4d7c-af9e-c729b71a29a7.png
         * contentType : null
         * frontPromotionType : null
         * promotionType : 2
         * individualLimitNum : -1
         * weight : null
         * giftType : null
         * url : null
         * jumpPageUrl : null
         * canReturnPremoney : null
         * presellTotalPrice : null
         * promotionRemark :
         * presellOffsetPrice : null
         * promotionRuleList : [{"promotionRuleId":null,"iconText":"满额减","flag":true,"level":1,"presellAmount":null,"description":"满100元减30元","promotionId":2107040000009046,"merchantName":null,"mpList":null,"conditionEndTime":null,"conditionEndTimeStr":null,"giftShowType":null,"conditionStartTime":null,"bgColor":null,"conditionValueUnit":null,"contentValue":3000,"merchantId":null,"conditionValue":10000,"conditionType":1,"iconUrl":null,"contentType":3,"fontColor":null},{"promotionRuleId":null,"iconText":"免邮","flag":true,"level":1,"presellAmount":null,"description":"免邮","promotionId":2106290000019223,"merchantName":null,"mpList":null,"conditionEndTime":null,"conditionEndTimeStr":null,"giftShowType":null,"conditionStartTime":null,"bgColor":null,"conditionValueUnit":null,"contentValue":2,"merchantId":null,"conditionValue":1000,"conditionType":1,"iconUrl":null,"contentType":11,"fontColor":null}]
         * promotionGiftDetailList : null
         * presellFinalEndTime : null
         * endTime : 1626796800000
         * presellPriceMode : null
         * fontColor : #ffffff
         */
        public String iconText;
        public String deliveryTime;
        public String presellDownPrice;
        public String description;
        public String ruleDesc;
        public long promotionId;
        public String presellFinalStartTime;
        public int totalLimitNum;
        public String captainCommission;
        public String promotionName;
        public String bgColor;
        public long startTime;
        public int isJumpPage;
        public String id;
        public String iconUrl;
        public String contentType;
        public String frontPromotionType;
        public int promotionType;
        public int individualLimitNum;
        public String weight;
        public String giftType;
        public String url;
        public String jumpPageUrl;
        public String canReturnPremoney;
        public String presellTotalPrice;
        public String promotionRemark;
        public String presellOffsetPrice;
        public List<PromotionIcon> promotionRuleList;
        public String promotionGiftDetailList;
        public String presellFinalEndTime;
        public long endTime;
        public String presellPriceMode;
        public String fontColor;

        public String getIconText() {
            return iconText;
        }

        public void setIconText(String iconText) {
            this.iconText = iconText;
        }

        public String getDeliveryTime() {
            return deliveryTime;
        }

        public void setDeliveryTime(String deliveryTime) {
            this.deliveryTime = deliveryTime;
        }

        public String getPresellDownPrice() {
            return presellDownPrice;
        }

        public void setPresellDownPrice(String presellDownPrice) {
            this.presellDownPrice = presellDownPrice;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }


        public String getRuleDesc() {
            return ruleDesc;
        }

        public void setRuleDesc(String ruleDesc) {
            this.ruleDesc = ruleDesc;
        }

        public long getPromotionId() {
            return promotionId;
        }

        public void setPromotionId(long promotionId) {
            this.promotionId = promotionId;
        }

        public String getPresellFinalStartTime() {
            return presellFinalStartTime;
        }

        public void setPresellFinalStartTime(String presellFinalStartTime) {
            this.presellFinalStartTime = presellFinalStartTime;
        }

        public int getTotalLimitNum() {
            return totalLimitNum;
        }

        public void setTotalLimitNum(int totalLimitNum) {
            this.totalLimitNum = totalLimitNum;
        }

        public String getCaptainCommission() {
            return captainCommission;
        }

        public void setCaptainCommission(String captainCommission) {
            this.captainCommission = captainCommission;
        }

        public String getPromotionName() {
            return promotionName;
        }

        public void setPromotionName(String promotionName) {
            this.promotionName = promotionName;
        }

        public String getBgColor() {
            return bgColor;
        }

        public void setBgColor(String bgColor) {
            this.bgColor = bgColor;
        }

        public long getStartTime() {
            return startTime;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public int getIsJumpPage() {
            return isJumpPage;
        }

        public void setIsJumpPage(int isJumpPage) {
            this.isJumpPage = isJumpPage;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getIconUrl() {
            return iconUrl;
        }

        public void setIconUrl(String iconUrl) {
            this.iconUrl = iconUrl;
        }

        public String getContentType() {
            return contentType;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }

        public String getFrontPromotionType() {
            return frontPromotionType;
        }

        public void setFrontPromotionType(String frontPromotionType) {
            this.frontPromotionType = frontPromotionType;
        }

        public int getPromotionType() {
            return promotionType;
        }

        public void setPromotionType(int promotionType) {
            this.promotionType = promotionType;
        }

        public int getIndividualLimitNum() {
            return individualLimitNum;
        }

        public void setIndividualLimitNum(int individualLimitNum) {
            this.individualLimitNum = individualLimitNum;
        }

        public String getWeight() {
            return weight;
        }

        public void setWeight(String weight) {
            this.weight = weight;
        }

        public String getGiftType() {
            return giftType;
        }

        public void setGiftType(String giftType) {
            this.giftType = giftType;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getJumpPageUrl() {
            return jumpPageUrl;
        }

        public void setJumpPageUrl(String jumpPageUrl) {
            this.jumpPageUrl = jumpPageUrl;
        }

        public String getCanReturnPremoney() {
            return canReturnPremoney;
        }

        public void setCanReturnPremoney(String canReturnPremoney) {
            this.canReturnPremoney = canReturnPremoney;
        }

        public String getPresellTotalPrice() {
            return presellTotalPrice;
        }

        public void setPresellTotalPrice(String presellTotalPrice) {
            this.presellTotalPrice = presellTotalPrice;
        }

        public String getPromotionRemark() {
            return promotionRemark;
        }

        public void setPromotionRemark(String promotionRemark) {
            this.promotionRemark = promotionRemark;
        }

        public String getPresellOffsetPrice() {
            return presellOffsetPrice;
        }

        public void setPresellOffsetPrice(String presellOffsetPrice) {
            this.presellOffsetPrice = presellOffsetPrice;
        }

        public String getPromotionGiftDetailList() {
            return promotionGiftDetailList;
        }

        public void setPromotionGiftDetailList(String promotionGiftDetailList) {
            this.promotionGiftDetailList = promotionGiftDetailList;
        }

        public String getPresellFinalEndTime() {
            return presellFinalEndTime;
        }

        public void setPresellFinalEndTime(String presellFinalEndTime) {
            this.presellFinalEndTime = presellFinalEndTime;
        }

        public long getEndTime() {
            return endTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        public String getPresellPriceMode() {
            return presellPriceMode;
        }

        public void setPresellPriceMode(String presellPriceMode) {
            this.presellPriceMode = presellPriceMode;
        }

        public String getFontColor() {
            return fontColor;
        }

        public void setFontColor(String fontColor) {
            this.fontColor = fontColor;
        }

        public List<PromotionIcon> getPromotionRuleList() {
            return promotionRuleList;
        }

        public void setPromotionRuleList(List<PromotionIcon> promotionRuleList) {
            this.promotionRuleList = promotionRuleList;
        }
    }
}
