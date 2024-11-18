package com.yijiago.ecstore.goods.model;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.yijiago.ecstore.order.comment.model.ImageUploadInfo;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

//商品信息
public class GoodsInfo implements Parcelable {

    //商品merchantId
    public String merchantId;

    //mpId
    public String mpId;

    //storeMpId
    public String storeMpId;

    //code
    public String code;

    //商品名称
    public String productCname;

    //商品图片
    public String productPicPath;

    public ArrayList<ImageUploadInfo> uriList = new ArrayList();// 本地路径

    public GoodsInfo(JSONObject object) {

        merchantId = object.optString("merchantId");
        mpId = object.optString("mpId");
        storeMpId = object.optString("storeMpId");
        code = object.optString("code");
        productCname = object.optString("productCname");
        productPicPath = object.optString("productPicPath");
        Log.v("asdad", "imageURL==" + productPicPath);
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.merchantId);
        dest.writeString(this.mpId);
        dest.writeString(this.storeMpId);
        dest.writeString(this.code);
        dest.writeString(this.productCname);
        dest.writeString(this.productPicPath);
    }

    protected GoodsInfo(Parcel in) {
        this.merchantId = in.readString();
        this.mpId = in.readString();
        this.storeMpId = in.readString();
        this.code = in.readString();
        this.productCname = in.readString();
        this.productPicPath = in.readString();
    }

    public static final Creator<GoodsInfo> CREATOR = new Creator<GoodsInfo>() {
        @Override
        public GoodsInfo createFromParcel(Parcel source) {
            return new GoodsInfo(source);
        }

        @Override
        public GoodsInfo[] newArray(int size) {
            return new GoodsInfo[size];
        }
    };
}
