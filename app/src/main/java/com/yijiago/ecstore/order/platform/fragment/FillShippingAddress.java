package com.yijiago.ecstore.order.platform.fragment;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.fragment.MapFragment;
import com.yijiago.ecstore.address.model.PoiInfo;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.search.fragment.NewPlatformSearchResultFragment;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.StateButton;

import butterknife.BindView;
import butterknife.OnClick;
import butterknife.OnTextChanged;
import me.yokeyword.fragmentation.SupportFragment;

public class FillShippingAddress extends BaseFragment {

    public static final int REQUEST_CODE_READ_CONTRACT = 10;

    @BindView(R.id.et_name)
    EditText et_name;
    @BindView(R.id.et_phone)
    EditText et_phone;
    @BindView(R.id.et_house_number)
    EditText et_house_number;
    @BindView(R.id.tv_address)
    TextView tv_address;
    @BindView(R.id.address_poi)
    TextView address_poi;
    @BindView(R.id.save_btn)
    StateButton mActionBtn;

    PoiInfo poiInfo;


    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f7f7)
                .init();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fill_shipping_address;
    }

    @OnClick({R.id.iv_goback, R.id.fl_contact, R.id.fr_address, R.id.save_btn})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.fl_contact:
                choiceContractInfo();
                break;
            case R.id.fr_address:
                //选择地址
                startForResult(new MapFragment(), MapFragment.TYPE_SELECT_POI);
                break;
            case R.id.save_btn:
                String name = et_name.getText().toString().trim();
                String phone = et_phone.getText().toString().trim();
                String address = tv_address.getText().toString().trim();
                String poi = address_poi.getText().toString().trim();
                String house_number = et_house_number.getText().toString().trim();
                start(DoorToPickup.newInstance(name, phone, address, poi, house_number), SupportFragment.SINGLETASK);
                break;
            default:
                break;
        }

    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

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

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        if (data == null) {
            return;
        }
        if (resultCode == MapFragment.TYPE_SELECT_POI) {
            poiInfo = data.getParcelable(MapFragment.POI);
            if (poiInfo != null) {
                //view空指针是AddressSearchFragment页面pop引起，已处理
                if (tv_address != null) {
                    tv_address.setText(poiInfo.poiItem.getTitle());
                }
                if (!StringUtil.isEmpty(poiInfo.poiItem.getSnippet())) {
                    if (address_poi != null) {
                        address_poi.setVisibility(View.VISIBLE);
                        address_poi.setText(poiInfo.poiItem.getSnippet());
                    }
                }
                verifyInput();
            }
        }
    }

    @OnTextChanged({R.id.et_name, R.id.et_phone, R.id.et_house_number, R.id.tv_address})
    void onNameTextChanged(CharSequence s, int start, int before, int count) {
        verifyInput();
    }

    private void verifyInput() {
        final String name = et_name.getText().toString().trim();
        final String phone = et_phone.getText().toString().trim();
        final String address = tv_address.getText().toString().trim();
        final String house_number = et_house_number.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            mActionBtn.setEnabled(false);
            return;
        }

        if (TextUtils.isEmpty(phone) || phone.length() != 11) {
            mActionBtn.setEnabled(false);
            return;
        }

        if (TextUtils.isEmpty(address)) {
            mActionBtn.setEnabled(false);
            return;
        }

        if (TextUtils.isEmpty(house_number)) {
            mActionBtn.setEnabled(false);
            return;
        }

        mActionBtn.setEnabled(true);
    }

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

                et_phone.setText(mobile);
                et_name.setText(name);
            }
        }

        if (cursor != null) {
            cursor.close();
        }
    }


    private void choiceContractInfo() {
        final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                .with(getView(), "权限被拒绝，请授权后使用")
                .withOpenSettingsButton(R.string.str_opening)
                .build();

        Dexter.withActivity(getActivity())
                .withPermission(Manifest.permission.READ_CONTACTS)
                .withListener(new CompositePermissionListener(new BasePermissionListener() {
                    @Override
                    public void onPermissionGranted(PermissionGrantedResponse response) {
                        super.onPermissionGranted(response);

                        Intent intent = new Intent();
                        intent.setAction(Intent.ACTION_PICK);
                        intent.addCategory(Intent.CATEGORY_DEFAULT);
                        intent.setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);

                        startActivityForResult(intent, REQUEST_CODE_READ_CONTRACT);
                    }
                }, snackbarOnDeniedPermissionListener))
                .check();
    }

}
