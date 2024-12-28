package cn.walmart.app.wemother.shop.shopdetails.bean;

/**
 * 优惠立减信息
 */
public class PaymentBillDiscountBean {
    /**
     * code : 0
     * message : 成功
     * data : {"subMoney":3,"actName":"立减3元","extField":null,"promotionId":2106100000004413,"promotionName":"线下买单立减3元","promotionType":50}
     * success : true
     */

    private String code;
    private String message;
    private DataBean data;
    private boolean success;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public static class DataBean {
        /**
         * subMoney : 3.0
         * actName : 立减3元
         * extField : null
         * promotionId : 2106100000004413
         * promotionName : 线下买单立减3元
         * promotionType : 50
         */

        private double subMoney;
        private String actName;
        private Object extField;
        private long promotionId;
        private String promotionName;
        private int promotionType;

        public double getSubMoney() {
            return subMoney;
        }

        public void setSubMoney(double subMoney) {
            this.subMoney = subMoney;
        }

        public String getActName() {
            return actName;
        }

        public void setActName(String actName) {
            this.actName = actName;
        }

        public Object getExtField() {
            return extField;
        }

        public void setExtField(Object extField) {
            this.extField = extField;
        }

        public long getPromotionId() {
            return promotionId;
        }

        public void setPromotionId(long promotionId) {
            this.promotionId = promotionId;
        }

        public String getPromotionName() {
            return promotionName;
        }

        public void setPromotionName(String promotionName) {
            this.promotionName = promotionName;
        }

        public int getPromotionType() {
            return promotionType;
        }

        public void setPromotionType(int promotionType) {
            this.promotionType = promotionType;
        }
    }
}
