package com.yijiago.ecstore.service.shopdetails.dialog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultTransformFunction;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.order.platform.bean.AllCouponPagingBean;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.dialog.CouponListDialog;
import com.yijiago.ecstore.qrcode.fragment.QRCodeScanFragment;
import com.yijiago.ecstore.service.shopdetails.bean.OfflineInitOrderBean;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.AppBaseContainer;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.TagTextView;
import com.yijiago.ecstore.widget.dialog.BaseDialog;
import com.yijiago.ecstore.widget.listener.OnSimpleTextWatcher;
import com.yijiago.ecstore.widget.listview.AbsListViewAdapter;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;
import com.yijiago.ecstore.widget.viewHoler.ViewHolder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 确认订单页：
 * 可叠加使用的券 ：用户可使用的券列表里 ： 平台券+ 店铺券+运费券（该订单产生了运费）
 * 买单页：
 * 可叠加使用的券：用户可使用的券列表里：平台券+店铺券+买单券
 */
public class NewStorePayCouponDialog extends BaseDialog implements View.OnClickListener {

    //可以使用优惠券数据
    List<CouponItemBean> mCanUseCouponList = new ArrayList<>();

    //不可以使用优惠券数据
    List<CouponItemBean> mCanNotUseCouponList = new ArrayList<>();

    private OfflineInitOrderBean.DataBean allCouponData;
    String shopId;
    private int mType;//0可用券页面  1为不可用
    private int canUserNum;
    private int noCanUserNum;

    // 用户输入的金额
    private double mOriginPayMoney = 0.0d;

    ///列表
    RecyclerView mListView;

    ///优惠券输入
    EditText mCouponCodeET;

    ///激活
    StateButton mActiveBtn;

    ///支持的控制器
    SupportFragment mFragment;

    FrameLayout mFlNoCouponHolder;

    private CouponsItemAdapter adapter;
    private CommonTabLayout mInnerTabLy;
    private QRCodeScanFragment.OnScanResultListener listener;

    private CouponItemBean mPlatformCoupons, mStoreCoupons, mOtherCoupons;
    private CouponItemBean mTempPlatformCoupons, mTempStoreCoupons, mTempOtherCoupons;

    private int mCurPageNum = 1;
    private int mPageSize = 15;

    private double actualPayAmount;

    private List<Integer> couponTypeList = new ArrayList<>();
    private List<Long> themeIdTypeList = new ArrayList<>();

