package cn.walmart.app.wemusercenter.usercenter.bean;

import java.io.Serializable;
import java.util.List;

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

    public float orderMoney;
    public float totalMoney;
    public Object totalPoint;
    public MoneyCardInfoBean currentDetail;
    public MoneyCardInfoBean toApplyDetail;
    public int cardStatus;
    public int isSave;//是否省钱 1.已省  0：未省
    public int canUsedCouponNum;
    public int couponTotalNum;
    public String expirationDays;

    public float getOrderMoney() {
        return orderMoney;
    }

    public void setOrderMoney(float orderMoney) {
        this.orderMoney = orderMoney;
    }

    public float getTotalMoney() {
        return totalMoney;
    }

    public void setTotalMoney(float totalMoney) {
        this.totalMoney = totalMoney;
    }

    public Object getTotalPoint() {
        return totalPoint;
    }

    public void setTotalPoint(Object totalPoint) {
        this.totalPoint = totalPoint;
    }

    public MoneyCardInfoBean getCurrentDetail() {
        return currentDetail;
    }

    public void setCurrentDetail(MoneyCardInfoBean currentDetail) {
        this.currentDetail = currentDetail;
    }

    public MoneyCardInfoBean getToApplyDetail() {
        return toApplyDetail;
    }

    public void setToApplyDetail(MoneyCardInfoBean toApplyDetail) {
        this.toApplyDetail = toApplyDetail;
    }

    public int getCardStatus() {
        return cardStatus;
    }

    public void setCardStatus(int cardStatus) {
        this.cardStatus = cardStatus;
    }

    public int getIsSave() {
        return isSave;
    }

    public void setIsSave(int isSave) {
        this.isSave = isSave;
    }

    public int getCanUsedCouponNum() {
        return canUsedCouponNum;
    }

    public void setCanUsedCouponNum(int canUsedCouponNum) {
        this.canUsedCouponNum = canUsedCouponNum;
    }

    public int getCouponTotalNum() {
        return couponTotalNum;
    }

    public void setCouponTotalNum(int couponTotalNum) {
        this.couponTotalNum = couponTotalNum;
    }

    public String getExpirationDays() {
        return expirationDays;
    }

    public void setExpirationDays(String expirationDays) {
        this.expirationDays = expirationDays;
    }

    public static class MoneyCardInfoBean implements Serializable {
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
        public float receiveValue;
        public float crossedPrice;
        public String information;
        public String description;
        public String name;
        public String backgroundUrl;
        public String unbuyBackgroundUrl;
        public List<MoneyCardItemBean> interests;
        public int expirationTime;
        public String receiveStartTime;
        public String receiveEndTime;
        public String realExpirationTime;//有效期
        public String tag;

        public String getTag() {
            return tag;
        }

        public void setTag(String tag) {
            this.tag = tag;
        }

        public float getReceiveValue() {
            return receiveValue;
        }

        public void setReceiveValue(float receiveValue) {
            this.receiveValue = receiveValue;
        }

        public float getCrossedPrice() {
            return crossedPrice;
        }

        public void setCrossedPrice(float crossedPrice) {
            this.crossedPrice = crossedPrice;
        }

        public String getRealExpirationTime() {
            return realExpirationTime;
        }

        public void setRealExpirationTime(String realExpirationTime) {
            this.realExpirationTime = realExpirationTime;
        }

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

        public List<MoneyCardItemBean> getInterests() {
            return interests;
        }

        public void setInterests(List<MoneyCardItemBean> interests) {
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
