package com.yijiago.ecstore.platform.usercenter.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.platform.usercenter.JiuLongVipFragment;
import com.yijiago.ecstore.platform.usercenter.adapters.JiuLongInterestsListAdapter;
import com.yijiago.ecstore.platform.usercenter.adapters.JiuLongSalonListAdapter;
import com.yijiago.ecstore.platform.usercenter.bean.JiuLongDetailsListBean;
import com.yijiago.ecstore.platform.usercenter.bean.JiuLongSalonBean;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.H5WebFragment;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

//更多沙龙
public class JiuLongSalonListFragment extends BaseFragment implements View.OnClickListener {
    public static final String EXTRA_VIP = "isJiuLongVip";
    boolean isJiuLongVip;

    JiuLongSalonListAdapter jiuLongSalonListAdapter;

    @BindView(R.id.consumption_list)
    RecyclerView mRechargeListRV;

    @BindView(R.id.iv_goback)
    ImageView iv_goback;

    private int pageNo = 1;
    private int pageSize = 10;

    public static SupportFragment newInstance(boolean isJiuLongVip) {
        JiuLongSalonListFragment fragment = new JiuLongSalonListFragment();
        Bundle bundle = new Bundle();
        bundle.putBoolean(EXTRA_VIP, isJiuLongVip);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_000333)
                .init();
    }


    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        iv_goback.setOnClickListener(this);

        isJiuLongVip = getArguments().getBoolean(EXTRA_VIP);

        jiuLongSalonListAdapter = new JiuLongSalonListAdapter(getContext(),null);
        jiuLongSalonListAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ORDER));
        jiuLongSalonListAdapter.setLoadMoreView(new YJGLoadMoreView());
        jiuLongSalonListAdapter.setEnableLoadMore(false);
        jiuLongSalonListAdapter.setOnLoadMoreListener(() -> {
            getSalonTheme();
        });
        jiuLongSalonListAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                JiuLongSalonBean.ListObj data = (JiuLongSalonBean.ListObj)baseQuickAdapter.getItem(i);
                switch (view.getId()) {
                    case R.id.ly_sign_up:
                        signUp(data.getLink());
                        break;
                }
            }
        });

        mRechargeListRV.setAdapter(jiuLongSalonListAdapter);
        getSalonTheme();

    }

    private void signUp(String link) {
        AccountHelper.getInstance().doLoginIfNeed(JiuLongSalonListFragment.this, (currentFragment) -> {
            String appData = link;
            String token = AccountHelper.getInstance().getToken();
            String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
            start(H5WebFragment.getInstance(appData + "&ut=" + token + "&mobile=" + mobile));
        });
    }

    int total;
    /**
     * 沙龙预约
     */
    private void getSalonTheme() {
        Map<String, Object> option = new HashMap<>();
        option.put("itemsPerPage", pageSize);
        option.put("currentPage", pageNo);
        RetrofitClient.getInstance()
                .getNewApiService()
                .salonTheme(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    total = result.getData().getTotal();
                    setMultiItem(result.getData().getListObj());
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void setMultiItem(List<JiuLongSalonBean.ListObj> data) {
        if (pageNo == 1) {
            jiuLongSalonListAdapter.setJiuLongVip(isJiuLongVip);
            jiuLongSalonListAdapter.setNewData(data);
        } else {
            jiuLongSalonListAdapter.loadMoreComplete();
            jiuLongSalonListAdapter.addData(data);
        }
        checkNoMoreData(data);
        pageNo++;
    }

    private void checkNoMoreData(List<JiuLongSalonBean.ListObj> data) {
        if (data == null || data.size() == 0) {
            jiuLongSalonListAdapter.loadMoreEnd(false);
        } else {
            jiuLongSalonListAdapter.setEnableLoadMore(true);
        }
    }


    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:

                pop();
                break;
        }
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_jiu_long_salon_list;
    }

}
