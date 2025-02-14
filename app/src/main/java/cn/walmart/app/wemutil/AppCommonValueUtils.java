package cn.walmart.app.wemutil;

import static com.blankj.utilcode.util.SnackbarUtils.getView;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.LoginActivity;
import cn.walmart.app.wemother.login.fragment.LoginBaseActivity;
import cn.walmart.app.wemwidget.popup.PromptPopup;

/**
 * 项目公用资源获取工具类
 */
public class AppCommonValueUtils {
    /**
     * 获取多业态标签
     */
    public static int getResID(int type){
        int resId = -1 ;
        if(type == 1){
            resId = R.mipmap.wem_send_fast;
        }else if(type == 2){
            resId = R.mipmap.wem_send_half_day;
        }else if(type == 3){
            resId = R.mipmap.wem_send_whole_city;
        }else if(type == 4){
            resId = R.mipmap.wem_send_gloabl;
        }else if(type == 5){
            resId = R.mipmap.wem_send_wo;
        }
        return resId;
    }
    /**
     * 获取多业态标签
     */
    public static void setDeliveryLabel(ImageView imageView, int type) {
        imageView.setVisibility(View.VISIBLE);
        switch (type) {//1-极速达 2-准时达 3-全城配
            case 1:
                imageView.setImageResource(R.mipmap.wem_send_fast);
                break;
            case 2:
                imageView.setImageResource(R.mipmap.wem_send_half_day);
                break;
            case 3:
                imageView.setImageResource(R.mipmap.wem_send_whole_city);
                break;
            case 4:
                imageView.setImageResource(R.mipmap.wem_send_gloabl);
                break;
            case 5:
                imageView.setImageResource(R.mipmap.wem_send_wo);
                break;
            default:
                imageView.setImageResource(R.mipmap.wem_send_fast);
                break;
        }
    }
    /**
     * 获取多业态标签
     */
    public static void setDeliveryLabel(ImageView imageView, String type) {
        imageView.setVisibility(View.VISIBLE);
        switch (type) {//1-极速达 2-准时达 3-全城配
            case "极速达":
                imageView.setImageResource(R.mipmap.wem_send_fast);
                break;
            case "准时达":
                imageView.setImageResource(R.mipmap.wem_send_half_day);
                break;
            case "全城配":
                imageView.setImageResource(R.mipmap.wem_send_whole_city);
                break;
            case "全球配":
                imageView.setImageResource(R.mipmap.wem_send_gloabl);
                break;
            case "沃选购":
                imageView.setImageResource(R.mipmap.wem_send_wo);
                break;
        }
    }

