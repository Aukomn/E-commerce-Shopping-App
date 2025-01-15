package cn.walmart.app.wemmodel;

import org.json.JSONObject;

public class JsRO {

    public static final String TYPE_PAYMENT = "pay";
    public static final String TYPE_BROWSER = "browser";
    public static final String TYPE_BACK = "goback";
    public static final String TYPE_HIDE = "title";
    public static final String TYPE_GO_MY_COUPON= "goMyCoupon";
    public static final String TYPE_CASH_COUPON= "cashCouponRecharge";
    public static final String TYPE_GO_DETAILS= "goDetails";
    public static final String TYPE_GO_CATEGORY= "goClassification";
    public static final String TYPE_PHONE_INFO= "phoneInfo";
    public static final String TYPE_ENTRY_TERMS= "entryTerms";

    public static final String TYPE_MEMBER_CODE= "memberCode";

    public static final String TYPE_SHARE_FRIEND= "shareFriend";
    public static final String TYPE_DOWNLOAD_IMAGE= "downLoadImage";
    public static final String TYPE_SHARE_LINK= "shareLink";
    public static final String TYPE_GET_LOCATION= "getlocation";
    public static final String TYPE_GET_UT= "getut";
    public static final String TYPE_PROTOCOL_POP= "protocolPop";
    public static final String TYPE_GET_STOREIDSANDUT= "storeIdsAndut";
    public static final String TYPE_GET_ACTIONRESULT= "actionResult";
    public static final String TYPE_GET_SAVEPOSTERIMAGE= "savePosterImage";
    public static final String TYPE_GO_PROMOTIONLIST= "goPromotionList";
    public static final String TYPE_SEND_ACTIVITYINFO= "sendActivityInfo";

    private String type;
    private String data;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public JSONObject getData() {
        try {
            return new JSONObject(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new JSONObject();
    }

    public void setData(String data) {
        this.data = data;
    }

}
