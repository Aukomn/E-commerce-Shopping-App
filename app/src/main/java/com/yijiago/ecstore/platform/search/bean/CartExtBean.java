package com.yijiago.ecstore.platform.search.bean;

import java.util.List;

public class CartExtBean {

    public String description;
    public Integer discount;
//    public List<?> gifts;
    public Integer hasSelectedGifts;
    public Integer isChecked;
    public Integer isReachCondition;
    public String message;
    public Integer needMoney;
    public double totalPrice;
    public Integer type;

    @Override
    public String toString() {
        return "CartExtBean{" +
                "description='" + description + '\'' +
                ", discount=" + discount +
                ", hasSelectedGifts=" + hasSelectedGifts +
                ", isChecked=" + isChecked +
                ", isReachCondition=" + isReachCondition +
                ", message='" + message + '\'' +
                ", needMoney=" + needMoney +
                ", totalPrice=" + totalPrice +
                ", type=" + type +
                '}';
    }
}
