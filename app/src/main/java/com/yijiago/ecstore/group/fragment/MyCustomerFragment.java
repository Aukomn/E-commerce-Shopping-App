package com.yijiago.ecstore.group.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.platform.usercenter.adapters.CustomerItemAdapter;
import com.yijiago.ecstore.platform.usercenter.bean.GetMyCustomerBean;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.widget.SeaEditText;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//我的客户
public class MyCustomerFragment extends BaseFragment {

    @BindView(R.id.edt_search)
    EditText edtSearch;
    @BindView(R.id.rc_customer_list)
    RecyclerView rcCustomerList;
    private int mCurPage = 1;
    private FrameLayout mFlNoAny, mFlNoSearchAny;

    private CustomerItemAdapter customerItemAdapter;
    private String mixParam = "";

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.group_my_customer;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mFlNoAny = findViewById(R.id.fl_no_any);
        mFlNoSearchAny = findViewById(R.id.fl_no_search_any);
        edtSearch.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    String trim = edtSearch.getText().toString().trim();
                    if (TextUtils.isEmpty(trim)) {
                        return false;
                    }
                    mixParam = trim;
                    mCurPage = 1;
                    getMyCustomerList();
                }
                return false;
            }
        });
        getMyCustomerList();
    }

    private void getMyCustomerList() {
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("pageNum", mCurPage);
        option.put("pageSize", 10);
        option.put("mixParam", mixParam);

        RetrofitClient.getInstance().getNewApiService()
                .searchCustomerListl(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(myCustomerBean -> {
                    hideLoading();
                    setData(myCustomerBean);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });

    }


    private void setData(GetMyCustomerBean myCustomerBean) {
        if (myCustomerBean.getTotal() != 0) {
            mFlNoSearchAny.setVisibility(View.GONE);
            mFlNoAny.setVisibility(View.GONE);
        }
        if (myCustomerBean.getTotal() == 0) {//说明没有任何客户
            if (TextUtils.isEmpty(mixParam)) {
                mFlNoAny.setVisibility(View.VISIBLE);
                edtSearch.setEnabled(false);
            } else {
                mFlNoSearchAny.setVisibility(View.VISIBLE);
                customerItemAdapter.setEmptyView(R.layout.fragment_my_customer_no_search_any);
            }
        }
        if (null != customerItemAdapter) {
            if (mCurPage == 1) {
                customerItemAdapter.setNewData(myCustomerBean.getData());
            } else {
                customerItemAdapter.addData(myCustomerBean.getData());
            }
            if (mCurPage * 10 >= myCustomerBean.getTotal()) {
                customerItemAdapter.setEnableLoadMore(false);
            }
            mCurPage++;
            return;
        }
        rcCustomerList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        customerItemAdapter = new CustomerItemAdapter(myCustomerBean.getData());
        customerItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        customerItemAdapter.setEnableLoadMore(true);
        customerItemAdapter.setOnLoadMoreListener(() -> {
            getMyCustomerList();
        });
        customerItemAdapter.setOnItemChildClickListener(getOnItemChildClickListener());

        rcCustomerList.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_8)
                .colorResId(R.color.color_transparent)
                .showFirstDivider()
                .showLastDivider()
                .build());
        rcCustomerList.setAdapter(customerItemAdapter);
        if (mCurPage * 10 >= myCustomerBean.getTotal()) {
            customerItemAdapter.setEnableLoadMore(false);
        }
        mCurPage++;
    }


    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {

        };
    }
}
