package com.yijiago.ecstore.group.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.group.bean.DistirbutionDetailChildBean;
import com.yijiago.ecstore.group.bean.WithdrawalDetailListBean;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

//提现明细
public class WithdrawalDetails extends BaseFragment {
    private RecyclerView mRcList;
    private int mCurPage = 1;
    private WithdrawalDetailsAdaper mAdapter;

    @BindView(R.id.tv_total_withdrawal)
    TextView tv_total_withdrawal;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        getData();
        getCashedOutAmount();
    }

    private void getCashedOutAmount() {
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getCashedOutAmount()
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    tv_total_withdrawal.setText(PriceUtils.zHuan22(restut.getData()));
                }, throwable -> {
                    hideLoading();
                });
    }

    private void getData() {
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("currentPage", mCurPage);
        option.put("itemsPerPage", 99);
        option.put("auditStatus", "");
        RetrofitClient.getInstance().getNewApiService()
                .getCashOutList(option)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    setData(restut);

                }, throwable -> {
                    hideLoading();
                });
    }

    private void setData(WithdrawalDetailListBean result) {
        if (null == mAdapter) {
            mRcList = findViewById(R.id.rc_list);
            mRcList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
            mAdapter = new WithdrawalDetailsAdaper(result.getListObj());
            mAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_WITH_DRAWAL_DETAIL));
            mAdapter.setLoadMoreView(new YJGLoadMoreView());
            mAdapter.setEnableLoadMore(true);
            mAdapter.setOnLoadMoreListener(() -> {
                getData();
            });

            mRcList.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .sizeResId(R.dimen.dp_8)
                    .colorResId(R.color.color_transparent)
                    .showFirstDivider()
                    .showLastDivider()
                    .build());
            mRcList.setAdapter(mAdapter);
        } else {
            mAdapter.addData(result.getListObj());
        }
        if (mCurPage * 99 > result.getTotal()) {
            mAdapter.setEnableLoadMore(false);
        }
        mCurPage++;
    }


    class WithdrawalDetailsAdaper extends BaseQuickAdapter<WithdrawalDetailListBean.WithdrawalDetailItem, BaseViewHolderExt> {

        public WithdrawalDetailsAdaper(@Nullable List<WithdrawalDetailListBean.WithdrawalDetailItem> data) {
            super(R.layout.fragment_distribution_detail_child_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, WithdrawalDetailListBean.WithdrawalDetailItem item) {
            helper.setText(R.id.tv_num, getPrice("¥" + StringUtil.getPrice(item.getCashAmount())));
            helper.setText(R.id.tv_time, StringUtil.isEmpty(item.getAuditTime()) ? item.getCreateTime() : item.getAuditTime());
            if(item.getAuditStatus() == 0){
                helper.setText(R.id.tv_state, "待审核")
                        .setTextColor(R.id.tv_state, Color.parseColor("#3377FF"));
            }else if(item.getAuditStatus() == 1){
                helper.setText(R.id.tv_state, "提现成功")
                        .setTextColor(R.id.tv_state, Color.parseColor("#28C445"));
            }else if(item.getAuditStatus() == 2){
                helper.setText(R.id.tv_state, "提现失败")
                        .setTextColor(R.id.tv_state, Color.parseColor("#FF4050"));
            }
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.withdrawal_details;
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(15)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        return spanColor;
    }
}
