package cn.walmart.app.address.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.ArrayMap;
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
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import butterknife.BindView;
import butterknife.OnClick;
import butterknife.OnTextChanged;
import cn.walmart.app.R;
import cn.walmart.app.address.bean.AddressInfo;
import cn.walmart.app.address.bean.AutoAddressBean;
import cn.walmart.app.address.model.PoiInfo;
import cn.walmart.app.address.viewmodel.AddressViewModel;
import cn.walmart.app.address.widget.ZpPhoneEditText;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.location.CurrentAddressInfo;
import cn.walmart.app.order.o2ohome.model.LocationNameBean;
import cn.walmart.app.platform.home.bean.StoreIdTypeBean;
import cn.walmart.app.popup.DiyAddressTagPopup;
import cn.walmart.app.popup.PermissionExplainPopup;
import cn.walmart.app.popup.PromptNewPopup;
import cn.walmart.app.utils.RSAEncryption;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.StateButton;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import pub.devrel.easypermissions.EasyPermissions;
import timber.log.Timber;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/10 11:48
 * @description : 收货地址管理 - 地址编辑
 */
@SuppressLint("CheckResult")
public class AddressEditFragment extends BaseFragment implements PoiSearch.OnPoiSearchListener {

    public static final int REQUEST_CODE_READ_CONTRACT = 10;

    //要编辑的地址信息
    public static final String EDIT_ADDRESS_INFO = "com.yijiago.EDIT_ADDRESS_INFO";
    public static final String IS_SAVE_LOCATION = "com.yijiago.IS_SAVE_LOCATION";
    public static final String IS_DELETE_CURRENT_LOCATION = "com.yijiago.IS_DELETE_CURRENT_LOCATION";
    //店铺id
    public static final String SHOP_ID = "shopId";
    private static final String DIY_NAME = "自定义";
    String shopId;

    @BindView(R.id.tv_title)
    TextView mTitleTV;
    @BindView(R.id.consignee)
    EditText mNicknameET;
    @BindView(R.id.mobile)
    ZpPhoneEditText mMobileET;
    @BindView(R.id.address)
    TextView mRegionTV;
    @BindView(R.id.address_location)
    RelativeLayout addressLocation;
    @BindView(R.id.ll_tips)
    LinearLayout ll_tips;
    @BindView(R.id.address_detailed)
    RelativeLayout address_detailed;
    @BindView(R.id.address_poi)
    TextView address_poi;
    @BindView(R.id.number)
    EditText mAddressDetailET;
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
    /** 极速达提示语 */
    @BindView(R.id.tv_delivery_tip)
    TextView tv_delivery_tip;

    PoiInfo poiInfo;
    //要编辑的地址信息，空表示新建地址
    private AddressInfo mAddressInfo;
    //地址搜索api
    private PoiSearch mPoiSearch;
    private int mCurPage = 1;
    private LatLng latLng;

    private int sexInt = 1;
    private AutoAddressBean autoAddressBean;
    /** 标签值 */
    private String labelLocation;
    /** 是否保存当前的地址定位到全局定位 */
    private boolean isSaveLocation;

    List<LocationNameBean> locationTags = new ArrayList<>();
    private RecyclerView locationRecyclerView;
    private AddressViewModel mAddressViewModel;
    private AddressInfo resultInfo;

    public static AddressEditFragment newInstance(@Nullable AddressInfo addressInfo) {
        final Bundle bundle = new Bundle();
        bundle.putParcelable(EDIT_ADDRESS_INFO, addressInfo);

        AddressEditFragment YJGAddressEditFragment = new AddressEditFragment();
        YJGAddressEditFragment.setArguments(bundle);

        return YJGAddressEditFragment;
    }

