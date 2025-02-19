package cn.walmart.app.wemother.address.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.core.PoiItem;
import com.amap.api.services.poisearch.PoiResult;
import com.amap.api.services.poisearch.PoiSearch;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemhome.bean.StoreIdTypeBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.location.CurrentAddressInfo;
import cn.walmart.app.wemmodel.location.LocationAddressInfo;
import cn.walmart.app.wemorder.order.o2ohome.model.LocationNameBean;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemother.address.dialog.DiyAddressTagDialog;
import cn.walmart.app.wemother.address.model.AddressInfo;
import cn.walmart.app.wemother.address.model.AddressListItem;
import cn.walmart.app.wemother.address.model.AutoAddressBean;
import cn.walmart.app.wemother.address.model.PoiInfo;
import cn.walmart.app.wemother.address.viewmodel.AddressViewModel;
import cn.walmart.app.wemother.address.widget.ZpPhoneEditText;
import cn.walmart.app.wemutil.FastClickUtils;
import cn.walmart.app.wemutil.RSAEncryption;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.SeaEditText;
import cn.walmart.app.wemwidget.StateButton;
import cn.walmart.app.wemwidget.popup.ListPopup;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/10 11:48
 * @description : 收货地址管理 - 地址编辑
 */
@SuppressLint("CheckResult")
public class AddressEditFragment extends BaseFragment {

//    public static final int REQUEST_CODE_READ_CONTRACT = 10;

    //要编辑的地址信息
    public static final String EDIT_ADDRESS_INFO = "com.yijiago.EDIT_ADDRESS_INFO";
    public static final String IS_SAVE_LOCATION = "com.yijiago.IS_SAVE_LOCATION";
    public static final String IS_DELETE_CURRENT_LOCATION = "com.yijiago.IS_DELETE_CURRENT_LOCATION";
    //店铺id
    public static final String SHOP_ID = "shopId";
    public static final String IS_CHECKOUT = "isCheckout";
    private static final String DIY_NAME = "自定义";
    String shopId;

    @BindView(R.id.tv_title)
    TextView mTitleTV;
    @BindView(R.id.consignee)
    SeaEditText mNicknameET;
    @BindView(R.id.mobile)
    ZpPhoneEditText mMobileET;
    @BindView(R.id.address_location)
    RelativeLayout addressLocation;
    @BindView(R.id.ll_tips)
    LinearLayout ll_tips;
    @BindView(R.id.number)
    SeaEditText mAddressDetailET;
    @BindView(R.id.save_btn)
    StateButton mActionBtn;
    @BindView(R.id.delete_btn)
    StateButton delete_btn;
    //男
    @BindView(R.id.male)
    TextView mMaleTextView;
    //女
    @BindView(R.id.female)
    TextView mFemaleTextView;
    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;
    @BindView(R.id.et_address_title)
    EditText et_address_title;
    /**
     * 极速达提示语
     */
    @BindView(R.id.tv_delivery_tip)
    TextView tv_delivery_tip;

    //要编辑的地址信息，空表示新建地址
    private AddressInfo mAddressInfo;
    //地址搜索api
    private PoiSearch mPoiSearch;

    private int sexInt = 1;
    private AutoAddressBean mAutoAddressBean;
    /**
     * 标签值
     */
    private String labelLocation;
    /**
     * 是否保存当前的地址定位到全局定位
     */
    private boolean isSaveLocation;

    List<LocationNameBean> locationTags = new ArrayList<>();
    private RecyclerView locationRecyclerView;
    private AddressViewModel mAddressViewModel;
    private AddressInfo resultInfo;
    private ListPopup nameListPopup;
    private ListPopup locationPopup;
    /**
     * 是否可删除地址
     */
    private boolean isCheckout;

    public static AddressEditFragment newInstance(@Nullable AddressInfo addressInfo) {
        return newInstance(addressInfo, false);
    }

    public static AddressEditFragment newInstance(@Nullable AddressInfo addressInfo, boolean isCheckout) {
        final Bundle bundle = new Bundle();
        bundle.putParcelable(EDIT_ADDRESS_INFO, addressInfo);
        bundle.putBoolean(IS_CHECKOUT, isCheckout);

        AddressEditFragment YJGAddressEditFragment = new AddressEditFragment();
        YJGAddressEditFragment.setArguments(bundle);

        return YJGAddressEditFragment;
    }

//    public static AddressEditFragment newInstance(@Nullable AddressInfo addressInfo, boolean isSaveLocation) {
//        final Bundle bundle = new Bundle();
//        bundle.putParcelable(EDIT_ADDRESS_INFO, addressInfo);
//        bundle.putBoolean(IS_SAVE_LOCATION, isSaveLocation);
//
//        AddressEditFragment YJGAddressEditFragment = new AddressEditFragment();
//        YJGAddressEditFragment.setArguments(bundle);
//
//        return YJGAddressEditFragment;
//    }

