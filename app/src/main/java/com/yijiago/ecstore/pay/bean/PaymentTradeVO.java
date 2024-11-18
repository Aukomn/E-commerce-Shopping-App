package com.yijiago.ecstore.pay.bean;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public class PaymentTradeVO {

    /**
     * is_ser : 0
     * tradeInfo : [{"oversea":"0","is_ser":0,"tid":2004133844113276,"shop_id":603,"user_id":123400,"status":"TRADE_FINISHED","payment":0,"total_fee":56,"post_fee":0,"payed_fee":0,"receiver_name":null,"created_time":1586789875,"receiver_mobile":null,"discount_fee":0,"need_invoice":0,"adjust_fee":0,"buyer_rate":0,"pay_type":"online","end_time":null,"receiver_state":null,"receiver_city":null,"receiver_district":null,"receiver_address":null,"order":[{"title":"买单-拉比（快乐城店）","price":56,"num":1,"pic_path":"https://image.yijiago.com/bb/56/54/6454de0facd699239f1602aee37498d62dc3cfc8.jpg","tid":2004133844113276,"oid":2004133844113277,"aftersales_status":null,"complaints_status":"NOT_COMPLAINTS","sku_id":0,"item_id":0,"shop_id":603,"status":"TRADE_FINISHED","spec_nature_info":""}],"sort":1,"nums":1}]
     * address : {"oversea":"0","is_ser":0,"tid":2004133844113276,"shop_id":603,"user_id":123400,"status":"TRADE_FINISHED","payment":0,"total_fee":56,"post_fee":0,"payed_fee":0,"receiver_name":null,"created_time":1586789875,"receiver_mobile":null,"discount_fee":0,"need_invoice":0,"adjust_fee":0,"buyer_rate":0,"pay_type":"online","end_time":null,"receiver_state":null,"receiver_city":null,"receiver_district":null,"receiver_address":null,"order":[{"title":"买单-拉比（快乐城店）","price":56,"num":1,"pic_path":"https://image.yijiago.com/bb/56/54/6454de0facd699239f1602aee37498d62dc3cfc8.jpg","tid":2004133844113276,"oid":2004133844113277,"aftersales_status":null,"complaints_status":"NOT_COMPLAINTS","sku_id":0,"item_id":0,"shop_id":603,"status":"TRADE_FINISHED","spec_nature_info":""}]}
     * tids : 2004133844113276
     * trades : {"payment_id":"158678987534009876","money":0,"cur_money":56,"status":"succ","user_id":123400,"user_name":"18820200201","pay_type":"online","pay_app_id":"","pay_name":null,"payed_time":null,"op_id":123400,"op_name":"18820200201","account":null,"bank":null,"pay_account":null,"currency":null,"paycost":null,"pay_ver":null,"ip":null,"created_time":1586789875,"modified_time":null,"memo":null,"return_url":"#/shopcenter-offlinepaybill/39?payment_id=158678987534009876","disabled":0,"trade_no":null,"thirdparty_account":null,"tids":null,"trade_own_money":null,"trade_info":null,"deptname":null,"userid":null,"plan":null,"trade":[{"payment_id":"158678987534009876","tid":"2004133844113276","payment":0,"status":"succ"}],"created_date":"2020-04-13 22:57:55"}
     * newtrade : null
     * oversea : 0
     * mobile : null
     * ticket :
     * tmpl : server-pay
     * back_url : http://dev.yijiago.com/index.php/app/finish.html?parent_id=2004133844113276&payment_id=158678987534009876
     */

    private int is_ser;
    private int oversea;
    private int is_paybill;
    private double paybill_bonus;
    private AddressBean address;
    private String tids;
    private TradesBean trades;
    private Object newtrade;
    private Object mobile;
    private String ticket;
    private String tmpl;
    private String back_url;
    private List<OrderVO> tradeInfo;

    public int getIs_paybill() {
        return is_paybill;
    }

    public void setIs_paybill(int is_paybill) {
        this.is_paybill = is_paybill;
    }

    public double getPaybill_bonus() {
        return paybill_bonus;
    }

    public void setPaybill_bonus(double paybill_bonus) {
        this.paybill_bonus = paybill_bonus;
    }

    public int getIs_ser() {
        return is_ser;
    }

    public void setIs_ser(int is_ser) {
        this.is_ser = is_ser;
    }

    public AddressBean getAddress() {
        return address;
    }

    public void setAddress(AddressBean address) {
        this.address = address;
    }

    public String getTids() {
        return tids;
    }

    public void setTids(String tids) {
        this.tids = tids;
    }

    public TradesBean getTrades() {
        return trades;
    }

    public void setTrades(TradesBean trades) {
        this.trades = trades;
    }

    public Object getNewtrade() {
        return newtrade;
    }

    public void setNewtrade(Object newtrade) {
        this.newtrade = newtrade;
    }

    public int getOversea() {
        return oversea;
    }

    public void setOversea(int oversea) {
        this.oversea = oversea;
    }

    public Object getMobile() {
        return mobile;
    }

    public void setMobile(Object mobile) {
        this.mobile = mobile;
    }

    public String getTicket() {
        return ticket;
    }

    public void setTicket(String ticket) {
        this.ticket = ticket;
    }

    public String getTmpl() {
        return tmpl;
    }

    public void setTmpl(String tmpl) {
        this.tmpl = tmpl;
    }

    public String getBack_url() {
        return back_url;
    }

    public void setBack_url(String back_url) {
        this.back_url = back_url;
    }

    public List<OrderVO> getTradeInfo() {
        return tradeInfo;
    }

    public void setTradeInfo(List<OrderVO> tradeInfo) {
        this.tradeInfo = tradeInfo;
    }

    public static class AddressBean {
        /**
         * oversea : 0
         * is_ser : 0
         * tid : 2004133844113276
         * shop_id : 603
         * user_id : 123400
         * status : TRADE_FINISHED
         * payment : 0
         * total_fee : 56
         * post_fee : 0
         * payed_fee : 0
         * receiver_name : null
         * created_time : 1586789875
         * receiver_mobile : null
         * discount_fee : 0
         * need_invoice : 0
         * adjust_fee : 0
         * buyer_rate : 0
         * pay_type : online
         * end_time : null
         * receiver_state : null
         * receiver_city : null
         * receiver_district : null
         * receiver_address : null
         * order : [{"title":"买单-拉比（快乐城店）","price":56,"num":1,"pic_path":"https://image.yijiago.com/bb/56/54/6454de0facd699239f1602aee37498d62dc3cfc8.jpg","tid":2004133844113276,"oid":2004133844113277,"aftersales_status":null,"complaints_status":"NOT_COMPLAINTS","sku_id":0,"item_id":0,"shop_id":603,"status":"TRADE_FINISHED","spec_nature_info":""}]
         */

        private String oversea;
        private int is_ser;
        private long tid;
        private int shop_id;
        private int user_id;
        private String status;
        private int payment;
        private int total_fee;
        private int post_fee;
        private int payed_fee;
        private Object receiver_name;
        private int created_time;
        private Object receiver_mobile;
        private int discount_fee;
        private int need_invoice;
        private int adjust_fee;
        private int buyer_rate;
        private String pay_type;
        private Object end_time;
        private Object receiver_state;
        private Object receiver_city;
        private Object receiver_district;
        private Object receiver_address;
        private List<OrderBean> order;

        public String getOversea() {
            return oversea;
        }

        public void setOversea(String oversea) {
            this.oversea = oversea;
        }

        public int getIs_ser() {
            return is_ser;
        }

        public void setIs_ser(int is_ser) {
            this.is_ser = is_ser;
        }

        public long getTid() {
            return tid;
        }

        public void setTid(long tid) {
            this.tid = tid;
        }

        public int getShop_id() {
            return shop_id;
        }

        public void setShop_id(int shop_id) {
            this.shop_id = shop_id;
        }

        public int getUser_id() {
            return user_id;
        }

        public void setUser_id(int user_id) {
            this.user_id = user_id;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public int getPayment() {
            return payment;
        }

        public void setPayment(int payment) {
            this.payment = payment;
        }

        public int getTotal_fee() {
            return total_fee;
        }

        public void setTotal_fee(int total_fee) {
            this.total_fee = total_fee;
        }

        public int getPost_fee() {
            return post_fee;
        }

        public void setPost_fee(int post_fee) {
            this.post_fee = post_fee;
        }

        public int getPayed_fee() {
            return payed_fee;
        }

        public void setPayed_fee(int payed_fee) {
            this.payed_fee = payed_fee;
        }

        public Object getReceiver_name() {
            return receiver_name;
        }

        public void setReceiver_name(Object receiver_name) {
            this.receiver_name = receiver_name;
        }

        public int getCreated_time() {
            return created_time;
        }

        public void setCreated_time(int created_time) {
            this.created_time = created_time;
        }

        public Object getReceiver_mobile() {
            return receiver_mobile;
        }

        public void setReceiver_mobile(Object receiver_mobile) {
            this.receiver_mobile = receiver_mobile;
        }

        public int getDiscount_fee() {
            return discount_fee;
        }

        public void setDiscount_fee(int discount_fee) {
            this.discount_fee = discount_fee;
        }

        public int getNeed_invoice() {
            return need_invoice;
        }

        public void setNeed_invoice(int need_invoice) {
            this.need_invoice = need_invoice;
        }

        public int getAdjust_fee() {
            return adjust_fee;
        }

        public void setAdjust_fee(int adjust_fee) {
            this.adjust_fee = adjust_fee;
        }

        public int getBuyer_rate() {
            return buyer_rate;
        }

        public void setBuyer_rate(int buyer_rate) {
            this.buyer_rate = buyer_rate;
        }

        public String getPay_type() {
            return pay_type;
        }

        public void setPay_type(String pay_type) {
            this.pay_type = pay_type;
        }

        public Object getEnd_time() {
            return end_time;
        }

        public void setEnd_time(Object end_time) {
            this.end_time = end_time;
        }

        public Object getReceiver_state() {
            return receiver_state;
        }

        public void setReceiver_state(Object receiver_state) {
            this.receiver_state = receiver_state;
        }

        public Object getReceiver_city() {
            return receiver_city;
        }

        public void setReceiver_city(Object receiver_city) {
            this.receiver_city = receiver_city;
        }

        public Object getReceiver_district() {
            return receiver_district;
        }

        public void setReceiver_district(Object receiver_district) {
            this.receiver_district = receiver_district;
        }

        public Object getReceiver_address() {
            return receiver_address;
        }

        public void setReceiver_address(Object receiver_address) {
            this.receiver_address = receiver_address;
        }

        public List<OrderBean> getOrder() {
            return order;
        }

        public void setOrder(List<OrderBean> order) {
            this.order = order;
        }

        public static class OrderBean {
            /**
             * title : 买单-拉比（快乐城店）
             * price : 56
             * num : 1
             * pic_path : https://image.yijiago.com/bb/56/54/6454de0facd699239f1602aee37498d62dc3cfc8.jpg
             * tid : 2004133844113276
             * oid : 2004133844113277
             * aftersales_status : null
             * complaints_status : NOT_COMPLAINTS
             * sku_id : 0
             * item_id : 0
             * shop_id : 603
             * status : TRADE_FINISHED
             * spec_nature_info :
             */

            private String title;
            private int price;
            private int num;
            private String pic_path;
            private long tid;
            private long oid;
            private Object aftersales_status;
            private String complaints_status;
            private int sku_id;
            private int item_id;
            private int shop_id;
            private String status;
            private String spec_nature_info;

            public String getTitle() {
                return title;
            }

            public void setTitle(String title) {
                this.title = title;
            }

            public int getPrice() {
                return price;
            }

            public void setPrice(int price) {
                this.price = price;
            }

            public int getNum() {
                return num;
            }

            public void setNum(int num) {
                this.num = num;
            }

            public String getPic_path() {
                return pic_path;
            }

            public void setPic_path(String pic_path) {
                this.pic_path = pic_path;
            }

            public long getTid() {
                return tid;
            }

            public void setTid(long tid) {
                this.tid = tid;
            }

            public long getOid() {
                return oid;
            }

            public void setOid(long oid) {
                this.oid = oid;
            }

            public Object getAftersales_status() {
                return aftersales_status;
            }

            public void setAftersales_status(Object aftersales_status) {
                this.aftersales_status = aftersales_status;
            }

            public String getComplaints_status() {
                return complaints_status;
            }

            public void setComplaints_status(String complaints_status) {
                this.complaints_status = complaints_status;
            }

            public int getSku_id() {
                return sku_id;
            }

            public void setSku_id(int sku_id) {
                this.sku_id = sku_id;
            }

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

            public String getStatus() {
                return status;
            }

            public void setStatus(String status) {
                this.status = status;
            }

            public String getSpec_nature_info() {
                return spec_nature_info;
            }

            public void setSpec_nature_info(String spec_nature_info) {
                this.spec_nature_info = spec_nature_info;
            }
        }
    }

    public static class TradesBean {
        /**
         * payment_id : 158678987534009876
         * money : 0
         * cur_money : 56
         * status : succ
         * user_id : 123400
         * user_name : 18820200201
         * pay_type : online
         * pay_app_id :
         * pay_name : null
         * payed_time : null
         * op_id : 123400
         * op_name : 18820200201
         * account : null
         * bank : null
         * pay_account : null
         * currency : null
         * paycost : null
         * pay_ver : null
         * ip : null
         * created_time : 1586789875
         * modified_time : null
         * memo : null
         * return_url : #/shopcenter-offlinepaybill/39?payment_id=158678987534009876
         * disabled : 0
         * trade_no : null
         * thirdparty_account : null
         * tids : null
         * trade_own_money : null
         * trade_info : null
         * deptname : null
         * userid : null
         * plan : null
         * trade : [{"payment_id":"158678987534009876","tid":"2004133844113276","payment":0,"status":"succ"}]
         * created_date : 2020-04-13 22:57:55
         */

        private String payment_id;
        private double money;
        private double cur_money;
        private String status;
        private String user_id;
        private String user_name;
        private String pay_type;
        private String pay_app_id;
        private Object pay_name;
        private Object payed_time;
        private int op_id;
        private String op_name;
        private Object account;
        private Object bank;
        private Object pay_account;
        private Object currency;
        private Object paycost;
        private Object pay_ver;
        private Object ip;
        private int created_time;
        private Object modified_time;
        private Object memo;
        private String return_url;
        private int disabled;
        private String trade_no;
        private Object thirdparty_account;
        private Object tids;
        private Object trade_own_money;
        private Object trade_info;
        private Object deptname;
        private Object userid;
        private Object plan;
        private String created_date;
        private List<TradeBean> trade;

        public String getPayment_id() {
            return payment_id;
        }

        public void setPayment_id(String payment_id) {
            this.payment_id = payment_id;
        }

        public double getMoney() {
            return money;
        }

        public void setMoney(double money) {
            this.money = money;
        }

        public double getCur_money() {
            return cur_money;
        }

        public void setCur_money(double cur_money) {
            this.cur_money = cur_money;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getUser_id() {
            return user_id;
        }

        public void setUser_id(String user_id) {
            this.user_id = user_id;
        }

        public String getUser_name() {
            return user_name;
        }

        public void setUser_name(String user_name) {
            this.user_name = user_name;
        }

        public String getPay_type() {
            return pay_type;
        }

        public void setPay_type(String pay_type) {
            this.pay_type = pay_type;
        }

        public String getPay_app_id() {
            return pay_app_id;
        }

        public void setPay_app_id(String pay_app_id) {
            this.pay_app_id = pay_app_id;
        }

        public Object getPay_name() {
            return pay_name;
        }

        public void setPay_name(Object pay_name) {
            this.pay_name = pay_name;
        }

        public Object getPayed_time() {
            return payed_time;
        }

        public void setPayed_time(Object payed_time) {
            this.payed_time = payed_time;
        }

        public int getOp_id() {
            return op_id;
        }

        public void setOp_id(int op_id) {
            this.op_id = op_id;
        }

        public String getOp_name() {
            return op_name;
        }

        public void setOp_name(String op_name) {
            this.op_name = op_name;
        }

        public Object getAccount() {
            return account;
        }

        public void setAccount(Object account) {
            this.account = account;
        }

        public Object getBank() {
            return bank;
        }

        public void setBank(Object bank) {
            this.bank = bank;
        }

        public Object getPay_account() {
            return pay_account;
        }

        public void setPay_account(Object pay_account) {
            this.pay_account = pay_account;
        }

        public Object getCurrency() {
            return currency;
        }

        public void setCurrency(Object currency) {
            this.currency = currency;
        }

        public Object getPaycost() {
            return paycost;
        }

        public void setPaycost(Object paycost) {
            this.paycost = paycost;
        }

        public Object getPay_ver() {
            return pay_ver;
        }

        public void setPay_ver(Object pay_ver) {
            this.pay_ver = pay_ver;
        }

        public Object getIp() {
            return ip;
        }

        public void setIp(Object ip) {
            this.ip = ip;
        }

        public int getCreated_time() {
            return created_time;
        }

        public void setCreated_time(int created_time) {
            this.created_time = created_time;
        }

        public Object getModified_time() {
            return modified_time;
        }

        public void setModified_time(Object modified_time) {
            this.modified_time = modified_time;
        }

        public Object getMemo() {
            return memo;
        }

        public void setMemo(Object memo) {
            this.memo = memo;
        }

        public String getReturn_url() {
            return return_url;
        }

        public void setReturn_url(String return_url) {
            this.return_url = return_url;
        }

        public int getDisabled() {
            return disabled;
        }

        public void setDisabled(int disabled) {
            this.disabled = disabled;
        }

        public String getTrade_no() {
            return trade_no;
        }

        public void setTrade_no(String trade_no) {
            this.trade_no = trade_no;
        }

        public Object getThirdparty_account() {
            return thirdparty_account;
        }

        public void setThirdparty_account(Object thirdparty_account) {
            this.thirdparty_account = thirdparty_account;
        }

        public Object getTids() {
            return tids;
        }

        public void setTids(Object tids) {
            this.tids = tids;
        }

        public Object getTrade_own_money() {
            return trade_own_money;
        }

        public void setTrade_own_money(Object trade_own_money) {
            this.trade_own_money = trade_own_money;
        }

        public Object getTrade_info() {
            return trade_info;
        }

        public void setTrade_info(Object trade_info) {
            this.trade_info = trade_info;
        }

        public Object getDeptname() {
            return deptname;
        }

        public void setDeptname(Object deptname) {
            this.deptname = deptname;
        }

        public Object getUserid() {
            return userid;
        }

        public void setUserid(Object userid) {
            this.userid = userid;
        }

        public Object getPlan() {
            return plan;
        }

        public void setPlan(Object plan) {
            this.plan = plan;
        }

        public String getCreated_date() {
            return created_date;
        }

        public void setCreated_date(String created_date) {
            this.created_date = created_date;
        }

        public List<TradeBean> getTrade() {
            return trade;
        }

        public void setTrade(List<TradeBean> trade) {
            this.trade = trade;
        }

        public static class TradeBean {
            /**
             * payment_id : 158678987534009876
             * tid : 2004133844113276
             * payment : 0
             * status : succ
             */

            private String payment_id;
            private String tid;
            private int payment;
            private String status;

            public String getPayment_id() {
                return payment_id;
            }

            public void setPayment_id(String payment_id) {
                this.payment_id = payment_id;
            }

            public String getTid() {
                return tid;
            }

            public void setTid(String tid) {
                this.tid = tid;
            }

            public int getPayment() {
                return payment;
            }

            public void setPayment(int payment) {
                this.payment = payment;
            }

            public String getStatus() {
                return status;
            }

            public void setStatus(String status) {
                this.status = status;
            }
        }
    }

    public boolean getSuccess(){
        boolean success = false;
            List<OrderVO> tradeInfo = getTradeInfo();
            if(tradeInfo != null && tradeInfo.size() > 0){
                OrderVO obj = tradeInfo.get(0);
                String status = obj.getStatus();
                if("WAIT_BUYER_PAY".equals(status) || "TRADE_CLOSED".equals(status) || "TRADE_CLOSED_BY_SYSTEM"
                        .equals(status)){
                    success = false;
                }else {
                    success = true;
                }
            }
        return success;
    }

}