    public static AddressEditFragment newInstance(@Nullable AddressInfo addressInfo, boolean isSaveLocation) {
        final Bundle bundle = new Bundle();
        bundle.putParcelable(EDIT_ADDRESS_INFO, addressInfo);
        bundle.putBoolean(IS_SAVE_LOCATION, isSaveLocation);

        AddressEditFragment YJGAddressEditFragment = new AddressEditFragment();
        YJGAddressEditFragment.setArguments(bundle);

        return YJGAddressEditFragment;
    }

    public static AddressEditFragment newInstance(String shopId, boolean isCheckout) {
        final Bundle bundle = new Bundle();
        bundle.putString(SHOP_ID, shopId);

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
                .statusBarColor(R.color.color_f6f7fb)
                .init();

    }

    @OnClick({R.id.iv_goback, R.id.et_address_title, R.id.contact, R.id.save_btn, R.id.male, R.id.female, R.id.address_change, R.id.delete_btn})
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
            case R.id.contact:

                choiceContractInfo();
                break;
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
            case R.id.address_change: {
                //选择地址
                startForResult(new LocationFragment(), LocationFragment.TYPE_SELECT_POI);
            }
            break;
            case R.id.delete_btn:
//                new PromptNewPopup(getContext())
//                        .setTitle("提示")
//                        .setContent("确认删除?")
//                        .setLeftText("取消")
//                        .setRightText("确认")
//                        .withRightClick(new View.OnClickListener() {
//                            @Override
//                            public void onClick(View v) {
                                deleteAddress();
//                            }
//                        })
//                        .showPopupWindow();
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

