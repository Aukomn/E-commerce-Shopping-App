package com.yijiago.ecstore.order.groupbuy.dialog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.Log;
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
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.order.groupbuy.bean.MerchantSelfBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.LogUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.AppBaseContainer;
import com.yijiago.ecstore.widget.dialog.BaseDialog;
import com.yijiago.ecstore.widget.dialog.NewBaseDialog;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: UpdateShipperInfoDialog
 * Description: 选择自提地址信息弹框
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.groupbuy.dialog
 * @date 2021/6/27 10:33 PM
 */
public class SelectShipperPointDialog extends NewBaseDialog {
    private UpdateCallBack callBack;
    private RecyclerView recyclerView;
    private LinearLayout llGlobalEmpty;

    private ShipperAddressAdapter addressAdapter;
    private int mSelectSelfPositionId=0;
    private int id = 0;

    public SelectShipperPointDialog(Context context, String storeId, int selfPositionId) {
        super(context);
        mSelectSelfPositionId = selfPositionId;
        getSettlementWithCheckStore(storeId);
    }

    /**
     * 订单id
     */
    public void setOrderId(int id) {
        this.id = id;
    }

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {
        parent.setBackgroundColor(Color.TRANSPARENT);
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_update_shipper_point, parent, false);

        //关闭
        view.findViewById(R.id.iv_close).setOnClickListener(view12 -> {
            SelectShipperPointDialog.this.dismiss();
        });

        recyclerView = view.findViewById(R.id.recycler_view);
        llGlobalEmpty = view.findViewById(R.id.ll_global_empty);
        addressAdapter = new ShipperAddressAdapter(null, mSelectSelfPositionId);
        addressAdapter.setOnItemChildClickListener(getOnItemChildClickListener());
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_eeeeee)
                .sizeResId(R.dimen.dp_1)
                .margin(38, 25)
                .showLastDivider()
                .build());
        recyclerView.setAdapter(addressAdapter);
        return view;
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
        params.height = (int) (ScreenUtil.getDisplayHeight() * 0.55);
    }

    /**
     * 自提点列表数据
     */
    @SuppressLint("CheckResult")
    private void getSettlementWithCheckStore(String storeId) {
        if (TextUtils.isEmpty(storeId)) {
            return;
        }
        DialogUtil.showLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", storeId);
        RetrofitClient.getInstance().getNewApiService()
                .getMerchantSelfPosition(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(selfBeanList -> {
                    DialogUtil.dismissLoadingDialog();
                    recyclerView.setVisibility(View.VISIBLE);
                    llGlobalEmpty.setVisibility(View.GONE);
                    addressAdapter.setNewData(selfBeanList);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    recyclerView.setVisibility(View.GONE);
                    llGlobalEmpty.setVisibility(View.VISIBLE);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * item 点击事件
     */
    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.ll_root_layout:
                    MerchantSelfBean item = addressAdapter.getItem(position);
                    if (item != null) {
                        savePickUpInfo(item);
                    }
                    break;
            }
        };
    }

    /**
     * 保存自提点信息
     */
    @SuppressLint("CheckResult")
    private void savePickUpInfo(MerchantSelfBean item) {
        DialogUtil.showLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        options.put("pickupAddressId", item.getSelfPositionId());
        options.put("id", id);
        RetrofitClient.getInstance().getNewApiService()
                .savePickUpInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(selfBeanList -> {
                    DialogUtil.dismissLoadingDialog();
                    if (callBack != null && item != null) {
                        callBack.onCallBack(item);
                    }
                    dismiss();
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    ToastUtil.alert(getContext(), throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 自提点地址适配器
     */
    static class ShipperAddressAdapter extends BaseQuickAdapter<MerchantSelfBean, BaseViewHolderExt> {
        private int mSelectSelfPositionId;

        public ShipperAddressAdapter(@Nullable List<MerchantSelfBean> data, int selectSelfPositionId) {
            super(R.layout.dialog_update_shipper_point_item, data);
            this.mSelectSelfPositionId = selectSelfPositionId;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, MerchantSelfBean selfStation) {
            //店铺名
            if (!TextUtils.isEmpty(selfStation.getPositionName())) {
                holder.setText(R.id.tv_shop_name, selfStation.getPositionName());
                holder.setVisible(R.id.tv_shop_name, true);
            } else {
                holder.setVisible(R.id.tv_shop_name, false);
            }

            //选中状态
            holder.setChecked(R.id.checkbox, mSelectSelfPositionId == selfStation.getSelfPositionId());

            //店铺地址信息
            if (!TextUtils.isEmpty(selfStation.getPositionAddress())) {
                holder.setText(R.id.tv_shop_address, selfStation.getPositionAddress());
                holder.setVisible(R.id.tv_shop_address, true);
            } else {
                holder.setVisible(R.id.tv_shop_address, false);
            }

            //添加点击事件
            holder.addOnClickListener(R.id.ll_root_layout);
        }
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }

    public void setUpdateCallBack(UpdateCallBack callBack) {
        this.callBack = callBack;
    }

    public interface UpdateCallBack {
        void onCallBack(MerchantSelfBean selfBean);
    }
}
