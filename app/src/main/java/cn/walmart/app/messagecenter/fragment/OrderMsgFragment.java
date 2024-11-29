package cn.walmart.app.messagecenter.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.gyf.immersionbar.ImmersionBar;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.databinding.FragmentOrderMsgBinding;
import cn.walmart.app.messagecenter.adapter.OrderMsgAdapter;
import cn.walmart.app.messagecenter.viewmodel.MsgCentreViewModel;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

/**
 * @author j0d0pdy
 */
public class OrderMsgFragment extends BaseFragment {
    private FragmentOrderMsgBinding mViewBinding;
    private OrderMsgAdapter mAdapter;
    private MsgCentreViewModel mViewModel;

    private int mCurrentPageNo = 1;
    private int mTotalPage = 0;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_order_msg;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mViewBinding = FragmentOrderMsgBinding.inflate(inflater);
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

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mViewBinding.backIv.setOnClickListener(v -> pop());

        mAdapter = new OrderMsgAdapter();
        mViewBinding.msgList.setAdapter(mAdapter);
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        mViewBinding.msgList.setLayoutManager(layoutManager);
        mViewBinding.msgList.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .color(Color.TRANSPARENT)
                .size(getResources().getDimensionPixelSize(R.dimen.dp_8))
                .showFirstDivider()
                .showLastDivider()
                .build());

        mAdapter.setOnItemClickListener((baseQuickAdapter, view1, i) -> {
            //TODO 去订单
        });

        mAdapter.setUpFetchEnable(true);
        mAdapter.setUpFetchListener(() -> mViewModel.getMsgPage(OrderMsgFragment.this, 1, 1));

        mAdapter.setEnableLoadMore(true);
        mAdapter.setOnLoadMoreListener(() -> mViewBinding.msgList.post(() -> {
            if (mCurrentPageNo < mTotalPage) {
                mAdapter.setUpFetching(true);
                mViewModel.getMsgPage(this, mCurrentPageNo + 1, 1);
            } else {
                mAdapter.loadMoreEnd();
            }
        }), mViewBinding.msgList);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        mViewModel = new ViewModelProvider(this).get(MsgCentreViewModel.class);

        mViewModel.msgPageLiveData.observe(this, orderVO -> {
            if (orderVO.succeed) {
                mCurrentPageNo = orderVO.pageNo;
                mTotalPage = orderVO.totalPage;

                if (mCurrentPageNo == 1) {
                    mAdapter.setUpFetching(false);
                    mAdapter.setNewData(orderVO.data);
                } else if (mCurrentPageNo < mTotalPage) {
                    mAdapter.addData(orderVO.data);
                    mAdapter.loadMoreComplete();
                }

            } else {
                if (orderVO.targetPageNo > 1) {
                    mAdapter.loadMoreFail();
                } else {
                    mAdapter.setUpFetching(false);
                }
            }
        });

        mViewModel.getMsgPage(this, 1, 1);
    }
}
