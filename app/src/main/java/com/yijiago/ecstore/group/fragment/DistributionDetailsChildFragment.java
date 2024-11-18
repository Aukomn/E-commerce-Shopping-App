package com.yijiago.ecstore.group.fragment;

import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.group.bean.DistirbutionDetailChildBean;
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

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import retrofit2.http.POST;

/**
 * 发放明细子页面
 */
public class DistributionDetailsChildFragment extends BaseFragment {
    public static final String POS = "pos";
    private RecyclerView mRcList;
    private DistributionDetailsChildAdaper mAdapter;
    //0表示全部  1表示待审核 2表示已完成
    private int mPos;

    private int mCurPage = 1;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_distribution_detail_child;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mPos = getArguments().getInt(POS);
        getData();
    }

    private void getData() {
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("currentPage", mCurPage);
        option.put("itemsPerPage", 99);
        switch (mPos) {
            case 0:
                option.put("status", "");
                break;
            case 1:
                option.put("status", "0");
                break;
            case 2:
                option.put("status", "1");
                break;
        }
        RetrofitClient.getInstance().getNewApiService()
                .captainDischargeDetailsList(option)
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

    private void setData(DistirbutionDetailChildBean result) {
        if (null == mAdapter) {
            mRcList = findViewById(R.id.rc_list);
            mRcList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
            mAdapter = new DistributionDetailsChildAdaper(result.getData().getListObj());
            mAdapter.setLoadMoreView(new YJGLoadMoreView());
            mAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_BUTION_DETAILS_DETAIL));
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
            mAdapter.addData(result.getData().getListObj());
        }
        if (mCurPage * 99 > result.getTotal()) {
            mAdapter.setEnableLoadMore(false);
        }
        mCurPage++;
    }


    class DistributionDetailsChildAdaper extends BaseQuickAdapter<DistirbutionDetailChildBean.DataBean.Item, BaseViewHolderExt> {

        public DistributionDetailsChildAdaper(@Nullable List<DistirbutionDetailChildBean.DataBean.Item> data) {
            super(R.layout.fragment_distribution_detail_child_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, DistirbutionDetailChildBean.DataBean.Item item) {
            helper.setText(R.id.tv_title, "发放金额");
            helper.setText(R.id.tv_num, getPrice("¥" + StringUtil.getPrice(item.getAmount())));
            helper.setText(R.id.tv_time, item.getCaptainOrderAuditTime());
            switch (item.getCaptainOrderAuditStatus()) {
                case 0:
                    helper.setText(R.id.tv_state, "待审核");
                    break;
                default:
                    helper.setText(R.id.tv_state, "已完成");
                    break;

            }
        }
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(15)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        return spanColor;
    }
}
