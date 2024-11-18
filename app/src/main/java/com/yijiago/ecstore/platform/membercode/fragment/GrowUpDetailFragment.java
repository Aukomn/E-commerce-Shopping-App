package com.yijiago.ecstore.platform.membercode.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.platform.usercenter.bean.IntegralListBean;
import com.yijiago.ecstore.platform.usercenter.fragment.IntegralRuleFragment;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @description : 会员成长详情
 */
public class GrowUpDetailFragment extends BaseFragment {

    GrowUpDetailListItemAdapter growUpDetailListItemAdapter;

    @BindView(R.id.consumption_list)
    RecyclerView rl_integral;

    @BindView(R.id.iv_goback)
    ImageView iv_goback;

    private int pageNo = 1;
    private int pageSize = 15;
    private int pageCount = 0;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_grow_up_list;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f6f6f6)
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

        growUpDetailListItemAdapter = new GrowUpDetailListItemAdapter(null);
        growUpDetailListItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_GROW_UP_DETAIL));
        growUpDetailListItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        growUpDetailListItemAdapter.setEnableLoadMore(false);
        growUpDetailListItemAdapter.setOnLoadMoreListener(() -> {
            getIntegralList();
        });
        rl_integral.setAdapter(growUpDetailListItemAdapter);
        getIntegralList();

    }

    public void getIntegralList(){
        showLoading();
        String cid = "";
        final MemberInfoBean memberInfoBean = AccountHelper.getInstance().getMemberInfo();
        if(memberInfoBean != null && memberInfoBean.getData() != null){
            cid = memberInfoBean.getData().getCid();
        }
        RetrofitClient.getInstance().getNewApiService()
                .getAccountDetail(pageNo,pageSize,cid,"04")
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(resultList -> {
                    DialogUtil.dismissLoadingDialog();
                    if(resultList.getData() != null && resultList.getData().size() > 0){
                        List<IntegralListBean.CustAccntLogs> custAccntLogs = resultList.getData().get(0).getCustAccntLogs();
                        pageCount = resultList.getData().get(0).getPageCount();
                        if(custAccntLogs != null && custAccntLogs.size() > 0){
                            setMultiItem(custAccntLogs);
                        }
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }

    public void setMultiItem(List<IntegralListBean.CustAccntLogs> custAccntLogs) {
        if (pageNo == 1) {
            growUpDetailListItemAdapter.setNewData(custAccntLogs);
        } else {
            growUpDetailListItemAdapter.loadMoreComplete();
            growUpDetailListItemAdapter.addData(custAccntLogs);
        }
        checkNoMoreData();
        pageNo++;
    }

    private void checkNoMoreData() {
        if (pageNo >= pageCount) {
            growUpDetailListItemAdapter.loadMoreEnd();
        } else {
            growUpDetailListItemAdapter.setEnableLoadMore(true);
        }
    }

    public class GrowUpDetailListItemAdapter extends BaseQuickAdapter<IntegralListBean.CustAccntLogs, BaseViewHolderExt> {

        public GrowUpDetailListItemAdapter(@Nullable List<IntegralListBean.CustAccntLogs> data) {
            super(R.layout.fragment_grow_up_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, IntegralListBean.CustAccntLogs item) {
            helper.setText(R.id.status_str, item.getAmount() > 0 ? "成长值新增" : "成长值减少")
                    .setText(R.id.created_time, item.getLogdate())
                    .setText(R.id.tv_amount, PriceUtils.zHuan2(item.getAmount()))
                    .setText(R.id.tv_balance,"当前成长值: "+PriceUtils.zHuan2(item.getBalance()))
                    .setTextColor(R.id.tv_amount,item.getAmount() > 0 ? Color.parseColor("#333333") : Color.parseColor("#FF4050"));
        }
    }

}
