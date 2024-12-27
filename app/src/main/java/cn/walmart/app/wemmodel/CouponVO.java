package cn.walmart.app.wemmodel;

import android.text.TextUtils;

import cn.walmart.app.wemmodel.interfaces.ICoupon;
import cn.walmart.app.wemutil.DateUtil;

import java.util.List;

public class CouponVO implements ICoupon {

    public static final int STATE_NORMAL = 0;// 未领取
    public static final int STATE_GOT = 1;// 已领取
    public static final int STATE_OVER = 2;// 已领完
    public static final int STATE_USE_BOUND = 2;// 去使用

    private int couponState;
    private boolean isChoice;
    private boolean isDisable;

    public boolean isChoice() {
        return isChoice;
    }

    public void setChoice(boolean choice) {
        isChoice = choice;
    }

    public boolean isDisable() {
        return isDisable;
    }

    public void setDisable(boolean disable) {
        isDisable = disable;
    }

    public int getCouponState() {
        if (couponNum > 0) {
            if (use_bound == 1) {
                return STATE_USE_BOUND;
            } else {
                return STATE_GOT;
            }
        } else {
            if (is_over == 0) {
                return STATE_NORMAL;
            } else {
                return STATE_OVER;
            }
        }
    }

    public static boolean isCouponsEnable(String limitAmount, String payMoney) {

        if (TextUtils.isEmpty(limitAmount) && !TextUtils.isDigitsOnly(limitAmount)) {
            return false;
        }
        final String amount = payMoney.trim();
        final String paymentAmount = amount.replace("￥", "").trim();

        if (TextUtils.isEmpty(amount) || TextUtils.isEmpty(paymentAmount)) {
            return false;
        }

        final double paymentAmountNum = Double.parseDouble(paymentAmount);
        final double limitAmountNum = Double.parseDouble(limitAmount);

        if (paymentAmountNum < limitAmountNum) {
            return false;
        }

        return true;
    }

    public String getCouponStateDesc() {
        String couponsState = "";
        if (couponNum > 0) {
            if (use_bound == 1) {
                couponsState = "去使用";
            } else {
                couponsState = "已领取";
            }
        } else {
            if (is_over == 0) {
                couponsState = "立即领取";
            } else {
                couponsState = "已领完";
            }
        }

        return couponsState;
    }

    public String getCouponsValidity() {
        long start_time = getCanuse_start_time();
        long end_time = getCanuse_end_time();
        if (start_time != 0 && end_time != 0) {
            String startTimeStr = DateUtil.formatTime(start_time, "yyyy.MM.dd");
            String endTimeStr = DateUtil.formatTime(end_time, "yyyy.MM.dd");
            return String.format("%s - %s", startTimeStr, endTimeStr);
        }

        return "";
    }

