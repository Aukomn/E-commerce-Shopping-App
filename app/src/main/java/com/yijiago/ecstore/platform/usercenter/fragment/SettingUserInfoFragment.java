package com.yijiago.ecstore.platform.usercenter.fragment;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.bigkoo.pickerview.builder.OptionsPickerBuilder;
import com.bigkoo.pickerview.builder.TimePickerBuilder;
import com.bigkoo.pickerview.listener.OnOptionsSelectListener;
import com.bigkoo.pickerview.listener.OnTimeSelectListener;
import com.bigkoo.pickerview.view.OptionsPickerView;
import com.bigkoo.pickerview.view.TimePickerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.bumptech.glide.request.RequestOptions;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.login.fragment.ForgotPasswordCodeFragment;
import com.yijiago.ecstore.login.fragment.LoginBaseActivity;
import com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting.PaymentSettingsFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.JsonFileReader;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.SeaEditText;
import com.yijiago.ecstore.widget.StateButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import butterknife.OnTextChanged;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/24 0:53
 * @description : 设置 - 用户信息
 */
public class SettingUserInfoFragment extends BaseFragment implements View.OnClickListener {

    @BindView(R.id.et_cm_name)
    SeaEditText et_cm_name;
    @BindView(R.id.tv_sex)
    TextView tv_sex;
    @BindView(R.id.tv_birthday)
    TextView tv_birthday;
    @BindView(R.id.tv_address)
    TextView tv_address;
    @BindView(R.id.btn_commit)
    StateButton mActionBtn;

    //  省份
    ArrayList<String> provinceBeanList = new ArrayList<>();
    //  城市
    ArrayList<String> cities;
    ArrayList<List<String>> cityList = new ArrayList<>();
    //  区/县
    ArrayList<String> district;
    ArrayList<List<String>> districts;
    ArrayList<List<List<String>>> districtList = new ArrayList<>();
    private String selectCity;

    @Override
    protected int getLayoutId() {
        return R.layout.setting_user_info_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();

    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        // 查询信息
        getUserInfo();
    }

    @SuppressLint("CheckResult")
    private void getUserInfo() {
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getUserInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(account -> {
                    bindAccountInfo(account);
                }, throwable -> {

                });
    }

    public void bindAccountInfo(UserInfoBean userInfoBean) {
        if (!TextUtils.isEmpty(userInfoBean.getData().getUserInfo().getRealName())) {
            et_cm_name.setText(userInfoBean.getData().getUserInfo().getRealName());
        }
        // 性别
        int sex = userInfoBean.getData().getUserInfo().getSex();
        if (sex == 0 || sex == 1) {
            tv_sex.setText(sex == 0 ? "男" : "女");
        }
        // 出生年月
        long birthday = userInfoBean.getData().getUserInfo().getBirthday();
        if (birthday != 0) {
            tv_birthday.setText(DateUtil.formatTime2(birthday, DateUtil.DateFormatYMd));
        }
        if (!TextUtils.isEmpty(userInfoBean.getData().getUserInfo().getUserAddress())) {
            tv_address.setText(userInfoBean.getData().getUserInfo().getUserAddress());
        }
    }

