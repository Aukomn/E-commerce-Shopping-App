package cn.walmart.app.wemother.depositcard.Model;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

///账单模型
public class DepositCardBillModel {

    ///金额
    public String price;

    ///门店
    public String name;

    ///时间
    public String time;

    ///本地
    public static ArrayList<DepositCardBillModel> parseBillInfosArr(JSONArray array) {

        ArrayList<DepositCardBillModel> arr = new ArrayList<>();

        if (array != null && array.length() != 0) {

            for (int i = 0; i < array.length(); i++) {

                JSONObject object = array.optJSONObject(i);

                DepositCardBillModel info = new DepositCardBillModel();

                info.name = object.optString("mkt");

                info.time = object.optString("date");

                info.price = object.optString("money");

                arr.add(info);
            }
        }

        return arr;
    }
}
