package com.yijiago.ecstore.order.o2ohome.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.amap.api.maps2d.AMapUtils;
import com.amap.api.maps2d.model.LatLng;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TimeUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

//店铺信息
public class ShopInfo implements Parcelable {

    //超市状态

    public static final int SHOP_STATUS_NORMAL = 0; //正常
    public static final int SHOP_STATUS_NON_BUSINESS = 1; //非营业时间
    public static final int SHOP_STATUS_REST = 2; //休息中
    public static final int SHOP_STATUS_CLOSE = 3; //关闭

    //当前营业状态状态

    public static final int SHOP_BUSINESS_STATUS_EARLIER = 0; //当前时间在开始营业之前
    public static final int SHOP_BUSINESS_STATUS_NORMAL = 1; //当前时间已正常营业
    public static final int SHOP_BUSINESS_STATUS_LATER = 2; //当前时间在打烊之后

    //配送范围类型
    public static final int DELIVERY_TYPE_CIRCLE = 1; //圆
    public static final int DELIVERY_TYPE_POLYGON = 2; //多边形

    //超市id
    public String id;

    //名称
    public String name;

    //距离
    public double distance;

    //距离字符串
    public String distanceString;

    //营业开始时间
    public TimeInfo businessBeginDate;

    //营业结束时间
    public TimeInfo businessEndDate;

    //状态
    public int status;

    //配送范围类型
    private int deliveryType;

    //配送范围多边形
    public List<LatLng> polygonPoints;

    //配送范围圆形
    public double radius;
    public LatLng center;

    //超市坐标地址
    public LatLng latLng;

    //客服电话
    public ArrayList<String> customerServicePhones;

    //费用信息
    public ArrayList<FeeInfo> feeInfos;

    //配送费总额
    public String totalFee;

    // 间隔时间-->自提
    public String ziti_interval;

    // 配送间隔时间
    public String appointment_interval;

    public ShopInfo(JSONObject object) {

        id = object.optString("shop_id");
        name = object.optString("shop_name");
        latLng = new LatLng(object.optDouble("shop_latitude"), object.optDouble("shop_longitude"));

        businessBeginDate = new TimeInfo(object.optString("operate_start_time"));
        businessEndDate = new TimeInfo(object.optString("operate_end_time"));

        String shopStatus = object.optString("status");
        if(StringUtil.isEmpty(shopStatus)){
            shopStatus = object.optString("shop_status");
        }

        if("dead".equals(shopStatus)){
            status = SHOP_STATUS_CLOSE;
        }else {
            status = object.optInt("yy_status") == 1 ? SHOP_STATUS_NORMAL : SHOP_STATUS_REST;
        }

        distance = object.optDouble("distance");
        distanceString = "距您 " + AppUtil.formatDistance((int)(distance * 1000));

        customerServicePhones = new ArrayList<>();
        JSONArray array = object.optJSONArray("phone");
        if(array != null && array.length() > 0){
            for(int i = 0;i < array.length();i ++){
                customerServicePhones.add(array.optString(i));
            }
        }

        deliveryRangeFrom(object);
    }

    //获取配送范围
    public void deliveryRangeFrom(JSONObject object){

        if(object == null)
            return;

//        totalFee = object.optString("post_fee");
        JSONArray array = object.optJSONArray("costs");
        feeInfos = new ArrayList<>();
        if(array != null){
            for(int i = 0;i < array.length();i ++){
                feeInfos.add(new FeeInfo(array.optJSONObject(i)));
            }
        }

        JSONArray marks = object.optJSONArray("delivery_range");
        if(marks != null && marks.length() > 0){
            deliveryType = object.optInt("delivery_range_type");

            switch (deliveryType){
                case DELIVERY_TYPE_CIRCLE : {

                    JSONObject obj = marks.optJSONObject(0);
                    radius = obj.optDouble("radius");
                    center = new LatLng(obj.optDouble("y"), obj.optDouble("x"));
                }
                break;
                case DELIVERY_TYPE_POLYGON : {

                    polygonPoints = new ArrayList<>(marks.length());
                    for(int i = 0;i < marks.length();i ++){
                        JSONObject mark = marks.optJSONObject(i);
                        polygonPoints.add(new LatLng(mark.optDouble("y"), mark.optDouble("x")));
                    }
                }
                break;
            }
        }
    }

    public void setZiti_interval(String str){
        ziti_interval = str;
    }

    public void setAppointment_interval(String str){
        appointment_interval = str;
    }

    //获取最低配送价
    public String getMinPrice() {
        if(feeInfos != null && feeInfos.size() > 0){
            FeeInfo feeInfo = null;
            for(FeeInfo info : feeInfos){
                if(info.isInside()){
                    feeInfo = info;
                    break;
                }
            }
            return feeInfo == null ? "" : feeInfo.minPrice;
        }
        return "";
    }

