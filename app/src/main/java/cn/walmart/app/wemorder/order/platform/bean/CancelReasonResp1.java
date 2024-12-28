package cn.walmart.app.wemorder.order.platform.bean;


import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

//ConcurrentHashMap
public class CancelReasonResp1 {
    public ConcurrentHashMap<String, String> RETURN_REASON_NEW;
//
    public List<CancelOrderReason> getCancelReasonList() {
        List<CancelOrderReason> list = new ArrayList<>();
        if (RETURN_REASON_NEW.isEmpty()) {
            return list;
        }

        for (ConcurrentHashMap.Entry<String, String> entry : RETURN_REASON_NEW.entrySet()) {
            list.add(new CancelOrderReason(entry.getKey(), entry.getValue()));
        }
        return list;
    }
}
