package cn.walmart.app.wemorder.order.platform.bean;

//老接口bean
public class DeliveryVO {

    public static final String TYPE_EXPRESS = "express";// 快递
    public static final String TYPE_PICKUP = "pickup";// 自提

    private boolean isChoice;

    public boolean isChoice() {
        return isChoice;
    }

    public void setChoice(boolean choice) {
        isChoice = choice;
    }

    /**
     * shop_id : 26
     * name : 快递发货
     * template_id : 28
     * post_fee : 5
     * logistics_type : express
     */

    private String shop_id;
    private String name;
    private String template_id;
    private String post_fee;
    private String logistics_type;
    private String pickup_name;
    private String pickup_address;
    private String pickup_phone;
    private String pickup_lng;
    private String pickup_lat;
    private String pickup_start_time;
    private String pickup_end_time;

    public String getPickup_name() {
        return pickup_name;
    }

    public void setPickup_name(String pickup_name) {
        this.pickup_name = pickup_name;
    }

    public String getPickup_address() {
        return pickup_address;
    }

    public void setPickup_address(String pickup_address) {
        this.pickup_address = pickup_address;
    }

    public String getPickup_phone() {
        return pickup_phone;
    }

    public void setPickup_phone(String pickup_phone) {
        this.pickup_phone = pickup_phone;
    }

    public String getPickup_lng() {
        return pickup_lng;
    }

    public void setPickup_lng(String pickup_lng) {
        this.pickup_lng = pickup_lng;
    }

    public String getPickup_lat() {
        return pickup_lat;
    }

    public void setPickup_lat(String pickup_lat) {
        this.pickup_lat = pickup_lat;
    }

    public String getPickup_start_time() {
        return pickup_start_time;
    }

    public void setPickup_start_time(String pickup_start_time) {
        this.pickup_start_time = pickup_start_time;
    }

    public String getPickup_end_time() {
        return pickup_end_time;
    }

    public void setPickup_end_time(String pickup_end_time) {
        this.pickup_end_time = pickup_end_time;
    }

    public String getShop_id() {
        return shop_id;
    }

    public void setShop_id(String shop_id) {
        this.shop_id = shop_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTemplate_id() {
        return template_id;
    }

    public void setTemplate_id(String template_id) {
        this.template_id = template_id;
    }

    public String getPost_fee() {
        return post_fee;
    }

    public void setPost_fee(String post_fee) {
        this.post_fee = post_fee;
    }

    public String getLogistics_type() {
        return logistics_type;
    }

    public void setLogistics_type(String logistics_type) {
        this.logistics_type = logistics_type;
    }

}
