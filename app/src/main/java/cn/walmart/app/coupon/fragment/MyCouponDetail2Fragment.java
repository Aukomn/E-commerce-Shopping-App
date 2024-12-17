package cn.walmart.app.coupon.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.DynamicDrawableSpan;
import android.text.style.ImageSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.blankj.utilcode.util.GsonUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.coupon.bean.CouponItemBean;
import cn.walmart.app.coupon.bean.CouponUseRecordBean;
import cn.walmart.app.coupon.bean.MyCouponDetail2Bean;
import cn.walmart.app.coupon.bean.MyCouponDetailBean;
import cn.walmart.app.coupon.bean.MyCouponItemBean;
import cn.walmart.app.detail.utils.AmountUtil;
import cn.walmart.app.platform.home.selectcity.utils.ToastUtils;
import cn.walmart.app.platform.search.fragment.classify.CouponGoodsFragment;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.utils.StringUtil;
import io.flutter.Log;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

public class MyCouponDetail2Fragment extends BaseFragment implements View.OnClickListener {
    @BindView(R.id.iv_goback)
    ImageView ivGoback;


    @BindView(R.id.lila3)
    LinearLayout lila1;

    @BindView(R.id.lila4)
    ConstraintLayout lila2;

    @BindView(R.id.iv_coupons_over3)
    ImageView iv_coupons_over;
    @BindView(R.id.tv_coupons_type3)
    TextView tv_coupons_type;

    @BindView(R.id.tv_coupons_face_pre3)
    TextView tv_coupons_face_pre;
    @BindView(R.id.tv_coupons_face3)
    TextView tv_coupons_face;
    @BindView(R.id.tv_coupons_rule3)
    TextView tv_coupons_rule;
    @BindView(R.id.tv_coupons_title3)
    TextView tv_coupons_title;
    @BindView(R.id.tv_coupons_time3)
    TextView tv_coupons_time;
    @BindView(R.id.tv_coupons_use3)
    TextView tv_coupons_use;

    @BindView(R.id.tv_shiyong3)
    TextView tv_shiyong;
    @BindView(R.id.iv_stat3)
    ImageView iv_stat;

    @BindView(R.id.iv_coupons_over4)
    ImageView iv_coupons_over2;
    @BindView(R.id.tv_coupons_type4)
    TextView tv_coupons_type2;

    @BindView(R.id.tv_coupons_face_pre4)
    TextView tv_coupons_face_pre2;
    @BindView(R.id.tv_coupons_face4)
    TextView tv_coupons_face2;
    @BindView(R.id.tv_coupons_rule4)
    TextView tv_coupons_rule2;
    @BindView(R.id.tv_coupons_title4)
    TextView tv_coupons_title2;
    @BindView(R.id.tv_coupons_time4)
    TextView tv_coupons_time2;
    @BindView(R.id.tv_coupons_use4)
    TextView tv_coupons_use2;

    @BindView(R.id.tv_shiyong4)
    TextView tv_shiyong2;
    @BindView(R.id.tv_tishi4)
    TextView tv_tishi2;
    @BindView(R.id.iv_stat4)
    ImageView iv_stat2;


    @BindView(R.id.tv_shiyongmendian)
    TextView tv_shiyongmendian;
    @BindView(R.id.lila_shiyongmendian)
    LinearLayout lila_shiyongmendian;
    @BindView(R.id.view1)
    View view1;
    @BindView(R.id.tv_shiyongmendian_content)
    TextView tv_shiyongmendian_content;
    @BindView(R.id.tv_peisongfangshi_content)
    TextView tv_peisongfangshi_content;
    @BindView(R.id.tv_diejiashuoming)
    TextView tv_diejiashuoming;
    @BindView(R.id.tv_diejiashuoming_content)
    TextView tv_diejiashuoming_content;
    @BindView(R.id.view3)
    View view3;
    @BindView(R.id.tv_shiyongxuzhi_content)
    TextView tv_shiyongxuzhi_content;


    private String hermesId;
    private String couponId;
    private String couponType;

    private MyCouponDetail2Bean.DataDTO item;

