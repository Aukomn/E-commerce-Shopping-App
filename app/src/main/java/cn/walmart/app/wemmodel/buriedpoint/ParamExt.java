package cn.walmart.app.wemmodel.buriedpoint;

import java.util.List;

import cn.walmart.app.wemutil.PriceUtils;

public class ParamExt {
    private String component_id;
    private String component_name;
    private String from;
    private String upc;
    private String upc_name;
    private String upc_index;
    private String upc_biztype;
    private String spu_id;
    private String spu_name;

    private String sort_method;
    private String cat_id_1;
    private String cat_name_1;
    private String cat_id_2;
    private String cat_name_2;
    private String cat_id_3;
    private String cat_name_3;


    private String component_title;
    private String element_name;
    private String target_path;
    private String target_page_id;
    private List<ActivityInfo> activity_info;
    private List<ParamExtCoupon> coupon;


    private String tab_1;

    private RecommendService recommend_service;

    private String keyword;
    private String search_type;

    private String is_newly_open;

    private String install_type;

    private String launch_type;


    private String order_id;

    private String order_status;
    private String status;
    private String is_first_time;
    private String payment_method;
    private String error;
    private String union_id;
    private String open_id;
    private String invite_code;
    private String invite_user;

    private String type;
    private String freight_id;
    private String prize_level;


//    private Integer element_index;
//
//    private Integer component_index;
//
//    private Integer tab_1_index;
//
//    private Long stay_time;
//
//    private Double original_price;
//    private Double current_price;
//private Integer upc_type;


    private String upc_type;

    private String element_index;

    private String component_index;

    private String tab_1_index;

    private String stay_time;

    private String original_price;
    private String current_price;


    public ParamExt() {
    }

    public ParamExt(String component_id, String component_name, String from, String upc, String upc_name, String upc_index, Integer upc_type, String upc_biztype, String spu_id, String spu_name, Double original_price, Double current_price, String sort_method, RecommendService recommend_service, String cat_id_1, String cat_name_1, String cat_id_2, String cat_name_2, String cat_id_3, String cat_name_3) {
        this.component_id = component_id;
        this.component_name = component_name;
        this.from = from;
        this.upc = upc;
        this.upc_name = upc_name;
        this.upc_index = upc_index;
        this.upc_type = String.valueOf(upc_type);
        this.upc_biztype = upc_biztype;
        this.spu_id = spu_id;
        this.spu_name = spu_name;
        if (original_price != null) {
            this.original_price = PriceUtils.zHuan2String2(String.valueOf(original_price));
        }
        if (current_price != null) {
            this.current_price = PriceUtils.zHuan2String2(String.valueOf(current_price));
        }
        this.sort_method = sort_method;
        this.recommend_service = recommend_service;
        this.cat_id_1 = cat_id_1;
        this.cat_name_1 = cat_name_1;
        this.cat_id_2 = cat_id_2;
        this.cat_name_2 = cat_name_2;
        this.cat_id_3 = cat_id_3;
        this.cat_name_3 = cat_name_3;
    }

    public String getUnion_id() {
        return union_id;
    }

    public void setUnion_id(String union_id) {
        this.union_id = union_id;
    }

    public String getOpen_id() {
        return open_id;
    }

    public void setOpen_id(String open_id) {
        this.open_id = open_id;
    }


    public String getInvite_code() {
        return invite_code;
    }

    public void setInvite_code(String invite_code) {
        this.invite_code = invite_code;
    }

    public String getInvite_user() {
        return invite_user;
    }

    public void setInvite_user(String invite_user) {
        this.invite_user = invite_user;
    }

    public String getPayment_method() {
        return payment_method;
    }