    public static AddressEditFragment newInstance(String shopId, boolean isCheckout) {
        final Bundle bundle = new Bundle();
        bundle.putString(SHOP_ID, shopId);
        bundle.putBoolean(IS_CHECKOUT, isCheckout);

        AddressEditFragment YJGAddressEditFragment = new AddressEditFragment();
        YJGAddressEditFragment.setArguments(bundle);

        return YJGAddressEditFragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.address_edit_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .statusBarDarkFont(true)
                .statusBarColor(R.color.color_white)
                .init();

    }

    @OnClick({R.id.iv_goback, R.id.et_address_title, R.id.save_btn, R.id.male, R.id.female, R.id.delete_btn})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:

                pop();
                break;
            case R.id.tv_location:

                break;
            case R.id.save_btn:
                checkAddress();
                //saveAddress();
                break;
//            case R.id.contact:
//
//                choiceContractInfo();
//                break;
            case R.id.male: {
                if (!mMaleTextView.isSelected()) {
                    mMaleTextView.setSelected(true);
                    mFemaleTextView.setSelected(false);
                    sexInt = 0;
                }
            }
            break;
            case R.id.female: {
                if (!mFemaleTextView.isSelected()) {
                    mFemaleTextView.setSelected(true);
                    mMaleTextView.setSelected(false);
                    sexInt = 1;
                }
            }
            break;
            case R.id.et_address_title:
                //选择地址
                startForResult(new LocationFragment(), LocationFragment.TYPE_SELECT_POI);
                break;
            case R.id.delete_btn:
                deleteAddress();
//                new AskDialog(getActivity())
//                        .setDialogTitle("提示")
//                        .setContent("确认删除收货地址?")
//                        .setLeftText("取消")
//                        .setRightText("确认")
//                        .withRightClick(v -> deleteAddress()).show();
                break;
        }
    }

    private void deleteAddress() {
        Map<String, Object> params = new ArrayMap<>();
        params.put("id", mAddressInfo.receiverId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .addressDelete(params)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result != null && result.success) {
                        showToast("删除成功");
                        Bundle bundle = new Bundle();
                        CurrentAddressInfo currentAddressInfo = ShareInfo.getInstance().getAddressInfo();
                        if (currentAddressInfo != null && currentAddressInfo.deliveryAddressInfo != null
                                && mAddressInfo.receiverId == currentAddressInfo.deliveryAddressInfo.receiverId) {
                            bundle.putBoolean(IS_DELETE_CURRENT_LOCATION, true);
                        }
                        setFragmentResult(Activity.RESULT_OK, bundle);
                        pop();
                    }
                }, throwable -> {
                });
    }

