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
import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.order.aftersales.bean.LogisticsInfoBean;
import com.yijiago.ecstore.order.aftersales.bean.RefundCauseBean;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

/**
 * 京东售后原因
 */
public class AfterSalesReasonsPopup extends BasePopupWindow {
    BaseFragment mFragment;
    Context mContext;
    List<RefundCauseBean> causeList = new ArrayList<>();
    RecyclerView mAfterSalesReasonRV;

    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.iv_close:
                    dismiss();
                    break;
            }
        }
    };

    public AfterSalesReasonsPopup(Context context, BaseFragment mFragment, List<RefundCauseBean> causeList) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        this.causeList = causeList;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_after_sales_reasons);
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

        AfterSaleCauseItemAdapter afterSaleCauseItemAdapter = new AfterSaleCauseItemAdapter(causeList);
        afterSaleCauseItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
        afterSaleCauseItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            final RefundCauseBean item = afterSaleCauseItemAdapter.getItem(position);
            switch (view.getId()) {
                case R.id.ly_item:
                    for (RefundCauseBean refundCauseBean : causeList) {
                        refundCauseBean.setCheck(false);
                    }
                    item.setCheck(true);
                    reasonsOnClickListener.onClick(item);
                    afterSaleCauseItemAdapter.setNewData(causeList);
                    break;
            }
        });

        mAfterSalesReasonRV = findViewById(R.id.rv_reasons_list);
        mAfterSalesReasonRV.setAdapter(afterSaleCauseItemAdapter);
        findViewById(R.id.iv_close).setOnClickListener(onClickListener);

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

    private ReasonsOnClickListener reasonsOnClickListener;

    public void setReasonsOnClickListener(ReasonsOnClickListener listener) {
        this.reasonsOnClickListener = listener;
    }

    public interface ReasonsOnClickListener {
        void onClick(RefundCauseBean refundCauseBean);
    }

}
