package cn.walmart.app.wemother.depositcard.bean;

import java.util.List;

public class DepositCardItemBean {

    private int countNum;
    private int totalMoney;
    private List<TykList> tykList;

    public void setCountNum(int countNum) {
        this.countNum = countNum;
    }

    public int getCountNum() {
        return countNum;
    }

    public void setTotalMoney(int totalMoney) {
        this.totalMoney = totalMoney;
    }

    public int getTotalMoney() {
        return totalMoney;
    }

    public void setTykList(List<TykList> tykList) {
        this.tykList = tykList;
    }

    public List<TykList> getTykList() {
        return tykList;
    }

    public static class TykList {

        public static final int CARD_TYPE_SAVINGS = 0; //通用储蓄卡
        public static final int CARD_TYPE_COUPON = 1; //通用提货券
        public static final int CARD_TYPE_DISCOUNT = 2; //会员九折卡
        public static final int CARD_TYPE_GREEN_SAVINGS = 3; //绿色通用储蓄卡
        public static final int CARD_TYPE_OTHER = 4; //其他卡

        private String money;
        private String payCode;
        private String qrCode;
        private String track;
        private String type;
        private String typeName;
        private String ye;

        ///能否选择
        public Boolean canSelect = true;

        ///是否选中
        public Boolean isSelect = false;

        ///需要扣除的金额
        public String deductAmount;

        ///卡类型
        public int getCardType() {
            return getTypeCode(getPayCode());
        }

        public static int getTypeCode(String type) {
            if (type.equals("0406")) {
                return CARD_TYPE_SAVINGS;
            } else if (type.equals("0407")) {
                return CARD_TYPE_COUPON;
            } else if (type.equals("0408")) {
                return CARD_TYPE_DISCOUNT;
            } else if (type.equals("0620")) {
                return CARD_TYPE_GREEN_SAVINGS;
            }
            return CARD_TYPE_OTHER;
        }

        public void setMoney(String money) {
            this.money = money;
        }

        public String getMoney() {
            return money;
        }

        public void setPayCode(String payCode) {
            this.payCode = payCode;
        }

        public String getPayCode() {
            return payCode;
        }

        public void setQrCode(String qrCode) {
            this.qrCode = qrCode;
        }

        public String getQrCode() {
            return qrCode;
        }

        public void setTrack(String track) {
            this.track = track;
        }

        public String getTrack() {
            return track;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getType() {
            return type;
        }

        public void setTypeName(String typeName) {
            this.typeName = typeName;
        }

        public String getTypeName() {
            return typeName;
        }

        public void setYe(String ye) {
            this.ye = ye;
        }

        public String getYe() {
            return ye;
        }

    }

}
