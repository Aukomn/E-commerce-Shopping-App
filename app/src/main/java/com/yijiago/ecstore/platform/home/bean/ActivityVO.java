package com.yijiago.ecstore.platform.home.bean;

import com.alibaba.fastjson.annotation.JSONField;

public class ActivityVO {


    /**
     * id : 56504
     * activity_id : 846
     * shop_id : 26
     * item_id : 31341
     * cat_id : 11
     * title : 澳洲爱他美金装婴幼儿奶粉3段(1-2周岁宝宝)900g【保税仓】
     * item_default_image : https://image.yijiago.com/8d/92/a5/5d71e170b0cee0a7d59b25fd96cadf8652c540af.jpg
     * price : 354.000
     * activity_price : 235.000
     * sales_count : 0
     * verify_status : agree
     * start_time : 1586343600
     * end_time : 1588176000
     * activity_tag : 限时/限量抢购
     * is_oversea : 1
     * is_revert : 0
     * sku_id : 34493
     * activity_quantity : 5
     * activity_info : {"activity_id":846,"activity_name":"0408限时限购活动","activity_tag":"限时/限量抢购","activity_desc":"0408限时限购活动-测试","apply_begin_time":1586336400,"apply_end_time":1586340000,"release_time":1586341800,"start_time":1586343600,"end_time":1588176000,"buy_limit":0,"enroll_limit":0,"limit_cat":{"1":"全球购"},"shoptype":{"flag":"品牌旗舰店","brand":"品牌专卖店","cat":"类目专营店","self":"运营商自营","ser":"服务类店铺"},"discount_min":50,"discount_max":70,"mainpush":0,"slide_images":"","enabled":0,"created_time":1586335952}
     */

    private String id;
    private String activity_id;
    private String shop_id;
    private String item_id;
    private String cat_id;
    private String title;
    private String item_default_image;
    private double price;
    private double activity_price;
    private int sales_count;
    private String verify_status;
    private long start_time;
    private long end_time;
    private String activity_tag;
    private int is_oversea;
    private int is_revert;
    private String sku_id;
    private int activity_quantity;
    private ActivityInfoBean activity_info;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getActivity_id() {
        return activity_id;
    }

    public void setActivity_id(String activity_id) {
        this.activity_id = activity_id;
    }

    public String getShop_id() {
        return shop_id;
    }

    public void setShop_id(String shop_id) {
        this.shop_id = shop_id;
    }

    public String getItem_id() {
        return item_id;
    }

    public void setItem_id(String item_id) {
        this.item_id = item_id;
    }

    public String getCat_id() {
        return cat_id;
    }

