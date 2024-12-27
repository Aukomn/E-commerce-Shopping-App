package cn.walmart.app.wemother.address.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.wemother.address.bean.AddressInfo;
import cn.walmart.app.wemother.address.bean.AddressListBean;
import cn.walmart.app.wemother.address.bean.AddressListItem;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemutil.constant.SysGlobal;
import cn.walmart.app.order.platform.bean.AddressVO;
import cn.walmart.app.popup.PromptPopup;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemother.AddressEditFragment;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.YJGEmptyView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/10 11:48
 * @description : 收货地址管理 - 地址列表
 */
public class AddressManagerFragment extends BaseFragment {

    //传递的地址id
    public static final String ADDRESS_RECEIVERID = "com.yijiago.ADDRESS_RECEIVERID";
    public static final String STOREID = "storeId";
    //要编辑的地址信息
    public static final String SELECT_ADDRESS_INFO = "com.yijiago.SELECT_ADDRESS_INFO";
    static final int TYPE_NORMAL = 0;
    @BindView(R.id.rv_address_list)
    RecyclerView mAddressListRV;

    //超出的配送地址
    @BindView(R.id.rv_address_empty_list)
    RecyclerView rv_address_empty_list;
    @BindView(R.id.ll_empty_list)
    LinearLayout ll_empty_list;

    //可配送的地址
    private final List<AddressListItem> addressVOList1 = new ArrayList<>();
    //超出的配送地址
    private final List<AddressListItem> addressVOList2 = new ArrayList<>();

    private List<AddressVO> mAllAddressVOList;
    private AddressItemAdapter mAddressItemAdapter;
    private AddressEmptyItemAdapter addressEmptyItemAdapter;
    private String receiverId = "";//传递的地址id从订单确认页面
    private String storeId;

    public static AddressManagerFragment newInstance(@Nullable String receiverId) {
        final Bundle bundle = new Bundle();
        bundle.putString(ADDRESS_RECEIVERID, receiverId);

        AddressManagerFragment addressManagerFragment = new AddressManagerFragment();
        addressManagerFragment.setArguments(bundle);

        return addressManagerFragment;
    }

    public static AddressManagerFragment newInstance(@Nullable String receiverId, String storeId) {
        final Bundle bundle = new Bundle();
        bundle.putString(ADDRESS_RECEIVERID, receiverId);
        bundle.putString(STOREID, storeId);

        AddressManagerFragment addressManagerFragment = new AddressManagerFragment();
        addressManagerFragment.setArguments(bundle);

        return addressManagerFragment;
    }

    @OnClick({R.id.iv_goback, R.id.btn_add_address})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.btn_add_address:
                doAddAddress();
                break;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_address_manager;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .statusBarDarkFont(true)
                .statusBarColor(R.color.color_transparent)
                .init();

        if (getArguments() != null) {
            receiverId = getArguments().getString(ADDRESS_RECEIVERID);
            storeId = getArguments().getString(STOREID);
        }
//        if (storeId != null) {
//            getAddressListInfo2();
//        } else {
//            getAddressListInfo();
//        }
        getAddressListInfo2();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        final Bundle arguments = getArguments();
        if (arguments != null) {
            receiverId = getArguments().getString(ADDRESS_RECEIVERID);
            storeId = getArguments().getString(STOREID);
        }
        ll_empty_list.setVisibility(View.GONE);
        mAddressItemAdapter = new AddressItemAdapter(null);
        mAddressItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            final AddressListItem item = mAddressItemAdapter.getItem(position);
            switch (view.getId()) {
                case R.id.tv_edit_address:
                    doEditAddress(item);
                    break;
                case R.id.tv_delete:
                    if (!TextUtils.isEmpty(receiverId)) {
                        ToastUtil.alertCenter(getActivity(), "选择地址时候不支持删除");
                        return;
                    }
                    doRemoveAddress(item);
                    break;
                case R.id.ly_address_item:
                    //目前只有订单确认页面需要点击item的操作
                    if (!TextUtils.isEmpty(receiverId)) {
                        saveReceiveAddressTime(item);
                    }
                    break;
            }
        });
        mAddressListRV.setLayoutManager(new LinearLayoutManager(getContext()));
        mAddressListRV.setAdapter(mAddressItemAdapter);


        addressEmptyItemAdapter = new AddressEmptyItemAdapter(null);
        addressEmptyItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            final AddressListItem item = addressEmptyItemAdapter.getItem(position);
            switch (view.getId()) {
                case R.id.tv_delete:
                    if (!TextUtils.isEmpty(receiverId)) {
                        ToastUtil.alertCenter(getActivity(), "选择地址时候不支持删除");
                        return;
                    }
                    doRemoveAddress(item);
                    break;
            }
        });

        rv_address_empty_list.setLayoutManager(new LinearLayoutManager(getContext()));
        rv_address_empty_list.setAdapter(addressEmptyItemAdapter);

