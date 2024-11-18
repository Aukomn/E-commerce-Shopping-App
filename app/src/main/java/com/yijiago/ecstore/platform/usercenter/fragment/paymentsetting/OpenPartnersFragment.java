package com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.services.geocoder.GeocodeAddress;
import com.amap.api.services.geocoder.GeocodeQuery;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.GeocodeSearch;
import com.amap.api.services.geocoder.RegeocodeResult;
import com.bigkoo.pickerview.builder.OptionsPickerBuilder;
import com.bigkoo.pickerview.listener.OnOptionsSelectListener;
import com.bigkoo.pickerview.view.OptionsPickerView;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.order.platform.bean2.PayGatewayListBean;
import com.yijiago.ecstore.pay.bean.PromotionMsgBean;
import com.yijiago.ecstore.pay.model.PayGatewayInfo;
import com.yijiago.ecstore.popup.PartnersPayPopup;
import com.yijiago.ecstore.popup.RechargePopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.JsonFileReader;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @description : 申请合伙人
 */
public class OpenPartnersFragment extends BaseFragment {

    @BindView(R.id.recycler_explain_1)
    RecyclerView recycler_explain_1;

    @BindView(R.id.recycler_explain_2)
    RecyclerView recycler_explain_2;

    @BindView(R.id.recycler_explain_3)
    RecyclerView recycler_explain_3;

    @BindView(R.id.et_phone)
    EditText et_phone;

    @BindView(R.id.et_address)
    TextView et_address;

    List<String> stringList1 = new ArrayList<>();
    List<String> stringList2 = new ArrayList<>();
    List<String> stringList3 = new ArrayList<>();

    //  省份
    ArrayList<String> provinceBeanList = new ArrayList<>();
    //  城市
    ArrayList<String> cities;
    ArrayList<List<String>> cityList = new ArrayList<>();
    //  区/县
    ArrayList<String> district;
    ArrayList<List<String>> districts;
    ArrayList<List<List<String>>> districtList = new ArrayList<>();

    String mMobile;

    @Override
    protected int getLayoutId() {
        return R.layout.open_partners_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_4589f5)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        stringList1.add("用户注册登陆沃尔玛即成为团长（用户即团长）。团长是将联盛团商品信息，通过社交网络等各种推广形式，传播到有效范围内，帮助实现商品的销售，从而赚取佣金的商品推广者。");
        stringList2.add("享受“自购省、分享赚”权益，即团长自购可享受自购佣金，分享推广可享推广佣金，单单自购单单省，单单分享单单赚。");
        stringList3.add("团长以自主的方式向平台申请，通过平台审核即可成为城市合伙人。城市合伙人是接受沃尔玛体系管理，利用城市合伙人专属推广注册链接发展专属团长，通过专属团长的发展及管理，推进团长订单销售及分享产品宣传，扩大团长销售规模，行使沃尔玛团长发展和管理的权限，共享奖金的平台城市合伙人。城市合伙人可分为个人城市合伙人和企业城市合伙人。");
        recycler_explain_1.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        recycler_explain_1.setAdapter(new ExplainListItemAdapter1(stringList1));
        recycler_explain_2.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        recycler_explain_2.setAdapter(new ExplainListItemAdapter1(stringList2));
        recycler_explain_3.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        recycler_explain_3.setAdapter(new ExplainListItemAdapter1(stringList3));

        mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        et_phone.setText(mMobile);

    }

    public class ExplainListItemAdapter1 extends BaseQuickAdapter<String, BaseViewHolderExt> {
        int interestsIndex = 1;
        public ExplainListItemAdapter1(@Nullable List<String> data) {
            super(R.layout.vip_interests_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {
            helper.setText(R.id.num, interestsIndex + ".")
                    .setGone(R.id.num,false)
                    .setText(R.id.interests_text, item);
            TextView interests_text = helper.getView(R.id.interests_text);
            TextView num = helper.getView(R.id.num);
            interests_text.setTextSize(14);
            num.setTextSize(14);
            interestsIndex++;
        }
    }

    @OnClick({R.id.iv_goback, R.id.et_address, R.id.withdrawal_button})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.et_address:
                addressChoice();
                break;
            case R.id.withdrawal_button:
                if(StringUtil.isEmpty(et_address.getText())){
                    showToast("请先选择当前地区！");
                    return;
                }
                //applyCityPartner();
                showRechargePopupNew();
                break;
        }
    }

    private void showRechargePopupNew() {
        DialogUtil.showYJGLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fpsc");
        options.put("orderCode", "");
        options.put("businessType", 2);
        options.put("platformId", 0);

        RetrofitClient.getInstance().getNewApiService()
                .getPayGatewayRechargeNew(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(paymentChannelVOList -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    final PartnersPayPopup rechargePopup = new PartnersPayPopup(getActivity(),this);
                    rechargePopup.setPaymentChannelVOList(PayGatewayInfo.getInstance().getPayGatewayListPartners(paymentChannelVOList));
                    rechargePopup.setOnRechargeListener(() -> {
                        //充值成功，申请合伙人
                        applyCityPartner();
                        if (rechargePopup != null && rechargePopup.isShowing()) {
                            rechargePopup.dismiss();
                        }
                    });
                    if (!rechargePopup.isShowing()) {
                        //显示窗口 设置layout在PopupWindow中显示的位置
                        rechargePopup.showAtLocation(et_phone, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
                    }

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    public void applyCityPartner(){
        showLoading();
        Map<String, Object> options = new HashMap<>();
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        options.put("captainId", tuanZhangId);
        options.put("partnerMobile", mMobile);
        options.put("regionCode", selectCode);
        options.put("regionCodeStr", selectCity);
        RetrofitClient.getInstance().getNewApiService()
                .applyCityPartner(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if(result.getSuccess()){
                        startWithPop(OpenPartnersProcessFragment.getInstance("0", result.getData()));
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    private String selectCity;
    private String selectCode;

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
                et_address.setText(address);
                getLatlon(address);
            }
        }).build();
        //  设置三级联动效果
        pvOptions.setPicker(provinceBeanList, cityList, districtList);
        pvOptions.setTitleText("选择城市");
        pvOptions.show();
    }

    //  解析json填充集合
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

    private void getLatlon(String cityName){
        GeocodeSearch geocodeSearch=new GeocodeSearch(getContext());
        geocodeSearch.setOnGeocodeSearchListener(new GeocodeSearch.OnGeocodeSearchListener() {
            @Override
            public void onRegeocodeSearched(RegeocodeResult regeocodeResult, int i) {

            }

            @Override
            public void onGeocodeSearched(GeocodeResult geocodeResult, int i) {

                if (i==1000){
                    if (geocodeResult!=null && geocodeResult.getGeocodeAddressList()!=null &&
                            geocodeResult.getGeocodeAddressList().size()>0){
                        GeocodeAddress geocodeAddress = geocodeResult.getGeocodeAddressList().get(0);
                        String adcode= geocodeAddress.getAdcode();//区域编码
                        selectCode = adcode;
                        Log.e("地理编码", geocodeAddress.getAdcode()+"");

                    }
                }
            }
        });
        GeocodeQuery geocodeQuery=new GeocodeQuery(cityName.trim(),"29");
        geocodeSearch.getFromLocationNameAsyn(geocodeQuery);

    }

}
