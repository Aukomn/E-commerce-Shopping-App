package com.yijiago.ecstore.service.shopdetails.bean;

import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.order.platform.bean.AllCouponPagingBean;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;

import java.util.List;

/**
 * 创建时间：2021/8/4
 * 作者：张海清
 */
public class OfflineInitOrderBean {

    private String code;
    private String message;
    private DataBean data;
    private boolean success;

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

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public static class DataBean {

        private int availableCount;
        private double couponAmount;
        private double actualPayAmount;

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
            private List<CouponItemBean> orderCoupons;
            private int pageCount;
            private int pageNo;
            private int pageSize;

            public void setNumber(int number) {
                this.number = number;
            }

            public int getNumber() {
                return number;
            }

            public void setOrderCoupons(List<CouponItemBean> orderCoupons) {
                this.orderCoupons = orderCoupons;
            }

            public List<CouponItemBean> getOrderCoupons() {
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
            private List<CouponItemBean> orderCoupons;
            private int pageCount;
            private int pageNo;
            private int pageSize;

            public void setNumber(int number) {
                this.number = number;
            }

            public int getNumber() {
                return number;
            }

            public void setOrderCoupons(List<CouponItemBean> orderCoupons) {
                this.orderCoupons = orderCoupons;
            }

            public List<CouponItemBean> getOrderCoupons() {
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

        public int getAvailableCount() {
            return availableCount;
        }

        public void setAvailableCount(int availableCount) {
            this.availableCount = availableCount;
        }

        public double getCouponAmount() {
            return couponAmount;
        }

        public void setCouponAmount(double couponAmount) {
            this.couponAmount = couponAmount;
        }

        public double getActualPayAmount() {
            return actualPayAmount;
        }

        public void setActualPayAmount(double actualPayAmount) {
            this.actualPayAmount = actualPayAmount;
        }

    }
}
