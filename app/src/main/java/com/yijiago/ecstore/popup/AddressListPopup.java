package com.yijiago.ecstore.popup;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.bean.AddressListItem;
import com.yijiago.ecstore.address.fragment.AddressEditFragment;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.order.aftersales.bean.AfterSalesLogisticsBean;
import com.yijiago.ecstore.order.platform.fragment.ReasonCancellation;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.Date;
import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

/**
 * 收获地址列表
 */
public class AddressListPopup extends BasePopupWindow {


    RecyclerView mAddressListRV;

    AddressItemAdapter mAddressItemAdapter;

    BaseFragment mFragment;

    Context mContext;


    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.iv_close:
                    dismiss();
                    break;
                case R.id.address_create:
                    mFragment.startForResult(AddressEditFragment.newInstance(null), Activity.RESULT_OK);
                    dismiss();
                    break;
            }
        }
    };

    public AddressListPopup(Context context, BaseFragment mFragment) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_address_list);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
    }

    private void initViews() {

        mAddressItemAdapter = new AddressItemAdapter(null);
        mAddressItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            final AddressListItem item = mAddressItemAdapter.getItem(position);
            switch (view.getId()) {
                case R.id.ly_address_item:
                    for (AddressListItem listItem : mAddressItemAdapter.getData()) {
                        listItem.setIsDefault(0);
                    }
                    item.setIsDefault(1);
                    mAddressItemAdapter.notifyDataSetChanged();
                    onItemListener.onItem(item);
                    dismiss();
                    break;
            }
        });
        mAddressItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ADDRESS_MANAGER));

        mAddressListRV = findViewById(R.id.rv_address_list);
        mAddressListRV.setAdapter(mAddressItemAdapter);

        findViewById(R.id.iv_close).setOnClickListener(onClickListener);
        findViewById(R.id.address_create).setOnClickListener(onClickListener);
        getAddressListInfo();
    }

    @SuppressLint("CheckResult")
    private void getAddressListInfo() {
        RetrofitClient.getInstance().getNewApiService()
                .getAllAddressForm3("2100001")
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    bindAddressInfo(result.getData());
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void bindAddressInfo(List<AddressListItem> addressVOList) {
        if (addressVOList.size() <= 0) {
            return;
        }
        mAddressItemAdapter.setNewData(addressVOList);
    }

    class AddressItemAdapter extends BaseQuickAdapter<AddressListItem, BaseViewHolderExt> {
        public AddressItemAdapter(@Nullable List<AddressListItem> data) {
            super(R.layout.popup_address_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, AddressListItem item) {
            helper.setText(R.id.tv_address, item.getDetailAddress())
                    .setImageDrawable(R.id.iv_default_address, mContext.getResources().getDrawable(item.getIsDefault() == 1 ? R.mipmap.tick : R.mipmap.ic_position))
                    .setText(R.id.tv_nickname, item.getUserName())
                    .setText(R.id.tv_mobile, item.getMobile())
                    .addOnClickListener(R.id.ly_address_item);
        }
    }

    OnItemListener onItemListener;

    public void setOnSuccessListener(OnItemListener onItemListener) {
        this.onItemListener = onItemListener;
    }

    public interface OnItemListener {
        void onItem(AddressListItem item);
    }

}
