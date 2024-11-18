package com.yijiago.ecstore.group.fragment;

import android.os.Bundle;
import android.os.Parcel;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.flyco.tablayout.SlidingTabLayout;
import com.flyco.tablayout.listener.OnTabSelectListener;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.fragment.ScanFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.platform.usercenter.fragment.OrderChildFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.ZiTiOrderDetailFragment;
import com.yijiago.ecstore.qrcode.fragment.QRCodeScanFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.utils.ZxingUtils;
import com.yijiago.ecstore.widget.SeaEditText;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

//自提管理
public class ZiTiManagementFragment extends BaseFragment {

    @BindView(R.id.ly_tab_bar)
    SlidingTabLayout mInnerTabLy;
    @BindView(R.id.tv_select_all)
    TextView mTvSelectAll;
    @BindView(R.id.vp_ziti)
    ViewPager mVpZiTi;
    @BindView(R.id.et_keyword)
    SeaEditText etKeyWord;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @OnClick({R.id.iv_goback, R.id.tv_select_all, R.id.ll_scan_holder})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_select_all:
                break;
            case R.id.ll_scan_holder:
                start(QRCodeScanFragment.newInstance(QRCodeScanFragment.TYPE_OTHER, new QRCodeScanFragment.OnScanResultListener() {
                    @Override
                    public void onScanResult(int type, String result) {
                        //startSearch(result);
                        showToast(result);
                    }

                    @Override
                    public int describeContents() {
                        return 0;
                    }

                    @Override
                    public void writeToParcel(Parcel dest, int flags) {

                    }
                }));
                break;
        }
    }

//    public void startSearch(String result) {
//        showLoading();
//        List<String> option = new ArrayList<>();
//        option.add(result);
//        RetrofitClient.getInstance().getNewApiService()
//                .getZiTiOrder(option)
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(restut -> {
//                    hideLoading();
//                    if (null != restut && restut.getData().size() >= 1) {
//                        start(ZiTiOrderDetailFragment.getInstance(restut.getData().get(0).getOrderCode()));
//                    } else {
//                        showToast(restut.getMessage());
//                    }
//                }, throwable -> {
//                    showToast("未找到任何订单");
//                    hideLoading();
//                });
//    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_ziti_management;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        initChiefAchievement();
        etKeyWord.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    AppUtil.hideSoftInputMethod(getContext(), etKeyWord);
                    if (null != fragments) {
                        for (int i = 0; i < fragments.size(); i++) {
                            ((OrderChildFragment) fragments.get(i)).setSearchParams(etKeyWord.getText().toString().trim());
                        }
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private List<Fragment> fragments;

    private void initChiefAchievement() {
//        mTvSelectAll.setVisibility(View.GONE);
        final String[] titles = getTitles();

        mVpZiTi.setOffscreenPageLimit(5);
        fragments = getFragments(titles);
        mVpZiTi.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), fragments));


        mInnerTabLy.setViewPager(mVpZiTi, titles);
        mInnerTabLy.setCurrentTab(0);
        mInnerTabLy.setOnTabSelectListener(new OnTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
//                if (position == 0) {
////                    mTvSelectAll.setVisibility(View.VISIBLE);
//                } else {
//                    mTvSelectAll.setVisibility(View.GONE);
//                }
            }

            @Override
            public void onTabReselect(int position) {

            }
        });
    }

    private List<Fragment> getFragments(String[] titles) {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < titles.length; i++) {
            Bundle bundle = new Bundle();
            bundle.putInt(OrderChildFragment.ZITI_TYPE, OrderChildFragment.TYPE_ZITI);
            bundle.putInt(OrderChildFragment.ZITI_POS, i);

            OrderChildFragment fragment = new OrderChildFragment();
            fragment.setArguments(bundle);

            fragments.add(fragment);
        }
        return fragments;
    }


    private String[] getTitles() {
        return new String[]{ "待提货", "退款 /售后", "全部订单"};
    }
}
