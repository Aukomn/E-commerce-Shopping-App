package com.yijiago.ecstore.platform.usercenter.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.platform.usercenter.bean.EquityUsageRecordsBean;
import com.yijiago.ecstore.platform.usercenter.bean.IntegralListBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @description : 权益使用列表
 */
public class EquityUsageRecordsFragment extends BaseFragment {

    IntegralListItemAdapter integralListItemAdapter;

    @BindView(R.id.rl_integral)
    RecyclerView rl_integral;

    @BindView(R.id.rl_top)
    RelativeLayout rl_top;

    private int pageNo = 1;
    private int pageSize = 10;
    private int total = 0;

    @Override
    protected int getLayoutId() {
        return R.layout.equity_usage_records_list;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_fac7b5)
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

        integralListItemAdapter = new IntegralListItemAdapter(null);
        integralListItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_USAGE, "#ffffff"));
        integralListItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        integralListItemAdapter.setEnableLoadMore(false);
        integralListItemAdapter.setOnLoadMoreListener(() -> {
            getIntegralList();
        });
        rl_integral.setAdapter(integralListItemAdapter);

        getIntegralList();

    }

    public void getIntegralList(){
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("currentPage", pageNo);
        option.put("itemsPerPage", pageSize);
        RetrofitClient.getInstance().getNewApiService()
                .memberBenefitsListPage(option)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(resultList -> {
                    DialogUtil.dismissLoadingDialog();
                    if(resultList.getData() != null){
                        List<EquityUsageRecordsBean.Data> data = resultList.getData();
                        total = resultList.getTotal();
                        if(data.size() > 0){
                            rl_top.setVisibility(View.VISIBLE);
                            setMultiItem(data);
                        }
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }

    public void setMultiItem(List<EquityUsageRecordsBean.Data> custAccntLogs) {
        if (pageNo == 1) {
            integralListItemAdapter.setNewData(custAccntLogs);
        } else {
            integralListItemAdapter.loadMoreComplete();
            integralListItemAdapter.addData(custAccntLogs);
        }
        checkNoMoreData();
        pageNo++;
    }

    private void checkNoMoreData() {
        if (pageNo * pageSize >= total) {
            integralListItemAdapter.loadMoreEnd();
        } else {
            integralListItemAdapter.setEnableLoadMore(true);
        }
    }

    public class IntegralListItemAdapter extends BaseQuickAdapter<EquityUsageRecordsBean.Data, BaseViewHolderExt> {

        public IntegralListItemAdapter(@Nullable List<EquityUsageRecordsBean.Data> data) {
            super(R.layout.fragment_equity_usage_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, EquityUsageRecordsBean.Data item) {
            helper.setText(R.id.benefits_type_str, item.getBenefitsTypeStr())
                    .setText(R.id.used_time, item.getUsedTime());
        }
    }

}
