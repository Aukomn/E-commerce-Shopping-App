package com.yijiago.ecstore.platform.cart.bean;

public class PromotionVO {

    /**
     * ----------------------------------
     * promotion_type : pointpromotion
     * promotion_name : 积分翻倍测试0324
     * promotion_tag : 多倍积分
     * -----------------------------------
     * "promotion_type": "xydiscount",
     * "promotion_name": "0324满减测试",
     * "promotion_tag": "满2件减10",
     * "promotion_id": 3976,
     * "rel_promotion_id": 1499,
     * "shop_id": 362,
     * "promotion_desc": "满2件减10描述",
     * "used_platform": "0",
     * "start_time": 1585015199,
     * "end_time": 1585238399,
     * "created_time": 1585017855,
     * "check_status": "agree",
     * "lableName": "满2件减10",
     * "valid": true,
     * "goods_point_status": "1"
     * -----------------------------------
     */

    private String promotion_id;
    private String promotion_type;
    private String promotion_name;
    private String promotion_tag;

    public String getPromotion_type() {
        return promotion_type;
    }

    public void setPromotion_type(String promotion_type) {
        this.promotion_type = promotion_type;
    }

    public String getPromotion_name() {
        return promotion_name;
    }

    public void setPromotion_name(String promotion_name) {
        this.promotion_name = promotion_name;
    }

    public String getPromotion_tag() {
        return promotion_tag;
    }

    public void setPromotion_tag(String promotion_tag) {
        this.promotion_tag = promotion_tag;
    }

}
