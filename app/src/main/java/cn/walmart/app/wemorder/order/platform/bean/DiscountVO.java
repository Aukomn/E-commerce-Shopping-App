package cn.walmart.app.wemorder.order.platform.bean;

public class DiscountVO implements ICoupon {

    private boolean isChoice;

    public boolean isChoice() {
        return isChoice;
    }

    public void setChoice(boolean choice) {
        isChoice = choice;
    }

    /**
     * coupon_code : BDJX3292D600002
     * user_id : 395
     * shop_id : 1
     * coupon_id : 5159
     * obtain_desc : 免费领取
     * value_money : 20
     * obtain_time : 1590536590
     * tid : null
     * is_valid : 1
     * use_money : 16
     * canuse_start_time : 2020/05/27
     * canuse_end_time : 2020/06/06
     * limit_money : 5
     * deduct_money : 1
     * coupon_name : 测试优惠券名称0527
     * coupon_desc : 测试优惠券描述0527
     * shop_name : 联盛网上超市
     * promotion_tag : 优惠券
     * lineType : 0
     * all_cat_id :
     * use_bound : 0
     * isfree : 0
     * coupon_key : TozMzp7czo
     * cat_id :
     * cat_id_spc :
     * shop_ids :
     * use_day :
     * use_style : 0
     * shop_type : self
     * national_ornot : 0
     */

    private String coupon_code;
    private String user_id;
    private String shop_id;
    private String coupon_id;
    private String obtain_desc;
    private double value_money;
    private long obtain_time;
    private Object tid;
    private String is_valid;
    private String use_money;
    private long canuse_start_time;
    private long canuse_end_time;
    private int limit_money;
    private int deduct_money;
    private String coupon_name;
    private String coupon_desc;
    private String shop_name;
    private String promotion_tag;
    private String lineType;
    private String all_cat_id;
    private String use_bound;
    private String isfree;
    private String coupon_key;
    private String coupon_type;
    private String cat_id;
    private String cat_id_spc;
    private String shop_ids;
    private String use_day;
    private String use_style;
    private String shop_type;
    private String national_ornot;

    public String getCoupon_type() {
        return coupon_type;
    }

    public void setCoupon_type(String coupon_type) {
        this.coupon_type = coupon_type;
    }

    public String getCoupon_code() {
        return coupon_code;
    }

    public void setCoupon_code(String coupon_code) {
        this.coupon_code = coupon_code;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getShop_id() {
        return shop_id;
    }

    public void setShop_id(String shop_id) {
        this.shop_id = shop_id;
    }

    public String getCoupon_id() {
        return coupon_id;
    }

    public void setCoupon_id(String coupon_id) {
        this.coupon_id = coupon_id;
    }

    public String getObtain_desc() {
        return obtain_desc;
    }

    public void setObtain_desc(String obtain_desc) {
        this.obtain_desc = obtain_desc;
    }

    public double getValue_money() {
        return value_money;
    }

    public void setValue_money(double value_money) {
        this.value_money = value_money;
    }

    public long getObtain_time() {
        return obtain_time;
    }

    public void setObtain_time(long obtain_time) {
        this.obtain_time = obtain_time;
    }

    public Object getTid() {
        return tid;
    }

    public void setTid(Object tid) {
        this.tid = tid;
    }

    public String getIs_valid() {
        return is_valid;
    }

    public void setIs_valid(String is_valid) {
        this.is_valid = is_valid;
    }

    public String getUse_money() {
        return use_money;
    }

    public void setUse_money(String use_money) {
        this.use_money = use_money;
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

    public int getLimit_money() {
        return limit_money;
    }

    public void setLimit_money(int limit_money) {
        this.limit_money = limit_money;
    }

    public int getDeduct_money() {
        return deduct_money;
    }

    public void setDeduct_money(int deduct_money) {
        this.deduct_money = deduct_money;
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

    public String getShop_name() {
        return shop_name;
    }

    public void setShop_name(String shop_name) {
        this.shop_name = shop_name;
    }

    public String getPromotion_tag() {
        return promotion_tag;
    }

    public void setPromotion_tag(String promotion_tag) {
        this.promotion_tag = promotion_tag;
    }

    public String getLineType() {
        return lineType;
    }

    public void setLineType(String lineType) {
        this.lineType = lineType;
    }

    public String getAll_cat_id() {
        return all_cat_id;
    }

    public void setAll_cat_id(String all_cat_id) {
        this.all_cat_id = all_cat_id;
    }

    public String getUse_bound() {
        return use_bound;
    }

    public void setUse_bound(String use_bound) {
        this.use_bound = use_bound;
    }

    public String getIsfree() {
        return isfree;
    }

    public void setIsfree(String isfree) {
        this.isfree = isfree;
    }

    public String getCoupon_key() {
        return coupon_key;
    }

    public void setCoupon_key(String coupon_key) {
        this.coupon_key = coupon_key;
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

    public String getShop_ids() {
        return shop_ids;
    }

    public void setShop_ids(String shop_ids) {
        this.shop_ids = shop_ids;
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

    public String getShop_type() {
        return shop_type;
    }

    public void setShop_type(String shop_type) {
        this.shop_type = shop_type;
    }

    public String getNational_ornot() {
        return national_ornot;
    }

    public void setNational_ornot(String national_ornot) {
        this.national_ornot = national_ornot;
    }
}
