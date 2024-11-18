package com.yijiago.ecstore.platform.usercenter.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.launcher.LauncherFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.fragment.PrivacyAgreementText;
import com.yijiago.ecstore.order.myorder.fragment.OrderFragment;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.usercenter.JiuLongVipFragment;
import com.yijiago.ecstore.popup.GiveUpMoneyPopup;
import com.yijiago.ecstore.popup.PhysicalCardActivationPopup;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.popup.WithdrawPopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/24 21:42
 * @description : 安全中心 - 注销账户
 */
public class CancellationAccountFragment extends BaseFragment implements View.OnClickListener {

    @BindView(R.id.iv_goback)
    ImageView goBack;
    @BindView(R.id.cancellation_rv_1)
    RecyclerView cancellation_rv_1;
    @BindView(R.id.cancellation_rv_2)
    RecyclerView cancellation_rv_2;

    @BindView(R.id.privacy_statement)
    TextView privacy_statement;

    @BindView(R.id.tv_tips)
    TextView tv_tips;

    @BindView(R.id.ll_order_view)
    CardView ll_order_view;

    @BindView(R.id.ll_money_view)
    CardView ll_money_view;

    @BindView(R.id.ly_undone)
    LinearLayout ly_undone;

    @BindView(R.id.agree_cancellation)
    Button agree_cancellation;

    @BindView(R.id.tv_view_order)
    TextView tv_view_order;

    @BindView(R.id.tv_view_money)
    TextView tv_view_money;

    List<String> stringList1 = new ArrayList<>();

    List<String> stringList2 = new ArrayList<>();
    int interestsIndex2 = 1;

    double balanceAmount;
    double freezenAmount;
    int undone;

    @Override
    protected int getLayoutId() {
        return R.layout.cancellation_account;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        checkOrder();
        checkMoney();

        findViewById(R.id.iv_goback).setOnClickListener(this);
        findViewById(R.id.agree_cancellation).setOnClickListener(this);
        findViewById(R.id.tv_view_money).setOnClickListener(this);
        findViewById(R.id.tv_view_order).setOnClickListener(this);

        //一串带超链接的文本内容
        privacy_statement.setText(PrivacyAgreementText.getClickableHtml(PrivacyAgreementText.geFileFromAssetsForAS(getContext(), "cancellation_agreement.txt"), getContext(), this, new LauncherFragment.LaunchOnClickListener() {
            @Override
            public void launchOnClick() {

            }
        }));
        //这一句很重要，否则ClickableSpan内的onClick方法将无法触发！！
        privacy_statement.setMovementMethod(LinkMovementMethod.getInstance());
        privacy_statement.setHighlightColor(getContext().getResources().getColor(R.color.transparent));
        privacy_statement.setLinkTextColor(getContext().getResources().getColor(R.color.red));

        bindRv1();
        bindRv2();
    }

    private void bindRv1() {
        stringList1.add("该注销方式只注销您在沃尔玛的权益,与联盛会员及会员资产无关;");
        stringList1.add("账号内无未完成状态的订单;");
        stringList1.add("账号内无进行的售后");
        stringList1.add("账号无任何纠纷");
        cancellation_rv_1.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        cancellation_rv_1.setAdapter(new ExplainListItemAdapter(stringList1));
    }

