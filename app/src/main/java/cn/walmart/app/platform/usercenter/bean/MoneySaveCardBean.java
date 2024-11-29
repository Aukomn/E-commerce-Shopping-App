package cn.walmart.app.platform.usercenter.bean;

import java.io.Serializable;

public class MoneySaveCardBean implements Serializable {

    /**
     * orderMoney : null
     * totalMoney : null
     * totalPoint : null
     * currentDetail : null
     * toApplyDetail : {"id":2411270000018878,"no":"IC24112715053200801","receiveType":3,"receiveValue":12,"crossedPrice":22,"information":"<p>123123<\/p>","description":"<p>1231231<\/p>","name":"新增省钱卡01111","backgroundUrl":"https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/qa/ouser-web/1732694657955_90.88390798424183_682e1f82-6ba5-4ae2-9c0c-c29d62b6e84b.png","unbuyBackgroundUrl":"https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/qa/ouser-web/1732694650168_89.76446942387052_a66f27ac-b188-4539-b690-8aa06a6382e3.png","interests":null,"expirationTime":31,"receiveStartTime":"2024-11-28 00:00:00","receiveEndTime":"2024-12-31 23:59:59"}
     * cardStatus : 0
     * isSave : null
     * canUsedCouponNum : null
     * couponTotalNum : null
     * expirationDays : null
     */

    public Object orderMoney;
    public Object totalMoney;
    public Object totalPoint;
    public Object currentDetail;
    public ToApplyDetailBean toApplyDetail;
    public int cardStatus;
    public Object isSave;
    public Object canUsedCouponNum;
    public Object couponTotalNum;
    public Object expirationDays;

    public Object getOrderMoney() {
        return orderMoney;
    }

    public void setOrderMoney(Object orderMoney) {
        this.orderMoney = orderMoney;
    }

    public Object getTotalMoney() {
        return totalMoney;
    }

    public void setTotalMoney(Object totalMoney) {
        this.totalMoney = totalMoney;
    }

    public Object getTotalPoint() {
        return totalPoint;
    }

    public void setTotalPoint(Object totalPoint) {
        this.totalPoint = totalPoint;
    }

    public Object getCurrentDetail() {
        return currentDetail;
    }

    public void setCurrentDetail(Object currentDetail) {
        this.currentDetail = currentDetail;
    }

    public ToApplyDetailBean getToApplyDetail() {
        return toApplyDetail;
    }

    public void setToApplyDetail(ToApplyDetailBean toApplyDetail) {
        this.toApplyDetail = toApplyDetail;
    }

    public int getCardStatus() {
        return cardStatus;
    }

    public void setCardStatus(int cardStatus) {
        this.cardStatus = cardStatus;
    }

    public Object getIsSave() {
        return isSave;
    }

    public void setIsSave(Object isSave) {
        this.isSave = isSave;
    }

    public Object getCanUsedCouponNum() {
        return canUsedCouponNum;
    }

    public void setCanUsedCouponNum(Object canUsedCouponNum) {
        this.canUsedCouponNum = canUsedCouponNum;
    }

    public Object getCouponTotalNum() {
        return couponTotalNum;
    }

    public void setCouponTotalNum(Object couponTotalNum) {
        this.couponTotalNum = couponTotalNum;
    }

    public Object getExpirationDays() {
        return expirationDays;
    }

    public void setExpirationDays(Object expirationDays) {
        this.expirationDays = expirationDays;
    }

    public static class ToApplyDetailBean implements Serializable {
        /**
         * id : 2411270000018878
         * no : IC24112715053200801
         * receiveType : 3
         * receiveValue : 12
         * crossedPrice : 22
         * information : <p>123123</p>
         * description : <p>1231231</p>
         * name : 新增省钱卡01111
         * backgroundUrl : https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/qa/ouser-web/1732694657955_90.88390798424183_682e1f82-6ba5-4ae2-9c0c-c29d62b6e84b.png
         * unbuyBackgroundUrl : https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/qa/ouser-web/1732694650168_89.76446942387052_a66f27ac-b188-4539-b690-8aa06a6382e3.png
         * interests : null
         * expirationTime : 31
         * receiveStartTime : 2024-11-28 00:00:00
         * receiveEndTime : 2024-12-31 23:59:59
         */

        public long id;
        public String no;
        public int receiveType;
        public int receiveValue;
        public int crossedPrice;
        public String information;
        public String description;
        public String name;
        public String backgroundUrl;
        public String unbuyBackgroundUrl;
        public Object interests;
        public int expirationTime;
        public String receiveStartTime;
        public String receiveEndTime;

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getNo() {
            return no;
        }

        public void setNo(String no) {
            this.no = no;
        }

        public int getReceiveType() {
            return receiveType;
        }

        public void setReceiveType(int receiveType) {
            this.receiveType = receiveType;
        }

        public int getReceiveValue() {
            return receiveValue;
        }

        public void setReceiveValue(int receiveValue) {
            this.receiveValue = receiveValue;
        }

        public int getCrossedPrice() {
            return crossedPrice;
        }

        public void setCrossedPrice(int crossedPrice) {
            this.crossedPrice = crossedPrice;
        }

        public String getInformation() {
            return information;
        }

        public void setInformation(String information) {
            this.information = information;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getBackgroundUrl() {
            return backgroundUrl;
        }

        public void setBackgroundUrl(String backgroundUrl) {
            this.backgroundUrl = backgroundUrl;
        }

        public String getUnbuyBackgroundUrl() {
            return unbuyBackgroundUrl;
        }

        public void setUnbuyBackgroundUrl(String unbuyBackgroundUrl) {
            this.unbuyBackgroundUrl = unbuyBackgroundUrl;
        }

        public Object getInterests() {
            return interests;
        }

        public void setInterests(Object interests) {
            this.interests = interests;
        }

        public int getExpirationTime() {
            return expirationTime;
        }

        public void setExpirationTime(int expirationTime) {
            this.expirationTime = expirationTime;
        }

        public String getReceiveStartTime() {
            return receiveStartTime;
        }

        public void setReceiveStartTime(String receiveStartTime) {
            this.receiveStartTime = receiveStartTime;
        }

        public String getReceiveEndTime() {
            return receiveEndTime;
        }

        public void setReceiveEndTime(String receiveEndTime) {
            this.receiveEndTime = receiveEndTime;
        }
    }
}
