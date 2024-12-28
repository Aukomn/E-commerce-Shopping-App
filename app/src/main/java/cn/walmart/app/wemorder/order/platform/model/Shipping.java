package cn.walmart.app.wemorder.order.platform.model;

public class Shipping {

    private String shop_id;
    private String shop_type;
    private String type;

    public Shipping(String shop_id, String type) {
        this.shop_id = shop_id;
        this.type = type;
    }

    public Shipping(String shop_id, String shop_type, String type) {
        this.shop_id = shop_id;
        this.shop_type = shop_type;
        this.type = type;
    }

    public String getShop_id() {
        return shop_id;
    }

    public void setShop_id(String shop_id) {
        this.shop_id = shop_id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getShop_type() {
        return shop_type;
    }

    public void setShop_type(String shop_type) {
        this.shop_type = shop_type;
    }
}