//    @OnTextChanged({R.id.consignee, R.id.mobile, R.id.number})
//    void onNameTextChanged(CharSequence s, int start, int before, int count) {
//        verifyInput();
//    }


    @Override
    public void onDestroy() {
        dismissPopUp();
        super.onDestroy();
    }

    @Override
    public boolean onBackPressedSupport() {
        dismissPopUp();
        return super.onBackPressedSupport();
    }

    private void dismissPopUp() {
        if (locationPopup != null && locationPopup.isShowing()) {
            locationPopup.dismiss();
        }
        if (nameListPopup != null && nameListPopup.isShowing()) {
            nameListPopup.dismiss();
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {

        final Bundle arguments = getArguments();
        if (arguments != null) {
            isCheckout = getArguments().getBoolean(IS_CHECKOUT);
            mAddressInfo = getArguments().getParcelable(EDIT_ADDRESS_INFO);
            isSaveLocation = getArguments().getBoolean(IS_SAVE_LOCATION, true);
            shopId = getArguments().getString(SHOP_ID);
        }
        mAddressViewModel = new ViewModelProvider(this).get(AddressViewModel.class);
        mAddressViewModel.positionerLiveData.observe(this, new Observer<List<StoreIdTypeBean>>() {
            @Override
            public void onChanged(List<StoreIdTypeBean> storeIdTypeBeans) {
                if (storeIdTypeBeans == null || storeIdTypeBeans.isEmpty()) {
                    tv_delivery_tip.setVisibility(View.GONE);
                    return;
                }
                for (StoreIdTypeBean storeIdTypeBean : storeIdTypeBeans) {
                    //极速达显示提示语
                    if (storeIdTypeBean.getDeliveryType() == 1) {
                        tv_delivery_tip.setVisibility(View.VISIBLE);
                        return;
                    }
                }
                tv_delivery_tip.setVisibility(View.GONE);
            }
        });
        mAddressViewModel.positionerFailLiveData.observe(this, new Observer<String>() {
            @Override
            public void onChanged(String s) {
                tv_delivery_tip.setVisibility(View.GONE);
            }
        });
        mAddressViewModel.callAddressChangeLiveData.observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean success) {
                hideLoading();
                popResult(resultInfo);
                if (success != null && !success) {
                    showToast("更换地址失败，请稍后再试");
                }
            }
        });
        mTitleTV.setText(mAddressInfo != null ? "编辑收货地址" : "新增收货地址");
        if (!isCheckout) {
            delete_btn.setVisibility(mAddressInfo != null ? View.VISIBLE : View.GONE);
        } else {
            delete_btn.setVisibility(View.GONE);
        }
        mFemaleTextView.setSelected(true);
        if (mAddressInfo != null) {
            addressLocation.setVisibility(View.GONE);
            mAddressViewModel.getPositioner(this, mAddressInfo.latitude, mAddressInfo.longitude, mAddressInfo.regionCode);
            ll_tips.setVisibility(View.GONE);
            mNicknameET.setText(mAddressInfo.userName);

            mMobileET.setText(mAddressInfo.mobile);

            //性别
            if (mAddressInfo.sex == 1) {
                mMaleTextView.setSelected(false);
                mFemaleTextView.setSelected(true);
            } else {
                mMaleTextView.setSelected(true);
                mFemaleTextView.setSelected(false);
            }
            if (!StringUtil.isEmpty(mAddressInfo.exactAddressNew)) {
                if (et_address_title != null) {
                    et_address_title.setText(replaceExactAddress(mAddressInfo.detailAddress,mAddressInfo.exactAddressNew));
                }
                if (mAddressDetailET != null) {
                    mAddressDetailET.setText(mAddressInfo.exactAddressNew);
                }
            } else {
                if (!StringUtil.isEmpty(mAddressInfo.detailAddress)) {
                    String[] addressArr = mAddressInfo.detailAddress.split(" ");
                    if (addressArr.length >= 3) {
                        if (et_address_title != null) {
                            et_address_title.setText(addressArr[1]);
                        }
                        mAddressDetailET.setText(addressArr[2]);
                    } else if (addressArr.length == 2) {
                        String addressDetail = addressArr[0];
                        if (!StringUtil.isEmpty(addressDetail)) {
                            if (et_address_title != null) {
                                et_address_title.setText(addressDetail);
                            }
                        }
                        String addressDetailHao = addressArr[1];
                        if (!StringUtil.isEmpty(addressDetailHao)) {
                            if (mAddressDetailET != null) {
                                mAddressDetailET.setText(addressDetailHao);
                            }
                        }
                    } else if (addressArr.length == 1) {
                        String addressDetail = addressArr[0];
                        if (!StringUtil.isEmpty(addressDetail)) {
                            if (et_address_title != null) {
                                et_address_title.setText(addressDetail);
                            }
                        }
                    }
                }
            }
            cb_item_choice.setChecked(mAddressInfo.getIsChecked());
            labelLocation = mAddressInfo.addressLabel;
//            verifyInput();
        } else {
            //搜索附近点作为定位
            if (LocationManager.getInstance().getError() == LocationManager.ERROR_NOT) {
                LocationAddressInfo locationAddressInfo = LocationManager.getInstance().generateLocationAddressInfo();
                if (!locationAddressInfo.isDefault
                        && !TextUtils.isEmpty(locationAddressInfo.cityName)
                        && !TextUtils.isEmpty(locationAddressInfo.address)
                        && locationAddressInfo.latLng != null) {
                    searchNear(locationAddressInfo.address, locationAddressInfo.cityName, locationAddressInfo.latLng);
                }

            }
        }

        mNicknameET.setFilters(new InputFilter[]{typeFilter, new InputFilter.LengthFilter(10)});
        mAddressDetailET.setFilters(new InputFilter[]{typeFilter, new InputFilter.LengthFilter(200)});
        setEditSelection(mAddressDetailET);
        setEditSelection(mMobileET);

        getEncryption();

        setLocationTagList();
        List<AddressListItem> deliveryAddressList = ShareInfo.getInstance().getDeliveryAddressList();
        if (deliveryAddressList != null && !deliveryAddressList.isEmpty()) {
            //创建时间排序,取最近三个
            LinkedHashMap<String, AddressListItem> map = new LinkedHashMap<>();
            for (AddressListItem addressListItem : deliveryAddressList) {
                if (map.size() >= 3) break;
                String key = addressListItem.getUserName() + "," + addressListItem.getMobile();
                AddressListItem value = map.get(key);
                if (value != null) continue;
                map.put(key, addressListItem);
            }
            mNicknameET.addOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (mNicknameET == null || mMobileET == null) return;
                    String deliveryName = mNicknameET.getText().toString().trim();
                    String deliveryMobile = mMobileET.getText().toString().trim();
                    if (hasFocus && TextUtils.isEmpty(deliveryName) && TextUtils.isEmpty(deliveryMobile)) {
                        nameListPopup = new ListPopup(getContext(), new ArrayList<>(map.values()));
                        nameListPopup
                                .setOnItemClickListener(new ListPopup.OnItemClickListener() {
                                    @Override
                                    public void onItemClick(ListPopup listPopup, int position) {
                                        listPopup.dismiss();
                                        AddressListItem info = deliveryAddressList.get(position);
                                        mNicknameET.setText(info.getUserName());
                                        mNicknameET.setSelection(mNicknameET.getText().length());
                                        mMobileET.setText(info.getMobile());
                                    }
                                }).showAsDropDown(mNicknameET, -76, -96);
                    } else {
                        mNicknameET.setSelection(mNicknameET.getText().length());
                    }
                }
            });
        } else {
            setEditSelection(mNicknameET);
        }
    }

    private void setEditSelection(SeaEditText set) {
        set.addOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    set.setSelection(set.getText().length());
                }
            }
        });
    }

    private void setLocationTagList() {
        locationRecyclerView = findViewById(R.id.rv_location_list);
        locationRecyclerView.setLayoutManager(new FlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP));
        String[] tags = {"住宅", "公司", "学校"};
        boolean isContain = false;
        for (String tag : tags) {
            if (tag.equals(labelLocation)) {
                isContain = true;
            }
            locationTags.add(buildLocationNameBean(tag, false));
        }
        if (!isContain && !TextUtils.isEmpty(labelLocation)) {
            locationTags.add(buildLocationNameBean(labelLocation, true));
        }
        locationTags.add(buildLocationNameBean(DIY_NAME, false));
        LocationTagItemAdapter adapter = new LocationTagItemAdapter(locationTags);
        locationRecyclerView.setAdapter(adapter);
    }

    private LocationNameBean buildLocationNameBean(String name, boolean isDiy) {
        LocationNameBean locationNameBean = new LocationNameBean();
        locationNameBean.setName(name);
        locationNameBean.isSelect = locationNameBean.getName().equals(labelLocation);
        locationNameBean.setDiyTag(isDiy);
        return locationNameBean;
    }

    //限制不能输入表情
    InputFilter typeFilter = new InputFilter() {
        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            Pattern p = Pattern.compile("[^\\u0020-\\u007E\\u00A0-\\u00BE\\u2E80-\\uA4CF\\uF900-\\uFAFF\\uFE30-\\uFE4F\\uFF00-\\uFFEF\\u0080-\\u009F\\u2000-\\u201f\r\n]" // other special characters
            );
            Matcher m = p.matcher(source.toString());
            if (m.find()) return "";
            return null;
        }
    };

    //搜索周边
    private void searchNear(String address, String city, LatLng latLng) {
        PoiSearch.Query query = new PoiSearch.Query(address,
                "", city);
        query.setPageNum(1);
        query.setPageSize(1);
        mPoiSearch = new PoiSearch(getContext(), query);
        mPoiSearch.setOnPoiSearchListener(new PoiSearch.OnPoiSearchListener() {
            @Override
            public void onPoiSearched(PoiResult poiResult, int i) {
                if (i == 1000 && poiResult != null) {
                    ArrayList<PoiItem> poiItems = poiResult.getPois();
                    if (poiItems == null || poiItems.isEmpty()) return;
                    AutoAddressBean autoAddressBean = null;
                    for (PoiItem item : poiItems) {
                        autoAddressBean = buildAutoAddressBeanByPoiItem(item);
                    }
                    showAutoAddressPop(autoAddressBean);
                }
            }

            @Override
            public void onPoiItemSearched(PoiItem poiItem, int i) {

            }
        });
        mPoiSearch.setBound(new PoiSearch.SearchBound(new LatLonPoint(latLng.latitude, latLng.longitude),
                1000));
        mPoiSearch.searchPOIAsyn();
    }

    private void showAutoAddressPop(AutoAddressBean autoAddressBean) {
        if (autoAddressBean == null) return;
        List<AutoAddressBean> autoAddressList = new ArrayList<>();
        autoAddressList.add(autoAddressBean);
        locationPopup = new ListPopup(getContext(), autoAddressList);
        locationPopup
                .setOnItemClickListener(new ListPopup.OnItemClickListener() {
                    @Override
                    public void onItemClick(ListPopup listPopup, int position) {
                        listPopup.dismiss();
                        mAutoAddressBean = autoAddressList.get(position);
                        et_address_title.setText(mAutoAddressBean.getText());
                        LatLng latLng = mAutoAddressBean.getLatLng();
                        if (latLng == null) return;
                        mAddressViewModel.getPositioner(AddressEditFragment.this, latLng.latitude, latLng.longitude, mAutoAddressBean.getAdCode());
                    }
                }).showAsDropDown(et_address_title, -76, -96);
    }

    private AutoAddressBean buildAutoAddressBeanByPoiItem(PoiItem item) {
        String adCode = item.getAdCode();
        if (TextUtils.isEmpty(adCode) || adCode.length() < 6) {
            showToast("区域code格式有误");
            return null;
        }
        AutoAddressBean autoAddressBean = new AutoAddressBean();
        autoAddressBean.setProvinceCode(adCode.substring(0, 2) + "0000");
        autoAddressBean.setCityCode(adCode.substring(0, 4) + "00");
        autoAddressBean.setAdCode(adCode);
        autoAddressBean.setProvinceName(item.getProvinceName());
        autoAddressBean.setCityName(item.getCityName());
        autoAddressBean.setAdName(item.getAdName());
        autoAddressBean.setLatLng(new LatLng(item.getLatLonPoint().getLatitude(), item.getLatLonPoint().getLongitude()));
        autoAddressBean.setTitle(item.getTitle());
        autoAddressBean.setSnippet(item.getSnippet());
        return autoAddressBean;
    }

    String version;
    String publicKey;

    private void getEncryption() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getEncryption()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result != null && result.getData() != null) {
                        version = result.getData().getVersion();
                        publicKey = result.getData().getPublicKey();
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        if (data == null) {
            return;
        }
        if (resultCode == LocationFragment.TYPE_SELECT_POI) {
            PoiInfo poiInfo = data.getParcelable(LocationFragment.POI);
            if (poiInfo != null) {
                addressLocation.setVisibility(View.GONE);
                ll_tips.setVisibility(View.GONE);
                //view空指针是AddressSearchFragment页面pop引起，已处理
                if (!StringUtil.isEmpty(poiInfo.poiItem.getSnippet())) {
                    if (et_address_title != null) {
                        et_address_title.setText(poiInfo.poiItem.getTitle());
                    }
                }
//                verifyInput();
                LatLonPoint latLonPoint = poiInfo.getLatLonPoint();
                if (latLonPoint == null || TextUtils.isEmpty(poiInfo.getAdCode())) return;
                mAutoAddressBean = buildAutoAddressBeanByPoiItem(poiInfo.poiItem);
                if (mAutoAddressBean == null) return;
                mAddressViewModel.getPositioner(this, latLonPoint.getLatitude(), latLonPoint.getLongitude(), poiInfo.getAdCode());
            }
        }
    }

    /**
     * 认证按钮状态
     */
    private void verifyInput() {
        final String nickname = mNicknameET.getText().toString();
        final String phone = mMobileET.getPhoneText();
        final String addressDetail = mAddressDetailET.getText().toString();

        if (TextUtils.isEmpty(nickname)) {
            mActionBtn.setEnabled(false);
            return;
        }

        if (TextUtils.isEmpty(phone) || phone.length() != 11) {
            mActionBtn.setEnabled(false);
            return;
        }

        /*if (TextUtils.isEmpty(location)) {
            mActionBtn.setEnabled(false);
            return;
        }*/

        if (TextUtils.isEmpty(addressDetail)) {
            mActionBtn.setEnabled(false);
            return;
        }

        mActionBtn.setEnabled(true);
    }

    //检测地址信息
    private void checkAddress() {
        final String nickname = mNicknameET.getText().toString();
        final String phone = mMobileET.getPhoneText();
        final String addressDetail = mAddressDetailET.getText().toString();

        final String location = et_address_title.getText().toString();
        if (TextUtils.isEmpty(location)) {
            showToast("请选择收货地址");
            return;
        }
        if (TextUtils.isEmpty(addressDetail)) {
            showToast("请输入门牌号");
            return;
        }
        if (TextUtils.isEmpty(nickname)) {
            showToast("请输入收货人");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            showToast("请输入手机号");
            return;
        }
        if (!StringUtil.isMoile(phone)) {
            showToast("请输入正确的手机号");
            return;
        }


//        final AddressInfo info = new AddressInfo();
//        if (mAutoAddressBean != null) {
//            info.latitude = mAutoAddressBean.getLatLng().latitude;
//            info.longitude = mAutoAddressBean.getLatLng().longitude;
//        }
//        if (!TextUtils.isEmpty(shopId)) {
//            checkIsIntersection(info);
//        } else {
        if (FastClickUtils.isCanClick()) {
            saveAddress();
        }
//        }

    }

    //保存地址
    private void saveAddress() {
        showLoading();
        if (mAddressInfo == null) {
            //为null ,新增地址
            mAddressInfo = new AddressInfo();
        }
        mAddressInfo.userName = mNicknameET.getText().toString();
        mAddressInfo.mobile = mMobileET.getPhoneText();
        String exactAddress = mAddressDetailET.getText().toString();
        //如果重新选了定位
        if (mAutoAddressBean != null) {//是否选择定位
            mAddressInfo.detailAddress = mAutoAddressBean.getTitle() + " " + exactAddress;
            mAddressInfo.exactAddress = exactAddress;
            mAddressInfo.latitude = mAutoAddressBean.getLatLng().latitude;
            mAddressInfo.longitude = mAutoAddressBean.getLatLng().longitude;
            mAddressInfo.provinceName = mAutoAddressBean.getProvinceName();
            mAddressInfo.cityName = mAutoAddressBean.getCityName();
            mAddressInfo.regionName = mAutoAddressBean.getAdName();
            mAddressInfo.provinceCode = mAutoAddressBean.getProvinceCode();
            mAddressInfo.cityCode = mAutoAddressBean.getCityCode();
            mAddressInfo.regionCode = mAutoAddressBean.getAdCode();
        } else {
            if (!TextUtils.isEmpty(mAddressInfo.exactAddressNew)) {
                mAddressInfo.detailAddress = replaceExactAddress(mAddressInfo.detailAddress,mAddressInfo.exactAddressNew)+" " + exactAddress;
            } else {
                mAddressInfo.detailAddress = mAddressInfo.detailAddress + " " + exactAddress;
            }
            mAddressInfo.exactAddress = exactAddress;
            /*if (!TextUtils.isEmpty(mAddressInfo.detailAddress)) {
                String[] split = mAddressInfo.detailAddress.split(" ");
                if (split.length >= 3) {
                    mAddressInfo.detailAddress = split[0] + " " + split[1] + " " + mAddressDetailET.getText().toString();
                } else if (split.length == 2) {
                    mAddressInfo.detailAddress = split[0] + " " + mAddressDetailET.getText().toString();
                }
            }*/
        }
        mAddressInfo.addressLabel = StringUtil.isEmpty(labelLocation) ? "" : labelLocation;
        mAddressInfo.isDefault = cb_item_choice.isChecked() ? 1 : 0;
        if (mAddressInfo.receiverId != 0) {//更新地址
            Map<String, Object> options = getReqAddressParam(mAddressInfo, mAddressInfo.receiverId);
            RetrofitClient.getInstance().getNewApiService()
                    .updateAddressJson(options)
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        hideLoading();
//                        popResult(mAddressInfo);
                        setAddressLocation(mAddressInfo);
                    }, throwable -> {
                        hideLoading();
                        Timber.e(throwable, throwable.getMessage());
                    });
        } else {//新增地址
            Map<String, Object> options = getReqAddressParam(mAddressInfo, 0);
            RetrofitClient.getInstance().getNewApiService()
                    .addAddressJson(options)
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        mAddressInfo.receiverId = result != null ? result.getData() : 0;
                        hideLoading();
                        setAddressLocation(mAddressInfo);
                    }, throwable -> {
                        hideLoading();
                        Timber.e(throwable, throwable.getMessage());
                    });
        }
    }
    private String replaceExactAddress(String detail,String exact){
        // 找到最后一次出现的 "测试" 的位置
        int lastIndex = detail.lastIndexOf(exact);
        if (lastIndex != -1) {
            // 使用 StringBuilder 进行高效操作
            StringBuilder sb = new StringBuilder(detail);
            sb.replace(lastIndex, lastIndex + exact.length(), "");
            return sb.toString().trim();
        } else {
            return detail.trim();
        }
    }

    private @NonNull Map<String, Object> getReqAddressParam(AddressInfo info, long receiverId) {
        Map<String, Object> options = new HashMap<>();
        if (receiverId != 0) {
            options.put("id", info.receiverId);
        }
        Log.d("===publicKey==", "==" + RSAEncryption.getRSAEncryption(version, publicKey, info.mobile));
        options.put("userName", info.userName);
        options.put("mobile", RSAEncryption.getRSAEncryption(version, publicKey, info.mobile));
        options.put("sex", sexInt);
        options.put("provinceName", info.provinceName);
        options.put("provinceCode", info.provinceCode);
        options.put("cityName", info.cityName);
        options.put("cityCode", info.cityCode);
        options.put("regionName", info.regionName);
        options.put("regionCode", info.regionCode);
        options.put("detailAddress", info.detailAddress);
        options.put("exactAddress", info.exactAddress);
        options.put("latitude", info.latitude);
        options.put("longitude", info.longitude);
        options.put("isDefault", info.isDefault);
        options.put("addressLabel", info.addressLabel);
        return options;
    }

    private void setAddressLocation(AddressInfo info) {
        CurrentAddressInfo currentAddressInfo = new CurrentAddressInfo();
        currentAddressInfo.deliveryAddressInfo = info;
        if (isSaveLocation) {
            resultInfo = info;
            showLoading();
            mAddressViewModel.callAddressChange(7, this, null, currentAddressInfo);
        } else {
            popResult(info);
        }
    }

    private void popResult(AddressInfo info) {
        final Bundle bundle = new Bundle();
        bundle.putParcelable(EDIT_ADDRESS_INFO, info);
        setFragmentResult(Activity.RESULT_OK, bundle);
        pop();
    }

    class LocationTagItemAdapter extends BaseQuickAdapter<LocationNameBean, BaseViewHolderExt> {
        public LocationTagItemAdapter(@Nullable List<LocationNameBean> data) {
            super(R.layout.delivery_location_tag, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, LocationNameBean item) {
            helper.setText(R.id.tv_name, item.getName());
            helper.setBackgroundRes(R.id.ll_location_tag, item.isSelect ? R.drawable.bg_e6f3fe_r34 : R.drawable.bg_f3f5f6_r34);
            helper.setTextColor(R.id.tv_name, item.isSelect ? Color.parseColor("#0787F3") : Color.parseColor("#111314"));
            helper.setGone(R.id.iv_close, item.isDiyTag());
            boolean isAddDiyTag = DIY_NAME.equals(item.getName());
            helper.setGone(R.id.iv_add, isAddDiyTag);
            helper.setOnClickListener(R.id.iv_close, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    item.isSelect = false;
                    labelLocation = null;
                    locationTags.remove(item);
                    if (locationTags.size() == 5) {
                        boolean isContainDiy = false;
                        for (LocationNameBean locationTag : locationTags) {
                            if (DIY_NAME.equals(locationTag.getName())) {
                                isContainDiy = true;
                                break;
                            }
                        }
                        if (!isContainDiy) {
                            locationTags.add(buildLocationNameBean(DIY_NAME, false));
                        }
                    }
                    notifyDataSetChanged();
                }
            });
            helper.setOnClickListener(R.id.ll_location_tag, new View.OnClickListener() {

                private DiyAddressTagDialog diyAddressTagDialog;

                @Override
                public void onClick(View view) {
                    if (isAddDiyTag) {
                        if (diyAddressTagDialog == null) {
                            diyAddressTagDialog = new DiyAddressTagDialog(getActivity());
                            diyAddressTagDialog.setOnSuccessListener(new DiyAddressTagDialog.OnSuccessListener() {
                                @Override
                                public void onSuccess(String tag) {
                                    LocationNameBean locationNameBean = buildLocationNameBean(tag, true);
                                    if (locationTags.size() < 6) {
                                        locationTags.add(locationTags.size() - 1, locationNameBean);
                                    } else {
                                        locationTags.set(locationTags.size() - 1, locationNameBean);
                                    }
                                    selected(locationNameBean);
                                    notifyDataSetChanged();
                                }
                            });
                        }
                        if (!diyAddressTagDialog.isShowing()) {
                            //显示窗口 设置layout在PopupWindow中显示的位置
                            diyAddressTagDialog.show();
                        }
                    } else {
                        select(item);
                    }
                }
            });
        }

        private void select(LocationNameBean bean) {
            if (bean.isSelect) {//如果已经选择 再次点击直接取消
                bean.isSelect = false;
                labelLocation = null;
            } else {
                selected(bean);
            }
            notifyDataSetChanged();
        }

        private void selected(LocationNameBean bean) {
            for (LocationNameBean locationNameBean : locationTags) {
                locationNameBean.isSelect = false;
            }
            bean.isSelect = true;
            labelLocation = bean.getName();
        }
    }


