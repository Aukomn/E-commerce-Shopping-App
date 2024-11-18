package com.yijiago.ecstore.service.shopdetails.bean;

import android.text.TextUtils;

import com.yijiago.ecstore.coupon.bean.CouponItemBean;

import java.util.ArrayList;
import java.util.List;

/**
 * 作者：张海清
 * 店铺页支付优惠券
 */
public class StorePayCouponBean {
    /**
     * code : 0
     * message : 操作成功
     * errMsg : null
     * data : {"listObj":[{"couponThemeId":"uu77br2M5YTJzwPZINVoWGdbVRyfyv44DoPxEDdck_rZd7rJllbSD2CE-DRJvQ8XF_1nyDedHjyiPVqLWpsPdMXpcziwcEFrTtVu0nEih3_7cAqshk5lltB71FmF26PY9cA3gZKup89DT23VHajiU0DElb5neE9bcgmYEY0NcaE=","themeTitle":"满100减10 面值50","effdateCalcMethod":2,"startTimeConfig":null,"endTimeConfig":null,"startTime":1624503600000,"endTime":1627660800000,"effDays":30,"couponDiscountType":0,"couponAmount":50,"couponDiscount":null,"couponValue":50,"individualLimit":5,"useLimit":100,"totalLimit":100,"drawedCoupons":13,"overFlg":0,"userOverFlg":0,"useUpLimit":null,"couponUnit":"元","realCouponThemeId":2106240000000622,"receiveStatus":1,"merchantId":null,"themeType":0,"themeDesc":"全平台商家均可使用，面值50元，每满100元可用10元","userDayOverFlg":null,"merchantIds":null,"couponDeductionType":0,"useRule":"满100减50","isStarted":null,"releaseChannels":[],"weekDay":"[0,1,2,3,4,5,6]","timeSlot":"['00:00-23:59']","fTypeId":null,"hasLast":1,"hasUniversal":0,"hasRandom":0,"couponThreshold":"满100.00元可用","eventId":null,"storeNames":null},{"couponThemeId":"M5-XFgxySjVzMlUHHxErLk3wNM0uCpDeaBb1Nu9mUorQQ7j58vDlkisio0DmWQMCilDwz5f1TbyXdfnQQ4-xp3MCzUPN8GCSogAc8fa9G__97XxphRhkXgzgJLMct8YoIif4pU4oEyqG7HpcgBGEvZK42Eq7b3Uz1gC8MEnHmpE=","themeTitle":"满100减10","effdateCalcMethod":1,"startTimeConfig":1624503600000,"endTimeConfig":1627660800000,"startTime":1624503600000,"endTime":1627660800000,"effDays":null,"couponDiscountType":0,"couponAmount":10,"couponDiscount":null,"couponValue":10,"individualLimit":3,"useLimit":100,"totalLimit":100,"drawedCoupons":5,"overFlg":0,"userOverFlg":0,"useUpLimit":null,"couponUnit":"元","realCouponThemeId":2106240000000376,"receiveStatus":1,"merchantId":null,"themeType":0,"themeDesc":"适用于LH开头的所有商家","userDayOverFlg":null,"merchantIds":null,"couponDeductionType":0,"useRule":"满100减10","isStarted":1,"releaseChannels":[],"weekDay":"[0,1,2,3,4,5,6]","timeSlot":"['00:00-23:59']","fTypeId":null,"hasLast":0,"hasUniversal":0,"hasRandom":0,"couponThreshold":"满100.00元可用","eventId":null,"storeNames":null},{"couponThemeId":"pcY6CFsoCbY17LA6W8rN-TjAtLyrY1byCaVv_iu9KAWNyXPBGNbOFoGvPwrv-xE8CfeTzw-ZYnJZTlAjoNqEBZqu-a47K3zdWpt7GnOqvKsPTJ2NXTHdcZNjkS0Ff0za6OyTCOaNGIpkyzeQWnAEnBCdxbr8-03SoC1lYU_z3vE=","themeTitle":"7元优惠券","effdateCalcMethod":1,"startTimeConfig":1624964820000,"endTimeConfig":1625846400000,"startTime":1624964820000,"endTime":1625846400000,"effDays":null,"couponDiscountType":0,"couponAmount":7,"couponDiscount":null,"couponValue":7,"individualLimit":100,"useLimit":21,"totalLimit":100,"drawedCoupons":4,"overFlg":0,"userOverFlg":0,"useUpLimit":null,"couponUnit":"元","realCouponThemeId":2106290000012317,"receiveStatus":1,"merchantId":null,"themeType":0,"themeDesc":"满21元减7元，全场可用","userDayOverFlg":null,"merchantIds":null,"couponDeductionType":0,"useRule":"满21减7","isStarted":1,"releaseChannels":[],"weekDay":"[0,1,2,3,4,5,6]","timeSlot":"['00:00-23:59']","fTypeId":null,"hasLast":0,"hasUniversal":0,"hasRandom":0,"couponThreshold":"满21.00元可用","eventId":null,"storeNames":null}],"total":3}
     * stackTrace : null
     */

    private String code;
    private String message;
    private Object errMsg;
    private DataBean data;
    private Object stackTrace;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getErrMsg() {
        return errMsg;
    }