    /**
     * coupon_id : 5137
     * shop_id : 0
     * shop_name : 易佳购商城
     * coupon_name : 测试优惠券UAN2
     * coupon_desc : 测试优惠券UAN2
     * used_platform_pc : 1
     * used_platform_app : 1
     * used_platform_H5 : 0
     * lineType : 0
     * isfree : 0
     * valid_grade : 1,2,
     * all_cat_id :
     * promotion_tag : 优惠券
     * limit_money : 20
     * value_money : 15
     * deduct_money : 15
     * max_gen_quantity : 100
     * send_couponcode_quantity : 100
     * userlimit_quantity : 100
     * use_bound : 0
     * coupon_prefix : BUOEJ
     * coupon_key : czoxMToiY2
     * cansend_start_time : 1583251200
     * cansend_end_time : 1585670399
     * canuse_start_time : 1583251200
     * canuse_end_time : 1586361591
     * created_time : 1583312061
     * coupon_status : agree
     * used_platform_wap : 1
     * phones : null
     * is_exhibition : 0
     * cat_id :
     * cat_id_spc :
     * fromtype : 0
     * is_voucher : 1
     * shop_ids : 803,804,805,808,
     * is_gifts : 0
     * use_day : 9
     * use_style : 1
     * is_redpacket : 0
     * rands : null
     * red_min_money : 0
     * red_max_money : 0
     * red_type : 0
     * shop_type : null
     * national_ornot : null
     * delivery_range : null
     * delivery_range_type : null
     * old_quantity : 0
     * obtain_time : null
     * shops : [{"voucher_id":717,"coupon_id":5137,"shop_id":803,"shop_name":"联盛超市浪井店预生产0909","org_code":"0108","shop_latitude":"29.726647","shop_longitude":"115.988643","delivery":"M","delivery_range_type":"2","delivery_range":[{"x":121.405681,"y":31.172309},{"x":121.409956,"y":31.173149},{"x":121.414436,"y":31.17403},{"x":121.41487,"y":31.172368},{"x":121.413363,"y":31.169986},{"x":121.408599,"y":31.168733}],"costs":[{"add_distance":1,"add_distance_price":0,"add_weight":1,"add_weight_price":2,"price":0.1,"start_distance":25,"start_price":10,"start_weight":150,"time":"00:00-23:59"}],"phone":"13433557814,13416970770"},{"voucher_id":718,"coupon_id":5137,"shop_id":804,"shop_name":"联盛超市沙河店预生产0101","org_code":"0118","shop_latitude":"29.625234","shop_longitude":"115.906911","delivery":"M","delivery_range_type":"2","delivery_range":[{"x":115.9044,"y":29.622774},{"x":115.908563,"y":29.629862},{"x":115.910623,"y":29.631951},{"x":115.921095,"y":29.623222},{"x":115.918691,"y":29.617215},{"x":115.914056,"y":29.612775}],"costs":[{"add_distance":1,"add_distance_price":2,"add_weight":1,"add_weight_price":2,"price":1,"start_distance":3,"start_price":20,"start_weight":20,"time":"00:00-23:59"}],"phone":"13416970770"},{"voucher_id":719,"coupon_id":5137,"shop_id":805,"shop_name":"测试门店","org_code":"2345","shop_latitude":"29.726647","shop_longitude":"115.988643","delivery":"S","delivery_range_type":"1","delivery_range":[{"x":115.988643,"y":29.726647,"radius":3000}],"costs":"","phone":""},{"voucher_id":720,"coupon_id":5137,"shop_id":808,"shop_name":"预生产2001店","org_code":"2001","shop_latitude":"29.625234","shop_longitude":"115.906911","delivery":"S","delivery_range_type":"1","delivery_range":[{"x":115.906911,"y":29.625234,"radius":3000}],"costs":[{"add_distance":0,"add_distance_price":0,"add_weight":1,"add_weight_price":2,"price":5,"start_distance":3,"start_price":39,"start_weight":10,"time":"00:30-23:30"}],"phone":""}]
     * use_money : 15
     * state : 0
     * is_over : 1
     */

    private String coupon_id;
    private String coupon_code;
    private String shop_id;
    private String shop_name;
    private String coupon_name;
    private String coupon_desc;
    private String coupon_type;
    private String used_platform_pc;
    private String used_platform_app;
    private String used_platform_H5;
    private String lineType;
    private String isfree;
    private String valid_grade;
    private String all_cat_id;
    private String promotion_tag;
    private String limit_money;
    private int value_money;
    private String deduct_money;
    private int max_gen_quantity;
    private int send_couponcode_quantity;
    private int userlimit_quantity;
    private int use_bound;
    private String coupon_prefix;
    private String coupon_key;
    private int cansend_start_time;
    private long cansend_end_time;
    private long canuse_start_time;
    private long canuse_end_time;
    private long created_time;
    private String coupon_status;
    private String used_platform_wap;
    private Object phones;
    private String is_exhibition;
    private String cat_id;
    private String cat_id_spc;
    private String fromtype;
    private String is_voucher;
    private String shop_ids;
    private String is_gifts;
    private String use_day;
    private String use_style;
    private String is_redpacket;
    private Object rands;
    private int red_min_money;
    private int red_max_money;
    private int couponNum;
    private int is_check;
    private String red_type;
    private String shop_type;
    private int national_ornot;
    private Object delivery_range;
    private Object delivery_range_type;
    private int old_quantity;
    private Object obtain_time;
    private int use_money;
    private int state;
    private int is_over;
    private List<ShopsBean> shops;

    public String getCoupon_code() {
        return coupon_code;
    }

    public void setCoupon_code(String coupon_code) {
        this.coupon_code = coupon_code;
    }

    public int getCouponNum() {
        return couponNum;
    }

    public void setCouponNum(int couponNum) {
        this.couponNum = couponNum;
    }

    public int getIs_check() {
        return is_check;
    }

    public void setIs_check(int is_check) {
        this.is_check = is_check;
    }

    public String getCoupon_type() {
        return coupon_type;
    }

    public void setCoupon_type(String coupon_type) {
        this.coupon_type = coupon_type;
    }

    public String getCoupon_id() {
        return coupon_id;
    }

    public void setCoupon_id(String coupon_id) {
        this.coupon_id = coupon_id;
    }

