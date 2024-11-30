package cn.walmart.app.platform.usercenter.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Group;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.usercenter.bean.MoneyCardItemBean;
import cn.walmart.app.platform.usercenter.bean.MoneySaveCardBean;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 省钱卡优惠券
 */
public class MoneyCardFragment extends BaseFragment {
    @BindView(R.id.ivBg)
    ImageView ivBg;
    @BindView(R.id.ivBack)
    ImageView ivBack;
    @BindView(R.id.ivSale)
    ImageView ivSale;
    @BindView(R.id.ivSaleBottom)
    ImageView ivSaleBottom;
    @BindView(R.id.tvRule)
    TextView tvRule;
    @BindView(R.id.groupCardNo)
    Group groupCardNo;
    @BindView(R.id.groupCardHave)
    Group groupCardHave;
    @BindView(R.id.tvHave1)
    TextView tvHave1;
    @BindView(R.id.tvHaveValue)
    TextView tvHaveValue;
    @BindView(R.id.tvHaveEndTime)
    TextView tvHaveEndTime;
    @BindView(R.id.clBuy)
    ConstraintLayout clBuy;
    @BindView(R.id.tvCardPriceReal)
    TextView tvCardPriceReal;
    @BindView(R.id.tvCardPrice)
    TextView tvCardPrice;
    @BindView(R.id.tvBuy)
    TextView tvBuy;
    @BindView(R.id.clBottomBuy)
    ConstraintLayout clBottomBuy;
    @BindView(R.id.tvCardPriceRealBottom)
    TextView tvCardPriceRealBottom;
    @BindView(R.id.tvCardPriceBottom)
    TextView tvCardPriceBottom;
    @BindView(R.id.tvBuyAgain)
    TextView tvBuyAgain;
    @BindView(R.id.tvMoneyCardSlogan)
    TextView tvMoneyCardSlogan;
    @BindView(R.id.rvList)
    RecyclerView rvList;
    @BindView(R.id.nestedScroll)
    NestedScrollView nestedScroll;