    //获取配送费用
    public String getFee() {
        if(StringUtil.isEmpty(totalFee)){
            if(feeInfos != null && feeInfos.size() > 0){
                FeeInfo feeInfo = null;
                for(FeeInfo info : feeInfos){
                    if(info.isInside()){
                        feeInfo = info;
                        break;
                    }
                }
                return feeInfo == null ? "" : feeInfo.fee;
            }
        }else {
            return totalFee;
        }
        return "";
    }

    //当前时间是否在营业时间内容
    public Boolean isBusiness(int type) {
        return getBusinessStatus(type) == SHOP_BUSINESS_STATUS_NORMAL;
    }

    //当前时间是否在营业时间内容
    public Boolean isBusiness() {
        return getBusinessStatus() == SHOP_BUSINESS_STATUS_NORMAL;
    }

    public int getStatus() {
        if(status == SHOP_STATUS_NORMAL){
            return isBusiness() ? status : SHOP_STATUS_NON_BUSINESS;
        }else{
            return status;
        }
    }

    public void setStatus(int status) {
        this.status = status;
    }

    //营业时间格式化
    public String getFormatBusinessTime() {
        return String.format(Locale.getDefault(), "%s-%s", businessBeginDate.time, businessEndDate.time);
    }

    //是否可以加入购物车
    public boolean shopcartEnable() {
        return status != SHOP_STATUS_REST && status != SHOP_STATUS_CLOSE;
    }

    //当前营业状态
    public int getBusinessStatus() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(TimeUtils.getInstance().getTimeStamp());

        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        if(hour < businessBeginDate.hour){
            return SHOP_BUSINESS_STATUS_EARLIER;
        }

        if(hour > businessEndDate.hour){
            return SHOP_BUSINESS_STATUS_LATER;
        }

        if(hour == businessBeginDate.hour){
            int minute = calendar.get(Calendar.MINUTE);
            if(minute < businessBeginDate.minute){
                return SHOP_BUSINESS_STATUS_EARLIER;
            }
        }else if (hour == businessEndDate.hour){
            int minute = calendar.get(Calendar.MINUTE);
            if(minute > businessEndDate.minute){
                return SHOP_BUSINESS_STATUS_LATER;
            }
        }

        return SHOP_BUSINESS_STATUS_NORMAL;
    }

    //当前营业状态
    public int getBusinessStatus(int type) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(TimeUtils.getInstance().getTimeStamp());

        int hour = calendar.get(Calendar.HOUR_OF_DAY);

