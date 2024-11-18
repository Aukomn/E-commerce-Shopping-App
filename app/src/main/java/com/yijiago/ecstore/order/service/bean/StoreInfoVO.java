package com.yijiago.ecstore.order.service.bean;

import com.yijiago.ecstore.o2ohome.goods.bean.OfflineDiscountInfo;

public class StoreInfoVO {


    /**
     * shop_info : {"shop_id":359,"shop_name":"测试服务类店铺","mobile":"18390023558","shop_type":"ser","status":"active","checkbill_status":"1","smallmoney_status":"1","redeposit_status":"1","checkbill_point":"2.000","point_status":"1","national_ornot":"0","shopname":"测试服务类店铺","shoptype":"服务类店铺"}
     * offlinepaybill_info : []
     * r_voucher : 0
     * smalldeposit_change_balance : 98253.37
     */

    private ShopInfoBean shop_info;
    private int r_voucher;
    private String smalldeposit_change_balance;
    private String bonus_hint;
    private int intervalTime;
    private OfflineDiscountInfo offlinepaybill_info;

    public int getIntervalTime() {
        return intervalTime;
    }

    public void setIntervalTime(int intervalTime) {
        this.intervalTime = intervalTime;
    }

    public String getBonus_hint() {
        return bonus_hint;
    }

    public void setBonus_hint(String bonus_hint) {
        this.bonus_hint = bonus_hint;
    }

    public ShopInfoBean getShop_info() {
        return shop_info;
    }

    public void setShop_info(ShopInfoBean shop_info) {
        this.shop_info = shop_info;
    }

    public int getR_voucher() {
        return r_voucher;
    }

    public void setR_voucher(int r_voucher) {
        this.r_voucher = r_voucher;
    }

    public String getSmalldeposit_change_balance() {
        return smalldeposit_change_balance;
    }

    public void setSmalldeposit_change_balance(String smalldeposit_change_balance) {
        this.smalldeposit_change_balance = smalldeposit_change_balance;
    }

    public OfflineDiscountInfo getOfflinepaybill_info() {
        return offlinepaybill_info;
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

    public static class ShopInfoBean {
        /**
         * shop_id : 359
         * shop_name : 测试服务类店铺
         * mobile : 18390023558
         * shop_type : ser
         * status : active
         * checkbill_status : 1
         * smallmoney_status : 1
         * redeposit_status : 1
         * checkbill_point : 2.000
         * point_status : 1
         * national_ornot : 0
         * shopname : 测试服务类店铺
         * shoptype : 服务类店铺
         */

        private int shop_id;
        private String shop_name;
        private String mobile;
        private String shop_type;
        private String status;
        private String checkbill_status;
        private String smallmoney_status;
        private String redeposit_status;
        private String checkbill_point;
        private String point_status;
        private String national_ornot;
        private String shopname;
        private String shoptype;
        private String shop_logo;
        private String shop_descript;

        public String getShop_descript() {
            return shop_descript;
        }

        public void setShop_descript(String shop_descript) {
            this.shop_descript = shop_descript;
        }

        public String getShop_logo() {
            return shop_logo;
        }

        public void setShop_logo(String shop_logo) {
            this.shop_logo = shop_logo;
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

        public String getMobile() {
            return mobile;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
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

        public String getCheckbill_status() {
            return checkbill_status;
        }

        public void setCheckbill_status(String checkbill_status) {
            this.checkbill_status = checkbill_status;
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

        public String getCheckbill_point() {
            return checkbill_point;
        }

        public void setCheckbill_point(String checkbill_point) {
            this.checkbill_point = checkbill_point;
        }

        public String getPoint_status() {
            return point_status;
        }

        public void setPoint_status(String point_status) {
            this.point_status = point_status;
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
    }
}
