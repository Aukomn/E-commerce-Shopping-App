package com.yijiago.ecstore.popup;

import android.content.Context;
import android.text.TextUtils;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.view.animation.Animation;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.bean.AddressListItem;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.location.LocationAddressInfo;
import com.yijiago.ecstore.location.LocationManager;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

/**
 *首页手动选择地址
 */
public class SelectAddressPopup extends BasePopupWindow {

    AddressItemAdapter addressItemAdapter;
    OnSelectAddressListener onSelectListener;
    NestedScrollView ns_address_list;
    TextView tv_no_address;

    public SelectAddressPopup(Context context) {
        super(context);

        setOutSideDismiss(false);
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_select_address);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getDefaultScaleAnimation(true);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getDefaultScaleAnimation(false);
    }

    public void setOnSelectAddressListener(OnSelectAddressListener onSelectListener) {
        this.onSelectListener = onSelectListener;
    }

    private void initView() {
        ns_address_list = findViewById(R.id.ns_address_list);
        RecyclerView rv_address_list = findViewById(R.id.rv_address_list);
        tv_no_address = findViewById(R.id.tv_no_address);
        addressItemAdapter = new AddressItemAdapter(null);
        rv_address_list.setAdapter(addressItemAdapter);
        findViewById(R.id.cancel).setOnClickListener(onClickListener);

        setDismiss(true);

        getAddressList();
    }

    private void getAddressList() {
        RetrofitClient.getInstance().getNewApiService()
                .getAllAddressForm("3")
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<AddressListItem> infos = result.getData();
                    if(infos != null && infos.size() > 0){
                        addressItemAdapter.setNewData(infos);
                        tv_no_address.setVisibility(View.GONE);
                        ns_address_list.setVisibility(View.VISIBLE);
                    }else {
                        tv_no_address.setVisibility(View.VISIBLE);
                        ns_address_list.setVisibility(View.GONE);
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    View.OnClickListener onClickListener = v -> {
        switch (v.getId()) {
            case R.id.cancel:
                dismiss();
                break;
        }
    };

    protected void setDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
    }

    class AddressItemAdapter extends BaseQuickAdapter<AddressListItem, BaseViewHolderExt> {
        public AddressItemAdapter(@Nullable List<AddressListItem> data) {
            super(R.layout.popup_select_address_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, AddressListItem item) {
            helper.setText(R.id.tv_address_name, item.getDetailAddress())
                    .setOnClickListener(R.id.rl_item, view -> {
                        helper.setChecked(R.id.cb_item_choice, true);
                        ShareInfo info = ShareInfo.getInstance();
                        LocationAddressInfo addressInfo = new LocationAddressInfo();
                        addressInfo.address = item.getDetailAddress();
                        addressInfo.latLng = new LatLng(item.getLatitude(), item.getLongitude());
                        addressInfo.error = LocationManager.ERROR_NOT;
                        info.setLocationAddressInfo(addressInfo);
                        dismiss();
                        onSelectListener.onSelectSuccess();
                    }).setOnClickListener(R.id.cb_item_choice, view -> {
                        helper.setChecked(R.id.cb_item_choice, true);
                        ShareInfo info = ShareInfo.getInstance();
                        LocationAddressInfo addressInfo = new LocationAddressInfo();
                        addressInfo.address = item.getDetailAddress();
                        addressInfo.latLng = new LatLng(item.getLatitude(), item.getLongitude());
                        addressInfo.error = LocationManager.ERROR_NOT;
                        info.setLocationAddressInfo(addressInfo);
                        dismiss();
                        onSelectListener.onSelectSuccess();
                    });
        }
    }

    public interface OnSelectAddressListener {
        void onSelectSuccess();
    }

}