package com.yijiago.ecstore.platform.goods.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.GoodsCommentAdapter;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * desc 全部评价页
 *
 * @aythor llliao
 * Created on 2021/7/25 15:07.
 */
public class GoodsEvaluateFragment extends BaseFragment {

    private static final String GOODS_ID = "GOODS_ID";
    private static final String STORE_ID = "STORE_ID";
    private static final String ORDER_CODE = "ORDER_CODE";
    @BindView(R.id.ll_root)
    LinearLayout ll_root;
    @BindView(R.id.iv_goback)
    ImageView mIvGoback;
    @BindView(R.id.tv_title)
    TextView mTvTitle;
    @BindView(R.id.ly_title_bar)
    RelativeLayout mLyTitleBar;
    @BindView(R.id.rv_evaluate_type)
    RecyclerView mRvEvaluateType;
    @BindView(R.id.rv_evaluate_record)
    RecyclerView mRvEvaluateRecord;
    //商品id
    private String goodsId;
    //店铺id
    private String storeId = "";
    //订单id
    private String orderCode = "";
    private GoodsEvaluateTypeAdapter mGoodsEvaluateTypeAdapter;
    private GoodsCommentAdapter mHomeShopCommentAdapter;
    private int lastPosition;//上次点击的评价类型位置
    private boolean mLoadingMore = false;
    private int mCurNum = 1;
    private boolean mNoMoreData = false;
    private View emptyView;

    // 1.商品详情 (mpId不能为空不用传ut)
    // 2.个人中心订单评价 (orderCode、ut不能为空)
    // 3.个人中心商品评价 默认为1 (mpId与orderCode、ut不能为空)
    // 4.店铺首页店铺商品评价(storeId不能为空)
    /**
     * 上拉加载更多
     */
    private final RecyclerView.OnScrollListener mOnRecycleViewScrollListener = new RecyclerView.OnScrollListener() {
        private int mLastVisibileItemPosition;

        @Override
        public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
            super.onScrolled(recyclerView, dx, dy);
            LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
            mLastVisibileItemPosition = layoutManager.findLastVisibleItemPosition();

        }

