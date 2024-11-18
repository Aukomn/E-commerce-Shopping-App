package com.yijiago.ecstore.platform.goods.bean;

import android.text.TextUtils;


import com.yijiago.ecstore.platform.goods.model.ShopType;

import java.util.List;

public class ShopVO {

    /**
     * @return 是否服务类店铺
     */
    public boolean isService() {
        return ShopType.TYPE_SERVICE.equals(shop_type);
    }

    public boolean isMarkets() {
        return ShopType.TYPE_MARKET.equals(shop_type);
    }

    /**
     * @return 是否全球购店铺
     */
    public boolean isOversea() {
        return national_ornot == 1;
    }

    public String getTaxRuleRichText() {
        if (isOversea()) {
            return getTax_rule();
        }

        return getOversea_policy() + "";
    }

    public String getBusinessHours() {
        if (!TextUtils.isEmpty(operate_time_range)) {
            return operate_time_range;
        }
        if (getOperate_start_time() == null || getOperate_end_time() == null)
            return "";
        final String startTime = getOperate_start_time();
        final String endTime = getOperate_end_time();

        return String.format("%s-%s", startTime, endTime);
    }

    /**
     * shop_id : 359
     * shop_name : 测试服务类店铺
     * shop_descript : 测试服务类店铺
     * shop_type : ser
     * seller_id : 716
     * status : active
     * open_time : 1490251577
     * close_time : 1561363013
     * close_reason :
     * shop_logo : https://pre.yijiago.com/images/db/61/34/0179894260bba4e259fd112009d271e24aacbe2d.png
     * shopuser_name : 测试
     * qq : 13433557814
     * wangwang :
     * email : 11111@qq.com
     * mobile : 18390023558
     * shopuser_identity : 431381198109106573
     * shopuser_identity_faceimg : null
     * shopuser_identity_backimg : null
     * shop_area : 1111111111
     * shop_addr : 联盛大市场
     * bulletin : null
     * shop_bcontacts : 测试
     * shop_bmobile : 13433557814
     * shop_bemail : 11111@qq.com
     * shop_bqq : 13433557814
     * exchange_goods_barea : 江西省九江市九江县县城内
     * exchange_goods_baddr : 联盛大市场
     * national_ornot : 0
     * detail_logo :
     * shop_bpostcode : 332100
     * show_fav : 1
     * nature : 0
     * shop_service :
     * after_service :
     * shop_longitude : 115.9137260783
     * shop_latitude : 29.6212684547
     * shop_avg_price : 48.000
     * sellerid : 13241234
     * settingid : 12341234
     * operate_start_time : 09:00
     * operate_end_time : 21:00
     * shop_area_regionid : 360000|360400|360424|900033
     * customhouse_id : 0
     * business_id : 1
     * click_num : 5
     * province : 360000
     * city : 360400
     * area : 360424
     * street : 9994
     * point_status : 1
     * smallmoney_status : 1
     * redeposit_status : 1
     * checkbill_status : 1
     * checkbill_point : 2.000
     * tax_rule : null
     * oversea_policy : null
     * account_period :
     * alipay_rate : 0.006
     * wxpay_rate : 0.006
     * unionpay_rate : 0.006
     * redeposit_rate : 0
     * smalldeposit_rate : 0.03
     * storeCode : 0
     * yy_status : 1
     * template_type : 0
     * appointment_days : null
     * appointment_interval : null
     * ziti_interval : null
     * is_mall : 0
     * plaza_id : null
     * checkbill_tag :
     * offlinepaybill_info : []
     * distance : 0
     * goods : [{"item_id":6364756,"shop_id":359,"cat_id":1270,"brand_id":2835,"shop_cat_id":"2186","title":"测试20180820121","sub_title":"","bn":"G5D5BBA97A456C","price":"8.000","point_rate":0,"cost_price":"6.000","mkt_price":"15.000","image_default_id":"https://image.yijiago.com/c6/72/48/d2a00a9c9ff0755cf9acab604cdc61426eb02bcd.png","list_image":"https://image.yijiago.com/c6/72/48/d2a00a9c9ff0755cf9acab604cdc61426eb02bcd.png","vrt_begin_time":1586275200,"vrt_end_time":1587571199,"meal_type":1,"props_name":null,"is_virtual":0,"approve_status":"onsale","sold_quantity":"12"}]
     */

