package cn.walmart.app.platform.usercenter.fragment;

import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.platform.usercenter.bean.BuyCouponBean;
import cn.walmart.app.platform.usercenter.bean.BuyCouponRecordBean;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.YJGLoadMoreView;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class BuyCouponRecordFragment extends BaseFragment implements View.OnClickListener {


    CouponItemAdapter mDetailsListItemAdapter;

    @BindView(R.id.consumption_list)
    RecyclerView mRechargeListRV;

    @BindView(R.id.iv_goback)
    ImageView iv_goback;

    private int pageNo = 1;
    private int pageSize = 10;


    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).autoDarkModeEnable(true).statusBarColor(R.color.color_f6f6f6).init();
        iv_goback.setOnClickListener(this);

        mDetailsListItemAdapter = new CouponItemAdapter(null);
        mDetailsListItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_NO_COUPON));
        mDetailsListItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        mDetailsListItemAdapter.setEnableLoadMore(false);
        mDetailsListItemAdapter.setOnLoadMoreListener(() -> {
            listWalletCouponPayRecord();
        });

        mRechargeListRV.setAdapter(mDetailsListItemAdapter);
        listWalletCouponPayRecord();
    }

    public void listWalletCouponPayRecord(){
        Map<String, Object> option = new HashMap<>();
        String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        option.put("userId",userId);
        option.put("currentPage",pageNo);
        option.put("itemsPerPage",pageSize);
        RetrofitClient.getInstance().getNewApiService()
                .listWalletCouponPayRecord(option)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result != null && result.getData() != null && !result.getData().isEmpty()){
                        setMultiItem(result.getData());
                    }
                }, throwable -> {
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }

    public void setMultiItem(List<BuyCouponRecordBean.Data> data) {
        if (pageNo == 1) {
            mDetailsListItemAdapter.setNewData(data);
        } else {
            mDetailsListItemAdapter.loadMoreComplete();
            mDetailsListItemAdapter.addData(data);
        }
        checkNoMoreData(data);
        pageNo++;
    }

    private void checkNoMoreData(List<BuyCouponRecordBean.Data> data) {
        if (data == null || data.size() == 0 || data.size() < pageSize) {
            mDetailsListItemAdapter.loadMoreEnd(false);
        } else {
            mDetailsListItemAdapter.setEnableLoadMore(true);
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
        return R.layout.fragment_buy_coupon_record;
    }

    class CouponItemAdapter extends BaseQuickAdapter<BuyCouponRecordBean.Data, BaseViewHolderExt> {
        public CouponItemAdapter(@Nullable ArrayList<BuyCouponRecordBean.Data> data) {
            super(R.layout.fragment_buy_coupon_record_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, BuyCouponRecordBean.Data item) {
            helper.setText(R.id.money, getPrice2("¥" + PriceUtils.zHuan22(item.getPaidAmt())))
                    .setText(R.id.tv_title, item.getActivityName())
                    .setText(R.id.created_time, item.getRechargeTime());
        }
    }

    private SpannableString getPrice2(String price) {
        SpannableString spanColor = new SpannableString(price);
        if(price.contains(".")){
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }

}
