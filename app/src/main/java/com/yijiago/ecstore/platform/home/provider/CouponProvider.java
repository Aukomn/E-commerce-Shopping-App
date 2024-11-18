package com.yijiago.ecstore.platform.home.provider;


import android.graphics.Color;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.CmsCouponBean;
import com.yijiago.ecstore.platform.home.bean.CouponColorBean;
import com.yijiago.ecstore.platform.home.bean.CouponTitleColorBean;
import com.yijiago.ecstore.platform.home.bean.ImmediatelyColorBean;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.TemplateVariableBean;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.WidgetsSkipHelper;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;


//首页挂件-优惠券
public class CouponProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    //券面颜色,背景
    CouponColorBean couponColor;
    //立即领取颜色,背景
    ImmediatelyColorBean immediatelyColor;

    public CouponProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_COUPON;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_coupon;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        final TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        /*//标题字体颜色,背景
        CouponTitleColorBean couponTitleColor = templateVariableBean.getTitleColor();
        couponColor = templateVariableBean.getCouponColor();
        immediatelyColor = templateVariableBean.getImmediatelyColor();

        if (!StringUtil.isEmpty(templateVariableBean.getLinkTitle())) {
            helper.setText(R.id.tv_section_more, templateVariableBean.getLinkTitle() + ">")
                    .setTextColor(R.id.tv_section_more, Color.parseColor(couponTitleColor.getCouponFontColor()));
        }

        try {
            helper.setGone(R.id.ly_coupon_title,templateVariableBean.getShowTitle());

            if(StringUtil.isEmpty(templateVariableBean.getIcon())){
                helper.setGone(R.id.iv_section_ahead,false);
            }else {
                helper.loadImage(R.id.iv_section_ahead, mContext, templateVariableBean.getIcon())
                        .setGone(R.id.iv_section_ahead,true);
            }
            helper.setText(R.id.tv_section_name, templateVariableBean.getTitle())
                    .setTextColor(R.id.tv_section_name, Color.parseColor(couponTitleColor.getCouponFontColor()))
                    .setBackgroundColor(R.id.ly_item, Color.parseColor(couponTitleColor.getCouponBgColor()))
                    .setOnClickListener(R.id.tv_section_more, v -> {
                        WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                        widgetsSkipHelper.skipFragment(templateVariableBean.getLink());
                    });
        } catch (Exception e) {
            e.printStackTrace();
        }*/

        getCoupons(couponColor, immediatelyColor, templateVariableBean.getDisplayType(), module.getId(), helper);
    }

    private void getCoupons(CouponColorBean couponColor, ImmediatelyColorBean immediatelyColor, int displayType, long id, BaseViewHolderExt helper) {
        RetrofitClient.getInstance().getNewApiService()
                .cmsModuleRef(id, 1, 10)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    setCoupons(couponColor, immediatelyColor, result.getData().getListObj(), displayType, helper);

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void setCoupons(CouponColorBean couponColor, ImmediatelyColorBean immediatelyColor, List<CmsCouponBean.ListObj> couponList, int displayType, BaseViewHolderExt helper) {

        RecyclerView recyclerView = helper.getView(R.id.rv_recommendation_goods);

        final BaseQuickAdapter threeAdapter = new BaseQuickAdapter<CmsCouponBean.ListObj, BaseViewHolderExt>(
                R.layout.provider_widgets_coupon_three, couponList) {
            @Override
            protected void convert(@NonNull BaseViewHolderExt helper, CmsCouponBean.ListObj item) {
                try {
                    helper.setTextColor(R.id.get_coupon, Color.parseColor(immediatelyColor.getImmediatelyFontColor()));
                    StateButton get_coupon = helper.getView(R.id.get_coupon);
                    get_coupon.setNormalBackgroundColor(Color.parseColor(immediatelyColor.getImmediatelyBgColor()));
                    ImageView coupon_bg = helper.getView(R.id.coupon_bg);
                    coupon_bg.setColorFilter(Color.parseColor(couponColor.getCouponBgColor()));

                    helper.setTextColor(R.id.coupon_amount, Color.parseColor(couponColor.getCouponFontColor()))
                            .setTextColor(R.id.use_rule_desc_money, Color.parseColor(couponColor.getCouponFontColor()));

                    if (item.getReceiveStatus() == 1) {
                        helper.setText(R.id.get_coupon, "立即领取");
                        helper.setGone(R.id.collected_bg, false);
                    } else if (item.getReceiveStatus() >= 2) {
                        helper.setText(R.id.get_coupon, "已领完");
                        helper.setGone(R.id.collected_bg, true);
                    }/*else if(item.getReceiveStatus() >= 3){
                    helper.setText(R.id.get_coupon,"去使用");
                }*/

                    helper.setText(R.id.coupon_amount, getFormatAmount(item.getCouponAmount() + ""))
                            .setText(R.id.use_rule_desc_money, item.getUseRuleDesc())
                            .setOnClickListener(R.id.get_coupon, v -> {
                                getCouponIfLogin(item);
                            });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };

        final BaseQuickAdapter oneAdapter = new BaseQuickAdapter<CmsCouponBean.ListObj, BaseViewHolderExt>(
                R.layout.provider_widgets_coupon_one, couponList) {
            @Override
            protected void convert(@NonNull BaseViewHolderExt helper, CmsCouponBean.ListObj item) {

                try {
                    helper.setTextColor(R.id.get_coupon, Color.parseColor(immediatelyColor.getImmediatelyFontColor()));
                    StateButton get_coupon = helper.getView(R.id.get_coupon);
                    get_coupon.setNormalBackgroundColor(Color.parseColor(immediatelyColor.getImmediatelyBgColor()));
                    ImageView coupon_bg = helper.getView(R.id.coupon_bg);
                    coupon_bg.setColorFilter(Color.parseColor(couponColor.getCouponBgColor()));

                    helper.setTextColor(R.id.coupon_amount, Color.parseColor(couponColor.getCouponFontColor()))
                            .setTextColor(R.id.use_rule_desc_money, Color.parseColor(couponColor.getCouponFontColor()))
                            .setTextColor(R.id.title, Color.parseColor(couponColor.getCouponFontColor()));

                    if (item.getReceiveStatus() == 1) {
                        helper.setText(R.id.get_coupon, "立即领取");
                    } else if (item.getReceiveStatus() >= 2) {
                        helper.setText(R.id.get_coupon, "已领完");
                    }/*else if(item.getReceiveStatus() >= 3){
                    helper.setText(R.id.get_coupon,"去使用");
                }*/

                    helper.setText(R.id.coupon_amount, getFormatAmount(item.getCouponAmount() + ""))
                            .setText(R.id.use_rule_desc_money, item.getUseRuleDesc())
                            .setText(R.id.title, item.getThemeTitle())
                            .setOnClickListener(R.id.get_coupon, v -> {
                                getCouponIfLogin(item);
                            });
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        };

        if (displayType == 1) {
            if (recyclerView.getItemDecorationCount() == 0) {
                // recyclerview 回收导致重复添加 ItemDecoration
                recyclerView.addItemDecoration(new HorizontalDividerItemDecoration.Builder(mContext)
                        .sizeResId(R.dimen.dp_8)
                        .colorResId(R.color.color_transparent)
                        .build());
            }
            recyclerView.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.VERTICAL,
                    false));
            recyclerView.setAdapter(oneAdapter);
        } else {
            recyclerView.setLayoutManager(new GridLayoutManager(mContext, 3));
            recyclerView.setAdapter(threeAdapter);
        }

    }

    public void getCouponIfLogin(CmsCouponBean.ListObj item){
        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
            getCoupon(item);
        });
    }

    public void getCoupon(CmsCouponBean.ListObj item) {
        Map<String, Object> options = new HashMap<>();
        options.put("couponThemeId", item.getRsCode());

        RetrofitClient.getInstance()
                .getNewApiService()
                .receiveCoupon(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccessful()) {
                        mFragment.showToast("领取成功");
                    } else {
                        mFragment.showToast(result.getMessage());
                    }

                }, throwable -> {
                });
    }

    //金额富文本
    public CharSequence getFormatAmount(String amount) {
        SpannableStringBuilder builder = new SpannableStringBuilder("￥" + amount);
        RelativeSizeSpan span = new RelativeSizeSpan(0.7f);
        builder.setSpan(span, 0, 1, Spanned.SPAN_EXCLUSIVE_INCLUSIVE);
        return builder;
    }

}