    public void setPayment_method(String payment_method) {
        this.payment_method = payment_method;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getComponent_id() {
        return component_id;
    }

    public void setComponent_id(String component_id) {
        this.component_id = component_id;
    }

    public String getComponent_name() {
        return component_name;
    }

    public void setComponent_name(String component_name) {
        this.component_name = component_name;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getUpc() {
        return upc;
    }

    public void setUpc(String upc) {
        this.upc = upc;
    }

    public String getUpc_name() {
        return upc_name;
    }

    public void setUpc_name(String upc_name) {
        this.upc_name = upc_name;
    }

    public String getUpc_index() {
        return upc_index;
    }

    public void setUpc_index(String upc_index) {
        this.upc_index = upc_index;
    }

    public String getUpc_type() {
        return upc_type;
    }

    public void setUpc_type(Integer upc_type) {
        this.upc_type = String.valueOf(upc_type);
    }

    public void setUpc_type(String upc_type) {
        this.upc_type = upc_type;
    }

    public String getUpc_biztype() {
        return upc_biztype;
    }

    public void setUpc_biztype(String upc_biztype) {
        this.upc_biztype = upc_biztype;
    }

    public String getSpu_id() {
        return spu_id;
    }

    public void setSpu_id(String spu_id) {
        this.spu_id = spu_id;
    }

    public String getSpu_name() {
        return spu_name;
    }

    public void setSpu_name(String spu_name) {
        this.spu_name = spu_name;
    }

    public String getOriginal_price() {
        return original_price;
    }

    public void setOriginal_price(Double original_price) {
        if (original_price != null && original_price != 0) {
            this.original_price = PriceUtils.zHuan2String2(String.valueOf(original_price));
        }
    }

    public void setOriginal_price(String original_price) {
        this.original_price = original_price;
    }

    public String getCurrent_price() {
        return current_price;
    }

    public void setCurrent_price(Double current_price) {
        if (current_price != null && current_price != 0) {
            this.current_price = PriceUtils.zHuan2String2(String.valueOf(current_price));
        }
    }

    public void setCurrent_price(String current_price) {
        this.current_price = current_price;
    }

    public String getSort_method() {
        return sort_method;
    }

    public void setSort_method(String sort_method) {
        this.sort_method = sort_method;
    }


    public String getCat_id_1() {
        return cat_id_1;
    }

    public void setCat_id_1(String cat_id_1) {
        this.cat_id_1 = cat_id_1;
    }

    public String getCat_name_1() {
        return cat_name_1;
    }

    public void setCat_name_1(String cat_name_1) {
        this.cat_name_1 = cat_name_1;
    }

    public String getCat_id_2() {
        return cat_id_2;
    }

    public void setCat_id_2(String cat_id_2) {
        this.cat_id_2 = cat_id_2;
    }

    public String getCat_name_2() {
        return cat_name_2;
    }

    public void setCat_name_2(String cat_name_2) {
        this.cat_name_2 = cat_name_2;
    }

    public String getCat_id_3() {
        return cat_id_3;
    }

    public void setCat_id_3(String cat_id_3) {
        this.cat_id_3 = cat_id_3;
    }

    public String getCat_name_3() {
        return cat_name_3;
    }

    public void setCat_name_3(String cat_name_3) {
        this.cat_name_3 = cat_name_3;
    }

    public String getComponent_index() {
        return component_index;
    }

    public void setComponent_index(Integer component_index) {
        this.component_index = String.valueOf(component_index);
    }

    public String getComponent_title() {
        return component_title;
    }

    public void setComponent_title(String component_title) {
        this.component_title = component_title;
    }

    public String getElement_name() {
        return element_name;
    }

    public void setElement_name(String element_name) {
        this.element_name = element_name;
    }

    public String getElement_index() {
        return element_index;
    }

    public void setElement_index(Integer element_index) {
        this.element_index = String.valueOf(element_index);
    }

    public String getTarget_path() {
        return target_path;
    }

    public void setTarget_path(String target_path) {
        this.target_path = target_path;
    }

    public String getTarget_page_id() {
        return target_page_id;
    }

    public void setTarget_page_id(String target_page_id) {
        this.target_page_id = target_page_id;
    }

    public List<ActivityInfo> getActivity_info() {
        return activity_info;
    }

    public void setActivity_info(List<ActivityInfo> activity_info) {
        this.activity_info = activity_info;
    }

    public List<ParamExtCoupon> getCoupon() {
        return coupon;
    }

    public void setCoupon(List<ParamExtCoupon> coupon) {
        this.coupon = coupon;
    }

    public String getTab_1() {
        return tab_1;
    }

    public void setTab_1(String tab_1) {
        this.tab_1 = tab_1;
    }

    public String getTab_1_index() {
        return tab_1_index;
    }

    public void setTab_1_index(Integer tab_1_index) {
        this.tab_1_index = String.valueOf(tab_1_index);
    }

    public RecommendService getRecommend_service() {
        return recommend_service;
    }

    public void setRecommend_service(RecommendService recommend_service) {
        this.recommend_service = recommend_service;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getSearch_type() {
        return search_type;
    }

    public void setSearch_type(String search_type) {
        this.search_type = search_type;
    }

    public String getIs_newly_open() {
        return is_newly_open;
    }

    public void setIs_newly_open(String is_newly_open) {
        this.is_newly_open = is_newly_open;
    }

    public String getInstall_type() {
        return install_type;
    }

    public void setInstall_type(String install_type) {
        this.install_type = install_type;
    }

    public String getLaunch_type() {
        return launch_type;
    }

    public void setLaunch_type(String launch_type) {
        this.launch_type = launch_type;
    }

    public String getStay_time() {
        return stay_time;
    }


    public void setStay_time(Long stay_time) {
        this.stay_time = String.valueOf(stay_time);
    }

    public String getOrder_id() {
        return order_id;
    }

    public void setOrder_id(String order_id) {
        this.order_id = order_id;
    }

    public String getOrder_status() {
        return order_status;
    }

    public void setOrder_status(String order_status) {
        this.order_status = order_status;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public String getFreight_id() {
        return freight_id;
    }

    public void setFreight_id(String freight_id) {
        this.freight_id = freight_id;
    }

    public String getPrize_level() {
        return prize_level;
    }

    public void setPrize_level(String prize_level) {
        this.prize_level = prize_level;
    }

    public String getIs_first_time() {
        return is_first_time;
    }

    public void setIs_first_time(String is_first_time) {
        this.is_first_time = is_first_time;
    }
}
