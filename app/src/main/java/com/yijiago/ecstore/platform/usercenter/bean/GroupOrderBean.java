package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.List;

/**
 * 作者：张海清
 * 团长订单数据
 */
public class GroupOrderBean {
    /**
     * code : 0
     * message : 成功
     * data : [{"orderCode":"210708834254545037","orderAmount":188,"orderStatus":9000,"orderStatusStr":null,"captainAmount":2.0E-4,"groupType":0,"groupTypeStr":"自提团","goodReceiverName":"奥特之母","userName":"微信用户","headPicUrl":"https://thirdwx.qlogo.cn/mmopen/vi_32/Q0j4TwGTfTLBibKcpFUVQqLoD1icThpYia2CWS0l0a4NibPmFIsdpzwsWt6Ts8PB5NiaiaibwK6KcDwG7OL4twHKZIrdQ/132","orderCreateTimeStr":"2021-07-08 16:05:35","items":[{"productCname":"实物类商家测试商品10-单规格","productPicPath":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624957684589_82.95672677215869_f1cbedeb-8314-408d-bb7f-4bc659ee063e.png"}],"orderProductNum":2},{"orderCode":"210708107992341901","orderAmount":0.06,"orderStatus":1050,"orderStatusStr":null,"captainAmount":8.0E-4,"groupType":0,"groupTypeStr":"自提团","goodReceiverName":"陈铭","userName":"微信用户","headPicUrl":"https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132","orderCreateTimeStr":"2021-07-08 11:30:53","items":[{"productCname":"太平鸟连衣裙","productPicPath":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624623731433_6.020764650523979_4e24f16a-74ca-41a4-8d8c-db612ee58a65.jpg"}],"orderProductNum":2},{"orderCode":"210707607813098224","orderAmount":499,"orderStatus":9000,"orderStatusStr":null,"captainAmount":318.78,"groupType":0,"groupTypeStr":"自提团","goodReceiverName":"杨硕","userName":"微信用户","headPicUrl":null,"orderCreateTimeStr":"2021-07-07 17:31:01","items":[{"productCname":"黛珂护肤水乳","productPicPath":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624621869307_23.53501000592185_ac3e065d-efd8-4ffd-936c-58e5c94bfe45.jpg"}],"orderProductNum":1},{"orderCode":"210706157255284700","orderAmount":122.8,"orderStatus":9000,"orderStatusStr":null,"captainAmount":5.38,"groupType":0,"groupTypeStr":"自提团","goodReceiverName":null,"userName":"user_7078353395","headPicUrl":"http://ody.cdn.oudianyun.com/saas/1470054335227_8.213774587623634_me@2x.png","orderCreateTimeStr":"2021-07-06 23:48:24","items":[{"productCname":"实物类商家测试商品5-多规格","productPicPath":"http://ody.cdn.oudianyun.com/saas/1465275338017_78.3520544411529_附件2（商品默认图）.jpg"},{"productCname":"实物类商家测试商品4-多规格","productPicPath":"http://ody.cdn.oudianyun.com/saas/1465275338017_78.3520544411529_附件2（商品默认图）.jpg"}],"orderProductNum":2},{"orderCode":"210706538278955700","orderAmount":45,"orderStatus":9000,"orderStatusStr":null,"captainAmount":1,"groupType":0,"groupTypeStr":"自提团","goodReceiverName":"手动插库","userName":"user_7078353395","headPicUrl":"http://ody.cdn.oudianyun.com/saas/1470054335227_8.213774587623634_me@2x.png","orderCreateTimeStr":"2021-07-06 22:42:45","items":[{"productCname":"实物类商家测试商品1-单规格","productPicPath":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624169699954_49.7493395751133_06b15d60-4b1f-4c45-8213-5ce5c728a254.jpg"}],"orderProductNum":1},{"orderCode":"210706880681777037","orderAmount":45,"orderStatus":9000,"orderStatusStr":null,"captainAmount":1,"groupType":0,"groupTypeStr":"自提团","goodReceiverName":null,"userName":"她睡了","headPicUrl":"https://thirdwx.qlogo.cn/mmopen/vi_32/Q0j4TwGTfTLBibKcpFUVQqLoD1icThpYia2CWS0l0a4NibPmFIsdpzwsWt6Ts8PB5NiaiaibwK6KcDwG7OL4twHKZIrdQ/132","orderCreateTimeStr":"2021-07-06 15:33:25","items":[{"productCname":"实物类商家测试商品1-单规格","productPicPath":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624169699954_49.7493395751133_06b15d60-4b1f-4c45-8213-5ce5c728a254.jpg"}],"orderProductNum":1},{"orderCode":"210705652068119540","orderAmount":0,"orderStatus":1060,"orderStatusStr":null,"captainAmount":1.0E-4,"groupType":0,"groupTypeStr":"自提团","goodReceiverName":null,"userName":"Power","headPicUrl":"https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132","orderCreateTimeStr":"2021-07-05 17:11:55","items":[{"productCname":"李宁运动上衣","productPicPath":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1620724837063_96.2287152232242_9fdcd5cc-4c0d-4ffa-ac86-945b715102a3.jpg"}],"orderProductNum":1}]
     * total : 7
     * totalPages : 0
     * success : true
     */

    private String code;
    private String message;
    private int total;
    private int totalPages;
    private boolean success;
    private List<DataBean> data;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<DataBean> getData() {
        return data;
    }

