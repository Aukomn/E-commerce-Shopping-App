package cn.walmart.app.o2ohome.shopdetails.fragment;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemhome.adapter.CmsHomeAdapter;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.wemwidget.YJGEmptyView;
import cn.walmart.app.widget.YJGLoadMoreView;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class HomeShopDetailsWidgetFragment extends BaseFragment {
    CmsHomeAdapter mCmsHomeAdapter;
    //记录最后一个挂件
    String lastCmsType;
    int lastCmsTypeNum;

    private String mShopId;

    @BindView(R.id.rv_container)
    RecyclerView mContainerRV;

    public static HomeShopDetailsWidgetFragment getInstance(String shopId) {
        HomeShopDetailsWidgetFragment fragment = new HomeShopDetailsWidgetFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.home_shop_details_widgets;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        mShopId = getArguments().getString("data");

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        mContainerRV.setLayoutManager(linearLayoutManager);
        mContainerRV.addOnScrollListener(getOnScrollChangeListener());
        mCmsHomeAdapter = new CmsHomeAdapter((BaseFragment) getParentFragment());
        mContainerRV.setAdapter(mCmsHomeAdapter);

        getWidgetsInfo();
    }

    private void getWidgetsInfo() {

        RetrofitClient.getInstance().getNewApiService()
                .getHomeDetailsReleasePage("zh_CN","1", "0", "11", mShopId,"3")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ReleasePageBeans -> {

                    final List<PlatformPageMultiItem> multiItems = transformDataForProvider(ReleasePageBeans);
                    mCmsHomeAdapter.setEmptyView(new YJGEmptyView(getContext()));
                    mCmsHomeAdapter.setNewData(multiItems);
                    mCmsHomeAdapter.loadMoreEnd();
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 数据结构转换，非常重要，全部数据模型，并在 adapter 中区分对应数据
     *
     * @return
     */
    private List<PlatformPageMultiItem> transformDataForProvider(ReleasePageBean releasePageBean) {
        String bgColor = releasePageBean.getBgColor();
        final List<PlatformPageMultiItem> multiItems = new ArrayList<>();

        return multiItems;
    }

    private RecyclerView.OnScrollListener getOnScrollChangeListener() {
        return new RecyclerView.OnScrollListener() {

            final int bannerHeight = ScreenUtil.dp2px(240);
            final int screenHeight = ScreenUtil.getDisplayHeight();
            int totalDy = 0;

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                totalDy = Math.max(0, totalDy + dy);

                View lastChildView = recyclerView.getLayoutManager().getChildAt(recyclerView.getLayoutManager().getChildCount() -1);
                int lastChildBottom = lastChildView.getBottom();
                int recyclerBottom = recyclerView.getBottom() - recyclerView.getPaddingBottom();
                int lastPosition = recyclerView.getLayoutManager().getPosition(lastChildView);

                if (lastChildBottom == recyclerBottom && lastPosition == recyclerView.getLayoutManager().getItemCount() - 1) {
                    //滑动到底部,通知去加载
                    mCmsHomeAdapter.load(lastCmsTypeNum);
                }

            }
        };
    }

    /**
     * 刷新数据
     */
    public void refreshWidgetsData() {
        getWidgetsInfo();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

}
