package com.yijiago.ecstore.platform.home.bean;

import java.util.List;

public class BatchpriceVO {

    /**
     * activity_id : 7308
     * activity_name : 0402特价测试
     * shop_id : 26
     * start_time : 1585796400
     * end_time : 1586275200
     * create_time : 1585794586
     * batchprice_desc : 这是特价活动描述文字
     * activity_status : agree
     * lableName : 这是特价活动标签
     * used_platform : all
     * valid_grade : 1
     * itemList : [{"id":163380,"activity_id":7308,"start_time":1585796400,"end_time":1586275200,"price":"60.000","changeprice":"50.000","item_id":42531,"shop_id":26,"status":"0","max_buy":2,"max_buy_day":null,"goods_point_status":"1","is_revert":0,"sku_id":53719},{"id":163381,"activity_id":7308,"start_time":1585796400,"end_time":1586275200,"price":"143.000","changeprice":"127.000","item_id":42531,"shop_id":26,"status":"0","max_buy":2,"max_buy_day":null,"goods_point_status":"1","is_revert":0,"sku_id":1446393}]
     * max_buy : 2
     * goods_point_status : 1
     */

    private int activity_id;
    private String activity_name;
    private int shop_id;
    private long start_time;
    private long end_time;
    private long create_time;
    private String batchprice_desc;
    private String activity_status;
    private String lableName;
    private String used_platform;
    private String valid_grade;
    private int max_buy;
    private int goods_point_status;
    private List<ItemListBean> itemList;

    public int getActivity_id() {
        return activity_id;
    }

    public void setActivity_id(int activity_id) {
        this.activity_id = activity_id;
    }

    public String getActivity_name() {
        return activity_name;
    }

    public void setActivity_name(String activity_name) {
        this.activity_name = activity_name;
    }

    public int getShop_id() {
        return shop_id;
    }

    public void setShop_id(int shop_id) {
        this.shop_id = shop_id;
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

    public long getCreate_time() {
        return create_time;
    }

    public void setCreate_time(long create_time) {
        this.create_time = create_time;
    }

    public String getBatchprice_desc() {
        return batchprice_desc;
    }

    public void setBatchprice_desc(String batchprice_desc) {
        this.batchprice_desc = batchprice_desc;
    }

    public String getActivity_status() {
        return activity_status;
    }

    public void setActivity_status(String activity_status) {
        this.activity_status = activity_status;
    }

    public String getLableName() {
        return lableName;
    }

    public void setLableName(String lableName) {
        this.lableName = lableName;
    }

    public String getUsed_platform() {
        return used_platform;
    }

    public void setUsed_platform(String used_platform) {
        this.used_platform = used_platform;
    }

    public String getValid_grade() {
        return valid_grade;
    }

    public void setValid_grade(String valid_grade) {
        this.valid_grade = valid_grade;
    }

    public int getMax_buy() {
        return max_buy;
    }

    public void setMax_buy(int max_buy) {
        this.max_buy = max_buy;
    }

    public int getGoods_point_status() {
        return goods_point_status;
    }

    public void setGoods_point_status(int goods_point_status) {
        this.goods_point_status = goods_point_status;
    }

    public List<ItemListBean> getItemList() {
        return itemList;
    }

    public void setItemList(List<ItemListBean> itemList) {
        this.itemList = itemList;
    }

    public static class ItemListBean {
        /**
         * id : 163380
         * activity_id : 7308
         * start_time : 1585796400
         * end_time : 1586275200
         * price : 60.000
         * changeprice : 50.000
         * item_id : 42531
         * shop_id : 26
         * status : 0
         * max_buy : 2
         * max_buy_day : null
         * goods_point_status : 1
         * is_revert : 0
         * sku_id : 53719
         */

        private int id;
        private int activity_id;
        private int start_time;
        private int end_time;
        private double price;
        private double changeprice;
        private int item_id;
        private int shop_id;
        private String status;
        private int max_buy;
        private int max_buy_day;
        private String goods_point_status;
        private int is_revert;
        private int sku_id;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getActivity_id() {
            return activity_id;
        }

        public void setActivity_id(int activity_id) {
            this.activity_id = activity_id;
        }

        public int getStart_time() {
            return start_time;
        }

        public void setStart_time(int start_time) {
            this.start_time = start_time;
        }

        public int getEnd_time() {
            return end_time;
        }

        public void setEnd_time(int end_time) {
            this.end_time = end_time;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public double getChangeprice() {
            return changeprice;
        }

        public void setChangeprice(double changeprice) {
            this.changeprice = changeprice;
        }

        public int getItem_id() {
            return item_id;
        }

        public void setItem_id(int item_id) {
            this.item_id = item_id;
        }

        public int getShop_id() {
            return shop_id;
        }

        public void setShop_id(int shop_id) {
            this.shop_id = shop_id;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public int getMax_buy() {
            return max_buy;
        }

        public void setMax_buy(int max_buy) {
            this.max_buy = max_buy;
        }

        public int getMax_buy_day() {
            return max_buy_day;
        }

        public void setMax_buy_day(int max_buy_day) {
            this.max_buy_day = max_buy_day;
        }

        public String getGoods_point_status() {
            return goods_point_status;
        }

        public void setGoods_point_status(String goods_point_status) {
            this.goods_point_status = goods_point_status;
        }

        public int getIs_revert() {
            return is_revert;
        }

        public void setIs_revert(int is_revert) {
            this.is_revert = is_revert;
        }

        public int getSku_id() {
            return sku_id;
        }

        public void setSku_id(int sku_id) {
            this.sku_id = sku_id;
        }
    }
}