    public String getShop_id() {
        return shop_id;
    }

    public void setShop_id(String shop_id) {
        this.shop_id = shop_id;
    }

    public String getShop_name() {
        return shop_name;
    }

    public void setShop_name(String shop_name) {
        this.shop_name = shop_name;
    }

    public String getCoupon_name() {
        return coupon_name;
    }

    public void setCoupon_name(String coupon_name) {
        this.coupon_name = coupon_name;
    }

    public String getCoupon_desc() {
        return coupon_desc;
    }

    public void setCoupon_desc(String coupon_desc) {
        this.coupon_desc = coupon_desc;
    }

    public String getUsed_platform_pc() {
        return used_platform_pc;
    }

    public void setUsed_platform_pc(String used_platform_pc) {
        this.used_platform_pc = used_platform_pc;
    }

    public String getUsed_platform_app() {
        return used_platform_app;
    }

    public void setUsed_platform_app(String used_platform_app) {
        this.used_platform_app = used_platform_app;
    }

    public String getUsed_platform_H5() {
        return used_platform_H5;
    }

    public void setUsed_platform_H5(String used_platform_H5) {
        this.used_platform_H5 = used_platform_H5;
    }

    public String getLineType() {
        return lineType;
    }

    public void setLineType(String lineType) {
        this.lineType = lineType;
    }

    public String getIsfree() {
        return isfree;
    }

    public void setIsfree(String isfree) {
        this.isfree = isfree;
    }

    public String getValid_grade() {
        return valid_grade;
    }

    public void setValid_grade(String valid_grade) {
        this.valid_grade = valid_grade;
    }

    public String getAll_cat_id() {
        return all_cat_id;
    }

    public void setAll_cat_id(String all_cat_id) {
        this.all_cat_id = all_cat_id;
    }

    public String getPromotion_tag() {
        return promotion_tag;
    }

    public void setPromotion_tag(String promotion_tag) {
        this.promotion_tag = promotion_tag;
    }

    public String getLimit_money() {
        return limit_money;
    }

    public void setLimit_money(String limit_money) {
        this.limit_money = limit_money;
    }

    public int getValue_money() {
        return value_money;
    }

    public void setValue_money(int value_money) {
        this.value_money = value_money;
    }

    public String getDeduct_money() {
        return deduct_money;
    }

    public void setDeduct_money(String deduct_money) {
        this.deduct_money = deduct_money;
    }

    public int getMax_gen_quantity() {
        return max_gen_quantity;
    }

    public void setMax_gen_quantity(int max_gen_quantity) {
        this.max_gen_quantity = max_gen_quantity;
    }

    public int getSend_couponcode_quantity() {
        return send_couponcode_quantity;
    }

    public void setSend_couponcode_quantity(int send_couponcode_quantity) {
        this.send_couponcode_quantity = send_couponcode_quantity;
    }

    public int getUserlimit_quantity() {
        return userlimit_quantity;
    }

    public void setUserlimit_quantity(int userlimit_quantity) {
        this.userlimit_quantity = userlimit_quantity;
    }

    public int getUse_bound() {
        return use_bound;
    }

    public void setUse_bound(int use_bound) {
        this.use_bound = use_bound;
    }

    public String getCoupon_prefix() {
        return coupon_prefix;
    }

    public void setCoupon_prefix(String coupon_prefix) {
        this.coupon_prefix = coupon_prefix;
    }

    public String getCoupon_key() {
        return coupon_key;
    }

    public void setCoupon_key(String coupon_key) {
        this.coupon_key = coupon_key;
    }

    public int getCansend_start_time() {
        return cansend_start_time;
    }

    public void setCansend_start_time(int cansend_start_time) {
        this.cansend_start_time = cansend_start_time;
    }

    public long getCansend_end_time() {
        return cansend_end_time;
    }

    public void setCansend_end_time(long cansend_end_time) {
        this.cansend_end_time = cansend_end_time;
    }

    public long getCanuse_start_time() {
        return canuse_start_time;
    }

    public void setCanuse_start_time(long canuse_start_time) {
        this.canuse_start_time = canuse_start_time;
    }

    public long getCanuse_end_time() {
        return canuse_end_time;
    }

    public void setCanuse_end_time(long canuse_end_time) {
        this.canuse_end_time = canuse_end_time;
    }

    public long getCreated_time() {
        return created_time;
    }

    public void setCreated_time(int created_time) {
        this.created_time = created_time;
    }

    public String getCoupon_status() {
        return coupon_status;
    }

