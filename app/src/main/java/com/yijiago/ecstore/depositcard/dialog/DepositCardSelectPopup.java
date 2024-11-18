package com.yijiago.ecstore.depositcard.dialog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.sobot.chat.utils.ToastUtil;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.depositcard.bean.DepositCardItemBean;
import com.yijiago.ecstore.depositcard.fragment.DepositBindCardFragment;
import com.yijiago.ecstore.depositcard.fragment.DepositCardListFragment;
import com.yijiago.ecstore.depositcard.fragment.DepositCardPageFragment;
import com.yijiago.ecstore.event.PayEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.pay.PaymentHelper;
import com.yijiago.ecstore.pay.model.PayGatewayInfo;
import com.yijiago.ecstore.platform.membercode.mode.PaymentChannelVO;
import com.yijiago.ecstore.popup.OpenVipPaymentPopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.viewHoler.ViewHolder;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

public class DepositCardSelectPopup extends BasePopupWindow {

    DepositCardItemAdapter depositCardItemAdapter;

    ///卡列表
    List<DepositCardItemBean.TykList> mInfosArr = new ArrayList<>();

    ///选中的卡
    ArrayList<DepositCardItemBean.TykList> mSelectInfosArr = new ArrayList<>();

    ///能否再选择
    Boolean canSelectCard = true;

    ///订单金额
    public double money;

    BaseFragment mFragment;

    ///回调
    public CardCallBack mCallBack;

    View.OnClickListener onClickListener = v -> {
        switch (v.getId()) {
            case R.id.close:
                dismiss();
                break;
            case R.id.bind_card:
                mFragment.start(new DepositBindCardFragment());
                break;
            case R.id.confirm:
                confirm();
                break;
        }
    };

    public void confirm(){

        if (mSelectInfosArr.size() == 0) {
            return;
        }

        double cumulativeAmount = 0;
        for (int i = 0; i < mSelectInfosArr.size(); i++) {

            DepositCardItemBean.TykList model = mSelectInfosArr.get(i);

                cumulativeAmount  += Double.valueOf(model.deductAmount);
        }

        mCallBack.cardConfirmCallBack(mSelectInfosArr,cumulativeAmount);
        dismiss();

    }

    public DepositCardSelectPopup(BaseFragment fragment,Context context, double amount) {
        super(context);
        this.mFragment = fragment;
        this.money = amount;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);

