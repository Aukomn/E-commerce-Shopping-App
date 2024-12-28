package cn.walmart.app.wemorder.allorder.bean;

import cn.walmart.app.wemother.pay.bean.OrderVO;

import java.util.List;


public class OrderInfoVO {

    private int restnum;
    private int count;
    private int status;
    private List<TradesBean> trades;

    public int getRestnum() {
        return restnum;
    }

    public void setRestnum(int restnum) {
        this.restnum = restnum;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public List<TradesBean> getTrades() {
        return trades;
    }

    public void setTrades(List<TradesBean> trades) {
        this.trades = trades;
    }

    public static class TradesBean {

        private int tip_nums;
        private int restnum;
        private List<OrderVO> orders;

        public int getTip_nums() {
            return tip_nums;
        }

        public void setTip_nums(int tip_nums) {
            this.tip_nums = tip_nums;
        }

        public int getRestnum() {
            return restnum;
        }

        public void setRestnum(int restnum) {
            this.restnum = restnum;
        }

        public List<OrderVO> getOrders() {
            return orders;
        }

        public void setOrders(List<OrderVO> orders) {
            this.orders = orders;
        }
    }

}