    private String shop_id;
    private String shop_name;
    private String shop_descript;
    private String shop_type;
    private int is_mall;
    private int is_shopping;
    private int seller_id;
    private String status;
    private int open_time;
    private int close_time;
    private String close_reason;
    private String shop_logo;
    private String shopuser_name;
    private String qq;
    private String wangwang;
    private String email;
    private String mobile;
    private String shopuser_identity;
    private Object shopuser_identity_faceimg;
    private Object shopuser_identity_backimg;
    private String shop_area;
    private String shop_addr;
    private Object bulletin;
    private String shop_bcontacts;
    private String shop_bmobile;
    private String shop_bemail;
    private String shop_bqq;
    private String exchange_goods_barea;
    private String exchange_goods_baddr;
    private int national_ornot;
    private String detail_logo;
    private String shop_bpostcode;
    private String show_fav;
    private String nature;
    private String shop_service;
    private String after_service;
    private double shop_longitude;
    private double shop_latitude;
    private double shop_avg_price;
    private String sellerid;
    private String settingid;
    private String operate_start_time;
    private String operate_end_time;
    private String shop_area_regionid;
    private int customhouse_id;
    private int business_id;
    private int click_num;
    private int province;
    private int city;
    private int area;
    private int street;
    private String point_status;
    private String smallmoney_status;
    private String redeposit_status;
    private int checkbill_status;
    private String checkbill_point;
    private String tax_rule;
    private Object oversea_policy;
    private String account_period;
    private String alipay_rate;
    private String wxpay_rate;
    private String unionpay_rate;
    private String redeposit_rate;
    private String smalldeposit_rate;
    private String storeCode;
    private String yy_status;
    private String template_type;
    private Object appointment_days;
    private Object appointment_interval;
    private Object ziti_interval;
    private String plaza_id;
    private String checkbill_tag;
    private String distance;
    private List<?> offlinepaybill_info;
    private List<GoodsBean> goods;
    private String logistics_type;
    private String operate_time_range;

    public String getOperate_time_range() {
        return operate_time_range;
    }

    public void setOperate_time_range(String operate_time_range) {
        this.operate_time_range = operate_time_range;
    }

    public String getLogistics_type() {
        return logistics_type;
    }

    public void setLogistics_type(String logistics_type) {
        this.logistics_type = logistics_type;
    }

    public int getIs_mall() {
        return is_mall;
    }

    public String getPlaza_id() {
        return plaza_id;
    }

    public void setIs_mall(int is_mall) {
        this.is_mall = is_mall;
    }

    public int getIs_shopping() {
        return is_shopping;
    }

    public void setIs_shopping(int is_shopping) {
        this.is_shopping = is_shopping;
    }

