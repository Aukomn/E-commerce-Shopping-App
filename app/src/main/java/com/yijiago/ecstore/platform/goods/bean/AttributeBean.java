package com.yijiago.ecstore.platform.goods.bean;

import java.util.ArrayList;
import java.util.List;

public class AttributeBean {
    public List<GuiGeBean> merchantProductAttNameOutDTOS = new ArrayList<>();

    public List<GuiGeBean> getList() {
        return merchantProductAttNameOutDTOS;
    }

    public AttributeBean setMerchantProductAttNameOutDTOS(List<GuiGeBean> merchantProductAttNameOutDTOS) {
        this.merchantProductAttNameOutDTOS = merchantProductAttNameOutDTOS;
        return this;
    }
}