    /**
     * 吊起拨打电话功能
     */
    public void doCallService(Activity activity, String phone) {
        final PromptPopup promptPopup = new PromptPopup(activity);
        promptPopup.setContent("是否拨打" + phone);
        promptPopup.setConfirmText("拨打");
        promptPopup.withConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                        .with(getView(), "权限被拒绝，请授权后使用")
                        .withOpenSettingsButton(R.string.str_opening)
                        .build();
                Dexter.withActivity(activity)
                        .withPermission(Manifest.permission.CALL_PHONE)
                        .withListener(new CompositePermissionListener(new BasePermissionListener() {
                            @Override
                            public void onPermissionGranted(PermissionGrantedResponse response) {
                                super.onPermissionGranted(response);
                                AppUtil.makeSafePhoneCall(activity, phone);
                            }
                        }, snackbarOnDeniedPermissionListener))
                        .check();
            }
        }, true);
        promptPopup.showPopupWindow();
    }
    /**
     *
     * salePriceWithTax 零售价含税
     * memberPrice 促销价
     * hermesPrice 会员价
     * 展示价格取值公式:min(salePriceWithTax,memberPrice,hermesPrice).
     * @return 最终价格
     */
    public static double getRealPirce(double salePriceWithTax,String memberPrice,String hermesPrice){
        LogUtils.d("计算价格","salePriceWithTax memberPrice hermesPrice:"+salePriceWithTax+","+memberPrice+","+hermesPrice);
        double memberPriceValue = -1;
        double hermesPriceValue = -1;
        double realPrice;
        if (!StringUtil.isEmpty(memberPrice)){
            memberPriceValue = Double.parseDouble(memberPrice);
        }
        if (!StringUtil.isEmpty(hermesPrice)){
            hermesPriceValue = Double.parseDouble(hermesPrice);
        }
        if(memberPriceValue == -1 && hermesPriceValue == -1){
            realPrice = salePriceWithTax;
        }else if(memberPriceValue == -1){
            realPrice = Math.min(salePriceWithTax,hermesPriceValue);
        }else if(hermesPriceValue == -1){
            realPrice = Math.min(salePriceWithTax,memberPriceValue);
        }else {
            realPrice = Math.min(salePriceWithTax, Math.min(hermesPriceValue, memberPriceValue));
        }
        LogUtils.d("计算价格","realPrice=="+realPrice);
        return realPrice;
    }


    public static void setTextPriceNoUnit(Context mContext,TextView tv, double price,int start,int end) {
        tv.setTypeface(OtfUtil.getBogleBold());
        if (price >= 0) {
            String pri = PriceUtils.zHuan2(price);
            //String pri = String.format(Locale.getDefault(), "%.2f", StringUtil.parseFloat(price));
            MySpannableString mySpan = new MySpannableString(mContext, pri);
            mySpan.size(start);
            if (pri.contains(".")){
                mySpan.first(pri.substring(pri.indexOf("."))).size(end);
            }
            tv.setText(mySpan);
        } else {
            tv.setText("");
        }
    }
    public static void setTextPrice(Context mContext,TextView tv, String price) {
        tv.setTypeface(OtfUtil.getBogleBold());
        if (price != null && !price.isEmpty()) {
            //String pri = String.format("%.2f", Float.valueOf(price));
            String pri = PriceUtils.zHuan2(Double.parseDouble(price));
            MySpannableString mySpan = new MySpannableString(mContext, "¥" + pri);
            if (pri.contains(".")){
                mySpan.first("¥").size(10).first(pri.substring(pri.indexOf("."))).size(12);
            }else {
                mySpan.first("¥").size(10);
            }
            tv.setText(mySpan);
            tv.setBackgroundResource(R.drawable.bg_fde9e7_r20);
        } else {
            tv.setText("");
            tv.setBackground(null);
        }
    }
    public static String getImageUrl(){
        String manufacturer = Build.MANUFACTURER;//魅族手机不支持avif
        if (!"meizu".equalsIgnoreCase(manufacturer) && android.os.Build.VERSION.SDK_INT >android.os.Build.VERSION_CODES.S){
            return "?eo-img.format=AVIF&eo-img.resize=w/";
        }else {
            return getImageWebpUrl();
        }
        //return"?eo-img.format=webp&eo-img.resize=w/";
    }
    public static String getImageWebpUrl(){
        return"?eo-img.format=webp&eo-img.resize=w/";
    }

    public static int getNearestEven(int value){
        if (value%2!=0){
            return value-1;
        }
        return value;

    }

    public static String getImageUrl(String url,int width){
        return url+getImageWebpUrl()+getNearestEven(width);
    }

    public static String smallWebpImageUrl(String url){
        return url+getImageWebpUrl()+300;
    }
    public static String middleWebpImageUrl(String url){
        return url+getImageWebpUrl()+600;
    }
    public static String smallImageUrl(String url){
        return url+getImageUrl()+300;
    }

    public static String middleImageUrl(String url){
        return url+getImageUrl()+600;
    }

    public static String bigImageUrl(String url){
        return url+getImageUrl()+1300;
    }

    public static String bigWebpImageUrl(String url){
        return url+getImageWebpUrl()+1300;
    }

    public static boolean userIsLoginClick(){
        boolean isLogin = AccountHelper.getInstance().isLogin();
        if (isLogin){
            return true;
        }else {
            // 暂时使用 Activity 跳转（Fragment）
            final Activity activity = App.getInstance().getTopActivity();
            //防止连点两次登录
            if (activity instanceof LoginBaseActivity) {
                return false;
            }
            if (activity != null) {
                activity.startActivity(new Intent(activity, LoginActivity.class));
            }
            return false;
        }
    }

}
