package com.yijiago.ecstore.platform.usercenter.fragment.Invoicing;

import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.AbsoluteSizeSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.platform.usercenter.bean.IntegralListBean;
import com.yijiago.ecstore.platform.usercenter.bean.InvoicingListBean;
import com.yijiago.ecstore.popup.InvoicingResetPopup;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @description : 发票首页
 */
public class InvoicingListFragment extends BaseFragment {

    IntegralListItemAdapter integralListItemAdapter;

    @BindView(R.id.rl_integral)
    RecyclerView rl_integral;

    @BindView(R.id.tv_balance)
    TextView tv_balance;

    private int pageNo = 1;
    private int pageSize = 15;
    private int total = 0;
    private double maxAmount;

    @Override
    protected int getLayoutId() {
        return R.layout.invoicing_list_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
        pageNo = 1;
        getIntegralList();
    }

    @OnClick({R.id.iv_goback, R.id.tv_invoicing_application, R.id.tv_invoicing_notice})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_invoicing_application:
                start(InvoicingApplicationFragment.getInstance(maxAmount));
                break;
            case R.id.tv_invoicing_notice:
                start(CmsFormatFragment.newInstance("2302070000563067"));
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        integralListItemAdapter = new IntegralListItemAdapter(null);
        integralListItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_REBATE_DETAIL));
        integralListItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        integralListItemAdapter.setEnableLoadMore(false);
        integralListItemAdapter.setOnLoadMoreListener(() -> {
            getIntegralList();
        });

        rl_integral.setAdapter(integralListItemAdapter);
        integralListItemAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                InvoicingListBean.ListObj item = integralListItemAdapter.getItem(i);
                switch (view.getId()) {
                    case R.id.ll_item:
                        start(InvoicingInfoFragment.getInstance(item));
                        break;
                    case R.id.tv_reset:
                        InvoicingResetPopup popup = new InvoicingResetPopup(getContext(), InvoicingListFragment.this, item);
                        if (!popup.isShowing()) {
                            //显示窗口 设置layout在PopupWindow中显示的位置
                            popup.showAtLocation(rl_integral, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
                        }
                        break;
                }
            }
        });

        invoiceBalance();
    }

    public void invoiceBalance(){
        RetrofitClient.getInstance().getNewApiService()
                .invoiceBalance()
                .subscribeOn(Schedulers.io())
                .map(new ResultCodeTransformFunction<>())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result != null){
                        maxAmount = result.getBalance();
                        tv_balance.setText(getPrice(PriceUtils.zHuan2(result.getBalance())));
                    }
                }, throwable -> {
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }

    public void getIntegralList(){
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("pageNo", pageNo);
        option.put("pageSize", pageSize);
        RetrofitClient.getInstance().getNewApiService()
                .listInvoiceLog(option)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(resultList -> {
                    DialogUtil.dismissLoadingDialog();
                    if(resultList.getData() != null){
                        List<InvoicingListBean.ListObj> invoicingLogs = resultList.getData().getListObj();
                        total = resultList.getData().getTotal();
                        if(invoicingLogs != null && invoicingLogs.size() > 0){
                            setMultiItem(invoicingLogs);
                        }
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }

    public void setMultiItem(List<InvoicingListBean.ListObj> custAccntLogs) {
        if (pageNo == 1) {
            integralListItemAdapter.setNewData(custAccntLogs);
        } else {
            integralListItemAdapter.loadMoreComplete();
            integralListItemAdapter.addData(custAccntLogs);
        }
        checkNoMoreData();
        pageNo++;
    }

    private void checkNoMoreData() {
        if (pageNo * pageSize >= total) {
            integralListItemAdapter.loadMoreEnd();
        } else {
            integralListItemAdapter.setEnableLoadMore(true);
        }
    }

    public class IntegralListItemAdapter extends BaseQuickAdapter<InvoicingListBean.ListObj, BaseViewHolderExt> {

        public IntegralListItemAdapter(@Nullable List<InvoicingListBean.ListObj> data) {
            super(R.layout.invoicing_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, InvoicingListBean.ListObj item) {
            helper.setText(R.id.tv_time, DateUtil.formatTime(item.getInvoiceDate(), DateUtil.DateFormatYMdHm2))
                    .setText(R.id.tv_balance, "￥"+PriceUtils.zHuan2(item.getPrice()));

            helper.addOnClickListener(R.id.ll_item);
            helper.addOnClickListener(R.id.tv_reset);
        }
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if(!StringUtil.isEmpty(price) && price.contains(".")){
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(32)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        }else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(32)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }

}