    private CouponListAdapter mAdapter;
    private int status;
    private String cardNo;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_money_card;
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.llTitle)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();

    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        ImmersionBar.with(this).titleBar(R.id.llTitle);
        initClickListener();
        initAdapter();
        nestedScroll.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (scrollY > 400){
                    clBottomBuy.setVisibility(View.VISIBLE);
                }else {
                    clBottomBuy.setVisibility(View.GONE);
                }
            }
        });
        getMoneySaveCardInfo();
    }
    private void initAdapter(){
        GridLayoutManager lm = new GridLayoutManager(this.requireContext(),2,RecyclerView.HORIZONTAL,false);
        rvList.setLayoutManager(lm);
        mAdapter = new CouponListAdapter();
        rvList.setAdapter(mAdapter);
    }

    private void initClickListener(){
        ivBack.setOnClickListener(v -> {
            popTo(MainFragment.class, false);
        });
        tvRule.setOnClickListener(v -> {

        });
        tvBuy.setOnClickListener(v -> {

        });
        tvBuyAgain.setOnClickListener(v -> {

        });
    }
    @SuppressLint("CheckResult")
    private void getMoneySaveCardInfo() {
        showLoading();
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null){
            positioner = "2410170000000004-1-0,2410180000000029-2-0,2410160000000308-3-7.468023";
            //positioner = "";
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMoneySaveCardList(positioner)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    setPageView(result);
                    hideLoading();
                }, throwable -> {
                    Log.v("dsfdsdss", "==" + throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                });
    }

    private void setPageView(MoneySaveCardBean cardBean){
        status = cardBean.cardStatus;
        mAdapter.setStatus(status);
        if (status == 0){//未开卡
            ivBg.setImageResource(R.mipmap.bg_money_card_top_no);
            groupCardNo.setVisibility(View.VISIBLE);
            groupCardHave.setVisibility(View.GONE);
            tvBuy.setText("立即开通");
            tvBuyAgain.setText("立即开通");
            tvMoneyCardSlogan.setText("超值券包 多用多省");
        }else {
            ivBg.setImageResource(R.mipmap.bg_money_card_top);
            groupCardNo.setVisibility(View.GONE);
            groupCardHave.setVisibility(View.VISIBLE);
            tvMoneyCardSlogan.setText("本月还有 "+cardBean.getCanUsedCouponNum()+" 张券可用");
            //顶部优惠券总信息
            if (cardBean.getIsSave() == 1){
                tvHave1.setText("本月累计已省");
                tvHaveValue.setText(""+cardBean.getOrderMoney());
            }else {
                tvHave1.setText("本月最高可省");
                tvHaveValue.setText(""+cardBean.getTotalMoney());
            }
            if (cardBean.getCurrentDetail() != null){
                if (status == 1 || status == 2){//未过期
                    tvHaveEndTime.setText("有效期至"+cardBean.getCurrentDetail().getRealExpirationTime());
                }else {//已过期
                    tvHaveEndTime.setText("有效期至"+cardBean.getCurrentDetail().getRealExpirationTime()+"(已过期)");
                }
            }

            //中间的购买按钮是否显示
            if (status == 1){
                clBuy.setVisibility(View.GONE);
            }else {
                clBuy.setVisibility(View.VISIBLE);
            }
            tvBuy.setText("立即续费");
            tvBuyAgain.setText("立即续费");
        }
        MoneySaveCardBean.MoneyCardInfoBean applyInfo = cardBean.getToApplyDetail();
        if (applyInfo != null){
            cardNo = applyInfo.getNo();
            tvCardPriceRealBottom.setText(""+applyInfo.getCrossedPrice());
            tvCardPriceBottom.setText("¥"+applyInfo.getReceiveValue());
            tvCardPriceReal.setText(""+applyInfo.getCrossedPrice());
            tvCardPrice.setText("¥"+applyInfo.getReceiveValue());
        }
        List<MoneyCardItemBean> list = new ArrayList<>();
        if (cardBean.getCurrentDetail() != null){
            list = cardBean.getCurrentDetail().getInterests();
        }else {
            if (applyInfo != null){
                list = applyInfo.getInterests();
            }
        }
        if (list.size() < 5){
            rvList.setLayoutManager(new LinearLayoutManager(requireContext(),RecyclerView.HORIZONTAL,false));
        }
        mAdapter.setNewData(list);
    }
    /**
     * 省钱卡优惠券列表适配器
     */
    private class CouponListAdapter extends BaseQuickAdapter<MoneyCardItemBean, BaseViewHolder> {
        private int status = 0;
        public CouponListAdapter() {
            super(R.layout.item_money_card_list);
        }
        public void setStatus(int status){
            this.status = status;
        }

        @Override
        protected void convert(@NonNull BaseViewHolder helper, MoneyCardItemBean item) {
            boolean isShow = false;
            if (item.getTag()!= null && !item.getTag().isEmpty()){
                isShow = true;
            }
            helper.setVisible(R.id.ivTag, isShow);
            helper.setText(R.id.tvCardPrice, item.getFaceValue());
            helper.setText(R.id.tvCardNotice, "满"+item.getUseLimit()+"元可用");
            String cardType ="";
            if (item.getCouponScope() == 2){
                cardType ="全场券";
            }else if (item.getCouponScope() == 21){
                cardType ="商品券";
            }
            TextView tvItemStatus = helper.getView(R.id.tvItemStatus);
            if (status == 0){//未开卡
                helper.setGone(R.id.tvCardType,true);
                tvItemStatus.setTextColor(Color.parseColor("#014680"));
                tvItemStatus.setBackground(null);
                tvItemStatus.setText(cardType);
            }else {
                helper.setVisible(R.id.tvCardType,true);
                helper.setText(R.id.tvCardType, cardType);
                tvItemStatus.setTextColor(Color.parseColor("#ffffff"));
                if (status == 1 || status == 2){//未过期
                    tvItemStatus.setText("去使用");
                    tvItemStatus.setBackgroundResource(R.mipmap.btn_money_card_status_use);
                }else {//已过期
                    tvItemStatus.setText("已过期");
                    tvItemStatus.setBackgroundResource(R.drawable.shape_money_card_status_old);
                }
            }


        }
    }
}
