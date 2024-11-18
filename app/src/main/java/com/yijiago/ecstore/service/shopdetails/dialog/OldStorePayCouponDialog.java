package com.yijiago.ecstore.service.shopdetails.dialog;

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

import androidx.annotation.NonNull;

import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.qrcode.fragment.QRCodeScanFragment;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.widget.AppBaseContainer;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.TagTextView;
import com.yijiago.ecstore.widget.dialog.BaseDialog;
import com.yijiago.ecstore.widget.listener.OnSimpleTextWatcher;
import com.yijiago.ecstore.widget.listview.AbsListViewAdapter;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;
import com.yijiago.ecstore.widget.viewHoler.ViewHolder;

import java.util.ArrayList;
import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

/**
 * 确认订单页：
 * 可叠加使用的券 ：用户可使用的券列表里 ： 平台券+ 店铺券+运费券（该订单产生了运费）
 * 买单页：
 * 可叠加使用的券：用户可使用的券列表里：平台券+店铺券+买单券
 */
public class OldStorePayCouponDialog extends BaseDialog implements View.OnClickListener {

    //可以使用优惠券数据
    List<CouponItemBean> mCanUseCouponList = new ArrayList<>();

    //不可以使用优惠券数据
    List<CouponItemBean> mCanNotUseCouponList = new ArrayList<>();

    ///列表
    ListView mListView;

    ///优惠券输入
    EditText mCouponCodeET;

    ///激活
    StateButton mActiveBtn;

    ///支持的控制器
    SupportFragment mFragment;

    FrameLayout mFlNoCouponHolder;

    private CouponSelectAdapter adapter;
    private CommonTabLayout mInnerTabLy;
    private QRCodeScanFragment.OnScanResultListener listener;

    private CouponItemBean mPlatformCoupons, mStoreCoupons, mOtherCoupons;
    private CouponItemBean mTempPlatformCoupons, mTempStoreCoupons, mTempOtherCoupons;

