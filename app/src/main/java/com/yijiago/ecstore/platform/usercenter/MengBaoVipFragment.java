package com.yijiago.ecstore.platform.usercenter;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.login.onekey.utils.DensityUtils;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

public class MengBaoVipFragment extends BaseFragment {

    @BindView(R.id.recycler_explain_1)
    RecyclerView recycler_explain_1;

    @BindView(R.id.recycler_explain_1_hide)
    RecyclerView recycler_explain_1_hide;

    @BindView(R.id.recycler_explain_2)
    RecyclerView recycler_explain_2;

    @BindView(R.id.recycler_explain_2_hide)
    RecyclerView recycler_explain_2_hide;

    @BindView(R.id.recycler_explain_3)
    RecyclerView recycler_explain_3;

    @BindView(R.id.recycler_explain_3_hide)
    RecyclerView recycler_explain_3_hide;

    @BindView(R.id.recycler_explain_4)
    RecyclerView recycler_explain_4;

    @BindView(R.id.recycler_explain_4_hide)
    RecyclerView recycler_explain_4_hide;

    @BindView(R.id.recycler_explain_5)
    RecyclerView recycler_explain_5;

    @BindView(R.id.recycler_explain_5_hide)
    RecyclerView recycler_explain_5_hide;

    @BindView(R.id.recycler_explain_6)
    RecyclerView recycler_explain_6;

    @BindView(R.id.recycler_explain_6_hide)
    RecyclerView recycler_explain_6_hide;

    @BindView(R.id.ly_upgrade_vip)
    LinearLayout ly_upgrade_vip;

    @BindView(R.id.ll_code)
    LinearLayout ll_code;

    @BindView(R.id.iv_middle)
    ImageView iv_middle;

    @BindView(R.id.ll_description_rv)
    LinearLayout ll_description_rv;

    @BindView(R.id.tv_consumption_records)
    TextView tv_consumption_records;

    @BindView(R.id.ll_amount_of_money)
    LinearLayout ll_amount_of_money;

    List<String> stringList1 = new ArrayList<>();
    List<String> stringList2 = new ArrayList<>();
    List<String> stringList3 = new ArrayList<>();
    List<String> stringList4 = new ArrayList<>();
    List<String> stringList5 = new ArrayList<>();
    List<String> stringList6 = new ArrayList<>();

    @Override
    protected int getLayoutId() {
        return R.layout.meng_bao_vip_fragment;
    }

    @OnClick({R.id.iv_goback})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_cf9477)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        stringList1.add("1、适用范围：仅限联盛九龙广场拉比童装品牌店、九江快乐城拉比童装快闪店的线上、线下使用。");
        stringList1.add("2、主要目标人群：宝妈、给新生儿出生、满月、生日送礼客群。");
        recycler_explain_1.setAdapter(new ExplainListItemAdapter(stringList1));
        recycler_explain_1_hide.setAdapter(new ExplainListItemAdapter(stringList1));

        stringList2.add("1、首次充值400元享受赠100元后即可成为拉比会员。");
        stringList2.add("2、充值800元享受200元后升级成为拉比金卡会员以此类推，会员卡可累计充值，上不封顶，可本人使用，也可以转增至亲友。");
        recycler_explain_2.setAdapter(new ExplainListItemAdapter(stringList2));
        recycler_explain_2_hide.setAdapter(new ExplainListItemAdapter(stringList2));

        stringList3.add("1、会员有效期：长期有效。");
        stringList3.add("2、本卡仅限至联盛九龙广场拉比童装品牌专厅线上、线下消费时抵现金使用，不积分，不兑换。");
        recycler_explain_3.setAdapter(new ExplainListItemAdapter(stringList3));
        recycler_explain_3_hide.setAdapter(new ExplainListItemAdapter(stringList3));

        stringList4.add("1、生日赠送萌宝金卡会员专属价值100元拉比礼品1份。");
        stringList4.add("2、每月举办萌宝金卡会员专属生日会，邀请当月生日的萌宝前来参加生日会。");
        stringList4.add("3、拉比会员、萌宝金卡会员生日当天享全场6.8折。");
        stringList4.add("4、生日免费赠送理发券1张+国际米兰全家福照相券1张。");
        recycler_explain_4.setAdapter(new ExplainListItemAdapter(stringList4));
        recycler_explain_4_hide.setAdapter(new ExplainListItemAdapter(stringList4));

        stringList5.add("会员顾客下载并登录沃尔玛APP，首页-进去拉比会员充值页面-选择支付方式、填写萌宝身份信息-电话号码-使用支付宝/微信支付-会员账户对应充值金额及获赠金额到账。");
        recycler_explain_5.setAdapter(new ExplainListItemAdapter(stringList5));
        recycler_explain_5_hide.setAdapter(new ExplainListItemAdapter(stringList5));

        stringList6.add("需转增至亲友使用，可在充值成功后至九龙广场一楼客服台兑换成实体卡转增至亲友。");
        recycler_explain_6.setAdapter(new ExplainListItemAdapter(stringList6));
        recycler_explain_6_hide.setAdapter(new ExplainListItemAdapter(stringList6));

        initUI(true);

    }

    private void initUI(boolean isMengBaoVip) {
        if(isMengBaoVip){
            ly_upgrade_vip.setVisibility(View.GONE);
            iv_middle.setVisibility(View.GONE);
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) ll_description_rv.getLayoutParams();
            layoutParams.topMargin = 0;
            ll_description_rv.setLayoutParams(layoutParams);
            ll_description_rv.setBackgroundResource(R.color.transparent);
            tv_consumption_records.setVisibility(View.VISIBLE);
            ll_code.setVisibility(View.VISIBLE);
            ll_amount_of_money.setVisibility(View.VISIBLE);
        } else {
            ly_upgrade_vip.setVisibility(View.VISIBLE);
        }
    }

    public class ExplainListItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {

        public ExplainListItemAdapter(@Nullable List<String> data) {
            super(R.layout.meng_bao_interests_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {
            helper.setText(R.id.interests_text, item);
        }
    }

}
