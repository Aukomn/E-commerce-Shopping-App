package com.yijiago.ecstore.group.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcel;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.gyf.immersionbar.ImmersionBar;
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.group.bean.GroupAchievementBean;
import com.yijiago.ecstore.group.bean.WithdrawalAmountBean;
import com.yijiago.ecstore.platform.home.bean.Link;
import com.yijiago.ecstore.platform.home.bean.NavigationBean;
import com.yijiago.ecstore.platform.home.provider.FuncBannerProvider;
import com.yijiago.ecstore.platform.usercenter.adapters.UserCenterTeamToolsNavItemAdapter;
import com.yijiago.ecstore.platform.usercenter.bean.PartnerDataBean;
import com.yijiago.ecstore.platform.usercenter.bean.PartnerUserDataBean;
import com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting.OpenPartnersFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting.OpenPartnersProcessFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting.PartnerHeadListFragment;
import com.yijiago.ecstore.platform.usercenter.model.ServiceNavItem;
import com.yijiago.ecstore.popup.CalendarFilterPopup;
import com.yijiago.ecstore.popup.DeliveryTimePopup;
import com.yijiago.ecstore.popup.DescriptionPopup;
import com.yijiago.ecstore.popup.RefundPopup;
import com.yijiago.ecstore.qrcode.fragment.QRCodeScanFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.ColorUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.utils.WidgetsSkipHelper;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.indicator.RoundLinesIndicator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class PartnerHomePageNewFragment extends BaseFragment {

    private static final String EXTRA_PARTNER_ID = "promotionIds";

    public static PartnerHomePageNewFragment newInstance(String partnerId) {
        PartnerHomePageNewFragment fragment = new PartnerHomePageNewFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_PARTNER_ID, partnerId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @BindView(R.id.ly_tab_bar_partner)
    CommonTabLayout ly_tab_bar_partner;

    @BindView(R.id.ly_tab_bar_user_data)
    CommonTabLayout ly_tab_bar_user_data;

    @BindView(R.id.ly_navigator_function)
    Banner ly_navigator_function;

    @BindView(R.id.amount_num_partner)
    TextView amount_num_partner;

    @BindView(R.id.tv_title_amount_num)
    TextView tv_title_amount_num;

    @BindView(R.id.tv_title_settled_num_partner)
    TextView tv_title_settled_num_partner;

    @BindView(R.id.tv_title_the_moon_estimate)
    TextView tv_title_the_moon_estimate;

    @BindView(R.id.the_moon_estimate_num_partner)
    TextView the_moon_estimate_num_partner;

    @BindView(R.id.settled_num_partner)
    TextView settled_num_partner;

    @BindView(R.id.tv_transaction_amount_partner)
    TextView tv_transaction_amount_partner;

    @BindView(R.id.tv_new_data_commission_partner)
    TextView tv_new_data_commission_partner;

    @BindView(R.id.tv_orders_num_partner)
    TextView tv_orders_num_partner;

    @BindView(R.id.tv_people_num_partner)
    TextView tv_people_num_partner;

    @BindView(R.id.tv_team_leaders_num)
    TextView tv_team_leaders_num;

    @BindView(R.id.tv_invite_num)
    TextView tv_invite_num;

    @BindView(R.id.tv_enrollment)
    TextView tv_enrollment;

    @BindView(R.id.tv_conversion_rate)
    TextView tv_conversion_rate;

    @BindView(R.id.tv_sales_amount)
    TextView tv_sales_amount;

    @BindView(R.id.tv_orders_partner)
    TextView tv_orders_partner;

    @BindView(R.id.tv_new_data_sales_amount)
    TextView tv_new_data_sales_amount;

    @BindView(R.id.tv_new_add_team_num)
    TextView tv_new_add_team_num;

    @BindView(R.id.ll_compare_transaction_partner)
    LinearLayout ll_compare_transaction_partner;

    @BindView(R.id.ll_new_data_compare_commission_team)
    LinearLayout ll_new_data_compare_commission_team;

    @BindView(R.id.ll_compare_orders_partner)
    LinearLayout ll_compare_orders_partner;

    @BindView(R.id.ll_compare_people_partner)
    LinearLayout ll_compare_people_partner;

    @BindView(R.id.ll_compare_team_leaders_num)
    LinearLayout ll_compare_team_leaders_num;

    @BindView(R.id.ll_invite_num)
    LinearLayout ll_invite_num;

    @BindView(R.id.ll_enrollment)
    LinearLayout ll_enrollment;

    @BindView(R.id.ll_conversion_rate)
    LinearLayout ll_conversion_rate;

    @BindView(R.id.ll_compare_sales_amount)
    LinearLayout ll_compare_sales_amount;

    @BindView(R.id.ll_compare_orders_team)
    LinearLayout ll_compare_orders_team;

    @BindView(R.id.ll_compare_new_data_sales_amount)
    LinearLayout ll_compare_new_data_sales_amount;

    @BindView(R.id.ll_compare_new_add_team)
    LinearLayout ll_compare_new_add_team;

    @BindView(R.id.ll_amount_bg_partner)
    LinearLayout ll_amount_bg_partner;

    @BindView(R.id.ll_orders_bg_partner)
    LinearLayout ll_orders_bg_partner;

    @BindView(R.id.ll_people_bg_partner)
    LinearLayout ll_people_bg_partner;

    @BindView(R.id.ll_team_leaders_num)
    LinearLayout ll_team_leaders_num;

    @BindView(R.id.ll_new_add_team)
    LinearLayout ll_new_add_team;

    @BindView(R.id.ll_new_sales_amount)
    LinearLayout ll_new_sales_amount;

    @BindView(R.id.ll_invite_bg)
    LinearLayout ll_invite_bg;

    @BindView(R.id.ll_enrollment_bg)
    LinearLayout ll_enrollment_bg;

    @BindView(R.id.ll_conversion_rate_bg)
    LinearLayout ll_conversion_rate_bg;

    @BindView(R.id.ll_sales_amount_bg)
    LinearLayout ll_sales_amount_bg;

    @BindView(R.id.ll_orders_bg_team)
    LinearLayout ll_orders_bg_team;

    @BindView(R.id.tv_switch_partners_data)
    TextView tv_switch_partners_data;

    @BindView(R.id.tv_switch_that_person)
    TextView tv_switch_that_person;

    @BindView(R.id.iv_transaction_amount_partner)
    ImageView iv_transaction_amount_partner;

    @BindView(R.id.iv_orders_num_partner)
    ImageView iv_orders_num_partner;

    @BindView(R.id.iv_people_num_partner)
    ImageView iv_people_num_partner;

    @BindView(R.id.iv_new_data_commission_partner)
    ImageView iv_new_data_commission_partner;

    @BindView(R.id.iv_team_leaders_num)
    ImageView iv_team_leaders_num;

    @BindView(R.id.iv_invite_num)
    ImageView iv_invite_num;

    @BindView(R.id.iv_enrollment)
    ImageView iv_enrollment;

    @BindView(R.id.iv_conversion_rate)
    ImageView iv_conversion_rate;

    @BindView(R.id.iv_sales_amount)
    ImageView iv_sales_amount;

    @BindView(R.id.iv_orders_partner)
    ImageView iv_orders_partner;

    @BindView(R.id.iv_new_add_team_leaders_num)
    ImageView iv_new_add_team_leaders_num;

    @BindView(R.id.iv_new_data_sales_amount)
    ImageView iv_new_data_sales_amount;

    @BindView(R.id.tv_transaction_amount_yoy_partner)
    TextView tv_transaction_amount_yoy_partner;

    @BindView(R.id.tv_orders_num_yoy_partner)
    TextView tv_orders_num_yoy_partner;

    @BindView(R.id.tv_people_num_yoy_partner)
    TextView tv_people_num_yoy_partner;

    @BindView(R.id.tv_new_data_commission_yoy_partner)
    TextView tv_new_data_commission_yoy_partner;

    @BindView(R.id.tv_team_leaders_num_yoy)
    TextView tv_team_leaders_num_yoy;

    @BindView(R.id.tv_invite_num_yoy)
    TextView tv_invite_num_yoy;

    @BindView(R.id.tv_enrollment_yoy)
    TextView tv_enrollment_yoy;

    @BindView(R.id.tv_conversion_rate_yoy)
    TextView tv_conversion_rate_yoy;

    @BindView(R.id.tv_sales_amount_yoy)
    TextView tv_sales_amount_yoy;
    @BindView(R.id.tv_orders_yoy_partner)
    TextView tv_orders_yoy_partner;

    @BindView(R.id.tv_new_add_team_num_yoy)
    TextView tv_new_add_team_num_yoy;

    @BindView(R.id.tv_new_data_sales_amount_yoy)
    TextView tv_new_data_sales_amount_yoy;

    @BindView(R.id.ll_affiliated_data)
    LinearLayout ll_affiliated_data;

    @BindView(R.id.ll_partner_detail)
    LinearLayout ll_partner_detail;

    @BindView(R.id.partner_commission_num)
    TextView partner_commission_num;

    @BindView(R.id.team_leader_commission)
    TextView team_leader_commission;

    @BindView(R.id.ll_amount_num_partner)
    LinearLayout ll_amount_num_partner;

    @BindView(R.id.ll_settled_num_partner)
    LinearLayout ll_settled_num_partner;

    @BindView(R.id.ll_the_moon_estimate_num_partner)
    LinearLayout ll_the_moon_estimate_num_partner;

    @BindView(R.id.rl_amount_num_partner)
    RelativeLayout rl_amount_num_partner;

    @BindView(R.id.rl_settled_num_partner)
    RelativeLayout rl_settled_num_partner;

    @BindView(R.id.rl_the_moon_estimate_num_partner)
    RelativeLayout rl_the_moon_estimate_num_partner;

    @BindView(R.id.iv_title_settled_illustrate)
    ImageView iv_title_settled_illustrate;

    @BindView(R.id.iv_title_amount_num_illustrate)
    ImageView iv_title_amount_num_illustrate;

    @BindView(R.id.iv_the_moon_illustrate)
    ImageView iv_the_moon_illustrate;

    @BindView(R.id.ll_ll_personal)
    LinearLayout ll_ll_personal;

    @BindView(R.id.ll_ll_team)
    LinearLayout ll_ll_team;

    @BindView(R.id.hs_commission)
    HorizontalScrollView hs_commission;

    @BindView(R.id.ll_ll_new_data)
    LinearLayout ll_ll_new_data;

    @BindView(R.id.ll_ll_person_new_data)
    LinearLayout ll_ll_person_new_data;

    @BindView(R.id.ll_person_new_data)
    LinearLayout ll_person_new_data;

    //团长工具导航
    List<ServiceNavItem> TeamToolsNavList = new ArrayList<>();
    UserCenterTeamToolsNavItemAdapter teamToolsNavItemAdapter;

    String partnerId;

    //可提现金额
    String canCashOutAmount;

    boolean isSwitchPartners;
    boolean isSwitchTeam = true;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f6f7fb)
                .init();
        getCommissionAccount();
    }

    @OnClick({R.id.iv_goback, R.id.iv_title_enrollment_illustrate, R.id.iv_title_orders_partner_illustrate,
            R.id.rl_amount_num_partner, R.id.rl_settled_num_partner, R.id.rl_the_moon_estimate_num_partner,
            R.id.tv_switch_partners_data, R.id.tv_switch_that_person, R.id.ll_person_new_data, R.id.ll_new_add_team,
            R.id.ll_amount_bg_partner, R.id.ll_orders_bg_partner, R.id.ll_people_bg_partner, R.id.ll_new_sales_amount,
            R.id.ll_team_leaders_num, R.id.ll_sales_amount_bg, R.id.ll_orders_bg_team, R.id.partner_withdrawal_button,
            R.id.ll_invite_bg, R.id.ll_enrollment_bg, R.id.ll_conversion_rate_bg, R.id.partner_detail_button,
            R.id.iv_conversion_rate_description, R.id.iv_title_settled_illustrate, R.id.iv_the_moon_illustrate,
            R.id.iv_title_amount_num_illustrate, R.id.iv_title_team_num_illustrate, R.id.iv_title_sales_amount_illustrate,
            R.id.iv_title_orders_illustrate, R.id.iv_title_new_add_illustrate, R.id.iv_title_new_sales_illustrate,
            R.id.iv_title_person_new_data_illustrate, R.id.iv_title_amount_partner_illustrate, R.id.iv_title_invite_illustrate,
            R.id.iv_title_people_partner_illustrate})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.ll_invite_bg:
                ll_invite_bg.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                ll_enrollment_bg.setBackgroundResource(R.drawable.bg_ffffff);
                ll_conversion_rate_bg.setBackgroundResource(R.drawable.bg_ffffff);
                break;
            case R.id.ll_enrollment_bg:
                ll_invite_bg.setBackgroundResource(R.drawable.bg_ffffff);
                ll_enrollment_bg.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                ll_conversion_rate_bg.setBackgroundResource(R.drawable.bg_ffffff);
                break;
            case R.id.ll_conversion_rate_bg:
                ll_invite_bg.setBackgroundResource(R.drawable.bg_ffffff);
                ll_enrollment_bg.setBackgroundResource(R.drawable.bg_ffffff);
                ll_conversion_rate_bg.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                break;
            case R.id.ll_team_leaders_num:
                ll_team_leaders_num.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                ll_sales_amount_bg.setBackgroundResource(R.drawable.bg_ffffff);
                ll_orders_bg_team.setBackgroundResource(R.drawable.bg_ffffff);
                ll_new_add_team.setBackgroundResource(R.drawable.bg_ffffff);
                ll_new_sales_amount.setBackgroundResource(R.drawable.bg_ffffff);
                break;
            case R.id.ll_sales_amount_bg:
                ll_team_leaders_num.setBackgroundResource(R.drawable.bg_ffffff);
                ll_sales_amount_bg.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                ll_orders_bg_team.setBackgroundResource(R.drawable.bg_ffffff);
                ll_new_add_team.setBackgroundResource(R.drawable.bg_ffffff);
                ll_new_sales_amount.setBackgroundResource(R.drawable.bg_ffffff);
                break;
            case R.id.ll_orders_bg_team:
                ll_team_leaders_num.setBackgroundResource(R.drawable.bg_ffffff);
                ll_sales_amount_bg.setBackgroundResource(R.drawable.bg_ffffff);
                ll_orders_bg_team.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                ll_new_add_team.setBackgroundResource(R.drawable.bg_ffffff);
                ll_new_sales_amount.setBackgroundResource(R.drawable.bg_ffffff);
                break;
            case R.id.ll_new_add_team:
                ll_team_leaders_num.setBackgroundResource(R.drawable.bg_ffffff);
                ll_sales_amount_bg.setBackgroundResource(R.drawable.bg_ffffff);
                ll_orders_bg_team.setBackgroundResource(R.drawable.bg_ffffff);
                ll_new_add_team.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                ll_new_sales_amount.setBackgroundResource(R.drawable.bg_ffffff);
                break;
            case R.id.ll_new_sales_amount:
                ll_team_leaders_num.setBackgroundResource(R.drawable.bg_ffffff);
                ll_sales_amount_bg.setBackgroundResource(R.drawable.bg_ffffff);
                ll_orders_bg_team.setBackgroundResource(R.drawable.bg_ffffff);
                ll_new_add_team.setBackgroundResource(R.drawable.bg_ffffff);
                ll_new_sales_amount.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                break;
            case R.id.ll_amount_bg_partner:
                ll_amount_bg_partner.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                ll_orders_bg_partner.setBackgroundResource(R.drawable.bg_ffffff);
                ll_people_bg_partner.setBackgroundResource(R.drawable.bg_ffffff);
                ll_person_new_data.setBackgroundResource(R.drawable.bg_ffffff);
                break;
            case R.id.ll_orders_bg_partner:
                ll_amount_bg_partner.setBackgroundResource(R.drawable.bg_ffffff);
                ll_orders_bg_partner.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                ll_people_bg_partner.setBackgroundResource(R.drawable.bg_ffffff);
                ll_person_new_data.setBackgroundResource(R.drawable.bg_ffffff);
                break;
            case R.id.ll_people_bg_partner:
                ll_amount_bg_partner.setBackgroundResource(R.drawable.bg_ffffff);
                ll_orders_bg_partner.setBackgroundResource(R.drawable.bg_ffffff);
                ll_people_bg_partner.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                ll_person_new_data.setBackgroundResource(R.drawable.bg_ffffff);
                break;
            case R.id.ll_person_new_data:
                ll_amount_bg_partner.setBackgroundResource(R.drawable.bg_ffffff);
                ll_orders_bg_partner.setBackgroundResource(R.drawable.bg_ffffff);
                ll_people_bg_partner.setBackgroundResource(R.drawable.bg_ffffff);
                ll_person_new_data.setBackgroundResource(R.drawable.bg_2c68ff_r5);
                break;
            case R.id.partner_withdrawal_button://提现
                if (Double.parseDouble(canCashOutAmount) == 0) {
                    ToastUtil.alertCenter(getContext(), "当前没有可提现金额");
                    return;
                }
                start(WithdrawCashFragment.newInstance(canCashOutAmount));
                break;
            case R.id.tv_switch_partners_data:
                isSwitchTeam = true;
                ly_tab_bar_partner.setCurrentTab(0);
                getPartnerResultSec(0, true);
                tv_switch_partners_data.setBackgroundResource(R.drawable.shape_4270ff_bg);
                tv_switch_partners_data.setTextColor(Color.parseColor("#ffffff"));
                tv_switch_that_person.setBackgroundResource(R.drawable.bg_f5f8ff_r17);
                tv_switch_that_person.setTextColor(Color.parseColor("#222222"));
                ll_ll_personal.setVisibility(View.GONE);
                ll_ll_team.setVisibility(View.VISIBLE);
                ll_ll_new_data.setVisibility(View.VISIBLE);
                ll_ll_person_new_data.setVisibility(View.GONE);
                break;
            case R.id.tv_switch_that_person:
                isSwitchTeam = false;
                ly_tab_bar_partner.setCurrentTab(0);
                getCaptainResult(0, true);
                tv_switch_partners_data.setBackgroundResource(R.drawable.bg_f5f8ff_r17);
                tv_switch_partners_data.setTextColor(Color.parseColor("#222222"));
                tv_switch_that_person.setBackgroundResource(R.drawable.shape_4270ff_bg);
                tv_switch_that_person.setTextColor(Color.parseColor("#ffffff"));
                ll_ll_personal.setVisibility(View.VISIBLE);
                ll_ll_team.setVisibility(View.GONE);
                ll_ll_new_data.setVisibility(View.GONE);
                ll_ll_person_new_data.setVisibility(View.VISIBLE);
                break;
            case R.id.partner_detail_button:
                start(new WithdrawalDetails());
                break;
            case R.id.rl_amount_num_partner:
                hs_commission.scrollTo(0,0);
                ll_affiliated_data.setVisibility(View.GONE);
                ll_partner_detail.setVisibility(View.VISIBLE);
                rl_amount_num_partner.setBackgroundResource(R.mipmap.commission_selection_icon);
                ll_amount_num_partner.setBackgroundResource(R.color.transparent);
                rl_settled_num_partner.setBackgroundResource(R.drawable.bg_ffffff_r12);
                ll_settled_num_partner.setBackgroundResource(R.drawable.bg_f2f2f2_r4);
                rl_the_moon_estimate_num_partner.setBackgroundResource(R.drawable.bg_ffffff_r12);
                ll_the_moon_estimate_num_partner.setBackgroundResource(R.drawable.bg_f2f2f2_r4);
                tv_title_amount_num.setTextColor(Color.parseColor("#ffffff"));
                amount_num_partner.setTextColor(Color.parseColor("#ffffff"));
                tv_title_settled_num_partner.setTextColor(Color.parseColor("#858585"));
                settled_num_partner.setTextColor(Color.parseColor("#858585"));
                tv_title_the_moon_estimate.setTextColor(Color.parseColor("#858585"));
                the_moon_estimate_num_partner.setTextColor(Color.parseColor("#858585"));
                iv_title_settled_illustrate.setImageResource(R.mipmap.partner_description_black_icon);
                iv_the_moon_illustrate.setImageResource(R.mipmap.partner_description_black_icon);
                iv_title_amount_num_illustrate.setImageResource(R.mipmap.partner_description_icon);
                break;
            case R.id.rl_settled_num_partner:
                ll_affiliated_data.setVisibility(View.VISIBLE);
                ll_partner_detail.setVisibility(View.GONE);
                partner_commission_num.setText(settlementPartnerEstimateCommission+"");
                team_leader_commission.setText(settlementCaptainEstimateCommission+"");
                rl_settled_num_partner.setBackgroundResource(R.mipmap.commission_selection_icon);
                ll_settled_num_partner.setBackgroundResource(R.color.transparent);
                rl_amount_num_partner.setBackgroundResource(R.drawable.bg_ffffff_r12);
                ll_amount_num_partner.setBackgroundResource(R.drawable.bg_f2f2f2_r4);
                rl_the_moon_estimate_num_partner.setBackgroundResource(R.drawable.bg_ffffff_r12);
                ll_the_moon_estimate_num_partner.setBackgroundResource(R.drawable.bg_f2f2f2_r4);
                tv_title_settled_num_partner.setTextColor(Color.parseColor("#ffffff"));
                settled_num_partner.setTextColor(Color.parseColor("#ffffff"));
                tv_title_amount_num.setTextColor(Color.parseColor("#858585"));
                amount_num_partner.setTextColor(Color.parseColor("#858585"));
                tv_title_the_moon_estimate.setTextColor(Color.parseColor("#858585"));
                the_moon_estimate_num_partner.setTextColor(Color.parseColor("#858585"));
                iv_title_settled_illustrate.setImageResource(R.mipmap.partner_description_icon);
                iv_the_moon_illustrate.setImageResource(R.mipmap.partner_description_black_icon);
                iv_title_amount_num_illustrate.setImageResource(R.mipmap.partner_description_black_icon);
                break;
            case R.id.rl_the_moon_estimate_num_partner:
                hs_commission.scrollTo(1000,0);
                ll_affiliated_data.setVisibility(View.VISIBLE);
                ll_partner_detail.setVisibility(View.GONE);
                partner_commission_num.setText(estimatePartnerEstimateCommission+"");
                team_leader_commission.setText(estimateCaptainEstimateCommission+"");
                rl_the_moon_estimate_num_partner.setBackgroundResource(R.mipmap.commission_selection_icon);
                ll_the_moon_estimate_num_partner.setBackgroundResource(R.color.transparent);
                rl_amount_num_partner.setBackgroundResource(R.drawable.bg_ffffff_r12);
                ll_amount_num_partner.setBackgroundResource(R.drawable.bg_f2f2f2_r4);
                rl_settled_num_partner.setBackgroundResource(R.drawable.bg_ffffff_r12);
                ll_settled_num_partner.setBackgroundResource(R.drawable.bg_f2f2f2_r4);
                tv_title_the_moon_estimate.setTextColor(Color.parseColor("#ffffff"));
                the_moon_estimate_num_partner.setTextColor(Color.parseColor("#ffffff"));
                tv_title_amount_num.setTextColor(Color.parseColor("#858585"));
                amount_num_partner.setTextColor(Color.parseColor("#858585"));
                tv_title_settled_num_partner.setTextColor(Color.parseColor("#858585"));
                settled_num_partner.setTextColor(Color.parseColor("#858585"));
                iv_title_settled_illustrate.setImageResource(R.mipmap.partner_description_black_icon);
                iv_the_moon_illustrate.setImageResource(R.mipmap.partner_description_icon);
                iv_title_amount_num_illustrate.setImageResource(R.mipmap.partner_description_black_icon);
                break;
            case R.id.iv_conversion_rate_description:
                new DescriptionPopup(getContext())
                        .setTitle("转化率")
                        .setContent("即邀请转化率，计算方式为：注册人数/邀请次数，例如：邀请次数为100，注册人数为50，邀请转化率等于50%。")
                        .showPopupWindow();
                break;
            case R.id.iv_title_settled_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("待结算佣金")
                        .setContent("指的是已完结订单的所得佣金。")
                        .showPopupWindow();
                break;
            case R.id.iv_the_moon_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("当月预估佣金")
                        .setContent("指的是近30天已支付且未完结订单的所得佣金,若有售后则会扣除相应的金额。")
                        .showPopupWindow();
                break;
            case R.id.iv_title_amount_num_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("可提现佣金")
                        .setContent("指的是已经结算的佣金，可提现至银行卡。")
                        .showPopupWindow();
                break;
            case R.id.iv_title_team_num_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("团长总数")
                        .setContent("指的是合伙人的下属团长总数。")
                        .showPopupWindow();
                break;
            case R.id.iv_title_sales_amount_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("销售额")
                        .setContent("指的是合伙人下属团长的销售总额。")
                        .showPopupWindow();
                break;
            case R.id.iv_title_orders_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("订单数")
                        .setContent("指的是合伙人下属团长的销售订单总数。")
                        .showPopupWindow();
                break;
            case R.id.iv_title_new_add_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("新增团长数")
                        .setContent("指的是合伙人下属团长的新增团长数。")
                        .showPopupWindow();
                break;
            case R.id.iv_title_new_sales_illustrate:
            case R.id.iv_title_person_new_data_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("预估佣金")
                        .setContent("已支付未完成订单产生的佣金总额，若有售后则会扣除相应的金额。")
                        .showPopupWindow();
                break;
            case R.id.iv_title_amount_partner_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("成交金额")
                        .setContent("合伙人与下属团长的成交金额总和。")
                        .showPopupWindow();
                break;
            case R.id.iv_title_orders_partner_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("成交订单数")
                        .setContent("合伙人与下属团长的成交订单数总和。")
                        .showPopupWindow();
                break;
            case R.id.iv_title_people_partner_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("成交人数")
                        .setContent("合伙人与下属团长的成交人数总和。")
                        .showPopupWindow();
                break;
            case R.id.iv_title_invite_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("邀请次数")
                        .setContent("指的是合伙人将推广二维码分享出去，用户通过二维码扫码的次数。")
                        .showPopupWindow();
                break;
            case R.id.iv_title_enrollment_illustrate:
                new DescriptionPopup(getContext())
                        .setTitle("注册人数")
                        .setContent("指的是合伙人分享推广二维码后邀请新用户成功注册的总数。")
                        .showPopupWindow();
                break;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.partner_page_new;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        partnerId = getArguments().getString(EXTRA_PARTNER_ID);

        initChiefAchievement();
        getCheckCaptain();
        ly_tab_bar_partner.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                switch (position) {
                    case 0:
                        if(isSwitchTeam){
                            getPartnerResultSec(0, true);
                        } else {
                            getCaptainResult(0, true);
                        }
                        break;
                    case 1:
                        if(isSwitchTeam){
                            getPartnerResultSec(1, false);
                        } else {
                            getCaptainResult(1, false);
                        }
                        break;
                    case 2:
                        if(isSwitchTeam){
                            getPartnerResultSec(4, false);
                        } else {
                            getCaptainResult(4, false);
                        }
                        break;
                    case 3:
                        if(isSwitchTeam){
                            getPartnerResultSec(5, false);
                        } else {
                            getCaptainResult(5, false);
                        }
                        break;
                }
            }
        });
        ly_tab_bar_user_data.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                switch (position) {
                    case 0:
                        sharePosterRecode(0, true);
                        break;
                    case 1:
                        sharePosterRecode(1, false);
                        break;
                    case 2:
                        sharePosterRecode(4, false);
                        break;
                    case 3:
                        sharePosterRecode(5, false);
                        break;
                }
            }
        });
    }

    private void initChiefAchievement() {
        ly_tab_bar_partner.setTabData(getTabEntities());
        ly_tab_bar_user_data.setTabData(getTabEntities());
    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();

        tabEntityList.add(new TabEntity("今日"));
        tabEntityList.add(new TabEntity("昨日"));
        tabEntityList.add(new TabEntity("近7日"));
        tabEntityList.add(new TabEntity("近30日"));

        return tabEntityList;
    }

    String captainId;//团长id
    /**
     * 检查是否是团长
     */
    @SuppressLint("CheckResult")
    private void getCheckCaptain() {
        captainId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        String selfStationId = CacheUtil.getObject(getContext(), Constants.TUAN_ZHANG_ZITI_ID);
        getEstimateCommissionNew();
        //getCaptainResult(0, true);
        getWaitSettlementCommissionNew();
        getPartnerResultSec(0, true);
        sharePosterRecode(0, true);
        //团长工具初始化
        initTeamTools(selfStationId);
    }


    private void initTeamTools(String selfStationId) {
        TeamToolsNavList.clear();
        //TeamToolsNavList.add(new ServiceNavItem("佣金管理", R.mipmap.commission_management_new_icon));
        if (!TextUtils.isEmpty(selfStationId)) {
            TeamToolsNavList.add(new ServiceNavItem("收货管理", R.mipmap.receiving_management_new));
        }
        TeamToolsNavList.add(new ServiceNavItem("分销订单", R.mipmap.distribution_order_new_icon));
        TeamToolsNavList.add(new ServiceNavItem("我的客户", R.mipmap.my_clients_new_icon));
        TeamToolsNavList.add(new ServiceNavItem("销售排行", R.mipmap.group_sales_ranking_new_icon));
        TeamToolsNavList.add(new ServiceNavItem("推广二维码", R.mipmap.promotion_of_code_new));
        if (!TextUtils.isEmpty(selfStationId)) {
            TeamToolsNavList.add(new ServiceNavItem("自提管理", R.mipmap.self_management_new_icon));
            TeamToolsNavList.add(new ServiceNavItem("扫码核销", R.mipmap.code_scanning_verification_new_icon));
        }
        TeamToolsNavList.add(new ServiceNavItem("退还保证金", R.mipmap.refund_of_deposit_2_icon));
        if (!TextUtils.isEmpty(selfStationId)) {
            TeamToolsNavList.add(new ServiceNavItem("提货明细", R.mipmap.self_pickup_icon));
        }
        ArrayList<List<ServiceNavItem>> funcsList = new ArrayList<>();
        int pageCount = 1;
        if(TeamToolsNavList.size() < 9){
            pageCount = 1;
            List<ServiceNavItem> funcPagerList = TeamToolsNavList.subList(0, TeamToolsNavList.size());
            funcsList.add(funcPagerList);
        } else {
            pageCount = 2;
            List<ServiceNavItem> funcPagerList1 = TeamToolsNavList.subList(0, 8);
            funcsList.add(funcPagerList1);
            List<ServiceNavItem> funcPagerList2 = TeamToolsNavList.subList(8, TeamToolsNavList.size());
            funcsList.add(funcPagerList2);
        }
        ly_navigator_function.setIndicator(new RoundLinesIndicator(getContext()));
        ly_navigator_function.setAdapter(new NavigationPagerAdapter(funcsList, pageCount > 1, 4));
    }

    private void partnerApplyRefund() {
        Map<String, Object> options = new HashMap<>();
        options.put("id", partnerId);

        RetrofitClient.getInstance().getNewApiService()
                .partnerApplyRefund(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if("0".equals(result.getCode())){
                        if(result.getData() != null && result.getData().getStatusStr() != null){
                            showToast(result.getData().getStatusStr());
                        }
                        new RefundPopup(getContext(), this).setImg(R.mipmap.refund_successful_icon)
                                .setTitle("退还成功")
                                .setContent("您的保证金已原路退回， 请注意查收！")
                                .setRightText("我知道了")
                                .withRightClick(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        startWithPop(new PartnerHomePageFragment());
                                    }
                                })
                                .showPopupWindow();
                    } else {
                        new RefundPopup(getContext(), this).setImg(R.mipmap.refund_failed_icon)
                                .setTitle("退还失败")
                                .setTitleColor("#FF2942")
                                .setContentPhone(result.getMessage())
                                .setRightText("我知道了")
                                .withRightClick(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                    }
                                })
                                .showPopupWindow();
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void toSalesRanking() {
        String appId = "wx4145da3baa17d077"; // 填移动应用(App)的 AppId，非小程序的 AppID
        IWXAPI api = WXAPIFactory.createWXAPI(getContext(), appId);

        WXLaunchMiniProgram.Req req = new WXLaunchMiniProgram.Req();
        req.userName = Constant.isOnline() ? "gh_2bdd4e3d12f4" : "gh_328ab3fa25c1"; // 填小程序原始id
        req.path = "pages/main/pages/salesRank/index";                  ////拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
        req.miniprogramType = Constant.isOnline() ? WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE : WXLaunchMiniProgram.Req.MINIPROGRAM_TYPE_PREVIEW;
        /**
         * 如果是华为手机并且Android版本大于10.0以上,需要连续调用两次openWXApp方法,才可唤起小程序,
         * 这是华为Android10手机对微信的bug,或者说微信对华为Android的bug,
         * 我们只能暂时这样处理
         */
        if (isEMUI() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            api.openWXApp();
            api.openWXApp();
        }
        // 可选打开 开发版，体验版和正式版
        api.sendReq(req);
    }

    /**
     * 获取可提现金额
     */
    private void getCommissionAccount() {

        Map<String, Object> options = new HashMap<>();
        options.put("entityId", "");

        RetrofitClient.getInstance().getNewApiService()
                .getCommissionAccount(options)
                //.map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(withdrawalAmountBean -> {
                    hideLoading();
                    bindWithdrawalAmount(withdrawalAmountBean);

                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void bindWithdrawalAmount(WithdrawalAmountBean withdrawalAmountBean) {
        canCashOutAmount = withdrawalAmountBean.getData().getBalanceAmount() + "";
        amount_num_partner.setText(PriceUtils.zHuan2String2(canCashOutAmount));
    }

    double estimateCaptainEstimateCommission;
    double estimatePartnerEstimateCommission;
    /**
     * 合伙人中心预估佣金
     */
    private void getEstimateCommissionNew() {
        RetrofitClient.getInstance().getNewApiService()
                .getEstimateCommissionNew(partnerId)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if(result.getData() != null){
                        the_moon_estimate_num_partner.setText(PriceUtils.zHuan22(result.getData().getEstimateCommission()));
                        estimateCaptainEstimateCommission = result.getData().getCaptainEstimateCommission();
                        estimatePartnerEstimateCommission = result.getData().getPartnerEstimateCommission();
                    }
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    double settlementCaptainEstimateCommission;
    double settlementPartnerEstimateCommission;
    /**
     * 合伙人中心待结算佣金
     */
    private void getWaitSettlementCommissionNew() {
        RetrofitClient.getInstance().getNewApiService()
                .getWaitSettlementCommissionNew(partnerId)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if(result.getData() != null){
                        settled_num_partner.setText(PriceUtils.zHuan22(result.getData().getEstimateCommission()));
                        settlementCaptainEstimateCommission = result.getData().getCaptainEstimateCommission();
                        settlementPartnerEstimateCommission = result.getData().getPartnerEstimateCommission();
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取团长业绩
     *
     * @param type
     */
    private void getCaptainResult(int type, boolean viewYoy) {
        ll_amount_bg_partner.setBackgroundResource(R.drawable.bg_2c68ff_r5);
        ll_orders_bg_partner.setBackgroundResource(R.drawable.bg_ffffff);
        ll_people_bg_partner.setBackgroundResource(R.drawable.bg_ffffff);
        ll_person_new_data.setBackgroundResource(R.drawable.bg_ffffff);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getCaptainResultSec(type, isSwitchPartners ? partnerId : null, null, null)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(groupAchievementBean -> {
                    hideLoading();
                    initGroupAchievement(groupAchievementBean, type, viewYoy);
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取团队业绩
     *
     * @param type
     */
    private void sharePosterRecode(int type, boolean viewYoy) {
        ll_invite_bg.setBackgroundResource(R.drawable.bg_2c68ff_r5);
        ll_enrollment_bg.setBackgroundResource(R.drawable.bg_ffffff);
        ll_conversion_rate_bg.setBackgroundResource(R.drawable.bg_ffffff);

        Map<String, Object> options = new HashMap<>();
        options.put("id", partnerId);
        options.put("type", type);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .sharePosterRecode(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if(result.getData() != null){
                        initPartnerUserData(result.getData(), type, viewYoy);
                    }
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    int toDayInviteCount = 0;
    int toDayItemCount = 0;
    double toDayPercent = 0;
    int yesterdayInviteCount = 0;
    int yesterdayItemCount = 0;
    double yesterdayPercent = 0;
    public void initPartnerUserData(PartnerUserDataBean.Data data, int type, boolean viewYoy) {
        if(type == 1 && viewYoy){

        }else {
            tv_invite_num.setText(data.getInviteCount()+"");
            tv_enrollment.setText(data.getItemCount() + "");
            tv_conversion_rate.setText(data.getPercent() + "%");
        }
        ll_invite_num.setVisibility(type == 0 || viewYoy ? View.VISIBLE : View.INVISIBLE);
        ll_enrollment.setVisibility(type == 0  || viewYoy ? View.VISIBLE : View.INVISIBLE);
        ll_conversion_rate.setVisibility(type == 0  || viewYoy ? View.VISIBLE : View.INVISIBLE);

        if(type == 0){
            toDayInviteCount = data.getInviteCount();
            toDayItemCount = data.getItemCount();
            toDayPercent = data.getPercent();
            sharePosterRecode(1, true);
        }
        if(type == 1 && viewYoy){
            yesterdayInviteCount = data.getInviteCount();
            yesterdayItemCount = data.getItemCount();
            yesterdayPercent = data.getPercent();
            int contrastAmount = toDayInviteCount - yesterdayInviteCount;
            int contrastOrdersNum = toDayItemCount - yesterdayItemCount;
            double contrastPeopleNum = toDayPercent - yesterdayPercent;
            tv_invite_num_yoy.setText(""+Math.abs(contrastAmount));
            tv_enrollment_yoy.setText(""+Math.abs(contrastOrdersNum));
            tv_conversion_rate_yoy.setText(PriceUtils.zHuan2(Math.abs(contrastPeopleNum)) + "%");
            if(contrastAmount > 0){
                iv_invite_num.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastAmount < 0){
                iv_invite_num.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_invite_num.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_invite_num_yoy.setText("持平");
            }
            if(contrastOrdersNum > 0){
                iv_enrollment.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastOrdersNum < 0){
                iv_enrollment.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_enrollment.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_enrollment_yoy.setText("持平");
            }
            if(contrastPeopleNum > 0){
                iv_conversion_rate.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastPeopleNum < 0){
                iv_conversion_rate.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_conversion_rate.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_conversion_rate_yoy.setText("持平");
            }

        }
    }

    /**
     * 获取团队业绩
     *
     * @param type
     */
    private void getPartnerResultSec(int type, boolean viewYoy) {
        ll_team_leaders_num.setBackgroundResource(R.drawable.bg_2c68ff_r5);
        ll_sales_amount_bg.setBackgroundResource(R.drawable.bg_ffffff);
        ll_orders_bg_team.setBackgroundResource(R.drawable.bg_ffffff);
        ll_new_add_team.setBackgroundResource(R.drawable.bg_ffffff);
        ll_new_sales_amount.setBackgroundResource(R.drawable.bg_ffffff);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getPartnerResultSec(type)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if(result.getData() != null){
                        initPartnerData(result.getData(), type, viewYoy);
                    }
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    int toDayLeadersNum = 0;
    double toDaySalesAmount = 0;
    int toDayOrdersPartner = 0;
    int toDayAddCaptainNum = 0;
    double toDayEstimateCommission = 0;
    int yesterdayLeadersNum = 0;
    double yesterdaySalesAmount = 0;
    int yesterdayOrdersPartner = 0;
    int yesterdayAddCaptainNum = 0;
    double yesterdayEstimateCommission = 0;
    public void initPartnerData(PartnerDataBean.Data data, int type, boolean viewYoy) {
        if(type == 1 && viewYoy){

        }else {
            tv_team_leaders_num.setText(data.getMemberCount()+"");
            tv_sales_amount.setText(data.getAmount() + "");
            tv_orders_partner.setText(data.getNum() + "");
            tv_new_add_team_num.setText(data.getAddCaptainNum() + "");
            tv_new_data_sales_amount.setText(data.getEstimateCommission() + "");
        }
        ll_compare_team_leaders_num.setVisibility(/*type == 0 || viewYoy ? View.VISIBLE : */View.INVISIBLE);
        ll_compare_sales_amount.setVisibility(type == 0  || viewYoy ? View.VISIBLE : View.INVISIBLE);
        ll_compare_orders_team.setVisibility(type == 0  || viewYoy ? View.VISIBLE : View.INVISIBLE);
        ll_compare_new_add_team.setVisibility(type == 0  || viewYoy ? View.VISIBLE : View.INVISIBLE);
        ll_compare_new_data_sales_amount.setVisibility(type == 0  || viewYoy ? View.VISIBLE : View.INVISIBLE);

        if(type == 0){
            toDayLeadersNum = data.getMemberCount();
            toDaySalesAmount = data.getAmount();
            toDayOrdersPartner = data.getNum();
            toDayAddCaptainNum = data.getAddCaptainNum();
            toDayEstimateCommission = data.getEstimateCommission();
            getPartnerResultSec(1, true);
        }
        if(type == 1 && viewYoy){
            yesterdayLeadersNum = data.getMemberCount();
            yesterdaySalesAmount = data.getAmount();
            yesterdayOrdersPartner = data.getNum();
            yesterdayAddCaptainNum = data.getAddCaptainNum();
            yesterdayEstimateCommission = data.getEstimateCommission();
            int contrastAmount = toDayLeadersNum - yesterdayLeadersNum;
            double contrastOrdersNum = toDaySalesAmount - yesterdaySalesAmount;
            int contrastPeopleNum = toDayOrdersPartner - yesterdayOrdersPartner;
            int contrastAddCaptainNum = toDayAddCaptainNum - yesterdayAddCaptainNum;
            double contrastEstimateCommission = toDayEstimateCommission - yesterdayEstimateCommission;
            tv_team_leaders_num_yoy.setText(""+Math.abs(contrastAmount));
            tv_sales_amount_yoy.setText(PriceUtils.zHuan2(Math.abs(contrastOrdersNum)));
            tv_orders_yoy_partner.setText(""+Math.abs(contrastPeopleNum));
            tv_new_add_team_num_yoy.setText(""+Math.abs(contrastAddCaptainNum));
            tv_new_data_sales_amount_yoy.setText(PriceUtils.zHuan2(Math.abs(contrastEstimateCommission)));
            if(contrastAmount > 0){
                iv_team_leaders_num.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastAmount < 0){
                iv_team_leaders_num.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_team_leaders_num.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_team_leaders_num_yoy.setText("持平");
            }
            if(contrastOrdersNum > 0){
                iv_sales_amount.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastOrdersNum < 0){
                iv_sales_amount.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_sales_amount.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_sales_amount_yoy.setText("持平");
            }
            if(contrastPeopleNum > 0){
                iv_orders_partner.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastPeopleNum < 0){
                iv_orders_partner.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_orders_partner.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_orders_yoy_partner.setText("持平");
            }
            if(contrastAddCaptainNum > 0){
                iv_new_add_team_leaders_num.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastAddCaptainNum < 0){
                iv_new_add_team_leaders_num.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_new_add_team_leaders_num.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_new_add_team_num_yoy.setText("持平");
            }
            if(contrastEstimateCommission > 0){
                iv_new_data_sales_amount.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastEstimateCommission < 0){
                iv_new_data_sales_amount.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_new_data_sales_amount.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_new_data_sales_amount_yoy.setText("持平");
            }

        }
    }

    double toDayAmount;
    int toDayOrdersNum;
    int toDayPeopleNum;
    double toDayEstimateAmount;
    double yesterdayAmount;
    int yesterdayOrdersNum;
    int yesterdayPeopleNum;
    double yesterdayEstimateAmount;
    public void initGroupAchievement(GroupAchievementBean initGroupAchievement, int type, boolean viewYoy) {
        if(type == 1 && viewYoy){

        }else {
            tv_transaction_amount_partner.setText(PriceUtils.zHuan2(initGroupAchievement.getAmount()));
            tv_orders_num_partner.setText(initGroupAchievement.getNum() + "");
            tv_people_num_partner.setText(initGroupAchievement.getMemberCount() + "");
            tv_new_data_commission_partner.setText(PriceUtils.zHuan2(initGroupAchievement.getCaptainEstimateCommission()));
        }
        ll_compare_transaction_partner.setVisibility(type == 0 || viewYoy ? View.VISIBLE : View.INVISIBLE);
        ll_compare_orders_partner.setVisibility(type == 0  || viewYoy ? View.VISIBLE : View.INVISIBLE);
        ll_compare_people_partner.setVisibility(type == 0  || viewYoy ? View.VISIBLE : View.INVISIBLE);
        ll_new_data_compare_commission_team.setVisibility(type == 0 || viewYoy ? View.VISIBLE : View.INVISIBLE);

        if(type == 0){
            toDayAmount = initGroupAchievement.getAmount();
            toDayOrdersNum = initGroupAchievement.getNum();
            toDayPeopleNum = initGroupAchievement.getMemberCount();
            toDayEstimateAmount = initGroupAchievement.getCaptainEstimateCommission();
            getCaptainResult(1, true);
        }
        if(type == 1 && viewYoy){
            yesterdayAmount = initGroupAchievement.getAmount();
            yesterdayOrdersNum = initGroupAchievement.getNum();
            yesterdayPeopleNum = initGroupAchievement.getMemberCount();
            yesterdayEstimateAmount = initGroupAchievement.getCaptainEstimateCommission();
            double contrastAmount = toDayAmount - yesterdayAmount;
            int contrastOrdersNum = toDayOrdersNum - yesterdayOrdersNum;
            int contrastPeopleNum = toDayPeopleNum - yesterdayPeopleNum;
            double contrastEstimate = toDayEstimateAmount - yesterdayEstimateAmount;
            tv_transaction_amount_yoy_partner.setText(PriceUtils.zHuan2(Math.abs(contrastAmount)));
            tv_orders_num_yoy_partner.setText(""+Math.abs(contrastOrdersNum));
            tv_people_num_yoy_partner.setText(""+Math.abs(contrastPeopleNum));
            tv_new_data_commission_yoy_partner.setText(PriceUtils.zHuan2(Math.abs(contrastEstimate)));
            if(contrastAmount > 0){
                iv_transaction_amount_partner.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastAmount < 0){
                iv_transaction_amount_partner.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_transaction_amount_partner.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_transaction_amount_yoy_partner.setText("持平");
            }
            if(contrastOrdersNum > 0){
                iv_orders_num_partner.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastOrdersNum < 0){
                iv_orders_num_partner.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_orders_num_partner.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_orders_num_yoy_partner.setText("持平");
            }
            if(contrastPeopleNum > 0){
                iv_people_num_partner.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastPeopleNum < 0){
                iv_people_num_partner.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_people_num_partner.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_people_num_yoy_partner.setText("持平");
            }
            if(contrastEstimate > 0){
                iv_new_data_commission_partner.setImageResource(R.mipmap.partner_page_up_icon);
            } else if (contrastEstimate < 0){
                iv_new_data_commission_partner.setImageResource(R.mipmap.partner_page_down_icon);
            } else {
                iv_new_data_commission_partner.setImageResource(R.mipmap.partner_page_flat_icon);
                tv_new_data_commission_yoy_partner.setText("持平");
            }

        }
    }

    /**
     * 是否是华为手机
     */
    public static boolean isEMUI() {
        String manufacturer = Build.MANUFACTURER;
        if ("HUAWEI".equalsIgnoreCase(manufacturer)) {
            return true;
        }
        return false;
    }

    class NavigationPagerAdapter extends BannerAdapter<List<ServiceNavItem>, BaseViewHolderExt> {

        private boolean hasMultiPage;// 控制指示器padding
        private int numCount;//一行显示几个

        public NavigationPagerAdapter(List<List<ServiceNavItem>> datas, boolean hasMultiPage, int numCount) {
            super(datas);
            this.hasMultiPage = hasMultiPage;
            this.numCount = numCount;
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(getContext(),
                    R.layout.team_leader_tools_navigation, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);

            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, List<ServiceNavItem> data, int position, int size) {

            final BaseQuickAdapter<ServiceNavItem, BaseViewHolderExt> funcItemAdapter = new BaseQuickAdapter<ServiceNavItem, BaseViewHolderExt>(
                    R.layout.fragment_user_center_team_tools_nav_item, data) {
                @Override
                protected void convert(@NonNull BaseViewHolderExt helper, ServiceNavItem item) {
                    helper.setImageResource(R.id.image, item.getSrc())
                            .setText(R.id.title, item.getTitle())
                            .setOnClickListener(R.id.ly_item, view -> {
                                if ("佣金管理".equals(item.getTitle())) {
                                    start(new CommissionManagementFragment());
                                }
                                if ("分销订单".equals(item.getTitle())) {
                                    start(new GroupSaleOrderFragment());
                                }
                                if ("我的客户".equals(item.getTitle())) {
                                    start(new MyCustomerFragment());
                                }
                                if ("推广二维码".equals(item.getTitle())) {
                                    start(PartnerShareFragment.newInstance(partnerId));
                                }
                                if ("收货管理".equals(item.getTitle())) {
                                    start(new GroupReceivingManagementFragment());
                                }
                                if ("自提管理".equals(item.getTitle())) {
                                    start(new ZiTiManagementFragment());
                                }
                                if ("扫码核销".equals(item.getTitle())) {
                                    start(QRCodeScanFragment.newInstance(QRCodeScanFragment.TYPE_OTHER, new QRCodeScanFragment.OnScanResultListener() {
                                        @Override
                                        public void onScanResult(int type, String result) {
                                            showToast(result);
                                        }

                                        @Override
                                        public int describeContents() {
                                            return 0;
                                        }

                                        @Override
                                        public void writeToParcel(Parcel dest, int flags) {

                                        }
                                    }));
                                }
                                if ("销售排行".equals(item.getTitle())) {
                                    toSalesRanking();
                                }
                                if ("退还保证金".equals(item.getTitle())) {
                                    new RefundPopup(getContext(), PartnerHomePageNewFragment.this)
                                            .setContent("请确认是否申请退还保证金， 退款成功后您将失去 城市合伙人资格， 不再享受城市合伙人 双重分佣权益！")
                                            .setLeftText("取消")
                                            .setRightText("确认")
                                            .withRightClick(new View.OnClickListener() {
                                                @Override
                                                public void onClick(View v) {
                                                    partnerApplyRefund();
                                                }
                                            })
                                            .showPopupWindow();
                                }
                                if ("提货明细".equals(item.getTitle())) {
                                    start(new GroupSelfPickupOrderFragment());
                                }
                            });
                }
            };

            RecyclerView functionsRV = holder.getView(R.id.rv_team_leader_tools);
            GridLayoutManager layoutManager = new GridLayoutManager(getContext(), numCount);
            layoutManager.setOrientation(GridLayoutManager.VERTICAL);
            functionsRV.setLayoutManager(layoutManager);
            functionsRV.setAdapter(funcItemAdapter);
            functionsRV.addItemDecoration(new GridItemDecoration.Builder(getContext())
                    .horSize(ScreenUtil.dp2px(12))
                    .showLastDivider(true)
                    .build());
        }

    }

}
