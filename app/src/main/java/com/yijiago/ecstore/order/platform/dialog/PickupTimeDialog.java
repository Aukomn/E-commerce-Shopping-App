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
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.order.o2ohome.dialog.DeliveryTimeListDialog;
import com.yijiago.ecstore.order.platform.bean.PickUpTimeBean;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.AppBaseContainer;
import com.yijiago.ecstore.widget.dialog.BaseDialog;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class PickupTimeDialog extends BaseDialog {
    private RecyclerView rvCatalogue;
    private RecyclerView rvCatalogueContent;

    private List<String> catalogueList = new ArrayList<>();;

    private Map<String, List<String>> hashMap = new HashMap<>();

    private CatalogueAdapter catalogueAdapter;
    private static CatalogueContentAdapter catalogueContentAdapter;

    private int selectTodayItem = 0;
    private int selectTimeItem = -1;

    public PickupTimeDialog(Context context) {
        super(context);
        listHomePickupTime();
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
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_pickup_time_list, parent, false);
        view.findViewById(R.id.iv_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PickupTimeDialog.this.dismiss();
            }
        });

        rvCatalogue = view.findViewById(R.id.rv_catalogue);
        rvCatalogueContent = view.findViewById(R.id.rv_catalogue_content);

        catalogueAdapter = new CatalogueAdapter(null);
        rvCatalogue.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        rvCatalogue.setAdapter(catalogueAdapter);

        catalogueAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                selectTodayItem = position;
                String labelName = (String) adapter.getData().get(position);
                if (!TextUtils.isEmpty(labelName) && hashMap.containsKey(labelName)) {
                    catalogueContentAdapter.setNewData(hashMap.get(labelName));
                }
                catalogueAdapter.notifyDataSetChanged();
            }
        });

        catalogueContentAdapter = new CatalogueContentAdapter(null);
        rvCatalogueContent.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        rvCatalogueContent.setAdapter(catalogueContentAdapter);

        catalogueContentAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int position) {
                String labelName = catalogueList.get(selectTodayItem);
                String time = (String) baseQuickAdapter.getData().get(position);
                selectTimeItem = position;
                catalogueContentAdapter.notifyDataSetChanged();
                callBack.onCallBack(labelName, time);
                dismiss();
            }
        });

        return view;
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }

    private void listHomePickupTime() {
        DialogUtil.showLoadingDialog(getContext());
        RetrofitClient.getInstance().getNewApiService()
                .listHomePickupTime()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(dataBean -> {
                    DialogUtil.dismissLoadingDialog();

                    if(dataBean != null && dataBean.getData() != null){
                        List<PickUpTimeBean.ListDate> listDate = dataBean.getData().getListDate();
                        for (int i = 0; i < listDate.size(); i++) {
                            PickUpTimeBean.ListDate optionalBean = listDate.get(i);
                            if (!TextUtils.isEmpty(optionalBean.getDateStr())) {
                                catalogueList.add(optionalBean.getDateStr());
                                hashMap.put(optionalBean.getDateStr(), optionalBean.getRangeTimes());
                            }
                        }
                        catalogueAdapter.setNewData(catalogueList);
                        if (catalogueList.size() > 0 && hashMap.containsKey(catalogueList.get(0))) {
                            catalogueContentAdapter.setNewData(hashMap.get(catalogueList.get(0)));
                        }
                    }

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    class CatalogueAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {

        public CatalogueAdapter(@Nullable List<String> data) {
            super(R.layout.dialog_delivery_time_list_item_1, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, String item) {
            holder.setText(R.id.tv_content, item);
            if (holder.getLayoutPosition() == selectTodayItem) {
                holder.setBackgroundColor(R.id.ll_time, getContext().getResources().getColor(R.color.white));
            } else {
                holder.setBackgroundColor(R.id.ll_time, getContext().getResources().getColor(R.color.color_f8f8f8));
            }
        }
    }

    class CatalogueContentAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {

        public CatalogueContentAdapter(@Nullable List<String> data) {
            super(R.layout.dialog_pickup_time_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, String item) {
            holder.setText(R.id.tv_time, item);
            if (holder.getLayoutPosition() == selectTimeItem) {
                holder.setGone(R.id.iv_desc, true);
            } else {
                holder.setGone(R.id.iv_desc, false);
            }
        }
    }

    private UpdateTimeCallBack callBack;

    public void setUpdateTimeCallBack(UpdateTimeCallBack callBack) {
        this.callBack = callBack;
    }

    public interface UpdateTimeCallBack {
        void onCallBack(String data, String time);
    }


}
