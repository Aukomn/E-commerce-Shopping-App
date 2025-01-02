package cn.walmart.app.wemorder.order.platform.bean;

import java.io.Serializable;

public class CancelOrderReason implements Serializable {

    public String code;
    public String value;
    public boolean isCheck;

    public CancelOrderReason(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public boolean isCheck() {
        return isCheck;
    }

    public void setCheck(boolean check) {
        isCheck = check;
    }
}