    public void setCat_id(String cat_id) {
        this.cat_id = cat_id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getItem_default_image() {
        return item_default_image;
    }

    public void setItem_default_image(String item_default_image) {
        this.item_default_image = item_default_image;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getActivity_price() {
        return activity_price;
    }

    public void setActivity_price(double activity_price) {
        this.activity_price = activity_price;
    }

    public int getSales_count() {
        return sales_count;
    }

    public void setSales_count(int sales_count) {
        this.sales_count = sales_count;
    }

    public String getVerify_status() {
        return verify_status;
    }

    public void setVerify_status(String verify_status) {
        this.verify_status = verify_status;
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

    public String getActivity_tag() {
        return activity_tag;
    }

    public void setActivity_tag(String activity_tag) {
        this.activity_tag = activity_tag;
    }

    public int getIs_oversea() {
        return is_oversea;
    }

    public void setIs_oversea(int is_oversea) {
        this.is_oversea = is_oversea;
    }

    public int getIs_revert() {
        return is_revert;
    }

    public void setIs_revert(int is_revert) {
        this.is_revert = is_revert;
    }

    public String getSku_id() {
        return sku_id;
    }

    public void setSku_id(String sku_id) {
        this.sku_id = sku_id;
    }

    public int getActivity_quantity() {
        return activity_quantity;
    }

    public void setActivity_quantity(int activity_quantity) {
        this.activity_quantity = activity_quantity;
    }

    public ActivityInfoBean getActivity_info() {
        return activity_info;
    }

    public void setActivity_info(ActivityInfoBean activity_info) {
        this.activity_info = activity_info;
    }

    public static class ActivityInfoBean {
        /**
         * activity_id : 846
         * activity_name : 0408限时限购活动
         * activity_tag : 限时/限量抢购
         * activity_desc : 0408限时限购活动-测试
         * apply_begin_time : 1586336400
         * apply_end_time : 1586340000
         * release_time : 1586341800
         * start_time : 1586343600
         * end_time : 1588176000
         * buy_limit : 0
         * enroll_limit : 0
         * limit_cat : {"1":"全球购"}
         * shoptype : {"flag":"品牌旗舰店","brand":"品牌专卖店","cat":"类目专营店","self":"运营商自营","ser":"服务类店铺"}
         * discount_min : 50
         * discount_max : 70
         * mainpush : 0
         * slide_images :
         * enabled : 0
         * created_time : 1586335952
         */

        private String activity_id;
        private String activity_name;
        private String activity_tag;
        private String activity_desc;
        private long apply_begin_time;
        private long apply_end_time;
        private long release_time;
        private long start_time;
        private long end_time;
        private int buy_limit;
        private int enroll_limit;
        private LimitCatBean limit_cat;
        private ShoptypeBean shoptype;
        private int discount_min;
        private int discount_max;
        private int mainpush;
        private String slide_images;
        private int enabled;
        private long created_time;

        public String getActivity_id() {
            return activity_id;
        }

        public void setActivity_id(String activity_id) {
            this.activity_id = activity_id;
        }

        public String getActivity_name() {
            return activity_name;
        }

        public void setActivity_name(String activity_name) {
            this.activity_name = activity_name;
        }

        public String getActivity_tag() {
            return activity_tag;
        }

        public void setActivity_tag(String activity_tag) {
            this.activity_tag = activity_tag;
        }

        public String getActivity_desc() {
            return activity_desc;
        }

        public void setActivity_desc(String activity_desc) {
            this.activity_desc = activity_desc;
        }

        public long getApply_begin_time() {
            return apply_begin_time;
        }

        public void setApply_begin_time(long apply_begin_time) {
            this.apply_begin_time = apply_begin_time;
        }

        public long getApply_end_time() {
            return apply_end_time;
        }

        public void setApply_end_time(long apply_end_time) {
            this.apply_end_time = apply_end_time;
        }

        public long getRelease_time() {
            return release_time;
        }

        public void setRelease_time(long release_time) {
            this.release_time = release_time;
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

        public int getBuy_limit() {
            return buy_limit;
        }

        public void setBuy_limit(int buy_limit) {
            this.buy_limit = buy_limit;
        }

        public int getEnroll_limit() {
            return enroll_limit;
        }

        public void setEnroll_limit(int enroll_limit) {
            this.enroll_limit = enroll_limit;
        }

        public LimitCatBean getLimit_cat() {
            return limit_cat;
        }

        public void setLimit_cat(LimitCatBean limit_cat) {
            this.limit_cat = limit_cat;
        }

        public ShoptypeBean getShoptype() {
            return shoptype;
        }

        public void setShoptype(ShoptypeBean shoptype) {
            this.shoptype = shoptype;
        }

        public int getDiscount_min() {
            return discount_min;
        }

        public void setDiscount_min(int discount_min) {
            this.discount_min = discount_min;
        }

        public int getDiscount_max() {
            return discount_max;
        }

        public void setDiscount_max(int discount_max) {
            this.discount_max = discount_max;
        }

        public int getMainpush() {
            return mainpush;
        }

        public void setMainpush(int mainpush) {
            this.mainpush = mainpush;
        }

        public String getSlide_images() {
            return slide_images;
        }

        public void setSlide_images(String slide_images) {
            this.slide_images = slide_images;
        }

        public int getEnabled() {
            return enabled;
        }

        public void setEnabled(int enabled) {
            this.enabled = enabled;
        }

        public long getCreated_time() {
            return created_time;
        }

        public void setCreated_time(long created_time) {
            this.created_time = created_time;
        }

        public static class LimitCatBean {
            /**
             * 1 : 全球购
             */

            @JSONField(name = "1")
            private String _$1;

            public String get_$1() {
                return _$1;
            }

            public void set_$1(String _$1) {
                this._$1 = _$1;
            }
        }

        public static class ShoptypeBean {
            /**
             * flag : 品牌旗舰店
             * brand : 品牌专卖店
             * cat : 类目专营店
             * self : 运营商自营
             * ser : 服务类店铺
             */

            private String flag;
            private String brand;
            private String cat;
            private String self;
            private String ser;

            public String getFlag() {
                return flag;
            }

            public void setFlag(String flag) {
                this.flag = flag;
            }

            public String getBrand() {
                return brand;
            }

            public void setBrand(String brand) {
                this.brand = brand;
            }

            public String getCat() {
                return cat;
            }

            public void setCat(String cat) {
                this.cat = cat;
            }

            public String getSelf() {
                return self;
            }

            public void setSelf(String self) {
                this.self = self;
            }

            public String getSer() {
                return ser;
            }

            public void setSer(String ser) {
                this.ser = ser;
            }
        }
    }
}
