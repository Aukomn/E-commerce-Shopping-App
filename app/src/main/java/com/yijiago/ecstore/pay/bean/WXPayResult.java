package com.yijiago.ecstore.pay.bean;

import com.alibaba.fastjson.annotation.JSONField;

public class WXPayResult {

        /**
         * appid : wxb31d8e9a42ecc1dc
         * noncestr : NXzAI79vUZ3qRdZp
         * package : Sign=WXPay
         * partnerid : 1484958512
         * prepayid : wx14175927449223b41566e2411196846300
         * timestamp : 1586858367
         * sign : 28E52F4F6BAFE84780333EE096B5E3E1
         */

        private String appid;
        private String noncestr;
        private String packageVal;
        private String partnerid;
        private String prepayid;
        private String timestamp;
        private String sign;

        public String getAppid() {
            return appid;
        }

        public void setAppid(String appid) {
            this.appid = appid;
        }

        public String getNoncestr() {
            return noncestr;
        }

        public void setNoncestr(String noncestr) {
            this.noncestr = noncestr;
        }

        public String getPackageVal() {
            return packageVal;
        }

        public void setPackageVal(String packageVal) {
            this.packageVal = packageVal;
        }

        public String getPartnerid() {
            return partnerid;
        }

        public void setPartnerid(String partnerid) {
            this.partnerid = partnerid;
        }

        public String getPrepayid() {
            return prepayid;
        }

        public void setPrepayid(String prepayid) {
            this.prepayid = prepayid;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }

        public String getSign() {
            return sign;
        }

        public void setSign(String sign) {
            this.sign = sign;
        }
    }
