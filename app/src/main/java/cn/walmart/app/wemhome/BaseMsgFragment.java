package cn.walmart.app.wemhome;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.gyf.immersionbar.ImmersionBar;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.databinding.FragmentCommonMsgBinding;
import cn.walmart.app.wemother.messagecenter.adapter.CommonMsgAdapter;
import cn.walmart.app.wemother.messagecenter.model.entity.OrderSectionEntity;
import cn.walmart.app.wemwidget.YJGLoadMoreView;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;

/**
 * @author j0d0pdy
 */
public abstract class BaseMsgFragment extends BaseFragment {
    protected FragmentCommonMsgBinding mViewBinding;
    protected BaseQuickAdapter<OrderSectionEntity, BaseViewHolder> mAdapter;
    protected MsgCentreViewModel mViewModel;

    protected int mCurrentPageNo = 1;
    protected int mTotalPage = 0;

    protected abstract String getPageTitle();

    protected abstract int getMsgType();

    protected abstract void onClickMsg(OrderSectionEntity item);

    protected abstract String getTip();

    protected abstract @DrawableRes int getEmptyIconRes();

    protected final BaseFragment getFragment() {
        return this;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_common_msg;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mViewBinding = FragmentCommonMsgBinding.inflate(inflater);
        return mViewBinding.getRoot();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.white)
                .init();
    }

    protected BaseQuickAdapter<OrderSectionEntity, BaseViewHolder> createAdapter() {
        return new CommonMsgAdapter();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mViewBinding.backIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pop();
                mViewModel.getMsgPage(BaseMsgFragment.this, 1, getMsgType());
            }
        });

        mViewBinding.titleTv.setText(getPageTitle());

        mAdapter = createAdapter();
        View emptyView = LayoutInflater.from(requireContext())
                .inflate(R.layout.view_msg_list_empty, mViewBinding.getRoot(), false);
        TextView tipView = emptyView.findViewById(R.id.tip_tv);
        tipView.setText(getTip());
        ImageView emptyIconView = emptyView.findViewById(R.id.icon_iv);
        emptyIconView.setImageResource(getEmptyIconRes());
        mAdapter.setEmptyView(emptyView);
        mAdapter.setLoadMoreView(new YJGLoadMoreView());
        mAdapter.setEnableLoadMore(true);
        mAdapter.setUpFetchEnable(true);
        mAdapter.bindToRecyclerView(mViewBinding.msgList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        mViewBinding.msgList.setLayoutManager(layoutManager);
        mViewBinding.msgList.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .color(Color.TRANSPARENT)
                .size(getResources().getDimensionPixelSize(R.dimen.dp_8))
                .showFirstDivider()
                .showLastDivider()
                .build());

        mAdapter.setOnItemClickListener((baseQuickAdapter, view1, i) -> {
            OrderSectionEntity item = mAdapter.getItem(i);
            if (item == null || item.isHeader) {
                return;
            }

            if (ignoreType(item)) {
                return;
            }

            onClickMsg(item);
        });
        mAdapter.setOnLoadMoreListener(() -> {
            if (mCurrentPageNo < mTotalPage) {
                mAdapter.setUpFetching(true);
                mViewModel.getMsgPage(this, mCurrentPageNo + 1, getMsgType());
            }
        }, mViewBinding.msgList);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        mViewModel = new ViewModelProvider(this).get(MsgCentreViewModel.class);

        mViewModel.msgPageLiveData.observe(this, orderVO -> {
            mAdapter.setUpFetching(false);

            if (orderVO.succeed) {
                mCurrentPageNo = orderVO.pageNo;
                mTotalPage = orderVO.totalPage;

                if (mCurrentPageNo == 1) {
                    mAdapter.setNewData(orderVO.data);
                } else {
                    mAdapter.addData(orderVO.data);
                }

                if (mCurrentPageNo < mTotalPage) {
                    mAdapter.loadMoreComplete();
                } else {
                    mAdapter.loadMoreEnd();
//                    mViewBinding.ivMoreShow.setVisibility(View.VISIBLE);
                }

            } else {
                if (orderVO.targetPageNo > 1) {
                    mAdapter.loadMoreFail();
                }
            }
        });

        mViewModel.getMsgPage(this, 1, getMsgType());
    }

    protected boolean ignoreType(OrderSectionEntity item) {
        return item.t.pageType == 18 || item.t.pageType == 19;
    }
}
