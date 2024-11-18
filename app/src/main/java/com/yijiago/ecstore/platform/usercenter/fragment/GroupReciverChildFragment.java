package com.yijiago.ecstore.platform.usercenter.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.event.GroupListEvent;
import com.yijiago.ecstore.platform.usercenter.adapters.ZiTiItemAdapter;
import com.yijiago.ecstore.platform.usercenter.bean.GroupReciverBean;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

/**
 * 团长收货管理页面
 */
public class GroupReciverChildFragment extends BaseFragment {
    public static final String GRUOP_RECIVER_TYPE = "type";

    @BindView(R.id.rc_gruop_revecive_list)
    RecyclerView mRcGroupReceiveList;
    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLayout;

    /**
     * 0 表示全部 1表示待收货 2表示已完成
     */
    private int mZiTiType;
    private ZiTiItemAdapter mGroupReveiveItemAdapter;
    private int mCurPage = 1;

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void updateTabBar(GroupListEvent event) {
        mCurPage = 1;
        getData();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        mZiTiType = getArguments().getInt(GRUOP_RECIVER_TYPE);
        mRefreshLayout.setEnableRefresh(true);
        mRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mCurPage = 1;
                getData();
            }
        });
        getData();

    }

    /**
     * 获取页面数据
     */
    private void getData() {
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("page", mCurPage);
        option.put("limit", 99);
        option.put("companyId", "2100001");
        Map<String, Object> map = new HashMap<>();
        switch (mZiTiType) {
            case 0:
                map.put("packageStatus", "");
                option.put("filters", map);
                break;
            case 1:
                map.put("packageStatus", "3000");
                option.put("filters", map);
                break;
            case 2:
                map.put("packageStatus", "3030");
                option.put("filters", map);
                break;
        }
        RetrofitClient.getInstance().getNewApiService()
                .getGroupReciverList(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    setPageData(restut);
                    mRefreshLayout.finishRefresh(true);

                }, throwable -> {
                    mRefreshLayout.finishRefresh(false);
                    hideLoading();
                });
    }

    /**
     * 设置页面数据
     *
     * @param restut
     */
    private void setPageData(GroupReciverBean restut) {
        if (null == mGroupReveiveItemAdapter) {
            mGroupReveiveItemAdapter = new ZiTiItemAdapter(restut.getData());
            mGroupReveiveItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ORDER));
            mGroupReveiveItemAdapter.setLoadMoreView(new YJGLoadMoreView());
            mGroupReveiveItemAdapter.setEnableLoadMore(false);
            mGroupReveiveItemAdapter.setOnLoadMoreListener(() -> {
                getData();
            });
            mGroupReveiveItemAdapter.setOnItemChildClickListener(getOnItemChildClickListener());

            mRcGroupReceiveList.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .sizeResId(R.dimen.dp_4)
                    .colorResId(R.color.color_transparent)
                    .showFirstDivider()
                    .showLastDivider()
                    .build());
            mRcGroupReceiveList.setAdapter(mGroupReveiveItemAdapter);
        } else {
            if (mCurPage == 1) {
                mGroupReveiveItemAdapter.setNewData(restut.getData());
            } else {
                mGroupReveiveItemAdapter.addData(restut.getData());
            }
        }
        checkNoMoreData(restut);
    }

    private void checkNoMoreData(GroupReciverBean restut) {
        if (mCurPage * 99 < restut.getTotal()) {
            mGroupReveiveItemAdapter.setEnableLoadMore(true);
        } else {
            mGroupReveiveItemAdapter.setEnableLoadMore(false);
        }
        mCurPage++;
    }

    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.tv_all_to_get:
                case R.id.ll_root:
                    GroupReciverBean.ItemBean itemBean = mGroupReveiveItemAdapter.getData().get(position);
                    ((SupportFragment) getParentFragment()).start(GroupReciverDetailFragment.getInstance(itemBean.getPackageCode()));
                    break;
            }
        };
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_group_receive;
    }
}