    public void setCoupon_status(String coupon_status) {
        this.coupon_status = coupon_status;
    }

    public String getUsed_platform_wap() {
        return used_platform_wap;
    }

    public void setUsed_platform_wap(String used_platform_wap) {
        this.used_platform_wap = used_platform_wap;
    }

    public Object getPhones() {
        return phones;
    }

    public void setPhones(Object phones) {
        this.phones = phones;
    }

    public String getIs_exhibition() {
        return is_exhibition;
    }

    public void setIs_exhibition(String is_exhibition) {
        this.is_exhibition = is_exhibition;
    }

    public String getCat_id() {
        return cat_id;
    }

    public void setCat_id(String cat_id) {
        this.cat_id = cat_id;
    }

    public String getCat_id_spc() {
        return cat_id_spc;
    }

    public void setCat_id_spc(String cat_id_spc) {
        this.cat_id_spc = cat_id_spc;
    }

    public String getFromtype() {
        return fromtype;
    }

    public void setFromtype(String fromtype) {
        this.fromtype = fromtype;
    }

    public String getIs_voucher() {
        return is_voucher;
    }

    public void setIs_voucher(String is_voucher) {
        this.is_voucher = is_voucher;
    }

    public String getShop_ids() {
        return shop_ids;
    }

    public void setShop_ids(String shop_ids) {
        this.shop_ids = shop_ids;
    }

    public String getIs_gifts() {
        return is_gifts;
    }

    public void setIs_gifts(String is_gifts) {
        this.is_gifts = is_gifts;
    }

    public String getUse_day() {
        return use_day;
    }

    public void setUse_day(String use_day) {
        this.use_day = use_day;
    }

    public String getUse_style() {
        return use_style;
    }

    public void setUse_style(String use_style) {
        this.use_style = use_style;
    }

    public String getIs_redpacket() {
        return is_redpacket;
    }

    public void setIs_redpacket(String is_redpacket) {
        this.is_redpacket = is_redpacket;
    }

    public Object getRands() {
        return rands;
    }

    public void setRands(Object rands) {
        this.rands = rands;
    }

    public int getRed_min_money() {
        return red_min_money;
    }

    public void setRed_min_money(int red_min_money) {
        this.red_min_money = red_min_money;
    }

    public int getRed_max_money() {
        return red_max_money;
    }

    public void setRed_max_money(int red_max_money) {
        this.red_max_money = red_max_money;
    }

    public String getRed_type() {
        return red_type;
    }

    public void setRed_type(String red_type) {
        this.red_type = red_type;
    }

    public Object getShop_type() {
        return shop_type;
    }

    public void setShop_type(String shop_type) {
        this.shop_type = shop_type;
    }

    public int getNational_ornot() {
        return national_ornot;
    }

    public void setNational_ornot(int national_ornot) {
        this.national_ornot = national_ornot;
    }

    public Object getDelivery_range() {
        return delivery_range;
    }

    public void setDelivery_range(Object delivery_range) {
        this.delivery_range = delivery_range;
    }

    public Object getDelivery_range_type() {
        return delivery_range_type;
    }

    public void setDelivery_range_type(Object delivery_range_type) {
        this.delivery_range_type = delivery_range_type;
    }

    public int getOld_quantity() {
        return old_quantity;
    }

    public void setOld_quantity(int old_quantity) {
        this.old_quantity = old_quantity;
    }

    public Object getObtain_time() {
        return obtain_time;
    }

    public void setObtain_time(Object obtain_time) {
        this.obtain_time = obtain_time;
    }

    public int getUse_money() {
        return use_money;
    }

