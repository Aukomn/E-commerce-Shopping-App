package com.yijiago.ecstore.order.platform.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.TextView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.Result2;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.event.OrderCouponSelectEvent;
import com.yijiago.ecstore.order.fragment.CheckoutBaseFragment;
import com.yijiago.ecstore.order.platform.bean.AllCouponPagingBean;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.dialog.CouponListDialog;
import com.yijiago.ecstore.platform.search.helper.LabelHelper;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.TagTextView;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: CouponList
 * Description:优惠券列表
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.platform.fragment
 * @date 2021/7/3 11:38 AM
 */
public class CouponListFragment extends BaseFragment {
    @BindView(R.id.rv_container)
    RecyclerView rvContainer;

    @BindView(R.id.tv_confirm)
    TextView mTvConfirm;

    private List<CheckoutBean.CouponListBean> couponListVOS;
    private CouponsItemAdapter itemAdapter;
    //类型
    private int mType;//0可用券页面  1为不可用
    public List<CheckoutBean.CouponListBean> tempSelectCoupons = new ArrayList<>();

    private int mCurPageNum = 1;

    private double actualPayAmount;

    /**
     * 选择的code
     */
    private List<Integer> couponTypeList = new ArrayList<>();
    private List<Long> themeIdTypeList = new ArrayList<>();

    public static CouponListFragment newInstance(int type) {
        final CouponListFragment fragment = new CouponListFragment();
        Bundle bundle = new Bundle();
        bundle.putInt("type", type);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.popup_coupons_fragment;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        final Bundle arguments = getArguments();
        if (arguments != null) {
            mType = getArguments().getInt("type");
        }
        initRecyclerView();
        itemAdapter.setNewData(couponListVOS);
        if (mType == 0) {
            //0为可用券页面,只有可用券显示确认按钮
            mTvConfirm.setVisibility(View.VISIBLE);
        } else {
            mTvConfirm.setVisibility(View.GONE);
        }

        getCouponListByType(true, false);

        Fragment fragment = getParentFragment();
        if (fragment != null && fragment instanceof CouponListDialog) {
            actualPayAmount = ((CouponListDialog) fragment).getActualPayAmount();
        }
    }

