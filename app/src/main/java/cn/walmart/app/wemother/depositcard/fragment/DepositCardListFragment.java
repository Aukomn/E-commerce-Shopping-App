package cn.walmart.app.wemother.depositcard.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemother.depositcard.bean.DepositCardItemBean;
import cn.walmart.app.wemother.depositcard.dialog.DepositCardBillDialog;
import cn.walmart.app.wemother.depositcard.dialog.DepositCardCodeDialog;
import cn.walmart.app.wemmodel.event.DepositBindSuccessEvent;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.bean.MemberInfoBean;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemwidget.YJGEmptyView;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/12 16:11
 * @description : 通用储值卡 - 数据列表
 */
public class DepositCardListFragment extends BaseFragment {

    public static final String DEPOSIT_CARD_TYPE = "depositCardType";
    @BindView(R.id.rv_deposit_card)
    RecyclerView mCardListRV;
    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;
    DepositCardItemAdapter depositCardItemAdapter;
    //类型
    private int mType;

    @Override
    protected int getLayoutId() {
        return R.layout.deposit_card_list;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        //注册监听
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

        mType = getArguments().getInt(DEPOSIT_CARD_TYPE);

        mRefreshLy.setEnableRefresh(true);
        mRefreshLy.setOnRefreshListener(refreshLayout -> {
            loadCardList();
        });

        depositCardItemAdapter = new DepositCardItemAdapter(null);
        depositCardItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
        mCardListRV.setLayoutManager(new LinearLayoutManager(getContext()));
        if (mCardListRV.getItemDecorationCount() == 0) {
            // recyclerview 回收导致重复添加 ItemDecoration
            mCardListRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .showFirstDivider()
                    .showLastDivider()
                    .sizeResId(R.dimen.dp_8)
                    .colorResId(R.color.color_transparent)
                    .build());
        }
        mCardListRV.setAdapter(depositCardItemAdapter);

        loadCardList();
    }


    //充值成功监听，刷新
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onDepositBindSuccessEvent(DepositBindSuccessEvent event) {
        if (event != null) {
            if (event.getType() == 1 && mType == 0) {
                //绑定成功只刷新可用页面
                loadCardList();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    //加载订单列表
    @SuppressLint("CheckResult")
    private void loadCardList() {

        String cid = "";
        final MemberInfoBean memberInfoBean = AccountHelper.getInstance().getMemberInfo();
        if (memberInfoBean != null && memberInfoBean.getData() != null) {
            cid = memberInfoBean.getData().getCid();
            mzkList(cid);
        } else {
            queryMemberInfo();
        }

    }

    //获取通用卡列表
    private void mzkList(String cid) {
        String status = "Y";
        if (mType == 1) {
            status = "N";
        }
        DialogUtil.showLoadingDialog(getContext());
        RetrofitClient.getInstance()
                .getNewApiService()
                .mzkList(cid, status, "1", "99")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    mRefreshLy.finishRefresh();
                    if (mType == 0) {
                        int countNum = result.getCountNum();
                        final Fragment fragment = getParentFragment();
                        if (fragment instanceof DepositCardPageFragment) {
                            ((DepositCardPageFragment) fragment).setTitleNum(countNum);
                        }
                    }

                    final List<DepositCardItemBean.TykList> itemList = result.getTykList();
                    depositCardItemAdapter.setNewData(itemList);
                }, throwable -> {
                    if (mRefreshLy != null) {
                        mRefreshLy.finishRefresh();
                    }
                    DialogUtil.dismissLoadingDialog();
                });
    }

    private void queryMemberInfo() {
        DialogUtil.showLoadingDialog(getContext());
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
                    AccountHelper.getInstance().setMemberInfo(memberInfoBean);
                    if (memberInfoBean != null && memberInfoBean.getData() != null) {
                        String cid = memberInfoBean.getData().getCid();
                        mzkList(cid);
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    class DepositCardItemAdapter extends BaseQuickAdapter<DepositCardItemBean.TykList, BaseViewHolderExt> {

        public DepositCardItemAdapter(@Nullable List<DepositCardItemBean.TykList> data) {
            super(R.layout.deposit_card_item_view, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, DepositCardItemBean.TykList item) {
            helper.setText(R.id.card_title, item.getTypeName())
                    .setText(R.id.card_number, "NO."+item.getTrack())
                    //余额
                    .setText(R.id.balance_pre, PriceUtils.formatPrice(item.getYe()))
                    .setOnClickListener(R.id.card_bill_show, v -> {

                        DepositCardBillDialog billDialog = new DepositCardBillDialog(mContext, item);
                        billDialog.show();
                    })
                    .setOnClickListener(R.id.card_back, v -> {
                        DepositCardCodeDialog dialog = new DepositCardCodeDialog(mContext, item, "");

                        dialog.show();
                    });

            LinearLayout cardBackView = helper.getView(R.id.card_back);

//            int drawable = R.mipmap.my_entity_cards_default;
            String titleName = "通用储值卡";
//            switch (item.getCardType()) {
//                case DepositCardItemBean.TykList.CARD_TYPE_SAVINGS:
//                    drawable = R.mipmap.my_entity_cards_0406;
//                    titleName = "通用储值卡";
//                    break;
//                case DepositCardItemBean.TykList.CARD_TYPE_COUPON:
//                    drawable = R.mipmap.my_entity_cards_0407;
//                    titleName = "通用提货券";
//                    break;
//                case DepositCardItemBean.TykList.CARD_TYPE_DISCOUNT:
//                    drawable = R.mipmap.my_entity_cards_0408;
//                    titleName = "会员节9折卡";
//                    break;
//                case DepositCardItemBean.TykList.CARD_TYPE_GREEN_SAVINGS:
//                    drawable = R.mipmap.my_entity_cards_0620;
//                    titleName = "通用兑换卡";
//                    break;
//            }
//            cardBackView.setBackground(mContext.getResources().getDrawable(drawable));
            TextView cardTitle = helper.getView(R.id.card_title);
            cardTitle.setText(titleName);
        }
    }

}
