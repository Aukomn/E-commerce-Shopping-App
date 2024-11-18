package com.yijiago.ecstore.platform.usercenter.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.order.o2ohome.fragment.UserAgreementInfoFragment;
import com.yijiago.ecstore.popup.OpenVipPaymentPopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/12 15:58
 * @description : 加入Plus会员 ( 会员购买 )
 */
public class OpenSuperVipFragment extends BaseFragment {

    @BindView(R.id.user_protocol)
    TextView mTvUserProtocol;
    @BindView(R.id.recharge_plus)
    Button vip_buy_ly;
    @BindView(R.id.button_recharged)
    Button button_recharged;
    @BindView(R.id.not_plus)
    ImageView not_plus;
    @BindView(R.id.avatar)
    ImageView avatar;
    @BindView(R.id.mobile)
    TextView mobileText;
    @BindView(R.id.valid_time)
    TextView validTimeText;
    @BindView(R.id.is_plus)
    RelativeLayout is_plus;
    @BindView(R.id.recycler_plus_explain)
    RecyclerView recycler_plus_explain;
    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;

    List<String> stringList = new ArrayList<>();
    int interestsIndex = 1;

    OpenVipPaymentPopup mPaymentPopup;

    public static String geFileFromAssetsForAS(Context context, String fileName) {
        if (context == null || TextUtils.isEmpty(fileName)) {
            return null;
        }

        StringBuilder s = new StringBuilder();
        try {
            InputStreamReader in = new InputStreamReader(context.getClass().getClassLoader().getResourceAsStream("assets/" + fileName));
            BufferedReader br = new BufferedReader(in);
            String line;
            while ((line = br.readLine()) != null) {
                s.append(line);
            }
            return s.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.open_vip_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);


//        String textStr1 = "<font color=#666666>" + "我已阅读并同意" + "</font>";
//        String textStr2 = "<font color=#FF101B>" + "PLUS会员使用规则及权益说明" + "</font>";
//        mTvUserProtocol.setText(Html.fromHtml(textStr1 + textStr2));
        stringList.add("PLUS会员购物返利，仅限于联盛超市十里老街店;");
        stringList.add("PLUS会员购买香烟不参与返券;");
        stringList.add("使用优惠券、返利券、积分支付的部分剔除后参与返券活动;");
        stringList.add("PLUS会员在联盛超市十里老街店购物，单卡当天返利券最高返200元封顶，单卡返利1000元封顶顶;");
        stringList.add("PLUS会员在联盛超市十里老街店参与消费返利活动的情况下购物不积分，可累计消费;");
        stringList.add("PLUS会员自办理之日起顺正1年有效，返利额度使用完毕或有效期截止后，将自动调整为常规会员，如续费可重新享受PLUS会员权益;");
        stringList.add("PLUS会员至联盛商业其他门店购物，均可享常规会员权益(会员积分或多倍积分等)，其会员级别依日依照联盛会员规则;");
        recycler_plus_explain.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        recycler_plus_explain.setAdapter(new ExplainListItemAdapter(stringList));
        cb_item_choice.setChecked(false);
        queryMemberInfo();
    }

    @OnClick({R.id.user_protocol, R.id.recharge_plus, R.id.iv_goback})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.user_protocol:
                // PLUS会员使用规则及权益说明
                start(UserAgreementInfoFragment.newInstance(SysGlobal.EntryType.TYPE_18));
                break;
            case R.id.recharge_plus:
                toBuyVip();
                break;
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    @SuppressLint("CheckResult")
    private void queryMemberInfo() {
        Map<String, String> options = new HashMap<>();
        final String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("idKeyWord", mobile);
        options.put("idType", "2");

        RetrofitClient.getInstance()
                .getNewApiService()
                .queryMemberInfo(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(memberInfoBean -> {

                    if (memberInfoBean.getData().getConsumersPremiumInfoResponseData() != null
                            && memberInfoBean.getData().getConsumersPremiumInfoResponseData().size() > 0) {
                        is_plus.setVisibility(View.VISIBLE);
                        not_plus.setVisibility(View.GONE);
                        vip_buy_ly.setVisibility(View.GONE);
                        button_recharged.setVisibility(View.VISIBLE);
                        if (mPaymentPopup != null && mPaymentPopup.isShowing()) {
                            mPaymentPopup.dismiss();
                        }
                        final UserInfoBean userInfo = AccountHelper.getInstance().getUserInfo();
                        if (userInfo != null) {
                            final String avatarUrl = userInfo.getData().getUserInfo().getHeadPicUrl();
                            Glide.with(getContext()).load(avatarUrl).placeholder(R.mipmap.ic_avatar_action).into(avatar);
                        }
                        mobileText.setText(mobile);
                        validTimeText.setText(memberInfoBean.getData().getConsumersPremiumInfoResponseData().get(0).getMaxDate() + "  到期");


                    } else {
                        not_plus.setVisibility(View.VISIBLE);
                        is_plus.setVisibility(View.GONE);
                        button_recharged.setVisibility(View.GONE);
                        vip_buy_ly.setVisibility(View.VISIBLE);
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        //getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
    }

    private void toBuyVip() {
        if (!cb_item_choice.isChecked()) {
            showToast("请阅读并勾PLUS会员使用规则及权益说明");
            return;
        }

        mPaymentPopup = new OpenVipPaymentPopup(getContext(),this,false);
        mPaymentPopup.setOnPaymentListener(() -> {
            //付款成功，刷新界面
            queryMemberInfo();
        });
        mPaymentPopup.setPaymentAmount(128);
        mPaymentPopup.showPopupWindow();
    }

    public class ExplainListItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {

        public ExplainListItemAdapter(@Nullable List<String> data) {
            super(R.layout.vip_interests_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {
            helper.setText(R.id.num, interestsIndex + ".")
                    .setText(R.id.interests_text, item);
            interestsIndex++;
        }
    }
}