    public NewStorePayCouponDialog(Context context, OfflineInitOrderBean.DataBean allCouponData, SupportFragment fragment, QRCodeScanFragment.OnScanResultListener listener, OnConpouSelect onConpouSelect, double mOriginPayMoney, String shopId) {
        super(context);
        this.mContext = context;
        this.mFragment = fragment;
        this.onConpouSelect = onConpouSelect;
        this.mOriginPayMoney = mOriginPayMoney;
        this.allCouponData = allCouponData;
        this.actualPayAmount = allCouponData.getActualPayAmount();
        this.shopId = shopId;
        if (allCouponData.getAvailable() != null && allCouponData.getAvailable().getOrderCoupons() != null) {
            for (CouponItemBean bean : allCouponData.getAvailable().getOrderCoupons()) {
                bean.setCanSelect(true);
                mCanUseCouponList.add(bean);
            }
        }
        if (allCouponData.getNoavailable() != null && allCouponData.getNoavailable().getOrderCoupons() != null) {
            for (CouponItemBean bean : allCouponData.getNoavailable().getOrderCoupons()) {
                bean.setCanSelect(false);
                mCanNotUseCouponList.add(bean);
            }
        }
        canUserNum = allCouponData.getAvailable().getNumber();
        noCanUserNum = allCouponData.getNoavailable().getNumber();
        this.listener = listener;
        for (CouponItemBean bean : mCanUseCouponList) {
            if (bean.getSelected() == 1) {
                if (bean.getThemeType() == 0) {//0.平台券、11.店铺券
                    mPlatformCoupons = bean;
                } else {//店铺券
                    mStoreCoupons = bean;
                }
                if (bean.getPayForVirtual() == 1) {//买单券
                    mOtherCoupons = bean;
                }
                if (bean.getCouponDeductionType() == 1) {//运费券
                    mOtherCoupons = bean;
                }
            }
        }
        adapter = new CouponsItemAdapter(null);
        mListView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter.setOnLoadMoreListener(() -> {
            getOfflineCouponList();
        });
        mListView.setAdapter(adapter);
        mInnerTabLy.setTabData(getTabEntities());
        mInnerTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                if (position == 0) {
                    mType = 0;
                    adapter.setNewData(mCanUseCouponList);
                    checkNoMoreData(canUserNum);
                    if (mCanUseCouponList.size() == 0) {
                        mFlNoCouponHolder.setVisibility(View.VISIBLE);
                    } else {
                        mFlNoCouponHolder.setVisibility(View.GONE);
                    }
                } else {
                    mType = 1;
                    adapter.setNewData(mCanNotUseCouponList);
                    checkNoMoreData(noCanUserNum);
                    if (mCanNotUseCouponList.size() == 0) {
                        mFlNoCouponHolder.setVisibility(View.VISIBLE);
                    } else {
                        mFlNoCouponHolder.setVisibility(View.GONE);
                    }
                }
            }
        });
        couponTypeList.clear();
        themeIdTypeList.clear();
        for (CouponItemBean couponListBean : mCanUseCouponList) {
            if (couponListBean.getThemeType() == 0 && couponListBean.getSelected() == 1) {
                add(couponTypeList, couponListBean.getThemeType());
                add(themeIdTypeList, couponListBean.getThemeId());
            }
            if (couponListBean.getThemeType() == 11 && couponListBean.getSelected() == 1){
                add(couponTypeList, couponListBean.getThemeType());
                add(themeIdTypeList, couponListBean.getThemeId());
            }
        }
        adapter.setNewData(mCanUseCouponList);
        checkNoMoreData(canUserNum);
        if (mCanUseCouponList.size() == 0) {
            mFlNoCouponHolder.setVisibility(View.VISIBLE);
        }
    }

    @SuppressLint("CheckResult")
    private void getOfflineCouponList() {
        mCurPageNum++;
        Map<String, Object> options = new HashMap<>();
        options.put("modeType", mType);
        options.put("pageNo", mCurPageNum);
        options.put("pageSize", mPageSize);
        options.put("companyId", "2100001");
        options.put("merchantId", "2107110000017220");
        options.put("productTotalAmount", mOriginPayMoney);
        options.put("storeId", shopId);
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        options.put("sessionId", sessionId);
        RetrofitClient.getInstance().getNewApiService()
                .offlineCouponList(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    setPageData(result);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void setPageData(OfflineInitOrderBean resultBean) {
        List<CouponItemBean> couponListVOS = new ArrayList<>();
        if (mType == 0) {
            couponListVOS = resultBean.getData().getAvailable().getOrderCoupons();
            checkNoMoreData(canUserNum);
        } else if (mType == 1) {
            couponListVOS = resultBean.getData().getNoavailable().getOrderCoupons();
            checkNoMoreData(noCanUserNum);
        }
        adapter.addData(couponListVOS);
    }

    /**
     * 分页加载是否没有更多数据了
     *
     * @param total
     */
    private void checkNoMoreData(int total) {
        adapter.loadMoreComplete();
        if (mCurPageNum * mPageSize >= total) {
            adapter.setEnableLoadMore(false);
        } else {
            adapter.setEnableLoadMore(true);
        }
    }


    @Override
    public void onConfigure(Window window, AppBaseContainer.LayoutParams contentViewLayoutParams) {

        window.setWindowAnimations(R.style.action_sheet_animate);

        WindowManager.LayoutParams layoutParams = window.getAttributes();

        layoutParams.gravity = Gravity.BOTTOM;

        layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;

        layoutParams.height = SizeUtil.pxFormDip(500, mContext);

        window.setAttributes(layoutParams);
    }

    /**
     * 扫描结果
     *
     * @param result
     */
    public void setScanResult(String result) {
        mCouponCodeET.setText(result);
        mActiveBtn.setEnabled(true);
    }

    /**
     * 优惠券适配器
     */
    class CouponsItemAdapter extends BaseQuickAdapter<CouponItemBean, BaseViewHolderExt> {

        public CouponsItemAdapter(@Nullable List<CouponItemBean> data) {
            super(R.layout.service_shop_payment_coupons_new_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CouponItemBean item) {

            // 初始化状态
            final String startDate = DateUtil.getTime(item.getStartTime(), 1);
            final String endDate = DateUtil.getTime(item.getEndTime(), 1);

            TagTextView tvCouponsName = helper.getView(R.id.tv_coupons_name);
            tvCouponsName.getPaint().setFakeBoldText(true);
            if (item.getThemeType() == 0) {//0.平台券、11.店铺券
                tvCouponsName.setContentAndTag(item.getThemeTitle(), "平台券", R.drawable.bg_ff4050_r10);
            } else if (item.getThemeType() == 11) {
                tvCouponsName.setContentAndTag(item.getThemeTitle(), "店铺券", R.drawable.bg_22b38c_r10);
            }
            long subTime = item.getEndTime() - System.currentTimeMillis();
            LinearLayout ll_coupons_container = helper.getView(R.id.ll_coupons_container);
            TextView tv_surplus_rule = helper.getView(R.id.tv_surplus_rule);
            TextView tv_holder = helper.getView(R.id.tv_holder);
            TextView tv_shop_name = helper.getView(R.id.tv_shop_name);
            TextView tv_coupons_validity = helper.getView(R.id.tv_coupons_validity);

            ll_coupons_container.setBackgroundResource(R.mipmap.img_coupon_bg_enable);
            tv_surplus_rule.setVisibility(View.VISIBLE);
            if (item.getMoneyRule() != null) {
                tv_surplus_rule.setText(item.getMoneyRule());
            }
            tv_holder.setVisibility(View.VISIBLE);
            tv_shop_name.setVisibility(View.GONE);
            tv_shop_name.setText(item.getMerchantName());
            tv_shop_name.setTextColor(mContext.getResources().getColor(R.color.color_333333));
            tvCouponsName.setTextColor(mContext.getResources().getColor(R.color.color_333333));
            tv_coupons_validity.setTextColor(mContext.getResources().getColor(R.color.color_333333));
            //优惠券的可使用时间段
            tv_coupons_validity.setText(String.format("%s - %s", startDate, endDate));

            TextView tv_coupons_sum = helper.getView(R.id.tv_coupons_sum);
            if (item.getCouponDiscountType() == 1) {
                //折扣券
                double result = 0;
                if (!TextUtils.isEmpty(doubleTrans(item.getCouponValue()))) {
                    result = item.getCouponValue();
                }
                tv_coupons_sum.setText(getPrice(result * 10));
                tv_holder.setText("折");
            } else {
                //金额券
                tv_coupons_sum.setText(getPrice(item.getCouponValue()));
                tv_holder.setText("元");
            }

            ImageView iv_about_expire = helper.getView(R.id.iv_about_expire);
            iv_about_expire.setVisibility(subTime < DateUtil.ONE_DAY_MILLS ? View.VISIBLE : View.GONE);
            CheckBox checkBox = helper.getView(R.id.cb_item_choice);
            ;
            checkBox.setChecked(item.getSelected() == 1);
            checkBox.setEnabled(item.isCouponsEnable());
            checkBox.setVisibility(item.getIsAvailable() == 1 ? View.VISIBLE : View.INVISIBLE);

            TextView tv_coupon_status = helper.getView(R.id.tv_coupon_status);
            /*if (item.getThemeType() == 0) {//0.平台券、11.店铺券
                if (mPlatformCoupons != null) {
                    if (item.getSelected() == 0) {
                        tv_coupon_status.setVisibility(View.VISIBLE);
                    } else {
                        tv_coupon_status.setVisibility(View.GONE);
                    }
                } else {
                    tv_coupon_status.setVisibility(View.GONE);
                }
            } else {//店铺券
                if (mStoreCoupons != null) {
                    if (item.getSelected() == 0) {
                        tv_coupon_status.setVisibility(View.VISIBLE);
                    } else {
                        tv_coupon_status.setVisibility(View.GONE);
                    }
                } else {
                    tv_coupon_status.setVisibility(View.GONE);
                }
            }*/

            if (item.getSelected() == 1) {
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


//            TextView des = ViewHolder.get(convertView, R.id.tv_des);
//            des.setText(item.getThemeTitle());
//            TextView time = ViewHolder.get(convertView, R.id.tv_time);
//            if (!TextUtils.isEmpty(item.getEffDays())) {
//                time.setText(item.getEffDays() + "天内有效");
//            } else {
//                time.setText(DateUtil.formatDate(new Date(item.getStartTime()), DateUtil.DateFormatYMdPoint) + "-" + DateUtil.formatDate(new Date(item.getEndTime()), DateUtil.DateFormatYMdPoint));
//
//            }

//            TextView rule = ViewHolder.get(convertView, R.id.tv_coupons_num_des);
//
//            rule.setText(item.getUseRule());

            helper.getView(R.id.fl_root).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (item.isCouponsEnable()) {
                        couponTypeList.clear();
                        themeIdTypeList.clear();
                        if (item.getSelected() == 1) {
                            item.setSelected(0);
                        } else {
                            //选中处理互斥
                            int platformCouponSelectedNum = 0;//已经选中的平台券
                            double platformCouponSelectedAmount = 0;//已经选中的平台券总金额
                            int storeCouponSelectedNum = 0;//已经选中的商家券
                            double storeCouponSelectedAmount = 0;//已经选中的商家券总金额
                            for (CouponItemBean couponListBean : adapter.getData()) {
                                if (couponListBean.getThemeType() == 0 && couponListBean.getSelected() == 1) {
                                    platformCouponSelectedNum++;
                                    platformCouponSelectedAmount += couponListBean.getCouponValue();
                                }
                                if (couponListBean.getThemeType() == 11 && couponListBean.getSelected() == 1) {
                                    storeCouponSelectedNum++;
                                    storeCouponSelectedAmount += couponListBean.getCouponValue();
                                }
                            }
                            boolean isClickZheKou = false;
                            if (item.getCouponDiscountType() == 1) {//点了折扣券，其他的都取消
                                isClickZheKou = true;
                            }
                            if (actualPayAmount <= platformCouponSelectedAmount + storeCouponSelectedAmount && !isClickZheKou) {
                                return;
                            }
                            for (CouponItemBean couponListBean : adapter.getData()) {
                                if(isClickZheKou){
                                    couponListBean.setSelected(0);
                                    continue;
                                }
                                if (item.getCouponDeductionType() == 1) {
                                    //先处理运费券 遍历是否有已选择的同类券
                                    if (item.getCouponDeductionType() == 1 && couponListBean.getSelected() == 1) {
                                        //运费券只能用一张
                                        couponListBean.setSelected(0);
                                    }
                                } else if (item.getThemeType() == 0) {
                                    //平台券  遍历是否有已选择的同类券
                                    if (couponListBean.getThemeType() == 0 && couponListBean.getSelected() == 1) {
                                        //不同的平台券只能用一张
                                        if (couponListBean.getThemeId() != item.getThemeId()) {
                                            couponListBean.setSelected(0);
                                        }
                                        //同一种themeId有可能可以叠加
                                        if (couponListBean.getThemeId() == item.getThemeId()) {
                                            if (item.getIsSuperposition() == 0) {//不能叠加
                                                couponListBean.setSelected(0);
                                            } else if (item.getIsSuperposition() == 1) {//可以叠加
                                                if (storeCouponSelectedNum == 0) {//没有选商家券
                                                    if (platformCouponSelectedNum >= item.getMaxSuperpositionNum()) {
                                                        couponListBean.setSelected(0);
                                                        break;
                                                    }
                                                } else if (storeCouponSelectedNum > 0) {//选了商家券
                                                    if (platformCouponSelectedNum >= item.getSuperpositionNum()) {
                                                        couponListBean.setSelected(0);
                                                        break;
                                                    } else {
                                                        if (platformCouponSelectedNum >= actualPayAmount / couponListBean.getUseLimit()) {
                                                            couponListBean.setSelected(0);
                                                            break;
                                                        } else {
                                                            if (actualPayAmount <= platformCouponSelectedAmount + storeCouponSelectedAmount) {
                                                                couponListBean.setSelected(0);
                                                                break;
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else if (item.getThemeType() == 11) {
                                    //店铺券  遍历是否有已选择的同类券
                                    if (couponListBean.getThemeType() == 11 && couponListBean.getSelected() == 1/* && couponListBean.getMerchantId() == item.getMerchantId()*/) {
                            /*//店铺券同一个店铺只能用一张
                            couponListBean.setSelected(0);*/
                                        //不同的店铺券只能用一张
                                        if (couponListBean.getThemeId() != item.getThemeId()) {
                                            couponListBean.setSelected(0);
                                        }
                                        //同一种themeId有可能可以叠加
                                        if (couponListBean.getThemeId() == item.getThemeId()) {
                                            if (item.getIsSuperposition() == 0) {//不能叠加
                                                couponListBean.setSelected(0);
                                            } else if (item.getIsSuperposition() == 1) {//可以叠加
                                                if (platformCouponSelectedNum == 0) {//没有选平台券
                                                    if (storeCouponSelectedNum >= item.getMaxSuperpositionNum()) {
                                                        couponListBean.setSelected(0);
                                                        break;
                                                    }
                                                } else if (platformCouponSelectedNum > 0) {//选了平台券
                                                    if (storeCouponSelectedNum >= item.getSuperpositionNum()) {
                                                        couponListBean.setSelected(0);
                                                        break;
                                                    } else {
                                                        if (storeCouponSelectedNum >= actualPayAmount / couponListBean.getUseLimit()) {
                                                            couponListBean.setSelected(0);
                                                            break;
                                                        } else {
                                                            if (actualPayAmount >= platformCouponSelectedAmount + storeCouponSelectedAmount) {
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
                            item.setSelected(1);
                        }
                        for (CouponItemBean couponListBean : adapter.getData()) {
                            if (couponListBean.getThemeType() == 0 && couponListBean.getSelected() == 1) {
                                add(couponTypeList, couponListBean.getThemeType());
                                add(themeIdTypeList, couponListBean.getThemeId());
                            }
                            if (couponListBean.getThemeType() == 11 && couponListBean.getSelected() == 1){
                                add(couponTypeList, couponListBean.getThemeType());
                                add(themeIdTypeList, couponListBean.getThemeId());
                            }
                        }
                        notifyDataSetChanged();
                        /*item.setSelected(1);
                        if (item.getThemeType() == 0) {//0.平台券、11.店铺券
                            if (null == mPlatformCoupons) {
                                mPlatformCoupons = item;
                            } else {
                                if (mPlatformCoupons == item) {
                                    item.setSelected(0);
                                    mPlatformCoupons = null;
                                } else {
                                    mPlatformCoupons.setSelected(0);
                                    mPlatformCoupons = item;
                                }
                            }
                        } else {//店铺券
                            if (null == mStoreCoupons) {
                                mStoreCoupons = item;
                            } else {
                                if (mStoreCoupons == item) {
                                    item.setSelected(0);
                                    mStoreCoupons = null;
                                } else {
                                    mStoreCoupons.setSelected(0);
                                    mStoreCoupons = item;
                                }
                            }
                        }
                        if (item.getPayForVirtual() == 1) {//买单券
                            setSelectItem(item);
                        }
                        if (item.getCouponDeductionType() == 1) {//运费券
                            setSelectItem(item);
                        }
                        notifyDataSetChanged();*/
                    }
                }
            });

        }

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

    private void setSelectItem(CouponItemBean item) {
        if (null == mOtherCoupons) {
            mOtherCoupons = item;
        } else {
            if (mOtherCoupons == item) {
                item.setSelected(0);
                mOtherCoupons = null;
            } else {
                mOtherCoupons.setSelected(0);
                mOtherCoupons = item;
            }
        }
    }

    public String doubleTrans(double d) {
        if (Math.round(d) - d == 0) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }


    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {

        parent.setBackgroundColor(Color.TRANSPARENT);

        View view = LayoutInflater.from(mContext).inflate(R.layout.service_shop_pay_coupon_dialog,
                parent, false);

        view.findViewById(R.id.iv_close).setOnClickListener(this);

        view.findViewById(R.id.iv_scan).setOnClickListener(this);

        mListView = view.findViewById(R.id.rv_container);

        mCouponCodeET = view.findViewById(R.id.et_coupon_code);
        mCouponCodeET.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                mActiveBtn.setEnabled(!TextUtils.isEmpty(s));
            }
        });

        mActiveBtn = view.findViewById(R.id.btn_active);

        mActiveBtn.setOnClickListener(this);
        view.findViewById(R.id.tv_certain).setOnClickListener(this);

        mInnerTabLy = view.findViewById(R.id.ly_tab);
        mFlNoCouponHolder = view.findViewById(R.id.fl_no_coupon_holder);
        return view;
    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();

        tabEntityList.add(new TabEntity("可用优惠券(" + allCouponData.getAvailable().getNumber() + ")"));
        tabEntityList.add(new TabEntity("不可用优惠券(" + allCouponData.getNoavailable().getNumber() + ")"));

        return tabEntityList;
    }

    @Override
    public void onClick(View v) {

        switch (v.getId()) {
            case R.id.iv_close: {
                dismiss();
            }
            break;
            case R.id.iv_scan: {//不做
//                mFragment.start(QRCodeScanFragment.newInstance(QRCodeScanFragment.TYPE_COUPONS, this.listener));
//                dismiss();
            }
            break;
            case R.id.btn_active: {
//                doActiveCoupon();
            }
            break;
            case R.id.tv_certain:
                if (null != onConpouSelect) {
                    onConpouSelect.onConpouSelected(adapter.getData());
                }
                dismiss();
                break;
        }
    }


    @Override
    public boolean showNavigationBar() {
        return false;
    }

    public interface OnConpouSelect {
        void onConpouSelected(List<CouponItemBean> dataList);
    }

    public OnConpouSelect onConpouSelect;

    public OnConpouSelect getOnConpouSelect() {
        return onConpouSelect;
    }

    public void setOnConpouSelect(OnConpouSelect onConpouSelect) {
        this.onConpouSelect = onConpouSelect;
    }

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
}