    public void setErrMsg(Object errMsg) {
        this.errMsg = errMsg;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public Object getStackTrace() {
        return stackTrace;
    }

    public void setStackTrace(Object stackTrace) {
        this.stackTrace = stackTrace;
    }

    public static class DataBean {
        /**
         * listObj : [{"couponThemeId":"uu77br2M5YTJzwPZINVoWGdbVRyfyv44DoPxEDdck_rZd7rJllbSD2CE-DRJvQ8XF_1nyDedHjyiPVqLWpsPdMXpcziwcEFrTtVu0nEih3_7cAqshk5lltB71FmF26PY9cA3gZKup89DT23VHajiU0DElb5neE9bcgmYEY0NcaE=","themeTitle":"满100减10 面值50","effdateCalcMethod":2,"startTimeConfig":null,"endTimeConfig":null,"startTime":1624503600000,"endTime":1627660800000,"effDays":30,"couponDiscountType":0,"couponAmount":50,"couponDiscount":null,"couponValue":50,"individualLimit":5,"useLimit":100,"totalLimit":100,"drawedCoupons":13,"overFlg":0,"userOverFlg":0,"useUpLimit":null,"couponUnit":"元","realCouponThemeId":2106240000000622,"receiveStatus":1,"merchantId":null,"themeType":0,"themeDesc":"全平台商家均可使用，面值50元，每满100元可用10元","userDayOverFlg":null,"merchantIds":null,"couponDeductionType":0,"useRule":"满100减50","isStarted":null,"releaseChannels":[],"weekDay":"[0,1,2,3,4,5,6]","timeSlot":"['00:00-23:59']","fTypeId":null,"hasLast":1,"hasUniversal":0,"hasRandom":0,"couponThreshold":"满100.00元可用","eventId":null,"storeNames":null},{"couponThemeId":"M5-XFgxySjVzMlUHHxErLk3wNM0uCpDeaBb1Nu9mUorQQ7j58vDlkisio0DmWQMCilDwz5f1TbyXdfnQQ4-xp3MCzUPN8GCSogAc8fa9G__97XxphRhkXgzgJLMct8YoIif4pU4oEyqG7HpcgBGEvZK42Eq7b3Uz1gC8MEnHmpE=","themeTitle":"满100减10","effdateCalcMethod":1,"startTimeConfig":1624503600000,"endTimeConfig":1627660800000,"startTime":1624503600000,"endTime":1627660800000,"effDays":null,"couponDiscountType":0,"couponAmount":10,"couponDiscount":null,"couponValue":10,"individualLimit":3,"useLimit":100,"totalLimit":100,"drawedCoupons":5,"overFlg":0,"userOverFlg":0,"useUpLimit":null,"couponUnit":"元","realCouponThemeId":2106240000000376,"receiveStatus":1,"merchantId":null,"themeType":0,"themeDesc":"适用于LH开头的所有商家","userDayOverFlg":null,"merchantIds":null,"couponDeductionType":0,"useRule":"满100减10","isStarted":1,"releaseChannels":[],"weekDay":"[0,1,2,3,4,5,6]","timeSlot":"['00:00-23:59']","fTypeId":null,"hasLast":0,"hasUniversal":0,"hasRandom":0,"couponThreshold":"满100.00元可用","eventId":null,"storeNames":null},{"couponThemeId":"pcY6CFsoCbY17LA6W8rN-TjAtLyrY1byCaVv_iu9KAWNyXPBGNbOFoGvPwrv-xE8CfeTzw-ZYnJZTlAjoNqEBZqu-a47K3zdWpt7GnOqvKsPTJ2NXTHdcZNjkS0Ff0za6OyTCOaNGIpkyzeQWnAEnBCdxbr8-03SoC1lYU_z3vE=","themeTitle":"7元优惠券","effdateCalcMethod":1,"startTimeConfig":1624964820000,"endTimeConfig":1625846400000,"startTime":1624964820000,"endTime":1625846400000,"effDays":null,"couponDiscountType":0,"couponAmount":7,"couponDiscount":null,"couponValue":7,"individualLimit":100,"useLimit":21,"totalLimit":100,"drawedCoupons":4,"overFlg":0,"userOverFlg":0,"useUpLimit":null,"couponUnit":"元","realCouponThemeId":2106290000012317,"receiveStatus":1,"merchantId":null,"themeType":0,"themeDesc":"满21元减7元，全场可用","userDayOverFlg":null,"merchantIds":null,"couponDeductionType":0,"useRule":"满21减7","isStarted":1,"releaseChannels":[],"weekDay":"[0,1,2,3,4,5,6]","timeSlot":"['00:00-23:59']","fTypeId":null,"hasLast":0,"hasUniversal":0,"hasRandom":0,"couponThreshold":"满21.00元可用","eventId":null,"storeNames":null}]
         * total : 3
         */

        private int total;
        private ArrayList<CouponItemBean> listObj;

        public int getTotal() {
            return total;
        }

        public void setTotal(int total) {
            this.total = total;
        }

        public ArrayList<CouponItemBean> getListObj() {
            return listObj;
        }

        public void setListObj(ArrayList<CouponItemBean> listObj) {
            this.listObj = listObj;
        }

    }
}
