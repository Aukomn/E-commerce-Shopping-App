package com.yijiago.ecstore.coupon.bean;

import android.graphics.Color;
import android.os.Parcel;
import android.os.Parcelable;

import com.yijiago.ecstore.utils.ColorUtil;

import java.util.ArrayList;
import java.util.List;

public class GetCouponListBean {

    private String code;
    private String message;
    private String errMsg;
    private Data data;
    private String stackTrace;

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setErrMsg(String errMsg) {
        this.errMsg = errMsg;
    }

    public String getErrMsg() {
        return errMsg;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public Data getData() {
        return data;
    }

    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }

    public String getStackTrace() {
        return stackTrace;
    }


    public static class Data {

        private ArrayList<CouponItemBean> listObj;
        private int total;

        public void setListObj(ArrayList<CouponItemBean> listObj) {
            this.listObj = listObj;
        }

        public ArrayList<CouponItemBean> getListObj() {
            return listObj;
        }

        public void setTotal(int total) {
            this.total = total;
        }

        public int getTotal() {
            return total;
        }

    }

}