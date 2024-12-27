package cn.walmart.app.wemorder.order.platform.model;

public class Remark {

    private String shop_id;
    private String memo;

    public Remark(String shop_id, String memo) {
        this.shop_id = shop_id;
        this.memo = memo;
    }

    public String getShop_id() {
        return shop_id;
    }

    public void setShop_id(String shop_id) {
        this.shop_id = shop_id;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}
