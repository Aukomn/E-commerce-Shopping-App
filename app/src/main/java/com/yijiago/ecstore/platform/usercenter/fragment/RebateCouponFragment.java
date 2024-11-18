package com.yijiago.ecstore.platform.usercenter.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.platform.home.bean.ActivityCodeMessageBean;
import com.yijiago.ecstore.platform.usercenter.bean.IntegralListBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;
import java.util.Locale;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @description : 返利券页面
 */
public class RebateCouponFragment extends BaseFragment {

    IntegralListItemAdapter integralListItemAdapter;

    @BindView(R.id.rl_integral)
    RecyclerView rl_integral;

    @BindView(R.id.integral_total_score)
    TextView integral_total_score;

    @BindView(R.id.tv_integral_rule)
    TextView tv_integral_rule;

    @BindView(R.id.title)
    TextView title;

    @BindView(R.id.rl_integral_title)
    TextView rl_integral_title;

    @BindView(R.id.integral_title)
    TextView integral_title;

    private int pageNo = 1;
    private int pageSize = 15;
    private int pageCount = 0;

    private String typeId;

    @Override
    protected int getLayoutId() {
        return R.layout.integral_fragment;
    }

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
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        tv_integral_rule.setVisibility(View.GONE);
        title.setText("返利券");
        rl_integral_title.setText("返利券收支明细");
        integral_title.setText("账户剩余返利券");
        integralListItemAdapter = new IntegralListItemAdapter(null);
        integralListItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_REBATE_DETAIL));
        integralListItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        integralListItemAdapter.setEnableLoadMore(false);
        integralListItemAdapter.setOnLoadMoreListener(() -> {
            getIntegralList();
        });
        rl_integral.setAdapter(integralListItemAdapter);

        AccountHelper accountHelper = AccountHelper.getInstance();
        MemberInfoBean memberInfo = accountHelper.getMemberInfo();
        integral_total_score.setText(formatPrice2Point(memberInfo.getData().getAccntInfoResponseData().getFlq()));

        //getQrCodeConfig();
        getIntegralList();
    }

    private void getQrCodeConfig() {

        RetrofitClient.getInstance()
                .getNewApiService()
                .getQrCodeConfig("14")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result != null){
                        typeId = result.getActivityCode();
                        getIntegralList();
                    }
                }, throwable -> {
                });
    }

    public void getIntegralList(){
        showLoading();
        String cid = "";
        final MemberInfoBean memberInfoBean = AccountHelper.getInstance().getMemberInfo();
        if(memberInfoBean != null && memberInfoBean.getData() != null){
            cid = memberInfoBean.getData().getCid();
        }
        RetrofitClient.getInstance().getNewApiService()
                .getAccountDetail(pageNo,pageSize,cid,"02")
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(resultList -> {
                    DialogUtil.dismissLoadingDialog();
                    if(resultList.getData() != null && resultList.getData().size() > 0){
                        List<IntegralListBean.CustAccntLogs> custAccntLogs = resultList.getData().get(0).getCustAccntLogs();
                        pageCount = resultList.getData().get(0).getPageCount();
                        if(custAccntLogs != null && custAccntLogs.size() > 0){
                            setMultiItem(custAccntLogs);
                        }
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }

    public void setMultiItem(List<IntegralListBean.CustAccntLogs> custAccntLogs) {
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
        if (pageNo >= pageCount) {
            integralListItemAdapter.loadMoreEnd();
        } else {
            integralListItemAdapter.setEnableLoadMore(true);
        }
    }

    public class IntegralListItemAdapter extends BaseQuickAdapter<IntegralListBean.CustAccntLogs, BaseViewHolderExt> {

        public IntegralListItemAdapter(@Nullable List<IntegralListBean.CustAccntLogs> data) {
            super(R.layout.fragment_integral_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, IntegralListBean.CustAccntLogs item) {
            helper.setImageResource(R.id.integral_image, item.getAmount() > 0 ? R.mipmap.integral_add_icon : R.mipmap.integral_delete_icon)
                    .setText(R.id.integral_update, item.getAmount() > 0 ? "调整可用增加" : "使用可用减少")
                    .setText(R.id.integral_data, item.getLogdate())
                    .setText(R.id.integral_num, PriceUtils.zHuan2(item.getAmount()))
                    .setTextColor(R.id.integral_num,item.getAmount() > 0 ? Color.parseColor("#333333") : Color.parseColor("#FF4050"));
        }
    }

    public static CharSequence formatPrice2Point(String price) {
        if (StringUtil.isEmpty(price))
            return "";
        price = String.format(Locale.getDefault(), "%.2f", StringUtil.parseFloat(price));

        SpannableStringBuilder builder = new SpannableStringBuilder(price);

        return builder;
    }

}
