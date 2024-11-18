package com.yijiago.ecstore.order.platform.dialog;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.order.aftersales.bean.FillLogisticsBean;
import com.yijiago.ecstore.order.platform.bean.ExpressBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.ToastUtil;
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

public class ExpressDeliverySelection2Dialog extends BaseDialog {
    private RecyclerView rv_express_content;

    private List<String> catalogueList = new ArrayList<>();

    private static CatalogueContentAdapter catalogueContentAdapter;

    private String merchantId;

    public ExpressDeliverySelection2Dialog(Context context, String merchantId) {
        super(context);
        this.merchantId = merchantId;
        getExpressList();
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
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_express_delivery_list, parent, false);
        view.findViewById(R.id.iv_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ExpressDeliverySelection2Dialog.this.dismiss();
            }
        });

        rv_express_content = view.findViewById(R.id.rv_express_content);


        catalogueContentAdapter = new CatalogueContentAdapter(null);
        rv_express_content.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        rv_express_content.setAdapter(catalogueContentAdapter);

        catalogueContentAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int position) {
                FillLogisticsBean data = (FillLogisticsBean) baseQuickAdapter.getData().get(position);
                callBack.onCallBack(data);
                dismiss();
            }
        });

        return view;
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }

    private void getExpressList() {
        Map<String, Object> filters = new HashMap<>();
        filters.put("isAvailable", "1");
        filters.put("merchantId", merchantId);
        Map<String, Object> options = new HashMap<>();
        options.put("filters", filters);

        RetrofitClient.getInstance().getNewApiService()
                .getMerchantExpressConfig(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    catalogueContentAdapter.setNewData(result);

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                });
    }

    class CatalogueContentAdapter extends BaseQuickAdapter<FillLogisticsBean, BaseViewHolderExt> {

        public CatalogueContentAdapter(@Nullable List<FillLogisticsBean> data) {
            super(R.layout.dialog_express_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, FillLogisticsBean item) {
            holder.setText(R.id.tv_content, item.getDeliveryCompanyName());
        }
    }

    private UpdateTimeCallBack callBack;

    public void setUpdateTimeCallBack(UpdateTimeCallBack callBack) {
        this.callBack = callBack;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public interface UpdateTimeCallBack {
        void onCallBack(FillLogisticsBean data);
    }


}
