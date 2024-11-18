package com.yijiago.ecstore.platform.usercenter.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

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
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//消费明细
public class ConsumptionDetailsListFragment extends BaseFragment implements View.OnClickListener {


    DetailsListItemAdapter mRechargeListItemAdapter;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;

    @BindView(R.id.consumption_list)
    RecyclerView mRechargeListRV;

    @BindView(R.id.iv_goback)
    ImageView iv_goback;


    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).autoDarkModeEnable(true).statusBarColor(R.color.color_white).init();
        iv_goback.setOnClickListener(this);

        mRechargeListItemAdapter = new DetailsListItemAdapter(null);
        mRechargeListItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ORDER));

        mRechargeListRV.setAdapter(mRechargeListItemAdapter);
        selectBill();
    }

    public void selectBill(){
        showLoading();

        String cid = null;
        final MemberInfoBean memberInfoBean = AccountHelper.getInstance().getMemberInfo();
        if(memberInfoBean != null && memberInfoBean.getData() != null){
            cid = memberInfoBean.getData().getCid();
        }

        //暂没分页
        Map<String, Object> options = new HashMap<>();
        options.put("cid",cid);
        options.put("pageNo",1);
        options.put("pageSize",15);
        options.put("groupId","03");
        options.put("companyId","2100001");

        RetrofitClient.getInstance().getNewApiService()
                //.getAccountDetail(options)
                .getAccountDetail(cid, 1, 15, "03","2100001" )
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    List<ConsumptionDetailsBean.CustAccntLogs> custAccntLogs = result.get(0).getCustAccntLogs();
                    mRechargeListItemAdapter.setNewData(custAccntLogs);

                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });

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
        return R.layout.fragment_consumption_list;
    }

    public class DetailsListItemAdapter extends BaseQuickAdapter<ConsumptionDetailsBean.CustAccntLogs, BaseViewHolderExt> {

        public DetailsListItemAdapter(@Nullable List<ConsumptionDetailsBean.CustAccntLogs> data) {
            super(R.layout.fragment_consumption_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ConsumptionDetailsBean.CustAccntLogs item) {
            helper.setText(R.id.status_str, item.getSummaryName())
                    .setText(R.id.money, item.getAmount()+"")
                    .setTextColor(R.id.money, Color.parseColor(item.getAmount() > 0 ? "#333333" : "#FF4050"))
                    .setText(R.id.created_time, item.getLogdate());
        }
    }

}
