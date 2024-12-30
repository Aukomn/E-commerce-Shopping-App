package cn.walmart.app.wemother.coupon.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemother.coupon.adapters.CouponsItemNewAdapter;
import cn.walmart.app.wemother.coupon.bean.CouponItemBean;
import cn.walmart.app.wemother.coupon.bean.GetCouponListBean;
import cn.walmart.app.wemother.MyCouponFragment;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/12 14:35
 * @description : 领券中心
 */
public class GetCouponFragment extends BaseFragment {

    @BindView(R.id.cv_coupons_online)
    CardView cv_coupons_online;

    @BindView(R.id.cv_coupons_currency)
    CardView cv_coupons_currency;

    @BindView(R.id.cv_coupons_offline)
    CardView cv_coupons_offline;

    @BindView(R.id.rl_online_coupons)
    RecyclerView rl_online_coupons;

    @BindView(R.id.rl_currency_coupons)
    RecyclerView rl_currency_coupons;

    @BindView(R.id.rl_offline_coupons)
    RecyclerView rl_offline_coupons;

    @BindView(R.id.my_coupons_num)
    TextView my_coupons_num;

    @BindView(R.id.load_end_view)
    RelativeLayout load_end_view;

    @BindView(R.id.ly_empty_view)
    LinearLayout ly_empty_view;

    @BindView(R.id.image)
    ImageView image;

    int requestsNum;


    @Override
    protected int getLayoutId() {
        return R.layout.get_coupons;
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

    @OnClick({R.id.iv_goback,R.id.ll_bottom_holder})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.ll_bottom_holder:
                start(new MyCouponFragment());
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        getCouponListByType("1");
        getCouponListByType("2");
        getCouponListByType("3");
        getCouponNum();
    }