    public void setData(List<DataBean> data) {
        this.data = data;
    }

    public static class DataBean {
        /**
         * orderCode : 210708834254545037
         * orderAmount : 188.0
         * orderStatus : 9000
         * orderStatusStr : null
         * captainAmount : 2.0E-4
         * groupType : 0
         * groupTypeStr : 自提团
         * goodReceiverName : 奥特之母
         * userName : 微信用户
         * headPicUrl : https://thirdwx.qlogo.cn/mmopen/vi_32/Q0j4TwGTfTLBibKcpFUVQqLoD1icThpYia2CWS0l0a4NibPmFIsdpzwsWt6Ts8PB5NiaiaibwK6KcDwG7OL4twHKZIrdQ/132
         * orderCreateTimeStr : 2021-07-08 16:05:35
         * items : [{"productCname":"实物类商家测试商品10-单规格","productPicPath":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624957684589_82.95672677215869_f1cbedeb-8314-408d-bb7f-4bc659ee063e.png"}]
         * orderProductNum : 2.0
         */

        private String orderCode;
        private double orderAmount;
        private int orderStatus;
        private String orderStatusStr;
        private float captainAmount;
        private double selfStationAmount;
        private int groupType;
        private String groupTypeStr;
        private String goodReceiverName;
        private String goodReceiverMobile;
        private String userName;
        private String headPicUrl;
        private String orderCreateTimeStr;
        private double orderProductNum;
        private String startDeliverGoodTime;
        private String endDeliverGoodTime;


        private List<ItemsBean> items;
        private boolean slect = false;

        public boolean isSlect() {
            return slect;
        }

        public void setSlect(boolean slect) {
            this.slect = slect;
        }

        public String getOrderCode() {
            return orderCode;
        }

        public void setOrderCode(String orderCode) {
            this.orderCode = orderCode;
        }

        public double getOrderAmount() {
            return orderAmount;
        }

        public void setOrderAmount(double orderAmount) {
            this.orderAmount = orderAmount;
        }

        public int getOrderStatus() {
            return orderStatus;
        }

        public void setOrderStatus(int orderStatus) {
            this.orderStatus = orderStatus;
        }

        public String getOrderStatusStr() {
            return orderStatusStr;
        }

        public void setOrderStatusStr(String orderStatusStr) {
            this.orderStatusStr = orderStatusStr;
        }

        public float getCaptainAmount() {
            return captainAmount;
        }

        public void setCaptainAmount(float captainAmount) {
            this.captainAmount = captainAmount;
        }

        public double getSelfStationAmount() {
            return selfStationAmount;
        }

        public void setSelfStationAmount(double selfStationAmount) {
            this.selfStationAmount = selfStationAmount;
        }

        public int getGroupType() {
            return groupType;
        }

        public void setGroupType(int groupType) {
            this.groupType = groupType;
        }

        public String getGroupTypeStr() {
            return groupTypeStr;
        }

        public void setGroupTypeStr(String groupTypeStr) {
            this.groupTypeStr = groupTypeStr;
        }

        public String getGoodReceiverName() {
            return goodReceiverName;
        }

        public void setGoodReceiverName(String goodReceiverName) {
            this.goodReceiverName = goodReceiverName;
        }

        public String getGoodReceiverMobile() {
            return goodReceiverMobile;
        }

        public void setGoodReceiverMobile(String goodReceiverMobile) {
            this.goodReceiverMobile = goodReceiverMobile;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }

        public String getHeadPicUrl() {
            return headPicUrl;
        }

        public void setHeadPicUrl(String headPicUrl) {
            this.headPicUrl = headPicUrl;
        }

        public String getOrderCreateTimeStr() {
            return orderCreateTimeStr;
        }

        public void setOrderCreateTimeStr(String orderCreateTimeStr) {
            this.orderCreateTimeStr = orderCreateTimeStr;
        }

        public double getOrderProductNum() {
            return orderProductNum;
        }

        public void setOrderProductNum(double orderProductNum) {
            this.orderProductNum = orderProductNum;
        }


        public String getStartDeliverGoodTime() {
            return startDeliverGoodTime;
        }

        public void setStartDeliverGoodTime(String startDeliverGoodTime) {
            this.startDeliverGoodTime = startDeliverGoodTime;
        }

        public String getEndDeliverGoodTime() {
            return endDeliverGoodTime;
        }

        public void setEndDeliverGoodTime(String endDeliverGoodTime) {
            this.endDeliverGoodTime = endDeliverGoodTime;
        }

        public List<ItemsBean> getItems() {
            return items;
        }

        public void setItems(List<ItemsBean> items) {
            this.items = items;
        }

        public static class ItemsBean {
            /**
             * productCname : 实物类商家测试商品10-单规格
             * productPicPath : https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624957684589_82.95672677215869_f1cbedeb-8314-408d-bb7f-4bc659ee063e.png
             */

            private String productCname;
            private String productPicPath;
            private String standard;

            public String getStandard() {
                return standard;
            }

            public void setStandard(String standard) {
                this.standard = standard;
            }

            public String getProductCname() {
                return productCname;
            }

            public void setProductCname(String productCname) {
                this.productCname = productCname;
            }

            public String getProductPicPath() {
                return productPicPath;
            }

            public void setProductPicPath(String productPicPath) {
                this.productPicPath = productPicPath;
            }
        }
    }
}
