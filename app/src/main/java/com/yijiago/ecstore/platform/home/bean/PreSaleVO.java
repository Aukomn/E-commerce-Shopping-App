package com.yijiago.ecstore.platform.home.bean;

import java.util.List;

public class PreSaleVO {


    /**
     * preshell_id : 5
     * preshell_name : 0329预售测试
     * shop_id : 26
     * preshell_desc : 这里是预售测试的描述文字
     * release_time : 1585391400
     * start_time : 1585393200
     * end_time : 1585497600
     * created_time : 1585389776
     * preshell_status : agree
     * used_platform : all
     * valid_grade : 1,2
     * itemList : [{"id":11,"preshell_id":5,"release_time":1585391400,"start_time":1585393200,"end_time":1585497600,"price":"0.100","preshell_price":"180.000","max_buy":5,"max_buy_day":null,"goods_point_status":"1","item_id":46498,"sku_id":1446387,"shop_id":26,"status":"0","delivery_start":1585756800,"delivery_end":1585843200},{"id":12,"preshell_id":5,"release_time":1585391400,"start_time":1585393200,"end_time":1585497600,"price":"0.100","preshell_price":"240.000","max_buy":5,"max_buy_day":null,"goods_point_status":"1","item_id":46498,"sku_id":1446388,"shop_id":26,"status":"0","delivery_start":1585756800,"delivery_end":1585843200}]
     * max_buy : 5
     * delivery_start : 1585756800
     * delivery_end : 1585843200
     * goods_point_status : 1
     */

    private int preshell_id;
    private String preshell_name;
    private String shop_id;
    private String preshell_desc;
    private long release_time;
    private long start_time;
    private long end_time;
    private long created_time;
    private String preshell_status;
    private String used_platform;
    private String valid_grade;
    private int max_buy;
    private long delivery_start;
    private long delivery_end;
    private String delivery_start_date;
    private String delivery_end_date;
    private String delivery_date;
    private int goods_point_status;
    private List<ItemListBean> itemList;

    public String getDelivery_date() {
        return delivery_date;
    }

    public void setDelivery_date(String delivery_date) {
        this.delivery_date = delivery_date;
    }

    public String getDelivery_start_date() {
        return delivery_start_date;
    }

    public void setDelivery_start_date(String delivery_start_date) {
        this.delivery_start_date = delivery_start_date;
    }

    public String getDelivery_end_date() {
        return delivery_end_date;
    }

    public void setDelivery_end_date(String delivery_end_date) {
        this.delivery_end_date = delivery_end_date;
    }

    public long getDelivery_start() {
        return delivery_start;
    }

    public void setDelivery_start(long delivery_start) {
        this.delivery_start = delivery_start;
    }

    public long getDelivery_end() {
        return delivery_end;
    }

    public void setDelivery_end(long delivery_end) {
        this.delivery_end = delivery_end;
    }

    public long getStart_time() {
        return start_time;
    }

    public void setStart_time(long start_time) {
        this.start_time = start_time;
    }

    public long getEnd_time() {
        return end_time;
    }

    public void setEnd_time(long end_time) {
        this.end_time = end_time;
    }

    public int getMax_buy() {
        return max_buy;
    }

    public void setMax_buy(int max_buy) {
        this.max_buy = max_buy;
    }

    public List<ItemListBean> getItemList() {
        return itemList;
    }

    public void setItemList(List<ItemListBean> itemList) {
        this.itemList = itemList;
    }

    public static class ItemListBean {
        /**
         * id : 11
         * preshell_id : 5
         * release_time : 1585391400
         * start_time : 1585393200
         * end_time : 1585497600
         * price : 0.100
         * preshell_price : 180.000
         * max_buy : 5
         * max_buy_day : null
         * goods_point_status : 1
         * item_id : 46498
         * sku_id : 1446387
         * shop_id : 26
         * status : 0
         * delivery_start : 1585756800
         * delivery_end : 1585843200
         */

        private String id;
        private String preshell_id;
        private long release_time;
        private long start_time;
        private long end_time;
        private double price;
        private double preshell_price;
        private int max_buy;
        private Object max_buy_day;
        private String goods_point_status;
        private int item_id;
        private int sku_id;
        private int shop_id;
        private String status;
        private int delivery_start;
        private int delivery_end;

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public double getPreshell_price() {
            return preshell_price;
        }

        public void setPreshell_price(double preshell_price) {
            this.preshell_price = preshell_price;
        }
    }
}
