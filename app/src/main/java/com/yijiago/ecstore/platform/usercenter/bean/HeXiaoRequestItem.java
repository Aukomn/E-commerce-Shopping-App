package com.yijiago.ecstore.platform.usercenter.bean;

import java.util.ArrayList;
import java.util.Map;

public class HeXiaoRequestItem {

    private String orderCode;
    private ArrayList<Map<String, Object>> verificationCodeList;
    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }
    public String getOrderCode() {
        return orderCode;
    }

    public void setVerificationCodeList(ArrayList<Map<String, Object>> verificationCodeList) {
        this.verificationCodeList = verificationCodeList;
    }
    public ArrayList<Map<String, Object>> getVerificationCodeList() {
        return verificationCodeList;
    }

}