//        if (storeId != null) {
//            getAddressListInfo2();
//        } else {
//            getAddressListInfo();
//        }
//        getAddressListInfo2();
    }

    private void doEditAddress(AddressListItem item) {
        final AddressInfo addressInfo = new AddressInfo();
        try {
            addressInfo.receiverId = Long.parseLong(item.getId());
        } catch (NumberFormatException e) {
            Timber.e(e, e.getMessage());
        }
        addressInfo.userName = item.getUserName();
        addressInfo.address = item.getCityName();
        addressInfo.detailAddress = item.getDetailAddress();
        addressInfo.mobile = item.getMobile();
        addressInfo.isDefault = item.getIsDefault();
        addressInfo.latitude = item.getLatitude();
        addressInfo.longitude = item.getLongitude();
        addressInfo.provinceName = item.getProvinceName();
        addressInfo.cityName = item.getCityName();
        addressInfo.regionName = item.getRegionName();
        addressInfo.provinceCode = item.getProvinceCode();
        addressInfo.cityCode = item.getCityCode();
        addressInfo.regionCode = item.getRegionCode();
        addressInfo.sex = "1".equals(item.getSex()) ? 1 : 0;
        start(AddressEditFragment.newInstance(addressInfo));
    }

    private void doAddAddress() {
        startForResult(AddressEditFragment.newInstance(null), Activity.RESULT_OK);
    }

//    @SuppressLint("CheckResult")
//    private void getAddressListInfo() {
//        showLoading();
//
//        RetrofitClient.getInstance().getNewApiService()
//                .getAllAddressForm("3")
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    hideLoading();
//                    bindAddressInfo(result.getData());
//                }, throwable -> {
//                    hideLoading();
//
//                    Timber.e(throwable, throwable.getMessage());
//                });
//
//    }

    @SuppressLint("CheckResult")
    private void getAddressListInfo2() {
        showLoading();
        Observable<AddressListBean> observable;
        if (!TextUtils.isEmpty(storeId)) {
            observable = RetrofitClient.getInstance().getNewApiService().getAllAddressForm(storeId, "1", "3000");
        } else {
            observable = RetrofitClient.getInstance().getNewApiService().getAllAddressForm3("3000");
        }
        observable.compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    bindAddressInfo(result.getData());
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void bindAddressInfo(List<AddressListItem> addressVOList) {
        addressVOList1.clear();
        addressVOList2.clear();
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        if (addressVOList.size() <= 0) {
            mAddressItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ADDRESS_MANAGER));
            ll_empty_list.setVisibility(View.GONE);
            layoutParams.topMargin = 400;
            mAddressListRV.setLayoutParams(layoutParams);
        } else {
            layoutParams.topMargin = 0;
            mAddressListRV.setLayoutParams(layoutParams);
        }

