package com.yijiago.ecstore.messagecenter.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.sobot.chat.ZCSobotApi;
import com.sobot.chat.api.model.ConsultingContent;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.messagecenter.adapter.MyFollowAdapter;
import com.yijiago.ecstore.messagecenter.listener.ServiceGoodsOrderListener;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.platform.usercenter.bean.CollectionGoodBean;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

import java.util.List;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: MyFollowFragment
 * Description: 我的关注
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.messagecenter.fragment
 * @date 2021/7/17 9:17 PM
 */
public class MyFollowFragment extends BaseFragment implements OnRefreshListener, OnLoadMoreListener {
    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout lyPullRefresh;

    @BindView(R.id.rv_container)
    RecyclerView mRecyclerView;

    /**
     * 页数
     */
    private int page = 1;

    /**
     * 我的关注适配器
     */
    private MyFollowAdapter mAdapter;

    /**
     * 监听
     */
    private ServiceGoodsOrderListener orderListener;

    /**
     * 创建对象
     */
    public static MyFollowFragment newInstance() {
        return new MyFollowFragment();
    }

    /**
     * 设置客服订单弹框监听
     */
    public void setOrderListener(ServiceGoodsOrderListener orderListener) {
        this.orderListener = orderListener;
    }

    /**
     * 当前页面布局
     */
    @Override
    protected int getLayoutId() {
        return R.layout.message_center_my_follow;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        initRecyclerView();
        getMyFollowData(true);
    }

    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        mAdapter = new MyFollowAdapter(getContext(), null);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mRecyclerView.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
        .colorResId(R.color.color_eeeeee)
        .sizeResId(R.dimen.dp_1)
        .margin(25, 25)
        .showFirstDivider()
        .showLastDivider()
        .build());
        mRecyclerView.setAdapter(mAdapter);

        //我的关注item点击
        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                CollectionGoodBean.ListObj data = (CollectionGoodBean.ListObj) adapter.getData().get(i);
                if (data == null) {
                    return;
                }
                // 在用户与客服对话时，经常需要将如咨询商品或订单发送给客服以便客服查看。咨询对象目前最多支持发送5个属性(title,imgUrl,fromUrl,describe,lable)，其中(title,fromUrl)为必填字段，如下以商品举例说明：
                //咨询内容
                ConsultingContent consultingContent = new ConsultingContent();
                //咨询内容标题，必填
                consultingContent.setSobotGoodsTitle(data.getChineseName());
                //咨询内容图片，选填 但必须是图片地址
                consultingContent.setSobotGoodsImgUrl(data.getPicUrl());
                //咨询来源页，必填
                consultingContent.setSobotGoodsFromUrl("www.sobot.com");
                //描述，选填
                consultingContent.setSobotGoodsDescribe(data.getChineseName());
                //标签，选填
                consultingContent.setSobotGoodsLable("￥2150");
                //转人工后是否自动发送
                //consultingContent.setAutoSend(true);
                ZCSobotApi.sendProductInfo(MyFollowFragment.this.getContext(), consultingContent);

                if (orderListener != null) {
                    orderListener.dismiss();
                }
            }
        });
    }

    /**
     * 获取我的关注数据
     */
    @SuppressLint("CheckResult")
    private void getMyFollowData(boolean isShowLoading) {
        if (isShowLoading) {
            showLoading();
        }
        RetrofitClient.getInstance().getNewApiService()
                .queryFollowData(page, 10, "1")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    bindData(result);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 绑定数据
     */
    private void bindData(CollectionGoodBean bean) {
        lyPullRefresh.finishRefresh();
        lyPullRefresh.finishLoadMore();
        if (bean == null) {
            if (page == 1 && mAdapter.getItemCount() <= 0) {
                mAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
            }
            return;
        }
        if (page == 1) {
            if (bean.getData() != null && !bean.getData().getListObj().isEmpty()) {
                mAdapter.setNewData(bean.getData().getListObj());
            } else if (mAdapter.getItemCount() <= 0) {
                mAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
            }
        } else {
            if (bean.getData() != null && !bean.getData().getListObj().isEmpty()) {
                mAdapter.addData(bean.getData().getListObj());
            }
        }
    }

    /**
     * 加载更多
     */
    @Override
    public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
        page++;
        getMyFollowData(false);
    }

    /**
     * 刷新数据
     */
    @Override
    public void onRefresh(@NonNull RefreshLayout refreshLayout) {
        page = 1;
        getMyFollowData(false);
    }

}
