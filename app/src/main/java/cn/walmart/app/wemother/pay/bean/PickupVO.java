package cn.walmart.app.wemother.pay.bean;

public class PickupVO {

    /**
     * shop_id : 362
     * logistics_type : all
     * pickup_name : 测试普通
     * pickup_address : 沙河联盛大市888号
     * pickup_phone : 13979262179
     * pickup_lng : 29.618283
     * pickup_lat : 115.902916
     * pickup_start_time : 10:00
     * pickup_end_time : 21:00
     */

    private String shop_id;
    private String logistics_type;
    private String pickup_name;
    private String pickup_address;
    private String pickup_phone;
    private double pickup_lng;
    private double pickup_lat;
    private String pickup_start_time;
    private String pickup_end_time;

    public String getShop_id() {
        return shop_id;
    }

    public void setShop_id(String shop_id) {
        this.shop_id = shop_id;
    }

    public String getLogistics_type() {
        return logistics_type;
    }

    public void setLogistics_type(String logistics_type) {
        this.logistics_type = logistics_type;
    }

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

    public double getPickup_lng() {
        return pickup_lng;
    }

    public void setPickup_lng(double pickup_lng) {
        this.pickup_lng = pickup_lng;
    }

    public double getPickup_lat() {
        return pickup_lat;
    }

    public void setPickup_lat(double pickup_lat) {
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

}
