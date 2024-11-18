package com.yijiago.ecstore.order.platform.bean;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CancelReasonResp {
    public Map<String, String> ORDER_CANCEL_REASON_NEW;

    public List<CancelOrderReason> getCancelReasonList() {
        List<CancelOrderReason> list = new ArrayList<>();
        if (ORDER_CANCEL_REASON_NEW.isEmpty()) {
            return list;
        }
        for (Map.Entry<String, String> entry : ORDER_CANCEL_REASON_NEW.entrySet()) {
            list.add(new CancelOrderReason(entry.getKey(), entry.getValue()));
        }
        return list;
    }
}