//    public void checkIsIntersection(AddressInfo info) {
//        Map<String, Object> options = new HashMap<>();
//        options.put("storeId", shopId);
//        options.put("companyId", "3000");
//        options.put("paltformId", "4");
//        if (info != null) {
//            options.put("longitude", info.longitude);
//            options.put("latitude", info.latitude);
//        } else {
//            options.put("longitude", "0");
//            options.put("latitude", "0");
//        }
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .getDistance(options)
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    if ("false".equals(result)) {
//                        confirmCancelSettlement();
//                    } else {
//                        saveAddress();
//                    }
//                }, throwable -> {
//                    Timber.e(throwable, throwable.getMessage());
//                });
//    }

    /**
     * 返回确认弹框
     */
//    protected void confirmCancelSettlement() {
//        new PromptNewPopup(getContext()).setImg()
//                .setContent("您的地址超出商家配送范围了哦")
//                .setLeftText("调整地址")
//                .setRightText("仍然保存")
//                .withLeftClick(new View.OnClickListener() {
//                    @Override
//                    public void onClick(View v) {
//                    }
//                })
//                .withRightClick(new View.OnClickListener() {
//                    @Override
//                    public void onClick(View v) {
//                        saveAddress();
//                    }
//                })
//                .showPopupWindow();
//    }


//    @Override
//    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (resultCode == Activity.RESULT_OK) {
//            switch (requestCode) {
//                case REQUEST_CODE_READ_CONTRACT:
//                    parseContractInfo(data);
//                    break;
//            }
//        }
//    }

//    @SuppressLint("Range")
//    private void parseContractInfo(Intent data) {
//        Uri uri = data.getData();
//        ContentResolver contentResolver = getContext().getContentResolver();
//
//        Cursor cursor = contentResolver.query(uri, null, null, null, null, null);
//        if (cursor != null && cursor.moveToFirst()) {
//            String name = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));
//            String id = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts._ID));
//            String mobile = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
//
//            if (TextUtils.isEmpty(mobile)) {
//                Cursor mobileCursor = contentResolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null
//                        , ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + id, null, null, null);
//
//                if (mobileCursor != null) {
//                    while (mobileCursor.moveToNext()) {
//                        mobile = mobileCursor.getString(mobileCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
//                        if (!TextUtils.isEmpty(mobile)) {
//                            break;
//                        }
//                    }
//                    mobileCursor.close();
//                }
//            }
//
//            if (!TextUtils.isEmpty(mobile)) {
//                mobile = mobile.replaceAll("[-\\s]", "");
//                mobile = mobile.replaceAll("\\+86", "");
//
//                mMobileET.setText(mobile);
//                mNicknameET.setText(name);
//            }
//        }
//
//        if (cursor != null) {
//            cursor.close();
//        }
//    }

//    PermissionExplainPopup permissionExplainPopup;
//
//    private void choiceContractInfo() {
//        final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
//                .with(getView(), "权限被拒绝，请授权后使用")
//                .withOpenSettingsButton(R.string.str_opening)
//                .build();
//        String[] permissions = neededPermissions();
//        if (!EasyPermissions.hasPermissions(getActivity(), permissions)) {
//            permissionExplainPopup = new PermissionExplainPopup(getActivity());
//            permissionExplainPopup.setContent("通讯录权限使用说明：\n用于获取通讯录联系人,快速填写手机号。").showPopupWindow();
//        }
//        Dexter.withActivity(getActivity())
//                .withPermission(Manifest.permission.READ_CONTACTS)
//                .withListener(new CompositePermissionListener(new BasePermissionListener() {
//                    @Override
//                    public void onPermissionGranted(PermissionGrantedResponse response) {
//                        super.onPermissionGranted(response);
//                        if (permissionExplainPopup != null && permissionExplainPopup.isShowing()) {
//                            permissionExplainPopup.dismiss();
//                        }
//
//                        Intent intent = new Intent();
//                        intent.setAction(Intent.ACTION_PICK);
//                        intent.addCategory(Intent.CATEGORY_DEFAULT);
//                        intent.setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);
//
//                        startActivityForResult(intent, REQUEST_CODE_READ_CONTRACT);
//                    }
//
//                    @Override
//                    public void onPermissionDenied(PermissionDeniedResponse response) {
//                        super.onPermissionDenied(response);
//                        if (permissionExplainPopup != null && permissionExplainPopup.isShowing()) {
//                            permissionExplainPopup.dismiss();
//                        }
//                    }
//                }))
//                .check();
//    }
//
//    private String[] neededPermissions() {
//        return new String[]{Manifest.permission.READ_CONTACTS};
//    }

}
