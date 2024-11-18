package com.yijiago.ecstore.platform.usercenter.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.view.View;
import android.widget.LinearLayout;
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
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.platform.usercenter.bean.JiuLongDetailsListBean;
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
 * @description : 现金券页面
 */
public class CashCouponFragment extends BaseFragment {

    private final static String EXTRA_DIAN_XIN = "dianXinCash";
    String dian_xin_cash;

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

    @BindView(R.id.ll_bg_item)
    LinearLayout ll_bg_item;

    private int pageNo = 1;
    private int pageSize = 15;
    private int pageCount = 0;

    private String typeId;

    @Override
    protected int getLayoutId() {
        return R.layout.integral_fragment;
    }

    public static CashCouponFragment newInstance(String dian_xin) {
        CashCouponFragment fragment = new CashCouponFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_DIAN_XIN, dian_xin);
        fragment.setArguments(bundle);
        return fragment;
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

        if (getArguments() != null) {
            dian_xin_cash = getArguments().getString(EXTRA_DIAN_XIN);
        }

        tv_integral_rule.setVisibility(View.GONE);
        title.setText("现金券");
        rl_integral_title.setText("现金券收支明细");
        integral_title.setText("账户剩余现金券");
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
        integral_total_score.setText(formatPrice2Point(dian_xin_cash));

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
                .getUserAccountDetail(pageNo, pageSize, cid, "02","99" )
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(resultList -> {
                    DialogUtil.dismissLoadingDialog();
                    if(resultList.getData() == null || resultList.getData().size() == 0){
                        if(pageNo == 1){
                            rl_integral_title.setVisibility(View.GONE);
                            ll_bg_item.setBackgroundResource(R.drawable.bg_f5f5f5_r5);
                        }
                    }
                    setMultiItem(resultList.getData());
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }

    public void setMultiItem(List<JiuLongDetailsListBean.Data> data) {
        if (pageNo == 1) {
            integralListItemAdapter.setNewData(data);
        } else {
            integralListItemAdapter.loadMoreComplete();
            integralListItemAdapter.addData(data);
        }
        checkNoMoreData(data);
        pageNo++;
    }

    private void checkNoMoreData(List<JiuLongDetailsListBean.Data> data) {
        if (data == null || data.size() == 0) {
            integralListItemAdapter.loadMoreEnd(false);
        } else {
            integralListItemAdapter.setEnableLoadMore(true);
        }
    }

    public class IntegralListItemAdapter extends BaseQuickAdapter<JiuLongDetailsListBean.Data, BaseViewHolderExt> {

        public IntegralListItemAdapter(@Nullable List<JiuLongDetailsListBean.Data> data) {
            super(R.layout.fragment_integral_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, JiuLongDetailsListBean.Data item) {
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