    /**
     * 获取优惠券列表数据
     * @param loading
     * @param isLoadMore
     */
    @SuppressLint("CheckResult")
    private void getCouponListByType(boolean loading, boolean isLoadMore) {
        if (loading) {
            showLoading();
        }
        Map<String, Object> options = new HashMap<>();
        options.put("modeType", mType);
        options.put("pageNo", mCurPageNum);
        options.put("pageSize", 10);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }
        options.put("companyId", "2100001");
        options.put("platformId", 3);
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        options.put("sessionId", sessionId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .checkoutCouponList(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(resultBean -> {
                    hideLoading();
                    setPageData(resultBean);
                }, throwable -> {
                    hideLoading();
                });
    }

    private void setPageData(AllCouponPagingBean resultBean) {
        List<CheckoutBean.CouponListBean> couponListVOS = new ArrayList<>();
        int number = 0;
        if(mType == 0){
            couponListVOS = resultBean.getAvailable().getOrderCoupons();
            number = resultBean.getAvailable().getNumber();
            if (couponListVOS == null || couponListVOS.isEmpty()) {
                mTvConfirm.setVisibility(View.GONE);
            }
            if(mCurPageNum == 1){
                final Fragment fragment = getParentFragment();
                if (fragment instanceof CouponListDialog) {
                    ((CouponListDialog) fragment).setTitleNum(resultBean);
                }
            }
        }else if (mType == 1){
            couponListVOS = resultBean.getNoavailable().getOrderCoupons();
            number = resultBean.getNoavailable().getNumber();
        }
        couponTypeList.clear();
        themeIdTypeList.clear();
        for (CheckoutBean.CouponListBean couponListBean : couponListVOS) {
            if (couponListBean.getThemeType() == 0 && couponListBean.getSelected() == 1) {
                add(couponTypeList, couponListBean.getThemeType());
                add(themeIdTypeList, couponListBean.getThemeId());
            }
            if (couponListBean.getThemeType() == 11 && couponListBean.getSelected() == 1){
                add(couponTypeList, couponListBean.getThemeType());
                add(themeIdTypeList, couponListBean.getThemeId());
            }
        }
        if (mCurPageNum == 1) {
            itemAdapter.setNewData(couponListVOS);
        } else {
            itemAdapter.addData(couponListVOS);
        }

        checkNoMoreData(number);
        mCurPageNum++;
    }

    /**
     * 分页加载是否没有更多数据了
     * @param total
     */
    private void checkNoMoreData(int total) {
        itemAdapter.loadMoreComplete();
        if (mCurPageNum * 10 >= total) {
            itemAdapter.setEnableLoadMore(false);
        } else {
            itemAdapter.setEnableLoadMore(true);
        }
    }

    /**
     * 确定按钮
     */
    @OnClick(R.id.tv_confirm)
    public void onViewClicked() {
        List<CheckoutBean.CouponListBean> dataList = itemAdapter.getData();
        StringBuilder builder = new StringBuilder();
        for (CheckoutBean.CouponListBean couponListBean : dataList) {
            if (couponListBean.selected == 1) {
                tempSelectCoupons.add(couponListBean);
                builder.append(couponListBean.getCouponCode()).append(",");
            }
        }
        String couponCodes = builder.toString();
        if (!TextUtils.isEmpty(couponCodes) && couponCodes.length() > 0) {
            couponCodes = couponCodes.substring(0, couponCodes.length() - 1);
        }
        saveCoupon(couponCodes);
    }

    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        itemAdapter = new CouponsItemAdapter(null);
        itemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ADDRESS_LIST));
        itemAdapter.setOnLoadMoreListener(() -> {
            getCouponListByType(false, true);
        });
        rvContainer.setLayoutManager(new LinearLayoutManager(getContext()));
        rvContainer.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_8)
                .showFirstDivider()
                .showLastDivider()
                .build());
        rvContainer.setAdapter(itemAdapter);
        itemAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            //设置选中状态
            if (mType == 1) {
                //1为不可用 不能点击
                return;
            }
            couponTypeList.clear();
            themeIdTypeList.clear();
            //可用券页面点击确认
            CheckoutBean.CouponListBean selectCouponListBean = itemAdapter.getData().get(i);
            //取消选中
            if (selectCouponListBean.getSelected() == 1) {
                //移除选择的该类型
                //remove(couponTypeList, selectCouponListBean.getThemeType());
                selectCouponListBean.setSelected(0);
            } else {
                //选中处理互斥
                int platformCouponSelectedNum = 0;//已经选中的平台券
                double platformCouponSelectedAmount = 0;//已经选中的平台券总金额
                int storeCouponSelectedNum = 0;//已经选中的商家券
                double storeCouponSelectedAmount = 0;//已经选中的商家券总金额
                for (CheckoutBean.CouponListBean couponListBean : itemAdapter.getData()) {
                    if (couponListBean.getThemeType() == 0 && couponListBean.getSelected() == 1) {
                        platformCouponSelectedNum++;
                        platformCouponSelectedAmount += Double.parseDouble(couponListBean.getCouponValue());
                    }
                    if (couponListBean.getThemeType() == 11 && couponListBean.getSelected() == 1){
                        storeCouponSelectedNum++;
                        storeCouponSelectedAmount += Double.parseDouble(couponListBean.getCouponValue());
                    }
                }
                boolean isClickZheKou = false;
                if (selectCouponListBean.getCouponDiscountType() == 1) {//点了折扣券，其他的都取消
                    isClickZheKou = true;
                }
                if(actualPayAmount <= platformCouponSelectedAmount + storeCouponSelectedAmount && !isClickZheKou){
                    return;
                }
                for (CheckoutBean.CouponListBean couponListBean : itemAdapter.getData()) {
                    if(isClickZheKou){
                        couponListBean.setSelected(0);
                        continue;
                    }
                    if (selectCouponListBean.getCouponDeductionType() == 1) {
                        //先处理运费券 遍历是否有已选择的同类券
                        if (couponListBean.getCouponDeductionType() == 1 && couponListBean.getSelected() == 1) {
                            //运费券只能用一张
                            couponListBean.setSelected(0);
                        }
                    } else if (selectCouponListBean.getThemeType() == 0) {
                        //平台券  遍历是否有已选择的同类券
                        if (couponListBean.getThemeType() == 0 && couponListBean.getSelected() == 1) {
                            /*//平台券只能用一张
                            couponListBean.setSelected(0);*/
                            //不同的平台券只能用一张
                            if(couponListBean.getThemeId() != selectCouponListBean.getThemeId()){
                                couponListBean.setSelected(0);
                            }
                            //同一种themeId有可能可以叠加
                            if(couponListBean.getThemeId() == selectCouponListBean.getThemeId()){
                                if(selectCouponListBean.getIsSuperposition() == 0){//不能叠加
                                    couponListBean.setSelected(0);
                                }else if(selectCouponListBean.getIsSuperposition() == 1){//可以叠加
                                    if(storeCouponSelectedNum == 0){//没有选商家券
                                        if(platformCouponSelectedNum >= selectCouponListBean.getMaxSuperpositionNum()){
                                            couponListBean.setSelected(0);
                                            break;
                                        }
                                    }else if(storeCouponSelectedNum > 0){//选了商家券
                                        if(platformCouponSelectedNum >= selectCouponListBean.getSuperpositionNum()){
                                            couponListBean.setSelected(0);
                                            break;
                                        }else {
                                            if(platformCouponSelectedNum >= actualPayAmount/Double.parseDouble(couponListBean.getUseLimit())){
                                                couponListBean.setSelected(0);
                                                break;
                                            }else {
                                                if(actualPayAmount <= platformCouponSelectedAmount + storeCouponSelectedAmount){
                                                    couponListBean.setSelected(0);
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (selectCouponListBean.getThemeType() == 11) {
                        //店铺券  遍历是否有已选择的同类券
                        if (couponListBean.getThemeType() == 11 && couponListBean.getSelected() == 1/* && couponListBean.getMerchantId() == selectCouponListBean.getMerchantId()*/) {
                            /*//店铺券同一个店铺只能用一张
                            couponListBean.setSelected(0);*/
                            //不同的店铺券只能用一张
                            if(couponListBean.getThemeId() != selectCouponListBean.getThemeId()){
                                couponListBean.setSelected(0);
                            }
                            //同一种themeId有可能可以叠加
                            if(couponListBean.getThemeId() == selectCouponListBean.getThemeId()){
                                if(selectCouponListBean.getIsSuperposition() == 0){//不能叠加
                                    couponListBean.setSelected(0);
                                }else if(selectCouponListBean.getIsSuperposition() == 1){//可以叠加
                                    if(platformCouponSelectedNum == 0){//没有选平台券
                                        if(storeCouponSelectedNum >= selectCouponListBean.getMaxSuperpositionNum()){
                                            couponListBean.setSelected(0);
                                            break;
                                        }
                                    }else if(platformCouponSelectedNum > 0){//选了平台券
                                        if(storeCouponSelectedNum >= selectCouponListBean.getSuperpositionNum()){
                                            couponListBean.setSelected(0);
                                            break;
                                        }else {
                                            if(storeCouponSelectedNum >= actualPayAmount/Double.parseDouble(couponListBean.getUseLimit())){
                                                couponListBean.setSelected(0);
                                                break;
                                            }else {
                                                if(actualPayAmount >= platformCouponSelectedAmount + storeCouponSelectedAmount){
                                                    couponListBean.setSelected(0);
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                //选中当前券
                selectCouponListBean.setSelected(1);
                //添加选中的该类型的优惠券
                //add(couponTypeList, selectCouponListBean.getThemeType());
            }
            for (CheckoutBean.CouponListBean couponListBean : itemAdapter.getData()) {
                if (couponListBean.getThemeType() == 0 && couponListBean.getSelected() == 1) {
                    add(couponTypeList, couponListBean.getThemeType());
                    add(themeIdTypeList, couponListBean.getThemeId());
                }
                if (couponListBean.getThemeType() == 11 && couponListBean.getSelected() == 1){
                    add(couponTypeList, couponListBean.getThemeType());
                    add(themeIdTypeList, couponListBean.getThemeId());
                }
            }
            itemAdapter.notifyDataSetChanged();
        });
    }

    /**
     * 优惠券数据，可用的或者不可用的
     */
    /*public void setCouponListVOS(List<CheckoutBean.CouponListBean> couponListVOS) {
        this.couponListVOS = couponListVOS;
        getSelectCode(couponListVOS);
    }*/

    /**
     * 获取选的优惠券code
     */
    /*private void getSelectCode(List<CheckoutBean.CouponListBean> couponListVOS) {
        couponTypeList.clear();
        if (couponListVOS != null && !couponListVOS.isEmpty()) {
            for (CheckoutBean.CouponListBean listBean : couponListVOS) {
                if (listBean.isAvailable == 1 && listBean.selected == 1) {
                    //可用 选择的
                    add(couponTypeList, listBean.getThemeType());
                }
            }
        }
    }*/

    /**
     * 添加元素
     */
    public void add(List<Long> list, Long target) {
        if (!list.contains(target)) {
            list.add(target);
        }
    }
    public void add(List<Integer> list, int target) {
        if (!list.contains(target)) {
            list.add(target);
        }
    }

    /**
     * 移除指定的元素
     */
    public void remove(List<Long> list, long target) {
        for (int i = list.size() - 1; i >= 0; i--) {
            Long item = list.get(i);
            if (target == item) {
                list.remove(item);
            }
        }
    }
    public void remove(List<Integer> list, int target) {
        for (int i = list.size() - 1; i >= 0; i--) {
            Integer item = list.get(i);
            if (target == item) {
                list.remove(item);
            }
        }
    }

    /**
     * 保存优惠券
     */
    @SuppressLint("CheckResult")
    private void saveCoupon(String couponCode) {
        Map<String, Object> options = new HashMap<>();
        options.put("platformId", SysGlobal.PLATFORM_3);
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("couponCodes", couponCode);
        options.put("companyId", "2100001");
        RetrofitClient.getInstance().getNewApiService()
                .saveCouponInfo(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<Result2>(_mActivity) {
                    @Override
                    public void onSuccess(Result2 result2) {
                        EventBus.getDefault().post(new OrderCouponSelectEvent(couponCode));
                    }

                    @Override
                    public void onFailure(String code, String message) {
                        super.onFailure(code, message);
                    }
                });
    }

    /**
     * 优惠券适配器
     */
    class CouponsItemAdapter extends BaseQuickAdapter<CheckoutBean.CouponListBean, BaseViewHolderExt> {

        public CouponsItemAdapter(@Nullable List<CheckoutBean.CouponListBean> data) {
            super(R.layout.popup_order_coupons_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CheckoutBean.CouponListBean item) {
            // 初始化状态
            final String startDate = DateUtil.getTime(item.getStartTime(), 1);
            final String endDate = DateUtil.getTime(item.getEndTime(), 1);

            //标签
            TagTextView tvCouponsName = helper.getView(R.id.tv_coupons_name);
            tvCouponsName.getPaint().setFakeBoldText(true);
            if (item.getThemeType() == 0) {//0.平台券、11.店铺券
                tvCouponsName.setContentAndTag(item.getThemeTitle(), "平台券", R.drawable.bg_ff4050_r10);
            } else if (item.getThemeType() == 11) {
                tvCouponsName.setContentAndTag(item.getThemeTitle(), "店铺券", R.drawable.bg_ff4050_r10);
            }

            if (item.getCouponDeductionType() == 1) {
                //运费券
                helper.setBackgroundRes(R.id.ll_coupons_container, R.mipmap.img_coupon_bg_enable_1);
                helper.setVisible(R.id.tv_surplus_rule, false);
                helper.setVisible(R.id.tv_holder, true);
                helper.setGone(R.id.tv_shop_name, true);
                helper.setText(R.id.tv_shop_name, item.getMerchantName());
                helper.setTextColorRes(R.id.tv_coupons_name, R.color.color_ff5f15);
                helper.setTextColorRes(R.id.tv_shop_name, R.color.color_ff5f15);
                helper.setTextColorRes(R.id.tv_coupons_validity, R.color.color_ff5f15);
            } else {
                helper.setBackgroundRes(R.id.ll_coupons_container, R.mipmap.img_coupon_bg_enable);
                helper.setVisible(R.id.tv_surplus_rule, true);
                helper.setVisible(R.id.tv_holder, true);
                helper.setGone(R.id.tv_shop_name, false);

                if (item.getMoneyRule() != null) {
                    helper.setText(R.id.tv_surplus_rule, item.getMoneyRule());
                }
                helper.setTextColorRes(R.id.tv_coupons_name, R.color.color_333333);
                helper.setTextColorRes(R.id.tv_shop_name, R.color.color_333333);
                helper.setTextColorRes(R.id.tv_coupons_validity, R.color.color_333333);
            }

            //优惠券的可使用时间段
            helper.setText(R.id.tv_coupons_validity, String.format("%s - %s", startDate, endDate));

            if (item.getCouponDiscountType() == 1) {
                //折扣券
                double result = 0;
                if (!TextUtils.isEmpty(item.getCouponValue())) {
                    result = Double.parseDouble(item.getCouponValue());
                }
                helper.setText(R.id.tv_coupons_sum, getPrice(result * 10));
                helper.setText(R.id.tv_holder, "折");
            } else {
                //金额券
                helper.setText(R.id.tv_coupons_sum, getPrice(item.getCouponValue()));
                helper.setText(R.id.tv_holder, "元");
            }

            //是否即将过期标签
            long subTime = item.getEndTime() - System.currentTimeMillis();
            helper.setVisible(R.id.iv_about_expire, subTime < DateUtil.ONE_DAY_MILLS);

            //是否选中
            helper.setVisible(R.id.checkbox, item.getIsAvailable() == 1);
            CheckBox checkBox = helper.getView(R.id.checkbox);
            checkBox.setChecked(item.selected == 1);//1为选中

            if (item.selected == 1) {
                helper.setVisible(R.id.tv_coupon_status, false);
            } else {
                if (couponTypeList.contains(item.getThemeType()) && mType == 0) {
                    helper.setVisible(R.id.tv_coupon_status, true);
                    if(themeIdTypeList.size() > 0){
                        if(themeIdTypeList.contains(item.getThemeId()) && item.getIsSuperposition() == 1){
                            helper.setVisible(R.id.tv_coupon_status, false);
                        }
                    }
                } else {
                    helper.setVisible(R.id.tv_coupon_status, false);
                }
            }
        }

        /**
         * 处理价格问题
         */
        private String getPrice(Object value) {
            String price = value.toString();
            try {
                if (value instanceof Double) {
                    price = PriceUtils.formatPrice((double) value, false).toString();
                } else {
                    price = PriceUtils.formatPrice((String) value, false).toString();
                }
                if (!price.contains(".")) {
                    return price;
                }
                String temp = price.substring(price.indexOf(".") + 1, price.length());
                if (!TextUtils.isEmpty(temp) && Integer.parseInt(temp) <= 0) {
                    return price.substring(0, price.indexOf("."));
                } else {
                    return price;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return price;
        }
    }
}
