package com.yijiago.ecstore.service.shopdetails.bean;

import com.yijiago.ecstore.platform.goods.bean.CouponVO;

import java.util.List;

public class PaybillCouponsVO {

    private List<CouponVO> data;
    private CountBean count;
    private String user_id;

    public static class CountBean {
        private int ysy;
        private int wsy;
        private int ygq;

        public int getYsy() {
            return ysy;
        }

        public void setYsy(int ysy) {
            this.ysy = ysy;
        }

        public int getWsy() {
            return wsy;
        }

        public void setWsy(int wsy) {
            this.wsy = wsy;
        }

        public int getYgq() {
            return ygq;
        }

        public void setYgq(int ygq) {
            this.ygq = ygq;
        }
    }

    public List<CouponVO> getData() {
        return data;
    }

    public void setData(List<CouponVO> data) {
        this.data = data;
    }

    public CountBean getCount() {
        return count;
    }

    public void setCount(CountBean count) {
        this.count = count;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

}
