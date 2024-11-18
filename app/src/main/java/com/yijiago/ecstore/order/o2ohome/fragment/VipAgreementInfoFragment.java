package com.yijiago.ecstore.order.o2ohome.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.utils.ToastUtil;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class VipAgreementInfoFragment extends BaseFragment {

    @BindView(R.id.tv_agree_info)
    TextView tvAgreeInfo;

    @BindView(R.id.tv_title)
    TextView tvTitle;

    @Override
    protected int getLayoutId() {
        return R.layout.user_agreement_info_fragment;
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

    @SuppressLint("SetTextI18n")
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        tvTitle.setText("会员使用规则及权益说明");

        String content = "★ 积分标准\n" +
                "1. 购物中心、联盛超市根据商品属性及类别的不同，2-20元积1分；\n" +
                "2.奥特莱斯根据商品属性及类别的不同，5-20元积1分。\n" +
                "（注：门店各品牌积分规则及促销活动期间积分规则以各门店公告为准）。\n" +
                "★积分当钱花\n" +
                "200积分抵10元起用，当天积分即可使用，抵现金结算。\n" +
                "★ 注意事项 \n" +
                "1.会员积分直接当钱花，不可兑换现金、不找零\n" +
                "2.会员可以在联盛集团所有门店（购物中心指定商户）参加和使用积分。\n" +
                "★ 积分查询\n" +
                "1.现场查询\n" +
                "会员可在门店客服中心查询消费与积分明细\n" +
                "2.网络查询\n" +
                "会员可通过沃尔玛APP/微信小程序或联盛集团微信公众号查询会员卡积分、年消费、电子购物卡。\n" +
                "3.电话查询\n" +
                "会员可致电话4000792999或各门店客服中心客服电话，查询消费与积分明细。";

        tvAgreeInfo.setText(content);
    }

    @OnClick({R.id.iv_goback})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }
}