//        for (int i = 0; i < addressVOList.size(); i++) {
//            if (addressVOList.get(i).getIsAvailable() != null) {
//                if (addressVOList.get(i).getIsAvailable().equals("1")) {
//                    addressVOList1.add(addressVOList.get(i));
//                } else {
//                    addressVOList2.add(addressVOList.get(i));
//                }
//            } else {
//                addressVOList1.add(addressVOList.get(i));
//            }
//        }
        for (AddressListItem listItem : addressVOList) {
            if (listItem.getIsAvailable() != null) {
                if ("1".equals(listItem.getIsAvailable())) {
                    addressVOList1.add(listItem);
                } else {
                    addressVOList2.add(listItem);
                }
            } else {
                addressVOList1.add(listItem);
            }
        }
        mAddressItemAdapter.setNewData(addressVOList1);
        if (addressVOList2.size() > 0) {
            ll_empty_list.setVisibility(View.VISIBLE);
            addressEmptyItemAdapter.setNewData(addressVOList2);
        } else {
            ll_empty_list.setVisibility(View.GONE);
        }
    }

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        if (!TextUtils.isEmpty(receiverId)) {
            if (resultCode == Activity.RESULT_OK) {
                try {
                    AddressInfo addressInfo = data.getParcelable(AddressEditFragment.EDIT_ADDRESS_INFO);
                    AddressListItem addressListItem = new AddressListItem();
                    addressListItem.setId(addressInfo.receiverId + "");
                    saveReceiveAddressTime(addressListItem);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void doRemoveAddress(AddressListItem addressVO) {
        final String id = addressVO.getId();

        PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("确定删除地址？");
        promptPopup.withConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLoading();

                RetrofitClient.getInstance().getNewApiService()
                        .deleteAddressForm(id, "3")
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(result -> {
                            hideLoading();
//                            getAddressListInfo();
                            getAddressListInfo2();
                        }, throwable -> {
                            hideLoading();

                            Timber.e(throwable, throwable.getMessage());
                        });

            }
        }, true);
        promptPopup.showPopupWindow();
    }

    /**
     * 保存收货地址
     */
    @SuppressLint("CheckResult")
    private void saveReceiveAddressTime(AddressListItem receiver) {
        if (receiver == null) {
            return;
        }
        DialogUtil.showLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        options.put("platformId", SysGlobal.PLATFORM_3);
        options.put("receiverId", receiver.getId());
        RetrofitClient.getInstance().getNewApiService()
                .saveReceiveAddressTime(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(selfBeanList -> {
                    DialogUtil.dismissLoadingDialog();
                    if(selfBeanList.isSuccessful()){
                        Bundle bundle = new Bundle();
                        bundle.putParcelable(SELECT_ADDRESS_INFO, receiver);
                        setFragmentResult(Activity.RESULT_OK, bundle);
                        pop();
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    class AddressItemAdapter extends BaseQuickAdapter<AddressListItem, BaseViewHolderExt> {
        public AddressItemAdapter(@Nullable List<AddressListItem> data) {
            super(R.layout.fragment_address_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, AddressListItem item) {
            helper.setVisible(R.id.iv_default_address, !TextUtils.isEmpty(receiverId) && receiverId.equals(item.getId()))
//                    .setVisible(R.id.tv_delete, TextUtils.isEmpty(receiverId))
                    .setText(R.id.tv_address, item.getDetailAddress())
                    .setText(R.id.tv_nickname, item.getUserName())
                    .setText(R.id.tv_mobile, item.getMobile())
                    .setVisible(R.id.is_default_address, item.getIsDefault() == 1)
                    .addOnClickListener(R.id.ly_address_item, R.id.tv_edit_address, R.id.tv_delete);
        }
    }

    class AddressEmptyItemAdapter extends BaseQuickAdapter<AddressListItem, BaseViewHolderExt> {
        public AddressEmptyItemAdapter(@Nullable List<AddressListItem> data) {
            super(R.layout.fragment_address_list_empty_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, AddressListItem item) {
            helper.setVisible(R.id.iv_default_address, !TextUtils.isEmpty(receiverId) && receiverId.equals(item.getId()))
//                    .setVisible(R.id.tv_delete, TextUtils.isEmpty(receiverId))
                    .setText(R.id.tv_address, item.getDetailAddress())
                    .setText(R.id.tv_nickname, item.getUserName())
                    .setText(R.id.tv_mobile, item.getMobile())
                    .setVisible(R.id.is_default_address, item.getIsDefault() == 1)
                    .addOnClickListener(R.id.ly_address_item, R.id.tv_edit_address, R.id.tv_delete);
        }
    }


}
