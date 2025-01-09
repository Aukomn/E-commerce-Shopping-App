package cn.walmart.app.wemorder.order.platform.bean;

import java.util.List;

import cn.walmart.app.wemother.checkout.bean.CheckoutBean;

public class AllCouponPagingBean {

    private Available available;
    private Noavailable noavailable;

    public void setAvailable(Available available) {
        this.available = available;
    }

    public Available getAvailable() {
        return available;
    }

    public void setNoavailable(Noavailable noavailable) {
        this.noavailable = noavailable;
    }

    public Noavailable getNoavailable() {
        return noavailable;
    }

    public class Available {

        private int number;
        private List<CheckoutBean.CouponListBean> orderCoupons;
        private int pageCount;
        private int pageNo;
        private int pageSize;

        public void setNumber(int number) {
            this.number = number;
        }

        public int getNumber() {
            return number;
        }

        public void setOrderCoupons(List<CheckoutBean.CouponListBean> orderCoupons) {
            this.orderCoupons = orderCoupons;
        }

        public List<CheckoutBean.CouponListBean> getOrderCoupons() {
            return orderCoupons;
        }

        public void setPageCount(int pageCount) {
            this.pageCount = pageCount;
        }

        public int getPageCount() {
            return pageCount;
        }

        public void setPageNo(int pageNo) {
            this.pageNo = pageNo;
        }

        public int getPageNo() {
            return pageNo;
        }

        public void setPageSize(int pageSize) {
            this.pageSize = pageSize;
        }

        public int getPageSize() {
            return pageSize;
        }

    }

    public class Noavailable {

        private int number;
        private List<CheckoutBean.CouponListBean> orderCoupons;
        private int pageCount;
        private int pageNo;
        private int pageSize;

        public void setNumber(int number) {
            this.number = number;
        }

        public int getNumber() {
            return number;
        }

        public void setOrderCoupons(List<CheckoutBean.CouponListBean> orderCoupons) {
            this.orderCoupons = orderCoupons;
        }

        public List<CheckoutBean.CouponListBean> getOrderCoupons() {
            return orderCoupons;
        }

        public void setPageCount(int pageCount) {
            this.pageCount = pageCount;
        }

        public int getPageCount() {
            return pageCount;
        }

        public void setPageNo(int pageNo) {
            this.pageNo = pageNo;
        }

        public int getPageNo() {
            return pageNo;
        }

        public void setPageSize(int pageSize) {
            this.pageSize = pageSize;
        }

        public int getPageSize() {
            return pageSize;
        }

    }

}
