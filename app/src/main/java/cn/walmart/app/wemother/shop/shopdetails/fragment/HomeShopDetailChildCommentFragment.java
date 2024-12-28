package cn.walmart.app.wemother.shop.shopdetails.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.shop.shopdetails.adapter.HomeShopCommentAdapter;
import cn.walmart.app.wemother.shop.fragment.GoodsEvaluateFragment;
import cn.walmart.app.wemother.shop.fragment.LookBigImgFragment;
import cn.walmart.app.wemother.shop.shopdetails.bean.ShopCommentBean;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 店铺商品评价子页面
 */
public class HomeShopDetailChildCommentFragment extends BaseFragment {
    private String mShopId;
    private HomeShopCommentAdapter adapter;
    private TextView tvTitle, tvSeeAll;
    private FrameLayout flTitleHolder;
    private RecyclerView mRcCommentList;
//    private boolean mLoadingMore = false;
//    private int mCurNum = 1;

    public static HomeShopDetailChildCommentFragment getInstance(String shopId) {
        HomeShopDetailChildCommentFragment fragment = new HomeShopDetailChildCommentFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_home_shop_detail_child_comment;
    }


    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mShopId = getArguments().getString("data");
        tvTitle = findViewById(R.id.tv_child_title);
        tvSeeAll = findViewById(R.id.tv_see_all);
        mRcCommentList = findViewById(R.id.rc_comment_list);
//        mRcCommentList.setOnScrollListener(mOnRecycleViewScrollListener);
        getCommentList();
    }

    /**
     * 获取评论列表
     */
    public void getCommentList() {
        showLoading();
        String userId = "";
        try {
            userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        RetrofitClient.getInstance().getNewApiService()
                .getServiceShopComment("3000", "1", "3", "0", "0", userId, "3", "4", mShopId)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    setCommentData(result.getData());
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 设置评论数据
     *
     * @param data
     */
    private void setCommentData(ShopCommentBean.DataBean data) {
        tvTitle.setText("商品评价(" + data.getRatingUserCount() + ")");
        tvSeeAll.setVisibility(View.VISIBLE);
        tvSeeAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((SupportFragment) getParentFragment()).start(GoodsEvaluateFragment.newInstance("", mShopId, ""));
            }
        });
        if (null == adapter) {
            adapter = new HomeShopCommentAdapter();
            mRcCommentList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
            mRcCommentList.setHasFixedSize(true);
            mRcCommentList.setAdapter(adapter);
            adapter.notifyCommentData(data.getMpcList().getListObj());
        } else {
            adapter.notifyCommentData(data.getMpcList().getListObj());
        }
        adapter.setGotoOnClick(new HomeShopCommentAdapter.GotoOnClick() {
            @Override
            public void gotoOnClick(String url) {
                start(LookBigImgFragment.newInstance(url));
            }
        });


    }

    /**
     * 刷新数据
     */
    public void refreshCommentData() {
        getCommentList();
    }
}
