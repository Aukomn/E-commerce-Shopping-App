package cn.walmart.app.order.platform.bean;


import android.util.Log;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class CancelReasonResp {
    public Map<String, String> ORDER_CANCEL_REASON_NEW;

    public List<CancelOrderReason> getCancelReasonList() {
        List<CancelOrderReason> list = new ArrayList<>();
        if (ORDER_CANCEL_REASON_NEW.isEmpty()) {
            return list;
        }
        for (int i=0;i<ORDER_CANCEL_REASON_NEW.size();i++){
            Iterator<Map.Entry<String,String>> entry= ORDER_CANCEL_REASON_NEW.entrySet().iterator();
            while (entry.hasNext()){
                Map.Entry<String,String> entryItem=  entry.next();
//                Log.d("===hasNext===",i+"==="+entryItem+"=="+ORDER_CANCEL_REASON_NEW.get(entry.next()));
                if(i==Integer.parseInt(entryItem.getKey())){
                    list.add(new CancelOrderReason(entryItem.getKey()+"",entryItem.getValue()) );
                }
            }
        }

        return list;
    }
}