    private void saveUserInfo() {
        String sex = tv_sex.getText().toString();
        int cmsex = "男".equals(sex) ? 0 : 1;
        String cmname = et_cm_name.getText().toString();
        String cmlunar = tv_birthday.getText().toString();
        String area = tv_address.getText().toString();
        RetrofitClient.getInstance()
                .getNewApiService()
                .updateInfoBase(cmsex,cmname,cmlunar,area)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    showToast("设置成功");
                    pop();
                }, throwable -> {
                });
    }

    @OnClick({R.id.iv_goback, R.id.ly_sex, R.id.ly_birthday, R.id.ly_address, R.id.btn_commit})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.ly_sex:
                sexChoice();
                break;
            case R.id.ly_birthday:
                birthdayChoice();
                break;
            case R.id.ly_address:
                addressChoice();
                break;
            case R.id.btn_commit:
                saveUserInfo();
                break;
        }
    }

    @OnTextChanged({R.id.et_cm_name, R.id.tv_sex, R.id.tv_birthday, R.id.tv_address})
    void onNameTextChanged(CharSequence s, int start, int before, int count) {
        verifyInput();
    }

    private void verifyInput() {
        final String name = et_cm_name.getText().toString().trim();
        final String sex = tv_sex.getText().toString().trim();
        final String address = tv_address.getText().toString().trim();
        final String birthday = tv_birthday.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            mActionBtn.setEnabled(false);
            return;
        }

        if (TextUtils.isEmpty(sex)) {
            mActionBtn.setEnabled(false);
            return;
        }

        if (TextUtils.isEmpty(address)) {
            mActionBtn.setEnabled(false);
            return;
        }

        if (TextUtils.isEmpty(birthday)) {
            mActionBtn.setEnabled(false);
            return;
        }

        mActionBtn.setEnabled(true);
    }

    private void addressChoice() {
//  获取json数据
        String province_data_json = JsonFileReader.getJson(getContext(), "province.json");
        //  解析json数据
        parseJson(province_data_json);

        OptionsPickerView pvOptions = new OptionsPickerBuilder(getContext(), new OnOptionsSelectListener() {
            @Override
            public void onOptionsSelect(int options1, int option2, int options3, View v) {
                //返回的分别是三个级别的选中位置
                String city = provinceBeanList.get(options1);
                String address;
                //  如果是直辖市或者特别行政区只设置市和区/县
                if ("北京市".equals(city) || "上海市".equals(city) || "天津市".equals(city) || "重庆市".equals(city) || "澳门".equals(city) || "香港".equals(city)) {
                    address = provinceBeanList.get(options1)
                            + " " + districtList.get(options1).get(option2).get(options3);
                    selectCity = provinceBeanList.get(options1)
                            + "-" + districtList.get(options1).get(option2).get(options3);
                } else {
                    address = provinceBeanList.get(options1)
                            + " " + cityList.get(options1).get(option2)
                            + " " + districtList.get(options1).get(option2).get(options3);
                    selectCity = provinceBeanList.get(options1)
                            + "-" + cityList.get(options1).get(option2)
                            + "-" + districtList.get(options1).get(option2).get(options3);
                }
                tv_address.setText(address);
            }
        }).build();
        //  设置三级联动效果
        pvOptions.setPicker(provinceBeanList, cityList, districtList);
        pvOptions.setTitleText("选择城市");
        pvOptions.show();
    }

    public void parseJson(String str) {
        try {
            //  获取json中的数组
            JSONArray jsonArray = new JSONArray(str);
            //  遍历数据组
            for (int i = 0; i < jsonArray.length(); i++) {
                //  获取省份的对象
                JSONObject provinceObject = jsonArray.optJSONObject(i);
                //  获取省份名称放入集合
                String provinceName = provinceObject.getString("name");
                provinceBeanList.add(provinceName);
                //  获取城市数组
                JSONArray cityArray = provinceObject.optJSONArray("city");
                cities = new ArrayList<>();//   声明存放城市的集合
                districts = new ArrayList<>();//声明存放区县集合的集合
                //  遍历城市数组
                for (int j = 0; j < cityArray.length(); j++) {
                    //  获取城市对象
                    JSONObject cityObject = cityArray.optJSONObject(j);
                    //  将城市放入集合
                    String cityName = cityObject.optString("name");
                    cities.add(cityName);
                    district = new ArrayList<>();// 声明存放区县的集合
                    //  获取区县的数组
                    JSONArray areaArray = cityObject.optJSONArray("area");
                    //  遍历区县数组，获取到区县名称并放入集合
                    for (int k = 0; k < areaArray.length(); k++) {
                        String areaName = areaArray.getString(k);
                        district.add(areaName);
                    }
                    //  将区县的集合放入集合
                    districts.add(district);
                }
                //  将存放区县集合的集合放入集合
                districtList.add(districts);
                //  将存放城市的集合放入集合
                cityList.add(cities);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void sexChoice() {
        final List<String> listData = getData();
        OptionsPickerView pvOptions = new OptionsPickerBuilder(getContext(), new OnOptionsSelectListener() {
            @Override
            public void onOptionsSelect(int options1, int option2, int options3, View v) {
                tv_sex.setText(listData.get(options1));
                tv_sex.setCompoundDrawables(null, null, null, null);
            }
        })
                .setTitleText("设置性别")//标题文字
                .setTitleSize(17)//标题文字大小
                .setTitleColor(Color.BLACK)//标题文字颜色
                .setSubCalSize(13)//确定和取消文字大小
                .setCancelText("X")//取消按钮文字
                .setCancelColor(Color.BLACK)//取消按钮文字颜色
                .setSubmitColor(Color.RED)//确定按钮文字颜色
                .build();
        pvOptions.setPicker(listData);
        pvOptions.show();
    }

    private List<String> getData() {
        List<String> list = new ArrayList<>();
        list.add("男");
        list.add("女");
        return list;
    }

    private void birthdayChoice() {
        int y = 0, m = 0, d = 0;
        if (tv_birthday.getText().toString().contains("-")) {
            String[] split = tv_birthday.getText().toString().split("-");
            if (split.length >= 3) {
                y = Integer.parseInt(split[0]);
                m = Integer.parseInt(split[1]);
                d = Integer.parseInt(split[2]);
            }
        }
        Calendar selectedDate = Calendar.getInstance();
        if (y != 0 && m != 0 && d != 0) {
            selectedDate.set(y, m - 1, d);
        } else {
            selectedDate.set(2018, 2, 3);
        }
        Calendar startDate = Calendar.getInstance();
        startDate.set(1949, 0, 1);
        Calendar endDate = Calendar.getInstance();
        endDate.set(endDate.get(Calendar.YEAR), endDate.get(Calendar.MONTH), endDate.get(Calendar.DAY_OF_MONTH));
        TimePickerView pvTime = new TimePickerBuilder(getContext(), new OnTimeSelectListener() {
            @Override
            public void onTimeSelect(Date date, View v) {
                tv_birthday.setText(getTime(date));
            }
        })
                .setTitleText("出生年月")//标题文字
                .setTitleSize(17)//标题文字大小
                .setTitleColor(Color.BLACK)//标题文字颜色
                .setSubCalSize(13)//确定和取消文字大小
                .setCancelText("X")//取消按钮文字
                .setCancelColor(Color.BLACK)//取消按钮文字颜色
                .setSubmitColor(Color.RED)//确定按钮文字颜色
                .setRangDate(startDate, endDate)//起始终止年月日设定
                .setDate(selectedDate)// 如果不设置的话，默认是系统时间*/
                .build();
        pvTime.show();
    }

    private String getTime(Date date) {//可根据需要自行截取数据显示
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        return format.format(date);
    }

}
