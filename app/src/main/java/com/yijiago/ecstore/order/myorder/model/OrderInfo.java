package com.yijiago.ecstore.order.myorder.model;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.yijiago.ecstore.goods.model.GoodsInfo;
import com.yijiago.ecstore.utils.StringUtil;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

//订单信息
public class OrderInfo implements Parcelable {

    //订单号
    public String orderCode;

    ///店铺名称
    public int merchantName;

    //商品信息
    public ArrayList<GoodsInfo> goodsInfos;

    public OrderInfo(JSONObject object) {

        orderCode = object.optString("orderCode");
        Log.v("asdad","00=="+orderCode);
        merchantName = object.optInt("merchantName");

        JSONArray orders = object.optJSONArray("orders");
        try {
            JSONObject order = (JSONObject) orders.get(0);

            JSONArray array = order.optJSONArray("items");
            Log.v("asdad","111=="+array);
            if (array != null && array.length() > 0) {
                Log.v("asdad","222=="+array);
                goodsInfos = new ArrayList<>(array.length());
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.optJSONObject(i);
                    GoodsInfo goodsInfo = new GoodsInfo(obj);
                    goodsInfos.add(goodsInfo);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }



    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.orderCode);
        dest.writeInt(this.merchantName);
        dest.writeTypedList(this.goodsInfos);
    }

    protected OrderInfo(Parcel in) {
        this.orderCode = in.readString();
        this.merchantName = in.readInt();
        this.goodsInfos = in.createTypedArrayList(GoodsInfo.CREATOR);
    }

    public static final Creator<OrderInfo> CREATOR = new Creator<OrderInfo>() {
        @Override
        public OrderInfo createFromParcel(Parcel source) {
            return new OrderInfo(source);
        }

        @Override
        public OrderInfo[] newArray(int size) {
            return new OrderInfo[size];
        }
    };
}