    private void bindRv2() {
        stringList2.add("沃尔玛APP、超市到家小程序、沃尔玛商城,无法使用此账号;");
        stringList2.add("账号信息、线上会员权益等记录将被清空;");
        stringList2.add("交易记录、订单信息将被清空");
        cancellation_rv_2.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        cancellation_rv_2.setAdapter(new ExplainListItemAdapter(stringList2));
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.agree_cancellation:
                // 我已知晓并同意
                //confirmDelete();
                WithdrawPopup withdrawPopup = new WithdrawPopup(getContext(), CancellationAccountFragment.this, balanceAmount, freezenAmount);
                withdrawPopup.setOnSuccessListener(new WithdrawPopup.OnSuccessListener(){
                    @Override
                    public void onSuccess() {
                        RetrofitClient.getInstance().getNewApiService()
                                .userLogout()
                                .subscribeOn(Schedulers.io())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe(result -> {
                                    hideLoading();
                                    if(result.isSuccessful()){
                                        showToast("账号注销成功");
                                        AccountHelper.getInstance().logout();
                                        startWithPop(new MainFragment());
                                    }else {
                                        showToast(result.getMessage());
                                    }

                                }, throwable -> {
                                    hideLoading();
                                    Timber.e(throwable, throwable.getMessage());
                                });
                    }
                });
                if (!withdrawPopup.isShowing()) {
                    //显示窗口 设置layout在PopupWindow中显示的位置
                    withdrawPopup.showAtLocation(tv_tips, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
                }
                break;
            case R.id.tv_view_order:
                start(new OrderFragment());
                break;
            case R.id.tv_view_money:
                GiveUpMoneyPopup popup = new GiveUpMoneyPopup(getContext(), CancellationAccountFragment.this, balanceAmount, freezenAmount);
                popup.setOnSuccessListener(new GiveUpMoneyPopup.OnSuccessListener(){
                    @Override
                    public void onSuccess() {
                        if(undone == 0){
                            tv_tips.setText("请阅读下方文字后确认注销");
                            agree_cancellation.setEnabled(true);
                        }
                        tv_view_money.setBackgroundResource(R.drawable.bg_28c445_r8);
                        tv_view_money.setTextColor(Color.parseColor("#28C445"));
                        tv_view_money.setEnabled(false);
                    }
                });
                if (!popup.isShowing()) {
                    //显示窗口 设置layout在PopupWindow中显示的位置
                    popup.showAtLocation(tv_tips, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
                }
                break;
        }
    }

    private void checkOrder(){
        RetrofitClient.getInstance().getNewApiService()
                .logoutQueryOrder()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result.getData() != null){
                        undone = result.getData().getUndone();
                    }
                    setUndoneUi();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void checkMoney(){
        Map<String, Object> options = new HashMap<>();
        options.put("entityId", "");

        RetrofitClient.getInstance().getNewApiService()
                .getCommissionAccount(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(withdrawalAmountBean -> {
                    if(withdrawalAmountBean.getData() != null){
                        balanceAmount = withdrawalAmountBean.getData().getBalanceAmount();
                        freezenAmount = withdrawalAmountBean.getData().getFreezenAmount();
                    }
                    setUndoneUi();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void setUndoneUi(){
        if(undone > 0){
            ll_order_view.setVisibility(View.VISIBLE);
        }
        if(balanceAmount > 0 || freezenAmount > 0){
            ll_money_view.setVisibility(View.VISIBLE);
        }
        if(ll_order_view.getVisibility() == View.VISIBLE || ll_money_view.getVisibility() == View.VISIBLE){
            ly_undone.setVisibility(View.VISIBLE);
            tv_tips.setText("抱歉，暂时无法注销账号");
            agree_cancellation.setEnabled(false);
        }
    }

    public void confirmDelete(){
        new PromptNewPopup(getContext())
                .setImg()
                .setContent("确认注销该用户？")
                .setLeftText("取消")
                .setRightText("确定")
                .withRightClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        RetrofitClient.getInstance().getNewApiService()
                                .userLogout()
                                .subscribeOn(Schedulers.io())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe(result -> {
                                    hideLoading();
                                    if(result.isSuccessful()){
                                        showToast("账号注销成功");
                                        AccountHelper.getInstance().logout();
                                        startWithPop(new MainFragment());
                                    }else {
                                        showToast(result.getMessage());
                                    }

                                }, throwable -> {
                                    hideLoading();
                                    Timber.e(throwable, throwable.getMessage());
                                });
                    }
                })
                .showPopupWindow();
    }

    public class ExplainListItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {
        int interestsIndex1 = 1;

        public ExplainListItemAdapter(@Nullable List<String> data) {
            super(R.layout.vip_interests_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {
            helper.setText(R.id.num, interestsIndex1 + ".")
                    .setText(R.id.interests_text, item);
            interestsIndex1++;
        }
    }

}
