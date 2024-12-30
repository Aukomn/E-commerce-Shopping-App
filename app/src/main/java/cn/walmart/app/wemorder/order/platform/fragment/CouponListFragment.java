package cn.walmart.app.wemorder.order.platform.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.DynamicDrawableSpan;
import android.text.style.ImageSpan;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.HttpObserver;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.Result2;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemutil.constant.SysGlobal;
import cn.walmart.app.wemother.coupon.MyCouponDetail2Fragment;
import cn.walmart.app.wemutil.AmountUtil;
import cn.walmart.app.wemmodel.event.OrderCouponSelectEvent;
import cn.walmart.app.wemother.checkout.bean.WalmartCheckoutBean;
import cn.walmart.app.wemorder.order.platform.dialog.CouponListDialog;
import cn.walmart.app.wemutil.DateUtil;
import cn.walmart.app.wemutil.OtfUtil;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;

/**
 * ClassName: CouponList
 * Description:优惠券列表
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.platform.fragment
 * @date 2021/7/3 11:38 AM
 */
public class CouponListFragment extends BaseFragment {
    @BindView(R.id.rv_container)
    RecyclerView rvContainer;

    @BindView(R.id.rl_user_coupon)
    RelativeLayout rl_user_coupon;
    @BindView(R.id.view1)
    View view1;

    @BindView(R.id.tv_use_best)
    TextView tv_use_best;

    @BindView(R.id.tv_select_coupon)
    TextView tv_select_coupon;

    private List<WalmartCheckoutBean.CouponList> couponListVOS;
    private CouponsItemAdapter itemAdapter;
    //类型
    private int mType;//0可用券页面  1为不可用
    public List<WalmartCheckoutBean.CouponList> tempSelectCoupons = new ArrayList<>();

    /**
     * 选择的code
     */
    private final List<Integer> couponTypeList = new ArrayList<>();
    private final List<Long> themeIdTypeList = new ArrayList<>();

    //最佳优惠
    List<String> bestCouponList = new ArrayList<>();
    List<String> currentCouponList = new ArrayList<>();
    //优惠金额
    private double discountAmount;

    BaseFragment mFragment;

