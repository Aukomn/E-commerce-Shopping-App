/**
 * Copyright 2020 bejson.com
 */
package cn.walmart.app.wemorder.order.aftersales.bean;

public class RefundProductParametersBean {

    private String applyReturnAmount;
    private int returnProductItemNum;
    private long soItemId;

    /*public RefundProductParametersBean(String applyReturnAmount,int returnProductItemNum,long soItemId){
        this.applyReturnAmount = applyReturnAmount;
        this.returnProductItemNum = returnProductItemNum;
        this.soItemId = soItemId;
    }*/

    public void setApplyReturnAmount(String applyReturnAmount) {
        this.applyReturnAmount = applyReturnAmount;
    }
    public String getApplyReturnAmount() {
        return applyReturnAmount;
    }

    public void setReturnProductItemNum(int returnProductItemNum) {
        this.returnProductItemNum = returnProductItemNum;
    }
    public int getReturnProductItemNum() {
        return returnProductItemNum;
    }

    public void setSoItemId(long soItemId) {
        this.soItemId = soItemId;
    }
    public long getSoItemId() {
        return soItemId;
    }

}