//        if (type == 1){
//            hour = hour+1;
//        }

        if(hour < businessBeginDate.hour){
            return SHOP_BUSINESS_STATUS_EARLIER;
        }

        if(hour > businessEndDate.hour){
            return SHOP_BUSINESS_STATUS_LATER;
        }

        if(hour == businessBeginDate.hour){
            int minute = calendar.get(Calendar.MINUTE);
            if(minute < businessBeginDate.minute){
                return SHOP_BUSINESS_STATUS_EARLIER;
            }
        }else if (hour == businessEndDate.hour){
            int minute = calendar.get(Calendar.MINUTE);
            if(minute > businessEndDate.minute){
                return SHOP_BUSINESS_STATUS_LATER;
            }
        }

        return SHOP_BUSINESS_STATUS_NORMAL;
    }

    //状态文字
    public String getStatusString() {
        switch (status) {
            case SHOP_STATUS_REST : {
                return "店铺休息中";
            }
            case SHOP_STATUS_CLOSE : {
                return "当前店铺已关闭";
            }
        }
        return "";
    }

    //是否在服务范围内
    public boolean isInside(LatLng point){

        if(point != null){
            switch (deliveryType){
                case DELIVERY_TYPE_CIRCLE : {
                   return AMapUtils.calculateLineDistance(point, center) <= radius;
                }
                case DELIVERY_TYPE_POLYGON : {
                    return isInside(polygonPoints, point);
                }
            }
        }

        return false;
    }

    //是否在服务范围内
    private boolean isInside(List<LatLng> points, LatLng point){

        if(points == null || points.size() < 3 || point == null){
            return false;
        }

        if(Double.isNaN(point.latitude) || Double.isNaN(point.longitude)){
            return false;
        }

        //获取x,y 的最大最小值
        LatLng p = points.get(0);
        double minX = p.latitude;
        double minY = p.longitude;

        double maxX = p.latitude;
        double maxY = p.longitude;

        for(int i = 1;i < points.size();i ++){
            LatLng p1 = points.get(i);
            if(p1.latitude > maxX){
                maxX = p1.latitude;
            }else if (p1.latitude < minX){
                minX = p1.latitude;
            }

            if(p1.longitude > maxY){
                maxY = p1.longitude;
            }else if (p1.longitude < minY){
                minY = p1.longitude;
            }
        }

        //超出 最小点和最大点 一定不在多边形范围内
        if(point.latitude < minX
                || point.latitude > maxX
                || point.longitude < minY
                || point.longitude > maxY){
            return false;
        }

        //从多边形外面任意一点 绘制一条连接要判断的点的线，如果与多边形交叉点数量为 奇数，则在多边形内
        LatLng point1 = new LatLng(minX - 1, minY - 1);
        int intersections = 0;
        for(int i = 0;i < points.size();i ++){
            LatLng p3 = points.get(i);
            LatLng p4;
            if(i == points.size() - 1){
                p4 = points.get(0);
            }else{
                p4 = points.get(i + 1);
            }

            if(areIntersecting(point1, point, p3, p4)){
                intersections ++;
            }
        }

        return intersections % 2 != 0;
    }

    //2条线是否交叉
    private boolean areIntersecting(LatLng point1, LatLng point2, LatLng point3, LatLng point4){

        double d1, d2;
        double a1, a2, b1, b2, c1, c2;

        //直线一般方程 所有直线都满足一般方程
        //https://baike.baidu.com/item/直线的一般式方程/11052424
        a1 = point2.longitude - point1.longitude;
        b1 = point1.latitude - point2.latitude;
        c1 = (point2.latitude * point1.longitude) - (point1.latitude * point2.longitude);

        //如果 d1 大于0时在线这边，小于0时在线的另一边，所有当 d1 d2 都大于0 或者 都小于0时 它们不交叉
        d1 = (a1 * point3.latitude) + (b1 * point3.longitude) + c1;
        d2 = (a1 * point4.latitude) + (b1 * point4.longitude) + c1;

        if (d1 > 0 && d2 > 0) return false;
        if (d1 < 0 && d2 < 0) return false;

        // The fact that vector 2 intersected the infinite line 1 above doesn't
        // mean it also intersects the vector 1. Vector 1 is only a subset of that
        // infinite line 1, so it may have intersected that line before the vector
        // started or after it ended. To know for sure, we have to repeat the
        // the same test the other way round. We start by calculating the
        // infinite line 2 in linear equation standard form.
        a2 = point4.longitude - point3.longitude;
        b2 = point3.latitude - point4.latitude;
        c2 = (point4.latitude * point3.longitude) - (point3.latitude * point4.longitude);

        d1 = (a2 * point1.latitude) + (b2 * point1.longitude) + c2;
        d2 = (a2 * point2.latitude) + (b2 * point2.longitude) + c2;

        if (d1 > 0 && d2 > 0) return false;
        if (d1 < 0 && d2 < 0) return false;

        //重叠或者相交一个点
        if ((a1 * b2) - (a2 * b1) == 0.0f) return false;

        return true;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.id);
        dest.writeString(this.name);
        dest.writeDouble(this.distance);
        dest.writeString(this.distanceString);
        dest.writeParcelable(this.businessBeginDate, flags);
        dest.writeParcelable(this.businessEndDate, flags);
        dest.writeInt(this.status);
        dest.writeInt(this.deliveryType);
        dest.writeTypedList(this.polygonPoints);
        dest.writeDouble(this.radius);
        dest.writeParcelable(this.center, flags);
        dest.writeParcelable(this.latLng, flags);
        dest.writeStringList(this.customerServicePhones);
        dest.writeTypedList(this.feeInfos);
        dest.writeString(this.ziti_interval);
        dest.writeString(this.appointment_interval);
    }

    protected ShopInfo(Parcel in) {
        this.id = in.readString();
        this.name = in.readString();
        this.distance = in.readDouble();
        this.distanceString = in.readString();
        this.businessBeginDate = in.readParcelable(TimeInfo.class.getClassLoader());
        this.businessEndDate = in.readParcelable(TimeInfo.class.getClassLoader());
        this.status = in.readInt();
        this.deliveryType = in.readInt();
        this.polygonPoints = in.createTypedArrayList(LatLng.CREATOR);
        this.radius = in.readDouble();
        this.center = in.readParcelable(LatLng.class.getClassLoader());
        this.latLng = in.readParcelable(LatLng.class.getClassLoader());
        this.customerServicePhones = in.createStringArrayList();
        this.feeInfos = in.createTypedArrayList(FeeInfo.CREATOR);
        this.ziti_interval = in.readString();
        this.appointment_interval = in.readString();
    }

    public static final Creator<ShopInfo> CREATOR = new Creator<ShopInfo>() {
        @Override
        public ShopInfo createFromParcel(Parcel source) {
            return new ShopInfo(source);
        }

        @Override
        public ShopInfo[] newArray(int size) {
            return new ShopInfo[size];
        }
    };
}
