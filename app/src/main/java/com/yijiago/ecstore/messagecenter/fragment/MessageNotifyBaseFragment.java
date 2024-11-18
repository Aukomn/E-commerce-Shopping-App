package com.yijiago.ecstore.messagecenter.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.messagecenter.adapter.MessageNotifyAdapter;
import com.yijiago.ecstore.messagecenter.bean.MessageNotifyBean;
import com.yijiago.ecstore.platform.home.bean.Link;
import com.yijiago.ecstore.utils.JiGuangJumpHelper;
import com.yijiago.ecstore.utils.JsonHelper;
import com.yijiago.ecstore.utils.WidgetsSkipHelper;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.refresh.DefaultRefreshFooter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * 消息中心基类
 * 1、交易物流
 * 2、账户通知
 * 3、活动促销
 * 4、通知消息
 * 注意：通过状态判断 ，活动促销，通知消息没有数据，直接显示占位图
 */
public abstract class MessageNotifyBaseFragment extends BaseFragment implements OnRefreshListener, OnLoadMoreListener {
    protected final int TYPE_MSG_LOGISTICS = 0;
    protected final int TYPE_ACCOUNT_NOTIFY = 1;
    protected final int TYPE_EVENT_PROMOTION = 2;
    protected final int TYPE_NOTIFY_MESSAGE = 3;

    @BindView(R.id.rv_container)
    RecyclerView recyclerView;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout lyPullRefresh;

    private MessageNotifyAdapter mAdapter;

    /**
     * 页数
     */
    private int pageNo = 1;

    private YJGEmptyView mEmptyView;

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        initRecycleView();
        initData();

        //本阶段只做交易物流和账户通知两个，活动促销和通知消息不做，你显示空页面就好啦
        if (getCategoryType() == TYPE_MSG_LOGISTICS || getCategoryType() == TYPE_ACCOUNT_NOTIFY || getCategoryType() == TYPE_EVENT_PROMOTION) {
            getNotifyList();
        } else {
            mAdapter.setEmptyView(mEmptyView);
        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    /**
     * 页面类型
     */
    public abstract int getItemType();

    /**
     * Category类型
     */
    public abstract int getCategoryType();

    /**
     * 初始化RecycleView
     */
    private void initRecycleView() {
        lyPullRefresh.setEnableRefresh(true);
        lyPullRefresh.setOnRefreshListener(this);
        lyPullRefresh.setOnLoadMoreListener(this);
        lyPullRefresh.setRefreshFooter(new DefaultRefreshFooter(getContext()));

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        if (getCategoryType() == TYPE_MSG_LOGISTICS || getCategoryType() == TYPE_NOTIFY_MESSAGE) {
            recyclerView.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .colorResId(R.color.color_f7f7f7)
                    .sizeResId(R.dimen.dp_8)
                    .build());
        }
        mAdapter = new MessageNotifyAdapter(_mActivity);
        recyclerView.setAdapter(mAdapter);

        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                //进入详情页
                if (getCategoryType() == TYPE_EVENT_PROMOTION) {
                    MessageNotifyBean.NotifyInfo item = mAdapter.getData().get(i);
                    String mark = item.getMark();
                    WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(MessageNotifyBaseFragment.this);
                    Link link = JsonHelper.parseJson2Obj(mark,Link.class);
                    widgetsSkipHelper.skipFragment(link);

                } else {
                    MessageNotifyBean.NotifyInfo item = mAdapter.getData().get(i);
                    String appUrl = item.getAppUrl();
                    String mark = item.getMark();
                    if(!TextUtils.isEmpty(appUrl)){
                        JiGuangJumpHelper jiGuangJumpHelper = new JiGuangJumpHelper(MessageNotifyBaseFragment.this);
                        jiGuangJumpHelper.linkJump(appUrl, mark);
                    }
                }

            }
        });
    }

    /**
     * 初始化数据
     */
    private void initData() {
        if (getCategoryType() == TYPE_NOTIFY_MESSAGE) {
            mEmptyView = new YJGEmptyView(getContext(), YJGEmptyView.TYPE_NO_MESSAGE);
        } else {
            mEmptyView = new YJGEmptyView(getContext(), YJGEmptyView.TYPE_NO_MESSAGE);
        }
    }

    @OnClick({R.id.iv_goback})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                //返回
                pop();
                break;
        }
    }

    /**
     * 获取消息列表
     * isUpdate=true&pageNo=1&pageSize=10&modeType=1&categoryParent=0&companyId=2100001&guid=t1628610305059
     */
    @SuppressLint("CheckResult")
    private void getNotifyList() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("isUpdate", true);
        options.put("pageNo", pageNo);
        options.put("pageSize", 10);
        options.put("modeType", 1);
        options.put("categoryParent", getCategoryType());
        options.put("guid", "t1628610305059");
        RetrofitClient.getInstance().getNewApiService()
                .getAccountNotifyMsgList(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<MessageNotifyBean>(_mActivity) {
                    @Override
                    public void onSuccess(MessageNotifyBean data) {
                        hideLoading();
                        if (data != null) {
                            bindNotifyData(data.getData());
                        }
                    }

                    @Override
                    public void onFailure(String code, String message) {
                        super.onFailure(code, message);
                        if (pageNo == 1) {
                            mAdapter.setEmptyView(mEmptyView);
                        }
                        hideLoading();
                    }
                });
    }

    /**
     * 绑定商品列表信息
     */
    private void bindNotifyData(List<MessageNotifyBean.NotifyInfo> itemList) {
        lyPullRefresh.finishRefresh();//完成刷新
        lyPullRefresh.finishLoadMore();
        if (itemList == null || itemList.isEmpty()) {
            lyPullRefresh.setEnableLoadMore(false);
            if (pageNo == 1) {
                mAdapter.setEmptyView(mEmptyView);
            }
        } else {
            lyPullRefresh.setEnableLoadMore(true);
        }
        if (itemList == null) {
            return;
        }
        //设置数据类型
        for (MessageNotifyBean.NotifyInfo notifyInfo : itemList) {
            notifyInfo.setItemType(getItemType());
        }
        if (pageNo == 1) {
            mAdapter.setNewData(itemList);
        } else {
            mAdapter.addData(itemList);
        }
    }

    @Override
    public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
        pageNo++;
        getNotifyList();
    }

    @Override
    public void onRefresh(@NonNull RefreshLayout refreshLayout) {
        pageNo = 1;
        getNotifyList();
    }
}
