package com.yijiago.ecstore.order.platform.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.order.aftersales.bean.RefundCauseBean;
import com.yijiago.ecstore.order.aftersales.fragment.AfterSalesDetailFragment;
import com.yijiago.ecstore.order.aftersales.fragment.AfterSalesListFragment;
import com.yijiago.ecstore.order.aftersales.fragment.ApplyRefundFragment;
import com.yijiago.ecstore.order.platform.bean.OnSiteInfoBean;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

public class ReasonCancellation extends BaseFragment {

    public static final String EXTRA_TASK_ID = "taskId";
    public static final String EXTRA_ORDER_ID = "orderId";
    public static final String EXTRA_ID = "id";
    public static final String EXTRA_RETURN_CODE = "returnCode";

    String taskId;
    String orderId;
    int id;
    String returnCode;
    //选中的退款原因
    String checkCause;

    @BindView(R.id.rv_cause_list)
    RecyclerView rv_cause_list;

    @BindView(R.id.confirm_cancel)
    StateButton confirm_cancel;

    AfterSaleCauseItemAdapter afterSaleCauseItemAdapter;

    List<RefundCauseBean> refundCauseBeans = new ArrayList<>();

    public static SupportFragment newInstance(String taskId, String orderId, int id, String returnCode) {
        ReasonCancellation fragment = new ReasonCancellation();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_TASK_ID, taskId);
        bundle.putString(EXTRA_ORDER_ID, orderId);
        bundle.putInt(EXTRA_ID, id);
        bundle.putString(EXTRA_RETURN_CODE, returnCode);
        fragment.setArguments(bundle);
        return fragment;
    }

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
        return R.layout.reason_for_cancellation;
    }

    @OnClick({R.id.iv_goback, R.id.not_cancelled, R.id.confirm_cancel})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
            case R.id.not_cancelled:
                pop();
                break;
            case R.id.confirm_cancel:
                kd100OrderCancel();
                break;
            default:
                break;
        }

    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            taskId = getArguments().getString(EXTRA_TASK_ID, "");
            orderId = getArguments().getString(EXTRA_ORDER_ID, "");
            id = getArguments().getInt(EXTRA_ID, 0);
            returnCode = getArguments().getString(EXTRA_RETURN_CODE, "");
        }

        RefundCauseBean refundCauseBean0 = new RefundCauseBean();
        refundCauseBean0.setName("计划有变，不需要寄了");
        refundCauseBeans.add(refundCauseBean0);
        RefundCauseBean refundCauseBean1 = new RefundCauseBean();
        refundCauseBean1.setName("无法与快递员联系");
        refundCauseBeans.add(refundCauseBean1);
        RefundCauseBean refundCauseBean2 = new RefundCauseBean();
        refundCauseBean2.setName("下单信息有误，需要修改");
        refundCauseBeans.add(refundCauseBean2);
        RefundCauseBean refundCauseBean3 = new RefundCauseBean();
        refundCauseBean3.setName("快递员不上门");
        refundCauseBeans.add(refundCauseBean3);
        RefundCauseBean refundCauseBean4 = new RefundCauseBean();
        refundCauseBean4.setName("运费太贵了");
        refundCauseBeans.add(refundCauseBean4);
        RefundCauseBean refundCauseBean5 = new RefundCauseBean();
        refundCauseBean5.setName("换个时间再寄");
        refundCauseBeans.add(refundCauseBean5);
        afterSaleCauseItemAdapter = new AfterSaleCauseItemAdapter(refundCauseBeans);
        afterSaleCauseItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            final RefundCauseBean item = afterSaleCauseItemAdapter.getItem(position);
            switch (view.getId()) {
                case R.id.ly_item:
                    for (RefundCauseBean refundCauseBean : refundCauseBeans) {
                        refundCauseBean.setCheck(false);
                    }
                    item.setCheck(true);
                    checkCause = item.getCode();
                    confirm_cancel.setEnabled(true);
                    afterSaleCauseItemAdapter.setNewData(refundCauseBeans);
                    break;
            }
        });
        rv_cause_list.setAdapter(afterSaleCauseItemAdapter);
    }

    private void kd100OrderCancel() {
        Map<String, Object> option = new HashMap<>();
        option.put("taskId", taskId);
        option.put("orderId", orderId);
        option.put("id", id);
        option.put("cancelMsg", checkCause);
        RetrofitClient.getInstance().getNewApiService()
                .kd100OrderCancel(option)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(dataBean -> {
                    if(dataBean != null && dataBean.getSuccess()){
                        showToast("取消成功");
                        popTo(AfterSalesListFragment.class, false);
                        start(AfterSalesDetailFragment.newInstance(returnCode));
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    private void bindData(OnSiteInfoBean.Data data) {

    }

    class AfterSaleCauseItemAdapter extends BaseQuickAdapter<RefundCauseBean, BaseViewHolderExt> {
        public AfterSaleCauseItemAdapter(@Nullable List<RefundCauseBean> data) {
            super(R.layout.after_sale_cause_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, RefundCauseBean item) {
            helper.setText(R.id.text_title, item.getName())
                    .setChecked(R.id.checkbox, item.getCheck())
                    .addOnClickListener(R.id.ly_item);
        }
    }

}
