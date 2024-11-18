package com.yijiago.ecstore.platform.usercenter.fragment;

import android.os.Bundle;
import android.view.View;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.willy.ratingbar.ScaleRatingBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.order.comment.widget.GoodsCommentAddScoreView;
import com.yijiago.ecstore.platform.usercenter.bean.CollectShopInfoBean;
import com.yijiago.ecstore.platform.usercenter.bean.CollectionShopBean;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 我的收藏   店铺收藏
 */
public class MyCollectionShopsFragment extends BaseFragment {

    @BindView(R.id.rv_shops_list)
    RecyclerView rv_shops_list;
    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout ly_pull_refresh;

    ShopsItemAdapter shopsItemAdapter;
    private List<Long> storeIds;

    private int mCurPage = 1;
    private int mPageNum = 15;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.my_collection_shops_fragment;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        shopsItemAdapter = new ShopsItemAdapter(null);
        shopsItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_COLLECTION_SHOP));
        shopsItemAdapter.setOnItemChildClickListener(getOnItemChildClickListener());
        shopsItemAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            CollectionShopBean.ListObj listObj = shopsItemAdapter.getItem(i);
            if (null != listObj && null != listObj.getProductOperateType()) {
                goToShopDetail(listObj.getProductOperateType().getOperateType(), listObj.getStoreId());
            } else {
                ToastUtil.alertCenter(getContext(), "后台未提供判断参数");
            }
        });
        shopsItemAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                getCollectionGoods();
            }
        }, rv_shops_list);
        if (rv_shops_list.getItemDecorationCount() == 0) {
            // recyclerview 回收导致重复添加 ItemDecoration
            rv_shops_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .showFirstDivider()
                    .showLastDivider()
                    .sizeResId(R.dimen.dp_8)
                    .colorResId(R.color.color_f8f8f8)
                    .build());
        }
        rv_shops_list.setAdapter(shopsItemAdapter);
        ly_pull_refresh.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mCurPage = 1;
                shopsItemAdapter.setEnableLoadMore(true);
                getCollectionGoods();
            }
        });
        mCurPage = 1;
        getCollectionGoods();
    }

    /**
     * 跳转店铺详情
     */
    private void goToShopDetail(int operateType, long storeId) {
        switch (operateType) {
            case 0: // 到家商家
                ((SupportFragment) getParentFragment()).start(HomeShopDetailsFragment.getInstance(String.valueOf(storeId)));
                break;
            case 3: // 服务类商家
                ((SupportFragment) getParentFragment()).start(NewServiceShopDetailFragment.getInstance(String.valueOf(storeId)));
                break;
            case 1: // 实物类商家
            case 2: // 跨境购商家
            case 4: // 全平台
                ((SupportFragment) getParentFragment()).start(GlobalShopFragment.newInstance(String.valueOf(storeId)));
                break;
            case 5: // 联盛团
                ((SupportFragment) getParentFragment()).start(new GroupFragment());
                break;
        }
    }

    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            final CollectionShopBean.ListObj item = shopsItemAdapter.getItem(position);

            switch (view.getId()) {
                case R.id.delete_collection:
                    new PromptNewPopup(getContext())
                            .setImg()
                            .setContent("确认删除该店铺吗？")
                            .setLeftText("取消")
                            .setRightText("确定")
                            .withRightClick(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    deleteCollection(item, position);
                                }
                            })
                            .showPopupWindow();
                    break;
            }
        };
    }

    /**
     * 获取收藏列表
     */
    private void getCollectionGoods() {
        if (mCurPage == 1) {
            showLoading();
        }
        //entityType 类别 1商品,2服务, 3店铺(商家),4图片,5文章,6个人(主播)
        RetrofitClient.getInstance()
                .getNewApiService()
                .favoriteStoreListPage("3", mCurPage, mPageNum)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    List<CollectionShopBean.ListObj> shopsList = result.getData().getListObj();
                    if (mCurPage == 1) {
                        ly_pull_refresh.finishRefresh(true);
                        shopsItemAdapter.setNewData(shopsList);
                    } else {
                        shopsItemAdapter.loadMoreComplete();
                        shopsItemAdapter.addData(shopsList);
                    }
                    if (shopsList != null && shopsList.size() > 0) {
                        storeIds = new ArrayList<>();
                        for (CollectionShopBean.ListObj listObj : shopsList) {
                            storeIds.add(listObj.getStoreId());
                        }
                        //获取店铺评分
                        getStoresDsr();
                    }
                    checkNoMoreData(result.getData().getTotal());
                    mCurPage++;
                }, throwable -> {
                    hideLoading();
                    if (mCurPage > 1) {
                        shopsItemAdapter.loadMoreFail();
                    } else {
                        ly_pull_refresh.finishRefresh(false);
                    }
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void checkNoMoreData(int total) {
        if (mCurPage * mPageNum >= total) {
            shopsItemAdapter.setEnableLoadMore(false);
        } else {
            shopsItemAdapter.setEnableLoadMore(true);
        }
    }


    //取消收藏
    public void deleteCollection(CollectionShopBean.ListObj item, int position) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .favoriteDelete("3", item.getStoreId(), item.getStoreId())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccessful()) {
                        ToastUtil.alert(getContext(), "取消收藏成功");
                        shopsItemAdapter.remove(position);
                    }

                }, throwable -> {
                    ToastUtil.alert(getContext(), "取消收藏失败");
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //获取店铺评分
    private void getStoresDsr() {
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", "2100001");
        options.put("storeIds", storeIds);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getStoresDsr(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.getData() != null && result.getData().size() > 0) {
                        for (CollectionShopBean.ListObj listObj : shopsItemAdapter.getData()) {
                            for (CollectShopInfoBean collectShopInfoBean : result.getData()) {
                                if (listObj.getStoreId() == collectShopInfoBean.getId()) {
                                    listObj.setMerchantRate(collectShopInfoBean.getMerchantRate());
                                }
                            }
                        }
                        shopsItemAdapter.notifyDataSetChanged();
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    class ShopsItemAdapter extends BaseQuickAdapter<CollectionShopBean.ListObj, BaseViewHolderExt> {
        public ShopsItemAdapter(@Nullable List<CollectionShopBean.ListObj> data) {
            super(R.layout.my_collection_shops_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CollectionShopBean.ListObj item) {
            helper.loadImage(R.id.iv_shop_picture, getContext(), item.getLogoUrl())
                    .setText(R.id.tv_shop_title, item.getStoreName())
                    .addOnClickListener(R.id.delete_collection);
            if (item.getMerchantRate() != null) {
                ScaleRatingBar scaleRatingBar = helper.getView(R.id.ly_rating);
                scaleRatingBar.setRating(Float.parseFloat(item.getMerchantRate()));
                helper.setText(R.id.score_tv, item.getMerchantRate() + "");
            }
        }
    }

}
