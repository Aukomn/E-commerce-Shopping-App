package com.yijiago.ecstore.platform.usercenter.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.platform.usercenter.bean.RechargeListBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.ToastUtil;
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

//电子购物卡充值账单界面
public class RechargeBillListFragment extends BaseFragment implements View.OnClickListener {


    RechargeListItemAdapter mRechargeListItemAdapter;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;

    @BindView(R.id.recharge_list)
    RecyclerView mRechargeListRV;

    @BindView(R.id.iv_goback)
    ImageView iv_goback;


    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).autoDarkModeEnable(true).statusBarColor(R.color.color_white).init();
        iv_goback.setOnClickListener(this);

        mRechargeListItemAdapter = new RechargeListItemAdapter(null);
        mRechargeListItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ORDER));

        mRechargeListRV.setAdapter(mRechargeListItemAdapter);
        Log.v("re22","0000===");
        selectBill();
    }

    public void selectBill(){
        showLoading();

        Map<String, Object> options = new HashMap<>();
        options.put("pageNo",1);
        options.put("pageSize",15);
        options.put("companyId","2100001");
        RetrofitClient.getInstance().getNewApiService()
                .getGwkPayRechargeDetail(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(resultList -> {
                    DialogUtil.dismissLoadingDialog();
                    mRechargeListItemAdapter.setNewData(resultList);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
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
        return R.layout.fragment_recharge_list;
    }

    public class RechargeListItemAdapter extends BaseQuickAdapter<RechargeListBean, BaseViewHolderExt> {

        public RechargeListItemAdapter(@Nullable List<RechargeListBean> data) {
            super(R.layout.fragment_recharge_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, RechargeListBean item) {
            helper.setText(R.id.status_str, item.rechargeStatus(item.getPayStatus()))
                    .setText(R.id.money, "￥"+item.getMoney())
                    .setText(R.id.order_code, "单号："+item.getOrderCode())
                    .setText(R.id.created_time, item.getCreateTime());
        }
    }

}
