package com.yijiago.ecstore.o2ohome.goods.bean;


import android.text.TextUtils;

import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.yijiago.ecstore.platform.home.bean.ActivityVO;
import com.yijiago.ecstore.platform.home.bean.BatchpriceVO;
import com.yijiago.ecstore.platform.home.bean.PreSaleVO;

import java.util.List;

/**
 * @program: yijiagou
 * @description: 服务类店铺 vo
 * @author: hp
 * @create: 2020-04-17 21:52
 **/
public class StoreShopVO implements MultiItemEntity {


    /**
     * shopdata : {"shop_id":540,"shop_name":"快乐城特惠专区","shop_descript":"商业管理","shop_type":"ser","status":"active","open_time":1509181030,"shop_logo":"https://image.yijiago.com/02/33/d8/750492afb0edd49f6dea7639ee2541dc2ac079c9.jpg","shop_area":"九江市","shop_addr":"江西省九江市浔阳区京九路9号联盛快乐城","shop_longitude":"115.9709800000","shop_latitude":"29.7018600000","shop_bmobile":"18365443938","operate_start_time":"10:00","operate_end_time":"22:00","shop_avg_price":"0.000","sellerid":"yi_8","settingid":"yi_8_9999","checkbill_status":"0","mobile":"18365443938","checkbill_tag":"","national_ornot":"0","shopname":"快乐城特惠专区","shoptype":"服务类店铺","detail_logo":"https://image.yijiago.com/26/95/b7/ca7521d16d3352a6feff29f62ba90c75703d0017.jpg","distance":546.08,"is_locate":1}
     * logo_image : {"show_shop_logo":"on","shop_logo":"https://image.yijiago.com/02/33/d8/750492afb0edd49f6dea7639ee2541dc2ac079c9.jpg","shop_back":"https://image.yijiago.com/26/95/b7/ca7521d16d3352a6feff29f62ba90c75703d0017.jpg","shop_qrcode":""}
     * slider : null
     * imageSlider : null
     * custom : null
     * navdata : null
     * itemInfo : []
     * defaultImageId : {"L":{"width":"750","height":"750","title":"大图","sysitem":"http://192.168.53.21/images/36/1c/b9/71abaaf477a8a86e58f968c9c7d330d64b172872.gif"},"M":{"width":"640","height":"640","title":"中图","sysitem":"http://192.168.53.21/images/36/1c/b9/71abaaf477a8a86e58f968c9c7d330d64b172872.gif"},"S":{"width":"440","height":"440","title":"小图","sysitem":"http://192.168.53.21/images/36/1c/b9/71abaaf477a8a86e58f968c9c7d330d64b172872.gif"},"T":{"width":"220","height":"220","title":"微图","sysitem":"http://192.168.53.21/images/36/1c/b9/71abaaf477a8a86e58f968c9c7d330d64b172872.gif"}}
     * shopDsrData : {"countDsr":{"tally_dsr":"3.5","attitude_dsr":"3.5","delivery_speed_dsr":"3.5","store_dsr":"5.0","total_dsr":3.5,"total_int":4},"countCom":{"tally_score_com":"down","attitude_score_com":"down","delivery_speed_score_com":"down","store_score_com":"down"},"countAll":{"tally_score_all":"4.9","attitude_score_all":"4.9","delivery_speed_score_all":"4.9","store_score_all":"0.5"}}
     * score : 3.5
     * homeCouponList : []
     * now : 1587825233
     * title : 快乐城特惠专区
     * recommends : null
     * shop_fav : 2
     * shop_count : 3
     * new_count : 0
     * promotion_count : 0
     * settingid : yi_1000_9999
     * userInfo : {"userId":"","mobile":"","grade_name":0,"grade_id":0}
     * show_all : [{"point_rate":0,"is_freeshipment":0,"shop_cat_id":"3191","item_id":50404,"shop_id":540,"sell_area":"","title":"爱满多代金券100","sub_title":"双11劲爆秒杀","price":"9.990","mkt_price":"100.000","image_default_id":"https://image.yijiago.com/6f/42/24/7c28900adce8806edf5ed68e53c61ad4dad5c4a7.jpg","is_selfshop":0,"is_oversea":0,"sold_quantity":0,"store":83,"freez":0,"recommend_status":"notrec","publish_status":"no","meal_type":1,"country_id":null,"country_image":null,"sku":[{"item_id":50404,"sku_id":69703,"title":"爱满多代金券100","price":"9.990","mkt_price":"100.000","weight":"0.000","properties":null,"spec_info":null,"spec_desc":null}]},{"point_rate":0,"is_freeshipment":0,"shop_cat_id":null,"item_id":50489,"shop_id":540,"sell_area":"","title":"吉姆考拉水上乐园体验券","sub_title":"双11劲爆秒杀","price":"29.990","mkt_price":"1000.000","image_default_id":"https://image.yijiago.com/b1/5d/04/17d40f03be8fda33a1c97ac2e37fb70bcee6eb2b.jpg","is_selfshop":0,"is_oversea":0,"sold_quantity":0,"store":85,"freez":1,"recommend_status":"notrec","publish_status":"no","meal_type":1,"country_id":null,"country_image":null,"sku":[{"item_id":50489,"sku_id":69832,"title":"吉姆考拉水上乐园体验券","price":"29.990","mkt_price":"1000.000","weight":"0.000","properties":null,"spec_info":null,"spec_desc":null}]},{"point_rate":0,"is_freeshipment":0,"shop_cat_id":"7669","item_id":6283265,"shop_id":540,"sell_area":"","title":"美特斯邦威优惠券","sub_title":"正价货品第二件1折（部分指定款式不参加）","price":"0.010","mkt_price":"0.010","image_default_id":"https://pre.yijiago.com/images/da/90/40/97869ca206dd9764d62a66f31eefb9aeb36af9b1.jpg","is_selfshop":0,"is_oversea":0,"sold_quantity":0,"store":1000,"freez":0,"recommend_status":"notrec","publish_status":"no","meal_type":1,"country_id":null,"country_image":null,"sku":[{"item_id":6283265,"sku_id":1446879,"title":"美特斯邦威优惠券","price":"0.010","mkt_price":"0.010","weight":"0.000","properties":null,"spec_info":null,"spec_desc":null}]}]
     * rateList : {"rateData":{"result":"all","rate":[{"rate_id":3562,"tid":"1711100809085444","oid":"1711100809095444","user_id":5444,"shop_id":540,"item_id":50109,"item_title":"芒果很黄（很黄很暴力）","item_price":"11.000","item_pic":"https://image.yijiago.com/6d/3e/28/2666cfa52d25ce5178e452afa9e2cce3d4824522.jpg","spec_nature_info":"","result":"bad","score":2,"thump_up":0,"content":"态度生硬。全身冰，刨冰那种，天气冷不适合孩子吃，开始不知道是冰的","rate_pic":"","is_reply":0,"reply_content":null,"reply_time":null,"anony":1,"role":"buyer","is_lock":1,"is_appeal":1,"appeal_status":"NO_APPEAL","appeal_again":0,"appeal_time":null,"created_time":1510598534,"modified_time":1510598534,"disabled":0,"has_pic":0,"thump_nums":0},{"rate_id":3559,"tid":"1711121338163856","oid":"1711121338173856","user_id":83856,"shop_id":540,"item_id":50130,"item_title":"西江月（稻香猪手）","item_price":"11.000","item_pic":"https://image.yijiago.com/84/07/c1/e7fedf7644b69b4b153e280f948120728ce403d6.jpg","spec_nature_info":"","result":"good","score":5,"thump_up":0,"content":"","rate_pic":"","is_reply":0,"reply_content":null,"reply_time":null,"anony":0,"role":"buyer","is_lock":1,"is_appeal":0,"appeal_status":"NO_APPEAL","appeal_again":0,"appeal_time":null,"created_time":1510585037,"modified_time":1510585037,"disabled":0,"has_pic":0,"thump_nums":0}],"userName":{"5444":"15870833414","83856":"15879282023"},"pagers":{"link":"https://dev.yijiago.com/index.php/app/item-rate-list.html?latitude=31.171646&v=v3&shop_id=540&method=shop.index&longitude=121.410454&format=json&_rand=0.7258878192280285&pages=1587825233","current":1,"total":1,"token":1587825233},"total_results":2},"rateGood":{"result":"good","rate":[{"rate_id":3559,"tid":"1711121338163856","oid":"1711121338173856","user_id":83856,"shop_id":540,"item_id":50130,"item_title":"西江月（稻香猪手）","item_price":"11.000","item_pic":"https://image.yijiago.com/84/07/c1/e7fedf7644b69b4b153e280f948120728ce403d6.jpg","spec_nature_info":"","result":"good","score":5,"thump_up":0,"content":"","rate_pic":"","is_reply":0,"reply_content":null,"reply_time":null,"anony":0,"role":"buyer","is_lock":1,"is_appeal":0,"appeal_status":"NO_APPEAL","appeal_again":0,"appeal_time":null,"created_time":1510585037,"modified_time":1510585037,"disabled":0,"has_pic":0,"thump_nums":0}],"userName":{"83856":"15879282023"},"pagers":{"link":"https://dev.yijiago.com/index.php/app/item-rate-list.html?latitude=31.171646&v=v3&shop_id=540&method=shop.index&longitude=121.410454&format=json&_rand=0.7258878192280285&pages=1587825233","current":1,"total":1,"token":1587825233},"total_results":1},"rateNeutral":[],"rateBad":{"result":"bad","rate":[{"rate_id":3562,"tid":"1711100809085444","oid":"1711100809095444","user_id":5444,"shop_id":540,"item_id":50109,"item_title":"芒果很黄（很黄很暴力）","item_price":"11.000","item_pic":"https://image.yijiago.com/6d/3e/28/2666cfa52d25ce5178e452afa9e2cce3d4824522.jpg","spec_nature_info":"","result":"bad","score":2,"thump_up":0,"content":"态度生硬。全身冰，刨冰那种，天气冷不适合孩子吃，开始不知道是冰的","rate_pic":"","is_reply":0,"reply_content":null,"reply_time":null,"anony":1,"role":"buyer","is_lock":1,"is_appeal":1,"appeal_status":"NO_APPEAL","appeal_again":0,"appeal_time":null,"created_time":1510598534,"modified_time":1510598534,"disabled":0,"has_pic":0,"thump_nums":0}],"userName":{"5444":"15870833414"},"pagers":{"link":"https://dev.yijiago.com/index.php/app/item-rate-list.html?latitude=31.171646&v=v3&shop_id=540&method=shop.index&longitude=121.410454&format=json&_rand=0.7258878192280285&pages=1587825233","current":1,"total":1,"token":1587825233},"total_results":1},"ratePic":{"result":"all","rate":[],"pagers":{"link":"https://dev.yijiago.com/index.php/app/item-rate-list.html?latitude=31.171646&v=v3&shop_id=540&method=shop.index&longitude=121.410454&format=json&_rand=0.7258878192280285&pages=1587825233","current":null,"total":null,"token":1587825233},"total_results":0},"item_id":"540","countRateData":2,"countRateGood":1,"countRateNeutral":null,"countRateBad":1,"countRatePic":0,"arr":[1,2,3,4,5],"title":"产品评价"}
     */