        @Override
        public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
            super.onScrollStateChanged(recyclerView, newState);
            if (null != mHomeShopCommentAdapter && newState == RecyclerView.SCROLL_STATE_IDLE && mLastVisibileItemPosition + 1 == mHomeShopCommentAdapter.getItemCount()) {//加在更多
                if (mLoadingMore || mNoMoreData) {
                    return;
                }
                mLoadingMore = true;
                mCurNum++;
                getComment(lastPosition, true);
            }
        }
    };

    /**
     * 参数说明：根据对应功能传值，不需要的传空
     * 个人中心商品评价  goodsId orderCode都要传
     *
     * @param goodsId   商品id
     * @param storeId   店铺id
     * @param orderCode 订单id
     * @return
     */
    public static GoodsEvaluateFragment newInstance(String goodsId, String storeId, String orderCode) {
        Bundle args = new Bundle();
        args.putString(GOODS_ID, goodsId);
        args.putString(STORE_ID, storeId);
        args.putString(ORDER_CODE, orderCode);
        GoodsEvaluateFragment fragment = new GoodsEvaluateFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        goodsId = getArguments() != null ? getArguments().getString(GOODS_ID) : "";
        storeId = getArguments() != null ? getArguments().getString(STORE_ID) : "";
        orderCode = getArguments() != null ? getArguments().getString(ORDER_CODE) : "";
    }

    @Override
    public void onLazyInitViewExt(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .statusBarDarkFont(true)
                .statusBarColor(R.color.color_white)
                .init();

//        if (mRvEvaluateRecord.getItemDecorationCount() == 0) {
//            // recyclerview 回收导致重复添加 ItemDecoration
//            mRvEvaluateRecord.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
//                    .showFirstDivider()
//                    .showLastDivider()
//                    .sizeResId(R.dimen.dp_8)
//                    .colorResId(R.color.color_transparent)
//                    .build());
//        }

        mGoodsEvaluateTypeAdapter = new GoodsEvaluateTypeAdapter(null);
        mRvEvaluateType.setLayoutManager(new FlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP));
        mRvEvaluateType.setAdapter(mGoodsEvaluateTypeAdapter);
        mGoodsEvaluateTypeAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                //获取商品评价数据
                mCurNum = 1;
                mNoMoreData = false;
                getComment(i, false);
            }
        });
        mHomeShopCommentAdapter = new GoodsCommentAdapter();
        mRvEvaluateRecord.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        mRvEvaluateRecord.setHasFixedSize(true);
        mRvEvaluateRecord.setAdapter(mHomeShopCommentAdapter);
        mRvEvaluateRecord.setOnScrollListener(mOnRecycleViewScrollListener);
        mHomeShopCommentAdapter.setGotoOnClick(new GoodsCommentAdapter.GotoOnClick() {
            @Override
            public void gotoOnClick(String url) {
                start(LookBigImgFragment.newInstance(url));
            }
        });

        emptyView = new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT);
        ll_root.addView(emptyView);

        //获取商品评价数据
        getComment(0, false);

    }

    @Override
    protected int getLayoutId() {
        return R.layout.goods_evaluate_fragment;
    }


    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.view_top)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();

    }

    @OnClick(R.id.iv_goback)
    public void onViewClicked(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    //点击评价类型逻辑
    private void selectType(int position) {
        if (lastPosition == position) {
            return;
        }
        mGoodsEvaluateTypeAdapter.getData().get(lastPosition).setSelect(false);
        mGoodsEvaluateTypeAdapter.getData().get(position).setSelect(true);
        lastPosition = position;
        mGoodsEvaluateTypeAdapter.notifyDataSetChanged();

    }

    /**
     * 获取商品评价
     */
    public void getComment(int position, boolean loodMore) {
        int labelFlag = 0;
        //评价类型对应的labelflag
        if (mGoodsEvaluateTypeAdapter.getData().size() > position) {
            labelFlag = mGoodsEvaluateTypeAdapter.getData().get(position).getLabelflag();
        }
//        评论来源
//        1.商品详情 (mpId不能为空不用传ut)
//        2.个人中心订单评价 (orderCode、ut不能为空)
//        3.个人中心商品评价 (mpId与orderCode、ut不能为空)
//        4.店铺首页店铺商品评价(storeId不能为空)
        int commentSource = 0;
        if (!TextUtils.isEmpty(goodsId)) {
            commentSource = 1;
        }
        if (!TextUtils.isEmpty(storeId)) {
            commentSource = 4;
        }
        if (!TextUtils.isEmpty(orderCode)) {
            commentSource = 2;
        }
        if (!TextUtils.isEmpty(goodsId) && !TextUtils.isEmpty(orderCode)) {
            commentSource = 3;
        }
        RetrofitClient.getInstance().getNewApiService()
                .getComment("110108", "0", "zh_CN", goodsId, storeId, orderCode, commentSource, mCurNum, "10", "1", "0", labelFlag)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mLoadingMore = false;
                    if (result != null) {
                        if (result.getMpLabelList() != null) {
                            //评价类型
                            if (result.getMpLabelList().size() > 0 && lastPosition == 0) {
                                result.getMpLabelList().get(0).setSelect(true);
                            }
                            mGoodsEvaluateTypeAdapter.setNewData(result.getMpLabelList());
                            //处理评论类型逻辑和UI
                            selectType(position);
                        }
                        //处理评价信息
                        if (result.getMpcList() != null && result.getMpcList().getListObj() != null) {
                            if (loodMore) {
                                mHomeShopCommentAdapter.addMoreCommentData(result.getMpcList().getListObj());
                            } else {
                                mHomeShopCommentAdapter.notifyCommentData(result.getMpcList().getListObj());
                            }
                            checkNoMoreData(result);
                        }
                    }
                    if (mHomeShopCommentAdapter.getItemCount() > 0) {
                        emptyView.setVisibility(View.GONE);
                    } else {
                        emptyView.setVisibility(View.VISIBLE);
                    }
                    hideLoading();
                }, throwable -> {
                    hideLoading();
                    mLoadingMore = false;
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    private void checkNoMoreData(ShopCommentBean.DataBean result) {
        mNoMoreData = result.getRatingUserCount() <= mCurNum * 10;
    }

    class GoodsEvaluateTypeAdapter extends BaseQuickAdapter<ShopCommentBean.DataBean.MpLabelListBean, BaseViewHolderExt> {
        public GoodsEvaluateTypeAdapter(List<ShopCommentBean.DataBean.MpLabelListBean> data) {
            super(R.layout.goods_evaluate_type_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt baseViewHolderExt, ShopCommentBean.DataBean.MpLabelListBean mpLabelListBeans) {
            baseViewHolderExt.setBackgroundRes(R.id.tv_keyword, mpLabelListBeans.isSelect() ? R.drawable.bg_ffebeb_fill_r100 : R.drawable.bg_f5f5f5_fill_r100);
            baseViewHolderExt.setTextColor(R.id.tv_keyword, mpLabelListBeans.isSelect() ? Color.parseColor("#FF4050") : Color.parseColor("#333333"));
            baseViewHolderExt.setText(R.id.tv_keyword, mpLabelListBeans.getLabelName());
        }
    }
}
