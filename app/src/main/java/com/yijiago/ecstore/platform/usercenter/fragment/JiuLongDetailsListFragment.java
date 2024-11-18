package com.yijiago.ecstore.platform.usercenter.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.platform.usercenter.bean.ConsumptionDetailsBean;
import com.yijiago.ecstore.platform.usercenter.bean.IntegralListBean;
import com.yijiago.ecstore.platform.usercenter.bean.JiuLongDetailsListBean;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//九龙卡消费明细
public class JiuLongDetailsListFragment extends BaseFragment implements View.OnClickListener {


    DetailsListItemAdapter mDetailsListItemAdapter;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;

    @BindView(R.id.consumption_list)
    RecyclerView mRechargeListRV;

    @BindView(R.id.iv_goback)
    ImageView iv_goback;

    private int pageNo = 1;
    private int pageSize = 15;


    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).autoDarkModeEnable(true).statusBarColor(R.color.color_f6f6f6).init();
        iv_goback.setOnClickListener(this);

        mDetailsListItemAdapter = new DetailsListItemAdapter(null);
        mDetailsListItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ORDER));
        mDetailsListItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        mDetailsListItemAdapter.setEnableLoadMore(false);
        mDetailsListItemAdapter.setOnLoadMoreListener(() -> {
            getDetailsList();
        });

        mRechargeListRV.setAdapter(mDetailsListItemAdapter);
        getDetailsList();
    }

    public void getDetailsList(){
        showLoading();

        String cid = null;
        final MemberInfoBean memberInfoBean = AccountHelper.getInstance().getMemberInfo();
        if(memberInfoBean != null && memberInfoBean.getData() != null){
            cid = memberInfoBean.getData().getCid();
        }

        RetrofitClient.getInstance().getNewApiService()
                //.getAccountDetail(options)
                .getUserAccountDetail(pageNo, pageSize, cid, "02","101" )
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    /*if(result.getData() != null && result.getData().size() > 0){
                        List<JiuLongDetailsListBean.Data> data = result.getData();
                        if(data != null && data.size() > 0){
                            setMultiItem(data);
                        }
                    }*/
                    setMultiItem(result.getData());

                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    public void setMultiItem(List<JiuLongDetailsListBean.Data> data) {
        if (pageNo == 1) {
            mDetailsListItemAdapter.setNewData(data);
        } else {
            mDetailsListItemAdapter.loadMoreComplete();
            mDetailsListItemAdapter.addData(data);
        }
        checkNoMoreData(data);
        pageNo++;
    }

    private void checkNoMoreData(List<JiuLongDetailsListBean.Data> data) {
        if (data == null || data.size() == 0) {
            mDetailsListItemAdapter.loadMoreEnd(false);
        } else {
            mDetailsListItemAdapter.setEnableLoadMore(true);
        }
    }


    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:

                pop();
                break;
        }
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_jiu_long_details_list;
    }

    public class DetailsListItemAdapter extends BaseQuickAdapter<JiuLongDetailsListBean.Data, BaseViewHolderExt> {

        public DetailsListItemAdapter(@Nullable List<JiuLongDetailsListBean.Data> data) {
            super(R.layout.fragment_jiu_long_details_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, JiuLongDetailsListBean.Data item) {
            helper.setText(R.id.status_str, item.getAmount() > 0 ? "余额增加" : "余额减少")
                    .setText(R.id.money, PriceUtils.zHuan2(Math.abs(item.getAmount())))
                    .setTextColor(R.id.money, Color.parseColor(item.getAmount() > 0 ? "#222222" : "#FF4050"))
                    .setTextColor(R.id.tv_company, Color.parseColor(item.getAmount() > 0 ? "#222222" : "#FF4050"))
                    .setText(R.id.tv_company, item.getAmount() > 0 ? "￥" : "-￥")
                    .setText(R.id.created_time, item.getLogdate());
        }
    }

}