    public OldStorePayCouponDialog(Context context, List<CouponItemBean> data, SupportFragment fragment, QRCodeScanFragment.OnScanResultListener listener, OnConpouSelect onConpouSelect, String totalCount) {
        super(context);
        this.mContext = context;
        this.mFragment = fragment;
        this.onConpouSelect = onConpouSelect;
        for (CouponItemBean bean : data) {
            if (bean.isCouponsEnable()) {
                bean.setCanSelect(true);
                mCanUseCouponList.add(bean);
            } else {
                bean.setCanSelect(false);
                mCanNotUseCouponList.add(bean);
            }
        }
        this.listener = listener;
        for (CouponItemBean bean : mCanUseCouponList) {
            if (bean.getSelected()==1) {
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
        adapter = new CouponSelectAdapter(mContext);
        mListView.setAdapter(adapter);
        mInnerTabLy.setTabData(getTabEntities());
        mInnerTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                if (position == 0) {
                    adapter.setDataList(mCanUseCouponList);
                    if (mCanUseCouponList.size() == 0) {
                        mFlNoCouponHolder.setVisibility(View.VISIBLE);
                    } else {
                        mFlNoCouponHolder.setVisibility(View.GONE);
                    }
                } else {
                    adapter.setDataList(mCanNotUseCouponList);
                    if (mCanNotUseCouponList.size() == 0) {
                        mFlNoCouponHolder.setVisibility(View.VISIBLE);
                    } else {
                        mFlNoCouponHolder.setVisibility(View.GONE);
                    }
                }
            }
        });
        adapter.setDataList(mCanUseCouponList);
        if (mCanUseCouponList.size() == 0) {
            mFlNoCouponHolder.setVisibility(View.VISIBLE);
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

    class CouponSelectAdapter extends AbsListViewAdapter {

        private List<CouponItemBean> dataList;

        public CouponSelectAdapter(@NonNull Context context) {
            super(context);
        }

        @Override
        public int numberOfItemInSection(int section) {

            return dataList == null ? 0 : dataList.size();
        }

        public void setDataList(List<CouponItemBean> dataList) {
            this.dataList = dataList;
            notifyDataSetChanged();
        }

        @Override
        public View getViewForIndexPath(int indexInSection, int section, View convertView, ViewGroup parent) {

            if (convertView == null) {

                convertView = LayoutInflater.from(getContext()).inflate(R.layout.service_shop_payment_coupons_new_item, parent, false);
            }

            CouponItemBean item = dataList.get(indexInSection);

            // 初始化状态
            final String startDate = DateUtil.getTime(item.getStartTime(), 1);
            final String endDate = DateUtil.getTime(item.getEndTime(), 1);

            TagTextView tvCouponsName = ViewHolder.get(convertView, R.id.tv_coupons_name);
            tvCouponsName.getPaint().setFakeBoldText(true);
            if (item.getThemeType() == 0) {//0.平台券、11.店铺券
                tvCouponsName.setContentAndTag(item.getThemeTitle(), "平台券", R.drawable.bg_ff4050_r10);
            } else if (item.getThemeType() == 11) {
                tvCouponsName.setContentAndTag(item.getThemeTitle(), "店铺券", R.drawable.bg_ff4050_r10);
            }
            long subTime = item.getEndTime() - System.currentTimeMillis();
            LinearLayout ll_coupons_container = ViewHolder.get(convertView, R.id.ll_coupons_container);
            TextView tv_surplus_rule = ViewHolder.get(convertView, R.id.tv_surplus_rule);
            TextView tv_holder = ViewHolder.get(convertView, R.id.tv_holder);
            TextView tv_shop_name = ViewHolder.get(convertView, R.id.tv_shop_name);
            TextView tv_coupons_validity = ViewHolder.get(convertView, R.id.tv_coupons_validity);

            ll_coupons_container.setBackgroundResource(R.mipmap.img_coupon_bg_enable);
            tv_surplus_rule.setVisibility(View.VISIBLE);
            tv_surplus_rule.setText("满" + getPrice(item.getUseLimit()) + "减" + getPrice(item.getCouponValue()));
            tv_holder.setVisibility(View.VISIBLE);
            tv_shop_name.setVisibility(View.GONE);
            tv_shop_name.setText(item.getMerchantName());
            tv_shop_name.setTextColor(mContext.getResources().getColor(R.color.color_333333));
            tvCouponsName.setTextColor(mContext.getResources().getColor(R.color.color_333333));
            tv_coupons_validity.setTextColor(mContext.getResources().getColor(R.color.color_333333));
            //优惠券的可使用时间段
            tv_coupons_validity.setText(String.format("%s - %s", startDate, endDate));

            TextView tv_coupons_sum = ViewHolder.get(convertView, R.id.tv_coupons_sum);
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

            ImageView iv_about_expire = ViewHolder.get(convertView, R.id.iv_about_expire);
            iv_about_expire.setVisibility(subTime < DateUtil.ONE_DAY_MILLS ?  View.VISIBLE : View.GONE);
            CheckBox checkBox = ViewHolder.get(convertView, R.id.cb_item_choice);;
            checkBox.setChecked(item.getSelected()==1);
            checkBox.setEnabled(item.isCanSelect());
            checkBox.setVisibility(item.getIsAvailable() == 1 ?  View.VISIBLE : View.INVISIBLE);

            TextView tv_coupon_status = ViewHolder.get(convertView, R.id.tv_coupon_status);
            if (item.getIsStarted()==1) {
                tv_coupon_status.setVisibility(View.GONE);
            } else {
                if (item.isCanSelect()) {
                    tv_coupon_status.setVisibility(View.VISIBLE);
                } else {
                    tv_coupon_status.setVisibility(View.GONE);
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

            ViewHolder.get(convertView, R.id.fl_root).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (item.isCanSelect()) {
                        item.setSelected(1);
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
                        notifyDataSetChanged();
                    }
                }
            });

            return convertView;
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

        mListView = view.findViewById(R.id.list_view);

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

        tabEntityList.add(new TabEntity("可用优惠券(" + mCanUseCouponList.size() + ")"));
        tabEntityList.add(new TabEntity("不可用优惠券(" + mCanNotUseCouponList.size() + ")"));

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
                    onConpouSelect.onConpouSelected(mPlatformCoupons, mStoreCoupons, mOtherCoupons);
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
        void onConpouSelected(CouponItemBean platfomCoupons, CouponItemBean storeCoupons, CouponItemBean otherCoupons);
    }

    public OnConpouSelect onConpouSelect;

    public OnConpouSelect getOnConpouSelect() {
        return onConpouSelect;
    }

    public void setOnConpouSelect(OnConpouSelect onConpouSelect) {
        this.onConpouSelect = onConpouSelect;
    }
}
