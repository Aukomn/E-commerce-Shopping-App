package com.yijiago.ecstore.popup;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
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
 * 物流轨迹信息(售后列表)
 */
public class AfterSalesLogisticsTracePopup extends BasePopupWindow {


    RecyclerView mLogisticsStateRV;

    LogisticsStateAdapter mLogisticsStateAdapter;

    BaseFragment mFragment;

    Context mContext;

    String logisticsCompany, logisticsCompanyId, orderNo, url, sendBackStatusStr, returnId, goodReceiverMobile;
    TextView tv_express_company, tv_express_no, tv_express_state, tv_cancel_door;
    ImageView iv_goods;


    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.iv_close:
                    dismiss();
                    break;
                case R.id.tv_cancel_door:
                    mFragment.start(ReasonCancellation.newInstance(taskId, orderId, id, ""));
                    dismiss();
                    break;
            }
        }
    };

    public AfterSalesLogisticsTracePopup(Context context, BaseFragment mFragment, String orderNo, String logisticsCompany, String logisticsCompanyId,
                                         String url, String sendBackStatusStr, String returnId, String consigneeMobile) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        this.logisticsCompany = logisticsCompany;
        this.logisticsCompanyId = logisticsCompanyId;
        this.orderNo = orderNo;
        this.url = url;
        this.sendBackStatusStr = sendBackStatusStr;
        this.returnId = returnId;
        this.goodReceiverMobile = consigneeMobile;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
        queryReturnExpressPackage(orderNo);
        if(!StringUtil.isEmpty(returnId)){
            kd100OrderGet();
        }
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_logistics_after_sales_track);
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

        mLogisticsStateAdapter = new LogisticsStateAdapter(null);
        mLogisticsStateAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_LOGISTICS));

        tv_express_company = findViewById(R.id.tv_express_company);
        tv_express_no = findViewById(R.id.tv_express_no);
        tv_express_state = findViewById(R.id.tv_express_state);
        iv_goods = findViewById(R.id.iv_goods);
        tv_cancel_door = findViewById(R.id.tv_cancel_door);

        tv_express_company.setText(logisticsCompany);
        tv_express_no.setText(orderNo);
        tv_express_state.setText(sendBackStatusStr);

        Glide.with(getContext()).load(url).into(iv_goods);

        mLogisticsStateRV = findViewById(R.id.rv_logistics_track);
        mLogisticsStateRV.setAdapter(mLogisticsStateAdapter);

        findViewById(R.id.iv_close).setOnClickListener(onClickListener);
        findViewById(R.id.tv_cancel_door).setOnClickListener(onClickListener);

    }

    private void queryReturnExpressPackage(String code) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryReturnExpressPackage(logisticsCompanyId, code, goodReceiverMobile)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();

                    mLogisticsStateAdapter.setNewData(result);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable, throwable.getMessage());
                });

    }

    String taskId;
    String orderId;
    int id;
    private void kd100OrderGet() {
        RetrofitClient.getInstance().getNewApiService()
                .kd100OrderGet(returnId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(dataBean -> {
                    if(dataBean != null && dataBean.getData() != null){
                        taskId = dataBean.getData().getTaskId();
                        orderId = dataBean.getData().getOrderId();
                        id = dataBean.getData().getId();
                        int status = dataBean.getData().getStatus();
                        if(status == 0 || status == 1 || status == 2){
                            tv_cancel_door.setVisibility(View.VISIBLE);
                        }
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    class LogisticsStateAdapter extends BaseQuickAdapter<AfterSalesLogisticsBean, BaseViewHolderExt> {

        public LogisticsStateAdapter(@Nullable List<AfterSalesLogisticsBean> data) {
            super(R.layout.popup_logistics_track_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, AfterSalesLogisticsBean item) {
            final Date date = DateUtil.parseTime(item.getTime(), DateUtil.DateFormatYMdHms);

            final int layoutPosition = helper.getLayoutPosition();
            final boolean isFirsItem = layoutPosition == 0;
            final boolean isLastItem = layoutPosition == getItemCount() - 1;
            final int textColorResId = isFirsItem ? R.color.color_ff101b : R.color.color_666666;
            final int textColor = getContext().getResources().getColor(textColorResId);
            final int stateResId = isFirsItem ? R.mipmap.logistics_point_s : R.mipmap.logistics_point_n;

            helper.setImageResource(R.id.iv_state, stateResId)
                    .setText(R.id.tv_time, DateUtil.formatTime(date.getTime(), "HH:mm"))
                    .setTextColor(R.id.tv_time, textColor)
                    .setText(R.id.tv_date, DateUtil.formatTime(date.getTime(), "MM-dd"))
                    .setTextColor(R.id.tv_date, textColor)
                    .setText(R.id.tv_state_desc, item.getContext())
                    .setTextColor(R.id.tv_state_desc, textColor)
                    .setVisible(R.id.ly_top_line, !isFirsItem)
                    .setVisible(R.id.ly_bottom_line, !isLastItem);


        }
    }

}
