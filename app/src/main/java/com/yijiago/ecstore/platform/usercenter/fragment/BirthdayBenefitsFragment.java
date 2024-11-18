package com.yijiago.ecstore.platform.usercenter.fragment;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.StyleSpan;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.popup.ImagePopup;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class BirthdayBenefitsFragment extends BaseFragment {

    public static final String EXTRA_IMAGE = "birthdayImageUrl";
    public static final String EXTRA_THEME_ID = "birthdayThemeId";

    public static BirthdayBenefitsFragment newInstance(String birthdayImageUrl, int birthdayThemeId) {
        BirthdayBenefitsFragment fragment = new BirthdayBenefitsFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_IMAGE, birthdayImageUrl);
        bundle.putInt(EXTRA_THEME_ID, birthdayThemeId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @BindView(R.id.recycler_illustrate_explain)
    RecyclerView recycler_illustrate_explain;

    List<SpannableString> stringList = new ArrayList<>();
    int interestsIndex = 1;

    String birthdayImageUrl = "";
    int birthdayThemeId = 0;

    @Override
    protected int getLayoutId() {
        return R.layout.birthday_benefits_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        birthdayImageUrl = getArguments().getString(EXTRA_IMAGE);
        birthdayThemeId = getArguments().getInt(EXTRA_THEME_ID);
        String text1 = "联盛会员生日当月登录沃尔玛APP或小程序， 进入【我的】页面即可领取生日祝福红包；";
        SpannableString spannableString = new SpannableString(text1);
        int start = text1.indexOf("【我的】");
        int end = start + "【我的】".length();
        spannableString.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        stringList.add(spannableString);
        String text2 = "会员生日信息可于沃尔玛【设置】- 【安全中心】-【会员信息】中进行完善更新；";
        SpannableString spannableString2 = new SpannableString(text2);
        int start2 = text2.indexOf("【设置】");
        int end2 = start2 + "【设置】".length();
        spannableString2.setSpan(new StyleSpan(Typeface.BOLD), start2, end2, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        int start3 = text2.indexOf("【安全中心】");
        int end3 = start3 + "【安全中心】".length();
        spannableString2.setSpan(new StyleSpan(Typeface.BOLD), start3, end3, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        int start4 = text2.indexOf("【会员信息】");
        int end4 = start4 + "【会员信息】".length();
        spannableString2.setSpan(new StyleSpan(Typeface.BOLD), start4, end4, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        stringList.add(spannableString2);
        String text3 = "每位会员每年仅可领取一次生日红包；";
        SpannableString spannableString3 = new SpannableString(text3);
        stringList.add(spannableString3);
        String text4 = "领取成功后可至【我的】-【积分明细】中查看；";
        SpannableString spannableString4 = new SpannableString(text4);
        int start5 = text4.indexOf("【我的】");
        int end5 = start5 + "【我的】".length();
        spannableString4.setSpan(new StyleSpan(Typeface.BOLD), start5, end5, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        int start6 = text4.indexOf("【积分明细】");
        int end6 = start6 + "【积分明细】".length();
        spannableString4.setSpan(new StyleSpan(Typeface.BOLD), start6, end6, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        stringList.add(spannableString4);
        String text5 = "如有疑问可致电 4000792999 或在线客服咨询。";
        SpannableString spannableString5 = new SpannableString(text5);
        stringList.add(spannableString5);
        recycler_illustrate_explain.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        recycler_illustrate_explain.setAdapter(new ExplainListItemAdapter(stringList));
    }

    @OnClick({R.id.iv_goback, R.id.tv_get})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_get:
                showPopup();
                break;
        }
    }

    public void showPopup(){
        ImagePopup joinImagePopup = new ImagePopup(getContext());
        joinImagePopup.setImg(birthdayImageUrl, v -> {
            if (v.getId() == R.id.iv_image) {
                mktCustomRecevie(birthdayThemeId);
                if (joinImagePopup != null) {
                    joinImagePopup.dismiss();
                }
            }
        });

        if (!joinImagePopup.isShowing()) {
            joinImagePopup.showPopupWindow();
        }
    }

    public void mktCustomRecevie(int themeId){
        showLoading();
        Map<String, Object> option = new HashMap<>();
        List themeIds = new ArrayList<>();
        themeIds.add(0,themeId);
        option.put("themeIds", themeIds);
        RetrofitClient.getInstance().getNewApiService()
                .mktCustomRecevie(option)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    if(result != null && "0".equals(result.getCode())){
                        ToastUtil.alertCenter(getContext(), result.getData());
                    } else {
                        ToastUtil.alertCenter(getContext(), result.getMessage());
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }

    public class ExplainListItemAdapter extends BaseQuickAdapter<SpannableString, BaseViewHolderExt> {

        public ExplainListItemAdapter(@Nullable List<SpannableString> data) {
            super(R.layout.birthday_benefits_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, SpannableString item) {
            helper.setText(R.id.num, interestsIndex + ".")
                    .setText(R.id.interests_text, item);
            interestsIndex++;
        }
    }
}