    private ShopVO shopdata;
    private LogoImageBean logo_image;
    private DefaultImageIdBean defaultImageId;
    private ShopDsrDataBean shopDsrData;
    private float score;
    private int now;
    private String title;
    private Object recommends;
    private int shop_fav;
    private int shop_count;
    private int new_count;
    private int promotion_count;
    private String settingid;
    private Rate rateList;
    private List<ShowAllBean> show_all;
    private OfflineDiscountInfo offlinepaybill_info;

    @Override
    public int getItemType() {
        return 0;
    }

    public ShopVO getShopdata() {
        return shopdata;
    }

    public void setShopdata(ShopVO shopdata) {
        this.shopdata = shopdata;
    }

    public LogoImageBean getLogo_image() {
        return logo_image;
    }

    public void setLogo_image(LogoImageBean logo_image) {
        this.logo_image = logo_image;
    }

    public DefaultImageIdBean getDefaultImageId() {
        return defaultImageId;
    }

    public void setDefaultImageId(DefaultImageIdBean defaultImageId) {
        this.defaultImageId = defaultImageId;
    }

    public void setOfflinepaybill_info(OfflineDiscountInfo offlinepaybill_info) {
        if (offlinepaybill_info == null) {

            OfflineDiscountInfo info = new OfflineDiscountInfo();

            info.prom_type = "";

            info.offlinepaybill_desc = "";

            this.offlinepaybill_info = info;

            return;
        }
        this.offlinepaybill_info = offlinepaybill_info;
    }

