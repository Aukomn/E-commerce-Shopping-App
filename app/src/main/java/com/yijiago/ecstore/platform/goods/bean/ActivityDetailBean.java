package com.yijiago.ecstore.platform.goods.bean;

import java.util.List;

public class ActivityDetailBean {

    /**
     * @return 限购数量
     */
    public int getLimitCount() {
        final int activity_quantity = getActivity_quantity();
        if (activity_quantity == 0) {
            final List<ListBean> list = getList();
            if (list != null && list.size() != 0) {
                final ActivityDetailBean.ListBean listBean = list.get(0);
                return listBean.getActivity_quantity();
            }
        } else {
            return activity_quantity;
        }

        return 0;
    }

    private int activity_quantity;
    private MainInfoBean maininfo;

    public int getActivity_quantity() {
        return activity_quantity;
    }

    public void setActivity_quantity(int activity_quantity) {
        this.activity_quantity = activity_quantity;
    }

    private List<ListBean> list;

    public MainInfoBean getMaininfo() {
        return maininfo;
    }

    public void setMaininfo(MainInfoBean maininfo) {
        this.maininfo = maininfo;
    }

    public List<ListBean> getList() {
        return list;
    }

    public void setList(List<ListBean> list) {
        this.list = list;
    }

    public static class ListBean {

        private double price;
        private double activity_price;// 活动价
        private int activity_quantity;// 活动限购数量
        private int restActivityNum;// 剩余可购买数量

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public double getActivity_price() {
            return activity_price;
        }

        public void setActivity_price(double activity_price) {
            this.activity_price = activity_price;
        }

        public int getActivity_quantity() {
            return activity_quantity;
        }

        public void setActivity_quantity(int activity_quantity) {
            this.activity_quantity = activity_quantity;
        }

        public int getRestActivityNum() {
            return restActivityNum;
        }

        public void setRestActivityNum(int restActivityNum) {
            this.restActivityNum = restActivityNum;
        }

    }

    public static class MainInfoBean {

        private String activity_id;
        private String activity_name;
        private String activity_tag;
        private String activity_desc;

        private long apply_begin_time;
        private long apply_end_time;
        private long release_time;
        private long start_time;
        private long end_time;
        private int buy_limit;
        private int enroll_limit;

        public String getActivity_id() {
            return activity_id;
        }

        public void setActivity_id(String activity_id) {
            this.activity_id = activity_id;
        }

        public String getActivity_name() {
            return activity_name;
        }

        public void setActivity_name(String activity_name) {
            this.activity_name = activity_name;
        }

        public String getActivity_tag() {
            return activity_tag;
        }

        public void setActivity_tag(String activity_tag) {
            this.activity_tag = activity_tag;
        }

        public String getActivity_desc() {
            return activity_desc;
        }

        public void setActivity_desc(String activity_desc) {
            this.activity_desc = activity_desc;
        }

        public long getApply_begin_time() {
            return apply_begin_time;
        }

        public void setApply_begin_time(long apply_begin_time) {
            this.apply_begin_time = apply_begin_time;
        }

        public long getApply_end_time() {
            return apply_end_time;
        }

        public void setApply_end_time(long apply_end_time) {
            this.apply_end_time = apply_end_time;
        }

        public long getRelease_time() {
            return release_time;
        }

        public void setRelease_time(long release_time) {
            this.release_time = release_time;
        }

        public long getStart_time() {
            return start_time;
        }

        public void setStart_time(long start_time) {
            this.start_time = start_time;
        }

        public long getEnd_time() {
            return end_time;
        }

        public void setEnd_time(long end_time) {
            this.end_time = end_time;
        }

        public int getBuy_limit() {
            return buy_limit;
        }

        public void setBuy_limit(int buy_limit) {
            this.buy_limit = buy_limit;
        }

        public int getEnroll_limit() {
            return enroll_limit;
        }

        public void setEnroll_limit(int enroll_limit) {
            this.enroll_limit = enroll_limit;
        }
    }

}