package cn.walmart.app.order.o2ohome.dialog;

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
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.sobot.chat.utils.StringUtils;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.order.platform.bean2.CheckoutBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.AppBaseContainer;
import cn.walmart.app.widget.StateButton;
import cn.walmart.app.widget.dialog.BaseDialog;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: DeliveryTimeListDialog
 * Description: 选择配送时间弹框
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.o2ohome.dialog
 * @date 2021/6/27 6:51 PM
 */
public class DeliveryTimeListDialog extends BaseDialog {
    private RecyclerView rvCatalogue;
    private RecyclerView rvCatalogueContent;
    private CatalogueAdapter catalogueAdapter;
    private static CatalogueContentAdapter catalogueContentAdapter;

    private StateButton sb_sure;
    WalmartCheckoutBean.EstimateTimeList checkTimeItem;

    private List<String> catalogueList;
    private Map<String, List<WalmartCheckoutBean.EstimateTimeList>> hashMap;
    @SuppressLint("SimpleDateFormat")
    private SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
    private int selectTodayItem = 0;
    private String merchantId = "";
    TextView tv_title;

    private BaseFragment fragment;

    private View bg_view;
    private Map<Long, WalmartCheckoutBean.EstimateTimeList> checkedMap = new HashMap<>();
    long orderId;