    public OfflineDiscountInfo getOfflinepaybill_info() {
        return offlinepaybill_info;
    }

    public ShopDsrDataBean getShopDsrData() {
        return shopDsrData;
    }

    public void setShopDsrData(ShopDsrDataBean shopDsrData) {
        this.shopDsrData = shopDsrData;
    }

    public float getScore() {
        return score;
    }

    public void setScore(float score) {
        this.score = score;
    }

    public int getNow() {
        return now;
    }

    public void setNow(int now) {
        this.now = now;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Object getRecommends() {
        return recommends;
    }

    public void setRecommends(Object recommends) {
        this.recommends = recommends;
    }

    public int getShop_fav() {
        return shop_fav;
    }

    public void setShop_fav(int shop_fav) {
        this.shop_fav = shop_fav;
    }

    public int getShop_count() {
        return shop_count;
    }

    public void setShop_count(int shop_count) {
        this.shop_count = shop_count;
    }

    public int getNew_count() {
        return new_count;
    }

    public void setNew_count(int new_count) {
        this.new_count = new_count;
    }

    public int getPromotion_count() {
        return promotion_count;
    }

    public void setPromotion_count(int promotion_count) {
        this.promotion_count = promotion_count;
    }

    public String getSettingid() {
        return settingid;
    }

    public void setSettingid(String settingid) {
        this.settingid = settingid;
    }

    public Rate getRateList() {
        return rateList;
    }

    public void setRateList(Rate rateList) {
        this.rateList = rateList;
    }

    public List<ShowAllBean> getShow_all() {
        return show_all;
    }

    public void setShow_all(List<ShowAllBean> show_all) {
        this.show_all = show_all;
    }


    public static class ShopdataBean {
        /**
         * shop_id : 540
         * shop_name : 快乐城特惠专区
         * shop_descript : 商业管理
         * shop_type : ser
         * status : active
         * open_time : 1509181030
         * shop_logo : https://image.yijiago.com/02/33/d8/750492afb0edd49f6dea7639ee2541dc2ac079c9.jpg
         * shop_area : 九江市
         * shop_addr : 江西省九江市浔阳区京九路9号联盛快乐城
         * shop_longitude : 115.9709800000
         * shop_latitude : 29.7018600000
         * shop_bmobile : 18365443938
         * operate_start_time : 10:00
         * operate_end_time : 22:00
         * shop_avg_price : 0.000
         * sellerid : yi_8
         * settingid : yi_8_9999
         * checkbill_status : 0
         * mobile : 18365443938
         * checkbill_tag :
         * national_ornot : 0
         * shopname : 快乐城特惠专区
         * shoptype : 服务类店铺
         * detail_logo : https://image.yijiago.com/26/95/b7/ca7521d16d3352a6feff29f62ba90c75703d0017.jpg
         * distance : 546.08
         * is_locate : 1
         */

        private int shop_id;
        private String shop_name;
        private String shop_descript;
        private String shop_type;
        private String status;
        private int open_time;
        private String shop_logo;
        private String shop_area;
        private String shop_addr;
        private String shop_longitude;
        private String shop_latitude;
        private String shop_bmobile;
        private String operate_start_time;
        private String operate_end_time;
        private String shop_avg_price;
        private String sellerid;
        private String settingid;
        private String checkbill_status;
        private String mobile;
        private String checkbill_tag;
        private String national_ornot;
        private String shopname;
        private String shoptype;
        private String detail_logo;
        private double distance;
        private int is_locate;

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

        public String getShop_logo() {
            return shop_logo;
        }

        public void setShop_logo(String shop_logo) {
            this.shop_logo = shop_logo;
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

        public String getShop_longitude() {
            return shop_longitude;
        }

        public void setShop_longitude(String shop_longitude) {
            this.shop_longitude = shop_longitude;
        }

        public String getShop_latitude() {
            return shop_latitude;
        }

        public void setShop_latitude(String shop_latitude) {
            this.shop_latitude = shop_latitude;
        }

        public String getShop_bmobile() {
            return shop_bmobile;
        }

        public void setShop_bmobile(String shop_bmobile) {
            this.shop_bmobile = shop_bmobile;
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

        public String getShop_avg_price() {
            return shop_avg_price;
        }

        public void setShop_avg_price(String shop_avg_price) {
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

        public String getCheckbill_status() {
            return checkbill_status;
        }

        public void setCheckbill_status(String checkbill_status) {
            this.checkbill_status = checkbill_status;
        }

        public String getMobile() {
            return mobile;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }

        public String getCheckbill_tag() {
            return checkbill_tag;
        }

        public void setCheckbill_tag(String checkbill_tag) {
            this.checkbill_tag = checkbill_tag;
        }

        public String getNational_ornot() {
            return national_ornot;
        }

        public void setNational_ornot(String national_ornot) {
            this.national_ornot = national_ornot;
        }

        public String getShopname() {
            return shopname;
        }

        public void setShopname(String shopname) {
            this.shopname = shopname;
        }

        public String getShoptype() {
            return shoptype;
        }

        public void setShoptype(String shoptype) {
            this.shoptype = shoptype;
        }

        public String getDetail_logo() {
            return detail_logo;
        }

        public void setDetail_logo(String detail_logo) {
            this.detail_logo = detail_logo;
        }

        public double getDistance() {
            return distance;
        }

        public void setDistance(double distance) {
            this.distance = distance;
        }

        public int getIs_locate() {
            return is_locate;
        }

        public void setIs_locate(int is_locate) {
            this.is_locate = is_locate;
        }
    }

    public static class LogoImageBean {
        /**
         * show_shop_logo : on
         * shop_logo : https://image.yijiago.com/02/33/d8/750492afb0edd49f6dea7639ee2541dc2ac079c9.jpg
         * shop_back : https://image.yijiago.com/26/95/b7/ca7521d16d3352a6feff29f62ba90c75703d0017.jpg
         * shop_qrcode :
         */

        private String show_shop_logo;
        private String shop_logo;
        private String shop_back;
        private String shop_qrcode;

        public String getShow_shop_logo() {
            return show_shop_logo;
        }

        public void setShow_shop_logo(String show_shop_logo) {
            this.show_shop_logo = show_shop_logo;
        }

        public String getShop_logo() {
            return shop_logo;
        }

        public void setShop_logo(String shop_logo) {
            this.shop_logo = shop_logo;
        }

        public String getShop_back() {
            return shop_back;
        }

        public void setShop_back(String shop_back) {
            this.shop_back = shop_back;
        }

        public String getShop_qrcode() {
            return shop_qrcode;
        }

        public void setShop_qrcode(String shop_qrcode) {
            this.shop_qrcode = shop_qrcode;
        }
    }

    public static class DefaultImageIdBean {
        /**
         * L : {"width":"750","height":"750","title":"大图","sysitem":"http://192.168.53.21/images/36/1c/b9/71abaaf477a8a86e58f968c9c7d330d64b172872.gif"}
         * M : {"width":"640","height":"640","title":"中图","sysitem":"http://192.168.53.21/images/36/1c/b9/71abaaf477a8a86e58f968c9c7d330d64b172872.gif"}
         * S : {"width":"440","height":"440","title":"小图","sysitem":"http://192.168.53.21/images/36/1c/b9/71abaaf477a8a86e58f968c9c7d330d64b172872.gif"}
         * T : {"width":"220","height":"220","title":"微图","sysitem":"http://192.168.53.21/images/36/1c/b9/71abaaf477a8a86e58f968c9c7d330d64b172872.gif"}
         */

        private LBean L;
        private MBean M;
        private SBean S;
        private TBean T;

        public LBean getL() {
            return L;
        }

        public void setL(LBean L) {
            this.L = L;
        }

        public MBean getM() {
            return M;
        }

        public void setM(MBean M) {
            this.M = M;
        }

        public SBean getS() {
            return S;
        }

        public void setS(SBean S) {
            this.S = S;
        }

        public TBean getT() {
            return T;
        }

        public void setT(TBean T) {
            this.T = T;
        }

        public static class LBean {
            /**
             * width : 750
             * height : 750
             * title : 大图
             * sysitem : http://192.168.53.21/images/36/1c/b9/71abaaf477a8a86e58f968c9c7d330d64b172872.gif
             */

            private String width;
            private String height;
            private String title;
            private String sysitem;

            public String getWidth() {
                return width;
            }

            public void setWidth(String width) {
                this.width = width;
            }

            public String getHeight() {
                return height;
            }

            public void setHeight(String height) {
                this.height = height;
            }

            public String getTitle() {
                return title;
            }

            public void setTitle(String title) {
                this.title = title;
            }

            public String getSysitem() {
                return sysitem;
            }

            public void setSysitem(String sysitem) {
                this.sysitem = sysitem;
            }
        }

        public static class MBean {
            /**
             * width : 640
             * height : 640
             * title : 中图
             * sysitem : http://192.168.53.21/images/36/1c/b9/71abaaf477a8a86e58f968c9c7d330d64b172872.gif
             */

            private String width;
            private String height;
            private String title;
            private String sysitem;

            public String getWidth() {
                return width;
            }

            public void setWidth(String width) {
                this.width = width;
            }

            public String getHeight() {
                return height;
            }

            public void setHeight(String height) {
                this.height = height;
            }

            public String getTitle() {
                return title;
            }

            public void setTitle(String title) {
                this.title = title;
            }

            public String getSysitem() {
                return sysitem;
            }

            public void setSysitem(String sysitem) {
                this.sysitem = sysitem;
            }
        }

        public static class SBean {
            /**
             * width : 440
             * height : 440
             * title : 小图
             * sysitem : http://192.168.53.21/images/36/1c/b9/71abaaf477a8a86e58f968c9c7d330d64b172872.gif
             */

            private String width;
            private String height;
            private String title;
            private String sysitem;

            public String getWidth() {
                return width;
            }

            public void setWidth(String width) {
                this.width = width;
            }

            public String getHeight() {
                return height;
            }

            public void setHeight(String height) {
                this.height = height;
            }

            public String getTitle() {
                return title;
            }

            public void setTitle(String title) {
                this.title = title;
            }

            public String getSysitem() {
                return sysitem;
            }

            public void setSysitem(String sysitem) {
                this.sysitem = sysitem;
            }
        }

        public static class TBean {
            /**
             * width : 220
             * height : 220
             * title : 微图
             * sysitem : http://192.168.53.21/images/36/1c/b9/71abaaf477a8a86e58f968c9c7d330d64b172872.gif
             */

            private String width;
            private String height;
            private String title;
            private String sysitem;

            public String getWidth() {
                return width;
            }

            public void setWidth(String width) {
                this.width = width;
            }

            public String getHeight() {
                return height;
            }

            public void setHeight(String height) {
                this.height = height;
            }

            public String getTitle() {
                return title;
            }

            public void setTitle(String title) {
                this.title = title;
            }

            public String getSysitem() {
                return sysitem;
            }

            public void setSysitem(String sysitem) {
                this.sysitem = sysitem;
            }
        }
    }

    public static class ShopDsrDataBean {
        /**
         * countDsr : {"tally_dsr":"3.5","attitude_dsr":"3.5","delivery_speed_dsr":"3.5","store_dsr":"5.0","total_dsr":3.5,"total_int":4}
         * countCom : {"tally_score_com":"down","attitude_score_com":"down","delivery_speed_score_com":"down","store_score_com":"down"}
         * countAll : {"tally_score_all":"4.9","attitude_score_all":"4.9","delivery_speed_score_all":"4.9","store_score_all":"0.5"}
         */

        private CountDsrBean countDsr;
        private CountComBean countCom;
        private CountAllBean countAll;

        public CountDsrBean getCountDsr() {
            return countDsr;
        }

        public void setCountDsr(CountDsrBean countDsr) {
            this.countDsr = countDsr;
        }

        public CountComBean getCountCom() {
            return countCom;
        }

        public void setCountCom(CountComBean countCom) {
            this.countCom = countCom;
        }

        public CountAllBean getCountAll() {
            return countAll;
        }

        public void setCountAll(CountAllBean countAll) {
            this.countAll = countAll;
        }

        public static class CountDsrBean {
            /**
             * tally_dsr : 3.5
             * attitude_dsr : 3.5
             * delivery_speed_dsr : 3.5
             * store_dsr : 5.0
             * total_dsr : 3.5
             * total_int : 4
             */

            private String tally_dsr;
            private String attitude_dsr;
            private String delivery_speed_dsr;
            private String store_dsr;
            private double total_dsr;
            private int total_int;

            public String getTally_dsr() {
                return tally_dsr;
            }

            public void setTally_dsr(String tally_dsr) {
                this.tally_dsr = tally_dsr;
            }

            public String getAttitude_dsr() {
                return attitude_dsr;
            }

            public void setAttitude_dsr(String attitude_dsr) {
                this.attitude_dsr = attitude_dsr;
            }

            public String getDelivery_speed_dsr() {
                return delivery_speed_dsr;
            }

            public void setDelivery_speed_dsr(String delivery_speed_dsr) {
                this.delivery_speed_dsr = delivery_speed_dsr;
            }

            public String getStore_dsr() {
                return store_dsr;
            }

            public void setStore_dsr(String store_dsr) {
                this.store_dsr = store_dsr;
            }

            public double getTotal_dsr() {
                return total_dsr;
            }

            public void setTotal_dsr(double total_dsr) {
                this.total_dsr = total_dsr;
            }

            public int getTotal_int() {
                return total_int;
            }

            public void setTotal_int(int total_int) {
                this.total_int = total_int;
            }
        }

        public static class CountComBean {
            /**
             * tally_score_com : down
             * attitude_score_com : down
             * delivery_speed_score_com : down
             * store_score_com : down
             */

            private String tally_score_com;
            private String attitude_score_com;
            private String delivery_speed_score_com;
            private String store_score_com;

            public String getTally_score_com() {
                return tally_score_com;
            }

            public void setTally_score_com(String tally_score_com) {
                this.tally_score_com = tally_score_com;
            }

            public String getAttitude_score_com() {
                return attitude_score_com;
            }

            public void setAttitude_score_com(String attitude_score_com) {
                this.attitude_score_com = attitude_score_com;
            }

            public String getDelivery_speed_score_com() {
                return delivery_speed_score_com;
            }

            public void setDelivery_speed_score_com(String delivery_speed_score_com) {
                this.delivery_speed_score_com = delivery_speed_score_com;
            }

            public String getStore_score_com() {
                return store_score_com;
            }

            public void setStore_score_com(String store_score_com) {
                this.store_score_com = store_score_com;
            }
        }

        public static class CountAllBean {
            /**
             * tally_score_all : 4.9
             * attitude_score_all : 4.9
             * delivery_speed_score_all : 4.9
             * store_score_all : 0.5
             */

            private String tally_score_all;
            private String attitude_score_all;
            private String delivery_speed_score_all;
            private String store_score_all;

            public String getTally_score_all() {
                return tally_score_all;
            }

            public void setTally_score_all(String tally_score_all) {
                this.tally_score_all = tally_score_all;
            }

            public String getAttitude_score_all() {
                return attitude_score_all;
            }

            public void setAttitude_score_all(String attitude_score_all) {
                this.attitude_score_all = attitude_score_all;
            }

            public String getDelivery_speed_score_all() {
                return delivery_speed_score_all;
            }

            public void setDelivery_speed_score_all(String delivery_speed_score_all) {
                this.delivery_speed_score_all = delivery_speed_score_all;
            }

            public String getStore_score_all() {
                return store_score_all;
            }

            public void setStore_score_all(String store_score_all) {
                this.store_score_all = store_score_all;
            }
        }
    }

    public static class UserInfoBean {
        /**
         * userId :
         * mobile :
         * grade_name : 0
         * grade_id : 0
         */

        private String userId;
        private String mobile;
        private int grade_name;
        private int grade_id;

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getMobile() {
            return mobile;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }

        public int getGrade_name() {
            return grade_name;
        }

        public void setGrade_name(int grade_name) {
            this.grade_name = grade_name;
        }

        public int getGrade_id() {
            return grade_id;
        }

        public void setGrade_id(int grade_id) {
            this.grade_id = grade_id;
        }
    }

    public static class ShowAllBean {
        /**
         * point_rate : 0
         * is_freeshipment : 0
         * shop_cat_id : 3191
         * item_id : 50404
         * shop_id : 540
         * sell_area :
         * title : 爱满多代金券100
         * sub_title : 双11劲爆秒杀
         * price : 9.990
         * mkt_price : 100.000
         * image_default_id : https://image.yijiago.com/6f/42/24/7c28900adce8806edf5ed68e53c61ad4dad5c4a7.jpg
         * is_selfshop : 0
         * is_oversea : 0
         * sold_quantity : 0
         * store : 83
         * freez : 0
         * recommend_status : notrec
         * publish_status : no
         * meal_type : 1
         * country_id : null
         * country_image : null
         * sku : [{"item_id":50404,"sku_id":69703,"title":"爱满多代金券100","price":"9.990","mkt_price":"100.000","weight":"0.000","properties":null,"spec_info":null,"spec_desc":null}]
         */
        /**
         * @return 首页活动商品才显示原价
         */
        public boolean isActiveGoods() {
            if (!TextUtils.isEmpty(basePrice)) {
                return true;
            }
            return false;
        }

        private ActivityVO activityDetail;
        private PreSaleVO preshellDetail;
        private BatchpriceVO batchpriceDetail;


        private int point_rate;
        private int is_freeshipment;
        private String shop_cat_id;
        private String item_id;
        private String shop_id;
        private String sell_area;
        private String title;
        private String sub_title;
        private double price;
        private double mkt_price;
        private String basePrice;
        private String image_default_id;
        private int is_selfshop;
        private int is_oversea;
        private int sold_quantity;
        private int store;
        private int freez;
        private String recommend_status;
        private String publish_status;
        private int meal_type;
        private Object country_id;
        private Object country_image;
        private List<SkuBean> sku;

        public String getBasePrice() {
            return basePrice;
        }

        public void setBasePrice(String basePrice) {
            this.basePrice = basePrice;
        }

        public ActivityVO getActivityDetail() {
            return activityDetail;
        }

        public void setActivityDetail(ActivityVO activityDetail) {
            this.activityDetail = activityDetail;
        }

        public PreSaleVO getPreshellDetail() {
            return preshellDetail;
        }

        public void setPreshellDetail(PreSaleVO preshellDetail) {
            this.preshellDetail = preshellDetail;
        }

        public BatchpriceVO getBatchpriceDetail() {
            return batchpriceDetail;
        }

        public void setBatchpriceDetail(BatchpriceVO batchpriceDetail) {
            this.batchpriceDetail = batchpriceDetail;
        }

        public int getPoint_rate() {
            return point_rate;
        }

        public void setPoint_rate(int point_rate) {
            this.point_rate = point_rate;
        }

        public int getIs_freeshipment() {
            return is_freeshipment;
        }

        public void setIs_freeshipment(int is_freeshipment) {
            this.is_freeshipment = is_freeshipment;
        }

        public String getShop_cat_id() {
            return shop_cat_id;
        }

        public void setShop_cat_id(String shop_cat_id) {
            this.shop_cat_id = shop_cat_id;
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

        public String getSell_area() {
            return sell_area;
        }

        public void setSell_area(String sell_area) {
            this.sell_area = sell_area;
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

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public double getMkt_price() {
            return mkt_price;
        }

        public void setMkt_price(double mkt_price) {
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

        public int getIs_oversea() {
            return is_oversea;
        }

        public void setIs_oversea(int is_oversea) {
            this.is_oversea = is_oversea;
        }

        public int getSold_quantity() {
            return sold_quantity;
        }

        public void setSold_quantity(int sold_quantity) {
            this.sold_quantity = sold_quantity;
        }

        public int getStore() {
            return store;
        }

        public void setStore(int store) {
            this.store = store;
        }

        public int getFreez() {
            return freez;
        }

        public void setFreez(int freez) {
            this.freez = freez;
        }

        public String getRecommend_status() {
            return recommend_status;
        }

        public void setRecommend_status(String recommend_status) {
            this.recommend_status = recommend_status;
        }

        public String getPublish_status() {
            return publish_status;
        }

        public void setPublish_status(String publish_status) {
            this.publish_status = publish_status;
        }

        public int getMeal_type() {
            return meal_type;
        }

        public void setMeal_type(int meal_type) {
            this.meal_type = meal_type;
        }

        public Object getCountry_id() {
            return country_id;
        }

        public void setCountry_id(Object country_id) {
            this.country_id = country_id;
        }

        public Object getCountry_image() {
            return country_image;
        }

        public void setCountry_image(Object country_image) {
            this.country_image = country_image;
        }

        public List<SkuBean> getSku() {
            return sku;
        }

        public void setSku(List<SkuBean> sku) {
            this.sku = sku;
        }

        public double getDiscount() {
            if (isActiveGoods()) {
                return price / Double.parseDouble(basePrice) * 10;
            } else {
                return price / mkt_price * 10;
            }
        }

        public static class SkuBean {
            /**
             * item_id : 50404
             * sku_id : 69703
             * title : 爱满多代金券100
             * price : 9.990
             * mkt_price : 100.000
             * weight : 0.000
             * properties : null
             * spec_info : null
             * spec_desc : null
             */

            private int item_id;
            private int sku_id;
            private String title;
            private String price;
            private String mkt_price;
            private String weight;
            private Object properties;
            private Object spec_info;
            private Object spec_desc;

            public int getItem_id() {
                return item_id;
            }

            public void setItem_id(int item_id) {
                this.item_id = item_id;
            }

            public int getSku_id() {
                return sku_id;
            }

            public void setSku_id(int sku_id) {
                this.sku_id = sku_id;
            }

            public String getTitle() {
                return title;
            }

            public void setTitle(String title) {
                this.title = title;
            }

            public String getPrice() {
                return price;
            }

            public void setPrice(String price) {
                this.price = price;
            }

            public String getMkt_price() {
                return mkt_price;
            }

            public void setMkt_price(String mkt_price) {
                this.mkt_price = mkt_price;
            }

            public String getWeight() {
                return weight;
            }

            public void setWeight(String weight) {
                this.weight = weight;
            }

            public Object getProperties() {
                return properties;
            }

            public void setProperties(Object properties) {
                this.properties = properties;
            }

            public Object getSpec_info() {
                return spec_info;
            }

            public void setSpec_info(Object spec_info) {
                this.spec_info = spec_info;
            }

            public Object getSpec_desc() {
                return spec_desc;
            }

            public void setSpec_desc(Object spec_desc) {
                this.spec_desc = spec_desc;
            }
        }
    }
}
