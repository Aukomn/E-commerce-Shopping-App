package com.yijiago.ecstore.order.myorder.bean;

import java.util.List;

public class NewVerIficationBean {

    String  createTime;


    List<VerificationRecordOrderBean.Data.DataItem> dataItems;


    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public List<VerificationRecordOrderBean.Data.DataItem> getDataItems() {
        return dataItems;
    }

    public void setDataItems(List<VerificationRecordOrderBean.Data.DataItem> dataItems) {
        this.dataItems = dataItems;
    }
}