    @OnTextChanged({R.id.consignee, R.id.mobile, R.id.number, R.id.address})
    void onNameTextChanged(CharSequence s, int start, int before, int count) {
        verifyInput();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {

        final Bundle arguments = getArguments();
        if (arguments != null) {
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
        delete_btn.setVisibility(mAddressInfo != null ? View.VISIBLE : View.GONE);
        mFemaleTextView.setSelected(true);
        if (mAddressInfo != null) {
            //address_detailed.setVisibility(View.VISIBLE);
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

            if (!StringUtil.isEmpty(mAddressInfo.detailAddress)) {
                String[] addressArr = mAddressInfo.detailAddress.split(" ");
                if (addressArr.length >= 3) {
                    mRegionTV.setText(addressArr[1]);
                    address_poi.setVisibility(View.VISIBLE);
                    address_poi.setText(addressArr[0]);
                    if (et_address_title != null) {
                        et_address_title.setText(addressArr[1]);
                    }
                    mAddressDetailET.setText(addressArr[2]);
                } else if (addressArr.length == 2) {
                    String addressDetail = addressArr[0];
                    if (!StringUtil.isEmpty(addressDetail)) {
                        if (address_poi != null) {
                            address_poi.setVisibility(View.VISIBLE);
                            address_poi.setText(addressDetail);
                        }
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
                        if (address_poi != null) {
                            address_poi.setVisibility(View.VISIBLE);
                            address_poi.setText(addressDetail);
                        }
                        if (et_address_title != null) {
                            et_address_title.setText(addressDetail);
                        }
                    }
                }
            }
            cb_item_choice.setChecked(mAddressInfo.getIsChecked());
            labelLocation = mAddressInfo.addressLabel;
            verifyInput();
        } else {
            //searchNear();
        }

        mNicknameET.setFilters(new InputFilter[]{typeFilter, new InputFilter.LengthFilter(10)});

        getEncryption();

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
        LocationItemAdapter adapter = new LocationItemAdapter(locationTags);
        locationRecyclerView.setAdapter(adapter);
    }

    private LocationNameBean buildLocationNameBean(String name, boolean isDiy) {
        LocationNameBean locationNameBean = new LocationNameBean();
        locationNameBean.setName(name);
        locationNameBean.isSelect = locationNameBean.getName().equals(labelLocation);
        locationNameBean.setDiyTag(isDiy);
        return locationNameBean;
    }

    //限制只能输入中文，英文，数字
    InputFilter typeFilter = new InputFilter() {
        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            Pattern p = Pattern.compile("[0-9a-zA-Z|\u4e00-\u9fa5]+");
            Matcher m = p.matcher(source.toString());
            if (!m.matches()) return "";
            return null;
        }
    };

    //搜索周边
    private void searchNear() {
        AutoAddressBean autoAddressBean = ShareInfo.getInstance().getAutoAddressBean();
        if (autoAddressBean != null) {
            latLng = ShareInfo.getInstance().getLatLng();
            this.autoAddressBean = autoAddressBean;
            if (mRegionTV != null) {
                mRegionTV.setText(autoAddressBean.getTitle());
            }
            if (!StringUtil.isEmpty(autoAddressBean.getSnippet())) {
                if (address_poi != null) {
                    address_poi.setVisibility(View.VISIBLE);
                    address_poi.setText(autoAddressBean.getSnippet());
                }
            }
            verifyInput();
        } else {
            if (mPoiSearch != null) {
                mPoiSearch.setOnPoiSearchListener(null);
            }
            PoiSearch.Query query = new PoiSearch.Query("",
                    "", ShareInfo.getInstance().getCity());
            query.setPageNum(mCurPage);
            query.setPageSize(1);
            mPoiSearch = new PoiSearch(getContext(), query);
            mPoiSearch.setOnPoiSearchListener(this);
            latLng = ShareInfo.getInstance().getLatLng();
            if (latLng != null) {
                mPoiSearch.setBound(new PoiSearch.SearchBound(new LatLonPoint(latLng.latitude, latLng.longitude),
                        1000));
            }
            mPoiSearch.searchPOIAsyn();
        }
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
            poiInfo = data.getParcelable(LocationFragment.POI);
            if (poiInfo != null) {
                //address_detailed.setVisibility(View.VISIBLE);
                addressLocation.setVisibility(View.GONE);
                ll_tips.setVisibility(View.GONE);
                //view空指针是AddressSearchFragment页面pop引起，已处理
                if (mRegionTV != null) {
                    mRegionTV.setText(poiInfo.poiItem.getTitle());
                }
                if (!StringUtil.isEmpty(poiInfo.poiItem.getSnippet())) {
                    if (address_poi != null) {
                        address_poi.setVisibility(View.VISIBLE);
                        address_poi.setText(poiInfo.poiItem.getSnippet());
                    }
                    if (et_address_title != null) {
                        et_address_title.setText(poiInfo.poiItem.getTitle());
                    }
                }
                verifyInput();
                LatLonPoint latLonPoint = poiInfo.getLatLonPoint();
                if (latLonPoint == null || TextUtils.isEmpty(poiInfo.getAdCode())) return;
                mAddressViewModel.getPositioner(this, latLonPoint.getLatitude(), latLonPoint.getLongitude(), poiInfo.getAdCode());
            }
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CODE_READ_CONTRACT:
                    parseContractInfo(data);
                    break;
            }
        }
    }

    @SuppressLint("Range")
    private void parseContractInfo(Intent data) {
        Uri uri = data.getData();
        ContentResolver contentResolver = getContext().getContentResolver();

        Cursor cursor = contentResolver.query(uri, null, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));
            String id = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts._ID));
            String mobile = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));

            if (TextUtils.isEmpty(mobile)) {
                Cursor mobileCursor = contentResolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null
                        , ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + id, null, null, null);

                if (mobileCursor != null) {
                    while (mobileCursor.moveToNext()) {
                        mobile = mobileCursor.getString(mobileCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                        if (!TextUtils.isEmpty(mobile)) {
                            break;
                        }
                    }
                    mobileCursor.close();
                }
            }

            if (!TextUtils.isEmpty(mobile)) {
                mobile = mobile.replaceAll("[-\\s]", "");
                mobile = mobile.replaceAll("\\+86", "");

                mMobileET.setText(mobile);
                mNicknameET.setText(name);
            }
        }

        if (cursor != null) {
            cursor.close();
        }
    }

    PermissionExplainPopup permissionExplainPopup;

    private void choiceContractInfo() {
        final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                .with(getView(), "权限被拒绝，请授权后使用")
                .withOpenSettingsButton(R.string.str_opening)
                .build();
        String[] permissions = neededPermissions();
        if (!EasyPermissions.hasPermissions(getActivity(), permissions)) {
            permissionExplainPopup = new PermissionExplainPopup(getActivity());
            permissionExplainPopup.setContent("通讯录权限使用说明：\n用于获取通讯录联系人,快速填写手机号。").showPopupWindow();
        }
        Dexter.withActivity(getActivity())
                .withPermission(Manifest.permission.READ_CONTACTS)
                .withListener(new CompositePermissionListener(new BasePermissionListener() {
                    @Override
                    public void onPermissionGranted(PermissionGrantedResponse response) {
                        super.onPermissionGranted(response);
                        if (permissionExplainPopup != null && permissionExplainPopup.isShowing()) {
                            permissionExplainPopup.dismiss();
                        }

                        Intent intent = new Intent();
                        intent.setAction(Intent.ACTION_PICK);
                        intent.addCategory(Intent.CATEGORY_DEFAULT);
                        intent.setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);

                        startActivityForResult(intent, REQUEST_CODE_READ_CONTRACT);
                    }

                    @Override
                    public void onPermissionDenied(PermissionDeniedResponse response) {
                        super.onPermissionDenied(response);
                        if (permissionExplainPopup != null && permissionExplainPopup.isShowing()) {
                            permissionExplainPopup.dismiss();
                        }
                    }
                }))
                .check();
    }

    private String[] neededPermissions() {
        return new String[]{Manifest.permission.READ_CONTACTS};
    }

    /**
     * 认证按钮状态
     */
    private void verifyInput() {
        final String nickname = mNicknameET.getText().toString().trim();
        final String phone = mMobileET.getPhoneText();
        final String location = mRegionTV.getText().toString().trim();
        final String addressDetail = mAddressDetailET.getText().toString().trim();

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
        final String phone = mMobileET.getPhoneText();
        if (TextUtils.isEmpty(phone) || !StringUtil.isMoile(phone)) {
            showToast("请确认手机号是否输入正确");
            return;
        }
        final String location = mRegionTV.getText().toString().trim();
        if (TextUtils.isEmpty(location)) {
            showToast("请选择收货地址");
            return;
        }

        final AddressInfo info = new AddressInfo();
        if (poiInfo != null) {
            info.latitude = poiInfo.getLatLonPoint().getLatitude();
            info.longitude = poiInfo.getLatLonPoint().getLongitude();
        } else {
            if (mAddressInfo != null) {
                info.latitude = mAddressInfo.latitude;
                info.longitude = mAddressInfo.longitude;
            } else {
                info.latitude = latLng.latitude;
                info.longitude = latLng.longitude;
            }
        }
        if (!TextUtils.isEmpty(shopId)) {
            checkIsIntersection(info);
        } else {
            saveAddress();
        }

    }

    //保存地址
    private void saveAddress() {
        final AddressInfo info = new AddressInfo();

        info.userName = mNicknameET.getText().toString();
        info.mobile = mMobileET.getPhoneText();
        //如果重新选了定位
        if (poiInfo != null) {
            info.detailAddress = poiInfo.getArea() + poiInfo.getSnippet() + " " + poiInfo.poiItem.getTitle() + " " + mAddressDetailET.getText().toString().replaceAll(" ", "");
            info.latitude = poiInfo.getLatLonPoint().getLatitude();
            info.longitude = poiInfo.getLatLonPoint().getLongitude();
            autoAddressBean = new AutoAddressBean();
            autoAddressBean.setProvinceCode(poiInfo.getProvinceCode());
            autoAddressBean.setCityCode(poiInfo.getAdCode().substring(0, 4) + "00");
            autoAddressBean.setAdCode(poiInfo.getAdCode());
            autoAddressBean.setProvinceName(poiInfo.getProvinceName());
            autoAddressBean.setCityName(poiInfo.getCityName());
            autoAddressBean.setAdName(poiInfo.getAdName());
        } else {
            if (mAddressInfo != null) {
                info.detailAddress = mAddressInfo.detailAddress;
                if (!StringUtil.isEmpty(mAddressInfo.detailAddress)) {
                    String[] addressArr = mAddressInfo.detailAddress.split(" ");
                    if (addressArr.length >= 3) {
                        info.detailAddress = addressArr[0] + " " + addressArr[1] + " " + mAddressDetailET.getText().toString().replaceAll(" ", "");
                    }
                }
                info.latitude = mAddressInfo.latitude;
                info.longitude = mAddressInfo.longitude;
            } else {
                if (autoAddressBean != null) {
                    info.detailAddress = autoAddressBean.getCityName() + address_poi.getText().toString() + " " + et_address_title.getText().toString() + " " + mAddressDetailET.getText().toString().replaceAll(" ", "");
                }
                info.latitude = latLng.latitude;
                info.longitude = latLng.longitude;
            }
        }
        if (mAddressInfo != null) {
            Map<String, Object> options = new HashMap<>();
            options.put("id", mAddressInfo.receiverId);
            mAddressInfo.userName = info.userName;
            options.put("userName", mAddressInfo.userName);
            options.put("sex", sexInt);
            //options.put("selectCity",cities);
            options.put("regionCode", mAddressInfo.regionCode);
            options.put("regionName", mAddressInfo.regionName);
            options.put("provinceName", mAddressInfo.provinceName);
            options.put("provinceCode", mAddressInfo.provinceCode);
            options.put("mobile", RSAEncryption.getRSAEncryption(version, publicKey, info.mobile));
            mAddressInfo.latitude = info.latitude;
            options.put("latitude", mAddressInfo.latitude);
            mAddressInfo.longitude = info.longitude;
            options.put("longitude", mAddressInfo.longitude);
            mAddressInfo.isDefault = cb_item_choice.isChecked() ? 1 : 0;
            options.put("isDefault", mAddressInfo.isDefault);
            mAddressInfo.detailAddress = info.detailAddress;
            options.put("detailAddress", mAddressInfo.detailAddress);
            options.put("cityName", mAddressInfo.cityName);
            options.put("cityCode", mAddressInfo.cityCode);
            mAddressInfo.addressLabel = StringUtil.isEmpty(labelLocation) ? "" : labelLocation;
            options.put("addressLabel", mAddressInfo.addressLabel);
            RetrofitClient.getInstance().getNewApiService()
                    /*.updateAddressForm(mAddressInfo.id, info.userName, info.mobile,
                            mAddressInfo.provinceName, mAddressInfo.cityName, mAddressInfo.regionName,
                            mAddressInfo.provinceCode, mAddressInfo.cityCode, mAddressInfo.regionCode,
                            info.detailAddress, info.latitude, info.longitude, cb_item_choice.isChecked() ? 1 : 0
                            , "3", sexInt)*/
                    .updateAddressJson(options)
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        //判断是否选择了默认地址
//                        if (cb_item_choice.isChecked()) {
//                            setDefaultSelectAddress(mAddressInfo.receiverId + "", mAddressInfo, true);
//                        } else {
                        hideLoading();
                        popResult(mAddressInfo);
//                        }
                    }, throwable -> {
                        hideLoading();

                        Timber.e(throwable, throwable.getMessage());
                    });
        } else {
//            if (poiInfo != null) {
//                RetrofitClient.getInstance().getNewApiService()
//                        .addAddressForm(info.userName, info.mobile, info.detailAddress,
//                                poiInfo.getProvinceCode(), poiInfo.getCityCode(), poiInfo.getAdCode(),
//                                poiInfo.getProvinceName(), poiInfo.getCityName(), poiInfo.getAdName(),
//                                cb_item_choice.isChecked() ? 1 : 0, "家", poiInfo.getLatLonPoint().getLatitude(),
//                                poiInfo.getLatLonPoint().getLongitude(), "3", sexInt)
//                        .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                        .subscribeOn(Schedulers.io())
//                        .observeOn(AndroidSchedulers.mainThread())
//                        .subscribe(result -> {
//                            //判断是否选择了默认地址
//                            if (cb_item_choice.isChecked()) {
//                                info.receiverId = result != null ? result.getData() : 0;
//                                setDefaultSelectAddress(info.receiverId + "", info);
//                            } else {
//                                hideLoading();
//                                final Bundle bundle = new Bundle();
//                                info.receiverId = result != null ? result.getData() : 0;
//                                bundle.putParcelable(EDIT_ADDRESS_INFO, info);
//                                setFragmentResult(Activity.RESULT_OK, bundle);
//                                pop();
//                            }
//                        }, throwable -> {
//                            hideLoading();
//                            Timber.e(throwable, throwable.getMessage());
//                        });
//            } else {
            requestALSAddress(info, autoAddressBean);
//            }
        }
    }

    private void setAddressLocation(AddressInfo info) {
        CurrentAddressInfo currentAddressInfo = new CurrentAddressInfo();
        currentAddressInfo.deliveryAddressInfo = info;
        if (isSaveLocation) {
            resultInfo = info;
            showLoading();
            mAddressViewModel.callAddressChange(this, null, currentAddressInfo);
        } else {
            popResult(info);
        }
    }

    private void requestALSAddress(AddressInfo info, AutoAddressBean autoAddressBean) {
        Map<String, Object> options = new HashMap<>();
        options.put("userName", info.userName);
        options.put("sex", sexInt);
        //options.put("selectCity",cities);
        info.regionCode = autoAddressBean.getAdCode();
        options.put("regionCode", info.regionCode);
        info.regionName = autoAddressBean.getAdName();
        options.put("regionName", info.regionName);
        info.provinceName = autoAddressBean.getProvinceName();
        options.put("provinceName", info.provinceName);
        info.provinceCode = autoAddressBean.getProvinceCode();
        options.put("provinceCode", info.provinceCode);
        options.put("mobile", RSAEncryption.getRSAEncryption(version, publicKey, info.mobile));
        options.put("latitude", info.latitude);
        options.put("longitude", info.longitude);
        info.isDefault = cb_item_choice.isChecked() ? 1 : 0;
        options.put("isDefault", info.isDefault);
        options.put("detailAddress", info.detailAddress);
        info.cityName = autoAddressBean.getCityName();
        options.put("cityName", info.cityName);
        info.cityCode = autoAddressBean.getCityCode();
        options.put("cityCode", info.cityCode);
        info.addressLabel = StringUtil.isEmpty(labelLocation) ? "" : labelLocation;
        options.put("addressLabel", info.addressLabel);

        RetrofitClient.getInstance().getNewApiService()
                /*.addAddressForm(info.userName, info.mobile, info.detailAddress,
                        autoAddressBean.getProvinceCode(), autoAddressBean.getCityCode(), autoAddressBean.getAdCode(),
                        autoAddressBean.getProvinceName(), autoAddressBean.getCityName(), autoAddressBean.getAdName(),
                        cb_item_choice.isChecked() ? 1 : 0, "家", info.latitude,
                        info.longitude, "3", sexInt, cities)*/
                .addAddressJson(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    //判断是否选择了默认地址
                    info.receiverId = result != null ? result.getData() : 0;

//                    if (cb_item_choice.isChecked()) {
//                        setDefaultSelectAddress(info.receiverId + "", info, false);
//                    } else {
                    hideLoading();
                    setAddressLocation(info);
//                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 设置默认选择地址
     */
    private void setDefaultSelectAddress(String receiverId, AddressInfo info, boolean isUpdate) {
        RetrofitClient.getInstance().getNewApiService()
                .setDefaultdress(receiverId)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result1 -> {
                    hideLoading();
                    if (isUpdate) {
                        popResult(info);
                    } else {
                        setAddressLocation(info);
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void popResult(AddressInfo info) {
        final Bundle bundle = new Bundle();
        bundle.putParcelable(EDIT_ADDRESS_INFO, info);
        setFragmentResult(Activity.RESULT_OK, bundle);
        pop();
    }

    @Override
    public void onPoiSearched(PoiResult poiResult, int i) {
        if (i == 1000 && poiResult != null) {
            ArrayList<PoiItem> poiItems = poiResult.getPois();
            autoAddressBean = new AutoAddressBean();
            if (poiItems != null && poiItems.size() > 0) {
                for (PoiItem item : poiItems) {
                    autoAddressBean.setProvinceCode(item.getProvinceCode());
                    autoAddressBean.setCityCode(item.getAdCode().substring(0, 4) + "00");
                    autoAddressBean.setAdCode(item.getAdCode());
                    autoAddressBean.setProvinceName(item.getProvinceName());
                    autoAddressBean.setCityName(item.getCityName());
                    autoAddressBean.setAdName(item.getAdName());
                    if (mRegionTV != null) {
                        mRegionTV.setText(item.getTitle());
                    }
                    if (!StringUtil.isEmpty(item.getSnippet())) {
                        if (address_poi != null) {
                            address_poi.setVisibility(View.VISIBLE);
                            address_poi.setText(item.getSnippet());
                        }
                    }
                    verifyInput();
                }
            }
        }
    }

    @Override
    public void onPoiItemSearched(PoiItem poiItem, int i) {

    }

    public void checkIsIntersection(AddressInfo info) {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", shopId);
        options.put("companyId", "2100001");
        options.put("paltformId", "4");
        if (info != null) {
            options.put("longitude", info.longitude);
            options.put("latitude", info.latitude);
        } else {
            options.put("longitude", "0");
            options.put("latitude", "0");
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getDistance(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if ("false".equals(result)) {
                        confirmCancelSettlement();
                    } else {
                        saveAddress();
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 返回确认弹框
     */
    protected void confirmCancelSettlement() {
        new PromptNewPopup(getContext()).setImg()
                .setContent("您的地址超出商家配送范围了哦")
                .setLeftText("调整地址")
                .setRightText("仍然保存")
                .withLeftClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                    }
                })
                .withRightClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        saveAddress();
                    }
                })
                .showPopupWindow();
    }

    class LocationItemAdapter extends BaseQuickAdapter<LocationNameBean, BaseViewHolderExt> {
        public LocationItemAdapter(@Nullable List<LocationNameBean> data) {
            super(R.layout.delivery_location_tag, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, LocationNameBean item) {
            helper.setText(R.id.tv_name, item.getName());
            helper.setBackgroundRes(R.id.ll_location_tag, item.isSelect ? R.drawable.bg_cfe9ff_r34 : R.drawable.bg_f3f5f6_r34);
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

                private DiyAddressTagPopup diyAddressTagPopup;

                @Override
                public void onClick(View view) {
                    if (isAddDiyTag) {
                        if (diyAddressTagPopup == null) {
                            diyAddressTagPopup = new DiyAddressTagPopup(getContext());
                            diyAddressTagPopup.setOnSuccessListener(new DiyAddressTagPopup.OnSuccessListener() {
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
                        if (!diyAddressTagPopup.isShowing()) {
                            //显示窗口 设置layout在PopupWindow中显示的位置
                            diyAddressTagPopup.showPopupWindow();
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
}