    /**
     * 获取优惠券列表数据
     *
     * @param mCouponType
     */
    @SuppressLint("CheckResult")
    private void getCouponListByType(String mCouponType) {
        //券查询类型，2.金额券、3.折扣券、4.余额券、5.运费券、6.商品券
        //入参增加：themeType，0、平台，11、商家；领券中心展示平台券 传0
        RetrofitClient.getInstance()
                .getNewApiService()
                .couponThemeList(1, 99, "3000", "3", "", "0", mCouponType,"0")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    requestsNum++;
                    if("1".equals(mCouponType)){
                        if(result.getData() != null && result.getData().getListObj() != null && !result.getData().getListObj().isEmpty()){
                            setPageData1(result.getData(), mCouponType);
                            image.setVisibility(View.VISIBLE);
                        }else {
                            cv_coupons_online.setVisibility(View.GONE);
                        }
                    }
                    if("2".equals(mCouponType)){
                        if(result.getData() != null && result.getData().getListObj() != null && !result.getData().getListObj().isEmpty()){
                            setPageData2(result.getData(), mCouponType);
                            image.setVisibility(View.VISIBLE);
                        }else {
                            cv_coupons_currency.setVisibility(View.GONE);
                        }
                    }
                    if("3".equals(mCouponType)){
                        if(result.getData() != null && result.getData().getListObj() != null && !result.getData().getListObj().isEmpty()){
                            setPageData3(result.getData(), mCouponType);
                            image.setVisibility(View.VISIBLE);
                        }else {
                            cv_coupons_offline.setVisibility(View.GONE);
                        }
                    }

                    if(requestsNum == 3){
                        requestsNum = 0;
                        if(cv_coupons_online.getVisibility() == View.GONE && cv_coupons_currency.getVisibility() == View.GONE &&
                                cv_coupons_offline.getVisibility() == View.GONE){
                            ly_empty_view.setVisibility(View.VISIBLE);
                            load_end_view.setVisibility(View.GONE);
                            image.setVisibility(View.GONE);
                        }else {
                            ly_empty_view.setVisibility(View.GONE);
                            load_end_view.setVisibility(View.VISIBLE);
                        }
                    }

                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 设置数据
     *
     * @param data
     * @param mCouponType
     */
    private void setPageData1(GetCouponListBean.Data data, String mCouponType) {
        CouponsItemNewAdapter couponsItemAdapter = new CouponsItemNewAdapter(data.getListObj(), mCouponType);

        rl_online_coupons.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_6)
                .colorResId(R.color.color_transparent)
                .showFirstDivider()
                .showLastDivider()
                .build());
        rl_online_coupons.setAdapter(couponsItemAdapter);
        couponsItemAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                switch (view.getId()) {
                    case R.id.get_coupon:
                        getConpous(couponsItemAdapter.getItem(i),couponsItemAdapter,mCouponType);
                        break;
                }
            }
        });
    }

    /**
     * 设置数据
     *
     * @param data
     * @param mCouponType
     */
    private void setPageData2(GetCouponListBean.Data data, String mCouponType) {
        CouponsItemNewAdapter couponsItemAdapter = new CouponsItemNewAdapter(data.getListObj(), mCouponType);

        rl_currency_coupons.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_6)
                .colorResId(R.color.color_transparent)
                .showFirstDivider()
                .showLastDivider()
                .build());
        rl_currency_coupons.setAdapter(couponsItemAdapter);
        couponsItemAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                switch (view.getId()) {
                    case R.id.get_coupon:
                        getConpous(couponsItemAdapter.getItem(i),couponsItemAdapter,mCouponType);
                        break;
                }
            }
        });
    }

    /**
     * 设置数据
     *
     * @param data
     * @param mCouponType
     */
    private void setPageData3(GetCouponListBean.Data data, String mCouponType) {
        CouponsItemNewAdapter couponsItemAdapter = new CouponsItemNewAdapter(data.getListObj(), mCouponType);

        rl_offline_coupons.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_6)
                .colorResId(R.color.color_transparent)
                .showFirstDivider()
                .showLastDivider()
                .build());
        rl_offline_coupons.setAdapter(couponsItemAdapter);
        couponsItemAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                switch (view.getId()) {
                    case R.id.get_coupon:
                        getConpous(couponsItemAdapter.getItem(i),couponsItemAdapter,mCouponType);
                        break;
                }
            }
        });
    }

    /**
     * 领取优惠券
     * @param item
     */
    @SuppressLint("CheckResult")
    private void getConpous(CouponItemBean item,CouponsItemNewAdapter couponsItemAdapter,String mCouponType) {
        if (item.getReceiveStatus() != 1) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        //领取通用券不用传eventId
        if(!"2".equals(mCouponType)){
            options.put("eventId", item.getEventId());
        }
        options.put("couponThemeId", item.getCouponThemeId());
        RetrofitClient.getInstance()
                .getNewApiService()
                .receiveCoupon(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    //每次领取成功需要调用优惠券详情接口，查询领取状态
                    if (result.isSuccessful()) {
                        if (item.getHasRandom() == 1) {//随机立减券
                            showToast("已领取成功，具体金额请至我的优惠券查看");
                        } else {
                            showToast("领取成功");
                        }
                        getCouponNum();
                    } else {
                        showToast(result.getMessage());
                    }
                    getCouponsDetail(item,couponsItemAdapter);

                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 调用优惠券详情接口，拿到当前优惠券状态
     *
     * @param item
     */
    @SuppressLint("CheckResult")
    private void getCouponsDetail(CouponItemBean item,CouponsItemNewAdapter couponsItemAdapter) {
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", "3000");
        options.put("eventId", "");
        options.put("limitFlag", 0);
        options.put("couponThemeId", item.getCouponThemeId());
        RetrofitClient.getInstance()
                .getNewApiService()
                .couponThemeInfo(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    item.setReceiveStatus(result.getData().getReceiveStatus());
                    couponsItemAdapter.notifyDataSetChanged();
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 获取优惠券数量
     */
    @SuppressLint("CheckResult")
    private void getCouponNum() {
        Map<String, Object> option = new HashMap<>();
        option.put("couponStatus", "1");
        RetrofitClient.getInstance()
                .getNewApiService()
                .myCouponCount(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    my_coupons_num.setText("我的优惠券 (" + result.getData().getTotalCount() + ")");
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }


}