    private final List<Long> conflictedCouponAllIds = new ArrayList<>();//选中的优惠券，所有的conflictedCouponIds
    private final List<Long> checkedCouponAllHermesId = new ArrayList<>();//选中的优惠券，所有的hermesId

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
            //mTvConfirm.setVisibility(View.VISIBLE);
            if (couponListVOS.size() > 0) {
                rl_user_coupon.setVisibility(View.VISIBLE);
                view1.setVisibility(View.VISIBLE);
                if (!currentCouponList.isEmpty()) {
                    for (int i = 0; i < couponListVOS.size(); i++) {
                        couponListVOS.get(i).setChecked(0);
                        for (int j = 0; j < currentCouponList.size(); j++) {
                            if (couponListVOS.get(i).getId().equals(currentCouponList.get(j))) {
                                couponListVOS.get(i).setChecked(1);
                            }
                        }
                    }
                }
                itemAdapter.notifyDataSetChanged();
            }
            checkStackable();
            checkIsBest();
        } else {
            //mTvConfirm.setVisibility(View.GONE);
            rl_user_coupon.setVisibility(View.GONE);
            view1.setVisibility(View.GONE);
        }

        tv_use_best.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (bestCouponList.size() > 0) {
                    for (WalmartCheckoutBean.CouponList couponListBean : itemAdapter.getData()) {
                        couponListBean.setChecked(0);
                    }
                    for (WalmartCheckoutBean.CouponList couponListBean : itemAdapter.getData()) {
                        if (bestCouponList.contains(couponListBean.getId())) {
                            couponListBean.setChecked(1);
                        }
                    }
                    checkStackable();
                    itemAdapter.notifyDataSetChanged();
                    checkIsBest();
                }
            }
        });

    }

    List<String> couponId = new ArrayList<>();

    /**
     * 确定按钮
     */
    /*@OnClick(R.id.tv_confirm)
    public void onViewClicked() {
        List<WalmartCheckoutBean.CouponList> dataList = itemAdapter.getData();
        for (WalmartCheckoutBean.CouponList couponListBean : dataList) {
            if (couponListBean.getChecked() == 1) {
                tempSelectCoupons.add(couponListBean);
                couponId.add(couponListBean.getId());
            }
        }
        final Fragment fragment = getParentFragment();
        if (fragment instanceof CouponListDialog) {
            ((CouponListDialog) fragment).updateCoupon(couponId);
        }
    }*/
    public List<String> getCheckedCoupon() {
        List<WalmartCheckoutBean.CouponList> dataList = itemAdapter.getData();
        for (WalmartCheckoutBean.CouponList couponListBean : dataList) {
            if (couponListBean.getChecked() == 1) {
                couponId.add(couponListBean.getId());
            }
        }
        return couponId;
    }

    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        itemAdapter = new CouponsItemAdapter(null);
        rvContainer.setLayoutManager(new LinearLayoutManager(getContext()));
        rvContainer.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_8)
                .showFirstDivider()
                .showLastDivider()
                .build());
        rvContainer.setAdapter(itemAdapter);


        itemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.cb_item_choice:
                    //可用券页面点击确认
                    WalmartCheckoutBean.CouponList selectCouponListBean = itemAdapter.getData().get(position);
                    //取消选中
                    if (selectCouponListBean.getChecked() == 1) {
                        //移除选择的该类型
                        remove(couponTypeList, selectCouponListBean.getType());
                        selectCouponListBean.setChecked(0);
                    } else {
                        //选中处理互斥
                        if (selectCouponListBean.getIsStackable()) {
                            //可叠加，不用处理其他券
                        } else {
                            //不可叠加，取消其他所有券
                            for (WalmartCheckoutBean.CouponList couponListBean : itemAdapter.getData()) {
                                couponListBean.setChecked(0);
                            }
                        }
                        //选中当前券
                        selectCouponListBean.setChecked(1);
                        //添加选中的该类型的优惠券
                        add(couponTypeList, selectCouponListBean.getType());
                    }
                    checkStackable();
                    itemAdapter.notifyDataSetChanged();
                    checkIsBest();
                    break;
                case R.id.lila_guize:
                    final Fragment fragment = getParentFragment();
                    if (fragment instanceof CouponListDialog) {
                        ((CouponListDialog) fragment).setDismiss();
                    }
                    WalmartCheckoutBean.CouponList selectCouponBean = itemAdapter.getData().get(position);
                    mFragment.start(MyCouponDetail2Fragment.getInstance(selectCouponBean.getHermesId() + "", selectCouponBean.getCouponId(), "0"));
                    break;
            }
        });
    }

    //检查是否是最佳优惠组合
    private void checkIsBest() {
        //当前选择的优惠组合
        List<String> currentCouponList = new ArrayList<>();
        double currentDiscountAmount = 0;
        for (WalmartCheckoutBean.CouponList couponListBean : itemAdapter.getData()) {
            if (couponListBean.getChecked() == 1) {
                currentCouponList.add(couponListBean.getId());
                currentDiscountAmount = currentDiscountAmount + couponListBean.getFaceValue();
            }
        }
        // 排序然后比较
        Collections.sort(currentCouponList);
        Collections.sort(bestCouponList);

        boolean areEqual = bestCouponList.equals(currentCouponList);
        if (areEqual) {
            tv_use_best.setText(bestCouponList.size() > 1 ? getString(R.string.already_best_coupon_group) : getString(R.string.already_best_coupon));
            tv_use_best.setTextColor(Color.parseColor("#FFC9C3"));
            tv_use_best.setBackgroundResource(R.drawable.bg_ffc9c3_round);
        } else {
            tv_use_best.setText(bestCouponList.size() > 1 ? "使用最佳优惠组合" : "使用最佳优惠");
            tv_use_best.setTextColor(Color.parseColor("#ffed220b"));
            tv_use_best.setBackgroundResource(R.drawable.bg_ed220b_round);
        }
        if (currentCouponList.size() > 0) {
            String content = "已选" + "<b>" + currentCouponList.size() + "</b>" + "张券，共优惠" + "<b><font color=\"#FF2942\">" + PriceUtils.zHuan2(currentDiscountAmount) + "</font></b>" + "元";
            tv_select_coupon.setText(Html.fromHtml(content));
        } else {
            tv_select_coupon.setText("请使用优惠券");
        }
    }

    //记录选中的券信息
    private void checkStackable() {
        checkedCouponAllHermesId.clear();
        conflictedCouponAllIds.clear();
        //使用 HashSet 自动去重
        Set<Long> couponIdsSet = new HashSet<>();
        //当前选择的优惠组合
        for (WalmartCheckoutBean.CouponList couponListBean : itemAdapter.getData()) {
            if (couponListBean.getChecked() == 1) {
                List<Long> conflictedCouponIds = couponListBean.getConflictedCouponIds();
                couponIdsSet.addAll(conflictedCouponIds);
                checkedCouponAllHermesId.add(couponListBean.getHermesId());
            }
        }
        // 将结果转换回 List
        conflictedCouponAllIds.addAll(couponIdsSet);
    }

    /**
     * 优惠券数据，可用的或者不可用的
     */
    public void setCouponListVOS(List<WalmartCheckoutBean.CouponList> couponListVOS) {
        this.couponListVOS = couponListVOS;
        getSelectCode(couponListVOS);
    }

    /**
     * 最佳优惠
     */
    public void setBestCouponList(List<String> bestCouponList) {
        this.bestCouponList = bestCouponList;
    }

    public void setCurrentCouponList(List<String> currentCouponList) {
        this.currentCouponList = currentCouponList;
    }

    /**
     * 最佳优惠
     */
    public void setBaseFragment(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    /**
     * 优惠金额
     */
    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    /**
     * 获取选的优惠券code
     */
    private void getSelectCode(List<WalmartCheckoutBean.CouponList> couponListVOS) {
        couponTypeList.clear();
        if (couponListVOS != null && !couponListVOS.isEmpty()) {
            for (WalmartCheckoutBean.CouponList listBean : couponListVOS) {
                if (listBean.getIsAvailable() == 1 && listBean.getChecked() == 1) {
                    //可用 选择的
                    add(couponTypeList, listBean.getType());
                }
            }
        }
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

    /**
     * 保存优惠券
     */
    @SuppressLint("CheckResult")
    private void saveCoupon(String couponCode) {
        Map<String, Object> options = new HashMap<>();
        options.put("platformId", SysGlobal.PLATFORM_3);
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("couponCodes", couponCode);
        options.put("companyId", "3000");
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
    public class CouponsItemAdapter extends BaseQuickAdapter<WalmartCheckoutBean.CouponList, BaseViewHolderExt> {

        public CouponsItemAdapter(@Nullable List<WalmartCheckoutBean.CouponList> data) {
            super(R.layout.checkout_coupons_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, WalmartCheckoutBean.CouponList item) {

            LinearLayout fl_root = helper.getView(R.id.fl_root);
            fl_root.setAlpha(item.getIsAvailable() == 1 ? 1f : 0.5f);

            if (checkedCouponAllHermesId.size() == 0) {
                item.setIsStackable(false);
            } else {
                item.setIsStackable(item.getChecked() != 1 && !conflictedCouponAllIds.contains(item.getHermesId()) && hasAnyDuplicates(item.getConflictedCouponIds(), checkedCouponAllHermesId));
            }
            helper.setGone(R.id.iv_stackable_coupons, item.getIsStackable());
            if (item.getInterestsCoupon() == 1) {
                helper.setGone(R.id.llCoupon1, true);
                helper.setGone(R.id.tvCouponHead1, true);
                if (TextUtils.isEmpty(item.getInterestCardTag())) {
                    helper.setGone(R.id.tvCouponName1, false);
                    helper.setBackgroundRes(R.id.tvCouponHead1, item.getCouponType() == -1 ? R.mipmap.coupon_saving_h : R.mipmap.coupon_saving_b);
                } else {
                    helper.setGone(R.id.tvCouponName1, true);
                    helper.setBackgroundRes(R.id.tvCouponHead1, item.getCouponType() == -1 ? R.mipmap.coupon_saving_xianshi_h : R.mipmap.coupon_saving_xianshi);
                    helper.setText(R.id.tvCouponName1, item.getInterestCardTag());
                }
//                if (TextUtils.isEmpty(item.getInterestCardTag())) {
//                    //创建SpannableString对象
//                    SpannableString string = new SpannableString("  " + item.getTitle());
//                    //创建ImageSpan对象
//                    ImageSpan imageSpan2 = new ImageSpan(mContext, item.getCouponType()==-1 ? R.mipmap.coupon_saving_xianshi_h : R.mipmap.coupon_saving_xianshi, DynamicDrawableSpan.ALIGN_CENTER);
//                    //给SpannableString对象设置ImageSpan
//                    string.setSpan(imageSpan2, 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
//                    helper.setText(R.id.tv_coupons_title, string);
//                } else {
//                    //创建SpannableString对象
//                    SpannableString string = new SpannableString("  " + item.getTitle());
//                    //创建ImageSpan对象
//                    ImageSpan imageSpan2 = new ImageSpan(mContext, item.getCouponType()==-1 ? R.mipmap.coupon_saving_h : R.mipmap.coupon_saving, DynamicDrawableSpan.ALIGN_CENTER);
//                    //给SpannableString对象设置ImageSpan
//                    string.setSpan(imageSpan2, 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
//                    helper.setText(R.id.tv_coupons_title, string);
//                }
            } else {
                helper.setGone(R.id.llCoupon1, false);
//                helper.setText(R.id.tv_coupons_title, item.getTitle());
            }
            helper.setText(R.id.tv_coupons_title, item.getTitle());

            helper.setGone(R.id.tv_tishi, !StringUtil.isEmpty(item.getTips()))
                    .setText(R.id.tv_tishi, item.getTips());


            if (item.getIsAvailable() == 1) {
                helper.setImageResource(R.id.iv_middle, R.mipmap.icon_coupon_cut_line);
            } else {
                helper.setImageResource(R.id.iv_middle, R.mipmap.icon_coupon_cut_line_bottom);
            }

            //是否选中
            helper.setVisible(R.id.cb_item_choice, item.getIsAvailable() == 1);
            CheckBox checkBox = helper.getView(R.id.cb_item_choice);
            checkBox.setChecked(item.getChecked() == 1);//1为选中
            //helper.setText(R.id.tv_coupons_title, item.getTitle());
            helper.setText(R.id.tv_coupons_time, formatData(item));
            //helper.setText(R.id.tv_coupons_face, PriceUtils.zHuan2(item.getFaceValue()));
            TextView tv_coupons_face = helper.getView(R.id.tv_coupons_face);
            tv_coupons_face.setTypeface(OtfUtil.getBogleBold());
            AmountUtil.formatCouponAmount(tv_coupons_face, Double.valueOf(item.getFaceValue()));
            if (item.getUseLimit() != 0d) {
                helper.setText(R.id.tv_coupons_rule, String.format("满%s元可用", PriceUtils.zHuan2(item.getUseLimit())));
                helper.setVisible(R.id.tv_coupons_rule, true);
            } else {
                helper.setVisible(R.id.tv_coupons_rule, false);
            }
            if (item.getAppCanUse() && item.getStoreCanUse()) {
                helper.setText(R.id.tv_coupons_use, "APP可用 | 门店可用");
            } else if (item.getAppCanUse()) {
                helper.setText(R.id.tv_coupons_use, "仅APP可用");
            } else if (item.getStoreCanUse()) {
                helper.setText(R.id.tv_coupons_use, "仅门店可用");
            } else {
                helper.setText(R.id.tv_coupons_use, "");
            }
            if (item.getType() == 4600) {
                helper.setText(R.id.tv_coupons_type, "全场券");
            } else if (item.getType() == 3500) {
                helper.setText(R.id.tv_coupons_type, "商品券");
            }


            helper.setGone(R.id.tv_shiyong, false);
            helper.setGone(R.id.lila_guize, true);
            helper.setGone(R.id.iv_stat, false);

            helper.setTextColorRes(R.id.tv_coupons_time, R.color.color_888E91);
            helper.setTextColorRes(R.id.tv_coupons_use, R.color.color_5c6163);
            helper.setTextColorRes(R.id.tv_coupons_type, R.color.color_111314);

            helper.setImageResource(R.id.iv_coupons_over, R.mipmap.wem_bg_coupon_def);


            /*if (isEffective(item)) {
                helper.setText(R.id.tv_shiyong, "适用商品");
            } else {
                helper.setText(R.id.tv_shiyong, "去使用");
            }*/

            if (item.getType() == 4600) {
                helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.bg_coupon_type_two);
            } else {
                helper.setBackgroundRes(R.id.tv_coupons_type, R.drawable.wem_bg_coupon_type_one);
            }
            //省钱卡显示
            ImageView iv = helper.getView(R.id.iv_coupons_over);
            if (item.getInterestsCoupon() == 1) {
                helper.setImageResource(R.id.iv_coupons_over, R.mipmap.bg_coupon_saving);
                helper.setTextColorRes(R.id.tv_coupons_face, R.color.color_014680);
                helper.setTextColorRes(R.id.tv_coupons_rule, R.color.color_014680);
                helper.setTextColorRes(R.id.tv_coupons_face_pre, R.color.color_014680);
            } else {
                helper.setImageResource(R.id.iv_coupons_over, R.mipmap.wem_bg_coupon_def);
                helper.setTextColorRes(R.id.tv_coupons_face, R.color.color_ed220b);
                helper.setTextColorRes(R.id.tv_coupons_rule, R.color.color_ed220b);
                helper.setTextColorRes(R.id.tv_coupons_face_pre, R.color.color_ed220b);
            }

            helper.addOnClickListener(R.id.cb_item_choice);
            helper.addOnClickListener(R.id.lila_guize);

        }

        /**
         * 使用时间：大于72小时显示为“yy.mm.dd-yy.mm.dd”；
         * 小于等于72小时且大于48小时显示为“yy.mm.dd到期”；
         * 小于等于48小时且大于24小时显示为“明天到期”；
         * 小于24小时显示为“仅剩hh:mm:ss”
         */
        private String formatData(WalmartCheckoutBean.CouponList item) {
            Calendar now = Calendar.getInstance();
            Calendar end = Calendar.getInstance();
            end.setTime(DateUtil.parseTime(item.getEndTime(), "yyyy-MM-dd HH:mm:ss"));
            if (end.before(now)) {
                return DateUtil.formatTime(item.getStartTime(), "yyyy.MM.dd") + " - " + DateUtil.formatTime(item.getEndTime(), "yyyy.MM.dd");
            }
            long diff = end.getTimeInMillis() - now.getTimeInMillis();
            if (diff > 72 * 60 * 60 * 1000) {
                return DateUtil.formatTime(item.getStartTime(), "yyyy.MM.dd") + " - " + DateUtil.formatTime(item.getEndTime(), "yyyy.MM.dd");
            }
            if (diff > 48 * 60 * 60 * 1000) {
                return DateUtil.formatTime(item.getEndTime(), "yyyy.MM.dd") + "到期";
            }
            if (diff > 24 * 60 * 60 * 1000) {
                return "明天到期";
            }
            return "仅剩" + DateUtil.hasFormatSeconds((int) diff);
        }

        private boolean isEffective(WalmartCheckoutBean.CouponList item) {
            Calendar now = Calendar.getInstance();
            Calendar start = Calendar.getInstance();
            start.setTime(DateUtil.parseTime(item.getStartTime(), "yyyy-MM-dd HH:mm:ss"));
            return now.before(start);
        }

        public boolean hasAnyDuplicates(List<Long> list1, List<Long> list2) {
            // 使用 HashSet 来存储 list1 中的元素，以便快速查找
            Set<Long> set = new HashSet<>(list1);

            // 遍历 list2，检查每个元素是否在 set 中
            for (Long id : list2) {
                if (set.contains(id)) {
                    // 如果找到了重复元素，返回 false
                    return false;
                }
            }
            // 如果没有找到重复元素，返回 true
            return true;
        }
    }
}
