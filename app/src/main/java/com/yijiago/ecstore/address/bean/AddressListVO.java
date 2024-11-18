package com.yijiago.ecstore.address.bean;

import com.yijiago.ecstore.order.platform.bean.AddressVO;

import java.util.ArrayList;
import java.util.List;

public class AddressListVO {

    private ArrayList<AddressVO> list;
    private CountBean count;

    public ArrayList<AddressVO> getList() {
        return list;
    }

    public void setList(ArrayList<AddressVO> list) {
        this.list = list;
    }

    public CountBean getCount() {
        return count;
    }

    public void setCount(CountBean count) {
        this.count = count;
    }

    public static class CountBean {
        private int nowcount;
        private int maxcount;

        public int getNowcount() {
            return nowcount;
        }

        public void setNowcount(int nowcount) {
            this.nowcount = nowcount;
        }

        public int getMaxcount() {
            return maxcount;
        }

        public void setMaxcount(int maxcount) {
            this.maxcount = maxcount;
        }
    }
}
