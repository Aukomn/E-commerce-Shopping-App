package com.yijiago.ecstore.platform.search.bean;

import com.chad.library.adapter.base.entity.MultiItemEntity;

import java.util.List;

public class GoodsSearchVO {

    private List<Object> brandData;
    private List<Object> catList;
    private List<GoodsBean> itemList;

    public List<Object> getBrandData() {
        return brandData;
    }

    public void setBrandData(List<Object> brandData) {
        this.brandData = brandData;
    }

    public List<Object> getCatList() {
        return catList;
    }

    public void setCatList(List<Object> catList) {
        this.catList = catList;
    }

    public List<GoodsBean> getItemList() {
        return itemList;
    }

    public void setItemList(List<GoodsBean> itemList) {
        this.itemList = itemList;
    }

    public static class GoodsBean   implements MultiItemEntity {

        /**
         * sold_quantity : 86
         * country_image : https://www.yijiago.com/images/37/37/02/7a06d12649e4478cb34e1c473da1eca7c467f8e1.jpg
         * item_id : 12926056
         * shop_id : 857
         * modified_time : 1577346860
         * shop_cat_id : 7744
         * title : 【澳洲直邮】3罐|澳洲贝拉米有机配方奶粉1段900g
         * mkt_price : 715.000
         * image_default_id : https://image.yijiago.com/b5/bb/5e/317971ac077c9721cb14a82c2101659382065d32.jpg
         * is_selfshop : 0
         * spec_desc : null
         * is_freeshipment : 1
         * is_oversea : 1
         * activity_price : 629.000
         * point_rate : 0.1
         * sell_area :
         * is_sup : 0
         * barcode :
         * country_id : 11
         * publish_status : no
         * recommend_status : notrec
         * comprehensive : 0
         * gid : 12926056
         * order_sort : 1
         * price : 629.000
         * nopeisong : 0
         * rule_tag : []
         * zhenstore : 42
         * sku_id : 2002394
         * activity : []
         */

        private int sold_quantity;
        private String country_image;
        private String item_id;
        private String shop_id;
        private String shop_cat_id;
        private String title;
        private String mkt_price;
        private String image_default_id;
        private int is_selfshop;
        private Object spec_desc;
        private int is_freeshipment;
        private int is_oversea;
        private String activity_price;
        private double point_rate;
        private String sell_area;
        private int is_sup;
        private String barcode;
        private int country_id;
        private String publish_status;
        private String recommend_status;
        private String price;
        private String sku_id;

        private int itemType;

        public int getSold_quantity() {
            return sold_quantity;
        }

        public void setSold_quantity(int sold_quantity) {
            this.sold_quantity = sold_quantity;
        }

        public String getCountry_image() {
            return country_image;
        }

        public void setCountry_image(String country_image) {
            this.country_image = country_image;
        }

        public String getItem_id() {
            return item_id;
        }

        public void setItem_id(String item_id) {
            this.item_id = item_id;
        }

        public String getShop_id() {
            return shop_id;
        }

        public void setShop_id(String shop_id) {
            this.shop_id = shop_id;
        }

        public String getShop_cat_id() {
            return shop_cat_id;
        }

        public void setShop_cat_id(String shop_cat_id) {
            this.shop_cat_id = shop_cat_id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getMkt_price() {
            return mkt_price;
        }

        public void setMkt_price(String mkt_price) {
            this.mkt_price = mkt_price;
        }

        public String getImage_default_id() {
            return image_default_id;
        }

        public void setImage_default_id(String image_default_id) {
            this.image_default_id = image_default_id;
        }

        public int getIs_selfshop() {
            return is_selfshop;
        }

        public void setIs_selfshop(int is_selfshop) {
            this.is_selfshop = is_selfshop;
        }

        public Object getSpec_desc() {
            return spec_desc;
        }

        public void setSpec_desc(Object spec_desc) {
            this.spec_desc = spec_desc;
        }

        public int getIs_freeshipment() {
            return is_freeshipment;
        }

        public void setIs_freeshipment(int is_freeshipment) {
            this.is_freeshipment = is_freeshipment;
        }

        public int getIs_oversea() {
            return is_oversea;
        }

        public void setIs_oversea(int is_oversea) {
            this.is_oversea = is_oversea;
        }

        public String getActivity_price() {
            return activity_price;
        }

        public void setActivity_price(String activity_price) {
            this.activity_price = activity_price;
        }

        public double getPoint_rate() {
            return point_rate;
        }

        public void setPoint_rate(double point_rate) {
            this.point_rate = point_rate;
        }

        public String getSell_area() {
            return sell_area;
        }

        public void setSell_area(String sell_area) {
            this.sell_area = sell_area;
        }

        public int getIs_sup() {
            return is_sup;
        }

        public void setIs_sup(int is_sup) {
            this.is_sup = is_sup;
        }

        public String getBarcode() {
            return barcode;
        }

        public void setBarcode(String barcode) {
            this.barcode = barcode;
        }

        public int getCountry_id() {
            return country_id;
        }

        public void setCountry_id(int country_id) {
            this.country_id = country_id;
        }

        public String getPublish_status() {
            return publish_status;
        }

        public void setPublish_status(String publish_status) {
            this.publish_status = publish_status;
        }

        public String getRecommend_status() {
            return recommend_status;
        }

        public void setRecommend_status(String recommend_status) {
            this.recommend_status = recommend_status;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getSku_id() {
            return sku_id;
        }

        public void setSku_id(String sku_id) {
            this.sku_id = sku_id;
        }

        @Override
        public int getItemType() {
            return itemType;
        }
        public void setItemType(int itemType) {
            this.itemType = itemType;
        }
    }

}
