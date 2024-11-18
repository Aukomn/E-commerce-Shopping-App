package com.yijiago.ecstore.order.platform.dialog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.bean.AddressInfo;
import com.yijiago.ecstore.address.bean.AddressListItem;
import com.yijiago.ecstore.address.fragment.AddressEditFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.order.groupbuy.bean.MerchantSelfBean;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.widget.AppBaseContainer;
import com.yijiago.ecstore.widget.dialog.BaseDialog;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: UpdateShipperInfoDialog
 * Description: 选择收货地址信息弹框
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.groupbuy.dialog
 * @date 2021/6/27 10:33 PM
 */
public class SelectReceiveAddressDialog extends BaseDialog {
    private ReceiveAddressCallBack callBack;
    private RecyclerView recyclerView;
    private LinearLayout llGlobalEmpty;

    private ReceiveAddressAdapter addressAdapter;
    private static String mReceiverId = "";

    public SelectReceiveAddressDialog(Context context, String receiverId) {
        super(context);
        mReceiverId = receiverId;
    }

    @Override
    public void onConfigure(Window window, AppBaseContainer.LayoutParams contentViewLayoutParams) {
        //设置位置在屏幕底部
        window.setGravity(Gravity.BOTTOM);
        //设置弹入弹出动画
        window.setWindowAnimations(R.style.Theme_dialog_loading);
        //设置为全屏dialog
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
    }

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {
        parent.setBackgroundColor(Color.TRANSPARENT);
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_select_receive_address, parent, false);
        view.findViewById(R.id.iv_close).setOnClickListener(view12 -> {
            SelectReceiveAddressDialog.this.dismiss();
        });

        view.findViewById(R.id.btn_add_address).setOnClickListener(view12 -> {
            if (callBack != null) {
                callBack.addReceiveAddress();
            }
        });

        recyclerView = view.findViewById(R.id.recycler_view);
        llGlobalEmpty = view.findViewById(R.id.ll_global_empty);
        addressAdapter = new ReceiveAddressAdapter(null);
        addressAdapter.setOnItemChildClickListener(getOnItemChildClickLitener());
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(addressAdapter);
        getAllAddressFormSecond();
        return view;
    }

    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickLitener() {
        return (adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.checkbox:
                    saveReceiveAddressTime(addressAdapter.getItem(position));
                    break;
            }
        };
    }

    /**
     * 获取收货地址
     */
    @SuppressLint("CheckResult")
    private void getAllAddressFormSecond() {
        DialogUtil.showLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        RetrofitClient.getInstance().getNewApiService()
                .getAllAddressFormSecond(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(receiverList -> {
                    DialogUtil.dismissLoadingDialog();
                    addressAdapter.setNewData(receiverList);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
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
                    if (callBack != null) {
                        callBack.onCallBack();
                    }
                    dismiss();
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    static class ReceiveAddressAdapter extends BaseQuickAdapter<AddressListItem, BaseViewHolderExt> {

        public ReceiveAddressAdapter(@Nullable List<AddressListItem> data) {
            super(R.layout.dialog_select_receive_address_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, AddressListItem receiver) {
            StringBuilder builder = new StringBuilder();
            builder.append(receiver.getProvinceName()).append(" ")
                    .append(receiver.getCityName()).append(" ")
                    .append(receiver.getRegionName()).append(" ")
                    .append(receiver.getDetailAddress());

            if (!TextUtils.isEmpty(builder.toString())) {
                holder.setText(R.id.tv_address, builder.toString());
                holder.setVisible(R.id.tv_address, true);
            } else {
                holder.setVisible(R.id.tv_address, false);
            }

            if (!TextUtils.isEmpty(receiver.getUserName())) {
                holder.setText(R.id.tv_user_name, receiver.getUserName());
                holder.setVisible(R.id.tv_user_name, true);
            } else {
                holder.setVisible(R.id.tv_user_name, false);
            }

            if (!TextUtils.isEmpty(receiver.getMobile())) {
                holder.setText(R.id.tv_mobile, receiver.getMobile());
                holder.setVisible(R.id.tv_mobile, true);
            } else {
                holder.setVisible(R.id.tv_mobile, false);
            }
            if (!TextUtils.isEmpty(mReceiverId) && mReceiverId.equals(receiver.getId())) {
                holder.setChecked(R.id.checkbox, true);
            } else {
                holder.setChecked(R.id.checkbox, false);
            }
            holder.addOnClickListener(R.id.checkbox);
        }
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }

    public void setReceiveAddressCallBack(ReceiveAddressCallBack callBack) {
        this.callBack = callBack;
    }

    public interface ReceiveAddressCallBack {
        void onCallBack();

        void addReceiveAddress();
    }
}