        initViews();
    }


    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.deposit_card_select_popup);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
    }

    private void initViews() {

        findViewById(R.id.close).setOnClickListener(onClickListener);
        findViewById(R.id.bind_card).setOnClickListener(onClickListener);
        findViewById(R.id.confirm).setOnClickListener(onClickListener);
        RecyclerView mChannelListRV = findViewById(R.id.rv_card_list);

        depositCardItemAdapter = new DepositCardItemAdapter(null);
        depositCardItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
        mChannelListRV.setLayoutManager(new LinearLayoutManager(getContext()));
        if (mChannelListRV.getItemDecorationCount() == 0) {
            // recyclerview 回收导致重复添加 ItemDecoration
            mChannelListRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .showFirstDivider()
                    .showLastDivider()
                    .sizeResId(R.dimen.dp_8)
                    .colorResId(R.color.color_transparent)
                    .build());
        }
        mChannelListRV.setAdapter(depositCardItemAdapter);

        loadCardList();
    }

    //加载通用卡列表
    @SuppressLint("CheckResult")
    private void loadCardList() {

        String cid = "";
        final MemberInfoBean memberInfoBean = AccountHelper.getInstance().getMemberInfo();
        if(memberInfoBean != null && memberInfoBean.getData() != null){
            cid = memberInfoBean.getData().getCid();
            mzkList(cid);
        }else {
            queryMemberInfo();
        }

    }

    private void mzkList(String cid){
        String status = "Y";
        DialogUtil.showLoadingDialog(getContext());
        RetrofitClient.getInstance()
                .getNewApiService()
                .mzkList(cid, status, "1", "99")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();

                    final List<DepositCardItemBean.TykList> itemList = result.getTykList();
                    mInfosArr = itemList;
                    depositCardItemAdapter.setNewData(mInfosArr);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                });
    }

    private void queryMemberInfo(){
        DialogUtil.showLoadingDialog(getContext());
        Map<String, String> options = new HashMap<>();
        final String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("idKeyWord",mobile);
        options.put("idType","2");

        RetrofitClient.getInstance()
                .getNewApiService()
                .queryMemberInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(memberInfoBean -> {
                    AccountHelper.getInstance().setMemberInfo(memberInfoBean);
                    if(memberInfoBean != null && memberInfoBean.getData() != null){
                        String cid = memberInfoBean.getData().getCid();
                        mzkList(cid);
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    class DepositCardItemAdapter extends BaseQuickAdapter<DepositCardItemBean.TykList, BaseViewHolderExt> {

        public DepositCardItemAdapter(@Nullable List<DepositCardItemBean.TykList> data) {
            super(R.layout.deposit_card_select_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, DepositCardItemBean.TykList item) {

            TextView balancePre = helper.getView(R.id.balance_pre);

            TextView balanceSub = helper.getView(R.id.balance_sub);

            String[] split = item.getYe().split("\\.");

            balancePre.setText("￥" + split[0]);

            balanceSub.setText("." + (split.length == 2 ? split[1] : "00"));

            helper.setText(R.id.value, item.getMoney())
                    .setText(R.id.number, item.getTrack());

            ImageView cardBackView = helper.getView(R.id.card_select_back);

            int drawable = R.mipmap.entity_cards_default;
            switch (item.getCardType()) {
                case DepositCardItemBean.TykList.CARD_TYPE_SAVINGS:
                    drawable = R.mipmap.entity_cards_0406;
                    break;
                case DepositCardItemBean.TykList.CARD_TYPE_COUPON:
                    drawable = R.mipmap.entity_cards_0407;
                    break;
                case DepositCardItemBean.TykList.CARD_TYPE_DISCOUNT:
                    drawable = R.mipmap.entity_cards_0408;
                    break;
                case DepositCardItemBean.TykList.CARD_TYPE_GREEN_SAVINGS:
                    drawable = R.mipmap.entity_cards_0620;
                    break;
            }
            cardBackView.setImageResource(drawable);

            helper.setImageDrawable(R.id.card_select_image, mContext.getResources().getDrawable(item.canSelect ? (item.isSelect ? R.mipmap.tick_s : R.mipmap.tick_n) : R.mipmap.tick_d))
                    .setOnClickListener(R.id.ly_item,v -> {
                        if (!item.canSelect) {
                            return;
                        }

                        if (item.isSelect) {

                            ArrayList<DepositCardItemBean.TykList> infosArr = new ArrayList<>();

                            for (int i = 0; i < mSelectInfosArr.size(); i++) {

                                if (!mSelectInfosArr.get(i).getTrack().equals(item.getTrack())) {

                                    infosArr.add(mSelectInfosArr.get(i));
                                }
                            }

                            mSelectInfosArr.clear();

                            mSelectInfosArr.addAll(infosArr);

                            item.isSelect = false;

                            changeEnableSelect();

                            depositCardItemAdapter.notifyDataSetChanged();
                        }
                        else {

                            if (mSelectInfosArr.size() == 5) {

                                ToastUtil.showToast(mContext,"已选卡超过5张");

                                return;
                            }
                            else {

                                item.isSelect = true;

                                mSelectInfosArr.add(item);

                                changeEnableSelect();

                                depositCardItemAdapter.notifyDataSetChanged();

                            }
                        }

                    });
        }
    }

    public void changeEnableSelect(){

        double price = 0;

        for (int i = 0; i < mInfosArr.size(); i++) {

            DepositCardItemBean.TykList model = mInfosArr.get(i);

            if (model.isSelect) {

                price += Double.valueOf(model.getYe());
            }
        }

        canSelectCard = price < money;

        for (int i = 0; i < mInfosArr.size(); i++) {

            DepositCardItemBean.TykList model = mInfosArr.get(i);

            if (!model.isSelect) {

                model.canSelect = canSelectCard;
            }
        }

        if(mSelectInfosArr.size() == 0){
            return;
        }

        if(mSelectInfosArr.size() == 1){
            DepositCardItemBean.TykList model = mSelectInfosArr.get(0);
            double ye = Double.valueOf(model.getYe());
            model.deductAmount = ye < money ? model.getYe() : money + "";
            return;
        }

        //前mSelectInfosArr.size() - 1 张卡累计的金额
        double cumulativeAmount = 0;
        for (int i = 0; i < mSelectInfosArr.size(); i++) {
            DepositCardItemBean.TykList model = mSelectInfosArr.get(i);
            //需要减的金额待处理
            if( i == mSelectInfosArr.size() - 1){
                //到最后一张卡的时候，还剩多少
                double remainingAmount = money - cumulativeAmount;
                //最后一张卡的余额
                double ye = Double.valueOf(model.getYe());
                model.deductAmount = ye < remainingAmount ? model.getYe() : remainingAmount + "";
            }else {
                model.deductAmount = model.getYe();
                cumulativeAmount  += Double.valueOf(model.getYe());
            }

        }
    }

    public void cancelAllSelect(){
        mSelectInfosArr.clear();

        canSelectCard = true;

        for (int i = 0; i < mInfosArr.size(); i++) {

            DepositCardItemBean.TykList model = mInfosArr.get(i);

            model.canSelect = true;

            model.isSelect = false;
        }

        mCallBack.cardConfirmCallBack(new ArrayList<>(),0);
    }

    public interface CardCallBack{

        void cardConfirmCallBack(ArrayList<DepositCardItemBean.TykList> numbersArr,double cumulativeAmount);
    }

}