    public void setPlaza_id(String plaza_id) {
        this.plaza_id = plaza_id;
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

    public String getShop_descript() {
        return shop_descript;
    }

    public void setShop_descript(String shop_descript) {
        this.shop_descript = shop_descript;
    }

    public String getShop_type() {
        return shop_type;
    }

    public void setShop_type(String shop_type) {
        this.shop_type = shop_type;
    }

    public int getSeller_id() {
        return seller_id;
    }

    public void setSeller_id(int seller_id) {
        this.seller_id = seller_id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getOpen_time() {
        return open_time;
    }

    public void setOpen_time(int open_time) {
        this.open_time = open_time;
    }

    public int getClose_time() {
        return close_time;
    }

    public void setClose_time(int close_time) {
        this.close_time = close_time;
    }

    public String getClose_reason() {
        return close_reason;
    }

    public void setClose_reason(String close_reason) {
        this.close_reason = close_reason;
    }

    public String getShop_logo() {
        return shop_logo;
    }

    public void setShop_logo(String shop_logo) {
        this.shop_logo = shop_logo;
    }

    public String getShopuser_name() {
        return shopuser_name;
    }

    public void setShopuser_name(String shopuser_name) {
        this.shopuser_name = shopuser_name;
    }

    public String getQq() {
        return qq;
    }

    public void setQq(String qq) {
        this.qq = qq;
    }

    public String getWangwang() {
        return wangwang;
    }

    public void setWangwang(String wangwang) {
        this.wangwang = wangwang;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getShopuser_identity() {
        return shopuser_identity;
    }

    public void setShopuser_identity(String shopuser_identity) {
        this.shopuser_identity = shopuser_identity;
    }

    public Object getShopuser_identity_faceimg() {
        return shopuser_identity_faceimg;
    }

    public void setShopuser_identity_faceimg(Object shopuser_identity_faceimg) {
        this.shopuser_identity_faceimg = shopuser_identity_faceimg;
    }

    public Object getShopuser_identity_backimg() {
        return shopuser_identity_backimg;
    }

    public void setShopuser_identity_backimg(Object shopuser_identity_backimg) {
        this.shopuser_identity_backimg = shopuser_identity_backimg;
    }

    public String getShop_area() {
        return shop_area;
    }

    public void setShop_area(String shop_area) {
        this.shop_area = shop_area;
    }

    public String getShop_addr() {
        return shop_addr;
    }

    public void setShop_addr(String shop_addr) {
        this.shop_addr = shop_addr;
    }

    public Object getBulletin() {
        return bulletin;
    }

    public void setBulletin(Object bulletin) {
        this.bulletin = bulletin;
    }

    public String getShop_bcontacts() {
        return shop_bcontacts;
    }

    public void setShop_bcontacts(String shop_bcontacts) {
        this.shop_bcontacts = shop_bcontacts;
    }

    public String getShop_bmobile() {
        return shop_bmobile;
    }

    public void setShop_bmobile(String shop_bmobile) {
        this.shop_bmobile = shop_bmobile;
    }

    public String getShop_bemail() {
        return shop_bemail;
    }

    public void setShop_bemail(String shop_bemail) {
        this.shop_bemail = shop_bemail;
    }

    public String getShop_bqq() {
        return shop_bqq;
    }

    public void setShop_bqq(String shop_bqq) {
        this.shop_bqq = shop_bqq;
    }

    public String getExchange_goods_barea() {
        return exchange_goods_barea;
    }

    public void setExchange_goods_barea(String exchange_goods_barea) {
        this.exchange_goods_barea = exchange_goods_barea;
    }

    public String getExchange_goods_baddr() {
        return exchange_goods_baddr;
    }

    public void setExchange_goods_baddr(String exchange_goods_baddr) {
        this.exchange_goods_baddr = exchange_goods_baddr;
    }

    public int getNational_ornot() {
        return national_ornot;
    }

    public void setNational_ornot(int national_ornot) {
        this.national_ornot = national_ornot;
    }

    public String getDetail_logo() {
        return detail_logo;
    }

    public void setDetail_logo(String detail_logo) {
        this.detail_logo = detail_logo;
    }

    public String getShop_bpostcode() {
        return shop_bpostcode;
    }

    public void setShop_bpostcode(String shop_bpostcode) {
        this.shop_bpostcode = shop_bpostcode;
    }

    public String getShow_fav() {
        return show_fav;
    }

    public void setShow_fav(String show_fav) {
        this.show_fav = show_fav;
    }

    public String getNature() {
        return nature;
    }

    public void setNature(String nature) {
        this.nature = nature;
    }

    public String getShop_service() {
        return shop_service;
    }

    public void setShop_service(String shop_service) {
        this.shop_service = shop_service;
    }

    public String getAfter_service() {
        return after_service;
    }

    public void setAfter_service(String after_service) {
        this.after_service = after_service;
    }

    public double getShop_longitude() {
        return shop_longitude;
    }

    public void setShop_longitude(double shop_longitude) {
        this.shop_longitude = shop_longitude;
    }

    public double getShop_latitude() {
        return shop_latitude;
    }

    public void setShop_latitude(double shop_latitude) {
        this.shop_latitude = shop_latitude;
    }

    public double getShop_avg_price() {
        return shop_avg_price;
    }

    public void setShop_avg_price(double shop_avg_price) {
        this.shop_avg_price = shop_avg_price;
    }

    public String getSellerid() {
        return sellerid;
    }

    public void setSellerid(String sellerid) {
        this.sellerid = sellerid;
    }

    public String getSettingid() {
        return settingid;
    }

    public void setSettingid(String settingid) {
        this.settingid = settingid;
    }

    public String getOperate_start_time() {
        return operate_start_time;
    }

    public void setOperate_start_time(String operate_start_time) {
        this.operate_start_time = operate_start_time;
    }

    public String getOperate_end_time() {
        return operate_end_time;
    }

    public void setOperate_end_time(String operate_end_time) {
        this.operate_end_time = operate_end_time;
    }

    public String getShop_area_regionid() {
        return shop_area_regionid;
    }

    public void setShop_area_regionid(String shop_area_regionid) {
        this.shop_area_regionid = shop_area_regionid;
    }

    public int getCustomhouse_id() {
        return customhouse_id;
    }

    public void setCustomhouse_id(int customhouse_id) {
        this.customhouse_id = customhouse_id;
    }

    public int getBusiness_id() {
        return business_id;
    }

    public void setBusiness_id(int business_id) {
        this.business_id = business_id;
    }

    public int getClick_num() {
        return click_num;
    }

    public void setClick_num(int click_num) {
        this.click_num = click_num;
    }

    public int getProvince() {
        return province;
    }

    public void setProvince(int province) {
        this.province = province;
    }

    public int getCity() {
        return city;
    }

    public void setCity(int city) {
        this.city = city;
    }

    public int getArea() {
        return area;
    }

    public void setArea(int area) {
        this.area = area;
    }

    public int getStreet() {
        return street;
    }

    public void setStreet(int street) {
        this.street = street;
    }

    public String getPoint_status() {
        return point_status;
    }

    public void setPoint_status(String point_status) {
        this.point_status = point_status;
    }

    public String getSmallmoney_status() {
        return smallmoney_status;
    }

    public void setSmallmoney_status(String smallmoney_status) {
        this.smallmoney_status = smallmoney_status;
    }

    public String getRedeposit_status() {
        return redeposit_status;
    }

    public void setRedeposit_status(String redeposit_status) {
        this.redeposit_status = redeposit_status;
    }

    public int getCheckbill_status() {
        return checkbill_status;
    }

    public void setCheckbill_status(int checkbill_status) {
        this.checkbill_status = checkbill_status;
    }

    public String getCheckbill_point() {
        return checkbill_point;
    }

    public void setCheckbill_point(String checkbill_point) {
        this.checkbill_point = checkbill_point;
    }

    public String getTax_rule() {
        return tax_rule;
    }

    public void setTax_rule(String tax_rule) {
        this.tax_rule = tax_rule;
    }

    public Object getOversea_policy() {
        return oversea_policy;
    }

    public void setOversea_policy(Object oversea_policy) {
        this.oversea_policy = oversea_policy;
    }

    public String getAccount_period() {
        return account_period;
    }

    public void setAccount_period(String account_period) {
        this.account_period = account_period;
    }

    public String getAlipay_rate() {
        return alipay_rate;
    }

    public void setAlipay_rate(String alipay_rate) {
        this.alipay_rate = alipay_rate;
    }

    public String getWxpay_rate() {
        return wxpay_rate;
    }

    public void setWxpay_rate(String wxpay_rate) {
        this.wxpay_rate = wxpay_rate;
    }

    public String getUnionpay_rate() {
        return unionpay_rate;
    }

    public void setUnionpay_rate(String unionpay_rate) {
        this.unionpay_rate = unionpay_rate;
    }

    public String getRedeposit_rate() {
        return redeposit_rate;
    }

    public void setRedeposit_rate(String redeposit_rate) {
        this.redeposit_rate = redeposit_rate;
    }

    public String getSmalldeposit_rate() {
        return smalldeposit_rate;
    }

    public void setSmalldeposit_rate(String smalldeposit_rate) {
        this.smalldeposit_rate = smalldeposit_rate;
    }

    public String getStoreCode() {
        return storeCode;
    }

    public void setStoreCode(String storeCode) {
        this.storeCode = storeCode;
    }

    public String getYy_status() {
        return yy_status;
    }

    public void setYy_status(String yy_status) {
        this.yy_status = yy_status;
    }

    public String getTemplate_type() {
        return template_type;
    }

    public void setTemplate_type(String template_type) {
        this.template_type = template_type;
    }

    public Object getAppointment_days() {
        return appointment_days;
    }

    public void setAppointment_days(Object appointment_days) {
        this.appointment_days = appointment_days;
    }

    public Object getAppointment_interval() {
        return appointment_interval;
    }

    public void setAppointment_interval(Object appointment_interval) {
        this.appointment_interval = appointment_interval;
    }

    public Object getZiti_interval() {
        return ziti_interval;
    }

    public void setZiti_interval(Object ziti_interval) {
        this.ziti_interval = ziti_interval;
    }

    public String getCheckbill_tag() {
        return checkbill_tag;
    }

    public void setCheckbill_tag(String checkbill_tag) {
        this.checkbill_tag = checkbill_tag;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public List<?> getOfflinepaybill_info() {
        return offlinepaybill_info;
    }

    public void setOfflinepaybill_info(List<?> offlinepaybill_info) {
        this.offlinepaybill_info = offlinepaybill_info;
    }

    public List<GoodsBean> getGoods() {
        return goods;
    }

    public void setGoods(List<GoodsBean> goods) {
        this.goods = goods;
    }

    public static class GoodsBean {
        /**
         * item_id : 6364756
         * shop_id : 359
         * cat_id : 1270
         * brand_id : 2835
         * shop_cat_id : 2186
         * title : 测试20180820121
         * sub_title :
         * bn : G5D5BBA97A456C
         * price : 8.000
         * point_rate : 0
         * cost_price : 6.000
         * mkt_price : 15.000
         * image_default_id : https://image.yijiago.com/c6/72/48/d2a00a9c9ff0755cf9acab604cdc61426eb02bcd.png
         * list_image : https://image.yijiago.com/c6/72/48/d2a00a9c9ff0755cf9acab604cdc61426eb02bcd.png
         * vrt_begin_time : 1586275200
         * vrt_end_time : 1587571199
         * meal_type : 1
         * props_name : null
         * is_virtual : 0
         * approve_status : onsale
         * sold_quantity : 12
         */

        private int item_id;
        private int shop_id;
        private int cat_id;
        private int brand_id;
        private String shop_cat_id;
        private String title;
        private String sub_title;
        private String bn;
        private String price;
        private int point_rate;
        private String cost_price;
        private String mkt_price;
        private String image_default_id;
        private String list_image;
        private int vrt_begin_time;
        private int vrt_end_time;
        private int meal_type;
        private Object props_name;
        private int is_virtual;
        private String approve_status;
        private String sold_quantity;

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

        public int getCat_id() {
            return cat_id;
        }

        public void setCat_id(int cat_id) {
            this.cat_id = cat_id;
        }

        public int getBrand_id() {
            return brand_id;
        }

        public void setBrand_id(int brand_id) {
            this.brand_id = brand_id;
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

        public String getSub_title() {
            return sub_title;
        }

        public void setSub_title(String sub_title) {
            this.sub_title = sub_title;
        }

        public String getBn() {
            return bn;
        }

        public void setBn(String bn) {
            this.bn = bn;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public int getPoint_rate() {
            return point_rate;
        }

        public void setPoint_rate(int point_rate) {
            this.point_rate = point_rate;
        }

        public String getCost_price() {
            return cost_price;
        }

        public void setCost_price(String cost_price) {
            this.cost_price = cost_price;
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

        public String getList_image() {
            return list_image;
        }

        public void setList_image(String list_image) {
            this.list_image = list_image;
        }

        public int getVrt_begin_time() {
            return vrt_begin_time;
        }

        public void setVrt_begin_time(int vrt_begin_time) {
            this.vrt_begin_time = vrt_begin_time;
        }

        public int getVrt_end_time() {
            return vrt_end_time;
        }

        public void setVrt_end_time(int vrt_end_time) {
            this.vrt_end_time = vrt_end_time;
        }

        public int getMeal_type() {
            return meal_type;
        }

        public void setMeal_type(int meal_type) {
            this.meal_type = meal_type;
        }

        public Object getProps_name() {
            return props_name;
        }

        public void setProps_name(Object props_name) {
            this.props_name = props_name;
        }

        public int getIs_virtual() {
            return is_virtual;
        }

        public void setIs_virtual(int is_virtual) {
            this.is_virtual = is_virtual;
        }

        public String getApprove_status() {
            return approve_status;
        }

        public void setApprove_status(String approve_status) {
            this.approve_status = approve_status;
        }

        public String getSold_quantity() {
            return sold_quantity;
        }

        public void setSold_quantity(String sold_quantity) {
            this.sold_quantity = sold_quantity;
        }
    }
}