    public void setUse_money(int use_money) {
        this.use_money = use_money;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public int getIs_over() {
        return is_over;
    }

    public void setIs_over(int is_over) {
        this.is_over = is_over;
    }

    public List<ShopsBean> getShops() {
        return shops;
    }

    public void setShops(List<ShopsBean> shops) {
        this.shops = shops;
    }

    public static class ShopsBean {

        /**
         * voucher_id : 717
         * coupon_id : 5137
         * shop_id : 803
         * shop_name : 联盛超市浪井店预生产0909
         * org_code : 0108
         * shop_latitude : 29.726647
         * shop_longitude : 115.988643
         * delivery : M
         * delivery_range_type : 2
         * delivery_range : [{"x":121.405681,"y":31.172309},{"x":121.409956,"y":31.173149},{"x":121.414436,"y":31.17403},{"x":121.41487,"y":31.172368},{"x":121.413363,"y":31.169986},{"x":121.408599,"y":31.168733}]
         * costs : [{"add_distance":1,"add_distance_price":0,"add_weight":1,"add_weight_price":2,"price":0.1,"start_distance":25,"start_price":10,"start_weight":150,"time":"00:00-23:59"}]
         * phone : 13433557814,13416970770
         */

        private int voucher_id;
        private int coupon_id;
        private int shop_id;
        private String shop_name;
        private String org_code;
        private String shop_latitude;
        private String shop_longitude;
        private String delivery;
        private String delivery_range_type;
        private String phone;
        private List<DeliveryRangeBean> delivery_range;
        private List<CostsBean> costs;

        public int getVoucher_id() {
            return voucher_id;
        }

        public void setVoucher_id(int voucher_id) {
            this.voucher_id = voucher_id;
        }

        public int getCoupon_id() {
            return coupon_id;
        }

        public void setCoupon_id(int coupon_id) {
            this.coupon_id = coupon_id;
        }

        public int getShop_id() {
            return shop_id;
        }

        public void setShop_id(int shop_id) {
            this.shop_id = shop_id;
        }

        public String getShop_name() {
            return shop_name;
        }

        public void setShop_name(String shop_name) {
            this.shop_name = shop_name;
        }

        public String getOrg_code() {
            return org_code;
        }

        public void setOrg_code(String org_code) {
            this.org_code = org_code;
        }

        public String getShop_latitude() {
            return shop_latitude;
        }

        public void setShop_latitude(String shop_latitude) {
            this.shop_latitude = shop_latitude;
        }

        public String getShop_longitude() {
            return shop_longitude;
        }

        public void setShop_longitude(String shop_longitude) {
            this.shop_longitude = shop_longitude;
        }

        public String getDelivery() {
            return delivery;
        }

        public void setDelivery(String delivery) {
            this.delivery = delivery;
        }

        public String getDelivery_range_type() {
            return delivery_range_type;
        }

        public void setDelivery_range_type(String delivery_range_type) {
            this.delivery_range_type = delivery_range_type;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public List<DeliveryRangeBean> getDelivery_range() {
            return delivery_range;
        }

        public void setDelivery_range(List<DeliveryRangeBean> delivery_range) {
            this.delivery_range = delivery_range;
        }

        public List<CostsBean> getCosts() {
            return costs;
        }

        public void setCosts(List<CostsBean> costs) {
            this.costs = costs;
        }

        public static class DeliveryRangeBean {
            /**
             * x : 121.405681
             * y : 31.172309
             */

            private double x;
            private double y;

            public double getX() {
                return x;
            }

            public void setX(double x) {
                this.x = x;
            }

            public double getY() {
                return y;
            }

            public void setY(double y) {
                this.y = y;
            }
        }

        public static class CostsBean {
            /**
             * add_distance : 1
             * add_distance_price : 0
             * add_weight : 1
             * add_weight_price : 2
             * price : 0.1
             * start_distance : 25
             * start_price : 10
             * start_weight : 150
             * time : 00:00-23:59
             */

            private int add_distance;
            private int add_distance_price;
            private int add_weight;
            private int add_weight_price;
            private double price;
            private int start_distance;
            private int start_price;
            private int start_weight;
            private String time;

            public int getAdd_distance() {
                return add_distance;
            }

            public void setAdd_distance(int add_distance) {
                this.add_distance = add_distance;
            }

            public int getAdd_distance_price() {
                return add_distance_price;
            }

            public void setAdd_distance_price(int add_distance_price) {
                this.add_distance_price = add_distance_price;
            }

            public int getAdd_weight() {
                return add_weight;
            }

            public void setAdd_weight(int add_weight) {
                this.add_weight = add_weight;
            }

            public int getAdd_weight_price() {
                return add_weight_price;
            }

            public void setAdd_weight_price(int add_weight_price) {
                this.add_weight_price = add_weight_price;
            }

            public double getPrice() {
                return price;
            }

            public void setPrice(double price) {
                this.price = price;
            }

            public int getStart_distance() {
                return start_distance;
            }

            public void setStart_distance(int start_distance) {
                this.start_distance = start_distance;
            }

            public int getStart_price() {
                return start_price;
            }

            public void setStart_price(int start_price) {
                this.start_price = start_price;
            }

            public int getStart_weight() {
                return start_weight;
            }

            public void setStart_weight(int start_weight) {
                this.start_weight = start_weight;
            }

            public String getTime() {
                return time;
            }

            public void setTime(String time) {
                this.time = time;
            }
        }
    }

}