    public static MyCouponDetail2Fragment getInstance(String hermesId, String couponId, String couponType) {
        MyCouponDetail2Fragment detailFragment = new MyCouponDetail2Fragment();
        Bundle bundle = new Bundle();
        bundle.putString("hermesId", hermesId);//优惠券活动ID
        bundle.putString("couponId", couponId);//优惠券ID
        bundle.putString("type", couponType);//过期券传 -1
        detailFragment.setArguments(bundle);
        return detailFragment;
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

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        hermesId = getArguments().getString("hermesId");
        couponId = getArguments().getString("couponId");
        couponType = getArguments().getString("type");
        if (TextUtils.isEmpty(hermesId)) {
            hermesId = "";
        }
        if (TextUtils.isEmpty(couponId)) {
            couponId = "";
        }
        if (TextUtils.isEmpty(couponType)) {
            couponType = "";
        }

        getCouponDetail();
    }

    /**
     * 获取优惠券详情
     */
    private void getCouponDetail() {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMyCouponDetail(hermesId, couponId, ShareInfo.getInstance().getPositioner())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    if (result.getCode().equals("0")) {
                        item = result.getData();
                        initData();
                    } else {
                        ToastUtils.show(result.getMessage());
                    }
                }, throwable -> {
                    hideLoading();
                });
    }


    private void initData() {
        if (item.getStoreList() != null && item.getStoreList().size() > 0 && !item.getStoreList().equals("[]")) {
            MyCouponDetail2Bean.DataDTO.StoreListDTO item1 = item.getStoreList().get(0);
            tv_shiyongmendian_content.setText(item1.getName());
        } else {
            tv_shiyongmendian_content.setVisibility(View.GONE);
            lila_shiyongmendian.setVisibility(View.GONE);
            tv_shiyongmendian_content.setVisibility(View.GONE);
            view1.setVisibility(View.GONE);
        }

        String deliveryFangshis = "";
        if (item.getDeliveryTypeList() != null && item.getDeliveryTypeList().size() > 0 && !item.getDeliveryTypeList().equals("[]")) {
            for (String item1 : item.getDeliveryTypeList()) {
                deliveryFangshis += item1 + ";";
            }
        }
        tv_peisongfangshi_content.setText(deliveryFangshis);

        lila_shiyongmendian.setOnClickListener(this);

        if (item.getCouponScope() == 21) {
            String stackingCouponType = "";
            if (item.getStackingCouponTypeList() != null && item.getStackingCouponTypeList().size() > 0 && !item.getStackingCouponTypeList().equals("[]")) {
                for (int item1 : item.getStackingCouponTypeList()) {
                    if (item1 == 2) {
                        stackingCouponType = "可叠加全场券";
                        tv_diejiashuoming_content.setVisibility(View.VISIBLE);
                        tv_diejiashuoming.setVisibility(View.VISIBLE);
                        view3.setVisibility(View.VISIBLE);
                        tv_diejiashuoming_content.setText(stackingCouponType);//未完成
                    }
                }
            }
        }

        tv_shiyongxuzhi_content.setText(item.getDescZh());
        if (item.getIsInterestCard().equals("1")) {
            if (TextUtils.isEmpty(item.getInterestCardTag())) {
                //创建SpannableString对象
                SpannableString string = new SpannableString("  " + item.getTitle());
                //创建ImageSpan对象
                ImageSpan imageSpan2 = new ImageSpan(getActivity(), couponType.equals("-1") ? R.mipmap.coupon_saving_xianshi_h : R.mipmap.coupon_saving_xianshi, DynamicDrawableSpan.ALIGN_CENTER);
                //给SpannableString对象设置ImageSpan
                string.setSpan(imageSpan2, 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                tv_coupons_title.setText(string);
                tv_coupons_title2.setText(string);
            } else {
                //创建SpannableString对象
                SpannableString string = new SpannableString("  " + item.getTitle());
                //创建ImageSpan对象
                ImageSpan imageSpan2 = new ImageSpan(getActivity(), couponType.equals("-1") ? R.mipmap.coupon_saving_h : R.mipmap.coupon_saving, DynamicDrawableSpan.ALIGN_CENTER);
                //给SpannableString对象设置ImageSpan
                string.setSpan(imageSpan2, 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                tv_coupons_title.setText(string);
                tv_coupons_title2.setText(string);
            }
        } else {
            tv_coupons_title.setText(item.getTitle());
            tv_coupons_title2.setText(item.getTitle());
        }

        tv_coupons_time2.setText(DateUtil.formatTime(item.getStartTime(), "yyyy.MM.dd") + " - " + DateUtil.formatTime(item.getEndTime(), "yyyy.MM.dd"));
//        tv_coupons_face.setText(item.getFaceValue() + "");
//        tv_coupons_face2.setText(item.getFaceValue() + "");

        AmountUtil.formatCouponAmount(tv_coupons_face, Double.valueOf(item.getFaceValue()));
        AmountUtil.formatCouponAmount(tv_coupons_face2, Double.valueOf(item.getFaceValue()));
        if (!StringUtil.isEmpty(item.getUseLimit()) && !item.getUseLimit().equals("0")) {
            tv_coupons_rule.setText(String.format("满%s可用", item.getUseLimit()));
            tv_coupons_rule2.setText(String.format("满%s可用", item.getUseLimit()));

            tv_coupons_rule.setVisibility(View.VISIBLE);
            tv_coupons_rule2.setVisibility(View.VISIBLE);
        } else {
            tv_coupons_rule.setVisibility(View.GONE);
            tv_coupons_rule2.setVisibility(View.GONE);
        }
        if (item.getAppCanUse() == 1 && item.getStoreCanUse() == 1) {
            tv_coupons_use.setText("APP可用 | 门店可用");
            tv_coupons_use2.setText("APP可用 | 门店可用");
        } else if (item.getAppCanUse() == 1) {
            tv_coupons_use.setText("仅APP可用");
            tv_coupons_use2.setText("仅APP可用");
        } else if (item.getStoreCanUse() == 1) {
            tv_coupons_use.setText("仅门店可用");
            tv_coupons_use2.setText("仅门店可用");
        } else {
            tv_coupons_use.setText("");
            tv_coupons_use2.setText("");
        }
        if (item.getCouponScope() == 2) {
            tv_coupons_type.setText("全场券");
            tv_coupons_type2.setText("全场券");
        } else if (item.getCouponScope() == 21) {
            tv_coupons_type.setText("商品券");
            tv_coupons_type2.setText("商品券");
        }


        if (couponType.equals("-1")) {
            tv_coupons_time.setText(DateUtil.formatTime(item.getStartTime(), "yyyy.MM.dd") + " - " + DateUtil.formatTime(item.getEndTime(), "yyyy.MM.dd"));

            lila1.setVisibility(View.VISIBLE);
            lila2.setVisibility(View.GONE);

            iv_coupons_over.setImageResource(R.mipmap.bg_coupon_guoqi);
            tv_coupons_type.setBackgroundResource(R.drawable.bg_coupon_type_three);
            tv_coupons_type.setTextColor(getResources().getColor(R.color.color_afb4b6));
            tv_coupons_type2.setBackgroundResource(R.drawable.bg_coupon_type_three);
            tv_coupons_type2.setTextColor(getResources().getColor(R.color.color_afb4b6));
            tv_coupons_face_pre.setTextColor(getResources().getColor(R.color.color_afb4b6));
            tv_coupons_face.setTextColor(getResources().getColor(R.color.color_afb4b6));
            tv_coupons_rule.setTextColor(getResources().getColor(R.color.color_afb4b6));
            tv_coupons_time.setTextColor(getResources().getColor(R.color.color_afb4b6));
            tv_coupons_use.setTextColor(getResources().getColor(R.color.color_afb4b6));
            tv_coupons_title.setTextColor(getResources().getColor(R.color.color_afb4b6));
            tv_shiyong.setVisibility(View.GONE);
            if (item.getCouponUsageStatus() == 20) {
                iv_stat.setVisibility(View.VISIBLE);
                iv_stat.setImageResource(R.mipmap.coupon_used_logo);
            } else if (item.getCouponUsageStatus() == 40) {
                iv_stat.setVisibility(View.VISIBLE);
                iv_stat.setImageResource(R.mipmap.coupon_guoqi_logo);
            } else {
                iv_stat.setVisibility(View.GONE);
            }
        } else {
            tv_coupons_time.setText(formatData(item));

            iv_stat.setVisibility(View.GONE);

            tv_coupons_time.setTextColor(getResources().getColor(R.color.color_888E91));
            tv_coupons_use.setTextColor(getResources().getColor(R.color.color_5c6163));
            tv_coupons_type.setTextColor(getResources().getColor(R.color.color_111314));
            tv_coupons_type2.setTextColor(getResources().getColor(R.color.color_111314));
            iv_coupons_over.setImageResource(R.mipmap.bg_coupon_def);


            if (isEffective(item)) {
                lila1.setVisibility(View.GONE);
                lila2.setVisibility(View.VISIBLE);
                tv_tishi2.setText("未到生效日期");
//                tv_shiyong2.setText("未生效");
                tv_shiyong2.setVisibility(View.GONE);
//                tv_shiyong2.setTextColor(getResources().getColor(R.color.color_c9cdcf));
//                tv_shiyong2.setBackgroundResource(R.drawable.shape_border_c9cdcf2_co_34);

            } else {
                tv_shiyong.setVisibility(View.GONE);
                tv_shiyong2.setVisibility(View.GONE);
                tv_shiyong.setText("去使用");
                tv_shiyong2.setText("去使用");


                if (item.getUnusableReasons() != null && item.getUnusableReasons().size() > 0) {
                    String unusableReasons = "";
                    for (String str : item.getUnusableReasons()) {
                        unusableReasons += str + ",";
                    }
                    if (!TextUtils.isEmpty(unusableReasons)) {
                        unusableReasons = unusableReasons.substring(0, unusableReasons.length() - 1);
                    }
                    lila2.setVisibility(View.VISIBLE);
                    lila1.setVisibility(View.GONE);
                    tv_tishi2.setText(unusableReasons);

                } else {
                    lila1.setVisibility(View.VISIBLE);
                    lila2.setVisibility(View.GONE);
                    tv_shiyong2.setText("");
                }
            }

            if (item.getCouponScope() == 2) {
                tv_coupons_type.setBackgroundResource(R.drawable.bg_coupon_type_two);
                tv_coupons_type2.setBackgroundResource(R.drawable.bg_coupon_type_two);
            } else if (item.getCouponScope() == 21) {
                tv_coupons_type.setBackgroundResource(R.drawable.bg_coupon_type_one);
                tv_coupons_type2.setBackgroundResource(R.drawable.bg_coupon_type_one);
            }
            //省钱卡显示
            if (item.getIsInterestCard().equals("1")) {
                RoundedCorners roundedCorners = new RoundedCorners(6);
                RoundedCorners roundedCorners2 = new RoundedCorners(6);
                RequestOptions options = RequestOptions.bitmapTransform(roundedCorners);
                RequestOptions options2 = RequestOptions.bitmapTransform(roundedCorners2);
                Glide.with(getActivity()).load(R.mipmap.bg_coupon_saving).apply(options).into(iv_coupons_over);
                Glide.with(getActivity()).load(R.mipmap.bg_coupon_saving).apply(options2).into(iv_coupons_over2);

                tv_coupons_face.setTextColor(getResources().getColor(R.color.color_014680));
                tv_coupons_face2.setTextColor(getResources().getColor(R.color.color_014680));
                tv_coupons_rule.setTextColor(getResources().getColor(R.color.color_014680));
                tv_coupons_rule2.setTextColor(getResources().getColor(R.color.color_014680));
                tv_coupons_face_pre.setTextColor(getResources().getColor(R.color.color_014680));
                tv_coupons_face_pre2.setTextColor(getResources().getColor(R.color.color_014680));
            } else {
                RoundedCorners roundedCorners = new RoundedCorners(6);
                RoundedCorners roundedCorners2 = new RoundedCorners(6);
                RequestOptions options = RequestOptions.bitmapTransform(roundedCorners);
                RequestOptions options2 = RequestOptions.bitmapTransform(roundedCorners2);
                Glide.with(getActivity()).load(R.mipmap.bg_coupon_def).apply(options).into(iv_coupons_over);
                Glide.with(getActivity()).load(R.mipmap.bg_coupon_def).apply(options2).into(iv_coupons_over2);

                tv_coupons_face.setTextColor(getResources().getColor(R.color.color_ed220b));
                tv_coupons_face2.setTextColor(getResources().getColor(R.color.color_ed220b));
                tv_coupons_rule.setTextColor(getResources().getColor(R.color.color_ed220b));
                tv_coupons_rule2.setTextColor(getResources().getColor(R.color.color_ed220b));
                tv_coupons_face_pre.setTextColor(getResources().getColor(R.color.color_ed220b));
                tv_coupons_face_pre2.setTextColor(getResources().getColor(R.color.color_ed220b));
            }
        }
    }


    /**
     * 获取我的优惠券详情接口
     */
//    private void getMyCouponsDetail() {
//        Map<String, Object> map = new HashMap<>();
//        map.put("myCouponType", mCouponType);
//        map.put("couponCode", mCouponBean.getCouponCode());
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .myCouponDetail(map)
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribeOn(Schedulers.io())
//                .subscribe(resultBean -> {
//                    setMyCouponExtraInfo(resultBean);
//
//                    MyCouponDetailBean.DataBean dataBean = resultBean.getData();
//                    if (!TextUtils.isEmpty(dataBean.getStoreNames())) {
//                        tvCouponsUse.setText(updateContent(dataBean.getStoreNames()));
//                    }
//                    if (!TextUtils.isEmpty(dataBean.getThemeDesc())) {
//                        tvCouponsRule.setText(dataBean.getThemeDesc());
//                    }
//
//                    String storeNames = dataBean.getStoreNames();
//                    if (!TextUtils.isEmpty(storeNames) && storeNames.split("、").length == 1) {
//                        ((TextView) findViewById(R.id.tv_coupons_bounds)).setText(storeNames);
//                    } else {
//                        ((TextView) findViewById(R.id.tv_coupons_bounds)).setText("限部分店铺可用");
//                    }
//                    if (TextUtils.isEmpty(dataBean.getCouponThreshold())) {//
//                        findViewById(R.id.tv_coupons_num_des).setVisibility(View.GONE);
//                    } else {
//                        findViewById(R.id.tv_coupons_num_des).setVisibility(View.VISIBLE);
//                        if ("满0.00元可用".equals(dataBean.getCouponThreshold())) {
//                            ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setText("无门槛");
//                        } else {
//                            ((TextView) llRoot.findViewById(R.id.tv_coupons_num_des)).setText(dataBean.getCouponThreshold());
//                        }
//                    }
//                }, throwable -> {
//                    hideLoading();
//                });
//    }
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_my_coupons_detail2;
    }

    @OnClick(R.id.iv_goback)
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }


    /**
     * 使用时间：大于72小时显示为“yy.mm.dd-yy.mm.dd”；
     * 小于等于72小时且大于48小时显示为“yy.mm.dd到期”；
     * 小于等于48小时且大于24小时显示为“明天到期”；
     * 小于24小时显示为“仅剩hh:mm:ss”
     */
    private String formatData(MyCouponDetail2Bean.DataDTO item) {
        Calendar now = Calendar.getInstance();
        Calendar end = Calendar.getInstance();
        if (StringUtil.isEmpty(item.getStartTime()) || StringUtil.isEmpty(item.getEndTime())) {
            return "";
        }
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

    private boolean isEffective(MyCouponDetail2Bean.DataDTO item) {
        Calendar now = Calendar.getInstance();
        Calendar start = Calendar.getInstance();
        if (StringUtil.isEmpty(item.getStartTime())) {
            return false;
        }
        start.setTime(DateUtil.parseTime(item.getStartTime(), "yyyy-MM-dd HH:mm:ss"));
        if (now.before(start)) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.lila_shiyongmendian:
                if (item.getStoreList() == null || item.getStoreList().size() == 0) {
                    showToast("没有适用门店");
                    break;
                }
                startCouponStoreListFragment();
                break;
        }
    }

    private void startCouponStoreListFragment() {
        start(MyCouponUseStoreListFragment.getInstance(GsonUtils.toJson(item)));
    }
}
