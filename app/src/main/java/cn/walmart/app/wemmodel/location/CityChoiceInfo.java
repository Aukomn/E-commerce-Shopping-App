package cn.walmart.app.wemmodel.location;

import android.text.TextUtils;

//选择城市信息
public class CityChoiceInfo {

    //当前城市地址
    private final String cityName;

    //当前地址编码
    private final String cityCode;

    //数据只通过构造参数传入,防止空值
    public CityChoiceInfo(String cityName, String cityCode) {
        this.cityName = cityName;
        this.cityCode = cityCode;
        if (TextUtils.isEmpty(cityCode) || TextUtils.isEmpty(cityName))
            throw new RuntimeException("选择城市数据不能空");
    }

    public String getCityCode() {
        return cityCode;
    }

    public String getCityName() {
        return cityName;
    }


}