    public DeliveryTimeListDialog(Context context, BaseFragment fragment) {
        super(context);
        this.fragment = fragment;
        catalogueList = new ArrayList<>();
        hashMap = new HashMap<>();
    }
    public DeliveryTimeListDialog(Context context, BaseFragment fragment, Map<Long, WalmartCheckoutBean.EstimateTimeList> checkedMap) {
        super(context);
        this.fragment = fragment;
        catalogueList = new ArrayList<>();
        this.checkedMap = checkedMap;
        hashMap = new HashMap<>();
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
        params.height = WindowManager.LayoutParams.MATCH_PARENT;
    }

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {
        parent.setBackgroundColor(Color.TRANSPARENT);
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_delivery_time_list, parent, false);
        view.findViewById(R.id.rl_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DeliveryTimeListDialog.this.dismiss();
            }
        });
        view.findViewById(R.id.bg_view).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        rvCatalogue = view.findViewById(R.id.rv_catalogue);
        rvCatalogueContent = view.findViewById(R.id.rv_catalogue_content);
        tv_title = view.findViewById(R.id.tv_title);
        sb_sure = view.findViewById(R.id.sb_sure);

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
                WalmartCheckoutBean.EstimateTimeList estimateTimeItem = null;
                if (position < baseQuickAdapter.getData().size()) {
                    estimateTimeItem = (WalmartCheckoutBean.EstimateTimeList) baseQuickAdapter.getData().get(position);
                }
                if (estimateTimeItem == null) {
                    return;
                }
                if (estimateTimeItem.getIsAlreadyFull() == 1) {
                    //订单已满 不可选择
                } else {
                    for (Map.Entry<String, List<WalmartCheckoutBean.EstimateTimeList>> entry : hashMap.entrySet()) {
                        // 获取当前键对应的列表
                        List<WalmartCheckoutBean.EstimateTimeList> list = entry.getValue();
                        // 遍历列表
                        for (WalmartCheckoutBean.EstimateTimeList item : list) {
                            // 将 selected 设置为 false
                            item.setSelected(false);
                        }
                    }
                    estimateTimeItem.setSelected(true);
                    checkTimeItem = estimateTimeItem;
                    catalogueContentAdapter.notifyDataSetChanged();
                }
            }
        });
        sb_sure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(checkTimeItem == null){
                    fragment.showToast("请选择时间");
                    return;
                }
                callBack.onCallBack(checkTimeItem);
                dismiss();
            }
        });

        return view;
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }

    public void setOrderId(long orderId){
        this.orderId = orderId;
    }


    /**
     * 设置数据
     */
    public void setTimeData(List<WalmartCheckoutBean.EstimateDateTimeList> estimateDateTimeList) {
        WalmartCheckoutBean.EstimateTimeList checkedEstimateTime = null;
        if(checkedMap.size() > 0 && orderId != 0){
            checkedEstimateTime = checkedMap.get(orderId);
        }
        if (estimateDateTimeList != null && estimateDateTimeList.size() > 0) {
            //merchantId = timeList.get(0).getId();
            for (int i = 0; i < estimateDateTimeList.size(); i++) {
                WalmartCheckoutBean.EstimateDateTimeList optionalBean = estimateDateTimeList.get(i);
                if (!TextUtils.isEmpty(optionalBean.getEstimateDateStr())) {
                    catalogueList.add(optionalBean.getEstimateDateStr());
                    hashMap.put(optionalBean.getEstimateDateStr(), optionalBean.getEstimateTimeList());
                    for (WalmartCheckoutBean.EstimateTimeList estimateTimeList : optionalBean.getEstimateTimeList()){
                        estimateTimeList.setEstimateDate(optionalBean.getEstimateDateStr());
                        //比较一下，选中状态
                        if(checkedEstimateTime != null){
                            if (WalmartCheckoutBean.EstimateTimeList.areFieldsEqual(checkedEstimateTime, estimateTimeList)) {
                                estimateTimeList.setSelected(true);
                                checkTimeItem = estimateTimeList;
                            }
                        }
                    }
                }
            }
        }
        //找一下左边选中的位置
        if(checkedEstimateTime != null){
            String estimateDate = checkedEstimateTime.getEstimateDate();
            selectTodayItem = catalogueList.indexOf(estimateDate);
        }
        catalogueAdapter.setNewData(catalogueList);
        if (catalogueList.size() > 0 && hashMap.containsKey(catalogueList.get(selectTodayItem))) {
            catalogueContentAdapter.setNewData(hashMap.get(catalogueList.get(selectTodayItem)));
        }
    }

    class CatalogueAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {

        public CatalogueAdapter(@Nullable List<String> data) {
            super(R.layout.dialog_delivery_time_list_item_1, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, String item) {
            holder.setText(R.id.tv_content, item);
            if (holder.getLayoutPosition() == selectTodayItem) {
                holder.setTextColor(R.id.tv_content, getContext().getResources().getColor(R.color.color_0787f3));
                holder.setBackgroundColor(R.id.ll_time, getContext().getResources().getColor(R.color.white));
            } else {
                holder.setTextColor(R.id.tv_content, getContext().getResources().getColor(R.color.color_111314));
                holder.setBackgroundColor(R.id.ll_time, getContext().getResources().getColor(R.color.color_F3F5F6));
            }
        }
    }

    class CatalogueContentAdapter extends BaseQuickAdapter<WalmartCheckoutBean.EstimateTimeList, BaseViewHolderExt> {

        public CatalogueContentAdapter(@Nullable List<WalmartCheckoutBean.EstimateTimeList> data) {
            super(R.layout.dialog_delivery_time_list_item_2, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, WalmartCheckoutBean.EstimateTimeList item) {

            String timeStr = item.getBeginTime() + " - " + item.getEndTime();
            holder.setText(R.id.tv_time_one, timeStr);
            holder.setGone(R.id.tv_end_of_contract, item.getIsAlreadyFull() == 1);
            if (item.getIsAlreadyFull() == 1) {
                holder.setTextColor(R.id.tv_time_one, getContext().getResources().getColor(R.color.color_888E91));
            } else {
                if (item.getSelected()) {
                    holder.setTextColor(R.id.tv_time_one, getContext().getResources().getColor(R.color.color_0787f3));
                } else {
                    holder.setTextColor(R.id.tv_time_one, getContext().getResources().getColor(R.color.color_111314));
                }
            }
            holder.setGone(R.id.iv_checked, item.getSelected());
        }
    }

    private UpdateTimeCallBack callBack;

    public void setUpdateTimeCallBack(UpdateTimeCallBack callBack) {
        this.callBack = callBack;
    }

    public interface UpdateTimeCallBack {
        void onCallBack(WalmartCheckoutBean.EstimateTimeList data);
    }

    public void setZiTiStr(boolean isZiTi){
        if(isZiTi){
            tv_title.setText("自提时间");
        }
    }
}
